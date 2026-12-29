package com.equipmenttracker.maintenance;

import java.time.LocalDateTime;
import java.util.UUID;

import com.equipmenttracker.loan.Loan;
import com.equipmenttracker.loan.LoanStatus;

import jakarta.persistence.*;

@Entity
@Table(name = "maintenance_records")
public class MaintenanceRecord {

    @Id
    @Column(name = "maintenance_id", nullable = false,
            updatable = false, length = 64)
    private String maintenanceId;

    @Column(name = "equipment_id", nullable = false, length = 64)
    private String equipmentId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private MaintenanceStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private MaintenanceOrigin origin;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id", unique = true)
    private Loan loan;

    @Column(name = "technician_id", length = 64)
    private String technicianId;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "completion_date")
    private LocalDateTime completionDate;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false,
            updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected MaintenanceRecord() {
    }

    public MaintenanceRecord(String equipmentId, String description) {
        if (equipmentId == null || equipmentId.isBlank()) {
            throw new IllegalArgumentException(
                    "Equipment ID is required");
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "Description is required");
        }

        this.maintenanceId = UUID.randomUUID().toString();
        this.equipmentId = equipmentId;
        this.description = description;
        this.status = MaintenanceStatus.OPEN;
        this.origin = MaintenanceOrigin.MANUAL;
    }

    public static MaintenanceRecord fromDamagedReturn(
            Loan loan, String description) {

        if (loan == null) {
            throw new IllegalArgumentException(
                    "Loan is required");
        }

        if (loan.getStatus() != LoanStatus.RETURNED) {
            throw new IllegalArgumentException(
                    "Loan must be returned");
        }

        MaintenanceRecord record = new MaintenanceRecord(
                loan.getEquipmentId(), description);

        record.origin = MaintenanceOrigin.DAMAGED_RETURN;
        record.loan = loan;

        return record;
    }


    public void start(LocalDateTime startedAt, String technicianId) {
        if (status != MaintenanceStatus.OPEN) {
            throw new IllegalStateException(
                    "Only open maintenance can be started");
        }

        if (startedAt == null) {
            throw new IllegalArgumentException(
                    "Start date is required");
        }

        if (technicianId == null || technicianId.isBlank()
                || technicianId.length() > 64) {
            throw new IllegalArgumentException(
                    "Valid technician ID is required");
        }

        this.status = MaintenanceStatus.IN_PROGRESS;
        this.startDate = startedAt;
        this.technicianId = technicianId;
    }

    public void updateDetails(String description, String notes) {
        if (status != MaintenanceStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                    "Only in-progress maintenance can be updated");
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "Description is required");
        }

        this.description = description;
        this.notes = notes;
    }

    public void complete(LocalDateTime completedAt) {
        if (status != MaintenanceStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                    "Only in-progress maintenance can be completed");
        }

        if (completedAt == null || startDate == null
                || completedAt.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "Valid completion date is required");
        }

        this.status = MaintenanceStatus.COMPLETED;
        this.completionDate = completedAt;
    }

    public void closeAsRetired(LocalDateTime closedAt) {
        if (closedAt == null) {
            throw new IllegalArgumentException("Closing time is required");
        }

        if (status != MaintenanceStatus.OPEN
                && status != MaintenanceStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                    "Only an ongoing maintenance record can be closed as retired");
        }

        this.status = MaintenanceStatus.CLOSED_RETIRED;
        this.completionDate = closedAt;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public String getMaintenanceId() {
        return maintenanceId;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public String getDescription() {
        return description;
    }

    public MaintenanceStatus getStatus() {
        return status;
    }

    public MaintenanceOrigin getOrigin() {
        return origin;
    }

    public Loan getLoan() {
        return loan;
    }

    public String getTechnicianId() {
        return technicianId;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public LocalDateTime getCompletionDate() {
        return completionDate;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
