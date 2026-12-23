package com.equipmenttracker.equipment.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import com.equipmenttracker.maintenance.MaintenanceRepository;
import com.equipmenttracker.maintenance.MaintenanceService;
import com.equipmenttracker.loan.Loan;
import com.equipmenttracker.loan.LoanRepository;
import com.equipmenttracker.loan.LoanStatus;

/**
 * EQ-13: deletion restrictions against the real schema (SR-EQ-25, SR-EQ-28, BR-EQ-03).
 */
@SpringBootTest
class EquipmentDeletionServiceIT {

    @Autowired
    private EquipmentDeletionService deletionService;

    @Autowired
    private EquipmentRetirementService retirementService;

    @Autowired
    private MaintenanceService maintenanceService;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private MaintenanceRepository maintenanceRepository;

    @Autowired
    private LoanRepository loanRepository;

    private Loan savedLoan;


    private final String equipmentId = "EQ-" + UUID.randomUUID();

    @AfterEach
    void cleanUp() {
        if (savedLoan != null) {
            loanRepository.delete(savedLoan);
        }
        maintenanceRepository.deleteAll(
                maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId));
        equipmentRepository.deleteById(equipmentId);
    }

    private void createAvailableEquipment() {
        equipmentRepository.saveAndFlush(
                new Equipment(equipmentId, "Test Equipment", "Electronics", "Test Laboratory"));
    }

    @Test
    void deleteRemovesEquipmentWithoutAnyHistory() {
        createAvailableEquipment();

        deletionService.delete(equipmentId,  "LAB_MANAGER");

        assertThat(equipmentRepository.findById(equipmentId)).isEmpty();
    }

    @Test
    void deleteIsRejectedForEquipmentWithMaintenanceHistoryAndRecordIsPreserved() {
        createAvailableEquipment();
        maintenanceService.createManualMaintenance(equipmentId, "Broken display", "TECHNICIAN");

        assertThatThrownBy(() -> deletionService.delete(equipmentId, "LAB_MANAGER"))
                .isInstanceOf(EquipmentDeletionNotAllowedException.class);

        assertThat(equipmentRepository.findById(equipmentId)).isPresent();
        assertThat(maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId))
                .hasSize(1);
    }

    @Test
    void deleteIsRejectedForRetiredEquipmentAndClosedRecordIsPreserved() {
        createAvailableEquipment();
        maintenanceService.createManualMaintenance(equipmentId, "Broken display", "TECHNICIAN");
        retirementService.retire(equipmentId, "LAB_MANAGER");

        assertThatThrownBy(() -> deletionService.delete(equipmentId,"LAB_MANAGER"))
                .isInstanceOf(EquipmentDeletionNotAllowedException.class);

        assertThat(equipmentRepository.findById(equipmentId)).isPresent();
        assertThat(maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId))
                .hasSize(1);
    }

    @Test
    void deleteIsRejectedForEquipmentWithLoanHistoryAndLoanIsPreserved() { // BR-EQ-03
        createAvailableEquipment();
        savedLoan = loanRepository.saveAndFlush(
                new Loan(equipmentId, "borrower-1", LocalDate.now(), LocalDate.now().plusDays(3)));

        assertThatThrownBy(() -> deletionService.delete(equipmentId,"LAB_MANAGER"))
                .isInstanceOf(EquipmentDeletionNotAllowedException.class)
                .hasMessageContaining("loan history");

        assertThat(equipmentRepository.findById(equipmentId)).isPresent();
        assertThat(loanRepository.existsByEquipmentIdAndStatusIn(
                equipmentId, EnumSet.allOf(LoanStatus.class))).isTrue();
    }
}