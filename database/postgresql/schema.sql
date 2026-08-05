-- PostgreSQL Database Schema Creation Script
-- Software Development Document Environment (SDDE)

CREATE TABLE IF NOT EXISTS app_users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) DEFAULT 'USER' NOT NULL, -- ADMIN, MAKER, CHECKER
    is_locked BOOLEAN DEFAULT FALSE NOT NULL,
    is_ldap BOOLEAN DEFAULT FALSE NOT NULL,
    failed_attempts INT DEFAULT 0 NOT NULL,
    password_expiry_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS documents (
    id SERIAL PRIMARY KEY,
    document_id VARCHAR(20) UNIQUE NOT NULL, -- P101, P201, etc.
    title VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    phase_number INT NOT NULL, -- 1 to 7
    version_number VARCHAR(20) DEFAULT '1.0' NOT NULL,
    document_code VARCHAR(50) UNIQUE NOT NULL,
    app_code VARCHAR(3) NOT NULL, -- 3 character code, e.g., SDM
    file_path VARCHAR(1000),
    file_name VARCHAR(255),
    file_type VARCHAR(50),
    status VARCHAR(20) DEFAULT 'PENDING_SUBMISSION' NOT NULL, -- PENDING_SUBMISSION, PENDING_APPROVAL, APPROVED, REJECTED
    maker_username VARCHAR(50),
    checker_username VARCHAR(50),
    checker_comments VARCHAR(1000),
    submitted_at TIMESTAMP,
    approved_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS app_configs (
    config_key VARCHAR(100) PRIMARY KEY,
    config_value VARCHAR(1000) NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS audit_trails (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    action VARCHAR(255) NOT NULL,
    details TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Seed Initial Admin Configurations
INSERT INTO app_configs (config_key, config_value, description) VALUES ('APPLICATION_NAME', 'Software Development Document Environment', 'The display name of the application') ON CONFLICT (config_key) DO NOTHING;
INSERT INTO app_configs (config_key, config_value, description) VALUES ('LDAP_ENABLED', 'false', 'Whether LDAP Authentication is enabled or local DB authentication') ON CONFLICT (config_key) DO NOTHING;
INSERT INTO app_configs (config_key, config_value, description) VALUES ('SMS_AUTH_ENABLED', 'false', 'Enable SMS Authentication when account is created') ON CONFLICT (config_key) DO NOTHING;
INSERT INTO app_configs (config_key, config_value, description) VALUES ('EMAIL_AUTH_ENABLED', 'false', 'Enable Email Authentication when account is created') ON CONFLICT (config_key) DO NOTHING;
INSERT INTO app_configs (config_key, config_value, description) VALUES ('NOTIFY_APPROVERS_ENABLED', 'false', 'Notify checker/approver when a document is submitted') ON CONFLICT (config_key) DO NOTHING;
INSERT INTO app_configs (config_key, config_value, description) VALUES ('DEFAULT_APP_CODE', 'SDM', 'Default 3 character application code') ON CONFLICT (config_key) DO NOTHING;
INSERT INTO app_configs (config_key, config_value, description) VALUES ('POLLING_FOLDER', './polling_folder', 'System polling folder directory path') ON CONFLICT (config_key) DO NOTHING;
INSERT INTO app_configs (config_key, config_value, description) VALUES ('POLLING_INTERVAL_SECONDS', '10', 'Polling interval for dynamic watcher') ON CONFLICT (config_key) DO NOTHING;
