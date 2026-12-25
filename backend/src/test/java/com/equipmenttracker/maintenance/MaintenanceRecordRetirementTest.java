package com.equipmenttracker.maintenance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

/**
 * EQ-13: closing an open maintenance record when its equipment is retired
 * (AC-EQ-18, SR-EQ-27).
 */
class MaintenanceRecordRetirementTest {

    private static final LocalDateTime CLOSED_AT = LocalDateTime.of(2026, 12, 21, 10, 0);

    private static MaintenanceRecord openRecord() {
        return new MaintenanceRecord("EQ-001", "Broken display");
    }

    @Test
    void closeAsRetiredClosesOpenRecordWithCompletionDate() {
        MaintenanceRecord record = openRecord();

        record.closeAsRetired(CLOSED_AT);

        assertThat(record.getStatus()).isEqualTo(MaintenanceStatus.CLOSED_RETIRED);
        assertThat(record.getCompletionDate()).isEqualTo(CLOSED_AT);
    }

    @Test
    void closeAsRetiredRejectsAnAlreadyClosedRecord() {
        MaintenanceRecord record = openRecord();
        record.closeAsRetired(CLOSED_AT);

        assertThatThrownBy(() -> record.closeAsRetired(CLOSED_AT.plusHours(1)))
                .isInstanceOf(IllegalStateException.class);

        assertThat(record.getCompletionDate()).isEqualTo(CLOSED_AT);
    }

    @Test
    void closeAsRetiredRequiresClosingTime() {
        MaintenanceRecord record = openRecord();

        assertThatThrownBy(() -> record.closeAsRetired(null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(record.getStatus()).isEqualTo(MaintenanceStatus.OPEN);
    }
}