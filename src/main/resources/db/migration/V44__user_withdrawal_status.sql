ALTER TABLE users
    ADD COLUMN status ENUM ('ACTIVE', 'WITHDRAWN') NOT NULL DEFAULT 'ACTIVE' AFTER role,
    ADD COLUMN withdrawn_at DATETIME(6) NULL AFTER status,
    ADD CONSTRAINT chk_users_withdrawal_state CHECK (
        (status = 'ACTIVE' AND withdrawn_at IS NULL)
            OR (status = 'WITHDRAWN' AND withdrawn_at IS NOT NULL)
    );

CREATE INDEX idx_users_oauth_status ON users (oauth_id, oauth_type, status);
