package com.equipmenttracker.loan;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.EquipmentStatusTransitions;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;

@ExtendWith(MockitoExtension.class)
class LoanControllerTest {

    @Mock
    private LoanService loanService;

    private MockMvc mockMvc;

    private org.springframework.security.core.Authentication
    authentication(String username, String role) {
        return org.springframework.security.authentication
                .UsernamePasswordAuthenticationToken.authenticated(
                        username,
                        null,
                        java.util.List.of(
                                new org.springframework.security.core.authority
                                        .SimpleGrantedAuthority("ROLE_" + role)));
    }

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        mockMvc = MockMvcBuilders.standaloneSetup(new LoanController(loanService))
                .setControllerAdvice(new LoanExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void createLoan_returns201AndLoanPayload() throws Exception {
        LoanResponse created = new LoanResponse(
                "LN-1",
                "EQ-1",
                "BORROWER-1",
                LocalDate.of(2026, 6, 1),
                LocalDate.of(2026, 6, 8),
                LoanStatus.ACTIVE,
                null,
                false);
        when(loanService.createLoan(eq("BORROWER-1"), eq("BORROWER"), any(CreateLoanRequest.class)))
                .thenReturn(created);

        mockMvc.perform(post("/api/loans")
                        .principal(authentication("BORROWER-1", "BORROWER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"equipmentId": "EQ-1", "dueDate": "2026-06-08"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.loanId").value("LN-1"))
                .andExpect(jsonPath("$.equipmentId").value("EQ-1"))
                .andExpect(jsonPath("$.borrowerId").value("BORROWER-1"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(loanService).createLoan(
                "BORROWER-1",
                "BORROWER",
                new CreateLoanRequest("EQ-1", LocalDate.of(2026, 6, 8)));
    }

    @Test
    void requestReturn_returns200AndReturnRequestedStatus() throws Exception {
        LoanResponse updated = new LoanResponse(
                "LN-1",
                "EQ-1",
                "BORROWER-1",
                LocalDate.of(2026, 6, 1),
                LocalDate.of(2026, 6, 8),
                LoanStatus.RETURN_REQUESTED,
                null,
                false);
        when(loanService.requestReturn("LN-1", "BORROWER-1", "BORROWER")).thenReturn(updated);

        mockMvc.perform(post("/api/loans/LN-1/return-request")
                        .principal(authentication("BORROWER-1", "BORROWER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loanId").value("LN-1"))
                .andExpect(jsonPath("$.status").value("RETURN_REQUESTED"));
    }

    @Test
    void confirmReturn_returns200WithReturnedStatusAndCondition() throws Exception {
        LoanResponse returned = new LoanResponse(
                "LN-1",
                "EQ-1",
                "BORROWER-1",
                LocalDate.of(2026, 6, 1),
                LocalDate.of(2026, 6, 8),
                LoanStatus.RETURNED,
                ReturnCondition.GOOD,
                false);
        when(loanService.confirmReturn(eq("LN-1"), any(ConfirmReturnRequest.class), eq("LAB_MANAGER")))
                .thenReturn(returned);

        mockMvc.perform(post("/api/loans/LN-1/return-confirm")
                        .principal(authentication("MANAGER-1", "LAB_MANAGER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"condition": "GOOD"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETURNED"))
                .andExpect(jsonPath("$.returnCondition").value("GOOD"));

        verify(loanService).confirmReturn("LN-1", new ConfirmReturnRequest("GOOD"), "LAB_MANAGER");
    }

    @Test
    void confirmReturn_damagedWithDescription_returns200AndForwardsDescription() throws Exception {
        LoanResponse returned = new LoanResponse(
                "LN-1",
                "EQ-1",
                "BORROWER-1",
                LocalDate.of(2026, 6, 1),
                LocalDate.of(2026, 6, 8),
                LoanStatus.RETURNED,
                ReturnCondition.DAMAGED,
                false);
        when(loanService.confirmReturn(eq("LN-1"), any(ConfirmReturnRequest.class), eq("LAB_MANAGER")))
                .thenReturn(returned);

        mockMvc.perform(post("/api/loans/LN-1/return-confirm")
                        .principal(authentication("MANAGER-1", "LAB_MANAGER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"condition": "DAMAGED", "description": "Broken probe"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETURNED"))
                .andExpect(jsonPath("$.returnCondition").value("DAMAGED"));

        verify(loanService).confirmReturn(
                "LN-1", new ConfirmReturnRequest("DAMAGED", "Broken probe"), "LAB_MANAGER");
    }

    @Test
    void confirmReturn_rejectsOverlongDescriptionWith400() throws Exception {
        String overlongDescription = "a".repeat(1001);

        mockMvc.perform(post("/api/loans/LN-1/return-confirm")
                        .principal(authentication("MANAGER-1", "LAB_MANAGER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"condition": "DAMAGED", "description": "%s"}
                                """.formatted(overlongDescription)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(loanService);
    }

    @Test
    void loanException_isMappedToItsHttpStatusAndErrorCode() throws Exception {
        when(loanService.confirmReturn(eq("LN-1"), any(ConfirmReturnRequest.class), eq("LAB_MANAGER")))
                .thenThrow(new LoanException(
                        HttpStatus.BAD_REQUEST,
                        "INVALID_CONDITION",
                        "Return condition must be GOOD or DAMAGED."));

        mockMvc.perform(post("/api/loans/LN-1/return-confirm")
                        .principal(authentication("MANAGER-1", "LAB_MANAGER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"condition": "BROKEN"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_CONDITION"))
                .andExpect(jsonPath("$.message").value("Return condition must be GOOD or DAMAGED."));
    }

    @Test
    void forbiddenLoanException_isMappedTo403() throws Exception {
        when(loanService.confirmReturn(eq("LN-1"), any(ConfirmReturnRequest.class), eq("TECHNICIAN")))
                .thenThrow(new LoanException(
                        HttpStatus.FORBIDDEN,
                        "FORBIDDEN",
                        "Only LAB_MANAGER can confirm returns."));

        mockMvc.perform(post("/api/loans/LN-1/return-confirm")
                        .principal(authentication("TECHNICIAN-1", "TECHNICIAN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"condition": "GOOD"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void optimisticLockFailure_isMappedTo409ConcurrentModification() throws Exception {
        when(loanService.requestReturn("LN-1", "BORROWER-1", "BORROWER"))
                .thenThrow(new ObjectOptimisticLockingFailureException(Loan.class, "LN-1"));

        mockMvc.perform(post("/api/loans/LN-1/return-request")
                        .principal(authentication("BORROWER-1", "BORROWER")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONCURRENT_MODIFICATION"));
    }

    @Test
    void invalidEquipmentTransition_isMappedTo409InvalidEquipmentTransition() throws Exception {
        when(loanService.confirmReturn(eq("LN-1"), any(ConfirmReturnRequest.class), eq("LAB_MANAGER")))
                .thenAnswer(inv -> {
                    EquipmentStatusTransitions.validate(EquipmentStatus.RETIRED, EquipmentStatus.AVAILABLE);
                    return null;
                });

        mockMvc.perform(post("/api/loans/LN-1/return-confirm")
                        .principal(authentication("MANAGER-1", "LAB_MANAGER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"condition": "GOOD"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_EQUIPMENT_TRANSITION"));
    }

    @Test
    void renewLoan_returns200AndExtendedDueDate() throws Exception {
        LoanResponse renewed = new LoanResponse(
                "LN-1",
                "EQ-1",
                "BORROWER-1",
                LocalDate.of(2026, 6, 1),
                LocalDate.of(2026, 6, 15),
                LoanStatus.ACTIVE,
                null,
                true);
        when(loanService.renewLoan("LN-1", "BORROWER-1", "BORROWER")).thenReturn(renewed);

        mockMvc.perform(post("/api/loans/LN-1/renew")
                        .principal(authentication("BORROWER-1", "BORROWER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loanId").value("LN-1"))
                .andExpect(jsonPath("$.dueDate").value("2026-06-15"))
                .andExpect(jsonPath("$.renewed").value(true));

        verify(loanService).renewLoan("LN-1", "BORROWER-1", "BORROWER");
    }
}