
USE tracetest_ai_db;

-- 1. Test Cases
CREATE TABLE IF NOT EXISTS test_cases (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(2000),
    module_name VARCHAR(80) NOT NULL,
    test_type VARCHAR(30) NOT NULL,
    priority VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    test_steps TEXT,
    expected_result TEXT,
    actual_result TEXT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Test Executions
CREATE TABLE IF NOT EXISTS test_executions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    test_case_id BIGINT NOT NULL,
    executed_by VARCHAR(100) NOT NULL,
    execution_status VARCHAR(30) NOT NULL,
    execution_notes TEXT,
    executed_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_test_executions_test_case
        FOREIGN KEY (test_case_id)
        REFERENCES test_cases(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Bugs
CREATE TABLE IF NOT EXISTS bugs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    test_case_id BIGINT,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    severity VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    reported_by VARCHAR(100) NOT NULL,
    reported_at DATETIME(6) NOT NULL,
    resolved_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_bugs_test_case
        FOREIGN KEY (test_case_id)
        REFERENCES test_cases(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
