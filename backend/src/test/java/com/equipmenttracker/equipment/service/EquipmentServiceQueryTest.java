package com.equipmenttracker.equipment.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;

/**
 * EQ-11: Equipment viewing, searching and filtering (AC-EQ-05 to AC-EQ-08).
 */
@ExtendWith(MockitoExtension.class)
class EquipmentServiceQueryTest {

    @Mock
    private EquipmentRepository repository;

    @InjectMocks
    private EquipmentService service;

    @Test
    void getByIdReturnsEquipment() { // AC-EQ-05
        Equipment equipment = new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2");
        when(repository.findById("EQ-001")).thenReturn(Optional.of(equipment));

        assertThat(service.getById("EQ-001")).isSameAs(equipment);
    }

    @Test
    void getByIdRejectsUnknownId() { // AC-EQ-05
        when(repository.findById("EQ-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById("EQ-404"))
                .isInstanceOf(EquipmentNotFoundException.class)
                .hasMessageContaining("EQ-404");
    }

    @Test
    void listAvailableReturnsEquipmentWithAvailableStatus() { // AC-EQ-06
        Equipment equipment = new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2");
        when(repository.findByStatus(EquipmentStatus.AVAILABLE)).thenReturn(List.of(equipment));

        assertThat(service.listAvailable()).containsExactly(equipment);
    }

    @Test
    void searchMatchesNameOrIdIgnoringSurroundingSpaces() { // AC-EQ-07
        Equipment equipment = new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2");
        when(repository.findByNameContainingIgnoreCaseOrEquipmentIdContainingIgnoreCase("arduino", "arduino"))
                .thenReturn(List.of(equipment));

        assertThat(service.search("  arduino  ")).containsExactly(equipment);
    }

    @Test
    void searchByEquipmentId() { // AC-EQ-07
        Equipment equipment = new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2");
        when(repository.findByNameContainingIgnoreCaseOrEquipmentIdContainingIgnoreCase("EQ-001", "EQ-001"))
                .thenReturn(List.of(equipment));

        assertThat(service.search("EQ-001")).containsExactly(equipment);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void searchWithBlankQueryReturnsAllEquipment(String query) { // AC-EQ-07
        Equipment equipment = new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2");
        when(repository.findAll()).thenReturn(List.of(equipment));

        assertThat(service.search(query)).containsExactly(equipment);
    }

        @Test
    void filterByStatusOnly() { // AC-EQ-08
        Equipment equipment = new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2");
        when(repository.findByStatus(EquipmentStatus.LOANED)).thenReturn(List.of(equipment));

        assertThat(service.filter(EquipmentStatus.LOANED, null)).containsExactly(equipment);
    }

    @Test
    void filterByCategoryOnlyTrimsTheCategory() { // AC-EQ-08
        Equipment equipment = new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2");
        when(repository.findByCategoryIgnoreCase("Electronics")).thenReturn(List.of(equipment));

        assertThat(service.filter(null, "  Electronics  ")).containsExactly(equipment);
    }

    @Test
    void filterByStatusAndCategory() { // AC-EQ-08
        Equipment equipment = new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2");
        when(repository.findByStatusAndCategoryIgnoreCase(EquipmentStatus.AVAILABLE, "Electronics"))
                .thenReturn(List.of(equipment));

        assertThat(service.filter(EquipmentStatus.AVAILABLE, "Electronics")).containsExactly(equipment);
    }

    @Test
    void filterWithoutCriteriaReturnsAllEquipment() { // AC-EQ-08
        Equipment equipment = new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2");
        when(repository.findAll()).thenReturn(List.of(equipment));

        assertThat(service.filter(null, "  ")).containsExactly(equipment);
    }
}