package com.equipmenttracker.loan;

import com.equipmenttracker.security.SecurityConfig;
import com.equipmenttracker.security.DemoUserConfig;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoanController.class)
@Import({SecurityConfig.class, DemoUserConfig.class})
class LoanAuthorizationTest {

    private static final String BORROWER_PASSWORD =
            UUID.randomUUID().toString();

    private static final String MANAGER_PASSWORD =
            UUID.randomUUID().toString();

    @DynamicPropertySource
    static void configurePasswords(DynamicPropertyRegistry registry) {

        registry.add("TRACKER_BORROWER_PASSWORD",
                () -> BORROWER_PASSWORD);

        registry.add("TRACKER_MANAGER_PASSWORD",
                () -> MANAGER_PASSWORD);
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoanService loanService;

    @Test
    void unauthenticatedUserCannotConfirmReturnUsingRoleHeader()
            throws Exception {

        mockMvc.perform(post("/api/loans/LN-1/return-confirm")
                .with(csrf())
                .header("X-User-Role", "LAB_MANAGER")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"condition\":\"GOOD\"}"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(loanService);
    }

    @Test
    void borrowerCannotConfirmReturnByClaimingManagerRole()
            throws Exception {

        mockMvc.perform(post("/api/loans/LN-1/return-confirm")
                .with(csrf())
                .with(httpBasic("BORROWER-1", BORROWER_PASSWORD))
                .header("X-User-Role", "LAB_MANAGER")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"condition\":\"GOOD\"}"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(loanService);
    }

    @Test
    void authenticatedManagerCanConfirmReturn()
            throws Exception {

        mockMvc.perform(post("/api/loans/LN-1/return-confirm")
                .with(csrf())
                .with(httpBasic("MANAGER-1", MANAGER_PASSWORD))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"condition\":\"GOOD\"}"))
                .andExpect(status().isOk());

        verify(loanService).confirmReturn(
                eq("LN-1"),
                any(ConfirmReturnRequest.class),
                eq("LAB_MANAGER"));
    }
}
