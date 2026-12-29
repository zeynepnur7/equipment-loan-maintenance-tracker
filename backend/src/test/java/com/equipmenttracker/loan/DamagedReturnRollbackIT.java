package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import com.equipmenttracker.maintenance.MaintenanceRecord;
import com.equipmenttracker.maintenance.MaintenanceRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.RepeatedTest;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@SpringBootTest
class DamagedReturnRollbackIT {

    @Autowired
    private LoanService loanService;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private InMemoryUserCategoryGateway userCategoryGateway;

    @MockitoSpyBean
    private EquipmentGateway equipmentGateway;

    @MockitoSpyBean
    private MaintenanceRepository maintenanceRepository;

    private final List<String> createdEquipmentIds = new ArrayList<>();

    private void createAvailableEquipment(String equipmentId) {
        createdEquipmentIds.add(equipmentId);
        equipmentRepository.saveAndFlush(
                new Equipment(
                        equipmentId,
                        "Test Equipment",
                        "Electronics",
                        "Test Laboratory"));
    }

    @AfterEach
    void cleanUp() {
        Mockito.reset(equipmentGateway, maintenanceRepository);
        if (createdEquipmentIds.isEmpty()) {
            return;
        }
        createdEquipmentIds.forEach(equipmentId ->
                maintenanceRepository.deleteAll(
                        maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(equipmentId)));
        loanRepository.deleteAll(
                loanRepository.findAll().stream()
                        .filter(loan -> createdEquipmentIds.contains(loan.getEquipmentId()))
                        .toList());
        equipmentRepository.deleteAllById(createdEquipmentIds);
        createdEquipmentIds.clear();
    }

    @RepeatedTest(10)
    void damagedReturn_rollsBackLoanAndMaintenanceWhenEquipmentUpdateFails() {
        String borrowerId = "STUDENT-" + UUID.randomUUID();
        String eqId = "EQ-" + UUID.randomUUID();
        LocalDate dueDate = LocalDate.now().plusDays(3);

        userCategoryGateway.register(borrowerId, UserCategory.STUDENT);
        createAvailableEquipment(eqId);

        LoanResponse created = loanService.createLoan(
                borrowerId, "BORROWER", new CreateLoanRequest(eqId, dueDate));

        doThrow(new RuntimeException("Simulated equipment update failure"))
                .when(equipmentGateway).updateStatus(eqId, EquipmentStatus.MAINTENANCE);

        assertThatThrownBy(() -> loanService.confirmReturn(
                created.loanId(),
                new ConfirmReturnRequest("DAMAGED", "Broken screen"),
                "LAB_MANAGER"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Simulated equipment update failure");

        Loan persistedLoan = loanRepository.findById(created.loanId()).orElseThrow();
        assertThat(persistedLoan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(persistedLoan.getReturnDate()).isNull();
        assertThat(persistedLoan.getReturnCondition()).isNull();

        assertThat(maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(eqId)).isEmpty();

        Equipment persistedEquipment = equipmentRepository.findById(eqId).orElseThrow();
        assertThat(persistedEquipment.getStatus()).isEqualTo(EquipmentStatus.LOANED);
    }

    @RepeatedTest(10)
    void damagedReturn_rollsBackLoanWhenMaintenancePersistenceFails() {
        String borrowerId = "STUDENT-" + UUID.randomUUID();
        String eqId = "EQ-" + UUID.randomUUID();
        LocalDate dueDate = LocalDate.now().plusDays(3);

        userCategoryGateway.register(borrowerId, UserCategory.STUDENT);
        createAvailableEquipment(eqId);

        LoanResponse created = loanService.createLoan(
                borrowerId, "BORROWER", new CreateLoanRequest(eqId, dueDate));

        doThrow(new RuntimeException("Simulated maintenance save failure"))
                .when(maintenanceRepository).saveAndFlush(any(MaintenanceRecord.class));

        assertThatThrownBy(() -> loanService.confirmReturn(
                created.loanId(),
                new ConfirmReturnRequest("DAMAGED", "Broken connector"),
                "LAB_MANAGER"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Simulated maintenance save failure");

        Loan persistedLoan = loanRepository.findById(created.loanId()).orElseThrow();
        assertThat(persistedLoan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(persistedLoan.getReturnDate()).isNull();
        assertThat(persistedLoan.getReturnCondition()).isNull();

        assertThat(maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc(eqId)).isEmpty();

        Equipment persistedEquipment = equipmentRepository.findById(eqId).orElseThrow();
        assertThat(persistedEquipment.getStatus()).isEqualTo(EquipmentStatus.LOANED);
    }
}
