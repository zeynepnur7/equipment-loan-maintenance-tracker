package com.equipmenttracker.equipment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.equipmenttracker.equipment.Equipment;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import com.equipmenttracker.equipment.EquipmentStatus;

public interface EquipmentRepository extends JpaRepository<Equipment, String> {
    boolean existsBySerialNumber(String serialNumber);
    List<Equipment> findByStatus(EquipmentStatus status);
    List<Equipment> findByNameContainingIgnoreCaseOrEquipmentIdContainingIgnoreCase(
            String name, String equipmentId);

    List<Equipment> findByCategoryIgnoreCase(String category);

    List<Equipment> findByStatusAndCategoryIgnoreCase(EquipmentStatus status, String category);
    
    boolean existsBySerialNumberAndEquipmentIdNot(String serialNumber, String equipmentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Equipment e WHERE e.equipmentId = :equipmentId")
    Optional<Equipment> findByIdForUpdate(@Param("equipmentId") String equipmentId);
}