CREATE TABLE equipment (
    equipment_id  VARCHAR(64) PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    category      VARCHAR(100) NOT NULL,
    description   TEXT,
    status        VARCHAR(32) NOT NULL,
    location      VARCHAR(255) NOT NULL,
    serial_number VARCHAR(100) UNIQUE,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT chk_equipment_name
        CHECK (TRIM(name) <> ''),

    CONSTRAINT chk_equipment_status
        CHECK (status IN ('AVAILABLE', 'LOANED', 'MAINTENANCE', 'RETIRED')),

    CONSTRAINT chk_equipment_audit_dates
        CHECK (updated_at >= created_at)
);