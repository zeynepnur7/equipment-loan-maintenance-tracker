package com.equipmenttracker.loan;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "waiting_requests")
public class WaitingRequest {

    @Id
    @Column(name = "waiting_request_id", nullable = false, updatable = false)
    private String waitingRequestId;

    @Column(name = "equipment_id", nullable = false, updatable = false)
    private String equipmentId;

    @Column(name = "borrower_id", nullable = false, updatable = false)
    private String borrowerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private WaitingRequestStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected WaitingRequest() {
    }

    public WaitingRequest(String equipmentId, String borrowerId) {
        if (equipmentId == null || equipmentId.isBlank()) {
            throw new IllegalArgumentException("Equipment ID is required.");
        }
        if (borrowerId == null || borrowerId.isBlank()) {
            throw new IllegalArgumentException("Borrower ID is required.");
        }
        this.waitingRequestId = UUID.randomUUID().toString();
        this.equipmentId = equipmentId;
        this.borrowerId = borrowerId;
        this.status = WaitingRequestStatus.OPEN;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public void close() {
        this.status = WaitingRequestStatus.CLOSED;
    }

    public String getWaitingRequestId() {
        return waitingRequestId;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public String getBorrowerId() {
        return borrowerId;
    }

    public WaitingRequestStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}