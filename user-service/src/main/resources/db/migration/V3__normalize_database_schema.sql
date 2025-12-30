-- Migration Script: Normalize User Service Database Schema
-- Date: 2025-12-30
-- Description: Improve database normalization, reduce redundancy, and optimize for performance

-- ============================================================================
-- PART 1: Create Lookup/Reference Tables for Normalized Data
-- ============================================================================

-- Gender lookup table
CREATE TABLE IF NOT EXISTS genders (
    id SERIAL PRIMARY KEY,
    code VARCHAR(20) UNIQUE NOT NULL,
    display_name VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO genders (code, display_name) VALUES
    ('MALE', 'Male'),
    ('FEMALE', 'Female'),
    ('NON_BINARY', 'Non-binary'),
    ('PREFER_NOT_TO_SAY', 'Prefer not to say'),
    ('OTHER', 'Other')
ON CONFLICT (code) DO NOTHING;

-- Pronouns lookup table
CREATE TABLE IF NOT EXISTS pronouns (
    id SERIAL PRIMARY KEY,
    code VARCHAR(30) UNIQUE NOT NULL,
    display_name VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO pronouns (code, display_name) VALUES
    ('HE_HIM', 'He/Him'),
    ('SHE_HER', 'She/Her'),
    ('THEY_THEM', 'They/Them'),
    ('HE_THEY', 'He/They'),
    ('SHE_THEY', 'She/They'),
    ('CUSTOM', 'Custom')
ON CONFLICT (code) DO NOTHING;

-- Two Factor Auth Method lookup table
CREATE TABLE IF NOT EXISTS two_factor_auth_methods (
    id SERIAL PRIMARY KEY,
    code VARCHAR(30) UNIQUE NOT NULL,
    display_name VARCHAR(50) NOT NULL,
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO two_factor_auth_methods (code, display_name, description) VALUES
    ('SMS', 'SMS', 'Verification code via text message'),
    ('EMAIL', 'Email', 'Verification code via email'),
    ('AUTHENTICATOR_APP', 'Authenticator App', 'TOTP via authenticator app like Google Authenticator'),
    ('PASSKEY', 'Passkey', 'Hardware security key or biometric')
ON CONFLICT (code) DO NOTHING;

-- Theme lookup table
CREATE TABLE IF NOT EXISTS themes (
    id SERIAL PRIMARY KEY,
    code VARCHAR(20) UNIQUE NOT NULL,
    display_name VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO themes (code, display_name) VALUES
    ('LIGHT', 'Light'),
    ('DARK', 'Dark'),
    ('AUTO', 'System Default'),
    ('HIGH_CONTRAST', 'High Contrast')
ON CONFLICT (code) DO NOTHING;

-- Sensitive Content Level lookup table
CREATE TABLE IF NOT EXISTS sensitive_content_levels (
    id SERIAL PRIMARY KEY,
    code VARCHAR(20) UNIQUE NOT NULL,
    display_name VARCHAR(50) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO sensitive_content_levels (code, display_name, description) VALUES
    ('LESS', 'Less', 'Show less sensitive content'),
    ('STANDARD', 'Standard', 'Default content filtering'),
    ('MORE', 'More', 'Show more content with warnings')
ON CONFLICT (code) DO NOTHING;

-- Languages lookup table
CREATE TABLE IF NOT EXISTS languages (
    id SERIAL PRIMARY KEY,
    code VARCHAR(10) UNIQUE NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    native_name VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO languages (code, display_name, native_name) VALUES
    ('en', 'English', 'English'),
    ('es', 'Spanish', 'Español'),
    ('fr', 'French', 'Français'),
    ('de', 'German', 'Deutsch'),
    ('it', 'Italian', 'Italiano'),
    ('pt', 'Portuguese', 'Português'),
    ('ru', 'Russian', 'Русский'),
    ('ja', 'Japanese', '日本語'),
    ('ko', 'Korean', '한국어'),
    ('zh', 'Chinese', '中文'),
    ('ar', 'Arabic', 'العربية'),
    ('hi', 'Hindi', 'हिन्दी')
ON CONFLICT (code) DO NOTHING;

-- Content Categories lookup table (normalized from CategoryWeights)
CREATE TABLE IF NOT EXISTS content_categories (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    description TEXT,
    icon_url VARCHAR(500),
    is_active BOOLEAN DEFAULT TRUE,
    sort_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO content_categories (code, display_name, sort_order) VALUES
    ('Photography', 'Photography', 1),
    ('Technology', 'Technology', 2),
    ('Travel', 'Travel', 3),
    ('Food', 'Food & Cooking', 4),
    ('Fashion', 'Fashion & Style', 5),
    ('Gaming', 'Gaming', 6),
    ('Sports', 'Sports & Fitness', 7),
    ('Health', 'Health & Wellness', 8),
    ('Education', 'Education', 9),
    ('ArtAndDesign', 'Art & Design', 10),
    ('Business', 'Business & Finance', 11),
    ('Music', 'Music', 12),
    ('Science', 'Science', 13),
    ('Politics', 'Politics & News', 14),
    ('Lifestyle', 'Lifestyle', 15)
ON CONFLICT (code) DO NOTHING;

-- ============================================================================
-- PART 2: Create Normalized Relationship Tables (replacing JSON arrays)
-- ============================================================================

-- User blocked relationships (replacing blockedUserIds JSON array)
CREATE TABLE IF NOT EXISTS user_blocks (
    id BIGSERIAL PRIMARY KEY,
    blocker_user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    blocked_user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    reason VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(blocker_user_id, blocked_user_id),
    CHECK (blocker_user_id != blocked_user_id)
);

CREATE INDEX IF NOT EXISTS idx_user_blocks_blocker ON user_blocks(blocker_user_id);
CREATE INDEX IF NOT EXISTS idx_user_blocks_blocked ON user_blocks(blocked_user_id);

-- User restricted relationships (replacing restrictedUserIds JSON array)
CREATE TABLE IF NOT EXISTS user_restrictions (
    id BIGSERIAL PRIMARY KEY,
    restrictor_user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    restricted_user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    restriction_type VARCHAR(50) DEFAULT 'COMMENT_LIMIT',
    reason VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(restrictor_user_id, restricted_user_id),
    CHECK (restrictor_user_id != restricted_user_id)
);

CREATE INDEX IF NOT EXISTS idx_user_restrictions_restrictor ON user_restrictions(restrictor_user_id);
CREATE INDEX IF NOT EXISTS idx_user_restrictions_restricted ON user_restrictions(restricted_user_id);

-- Story hidden from users (replacing hiddenStoryUserIds JSON array)
CREATE TABLE IF NOT EXISTS story_hidden_from (
    id BIGSERIAL PRIMARY KEY,
    owner_user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    hidden_user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(owner_user_id, hidden_user_id),
    CHECK (owner_user_id != hidden_user_id)
);

CREATE INDEX IF NOT EXISTS idx_story_hidden_owner ON story_hidden_from(owner_user_id);
CREATE INDEX IF NOT EXISTS idx_story_hidden_user ON story_hidden_from(hidden_user_id);

-- ============================================================================
-- PART 3: Normalized Category Weights Table (1NF compliant)
-- Weights are stored as percentages (0-100) and should sum to 100 per user
-- ============================================================================

-- User category weights as normalized table
CREATE TABLE IF NOT EXISTS user_category_weights (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_code VARCHAR(50) NOT NULL,
    weight DECIMAL(7,4) NOT NULL DEFAULT 6.6667 CHECK (weight >= 0 AND weight <= 100),
    interaction_count BIGINT DEFAULT 0,
    last_interaction_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, category_code)
);

-- Comment: Sum of weights for each user should equal 100
-- This is enforced at application level for flexibility

CREATE INDEX IF NOT EXISTS idx_user_category_weights_user ON user_category_weights(user_id);
CREATE INDEX IF NOT EXISTS idx_user_category_weights_category ON user_category_weights(category_code);
CREATE INDEX IF NOT EXISTS idx_user_category_weights_weight ON user_category_weights(weight DESC);

-- View to verify weights sum to 100
CREATE OR REPLACE VIEW user_category_weights_validation AS
SELECT
    user_id,
    SUM(weight) as total_weight,
    COUNT(*) as category_count,
    CASE WHEN ABS(SUM(weight) - 100) < 0.01 THEN 'VALID' ELSE 'INVALID' END as validation_status
FROM user_category_weights
GROUP BY user_id;

-- ============================================================================
-- PART 4: Story Highlights Normalized Table (replacing ElementCollection)
-- ============================================================================

CREATE TABLE IF NOT EXISTS user_story_highlights_normalized (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(100) NOT NULL,
    cover_image_url VARCHAR(1000),
    sort_order INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_story_highlights_user ON user_story_highlights_normalized(user_id);
CREATE INDEX IF NOT EXISTS idx_story_highlights_active ON user_story_highlights_normalized(user_id, is_active);

-- ============================================================================
-- PART 5: Notification Settings Normalized (replacing multiple boolean flags)
-- ============================================================================

-- Notification types lookup
CREATE TABLE IF NOT EXISTS notification_types (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    description TEXT,
    category VARCHAR(50), -- 'PUSH', 'EMAIL', 'SMS'
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO notification_types (code, display_name, category) VALUES
    ('LIKES', 'Likes', 'PUSH'),
    ('COMMENTS', 'Comments', 'PUSH'),
    ('FOLLOWS', 'New Followers', 'PUSH'),
    ('MESSAGES', 'Direct Messages', 'PUSH'),
    ('STORY_VIEWS', 'Story Views', 'PUSH'),
    ('MENTIONS', 'Mentions', 'PUSH'),
    ('POST_ACTIVITY', 'Post Activity', 'EMAIL'),
    ('ACCOUNT_ACTIVITY', 'Account Activity', 'EMAIL'),
    ('MARKETING', 'Marketing & Updates', 'EMAIL')
ON CONFLICT (code) DO NOTHING;

-- User notification preferences (normalized)
CREATE TABLE IF NOT EXISTS user_notification_settings (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    notification_type_id INT NOT NULL REFERENCES notification_types(id) ON DELETE CASCADE,
    is_enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, notification_type_id)
);

CREATE INDEX IF NOT EXISTS idx_user_notification_settings_user ON user_notification_settings(user_id);

-- ============================================================================
-- PART 6: User Preferences Extensions Table (replacing otherSettingsJson)
-- ============================================================================

CREATE TABLE IF NOT EXISTS user_preference_extensions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    setting_key VARCHAR(100) NOT NULL,
    setting_value TEXT,
    value_type VARCHAR(20) DEFAULT 'STRING', -- STRING, INT, BOOLEAN, JSON
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, setting_key)
);

CREATE INDEX IF NOT EXISTS idx_user_preference_ext_user ON user_preference_extensions(user_id);
CREATE INDEX IF NOT EXISTS idx_user_preference_ext_key ON user_preference_extensions(setting_key);

-- ============================================================================
-- PART 7: Audit Log Table for User Changes
-- ============================================================================

CREATE TABLE IF NOT EXISTS user_audit_log (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    action VARCHAR(50) NOT NULL, -- CREATE, UPDATE, DELETE, LOGIN, etc.
    entity_type VARCHAR(50) NOT NULL, -- USER, SETTINGS, PREFERENCES, etc.
    entity_id BIGINT,
    old_values JSONB,
    new_values JSONB,
    ip_address INET,
    user_agent TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_user_audit_log_user ON user_audit_log(user_id);
CREATE INDEX IF NOT EXISTS idx_user_audit_log_action ON user_audit_log(action);
CREATE INDEX IF NOT EXISTS idx_user_audit_log_created ON user_audit_log(created_at);

-- ============================================================================
-- PART 8: Add Missing Indexes to Existing Tables
-- ============================================================================

-- Users table indexes
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_created_at ON users(created_at);
CREATE INDEX IF NOT EXISTS idx_users_demo_user ON users(demo_user) WHERE demo_user = TRUE;

-- User settings indexes
CREATE INDEX IF NOT EXISTS idx_user_settings_user_id ON user_settings(user_id);

-- User preferences indexes
CREATE INDEX IF NOT EXISTS idx_user_preferences_user_id ON user_preferences(user_id);

-- ============================================================================
-- PART 9: Create View for Easy User Profile Access (reduces joins in app layer)
-- ============================================================================

CREATE OR REPLACE VIEW user_profile_complete AS
SELECT
    u.id,
    u.name,
    u.email,
    u.username,
    u.avatar_url,
    u.bio,
    u.display_name,
    u.phone_number,
    u.date_of_birth,
    u.posts_count,
    u.reels_count,
    u.followers_count,
    u.following_count,
    u.demo_user,
    u.created_at,
    u.updated_at,
    g.code as gender_code,
    g.display_name as gender_display,
    p.code as pronouns_code,
    p.display_name as pronouns_display,
    up.language,
    up.notifications_enabled,
    t.code as theme_code,
    us.private_account,
    us.show_activity_status,
    (SELECT COUNT(*) FROM user_blocks WHERE blocker_user_id = u.id) as blocked_count,
    (SELECT COUNT(*) FROM user_restrictions WHERE restrictor_user_id = u.id) as restricted_count
FROM users u
LEFT JOIN genders g ON u.gender = g.code
LEFT JOIN pronouns p ON u.pronouns = p.code
LEFT JOIN user_preferences up ON up.user_id = u.id
LEFT JOIN themes t ON up.theme = t.code
LEFT JOIN user_settings us ON us.user_id = u.id;

-- ============================================================================
-- PART 10: Function to Initialize Default Category Weights for New Users
-- Weights are initialized to sum to exactly 100 (equal distribution)
-- ============================================================================

CREATE OR REPLACE FUNCTION initialize_user_category_weights()
RETURNS TRIGGER AS $$
DECLARE
    category_count INT;
    equal_weight DECIMAL(7,4);
    remainder DECIMAL(7,4);
    cat RECORD;
    cat_index INT := 0;
BEGIN
    -- Count active categories
    SELECT COUNT(*) INTO category_count FROM content_categories WHERE is_active = TRUE;

    IF category_count = 0 THEN
        RETURN NEW;
    END IF;

    -- Calculate equal weight (100 / category_count)
    equal_weight := ROUND(100.0 / category_count, 4);

    -- Insert weights for each category
    FOR cat IN SELECT code FROM content_categories WHERE is_active = TRUE ORDER BY id
    LOOP
        cat_index := cat_index + 1;

        -- Last category gets the remainder to ensure sum is exactly 100
        IF cat_index = category_count THEN
            remainder := 100.0 - (equal_weight * (category_count - 1));
            INSERT INTO user_category_weights (user_id, category_code, weight)
            VALUES (NEW.id, cat.code, remainder)
            ON CONFLICT (user_id, category_code) DO NOTHING;
        ELSE
            INSERT INTO user_category_weights (user_id, category_code, weight)
            VALUES (NEW.id, cat.code, equal_weight)
            ON CONFLICT (user_id, category_code) DO NOTHING;
        END IF;
    END LOOP;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger to auto-initialize category weights on user creation
DROP TRIGGER IF EXISTS trg_initialize_category_weights ON users;
CREATE TRIGGER trg_initialize_category_weights
    AFTER INSERT ON users
    FOR EACH ROW
    EXECUTE FUNCTION initialize_user_category_weights();

-- ============================================================================
-- PART 11: Function to Update updated_at Timestamp Automatically
-- ============================================================================

CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Apply to relevant tables
DROP TRIGGER IF EXISTS trg_user_category_weights_updated ON user_category_weights;
CREATE TRIGGER trg_user_category_weights_updated
    BEFORE UPDATE ON user_category_weights
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS trg_user_notification_settings_updated ON user_notification_settings;
CREATE TRIGGER trg_user_notification_settings_updated
    BEFORE UPDATE ON user_notification_settings
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- VERIFICATION QUERIES (run manually after migration)
-- ============================================================================

-- SELECT 'lookup tables' as check_type,
--        (SELECT COUNT(*) FROM genders) as genders,
--        (SELECT COUNT(*) FROM pronouns) as pronouns,
--        (SELECT COUNT(*) FROM themes) as themes,
--        (SELECT COUNT(*) FROM content_categories) as categories,
--        (SELECT COUNT(*) FROM notification_types) as notification_types;

