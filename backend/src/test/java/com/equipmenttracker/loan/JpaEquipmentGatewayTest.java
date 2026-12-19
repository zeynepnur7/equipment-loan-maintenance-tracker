package com.equipmenttracker.loan;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JpaEquipmentGatewayTest {

    @Mock
    private EquipmentRepository equipmentRepository;

    @InjectMocks
    private JpaEquipmentGateway equipmentGateway;

    @Test
    void shouldFindEquipmentStatusFromDatabase() {
        Equipment equipment = mock(Equipment.class);

        when(equipment.getStatus())
                .thenReturn(EquipmentStatus.AVAILABLE);

        when(equipmentRepository.findByIdForUpdate("EQ-001"))
                .thenReturn(Optional.of(equipment));

        assertThat(equipmentGateway.findStatusById("EQ-001"))
                .contains(EquipmentStatus.AVAILABLE);
    }

    @Test
    void shouldReturnEmptyForMissingEquipment() {
        when(equipmentRepository.findByIdForUpdate("EQ-999"))
                .thenReturn(Optional.empty());

        assertThat(equipmentGateway.findStatusById("EQ-999"))
                .isEmpty();
    }
    @Test
    void shouldUpdateEquipmentStatusInDatabase() {
    Equipment equipment = mock(Equipment.class);

    when(equipmentRepository.findByIdForUpdate("EQ-001"))
            .thenReturn(Optional.of(equipment));

    equipmentGateway.updateStatus(
            "EQ-001", EquipmentStatus.MAINTENANCE);

    verify(equipment).changeStatus(EquipmentStatus.MAINTENANCE);
    verify(equipmentRepository).saveAndFlush(equipment);
    }
}
