-- V1__create_users_table.sql
-- EcoFreshFood User Service - Initial Schema (MySQL 8.0)

CREATE TABLE IF NOT EXISTS users (
    id           BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    first_name   VARCHAR(100) NOT NULL,
    last_name    VARCHAR(100) NOT NULL,
    email        VARCHAR(150) NOT NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,
    phone        VARCHAR(20),
    address      VARCHAR(300),
    role         ENUM('CUSTOMER','INSPECTOR','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
    active       TINYINT(1)   NOT NULL DEFAULT 1,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_user_role   ON users(role);
CREATE INDEX idx_user_active ON users(active);

-- Default admin user
-- password: Admin@ecofresh2024  (BCrypt $2a$12 hash)
INSERT INTO users (first_name, last_name, email, password, phone, address, role, active)
VALUES (
    'Admin',
    'EcoFresh',
    'admin@ecofreshfood.com',
    '$2a$12$k8eNiHl6Z1aJz.VOJlxMBObp5eOxHx/qkBtpaqt6Xl/r85p2VuGJu',
    '+1-555-0100',
    '100 EcoFresh Headquarters, Ciudad Verde',
    'ADMIN',
    1
);

-- Default inspector user
-- password: Inspector@2024  (BCrypt $2a$12 hash - pre-generated valid hash)
INSERT INTO users (first_name, last_name, email, password, phone, address, role, active)
VALUES (
    'Carlos',
    'Inspector',
    'inspector@ecofreshfood.com',
    '$2a$12$tQsLG3M1q2H5p9V7O8K1OeH5zU5vR1wF9yX0dA2nB8cJ4L6mE3kCi',
    '+1-555-0200',
    '200 Quality Control Dept, Ciudad Verde',
    'INSPECTOR',
    1
);
