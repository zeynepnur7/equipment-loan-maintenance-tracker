package com.equipmenttracker.equipment.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.equipmenttracker.equipment.Equipment;
import java.util.List;

import com.equipmenttracker.equipment.EquipmentStatus;

public interface EquipmentRepository extends JpaRepository<Equipment, String> {
    boolean existsBySerialNumber(String serialNumber);
    List<Equipment> findByStatus(EquipmentStatus status);
    List<Equipment> findByNameContainingIgnoreCaseOrEquipmentIdContainingIgnoreCase(
            String name, String equipmentId);

    List<Equipment> findByCategoryIgnoreCase(String category);

    List<Equipment> findByStatusAndCategoryIgnoreCase(EquipmentStatus status, String category);
    boolean existsBySerialNumberAndEquipmentIdNot(String serialNumber, String equipmentId);

}