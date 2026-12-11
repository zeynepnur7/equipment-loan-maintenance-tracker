package com.equipmenttracker.equipment;

import static com.equipmenttracker.equipment.EquipmentStatus.AVAILABLE;
import static com.equipmenttracker.equipment.EquipmentStatus.LOANED;
import static com.equipmenttracker.equipment.EquipmentStatus.MAINTENANCE;
import static com.equipmenttracker.equipment.EquipmentStatus.RETIRED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * TDD-01: equipment state-transition table (EQ-08, transitions T-01 to T-07).
 */
class EquipmentStatusTransitionsTest {

    private static final Set<String> VALID = Set.of(
            "AVAILABLE->LOANED",
            "LOANED->AVAILABLE",
            "LOANED->MAINTENANCE",
            "AVAILABLE->MAINTENANCE",
            "MAINTENANCE->AVAILABLE",
            "AVAILABLE->RETIRED",
            "MAINTENANCE->RETIRED");

    @ParameterizedTest(name = "{0}: {1} to {2} is accepted")
    @CsvSource({
        "T-01, AVAILABLE, LOANED",
        "T-02, LOANED, AVAILABLE",
        "T-03, LOANED, MAINTENANCE",
        "T-04, AVAILABLE, MAINTENANCE",
        "T-05, MAINTENANCE, AVAILABLE",
        "T-06, AVAILABLE, RETIRED",
        "T-07, MAINTENANCE, RETIRED"
    })
    void validTransitionsAreAccepted(String id, EquipmentStatus from, EquipmentStatus to) {
        assertThat(EquipmentStatusTransitions.isValid(from, to)).isTrue();
    }

    @Test
    void everyTransitionNotInTheTableIsRejected() {
        for (EquipmentStatus from : EquipmentStatus.values()) {
            for (EquipmentStatus to : EquipmentStatus.values()) {
                if (!VALID.contains(from + "->" + to)) {
                    assertThat(EquipmentStatusTransitions.isValid(from, to))
                            .as("%s to %s must be rejected", from, to)
                            .isFalse();
                }
            }
        }
    }

    @Test
    void retiredIsFinal() {
        for (EquipmentStatus to : EquipmentStatus.values()) {
            assertThat(EquipmentStatusTransitions.isValid(RETIRED, to))
                    .as("RETIRED to %s must be rejected", to)
                    .isFalse();
        }
    }

    @Test
    void loanedEquipmentCannotBeRetiredDirectly() {
        assertThat(EquipmentStatusTransitions.isValid(LOANED, RETIRED)).isFalse();
    }
        @Test
    void invalidTransitionIsRejectedWithClearMessage() {
        assertThatThrownBy(() -> EquipmentStatusTransitions.validate(LOANED, RETIRED))
                .isInstanceOf(InvalidStatusTransitionException.class)
                .hasMessageContaining("LOANED")
                .hasMessageContaining("RETIRED");
    }

    @Test
    void validTransitionDoesNotThrow() {
        assertThatCode(() -> EquipmentStatusTransitions.validate(AVAILABLE, LOANED))
                .doesNotThrowAnyException();
    }

    @Test
    void nullStatusIsRejected() {
        assertThatThrownBy(() -> EquipmentStatusTransitions.isValid(null, AVAILABLE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> EquipmentStatusTransitions.isValid(AVAILABLE, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
        @Test
    void validateRejectsNullStatus() {
        assertThatThrownBy(() -> EquipmentStatusTransitions.validate(null, AVAILABLE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> EquipmentStatusTransitions.validate(AVAILABLE, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}