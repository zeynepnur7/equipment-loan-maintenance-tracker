package com.equipmenttracker.loan;

import java.time.LocalDateTime;

public record WaitingRequestResponse(
        String waitingRequestId,
        String equipmentId,
        String borrowerId,
        WaitingRequestStatus status,
        LocalDateTime createdAt
) {
    public static WaitingRequestResponse from(WaitingRequest request) {
        return new WaitingRequestResponse(
                request.getWaitingRequestId(),
                request.getEquipmentId(),
                request.getBorrowerId(),
                request.getStatus(),
                request.getCreatedAt());
    }
}