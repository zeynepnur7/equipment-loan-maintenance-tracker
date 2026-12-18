package com.equipmenttracker.loan;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class WaitingRequestControllerTest {

    @Mock
    private WaitingRequestService waitingRequestService;

    private MockMvc mockMvc;

    private Authentication authentication(String username, String role) {
        return UsernamePasswordAuthenticationToken.authenticated(
                username,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + role)));
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new WaitingRequestController(waitingRequestService))
                .setControllerAdvice(new LoanExceptionHandler())
                .build();
    }

    @Test
    void createWaitingRequest_returns201AndPayload() throws Exception {
        WaitingRequestResponse created = new WaitingRequestResponse(
                "WR-1", "EQ-1", "BORROWER-2", WaitingRequestStatus.OPEN, LocalDateTime.now());
        when(waitingRequestService.createWaitingRequest(
                eq("BORROWER-2"), eq("BORROWER"), any(CreateWaitingRequest.class)))
                .thenReturn(created);

        mockMvc.perform(post("/api/waiting-requests")
                        .principal(authentication("BORROWER-2", "BORROWER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"equipmentId": "EQ-1"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.waitingRequestId").value("WR-1"))
                .andExpect(jsonPath("$.equipmentId").value("EQ-1"))
                .andExpect(jsonPath("$.borrowerId").value("BORROWER-2"))
                .andExpect(jsonPath("$.status").value("OPEN"));

        verify(waitingRequestService).createWaitingRequest(
                "BORROWER-2", "BORROWER", new CreateWaitingRequest("EQ-1"));
    }

    @Test
    void duplicateWaitingRequest_returns409WithErrorCode() throws Exception {
        when(waitingRequestService.createWaitingRequest(
                eq("BORROWER-2"), eq("BORROWER"), any(CreateWaitingRequest.class)))
                .thenThrow(new LoanException(
                        HttpStatus.CONFLICT,
                        "WAITING_REQUEST_ALREADY_EXISTS",
                        "An open waiting request already exists for this equipment and borrower."));

        mockMvc.perform(post("/api/waiting-requests")
                        .principal(authentication("BORROWER-2", "BORROWER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"equipmentId": "EQ-1"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("WAITING_REQUEST_ALREADY_EXISTS"));
    }
}