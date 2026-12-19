CREATE DATABASE IF NOT EXISTS taskflow CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE taskflow;

CREATE TABLE IF NOT EXISTS users (
    id             BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    email          VARCHAR(254) NOT NULL,
    username       VARCHAR(30)  NOT NULL,
    password       VARCHAR(100) NOT NULL,
    phone_number   VARCHAR(16)  NOT NULL,
    role           VARCHAR(20)  NOT NULL,
    approved       BOOLEAN      NOT NULL DEFAULT FALSE,
    token_version  INT          NOT NULL DEFAULT 0,
    created_at     DATETIME(6)  NOT NULL,
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT ck_users_role CHECK (role IN ('EMPLOYEE', 'MANAGER')),
    INDEX idx_users_role (role)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS projects (
    id                    BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
    project_name          VARCHAR(150)  NOT NULL,
    description           VARCHAR(2000) NOT NULL,
    assigned_employee_id  BIGINT        NOT NULL,
    manager_id            BIGINT        NOT NULL,
    start_date            DATE          NOT NULL,
    deadline              DATE          NOT NULL,
    priority              VARCHAR(10)   NOT NULL,
    status                VARCHAR(20)   NOT NULL DEFAULT 'NOT_STARTED',
    created_at            DATETIME(6)   NOT NULL,
    updated_at            DATETIME(6)   NOT NULL,
    CONSTRAINT fk_projects_employee FOREIGN KEY (assigned_employee_id) REFERENCES users (id),
    CONSTRAINT fk_projects_manager FOREIGN KEY (manager_id) REFERENCES users (id),
    CONSTRAINT ck_projects_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
    CONSTRAINT ck_projects_status CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'COMPLETED')),
    CONSTRAINT ck_projects_dates CHECK (deadline >= start_date),
    INDEX idx_projects_manager_status (manager_id, status),
    INDEX idx_projects_employee_status (assigned_employee_id, status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS otp_verification (
    id                 BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id            BIGINT       NOT NULL,
    purpose            VARCHAR(20)  NOT NULL,
    otp_hash           VARCHAR(100) NOT NULL,
    challenge_hash     CHAR(64)     NULL,
    expiry_time        DATETIME(6)  NOT NULL,
    attempts           INT          NOT NULL DEFAULT 0,
    verified           BOOLEAN      NOT NULL DEFAULT FALSE,
    reset_token_hash   CHAR(64)     NULL,
    reset_token_expiry DATETIME(6)  NULL,
    created_at         DATETIME(6)  NOT NULL,
    CONSTRAINT fk_otp_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uk_otp_challenge UNIQUE (challenge_hash),
    CONSTRAINT uk_otp_reset_token UNIQUE (reset_token_hash),
    CONSTRAINT ck_otp_purpose CHECK (purpose IN ('MANAGER_LOGIN', 'PASSWORD_RESET')),
    INDEX idx_otp_user_purpose (user_id, purpose, created_at)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS manager_invitations (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    email       VARCHAR(254) NOT NULL,
    code_hash   CHAR(64)     NOT NULL,
    expires_at  DATETIME(6)  NOT NULL,
    used        BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  DATETIME(6)  NOT NULL,
    CONSTRAINT uk_invitation_code UNIQUE (code_hash),
    INDEX idx_invitation_email (email)
) ENGINE=InnoDB;
