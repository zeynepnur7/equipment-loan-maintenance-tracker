package com.equipmenttracker.loan;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    public ResponseEntity<LoanResponse> createLoan(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("X-User-Role") String userRole,
            @Valid @RequestBody CreateLoanRequest request) {
        LoanResponse response = loanService.createLoan(userId, userRole, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{loanId}/return-request")
    public ResponseEntity<LoanResponse> requestReturn(
            @PathVariable String loanId,
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("X-User-Role") String userRole) {
        LoanResponse response = loanService.requestReturn(loanId, userId, userRole);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{loanId}/return-confirm")
    public ResponseEntity<LoanResponse> confirmReturn(
            @PathVariable String loanId,
            @RequestBody ConfirmReturnRequest request,
            @RequestHeader("X-User-Role") String userRole) {
        return ResponseEntity.ok(loanService.confirmReturn(loanId, request, userRole));
    }
}