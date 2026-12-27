package com.equipmenttracker.equipment.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import org.mockito.junit.jupiter.MockitoExtension;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.repository.EquipmentRepository;

import java.util.Optional;

/**
 * KAN-79: field lengths follow the database columns (SR-EQ-06); too-long values
 * are rejected with InvalidEquipmentException (HTTP 400), not a database error.
 */
@ExtendWith(MockitoExtension.class)
class EquipmentServiceFieldLengthTest {

    @Mock
    private EquipmentRepository repository;

    @InjectMocks
    private EquipmentService service;

    private static CreateEquipmentRequest requestWith(String field, String value) {
        return new CreateEquipmentRequest(
                field.equals("equipmentId") ? value : "EQ-001",
                field.equals("name") ? value : "Arduino Uno Kit",
                field.equals("category") ? value : "Electronics",
                field.equals("location") ? value : "Laboratory 2",
                "Starter kit",
                field.equals("serialNumber") ? value : "SN-1");
    }

    @ParameterizedTest
    @CsvSource({
            "equipmentId,64",
            "name,255",
            "category,100",
            "location,255",
            "serialNumber,100"
    })
    void createRejectsValuesLongerThanTheDatabaseColumn(String field, int max) {
        CreateEquipmentRequest request = requestWith(field, "x".repeat(max + 1));

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(InvalidEquipmentException.class)
                .hasMessageContaining(field);

        verifyNoInteractions(repository);
    }

    @ParameterizedTest
    @CsvSource({
            "equipmentId,64",
            "name,255",
            "category,100",
            "location,255",
            "serialNumber,100"
    })
    void createAcceptsValuesWithExactlyTheMaximumLength(String field, int max) {
        when(repository.save(any(Equipment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        String value = "x".repeat(max);

        Equipment created = service.create(requestWith(field, value));

        assertThat(fieldValue(created, field)).isEqualTo(value);
        verify(repository).save(created);
    }

    @Test
    void createTrimsTheEquipmentIdBeforeCheckingAndSaving() { // SR-EQ-05, SR-EQ-06
        when(repository.save(any(Equipment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Equipment created = service.create(requestWith("equipmentId", "  EQ-001  "));

        assertThat(created.getEquipmentId()).isEqualTo("EQ-001");
        verify(repository).existsById("EQ-001");
    }

    @ParameterizedTest
    @CsvSource({
            "name,255",
            "category,100",
            "location,255",
            "serialNumber,100"
    })
    void updateRejectsValuesLongerThanTheDatabaseColumn(String field, int max) { // SR-EQ-15
        lenient().when(repository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(
                new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2")));
        String tooLong = "x".repeat(max + 1);
        UpdateEquipmentRequest request = new UpdateEquipmentRequest(
                field.equals("name") ? tooLong : "Arduino Uno Kit",
                field.equals("category") ? tooLong : "Electronics",
                field.equals("location") ? tooLong : "Laboratory 2",
                "Starter kit",
                field.equals("serialNumber") ? tooLong : "SN-1");

        assertThatThrownBy(() -> service.update("EQ-001", request))
                .isInstanceOf(InvalidEquipmentException.class)
                .hasMessageContaining(field);

        verify(repository, never()).save(any(Equipment.class));
    }
    
    private static String fieldValue(Equipment equipment, String field) {
        return switch (field) {
            case "equipmentId" -> equipment.getEquipmentId();
            case "name" -> equipment.getName();
            case "category" -> equipment.getCategory();
            case "location" -> equipment.getLocation();
            case "serialNumber" -> equipment.getSerialNumber();
            default -> throw new IllegalArgumentException(field);
        };
    }

    @Test
    void createRejectsDuplicateIdAfterTrimming() { // SR-EQ-05
        when(repository.existsById("EQ-001")).thenReturn(true);

        assertThatThrownBy(() -> service.create(requestWith("equipmentId", "  EQ-001  ")))
                .isInstanceOf(DuplicateEquipmentException.class)
                .hasMessageContaining("EQ-001");

        verify(repository, never()).save(any(Equipment.class));
    }

    @ParameterizedTest
    @CsvSource({
            "name,255",
            "category,100",
            "location,255",
            "serialNumber,100"
    })
    void updateAcceptsValuesWithExactlyTheMaximumLength(String field, int max) {
        Equipment equipment = new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2");
        when(repository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(equipment));
        when(repository.save(any(Equipment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        String value = "x".repeat(max);
        UpdateEquipmentRequest request = new UpdateEquipmentRequest(
                field.equals("name") ? value : "Arduino Uno Kit",
                field.equals("category") ? value : "Electronics",
                field.equals("location") ? value : "Laboratory 2",
                "Starter kit",
                field.equals("serialNumber") ? value : "SN-1");

        Equipment updated = service.update("EQ-001", request);

        assertThat(fieldValue(updated, field)).isEqualTo(value);
    }
}