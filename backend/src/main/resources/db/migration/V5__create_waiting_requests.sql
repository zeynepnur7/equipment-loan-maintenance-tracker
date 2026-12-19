CREATE TABLE waiting_requests (
                                  waiting_request_id VARCHAR(36) PRIMARY KEY,
                                  equipment_id VARCHAR(255) NOT NULL,
                                  borrower_id VARCHAR(255) NOT NULL,
                                  status VARCHAR(32) NOT NULL,
                                  created_at TIMESTAMP NOT NULL
);

CREATE UNIQUE INDEX uq_open_waiting_request_per_user_equipment
    ON waiting_requests (equipment_id, borrower_id)
    WHERE status = 'OPEN';