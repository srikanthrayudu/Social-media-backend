-- Migration Script: Add quota columns to users table
-- Date: 2025-12-25
-- Description: Add max_posts_quota and max_reels_quota columns with default value of 2000

-- Add max_posts_quota column with default value
ALTER TABLE users
ADD COLUMN IF NOT EXISTS max_posts_quota BIGINT DEFAULT 2000 NOT NULL;

-- Add max_reels_quota column with default value
ALTER TABLE users
ADD COLUMN IF NOT EXISTS max_reels_quota BIGINT DEFAULT 2000 NOT NULL;

-- Update existing users to have quota values (in case column exists but is NULL)
UPDATE users
SET max_posts_quota = 2000
WHERE max_posts_quota IS NULL;

UPDATE users
SET max_reels_quota = 2000
WHERE max_reels_quota IS NULL;

-- Verify migration
SELECT
    COUNT(*) as total_users,
    COUNT(CASE WHEN max_posts_quota = 2000 THEN 1 END) as users_with_posts_quota,
    COUNT(CASE WHEN max_reels_quota = 2000 THEN 1 END) as users_with_reels_quota
FROM users;

-- Sample check
SELECT
    id,
    username,
    posts_count,
    max_posts_quota,
    reels_count,
    max_reels_quota,
    (max_posts_quota - COALESCE(posts_count, 0)) as remaining_posts,
    (max_reels_quota - COALESCE(reels_count, 0)) as remaining_reels
FROM users
LIMIT 5;

-- Rollback script (if needed):
-- ALTER TABLE users DROP COLUMN IF EXISTS max_posts_quota;
-- ALTER TABLE users DROP COLUMN IF EXISTS max_reels_quota;

