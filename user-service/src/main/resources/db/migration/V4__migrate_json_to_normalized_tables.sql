-- Migration Script: Migrate existing JSON data to normalized tables
-- Date: 2025-12-30
-- Description: Migrate data from JSON columns to normalized relationship tables
-- Run this AFTER V3__normalize_database_schema.sql

-- ============================================================================
-- PART 1: Migrate blocked_user_ids from user_settings to user_blocks
-- ============================================================================

-- Create temporary function to extract JSON array elements
DO $$
DECLARE
    setting RECORD;
    blocked_id BIGINT;
BEGIN
    -- Iterate through user_settings that have blocked users
    FOR setting IN
        SELECT user_id, blocked_user_ids
        FROM user_settings
        WHERE blocked_user_ids IS NOT NULL
        AND blocked_user_ids != '[]'::jsonb
    LOOP
        -- Extract each blocked user ID from the JSON array
        FOR blocked_id IN
            SELECT (jsonb_array_elements_text(setting.blocked_user_ids))::bigint
        LOOP
            -- Insert into normalized table (ignore duplicates and invalid FKs)
            BEGIN
                INSERT INTO user_blocks (blocker_user_id, blocked_user_id, reason, created_at)
                VALUES (setting.user_id, blocked_id, 'Migrated from legacy JSON', CURRENT_TIMESTAMP)
                ON CONFLICT (blocker_user_id, blocked_user_id) DO NOTHING;
            EXCEPTION WHEN foreign_key_violation THEN
                -- Skip if user doesn't exist
                RAISE NOTICE 'Skipping blocked user % for user % - user not found', blocked_id, setting.user_id;
            END;
        END LOOP;
    END LOOP;
END $$;

-- ============================================================================
-- PART 2: Migrate restricted_user_ids from user_settings to user_restrictions
-- ============================================================================

DO $$
DECLARE
    setting RECORD;
    restricted_id BIGINT;
BEGIN
    FOR setting IN
        SELECT user_id, restricted_user_ids
        FROM user_settings
        WHERE restricted_user_ids IS NOT NULL
        AND restricted_user_ids != '[]'::jsonb
    LOOP
        FOR restricted_id IN
            SELECT (jsonb_array_elements_text(setting.restricted_user_ids))::bigint
        LOOP
            BEGIN
                INSERT INTO user_restrictions (restrictor_user_id, restricted_user_id, restriction_type, reason, created_at)
                VALUES (setting.user_id, restricted_id, 'COMMENT_LIMIT', 'Migrated from legacy JSON', CURRENT_TIMESTAMP)
                ON CONFLICT (restrictor_user_id, restricted_user_id) DO NOTHING;
            EXCEPTION WHEN foreign_key_violation THEN
                RAISE NOTICE 'Skipping restricted user % for user % - user not found', restricted_id, setting.user_id;
            END;
        END LOOP;
    END LOOP;
END $$;

-- ============================================================================
-- PART 3: Migrate hidden_story_user_ids from user_settings to story_hidden_from
-- ============================================================================

DO $$
DECLARE
    setting RECORD;
    hidden_id BIGINT;
BEGIN
    FOR setting IN
        SELECT user_id, hidden_story_user_ids
        FROM user_settings
        WHERE hidden_story_user_ids IS NOT NULL
        AND hidden_story_user_ids != '[]'::jsonb
    LOOP
        FOR hidden_id IN
            SELECT (jsonb_array_elements_text(setting.hidden_story_user_ids))::bigint
        LOOP
            BEGIN
                INSERT INTO story_hidden_from (owner_user_id, hidden_user_id, created_at)
                VALUES (setting.user_id, hidden_id, CURRENT_TIMESTAMP)
                ON CONFLICT (owner_user_id, hidden_user_id) DO NOTHING;
            EXCEPTION WHEN foreign_key_violation THEN
                RAISE NOTICE 'Skipping hidden user % for user % - user not found', hidden_id, setting.user_id;
            END;
        END LOOP;
    END LOOP;
END $$;

-- ============================================================================
-- PART 4: Migrate category_weights from user_preferences to user_category_weights
-- ============================================================================

DO $$
DECLARE
    pref RECORD;
    category_key TEXT;
    category_weight NUMERIC;
