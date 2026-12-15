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
        requireText(request.equipmentId(), "equipmentId");
        requireText(request.name(), "name");
        requireText(request.category(), "category");
        requireText(request.location(), "location");

        if (repository.existsById(request.equipmentId())) {
            throw new DuplicateEquipmentException(
                "Equipment ID already exists: " + request.equipmentId());
        }

        String serialNumber = request.serialNumber();
        if (serialNumber != null && !serialNumber.isBlank()
                && repository.existsBySerialNumber(serialNumber)) {
            throw new DuplicateEquipmentException(
                    "Serial number already exists: " + serialNumber);
        }

        Equipment equipment = new Equipment(
                request.equipmentId(), request.name(), request.category(), request.location());
        equipment.setDescription(request.description());
        equipment.setSerialNumber(request.serialNumber());
        return repository.save(equipment);
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidEquipmentException("Required field is missing: " + field);
        }
    }
}

