package com.equipmenttracker.equipment.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.equipmenttracker.equipment.InvalidStatusTransitionException;
import com.equipmenttracker.equipment.service.DuplicateEquipmentException;
import com.equipmenttracker.equipment.service.EquipmentDeletionNotAllowedException;
import com.equipmenttracker.equipment.service.EquipmentNotFoundException;
import com.equipmenttracker.equipment.service.InvalidEquipmentException;
import com.equipmenttracker.loan.LoanException;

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

    @ExceptionHandler(InvalidStatusTransitionException.class)
    public ResponseEntity<ErrorResponse> handleInvalidTransition(
            InvalidStatusTransitionException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("INVALID_EQUIPMENT_TRANSITION", ex.getMessage()));
    }

    @ExceptionHandler(LoanException.class)
    public ResponseEntity<ErrorResponse> handleLoanException(LoanException ex) {
        return ResponseEntity.status(ex.getStatus())
                .body(new ErrorResponse(ex.getCode(), ex.getMessage()));
    }

    @ExceptionHandler(EquipmentDeletionNotAllowedException.class)
    public ResponseEntity<ErrorResponse> handleDeletionNotAllowed(
            EquipmentDeletionNotAllowedException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("DELETION_NOT_ALLOWED", ex.getMessage()));
    }

    public record ErrorResponse(String code, String message) {
    }
}