-- Migration Script: Add category_weights to user_preferences
-- Date: 2025-10-27
-- Description: Merge UserPriority (weights) into UserPreferences

-- Step 1: Add category_weights JSONB column to user_preferences
ALTER TABLE user_preferences
ADD COLUMN IF NOT EXISTS category_weights JSONB DEFAULT '{}';

-- Step 2: Migrate data from user_priority to user_preferences.category_weights
-- This aggregates all user priorities into a single JSONB object per user
UPDATE user_preferences up
SET category_weights = (
    SELECT jsonb_object_agg(category, weight)
    FROM user_priority uprior
    WHERE uprior.user_id = up.user_id
    GROUP BY uprior.user_id
)
WHERE EXISTS (
    SELECT 1 FROM user_priority uprior2
    WHERE uprior2.user_id = up.user_id
);

-- Step 3: Create index on category_weights for better query performance
CREATE INDEX IF NOT EXISTS idx_user_preferences_category_weights
ON user_preferences USING GIN (category_weights);

-- Step 4: Verify migration
-- Check row counts
SELECT 'user_preferences rows' as table_name, COUNT(*) as count FROM user_preferences
UNION ALL
SELECT 'user_priority rows' as table_name, COUNT(*) as count FROM user_priority
UNION ALL
SELECT 'preferences with weights' as table_name, COUNT(*) as count
FROM user_preferences WHERE category_weights IS NOT NULL AND category_weights != '{}';

-- Sample verification query
SELECT
    up.id,
    up.user_id,
    up.category_weights,
    (SELECT COUNT(*) FROM user_priority uprior WHERE uprior.user_id = up.user_id) as old_priority_count
FROM user_preferences up
WHERE category_weights IS NOT NULL AND category_weights != '{}'
LIMIT 5;

-- Step 5: (OPTIONAL - Run after verifying) Drop old user_priority table
-- Uncomment when ready to remove the old table
-- DROP TABLE IF EXISTS user_priority;

-- Rollback script (if needed):
-- ALTER TABLE user_preferences DROP COLUMN IF EXISTS category_weights;

