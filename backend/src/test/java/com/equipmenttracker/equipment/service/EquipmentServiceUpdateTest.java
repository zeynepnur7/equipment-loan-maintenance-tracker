package com.equipmenttracker.equipment.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.repository.EquipmentRepository;

/**
 * EQ-12: Equipment update (AC-EQ-09, AC-EQ-10; SR-EQ-13 to SR-EQ-16, SR-EQ-24).
 */
@ExtendWith(MockitoExtension.class)
class EquipmentServiceUpdateTest {

    @Mock
    private EquipmentRepository repository;

    @InjectMocks
    private EquipmentService service;

    private static Equipment existingEquipment() {
        return new Equipment("EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2");
    }

    private static UpdateEquipmentRequest validRequest() {
        return new UpdateEquipmentRequest(
                "Arduino Mega Kit", "Computing", "Laboratory 3", "Extended kit", "SN-002");
    }

    @Test
    void updateChangesEditableFieldsAndKeepsEquipmentId() { // AC-EQ-09
        Equipment equipment = existingEquipment();
        when(repository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(equipment));
        when(repository.save(any(Equipment.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipment updated = service.update("EQ-001", validRequest());

        assertThat(updated.getEquipmentId()).isEqualTo("EQ-001");
        assertThat(updated.getName()).isEqualTo("Arduino Mega Kit");
        assertThat(updated.getCategory()).isEqualTo("Computing");
        assertThat(updated.getLocation()).isEqualTo("Laboratory 3");
        assertThat(updated.getDescription()).isEqualTo("Extended kit");
        assertThat(updated.getSerialNumber()).isEqualTo("SN-002");
        verify(repository).save(equipment);
    }

    @Test
    void updateRejectsUnknownEquipment() { // AC-EQ-09
        when(repository.findByIdForUpdate("EQ-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update("EQ-404", validRequest()))
                .isInstanceOf(EquipmentNotFoundException.class)
                .hasMessageContaining("EQ-404");

        verify(repository, never()).save(any());
    }

    private static UpdateEquipmentRequest request(String name, String category, String location) {
        return new UpdateEquipmentRequest(name, category, location, "Extended kit", "SN-002");
    }

    static Stream<Arguments> missingRequiredFields() {
        return Stream.of(
                Arguments.of(request(null, "Computing", "Laboratory 3"), "name"),
                Arguments.of(request("  ", "Computing", "Laboratory 3"), "name"),
                Arguments.of(request("Arduino Mega Kit", null, "Laboratory 3"), "category"),
                Arguments.of(request("Arduino Mega Kit", "  ", "Laboratory 3"), "category"),
                Arguments.of(request("Arduino Mega Kit", "Computing", null), "location"),
                Arguments.of(request("Arduino Mega Kit", "Computing", "  "), "location"));
    }

    @ParameterizedTest
    @MethodSource("missingRequiredFields")
    void updateRejectsMissingRequiredFieldsAndKeepsPreviousValues(
            UpdateEquipmentRequest request, String field) { // AC-EQ-10
        Equipment equipment = existingEquipment();
        when(repository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(equipment));

        assertThatThrownBy(() -> service.update("EQ-001", request))
                .isInstanceOf(InvalidEquipmentException.class)
                .hasMessageContaining(field);

        assertThat(equipment.getName()).isEqualTo("Arduino Uno Kit");
        assertThat(equipment.getCategory()).isEqualTo("Electronics");
        assertThat(equipment.getLocation()).isEqualTo("Laboratory 2");
        verify(repository, never()).save(any());
    }

    @Test
    void updateRejectsSerialNumberUsedByAnotherEquipment() { // SR-EQ-24
        Equipment equipment = existingEquipment();
        when(repository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(equipment));
        when(repository.existsBySerialNumberAndEquipmentIdNot("SN-002", "EQ-001")).thenReturn(true);

        assertThatThrownBy(() -> service.update("EQ-001", validRequest()))
                .isInstanceOf(DuplicateEquipmentException.class)
                .hasMessageContaining("SN-002");

        assertThat(equipment.getName()).isEqualTo("Arduino Uno Kit");
        assertThat(equipment.getSerialNumber()).isNull();
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void updateStoresBlankSerialNumberAsNull(String serialNumber) { // SR-EQ-24
        when(repository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(existingEquipment()));
        when(repository.save(any(Equipment.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipment updated = service.update("EQ-001", new UpdateEquipmentRequest(
                "Arduino Mega Kit", "Computing", "Laboratory 3", null, serialNumber));

        assertThat(updated.getSerialNumber()).isNull();
        verify(repository, never()).existsBySerialNumberAndEquipmentIdNot(any(), any());
    }

    @Test
    void updateTranslatesUniqueViolationToDuplicateError() { // concurrent duplicate serial number
        when(repository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(existingEquipment()));
        when(repository.save(any(Equipment.class)))
                .thenThrow(new DataIntegrityViolationException(
                        "unique constraint violated",
                        new SQLException("duplicate key value", "23505")));

        assertThatThrownBy(() -> service.update("EQ-001", validRequest()))
                .isInstanceOf(DuplicateEquipmentException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void updateDoesNotMaskOtherIntegrityViolationsAsDuplicate() {
        DataIntegrityViolationException notNullViolation = new DataIntegrityViolationException(
                "not-null constraint violated",
                new SQLException("null value in column", "23502"));
        when(repository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(existingEquipment()));
        when(repository.save(any(Equipment.class))).thenThrow(notNullViolation);

        assertThatThrownBy(() -> service.update("EQ-001", validRequest()))
                .isSameAs(notNullViolation);
    }

    @Test
    void updateTranslatesUniqueViolationRaisedOnFlush() { // violation surfaces when the transaction flushes
        when(repository.findByIdForUpdate("EQ-001")).thenReturn(Optional.of(existingEquipment()));
        when(repository.save(any(Equipment.class))).thenAnswer(inv -> inv.getArgument(0));
        doThrow(new DataIntegrityViolationException(
                "unique constraint violated",
                new SQLException("duplicate key value", "23505")))
                .when(repository).flush();

        assertThatThrownBy(() -> service.update("EQ-001", validRequest()))
                .isInstanceOf(DuplicateEquipmentException.class)
                .hasMessageContaining("already exists");
    }
}