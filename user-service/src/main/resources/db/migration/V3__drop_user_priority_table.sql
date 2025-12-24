-- Migration Script: Drop user_priority table (redundant with category_weights JSONB)
-- Date: 2025-12-25
-- Description: Remove user_priority table as data has been migrated to user_preferences.category_weights

-- Drop the user_priority table and its index
-- Data has already been migrated to user_preferences.category_weights via V2 migration
DROP TABLE IF EXISTS user_priority;

-- The table had the following structure (for reference):
-- - id (BIGSERIAL PRIMARY KEY)
-- - user_id (BIGINT NOT NULL, FK to users)
-- - category (VARCHAR(100) NOT NULL)
-- - weight (DOUBLE PRECISION NOT NULL)
-- - created_at (TIMESTAMP NOT NULL)
-- - last_updated (TIMESTAMP NOT NULL)
-- - INDEX idx_user_priority_user ON (user_id)

-- Rollback script (if needed - requires recreating table from scratch):
-- CREATE TABLE user_priority (
--     id BIGSERIAL PRIMARY KEY,
--     user_id BIGINT NOT NULL,
--     category VARCHAR(100) NOT NULL,
--     weight DOUBLE PRECISION NOT NULL,
--     created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
--     last_updated TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
--     CONSTRAINT fk_user_priority_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
-- );
-- CREATE INDEX idx_user_priority_user ON user_priority(user_id);

