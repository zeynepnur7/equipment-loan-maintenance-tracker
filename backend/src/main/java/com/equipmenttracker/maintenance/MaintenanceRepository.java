package com.equipmenttracker.maintenance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MaintenanceRepository
        extends JpaRepository<MaintenanceRecord, String> {

    List<MaintenanceRecord> findByEquipmentIdOrderByCreatedAtDesc(
            String equipmentId);

    boolean existsByEquipmentIdAndStatusIn(
            String equipmentId,
            Collection<MaintenanceStatus> statuses);

    List<MaintenanceRecord> findByStatusIn(
            Collection<MaintenanceStatus> statuses);

     Optional<MaintenanceRecord> findByEquipmentIdAndStatusIn(
            String equipmentId,
            Collection<MaintenanceStatus> statuses);

    @org.springframework.data.jpa.repository.Query(
            "SELECT m.equipmentId FROM MaintenanceRecord m WHERE m.maintenanceId = :id")
    java.util.Optional<String> findEquipmentIdByMaintenanceId(
            @org.springframework.data.repository.query.Param("id") String id);

}
