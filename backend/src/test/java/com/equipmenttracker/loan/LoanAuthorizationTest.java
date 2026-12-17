package com.equipmenttracker.loan;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoanController.class)
class LoanAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoanService loanService;

    @Test
    void unauthenticatedUserCannotConfirmReturnUsingRoleHeader()
            throws Exception {

        mockMvc.perform(post("/api/loans/LN-1/return-confirm")
                .header("X-User-Role", "LAB_MANAGER")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"condition\":\"GOOD\"}"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(loanService);
    }
}
