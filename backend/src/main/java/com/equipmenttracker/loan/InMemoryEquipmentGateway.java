package com.equipmenttracker.loan;

import com.equipmenttracker.equipment.EquipmentStatus;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class InMemoryEquipmentGateway implements EquipmentGateway {

    private final Map<String, EquipmentStatus> statuses = new ConcurrentHashMap<>();

    public void register(String equipmentId, EquipmentStatus status) {
        statuses.put(equipmentId, status);
    }

    public void clear() {
        statuses.clear();
    }

    @Override
    public Optional<EquipmentStatus> findStatusById(String equipmentId) {
        return Optional.ofNullable(statuses.get(equipmentId));
    }

    @Override
    public void updateStatus(String equipmentId, EquipmentStatus newStatus) {
        statuses.put(equipmentId, newStatus);
    }
}