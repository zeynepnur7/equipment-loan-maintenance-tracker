package com.equipmenttracker.equipment.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.equipmenttracker.equipment.service.DuplicateEquipmentException;
import com.equipmenttracker.equipment.service.EquipmentNotFoundException;
import com.equipmenttracker.equipment.service.InvalidEquipmentException;

@RestControllerAdvice(assignableTypes = EquipmentController.class)
public class EquipmentExceptionHandler {

    @ExceptionHandler(InvalidEquipmentException.class)
    public ResponseEntity<ErrorResponse> handleInvalid(InvalidEquipmentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("INVALID_EQUIPMENT", ex.getMessage()));
    }

    @ExceptionHandler(DuplicateEquipmentException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateEquipmentException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("DUPLICATE_EQUIPMENT", ex.getMessage()));
    }

    @ExceptionHandler(EquipmentNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(EquipmentNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("EQUIPMENT_NOT_FOUND", ex.getMessage()));
    }

    public record ErrorResponse(String code, String message) {
    }
}