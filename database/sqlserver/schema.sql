-- SQL Server Database Schema Creation Script
-- Software Development Document Environment (SDDE)

IF OBJECT_ID('dbo.app_configs', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.app_configs (
        config_key VARCHAR(100) PRIMARY KEY,
        config_value VARCHAR(1000) NOT NULL,
        description VARCHAR(255)
    );
END

IF OBJECT_ID('dbo.app_users', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.app_users (
        id INT IDENTITY(1,1) PRIMARY KEY,
        username VARCHAR(50) UNIQUE NOT NULL,
        password_hash VARCHAR(255) NOT NULL,
        full_name VARCHAR(100) NOT NULL,
        role VARCHAR(20) DEFAULT 'USER' NOT NULL,
        is_locked BIT DEFAULT 0 NOT NULL,
        is_ldap BIT DEFAULT 0 NOT NULL,
        failed_attempts INT DEFAULT 0 NOT NULL,
        password_expiry_date DATETIME NOT NULL,
        created_at DATETIME DEFAULT GETDATE() NOT NULL
    );
END

IF OBJECT_ID('dbo.documents', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.documents (
        id INT IDENTITY(1,1) PRIMARY KEY,
        document_id VARCHAR(20) UNIQUE NOT NULL,
        title VARCHAR(200) NOT NULL,
        description VARCHAR(1000),
        phase_number INT NOT NULL,
        version_number VARCHAR(20) DEFAULT '1.0' NOT NULL,
        document_code VARCHAR(50) UNIQUE NOT NULL,
        app_code VARCHAR(3) NOT NULL,
        file_path VARCHAR(1000),
        file_name VARCHAR(255),
        file_type VARCHAR(50),
        status VARCHAR(20) DEFAULT 'PENDING_SUBMISSION' NOT NULL,
        maker_username VARCHAR(50),
        checker_username VARCHAR(50),
        checker_comments VARCHAR(1000),
        submitted_at DATETIME,
        approved_at DATETIME,
        created_at DATETIME DEFAULT GETDATE() NOT NULL
    );
END

IF OBJECT_ID('dbo.audit_trails', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.audit_trails (
        id INT IDENTITY(1,1) PRIMARY KEY,
        username VARCHAR(50) NOT NULL,
        action VARCHAR(255) NOT NULL,
        details VARCHAR(MAX),
        timestamp DATETIME DEFAULT GETDATE() NOT NULL
    );
END

-- Seed Initial Admin Configurations
IF NOT EXISTS (SELECT 1 FROM dbo.app_configs WHERE config_key = 'APPLICATION_NAME')
    INSERT INTO dbo.app_configs (config_key, config_value, description) VALUES ('APPLICATION_NAME', 'Software Development Document Environment', 'The display name of the application');

IF NOT EXISTS (SELECT 1 FROM dbo.app_configs WHERE config_key = 'LDAP_ENABLED')
    INSERT INTO dbo.app_configs (config_key, config_value, description) VALUES ('LDAP_ENABLED', 'false', 'Whether LDAP Authentication is enabled or local DB authentication');

IF NOT EXISTS (SELECT 1 FROM dbo.app_configs WHERE config_key = 'SMS_AUTH_ENABLED')
    INSERT INTO dbo.app_configs (config_key, config_value, description) VALUES ('SMS_AUTH_ENABLED', 'false', 'Enable SMS Authentication when account is created');

IF NOT EXISTS (SELECT 1 FROM dbo.app_configs WHERE config_key = 'EMAIL_AUTH_ENABLED')
    INSERT INTO dbo.app_configs (config_key, config_value, description) VALUES ('EMAIL_AUTH_ENABLED', 'false', 'Enable Email Authentication when account is created');

IF NOT EXISTS (SELECT 1 FROM dbo.app_configs WHERE config_key = 'NOTIFY_APPROVERS_ENABLED')
    INSERT INTO dbo.app_configs (config_key, config_value, description) VALUES ('NOTIFY_APPROVERS_ENABLED', 'false', 'Notify checker/approver when a document is submitted');

IF NOT EXISTS (SELECT 1 FROM dbo.app_configs WHERE config_key = 'DEFAULT_APP_CODE')
    INSERT INTO dbo.app_configs (config_key, config_value, description) VALUES ('DEFAULT_APP_CODE', 'SDM', 'Default 3 character application code');

IF NOT EXISTS (SELECT 1 FROM dbo.app_configs WHERE config_key = 'POLLING_FOLDER')
    INSERT INTO dbo.app_configs (config_key, config_value, description) VALUES ('POLLING_FOLDER', './polling_folder', 'System polling folder directory path');

IF NOT EXISTS (SELECT 1 FROM dbo.app_configs WHERE config_key = 'POLLING_INTERVAL_SECONDS')
    INSERT INTO dbo.app_configs (config_key, config_value, description) VALUES ('POLLING_INTERVAL_SECONDS', '10', 'Polling interval for dynamic watcher');
