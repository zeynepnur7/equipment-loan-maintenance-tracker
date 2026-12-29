package com.equipmenttracker.maintenance;

import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.loan.EquipmentGateway;
import com.equipmenttracker.loan.LoanException;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;


import java.util.Optional;
import java.util.EnumSet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class MaintenanceServiceTest {

    @Mock
    private MaintenanceRepository maintenanceRepository;

    @Mock
    private EquipmentGateway equipmentGateway;

    private MaintenanceService maintenanceService;

    private final java.time.Clock clock = java.time.Clock.fixed(
            java.time.Instant.parse("2026-12-29T10:00:00Z"),
            java.time.ZoneOffset.UTC);

    @BeforeEach
    void configureService() {
        maintenanceService = new MaintenanceService(
                maintenanceRepository, equipmentGateway, clock);
    }

    @Test
    void shouldCreateManualMaintenanceForAvailableEquipment() {
        String equipmentId = "EQ-001";
        String description = "Requires inspection";

        when(equipmentGateway.findStatusById(equipmentId))
                .thenReturn(Optional.of(EquipmentStatus.AVAILABLE));

        when(maintenanceRepository.saveAndFlush(any(MaintenanceRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MaintenanceRecord result = maintenanceService.createManualMaintenance(
                equipmentId, description, "TECHNICIAN");

        assertThat(result.getEquipmentId()).isEqualTo(equipmentId);
        assertThat(result.getDescription()).isEqualTo(description);
        assertThat(result.getStatus()).isEqualTo(MaintenanceStatus.OPEN);
        assertThat(result.getOrigin()).isEqualTo(MaintenanceOrigin.MANUAL);
        assertThat(result.getLoan()).isNull();

        verify(maintenanceRepository)
                .saveAndFlush(any(MaintenanceRecord.class));

        verify(equipmentGateway)
                .updateStatus(equipmentId, EquipmentStatus.MAINTENANCE);
    }
    @ParameterizedTest
    @ValueSource(strings = {"BORROWER", "LAB_MANAGER", "ADMIN", ""})
    void shouldRejectUnauthorizedRoles(String role) {

    assertThatThrownBy(() ->
            maintenanceService.createManualMaintenance(
                    "EQ-001", "Requires inspection", role))
            .isInstanceOfSatisfying(LoanException.class, ex -> {
                assertThat(ex.getStatus())
                        .isEqualTo(HttpStatus.FORBIDDEN);
                assertThat(ex.getCode())
                        .isEqualTo("FORBIDDEN");
            });

    verifyNoInteractions(
            maintenanceRepository, equipmentGateway);
}
    @ParameterizedTest
    @EnumSource(
        value = EquipmentStatus.class,
        names = {"LOANED", "MAINTENANCE", "RETIRED"})
    void shouldRejectUnavailableEquipment(EquipmentStatus status) {

    String equipmentId = "EQ-001";

    when(equipmentGateway.findStatusById(equipmentId))
            .thenReturn(Optional.of(status));

    assertThatThrownBy(() ->
            maintenanceService.createManualMaintenance(
                    equipmentId,
                    "Requires inspection",
                    "TECHNICIAN"))
            .isInstanceOfSatisfying(LoanException.class, ex -> {
                assertThat(ex.getStatus())
                        .isEqualTo(HttpStatus.CONFLICT);
                assertThat(ex.getCode())
                        .isEqualTo("EQUIPMENT_NOT_AVAILABLE");
            });

    verifyNoInteractions(maintenanceRepository);

    verify(equipmentGateway, never())
            .updateStatus(any(), any());
}
@Test
void shouldRejectEquipmentWithOngoingMaintenance() {

    String equipmentId = "EQ-001";

    when(equipmentGateway.findStatusById(equipmentId))
            .thenReturn(Optional.of(EquipmentStatus.AVAILABLE));

    when(maintenanceRepository.existsByEquipmentIdAndStatusIn(
            equipmentId,
            EnumSet.of(
                    MaintenanceStatus.OPEN,
                    MaintenanceStatus.IN_PROGRESS)))
            .thenReturn(true);

    assertThatThrownBy(() ->
            maintenanceService.createManualMaintenance(
                    equipmentId,
                    "Requires inspection",
                    "TECHNICIAN"))
            .isInstanceOfSatisfying(LoanException.class, ex -> {
                assertThat(ex.getStatus())
                        .isEqualTo(HttpStatus.CONFLICT);
                assertThat(ex.getCode())
                        .isEqualTo("ONGOING_MAINTENANCE_EXISTS");
            });

    verify(maintenanceRepository, never())
            .saveAndFlush(any(MaintenanceRecord.class));

    verify(equipmentGateway, never())
            .updateStatus(any(), any());
}
@ParameterizedTest
@NullAndEmptySource
@ValueSource(strings = {"   "})
void shouldRejectInvalidEquipmentId(String equipmentId) {

    assertThatThrownBy(() ->
            maintenanceService.createManualMaintenance(
                    equipmentId,
                    "Requires inspection",
                    "TECHNICIAN"))
            .isInstanceOfSatisfying(LoanException.class, ex -> {
                assertThat(ex.getStatus())
                        .isEqualTo(HttpStatus.BAD_REQUEST);
            });

    verifyNoInteractions(
            maintenanceRepository, equipmentGateway);
}

@ParameterizedTest
@NullAndEmptySource
@ValueSource(strings = {"   "})
void shouldRejectInvalidDescription(String description) {

    assertThatThrownBy(() ->
            maintenanceService.createManualMaintenance(
                    "EQ-001",
                    description,
                    "TECHNICIAN"))
            .isInstanceOfSatisfying(LoanException.class, ex -> {
                assertThat(ex.getStatus())
                        .isEqualTo(HttpStatus.BAD_REQUEST);
            });

    verifyNoInteractions(
            maintenanceRepository, equipmentGateway);
}
@Test
void shouldRejectNonexistentEquipment() {

    String equipmentId = "EQ-999";

    when(equipmentGateway.findStatusById(equipmentId))
            .thenReturn(Optional.empty());

    assertThatThrownBy(() ->
            maintenanceService.createManualMaintenance(
                    equipmentId,
                    "Requires inspection",
                    "TECHNICIAN"))
            .isInstanceOfSatisfying(LoanException.class, ex -> {
                assertThat(ex.getStatus())
                        .isEqualTo(HttpStatus.NOT_FOUND);
                assertThat(ex.getCode())
                        .isEqualTo("EQUIPMENT_NOT_FOUND");
            });

    verifyNoInteractions(maintenanceRepository);

    verify(equipmentGateway, never())
            .updateStatus(any(), any());
}
}
