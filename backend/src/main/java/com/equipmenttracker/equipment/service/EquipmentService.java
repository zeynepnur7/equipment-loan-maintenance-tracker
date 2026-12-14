package com.equipmenttracker.equipment.service;

import org.springframework.stereotype.Service;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.repository.EquipmentRepository;

@Service
public class EquipmentService {

    private final EquipmentRepository repository;

    public EquipmentService(EquipmentRepository repository) {
        this.repository = repository;
    }

    public Equipment create(CreateEquipmentRequest request) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}
