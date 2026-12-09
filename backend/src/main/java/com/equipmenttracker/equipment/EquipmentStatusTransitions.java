package com.equipmenttracker.equipment;

import static com.equipmenttracker.equipment.EquipmentStatus.AVAILABLE;
import static com.equipmenttracker.equipment.EquipmentStatus.LOANED;
import static com.equipmenttracker.equipment.EquipmentStatus.MAINTENANCE;
import static com.equipmenttracker.equipment.EquipmentStatus.RETIRED;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Valid equipment status transitions (EQ-08, T-01 to T-07).
 * Any transition not listed here is rejected. RETIRED is final.
 */
public final class EquipmentStatusTransitions {

    private static final Map<EquipmentStatus, Set<EquipmentStatus>> ALLOWED =
            new EnumMap<>(EquipmentStatus.class);

    static {
        ALLOWED.put(AVAILABLE, EnumSet.of(LOANED, MAINTENANCE, RETIRED));
        ALLOWED.put(LOANED, EnumSet.of(AVAILABLE, MAINTENANCE));
        ALLOWED.put(MAINTENANCE, EnumSet.of(AVAILABLE, RETIRED));
        ALLOWED.put(RETIRED, EnumSet.noneOf(EquipmentStatus.class));
    }

    private EquipmentStatusTransitions() {
    }

    public static boolean isValid(EquipmentStatus from, EquipmentStatus to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Equipment status must not be null");
        }
        return ALLOWED.get(from).contains(to);
    }

    public static void validate(EquipmentStatus from, EquipmentStatus to) {
        if (!isValid(from, to)) {
            throw new InvalidStatusTransitionException(from, to);
        }
    }
}