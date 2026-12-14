-- ===================================================================
-- TraceTest AI - Phase 1 Safe Database Migration
-- Target Database: tracetest_ai_db (MySQL 8.0)
-- Safety Rules:
--   - Non-destructive: NEVER drops or truncates existing tables.
--   - Preserves all existing rows in test_cases, test_executions, and bugs.
--   - Idempotent: Safe to inspect and verify constraints.
-- ===================================================================

USE tracetest_ai_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(120) NOT NULL,
    password VARCHAR(120) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role ENUM('ROLE_ADMIN', 'ROLE_AUTHOR', 'ROLE_USER') NOT NULL DEFAULT 'ROLE_USER',
    enabled BIT(1) NOT NULL DEFAULT b'1',
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
