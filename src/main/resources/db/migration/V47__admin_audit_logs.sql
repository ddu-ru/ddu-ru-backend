CREATE TABLE admin_audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_user_id BIGINT NOT NULL,
    action VARCHAR(64) NOT NULL,
    target_type VARCHAR(64) NOT NULL,
    target_id BIGINT NULL,
    before_value JSON NULL,
    after_value JSON NULL,
    created_at DATETIME(6) NOT NULL,
    INDEX idx_admin_audit_actor_created (actor_user_id, created_at),
    INDEX idx_admin_audit_target_created (target_type, target_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
