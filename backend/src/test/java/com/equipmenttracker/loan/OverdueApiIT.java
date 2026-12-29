package com.equipmenttracker.loan;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OverdueApiIT {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private Clock clock;

    private final List<String> loanIds = new ArrayList<>();
    private final List<String> equipmentIds = new ArrayList<>();

    private Loan createLoan(int dueOffset, LoanStatus status) {
        LocalDate today = LocalDate.now(clock);
        String equipmentId = UUID.randomUUID().toString();

        Equipment equipment = equipmentRepository.saveAndFlush(
                new Equipment(equipmentId, "Test Microscope",
                        "Laboratory", "Lab-1"));

        equipmentIds.add(equipmentId);

        if (status != LoanStatus.RETURNED) {
            equipment.changeStatus(EquipmentStatus.LOANED);
            equipmentRepository.saveAndFlush(equipment);
        }

        LocalDate dueDate = today.plusDays(dueOffset);

        Loan loan = new Loan(
                equipmentId,
                "BORROWER-TEST-" + UUID.randomUUID(),
                dueDate.minusDays(7),
                dueDate);

        if (status == LoanStatus.RETURN_REQUESTED) {
            loan.markReturnRequested();
        } else if (status == LoanStatus.RETURNED) {
            loan.markReturned(today, ReturnCondition.GOOD);
        }

        Loan saved = loanRepository.saveAndFlush(loan);
        loanIds.add(saved.getLoanId());

        return saved;
    }

    @AfterEach
    void cleanUp() {
        loanRepository.deleteAllById(loanIds);
        equipmentRepository.deleteAllById(equipmentIds);
    }

    @Test
    void shouldIncludeOverdueActiveLoanWithDetails() throws Exception {
        Loan loan = createLoan(-3, LoanStatus.ACTIVE);

        mvc.perform(get("/api/loans/overdue")
                .with(user("MANAGER-1").roles("LAB_MANAGER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath(
                        "$[?(@.loanId == '%s')].daysOverdue"
                                .formatted(loan.getLoanId()))
                        .value(org.hamcrest.Matchers.contains(3)))
                .andExpect(jsonPath(
                        "$[?(@.loanId == '%s')].equipmentName"
                                .formatted(loan.getLoanId()))
                        .value(org.hamcrest.Matchers.contains(
                                "Test Microscope")))
                .andExpect(jsonPath(
                        "$[?(@.loanId == '%s')].borrowerId"
                                .formatted(loan.getLoanId()))
                        .value(org.hamcrest.Matchers.contains(
                                loan.getBorrowerId())));
    }

    @Test
    void shouldIncludeOverdueReturnRequestedLoan() throws Exception {
        Loan loan = createLoan(-1, LoanStatus.RETURN_REQUESTED);

        mvc.perform(get("/api/loans/overdue")
                .with(user("MANAGER-1").roles("LAB_MANAGER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath(
                        "$[?(@.loanId == '%s')].status"
                                .formatted(loan.getLoanId()))
                        .value(org.hamcrest.Matchers.contains(
                                "RETURN_REQUESTED")));
    }

    @Test
    void shouldExcludeLoansDueTodayAndInFuture() throws Exception {
        Loan today = createLoan(0, LoanStatus.ACTIVE);
        Loan future = createLoan(1, LoanStatus.ACTIVE);

        mvc.perform(get("/api/loans/overdue")
                .with(user("MANAGER-1").roles("LAB_MANAGER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath(
                        "$[?(@.loanId == '%s')]"
                                .formatted(today.getLoanId())).isEmpty())
                .andExpect(jsonPath(
                        "$[?(@.loanId == '%s')]"
                                .formatted(future.getLoanId())).isEmpty());
    }

    @Test
    void shouldExcludeReturnedLoans() throws Exception {
        Loan loan = createLoan(-5, LoanStatus.RETURNED);

        mvc.perform(get("/api/loans/overdue")
                .with(user("MANAGER-1").roles("LAB_MANAGER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath(
                        "$[?(@.loanId == '%s')]"
                                .formatted(loan.getLoanId())).isEmpty());
    }

    @Test
    void shouldRemoveLoanAfterReturnConfirmation() throws Exception {
        Loan loan = createLoan(-2, LoanStatus.RETURN_REQUESTED);

        String path = "$[?(@.loanId == '%s')]"
                .formatted(loan.getLoanId());

        mvc.perform(get("/api/loans/overdue")
                .with(user("MANAGER-1").roles("LAB_MANAGER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath(path).isNotEmpty());

        mvc.perform(post("/api/loans/{id}/return-confirm",
                        loan.getLoanId())
                .with(user("MANAGER-1").roles("LAB_MANAGER"))
                .with(csrf())
                .contentType("application/json")
                .content("""
                        {"condition":"GOOD"}
                        """))
                .andExpect(status().isOk());

        mvc.perform(get("/api/loans/overdue")
                .with(user("MANAGER-1").roles("LAB_MANAGER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath(path).isEmpty());
    }

    @Test
    void shouldNotModifyLoanOrEquipmentStatus() throws Exception {
        Loan loan = createLoan(-2, LoanStatus.ACTIVE);

        mvc.perform(get("/api/loans/overdue")
                .with(user("MANAGER-1").roles("LAB_MANAGER")))
                .andExpect(status().isOk());

        Loan saved = loanRepository.findById(
                loan.getLoanId()).orElseThrow();

        assertEquals(LoanStatus.ACTIVE, saved.getStatus());
        assertEquals(loan.getDueDate(), saved.getDueDate());
        assertEquals(loan.getVersion(), saved.getVersion());

        assertEquals(EquipmentStatus.LOANED,
                equipmentRepository.findById(loan.getEquipmentId())
                        .orElseThrow().getStatus());
    }

    @Test
    void shouldRejectBorrower() throws Exception {
        mvc.perform(get("/api/loans/overdue")
                .with(user("BORROWER-1").roles("BORROWER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectTechnician() throws Exception {
        mvc.perform(get("/api/loans/overdue")
                .with(user("TECHNICIAN-1").roles("TECHNICIAN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectUnauthenticatedUser() throws Exception {
        mvc.perform(get("/api/loans/overdue"))
                .andExpect(status().isUnauthorized());
    }
}
