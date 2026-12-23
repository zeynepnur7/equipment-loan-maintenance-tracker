package com.equipmenttracker.equipment.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;
import com.equipmenttracker.loan.LoanRepository;
import com.equipmenttracker.loan.LoanStatus;
import com.equipmenttracker.loan.LoanException;
import com.equipmenttracker.maintenance.MaintenanceRecord;
import com.equipmenttracker.maintenance.MaintenanceRepository;

/**
 * EQ-13: permanent deletion rules (AC-EQ-15; SR-EQ-25, SR-EQ-28; BR-EQ-03).
 */
@ExtendWith(MockitoExtension.class)
class EquipmentDeletionServiceTest {

    @Mock
    private EquipmentRepository equipmentRepository;

    @Mock
    private MaintenanceRepository maintenanceRepository;

    @Mock
    private LoanRepository loanRepository;

    @InjectMocks
    private EquipmentDeletionService service;

    private static Equipment equipmentWithStatus(EquipmentStatus status) {
        Equipment equipment = new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2");
        ReflectionTestUtils.setField(equipment, "status", status);
        return equipment;
    }

    @Test
    void deleteRejectsEquipmentWithMaintenanceHistory() { // AC-EQ-15, SR-EQ-25
        Equipment equipment = equipmentWithStatus(EquipmentStatus.AVAILABLE);
        when(equipmentRepository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(equipment));
        when(maintenanceRepository.findByEquipmentIdOrderByCreatedAtDesc("EQ-001"))
                .thenReturn(List.of(new MaintenanceRecord("EQ-001", "Broken display")));

        assertThatThrownBy(() -> service.delete("EQ-001", "LAB_MANAGER"))
                .isInstanceOf(EquipmentDeletionNotAllowedException.class)
                .hasMessageContaining("maintenance history");

        verify(equipmentRepository, never()).delete(any());
    }

    @Test
    void deleteRejectsEquipmentWithLoanHistory() { // BR-EQ-03
        Equipment equipment = equipmentWithStatus(EquipmentStatus.AVAILABLE);
        when(equipmentRepository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(equipment));
        when(loanRepository.existsByEquipmentIdAndStatusIn(
                "EQ-001", EnumSet.allOf(LoanStatus.class))).thenReturn(true);

        assertThatThrownBy(() -> service.delete("EQ-001", "LAB_MANAGER"))
                .isInstanceOf(EquipmentDeletionNotAllowedException.class)
                .hasMessageContaining("loan history");

        verify(equipmentRepository, never()).delete(any());
    }
        
    @ParameterizedTest
    @EnumSource(value = EquipmentStatus.class, names = {"MAINTENANCE", "LOANED"})
    void deleteRejectsEquipmentThatIsNotAvailable(EquipmentStatus status) { // BR-EQ-03
        Equipment equipment = equipmentWithStatus(status);
        when(equipmentRepository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(equipment));

        assertThatThrownBy(() -> service.delete("EQ-001","LAB_MANAGER"))
                .isInstanceOf(EquipmentDeletionNotAllowedException.class)
                .hasMessageContaining("Available");

        verify(equipmentRepository, never()).delete(any());
    }
    
    @Test
    void deleteRejectsRetiredEquipment() { // SR-EQ-28
        Equipment equipment = equipmentWithStatus(EquipmentStatus.RETIRED);
        when(equipmentRepository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(equipment));

        assertThatThrownBy(() -> service.delete("EQ-001", "LAB_MANAGER"))
                .isInstanceOf(EquipmentDeletionNotAllowedException.class)
                .hasMessageContaining("Retired");

        verify(equipmentRepository, never()).delete(any());
        verifyNoInteractions(maintenanceRepository);
    }

    @Test
    void deleteRejectsUnknownEquipment() {
        when(equipmentRepository.findByIdForUpdate("EQ-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete("EQ-404", "LAB_MANAGER"))
                .isInstanceOf(EquipmentNotFoundException.class)
                .hasMessageContaining("EQ-404");

        verify(equipmentRepository, never()).delete(any());
    }

    @Test
    void deleteRemovesEquipmentWithoutHistory() { // assumption: not retired, no history
        Equipment equipment = equipmentWithStatus(EquipmentStatus.AVAILABLE);
        when(equipmentRepository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(equipment));

        service.delete("EQ-001", "LAB_MANAGER");

        verify(equipmentRepository).delete(equipment);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"BORROWER", "TECHNICIAN"})
    void deleteRejectsUsersWhoAreNotLabManagers(String role) { // SR-EQ-21
        assertThatThrownBy(() -> service.delete("EQ-001", role))
                .isInstanceOf(LoanException.class)
                .hasMessageContaining("Laboratory Managers");

        verifyNoInteractions(equipmentRepository);
    }
}