package com.equipmenttracker.equipment.service;

import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;

@Service
public class EquipmentService {

    private static final int MAX_ID_LENGTH = 64;
    private static final int MAX_NAME_LENGTH = 255;
    private static final int MAX_CATEGORY_LENGTH = 100;
    private static final int MAX_LOCATION_LENGTH = 255;
    private static final int MAX_SERIAL_NUMBER_LENGTH = 100;

    private final EquipmentRepository repository;

    public EquipmentService(EquipmentRepository repository) {
        this.repository = repository;
    }

    public Equipment getById(String equipmentId) {
        return repository.findById(equipmentId)
                .orElseThrow(() -> new EquipmentNotFoundException(
                        "Equipment not found: " + equipmentId));
    }

    public List<Equipment> listAvailable() {
        return repository.findByStatus(EquipmentStatus.AVAILABLE);
    }

    public List<Equipment> search(String query) {
        if (query == null || query.isBlank()) {
            return repository.findAll();
        }
        String term = query.trim();
        return repository.findByNameContainingIgnoreCaseOrEquipmentIdContainingIgnoreCase(term, term);
    }

    public List<Equipment> filter(EquipmentStatus status, String category) {
        String categoryTerm = (category == null || category.isBlank()) ? null : category.trim();

        if (status != null && categoryTerm != null) {
            return repository.findByStatusAndCategoryIgnoreCase(status, categoryTerm);
        }
        if (status != null) {
            return repository.findByStatus(status);
        }
        if (categoryTerm != null) {
            return repository.findByCategoryIgnoreCase(categoryTerm);
        }
        return repository.findAll();
    }

    @Transactional
    public Equipment update(String equipmentId, UpdateEquipmentRequest request) {
        Equipment equipment = repository.findByIdForUpdate(equipmentId)
                .orElseThrow(() -> new EquipmentNotFoundException(
                        "Equipment not found: " + equipmentId));

        requireText(request.name(), "name");
        requireText(request.category(), "category");
        requireText(request.location(), "location");

        requireMaxLength(request.name(), "name", MAX_NAME_LENGTH);
        requireMaxLength(request.category(), "category", MAX_CATEGORY_LENGTH);
        requireMaxLength(request.location(), "location", MAX_LOCATION_LENGTH);
        requireMaxLength(request.serialNumber(), "serialNumber", MAX_SERIAL_NUMBER_LENGTH);

        String serialNumber = normalizeBlankToNull(request.serialNumber());
        if (serialNumber != null
                && repository.existsBySerialNumberAndEquipmentIdNot(serialNumber, equipmentId)) {
            throw new DuplicateEquipmentException(
                    "Serial number already exists: " + serialNumber);
        }

        equipment.updateDetails(
                request.name(),
                request.category(),
                request.location(),
                request.description(),
                serialNumber);
        return saveHandlingUniqueViolation(equipment);
    }

      public Equipment create(CreateEquipmentRequest request) {
        requireText(request.equipmentId(), "equipmentId");
        requireText(request.name(), "name");
        requireText(request.category(), "category");
        requireText(request.location(), "location");

        String equipmentId = request.equipmentId().trim();

        requireMaxLength(equipmentId, "equipmentId", MAX_ID_LENGTH);
        requireMaxLength(request.name(), "name", MAX_NAME_LENGTH);
        requireMaxLength(request.category(), "category", MAX_CATEGORY_LENGTH);
        requireMaxLength(request.location(), "location", MAX_LOCATION_LENGTH);
        requireMaxLength(request.serialNumber(), "serialNumber", MAX_SERIAL_NUMBER_LENGTH);

        if (repository.existsById(equipmentId)) {
            throw new DuplicateEquipmentException(
                    "Equipment ID already exists: " + equipmentId);
        }

        String serialNumber = normalizeBlankToNull(request.serialNumber());
        if (serialNumber != null && repository.existsBySerialNumber(serialNumber)) {
            throw new DuplicateEquipmentException(
                    "Serial number already exists: " + serialNumber);
        }

        Equipment equipment = new Equipment(
                equipmentId, request.name(), request.category(), request.location());
        equipment.setDescription(request.description());
        equipment.setSerialNumber(serialNumber);

        return saveHandlingUniqueViolation(equipment);
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidEquipmentException("Required field is missing: " + field);
        }
    }
    
    private static void requireMaxLength(String value, String field, int max) {
        if (value != null && value.length() > max) {
            throw new InvalidEquipmentException(
                    "Value is too long for field " + field + " (maximum " + max + " characters)");
        }
    }
    private static String normalizeBlankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
    
    private static boolean isUniqueViolation(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException
                    && "23505".equals(sqlException.getSQLState())) {
                return true;
            }
        }
        return false;
    }

    private Equipment saveHandlingUniqueViolation(Equipment equipment) {
        try {
            Equipment saved = repository.save(equipment);
            // Flush inside the try block so constraint violations surface here
            // and not later at commit time, outside this translation.
            repository.flush();
            return saved;
        } catch (DataIntegrityViolationException e) {
            // The database constraints remain the final protection (e.g. concurrent requests).
            if (isUniqueViolation(e)) {
                throw new DuplicateEquipmentException(
                        "Equipment ID or serial number already exists", e);
            }
            throw e;
        }
    }
}

