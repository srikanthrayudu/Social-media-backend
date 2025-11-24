-- Database Migration for Auth Service Security Enhancements
-- Version: 2.0
-- Date: 2025-11-24

-- Add security fields to userapp table
ALTER TABLE userapp
    ADD COLUMN IF NOT EXISTS account_locked BOOLEAN NOT NULL DEFAULT false,
    ADD COLUMN IF NOT EXISTS locked_until TIMESTAMP,
    ADD COLUMN IF NOT EXISTS failed_login_attempts INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS last_login_at TIMESTAMP,
    ADD COLUMN IF NOT EXISTS last_password_change TIMESTAMP,
    ADD COLUMN IF NOT EXISTS password_expiry_date TIMESTAMP,
    ADD COLUMN IF NOT EXISTS mfa_enabled BOOLEAN NOT NULL DEFAULT false,
    ADD COLUMN IF NOT EXISTS mfa_secret VARCHAR(32);

-- Add indexes to userapp for performance
CREATE INDEX IF NOT EXISTS idx_userapp_username ON userapp(username);
CREATE INDEX IF NOT EXISTS idx_userapp_email ON userapp(email);
CREATE INDEX IF NOT EXISTS idx_userapp_auth_user_id ON userapp(auth_user_id);

-- Increase username column length if needed
ALTER TABLE userapp ALTER COLUMN username TYPE VARCHAR(50);
ALTER TABLE userapp ALTER COLUMN email TYPE VARCHAR(255);
ALTER TABLE userapp ALTER COLUMN password_hash TYPE VARCHAR(60);

-- Create login_attempt table
CREATE TABLE IF NOT EXISTS login_attempt (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    ip_address VARCHAR(45),
    successful BOOLEAN NOT NULL,
    failure_reason VARCHAR(50),
    user_agent VARCHAR(512),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_login_attempt_username ON login_attempt(username);
CREATE INDEX IF NOT EXISTS idx_login_attempt_ip_address ON login_attempt(ip_address);
CREATE INDEX IF NOT EXISTS idx_login_attempt_created_at ON login_attempt(created_at);

-- Create password_history table
CREATE TABLE IF NOT EXISTS password_history (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    password_hash VARCHAR(60) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_password_history_user_id ON password_history(user_id);
CREATE INDEX IF NOT EXISTS idx_password_history_created_at ON password_history(created_at);

-- Create user_session table
CREATE TABLE IF NOT EXISTS user_session (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    ip_address VARCHAR(45),
    user_agent VARCHAR(512),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_activity TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT false,
    revoked_at TIMESTAMP,
    revoke_reason VARCHAR(50)
);

CREATE INDEX IF NOT EXISTS idx_user_session_user_id ON user_session(user_id);
CREATE INDEX IF NOT EXISTS idx_user_session_token_hash ON user_session(token_hash);
CREATE INDEX IF NOT EXISTS idx_user_session_expires_at ON user_session(expires_at);

-- Update existing users to have password expiry dates (90 days from now)
UPDATE userapp
SET password_expiry_date = CURRENT_TIMESTAMP + INTERVAL '90 days',
    last_password_change = created_at
WHERE password_hash IS NOT NULL
  AND password_expiry_date IS NULL;

-- Create function to cleanup old audit logs (optional, can be run manually)
CREATE OR REPLACE FUNCTION cleanup_old_login_attempts(retention_days INTEGER DEFAULT 90)
RETURNS INTEGER AS $$
DECLARE
    deleted_count INTEGER;
BEGIN
    DELETE FROM login_attempt
    WHERE created_at < CURRENT_TIMESTAMP - (retention_days || ' days')::INTERVAL;
    GET DIAGNOSTICS deleted_count = ROW_COUNT;
    RETURN deleted_count;
END;
$$ LANGUAGE plpgsql;

-- Create function to cleanup expired sessions
CREATE OR REPLACE FUNCTION cleanup_expired_sessions(retention_days INTEGER DEFAULT 30)
RETURNS INTEGER AS $$
DECLARE
    deleted_count INTEGER;
BEGIN
    DELETE FROM user_session
    WHERE (expires_at < CURRENT_TIMESTAMP - (retention_days || ' days')::INTERVAL)
       OR (revoked = true AND revoked_at < CURRENT_TIMESTAMP - (retention_days || ' days')::INTERVAL);
    GET DIAGNOSTICS deleted_count = ROW_COUNT;
    RETURN deleted_count;
END;
$$ LANGUAGE plpgsql;

-- Grant necessary permissions (adjust based on your setup)
-- GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO auth_service_user;
-- GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO auth_service_user;

-- Verify migration
SELECT 'Migration completed successfully!' AS status,
       (SELECT COUNT(*) FROM information_schema.tables WHERE table_name IN ('login_attempt', 'password_history', 'user_session')) AS new_tables_count,
       (SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'userapp' AND column_name IN ('account_locked', 'mfa_enabled')) AS new_columns_count;

