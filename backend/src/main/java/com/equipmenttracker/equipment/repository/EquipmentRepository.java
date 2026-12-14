package com.equipmenttracker.equipment.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.equipmenttracker.equipment.Equipment;

public interface EquipmentRepository extends JpaRepository<Equipment, String> {
    boolean existsBySerialNumber(String serialNumber);
}