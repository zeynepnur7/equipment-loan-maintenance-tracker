package com.equipmenttracker.equipment.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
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
 * EQ-10: Equipment creation (AC-EQ-01, AC-EQ-04; SR-EQ-02, SR-EQ-06).
 */
@ExtendWith(MockitoExtension.class)
class EquipmentServiceTest {

    @Mock
    private EquipmentRepository repository;

    @InjectMocks
    private EquipmentService service;

    private static CreateEquipmentRequest request(String name, String category, String location) {
        return new CreateEquipmentRequest("EQ-001", name, category, location, null, "SN-001");
    }

    @Test
    void createSavesEquipmentWithGivenFields() { // AC-EQ-01
        when(repository.save(any(Equipment.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipment created = service.create(request("Arduino Uno Kit", "Electronics", "Laboratory 2"));

        assertThat(created.getEquipmentId()).isEqualTo("EQ-001");
        assertThat(created.getName()).isEqualTo("Arduino Uno Kit");
        assertThat(created.getCategory()).isEqualTo("Electronics");
        assertThat(created.getLocation()).isEqualTo("Laboratory 2");
        assertThat(created.getSerialNumber()).isEqualTo("SN-001");
        verify(repository).save(created);
    }

    @Test
    void createRejectsDuplicateEquipmentId() { // AC-EQ-02
        when(repository.existsById("EQ-001")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request("Arduino Uno Kit", "Electronics", "Laboratory 2")))
                .isInstanceOf(DuplicateEquipmentException.class)
                .hasMessageContaining("EQ-001");

        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsDuplicateSerialNumber() { // AC-EQ-03
        when(repository.existsBySerialNumber("SN-001")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request("Arduino Uno Kit", "Electronics", "Laboratory 2")))
                .isInstanceOf(DuplicateEquipmentException.class)
                .hasMessageContaining("SN-001");

        verify(repository, never()).save(any());
    }

    @Test
    void createTranslatesDatabaseConstraintViolationToDuplicateError() { // concurrent duplicate
        when(repository.save(any(Equipment.class)))
                .thenThrow(new DataIntegrityViolationException(
                        "unique constraint violated",
                        new SQLException("duplicate key value", "23505")));

        assertThatThrownBy(() -> service.create(request("Arduino Uno Kit", "Electronics", "Laboratory 2")))
                .isInstanceOf(DuplicateEquipmentException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void createDoesNotMaskOtherIntegrityViolationsAsDuplicate() {
        DataIntegrityViolationException notNullViolation = new DataIntegrityViolationException(
                "not-null constraint violated",
                new SQLException("null value in column", "23502"));
        when(repository.save(any(Equipment.class))).thenThrow(notNullViolation);

        assertThatThrownBy(() -> service.create(request("Arduino Uno Kit", "Electronics", "Laboratory 2")))
                .isSameAs(notNullViolation);
    }


    @Test
    void createSkipsSerialNumberCheckWhenSerialNumberIsMissing() { // serial number is optional
        when(repository.save(any(Equipment.class))).thenAnswer(inv -> inv.getArgument(0));

        service.create(new CreateEquipmentRequest(
                "EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2", null, null));

        verify(repository, never()).existsBySerialNumber(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "  " })
    void createStoresBlankSerialNumberAsNull(String serialNumber) {
        when(repository.save(any(Equipment.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipment created = service.create(new CreateEquipmentRequest(
                "EQ-001", "Arduino Uno Kit", "Electronics", "Laboratory 2", null, serialNumber));

        assertThat(created.getSerialNumber()).isNull();
    }

    static Stream<Arguments> missingRequiredFields() {
        return Stream.of(
                Arguments.of(request(null, "Electronics", "Laboratory 2"), "name"),
                Arguments.of(request("  ", "Electronics", "Laboratory 2"), "name"),
                Arguments.of(request("Arduino Uno Kit", null, "Laboratory 2"), "category"),
                Arguments.of(request("Arduino Uno Kit", "  ", "Laboratory 2"), "category"),
                Arguments.of(request("Arduino Uno Kit", "Electronics", null), "location"),
                Arguments.of(request("Arduino Uno Kit", "Electronics", "  "), "location"));
    }

    @ParameterizedTest
    @MethodSource("missingRequiredFields")
    void createRejectsMissingRequiredFields(CreateEquipmentRequest request, String field) { // AC-EQ-04
        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(InvalidEquipmentException.class)
                .hasMessageContaining(field);

        verifyNoInteractions(repository);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "  " })
    void createRejectsMissingEquipmentId(String equipmentId) { // SR-EQ-06
        CreateEquipmentRequest request = new CreateEquipmentRequest(
                equipmentId, "Arduino Uno Kit", "Electronics", "Laboratory 2", null, "SN-001");

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(InvalidEquipmentException.class)
                .hasMessageContaining("equipmentId");

        verifyNoInteractions(repository);
    }
}