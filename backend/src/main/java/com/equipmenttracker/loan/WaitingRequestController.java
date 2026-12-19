package com.equipmenttracker.loan;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/waiting-requests")
public class WaitingRequestController {

    private static final String ROLE_PREFIX = "ROLE_";

    private final WaitingRequestService waitingRequestService;

    public WaitingRequestController(WaitingRequestService waitingRequestService) {
        this.waitingRequestService = waitingRequestService;
    }

    @PostMapping
    public ResponseEntity<WaitingRequestResponse> createWaitingRequest(
            Authentication authentication,
            @Valid @RequestBody CreateWaitingRequest request) {
        WaitingRequestResponse response = waitingRequestService.createWaitingRequest(
                authentication.getName(),
                getRole(authentication),
                request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    private String getRole(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .filter(role -> role.startsWith(ROLE_PREFIX))
                .map(role -> role.substring(ROLE_PREFIX.length()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated user has no assigned role"));
    }
}