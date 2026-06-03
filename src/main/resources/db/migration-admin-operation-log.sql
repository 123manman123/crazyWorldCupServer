SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS admin_operation_log (
    id BIGINT PRIMARY KEY,
    operator_user_id BIGINT NOT NULL,
    operation_type VARCHAR(64) NOT NULL,
    target_type VARCHAR(64) NOT NULL,
    target_id BIGINT,
    content VARCHAR(500) NOT NULL,
    created_at BIGINT NOT NULL DEFAULT 0,
    updated_at BIGINT NOT NULL DEFAULT 0
);
