package com.equipmenttracker.maintenance;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import com.equipmenttracker.loan.*;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties = "spring.jpa.open-in-view=false")
class DamagedReturnMaintenanceIT {

    @Autowired
    private LoanService loanService;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private MaintenanceService maintenanceService;

    @Autowired
    private MaintenanceRepository maintenanceRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    private String equipmentId;

    @AfterEach
    void cleanUp() {
        if (equipmentId == null) {
            return;
        }

        maintenanceRepository.deleteAll(
                maintenanceRepository
                        .findByEquipmentIdOrderByCreatedAtDesc(equipmentId));

        loanRepository.deleteAll(
                loanRepository.findAll().stream()
                        .filter(loan -> equipmentId.equals(loan.getEquipmentId()))
                        .toList());

        equipmentRepository.deleteById(equipmentId);
    }

    @Test
    void damagedReturnThroughMaintenanceCompletionAllowsNewLoan() {
        equipmentId = UUID.randomUUID().toString();

        String borrower1 = UUID.randomUUID().toString();
        String borrower2 = UUID.randomUUID().toString();

        LocalDate dueDate = LocalDate.now().plusDays(3);

        equipmentRepository.saveAndFlush(new Equipment(
                equipmentId, "Test Equipment", "Electronics", "Lab-1"));

        LoanResponse originalLoan = loanService.createLoan(
                borrower1, "BORROWER",
                new CreateLoanRequest(equipmentId, dueDate));

        loanService.requestReturn(
                originalLoan.loanId(), borrower1, "BORROWER");

        LoanResponse returned = loanService.confirmReturn(
                originalLoan.loanId(),
                new ConfirmReturnRequest("DAMAGED", "Damaged probe"),
                "LAB_MANAGER");

        assertThat(returned.status()).isEqualTo(LoanStatus.RETURNED);
        assertThat(returned.returnCondition())
                .isEqualTo(ReturnCondition.DAMAGED);

        var records = maintenanceService.getMaintenanceRecords(
                equipmentId, "TECHNICIAN");

        assertThat(records).hasSize(1);

        MaintenanceResponse opened = records.get(0);

        assertThat(opened.status()).isEqualTo(MaintenanceStatus.OPEN);
        assertThat(opened.origin()).isEqualTo(MaintenanceOrigin.DAMAGED_RETURN);
        assertThat(opened.loanId()).isEqualTo(originalLoan.loanId());

        assertEquipmentStatus(EquipmentStatus.MAINTENANCE);

        assertThatThrownBy(() -> loanService.createLoan(
                borrower2, "BORROWER",
                new CreateLoanRequest(equipmentId, dueDate)))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException error = (LoanException) ex;
                    assertThat(error.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(error.getCode()).isEqualTo("EQUIPMENT_UNAVAILABLE");
                });

        MaintenanceResponse started =
                maintenanceService.startMaintenanceResponse(
                        opened.maintenanceId(), "TECHNICIAN-1", "TECHNICIAN");

        assertThat(started.status()).isEqualTo(MaintenanceStatus.IN_PROGRESS);
        assertThat(started.loanId()).isEqualTo(originalLoan.loanId());
        assertThat(started.startDate()).isNotNull();

        MaintenanceResponse updated =
                maintenanceService.updateMaintenanceResponse(
                        opened.maintenanceId(), "Probe repaired",
                        "Inspection passed", "TECHNICIAN");

        assertThat(updated.notes()).isEqualTo("Inspection passed");
        assertThat(updated.loanId()).isEqualTo(originalLoan.loanId());

        assertEquipmentStatus(EquipmentStatus.MAINTENANCE);

        MaintenanceResponse completed =
                maintenanceService.completeMaintenanceResponse(
                        opened.maintenanceId(), "TECHNICIAN");

        assertThat(completed.status()).isEqualTo(MaintenanceStatus.COMPLETED);
        assertThat(completed.completionDate()).isNotNull();
        assertThat(completed.loanId()).isEqualTo(originalLoan.loanId());

        assertEquipmentStatus(EquipmentStatus.AVAILABLE);

        LoanResponse newLoan = loanService.createLoan(
                borrower2, "BORROWER",
                new CreateLoanRequest(equipmentId, dueDate));

        assertThat(newLoan.status()).isEqualTo(LoanStatus.ACTIVE);

        assertEquipmentStatus(EquipmentStatus.LOANED);

        assertThat(loanRepository.findById(originalLoan.loanId())
                .orElseThrow().getStatus())
                .isEqualTo(LoanStatus.RETURNED);

        assertThat(maintenanceRepository.findById(opened.maintenanceId())
                .orElseThrow().getStatus())
                .isEqualTo(MaintenanceStatus.COMPLETED);
    }

    private void assertEquipmentStatus(EquipmentStatus expected) {
        assertThat(equipmentRepository.findById(equipmentId)
                .orElseThrow().getStatus()).isEqualTo(expected);
    }
}