BEGIN
    FOR pref IN
        SELECT user_id, category_weights
        FROM user_preferences
        WHERE category_weights IS NOT NULL
        AND category_weights != '{}'::jsonb
    LOOP
        -- Extract each key-value pair from the JSONB
        FOR category_key, category_weight IN
            SELECT key, value::numeric
            FROM jsonb_each_text(pref.category_weights)
        LOOP
            BEGIN
                INSERT INTO user_category_weights (user_id, category_code, weight, interaction_count, created_at, updated_at)
                VALUES (pref.user_id, category_key, category_weight, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                ON CONFLICT (user_id, category_code)
                DO UPDATE SET weight = EXCLUDED.weight, updated_at = CURRENT_TIMESTAMP;
            EXCEPTION WHEN foreign_key_violation THEN
                RAISE NOTICE 'Skipping category weight for user % - user not found', pref.user_id;
            END;
        END LOOP;
    END LOOP;
END $$;

-- ============================================================================
-- PART 5: Migrate story_highlights from ElementCollection to normalized table
-- ============================================================================

DO $$
DECLARE
    highlight RECORD;
    sort_idx INT;
BEGIN
    FOR highlight IN
        SELECT user_id, highlight
        FROM user_story_highlights
        ORDER BY user_id
    LOOP
        -- Get next sort order for this user
        SELECT COALESCE(MAX(sort_order), -1) + 1 INTO sort_idx
        FROM user_story_highlights_normalized
        WHERE user_id = highlight.user_id;

        INSERT INTO user_story_highlights_normalized (user_id, title, sort_order, is_active, created_at, updated_at)
        VALUES (highlight.user_id, highlight.highlight, sort_idx, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
    END LOOP;
END $$;

-- ============================================================================
-- PART 6: Initialize notification settings from existing boolean flags
-- ============================================================================

DO $$
DECLARE
    setting RECORD;
BEGIN
    FOR setting IN SELECT * FROM user_settings
    LOOP
        -- LIKES notification
        INSERT INTO user_notification_settings (user_id, notification_type, is_enabled, created_at, updated_at)
        VALUES (setting.user_id, 'LIKES', setting.notify_on_likes, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
        ON CONFLICT (user_id, notification_type) DO NOTHING;

        -- COMMENTS notification
        INSERT INTO user_notification_settings (user_id, notification_type, is_enabled, created_at, updated_at)
        VALUES (setting.user_id, 'COMMENTS', setting.notify_on_comments, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
        ON CONFLICT (user_id, notification_type) DO NOTHING;

        -- FOLLOWS notification
        INSERT INTO user_notification_settings (user_id, notification_type, is_enabled, created_at, updated_at)
        VALUES (setting.user_id, 'FOLLOWS', setting.notify_on_follows, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
        ON CONFLICT (user_id, notification_type) DO NOTHING;

        -- MESSAGES notification
        INSERT INTO user_notification_settings (user_id, notification_type, is_enabled, created_at, updated_at)
        VALUES (setting.user_id, 'MESSAGES', setting.notify_on_messages, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
        ON CONFLICT (user_id, notification_type) DO NOTHING;

        -- STORY_VIEWS notification
        INSERT INTO user_notification_settings (user_id, notification_type, is_enabled, created_at, updated_at)
        VALUES (setting.user_id, 'STORY_VIEWS', setting.notify_on_story_views, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
        ON CONFLICT (user_id, notification_type) DO NOTHING;

        -- MENTIONS notification
        INSERT INTO user_notification_settings (user_id, notification_type, is_enabled, created_at, updated_at)
        VALUES (setting.user_id, 'MENTIONS', setting.notify_on_mentions, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
        ON CONFLICT (user_id, notification_type) DO NOTHING;
    END LOOP;
END $$;

-- ============================================================================
-- VERIFICATION QUERIES
-- ============================================================================

SELECT 'Migration Summary' as report;

SELECT 'user_blocks' as table_name, COUNT(*) as migrated_count FROM user_blocks
UNION ALL
SELECT 'user_restrictions', COUNT(*) FROM user_restrictions
UNION ALL
SELECT 'story_hidden_from', COUNT(*) FROM story_hidden_from
UNION ALL
SELECT 'user_category_weights', COUNT(*) FROM user_category_weights
UNION ALL
SELECT 'user_story_highlights_normalized', COUNT(*) FROM user_story_highlights_normalized
UNION ALL
SELECT 'user_notification_settings', COUNT(*) FROM user_notification_settings;

-- Compare counts with source
SELECT 'Source vs Migrated Comparison' as report;

SELECT
    'blocked_users' as data_type,
    (SELECT COUNT(*) FROM user_settings WHERE blocked_user_ids IS NOT NULL AND blocked_user_ids != '[]'::jsonb) as source_users_with_data,
    (SELECT COUNT(*) FROM user_blocks) as migrated_records;

SELECT
    'restricted_users' as data_type,
    (SELECT COUNT(*) FROM user_settings WHERE restricted_user_ids IS NOT NULL AND restricted_user_ids != '[]'::jsonb) as source_users_with_data,
    (SELECT COUNT(*) FROM user_restrictions) as migrated_records;

SELECT
    'category_weights' as data_type,
    (SELECT COUNT(*) FROM user_preferences WHERE category_weights IS NOT NULL AND category_weights != '{}'::jsonb) as source_users_with_data,
    (SELECT COUNT(DISTINCT user_id) FROM user_category_weights) as migrated_users;

