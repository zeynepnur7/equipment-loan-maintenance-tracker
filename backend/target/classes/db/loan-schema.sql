CREATE TABLE IF NOT EXISTS loans (
                                     loan_id VARCHAR(64) PRIMARY KEY,
    equipment_id VARCHAR(64) NOT NULL,
    borrower_id VARCHAR(64) NOT NULL,
    loan_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    status VARCHAR(32) NOT NULL,
    renewed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
    );

CREATE UNIQUE INDEX IF NOT EXISTS uq_active_loan_per_equipment
    ON loans (equipment_id)
    WHERE status IN ('ACTIVE', 'RETURN_REQUESTED');