package com.equipmenttracker.loan;

import com.equipmenttracker.equipment.repository.EquipmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OverdueDetailsTest {

    private final LoanRepository loanRepository =
            mock(LoanRepository.class);

    private final EquipmentRepository equipmentRepository =
            mock(EquipmentRepository.class);

    private final Clock clock = Clock.fixed(
            Instant.parse("2026-12-26T10:00:00Z"),
            ZoneOffset.UTC);

    private final LocalDate today = LocalDate.now(clock);

    private OverdueService service;

    @BeforeEach
    void setUp() {
        service = new OverdueService(
                loanRepository, clock, equipmentRepository);
    }

    @Test
    void shouldReturnEmptyListWhenNoOverdueLoansExist() {
        when(loanRepository.findByDueDateBeforeAndStatusIn(
                today, EnumSet.of(
                        LoanStatus.ACTIVE,
                        LoanStatus.RETURN_REQUESTED)))
                .thenReturn(List.of());

        assertTrue(service.getOverdueLoanDetails(
                "LAB_MANAGER").isEmpty());

        verifyNoInteractions(equipmentRepository);
    }

    @Test
    void shouldSortOldestDueDateFirstAndCalculateDaysOverdue() {
        Loan recent = new Loan(
                "EQ-1", "BORROWER-1",
                today.minusDays(8), today.minusDays(1));

        Loan oldest = new Loan(
                "EQ-2", "BORROWER-2",
                today.minusDays(12), today.minusDays(5));

        when(loanRepository.findByDueDateBeforeAndStatusIn(
                today, EnumSet.of(
                        LoanStatus.ACTIVE,
                        LoanStatus.RETURN_REQUESTED)))
                .thenReturn(List.of(recent, oldest));

        when(equipmentRepository.findAllById(anyList()))
                .thenReturn(List.of());

        List<OverdueLoanResponse> result =
                service.getOverdueLoanDetails("LAB_MANAGER");

        assertEquals(2, result.size());
        assertEquals("EQ-2", result.get(0).equipmentId());
        assertEquals(5L, result.get(0).daysOverdue());
        assertEquals("EQ-1", result.get(1).equipmentId());
        assertEquals(1L, result.get(1).daysOverdue());
    }
}
