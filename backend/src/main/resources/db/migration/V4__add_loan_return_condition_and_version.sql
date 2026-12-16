ALTER TABLE loans
    ADD COLUMN return_condition VARCHAR(16),
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE loans
    ADD CONSTRAINT chk_loans_return_condition
        CHECK (return_condition IS NULL OR return_condition IN ('GOOD', 'DAMAGED'));