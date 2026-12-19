package com.equipmenttracker.equipment;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "equipment")
public class Equipment {

    @Id
    @Column(name = "equipment_id")
    private String equipmentId;

    @Column(nullable = false)
    private String name;

    // String until the category list is approved by the team (OD-EQ-02)
    @Column(nullable = false)
    private String category;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EquipmentStatus status;

    @Column(nullable = false)
    private String location;

    @Column(name = "serial_number", unique = true)
    private String serialNumber;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Equipment() {
    }

    public Equipment(String equipmentId, String name, String category, String location) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.category = category;
        this.location = location;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.status = EquipmentStatus.AVAILABLE;
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public String getEquipmentId() { return equipmentId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public EquipmentStatus getStatus() { return status; }
    public String getLocation() { return location; }
    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    
    public void updateDetails(String name, String category, String location,
            String description, String serialNumber) {
        this.name = name;
        this.category = category;
        this.location = location;
        this.description = description;
        this.serialNumber = serialNumber;
    }

    public void changeStatus(EquipmentStatus newStatus) {
        EquipmentStatusTransitions.validate(this.status, newStatus);
        this.status = newStatus;
    }
}
