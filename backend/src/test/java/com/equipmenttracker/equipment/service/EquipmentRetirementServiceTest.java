package com.equipmenttracker.equipment.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.EnumSet;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.InvalidStatusTransitionException;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import com.equipmenttracker.loan.LoanException;
import com.equipmenttracker.loan.LoanRepository;
import com.equipmenttracker.loan.LoanStatus;
import com.equipmenttracker.maintenance.MaintenanceRecord;
import com.equipmenttracker.maintenance.MaintenanceRepository;
import com.equipmenttracker.maintenance.MaintenanceStatus;

/**
 * EQ-13: equipment retirement (D3) - AC-EQ-13, AC-EQ-14, AC-EQ-19, AC-EQ-20.
 */
@ExtendWith(MockitoExtension.class)
class EquipmentRetirementServiceTest {

    private static final String MANAGER = "LAB_MANAGER";

    @Mock
    private EquipmentRepository equipmentRepository;

    @Mock
    private MaintenanceRepository maintenanceRepository;

    @Mock
    private LoanRepository loanRepository;

    @InjectMocks
    private EquipmentRetirementService service;


    private static Equipment equipmentWithStatus(EquipmentStatus status) {
        Equipment equipment = new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2");
        ReflectionTestUtils.setField(equipment, "status", status);
        return equipment;
    }

    @Test
    void retireChangesAvailableEquipmentToRetired() { // AC-EQ-13
        Equipment equipment = equipmentWithStatus(EquipmentStatus.AVAILABLE);
        when(equipmentRepository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(equipment));
        when(equipmentRepository.saveAndFlush(any(Equipment.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipment retired = service.retire("EQ-001", MANAGER);

        assertThat(retired.getStatus()).isEqualTo(EquipmentStatus.RETIRED);
        verify(equipmentRepository).saveAndFlush(equipment);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"BORROWER", "TECHNICIAN", "ADMIN"})
    void retireRejectsRolesOtherThanLabManager(String role) { // AC-EQ-19
        assertThatThrownBy(() -> service.retire("EQ-001", role))
                .isInstanceOfSatisfying(LoanException.class, ex -> {
                    assertThat(ex.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                    assertThat(ex.getCode()).isEqualTo("FORBIDDEN");
                });

        verifyNoInteractions(equipmentRepository, maintenanceRepository);
    }

    @Test
    void retireRejectsLoanedEquipmentAndKeepsStatus() { // AC-EQ-14
        Equipment equipment = equipmentWithStatus(EquipmentStatus.LOANED);
        when(equipmentRepository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(equipment));

        assertThatThrownBy(() -> service.retire("EQ-001", MANAGER))
                .isInstanceOf(InvalidStatusTransitionException.class);

        assertThat(equipment.getStatus()).isEqualTo(EquipmentStatus.LOANED);
        verify(equipmentRepository, never()).saveAndFlush(any());
        verifyNoInteractions(maintenanceRepository);
    }

    @Test
    void retireRejectsAlreadyRetiredEquipmentAndKeepsStatus() { // AC-EQ-20
        Equipment equipment = equipmentWithStatus(EquipmentStatus.RETIRED);
        when(equipmentRepository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(equipment));

        assertThatThrownBy(() -> service.retire("EQ-001", MANAGER))
                .isInstanceOf(InvalidStatusTransitionException.class);

        assertThat(equipment.getStatus()).isEqualTo(EquipmentStatus.RETIRED);
        verify(equipmentRepository, never()).saveAndFlush(any());
    }

    @Test
    void retireRejectsUnknownEquipment() {
        when(equipmentRepository.findByIdForUpdate("EQ-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.retire("EQ-404", MANAGER))
                .isInstanceOf(EquipmentNotFoundException.class)
                .hasMessageContaining("EQ-404");

        verify(equipmentRepository, never()).saveAndFlush(any());
    }

        @Test
    void retireFromMaintenanceClosesTheOpenMaintenanceRecord() { // AC-EQ-18, SR-EQ-27
        Equipment equipment = equipmentWithStatus(EquipmentStatus.MAINTENANCE);
        MaintenanceRecord record = new MaintenanceRecord("EQ-001", "Broken display");
        when(equipmentRepository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(equipment));
        when(maintenanceRepository.findByEquipmentIdAndStatusIn(
                "EQ-001", EnumSet.of(MaintenanceStatus.OPEN, MaintenanceStatus.IN_PROGRESS)))
                .thenReturn(Optional.of(record));
        when(equipmentRepository.saveAndFlush(any(Equipment.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipment retired = service.retire("EQ-001", MANAGER);

        assertThat(retired.getStatus()).isEqualTo(EquipmentStatus.RETIRED);
        assertThat(record.getStatus()).isEqualTo(MaintenanceStatus.CLOSED_RETIRED);
        assertThat(record.getCompletionDate()).isNotNull();
        verify(maintenanceRepository).saveAndFlush(record);
    }

    @Test
    void retireFromMaintenanceWithoutOpenRecordStillRetires() {
        Equipment equipment = equipmentWithStatus(EquipmentStatus.MAINTENANCE);
        when(equipmentRepository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(equipment));
        when(equipmentRepository.saveAndFlush(any(Equipment.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipment retired = service.retire("EQ-001", MANAGER);

        assertThat(retired.getStatus()).isEqualTo(EquipmentStatus.RETIRED);
        verify(maintenanceRepository, never()).saveAndFlush(any());
    }

    @Test
    void retireFromAvailableDoesNotTouchMaintenanceRecords() {
        Equipment equipment = equipmentWithStatus(EquipmentStatus.AVAILABLE);
        when(equipmentRepository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(equipment));
        when(equipmentRepository.saveAndFlush(any(Equipment.class))).thenAnswer(inv -> inv.getArgument(0));

        service.retire("EQ-001", MANAGER);

        verifyNoInteractions(maintenanceRepository);
    }

    @Test
    void retireRejectsEquipmentWithActiveLoanEvenIfStatusIsNotLoaned() { // SR-EQ-18, AC-EQ-14
        Equipment equipment = equipmentWithStatus(EquipmentStatus.AVAILABLE);
        when(equipmentRepository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(equipment));
        when(loanRepository.existsByEquipmentIdAndStatusIn(
                "EQ-001", EnumSet.of(LoanStatus.ACTIVE, LoanStatus.RETURN_REQUESTED)))
                .thenReturn(true);

        assertThatThrownBy(() -> service.retire("EQ-001", "LAB_MANAGER"))
                .isInstanceOf(LoanException.class)
                .hasMessageContaining("active loan");

        assertThat(equipment.getStatus()).isEqualTo(EquipmentStatus.AVAILABLE);
        verify(equipmentRepository, never()).saveAndFlush(any());
    }
}