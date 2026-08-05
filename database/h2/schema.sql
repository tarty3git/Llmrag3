-- H2 Database Schema (Default for Dev/Demo mode)
-- Software Development Document Environment (SDDE)

CREATE TABLE IF NOT EXISTS app_users (
    id INT AUTO_INCREMENT PRIMARY KEY,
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
    id INT AUTO_INCREMENT PRIMARY KEY,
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
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    action VARCHAR(255) NOT NULL,
    details CLOB,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Seed Initial Admin Configurations
MERGE INTO app_configs (config_key, config_value, description) KEY(config_key) VALUES ('APPLICATION_NAME', 'Software Development Document Environment', 'The display name of the application');
MERGE INTO app_configs (config_key, config_value, description) KEY(config_key) VALUES ('LDAP_ENABLED', 'false', 'Whether LDAP Authentication is enabled or local DB authentication');
MERGE INTO app_configs (config_key, config_value, description) KEY(config_key) VALUES ('SMS_AUTH_ENABLED', 'false', 'Enable SMS Authentication when account is created');
MERGE INTO app_configs (config_key, config_value, description) KEY(config_key) VALUES ('EMAIL_AUTH_ENABLED', 'false', 'Enable Email Authentication when account is created');
MERGE INTO app_configs (config_key, config_value, description) KEY(config_key) VALUES ('NOTIFY_APPROVERS_ENABLED', 'false', 'Notify checker/approver when a document is submitted');
MERGE INTO app_configs (config_key, config_value, description) KEY(config_key) VALUES ('DEFAULT_APP_CODE', 'SDM', 'Default 3 character application code');
MERGE INTO app_configs (config_key, config_value, description) KEY(config_key) VALUES ('POLLING_FOLDER', './polling_folder', 'System polling folder directory path');
MERGE INTO app_configs (config_key, config_value, description) KEY(config_key) VALUES ('POLLING_INTERVAL_SECONDS', '10', 'Polling interval for dynamic watcher');
