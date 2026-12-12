CREATE TABLE maintenance_records (
    maintenance_id VARCHAR(64) PRIMARY KEY,
    equipment_id VARCHAR(64) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(32) NOT NULL,
    origin VARCHAR(32) NOT NULL,
    loan_id VARCHAR(64) UNIQUE,
    technician_id VARCHAR(64),
    start_date TIMESTAMP,
    completion_date TIMESTAMP,
    notes TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_maintenance_loan
        FOREIGN KEY (loan_id) REFERENCES loans(loan_id),

    CONSTRAINT chk_maintenance_description
        CHECK (TRIM(description) <> ''),

    CONSTRAINT chk_maintenance_status
        CHECK (status IN (
            'OPEN', 'IN_PROGRESS',
            'COMPLETED', 'CLOSED_RETIRED'
        )),

    CONSTRAINT chk_maintenance_origin
        CHECK (origin IN ('MANUAL', 'DAMAGED_RETURN')),

    CONSTRAINT chk_maintenance_origin_loan
        CHECK (
            (origin = 'MANUAL' AND loan_id IS NULL)
            OR
            (origin = 'DAMAGED_RETURN' AND loan_id IS NOT NULL)
        ),

    CONSTRAINT chk_maintenance_status_dates
        CHECK (
            (status = 'OPEN'
                AND start_date IS NULL
                AND completion_date IS NULL)
            OR
            (status = 'IN_PROGRESS'
                AND start_date IS NOT NULL
                AND completion_date IS NULL)
            OR
            (status = 'COMPLETED'
                AND start_date IS NOT NULL
                AND completion_date IS NOT NULL)
            OR
            (status = 'CLOSED_RETIRED'
                AND completion_date IS NOT NULL)
        ),

    CONSTRAINT chk_maintenance_date_order
        CHECK (
            start_date IS NULL
            OR completion_date IS NULL
            OR completion_date >= start_date
        ),

    CONSTRAINT chk_maintenance_audit_dates
        CHECK (updated_at >= created_at)
);

CREATE UNIQUE INDEX uq_maintenance_ongoing_equipment
    ON maintenance_records (equipment_id)
    WHERE status IN ('OPEN', 'IN_PROGRESS');