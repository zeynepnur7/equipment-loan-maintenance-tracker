package com.equipmenttracker.loan;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @Column(name = "loan_id", nullable = false, updatable = false)
    private String loanId;

    @Column(name = "equipment_id", nullable = false)
    private String equipmentId;

    @Column(name = "borrower_id", nullable = false)
    private String borrowerId;

    @Column(name = "loan_date", nullable = false)
    private LocalDate loanDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "return_date")
    private LocalDate returnDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private LoanStatus status;

    @Column(name = "renewed", nullable = false)
    private boolean renewed;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Loan() {
    }

    public Loan(String equipmentId, String borrowerId, LocalDate loanDate, LocalDate dueDate) {
        this.loanId = UUID.randomUUID().toString();
        this.equipmentId = equipmentId;
        this.borrowerId = borrowerId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.status = LoanStatus.ACTIVE;
        this.renewed = false;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public String getLoanId() {
        return loanId;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public String getBorrowerId() {
        return borrowerId;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public void setStatus(LoanStatus status) {
        this.status = status;
    }

    public boolean isRenewed() {
        return renewed;
    }

    public void setRenewed(boolean renewed) {
        this.renewed = renewed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void markReturnRequested() {
        if (this.status != LoanStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Cannot request return for loan in status: " + this.status);
        }
        this.status = LoanStatus.RETURN_REQUESTED;
    }

    public void markReturned(LocalDate returnDate, ReturnCondition returnCondition) {
        if (this.status != LoanStatus.ACTIVE && this.status != LoanStatus.RETURN_REQUESTED) {
            throw new IllegalStateException(
                    "Cannot confirm return for loan in status: " + this.status);
        }
        if (returnDate == null) {
            throw new IllegalArgumentException("Return date is required.");
        }
        if (returnCondition == null) {
            throw new IllegalArgumentException("Return condition is required.");
        }
        this.status = LoanStatus.RETURNED;
        this.returnDate = returnDate;
        this.returnCondition = returnCondition;
    }

    public void renew(LocalDate newDueDate) {
        if (this.status != LoanStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Cannot renew loan in status: " + this.status);
        }
        if (this.renewed) {
            throw new IllegalStateException("Loan has already been renewed.");
        }
        if (newDueDate == null || !newDueDate.isAfter(this.dueDate)) {
            throw new IllegalArgumentException(
                    "New due date must be after the current due date.");
        }
        this.dueDate = newDueDate;
        this.renewed = true;
    }

    @Enumerated(EnumType.STRING)
    @Column(name = "return_condition", length = 16)
    private ReturnCondition returnCondition;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public ReturnCondition getReturnCondition() {
        return returnCondition;
    }

    public Long getVersion() {
        return version;
    }
}