package com.equipmenttracker.maintenance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;

public interface MaintenanceRepository
        extends JpaRepository<MaintenanceRecord, String> {

    List<MaintenanceRecord> findByEquipmentIdOrderByCreatedAtDesc(
            String equipmentId);

    boolean existsByEquipmentIdAndStatusIn(
            String equipmentId,
            Collection<MaintenanceStatus> statuses);

    List<MaintenanceRecord> findByStatusIn(
            Collection<MaintenanceStatus> statuses);
}