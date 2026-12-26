package com.equipmenttracker.loan;

import com.equipmenttracker.security.AuthenticationRoles;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
            Authentication authentication,
            @Valid @RequestBody CreateLoanRequest request) {

        LoanResponse response = loanService.createLoan(
                authentication.getName(),
                AuthenticationRoles.getRole(authentication),
                request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/{loanId}/return-request")
    public ResponseEntity<LoanResponse> requestReturn(
            @PathVariable String loanId,
            Authentication authentication) {

        LoanResponse response = loanService.requestReturn(
                loanId,
                authentication.getName(),
                AuthenticationRoles.getRole(authentication));

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{loanId}/return-confirm")
    public ResponseEntity<LoanResponse> confirmReturn(
            @PathVariable String loanId,
            @Valid @RequestBody ConfirmReturnRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                loanService.confirmReturn(
                        loanId,
                        request,
                        AuthenticationRoles.getRole(authentication)));
    }

    @PostMapping("/{loanId}/renew")
    public ResponseEntity<LoanResponse> renewLoan(
            @PathVariable String loanId,
            Authentication authentication) {
        LoanResponse response = loanService.renewLoan(
                loanId,
                authentication.getName(),
                AuthenticationRoles.getRole(authentication));
        return ResponseEntity.ok(response);
    }
}