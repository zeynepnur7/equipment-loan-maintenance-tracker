package com.equipmenttracker.loan;

import com.equipmenttracker.security.SecurityConfig;
import com.equipmenttracker.security.DemoUserConfig;
import com.equipmenttracker.security.CsrfController;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({LoanController.class, CsrfController.class})
@Import({SecurityConfig.class, DemoUserConfig.class})
class LoanAuthorizationMatrixTest {

    private static final String BORROWER_PASSWORD =
            UUID.randomUUID().toString();

    private static final String MANAGER_PASSWORD =
            UUID.randomUUID().toString();

    private static final String TECHNICIAN_PASSWORD =
            UUID.randomUUID().toString();

    @DynamicPropertySource
    static void configurePasswords(DynamicPropertyRegistry registry) {

        registry.add("TRACKER_BORROWER_PASSWORD",
                () -> BORROWER_PASSWORD);

        registry.add("TRACKER_MANAGER_PASSWORD",
                () -> MANAGER_PASSWORD);

        registry.add("TRACKER_TECHNICIAN_PASSWORD",
                () -> TECHNICIAN_PASSWORD);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private LoanService loanService;

    @ParameterizedTest
    @CsvSource({
            "BORROWER-1,CREATE,201",
            "MANAGER-1,CREATE,403",
            "TECHNICIAN-1,CREATE,403",
            "BORROWER-1,REQUEST_RETURN,200",
            "MANAGER-1,REQUEST_RETURN,403",
            "TECHNICIAN-1,REQUEST_RETURN,403",
            "BORROWER-1,CONFIRM_RETURN,403",
            "MANAGER-1,CONFIRM_RETURN,200",
            "TECHNICIAN-1,CONFIRM_RETURN,403",
            "BORROWER-1,RENEW,200",
            "MANAGER-1,RENEW,403",
            "TECHNICIAN-1,RENEW,403"
    })
    void verifyAuthorizationMatrix(
            String username,
            String operation,
            int expectedStatus) throws Exception {

        String password = switch (username) {
            case "BORROWER-1" -> BORROWER_PASSWORD;
            case "MANAGER-1" -> MANAGER_PASSWORD;
            case "TECHNICIAN-1" -> TECHNICIAN_PASSWORD;
            default -> throw new IllegalArgumentException(username);
        };

        String endpoint = switch (operation) {
            case "CREATE" -> "/api/loans";
            case "REQUEST_RETURN" ->
                    "/api/loans/LN-1/return-request";
            case "CONFIRM_RETURN" ->
                    "/api/loans/LN-1/return-confirm";
            case "RENEW" ->
                    "/api/loans/LN-1/renew";
            default -> throw new IllegalArgumentException(operation);
        };

        String body = switch (operation) {
            case "CREATE" ->
                    "{\"equipmentId\":\"EQ-1\",\"dueDate\":\""
                            + LocalDate.now().plusDays(1) + "\"}";
            case "CONFIRM_RETURN" ->
                    "{\"condition\":\"GOOD\"}";
            default -> "{}";
        };

        mockMvc.perform(post(endpoint)
                        .with(csrf())
                        .with(httpBasic(username, password))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().is(expectedStatus))
                .andExpect(result -> {
                    if (expectedStatus == 403) {
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON).match(result);
                        jsonPath("$.code").value("FORBIDDEN").match(result);
                        jsonPath("$.message").isNotEmpty().match(result);
                    }
                });

        if (expectedStatus == 403) {
            verifyNoInteractions(loanService);
        } else {
            switch (operation) {
                case "CREATE" -> verify(loanService)
                        .createLoan(eq(username), eq("BORROWER"),
                                any(CreateLoanRequest.class));

                case "REQUEST_RETURN" -> verify(loanService)
                        .requestReturn("LN-1", username, "BORROWER");

                case "CONFIRM_RETURN" -> verify(loanService)
                        .confirmReturn(eq("LN-1"),
                                any(ConfirmReturnRequest.class),
                                eq("LAB_MANAGER"));

                case "RENEW" -> verify(loanService)
                        .renewLoan("LN-1", username, "BORROWER");
            }
        }
    }

    @Test
    void invalidPasswordIsRejected() throws Exception {

        mockMvc.perform(post("/api/loans/LN-1/return-confirm")
                        .with(csrf())
                        .with(httpBasic("MANAGER-1", "incorrect-password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"condition\":\"GOOD\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(header().string("WWW-Authenticate", "Basic realm=\"Realm\""))
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").isNotEmpty());

        verifyNoInteractions(loanService);
    }

    @Test
    void missingCsrfTokenIsRejected() throws Exception {

        mockMvc.perform(post("/api/loans/LN-1/return-confirm")
                        .with(httpBasic("MANAGER-1", MANAGER_PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"condition\":\"GOOD\"}"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("FORBIDDEN"))
                .andExpect(jsonPath("$.message").isNotEmpty());

        verifyNoInteractions(loanService);
    }

    @Test
    void unauthenticatedUserCannotRetrieveCsrfToken()
            throws Exception {

        mockMvc.perform(get("/api/csrf"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(header().string("WWW-Authenticate", "Basic realm=\"Realm\""))
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void retrievedCsrfTokenAllowsAuthenticatedRequest()
            throws Exception {

        MvcResult result = mockMvc.perform(get("/api/csrf")
                        .with(httpBasic("BORROWER-1", BORROWER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        String token = objectMapper
                .readTree(result.getResponse().getContentAsString())
                .get("token").asText();

        MockHttpSession session = (MockHttpSession)
                result.getRequest().getSession(false);

        assertNotNull(session);

        mockMvc.perform(post("/api/loans/LN-1/return-request")
                        .session(session)
                        .with(httpBasic("BORROWER-1", BORROWER_PASSWORD))
                        .header("X-CSRF-TOKEN", token)
                        .header("X-User-Id", "FAKE-USER")
                        .header("X-User-Role", "LAB_MANAGER"))
                .andExpect(status().isOk());

        verify(loanService).requestReturn(
                "LN-1", "BORROWER-1", "BORROWER");
    }
}