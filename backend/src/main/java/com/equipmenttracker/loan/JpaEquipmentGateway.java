package com.equipmenttracker.loan;

import com.equipmenttracker.equipment.Equipment;
import com.equipmenttracker.equipment.EquipmentStatus;
import com.equipmenttracker.equipment.repository.EquipmentRepository;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class JpaEquipmentGateway implements EquipmentGateway {

    private final EquipmentRepository equipmentRepository;

    public JpaEquipmentGateway(EquipmentRepository equipmentRepository) {
        this.equipmentRepository = equipmentRepository;
    }

    @Override
    @Transactional
    public Optional<EquipmentStatus> findStatusById(String equipmentId) {
        return equipmentRepository.findByIdForUpdate(equipmentId)
            .map(Equipment::getStatus);
    }

    @Override
    @Transactional
    public void updateStatus(String equipmentId, EquipmentStatus status) {
    Equipment equipment = equipmentRepository
            .findByIdForUpdate(equipmentId)
            .orElseThrow(() -> new LoanException(
                    HttpStatus.NOT_FOUND,
                    "EQUIPMENT_NOT_FOUND",
                    "Equipment not found."));

    equipment.changeStatus(status);
    equipmentRepository.saveAndFlush(equipment);
    }
}
