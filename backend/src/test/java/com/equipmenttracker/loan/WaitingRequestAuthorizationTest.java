package com.equipmenttracker.loan;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.equipmenttracker.security.DemoUserConfig;
import com.equipmenttracker.security.SecurityConfig;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(WaitingRequestController.class)
@Import({SecurityConfig.class, DemoUserConfig.class})
class WaitingRequestAuthorizationTest {

    private static final String BORROWER_PASSWORD = UUID.randomUUID().toString();
    private static final String MANAGER_PASSWORD = UUID.randomUUID().toString();
    private static final String TECHNICIAN_PASSWORD = UUID.randomUUID().toString();

    @DynamicPropertySource
    static void configurePasswords(DynamicPropertyRegistry registry) {
        registry.add("TRACKER_BORROWER_PASSWORD", () -> BORROWER_PASSWORD);
        registry.add("TRACKER_MANAGER_PASSWORD", () -> MANAGER_PASSWORD);
        registry.add("TRACKER_TECHNICIAN_PASSWORD", () -> TECHNICIAN_PASSWORD);
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WaitingRequestService waitingRequestService;

    @ParameterizedTest
    @CsvSource({
            "BORROWER-1,201",
            "MANAGER-1,403",
            "TECHNICIAN-1,403"
    })
    void verifyRoleAuthorization(String username, int expectedStatus) throws Exception {
        String password = switch (username) {
            case "BORROWER-1" -> BORROWER_PASSWORD;
            case "MANAGER-1" -> MANAGER_PASSWORD;
            case "TECHNICIAN-1" -> TECHNICIAN_PASSWORD;
            default -> throw new IllegalArgumentException(username);
        };

        mockMvc.perform(post("/api/waiting-requests")
                        .with(csrf())
                        .with(httpBasic(username, password))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipmentId\":\"EQ-1\"}"))
                .andExpect(status().is(expectedStatus));

        if (expectedStatus == 403) {
            verifyNoInteractions(waitingRequestService);
        } else {
            verify(waitingRequestService).createWaitingRequest(
                    eq(username), eq("BORROWER"), any(CreateWaitingRequest.class));
        }
    }

    @Test
    void anonymousUserIsRejectedWith401() throws Exception {
        mockMvc.perform(post("/api/waiting-requests")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipmentId\":\"EQ-1\"}"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(waitingRequestService);
    }

    @Test
    void missingCsrfTokenIsRejectedWith403() throws Exception {
        mockMvc.perform(post("/api/waiting-requests")
                        .with(httpBasic("BORROWER-1", BORROWER_PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipmentId\":\"EQ-1\"}"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(waitingRequestService);
    }
}