-- ============================================
-- Media Service Database Enhancement Migration
-- Version: 2.0
-- Date: December 3, 2025
-- Description: Adds essential indexes, audit fields, and new features
-- ============================================

BEGIN;

-- ============================================
-- SECTION 1: Add Missing Columns to reels table
-- ============================================

ALTER TABLE reels
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP,
    ADD COLUMN IF NOT EXISTS file_size BIGINT,
    ADD COLUMN IF NOT EXISTS file_format VARCHAR(50),
    ADD COLUMN IF NOT EXISTS resolution VARCHAR(50),
    ADD COLUMN IF NOT EXISTS bitrate INTEGER,
    ADD COLUMN IF NOT EXISTS aspect_ratio VARCHAR(20),
    ADD COLUMN IF NOT EXISTS fps INTEGER,
    ADD COLUMN IF NOT EXISTS original_filename VARCHAR(512),
    ADD COLUMN IF NOT EXISTS checksum VARCHAR(64),
    ADD COLUMN IF NOT EXISTS processing_attempts INTEGER DEFAULT 0,
    ADD COLUMN IF NOT EXISTS error_message TEXT,
    ADD COLUMN IF NOT EXISTS published_at TIMESTAMP,
    ADD COLUMN IF NOT EXISTS expires_at TIMESTAMP,
    ADD COLUMN IF NOT EXISTS version INTEGER DEFAULT 0;

-- ============================================
-- SECTION 2: Create Performance Indexes
-- ============================================

-- Main reels table indexes
CREATE INDEX IF NOT EXISTS idx_reels_creator_id ON reels(creator_id);
CREATE INDEX IF NOT EXISTS idx_reels_status ON reels(status);
CREATE INDEX IF NOT EXISTS idx_reels_upload_timestamp ON reels(upload_timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_reels_visibility ON reels(visibility);
CREATE INDEX IF NOT EXISTS idx_reels_creator_status ON reels(creator_id, status);
CREATE INDEX IF NOT EXISTS idx_reels_views ON reels(views DESC);
CREATE INDEX IF NOT EXISTS idx_reels_likes ON reels(likes DESC);
CREATE INDEX IF NOT EXISTS idx_reels_score ON reels(score DESC);
CREATE INDEX IF NOT EXISTS idx_reels_deleted_at ON reels(deleted_at) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_reels_created_at ON reels(created_at DESC);

-- Collection tables indexes
CREATE INDEX IF NOT EXISTS idx_hashtags_reel_id ON reel_hashtags(reel_id);
CREATE INDEX IF NOT EXISTS idx_hashtags_hashtag ON reel_hashtags(hashtag);
CREATE INDEX IF NOT EXISTS idx_tags_reel_id ON reel_tags(reel_id);
CREATE INDEX IF NOT EXISTS idx_tags_tag ON reel_tags(tag);
CREATE INDEX IF NOT EXISTS idx_categories_reel_id ON reel_category_boxes(reel_id);
CREATE INDEX IF NOT EXISTS idx_categories_category ON reel_category_boxes(category);

-- ============================================
-- SECTION 3: Create Comments System
-- ============================================

CREATE TABLE IF NOT EXISTS reel_comments (
    id BIGSERIAL PRIMARY KEY,
    reel_id BIGINT NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    parent_comment_id BIGINT,
    content TEXT NOT NULL,
    likes_count BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE,
    FOREIGN KEY (parent_comment_id) REFERENCES reel_comments(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_comments_reel_id ON reel_comments(reel_id);
CREATE INDEX IF NOT EXISTS idx_comments_user_id ON reel_comments(user_id);
CREATE INDEX IF NOT EXISTS idx_comments_parent_id ON reel_comments(parent_comment_id);
CREATE INDEX IF NOT EXISTS idx_comments_created_at ON reel_comments(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_comments_deleted_at ON reel_comments(deleted_at) WHERE deleted_at IS NULL;

-- ============================================
-- SECTION 4: Create Reactions System
-- ============================================

CREATE TABLE IF NOT EXISTS reel_reactions (
    id BIGSERIAL PRIMARY KEY,
    reel_id BIGINT NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    reaction_type VARCHAR(50) NOT NULL, -- LIKE, LOVE, LAUGH, WOW, SAD, ANGRY
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT unique_user_reaction UNIQUE(reel_id, user_id, reaction_type),
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_reactions_reel_id ON reel_reactions(reel_id);
CREATE INDEX IF NOT EXISTS idx_reactions_user_id ON reel_reactions(user_id);
CREATE INDEX IF NOT EXISTS idx_reactions_type ON reel_reactions(reaction_type);

-- ============================================
-- SECTION 5: Create View Tracking System
-- ============================================

CREATE TABLE IF NOT EXISTS reel_views (
    id BIGSERIAL PRIMARY KEY,
    reel_id BIGINT NOT NULL,
    user_id VARCHAR(255),
    ip_address INET,
    watched_duration_seconds BIGINT,
    completed BOOLEAN DEFAULT FALSE,
    device_type VARCHAR(50),
    browser VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_views_reel_id ON reel_views(reel_id);
CREATE INDEX IF NOT EXISTS idx_views_user_id ON reel_views(user_id);
CREATE INDEX IF NOT EXISTS idx_views_created_at ON reel_views(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_views_completed ON reel_views(completed) WHERE completed = TRUE;

-- ============================================
-- SECTION 6: Create Playlists System
-- ============================================

CREATE TABLE IF NOT EXISTS playlists (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    is_public BOOLEAN DEFAULT FALSE,
    thumbnail_url VARCHAR(512),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_playlists_user_id ON playlists(user_id);
CREATE INDEX IF NOT EXISTS idx_playlists_public ON playlists(is_public) WHERE is_public = TRUE;

CREATE TABLE IF NOT EXISTS playlist_reels (
    id BIGSERIAL PRIMARY KEY,
    playlist_id BIGINT NOT NULL,
    reel_id BIGINT NOT NULL,
    position INTEGER NOT NULL,
    added_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT unique_playlist_reel UNIQUE(playlist_id, reel_id),
    FOREIGN KEY (playlist_id) REFERENCES playlists(id) ON DELETE CASCADE,
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_playlist_reels_playlist ON playlist_reels(playlist_id);
CREATE INDEX IF NOT EXISTS idx_playlist_reels_reel ON playlist_reels(reel_id);
CREATE INDEX IF NOT EXISTS idx_playlist_reels_position ON playlist_reels(playlist_id, position);

-- ============================================
-- SECTION 7: Create Content Moderation System
-- ============================================

CREATE TABLE IF NOT EXISTS content_reports (
    id BIGSERIAL PRIMARY KEY,
    reel_id BIGINT NOT NULL,
    reporter_user_id VARCHAR(255) NOT NULL,
    reason VARCHAR(100) NOT NULL, -- SPAM, INAPPROPRIATE, COPYRIGHT, VIOLENCE, HARASSMENT, etc.
    description TEXT,
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, REVIEWED, ACTIONED, DISMISSED
    reviewed_by VARCHAR(255),
    reviewed_at TIMESTAMP,
    action_taken VARCHAR(100), -- REMOVED, WARNING, NO_ACTION
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_reports_reel_id ON content_reports(reel_id);
CREATE INDEX IF NOT EXISTS idx_reports_status ON content_reports(status);
CREATE INDEX IF NOT EXISTS idx_reports_created_at ON content_reports(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_reports_reporter ON content_reports(reporter_user_id);

-- ============================================
-- SECTION 8: Create Analytics System
-- ============================================

CREATE TABLE IF NOT EXISTS daily_reel_stats (
    id BIGSERIAL PRIMARY KEY,
    reel_id BIGINT NOT NULL,
    stat_date DATE NOT NULL,
    views_count BIGINT DEFAULT 0,
    unique_viewers BIGINT DEFAULT 0,
    likes_count BIGINT DEFAULT 0,
    shares_count BIGINT DEFAULT 0,
    comments_count BIGINT DEFAULT 0,
    avg_watch_duration DOUBLE PRECISION,
    completion_rate DOUBLE PRECISION,
    CONSTRAINT unique_daily_stat UNIQUE(reel_id, stat_date),
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_daily_stats_reel ON daily_reel_stats(reel_id);
CREATE INDEX IF NOT EXISTS idx_daily_stats_date ON daily_reel_stats(stat_date DESC);

-- ============================================
-- SECTION 9: Create User Watch History
-- ============================================

CREATE TABLE IF NOT EXISTS user_watch_history (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    reel_id BIGINT NOT NULL,
    last_watched_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    watch_count INTEGER DEFAULT 1,
    last_position_seconds BIGINT DEFAULT 0,
    CONSTRAINT unique_user_reel_history UNIQUE(user_id, reel_id),
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_watch_history_user ON user_watch_history(user_id);
CREATE INDEX IF NOT EXISTS idx_watch_history_watched_at ON user_watch_history(last_watched_at DESC);

-- ============================================
-- SECTION 10: Create Shares Tracking
-- ============================================

CREATE TABLE IF NOT EXISTS reel_shares (
    id BIGSERIAL PRIMARY KEY,
    reel_id BIGINT NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    platform VARCHAR(50), -- FACEBOOK, TWITTER, WHATSAPP, COPY_LINK, etc.
    shared_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_shares_reel_id ON reel_shares(reel_id);
CREATE INDEX IF NOT EXISTS idx_shares_user_id ON reel_shares(user_id);
CREATE INDEX IF NOT EXISTS idx_shares_platform ON reel_shares(platform);
CREATE INDEX IF NOT EXISTS idx_shares_shared_at ON reel_shares(shared_at DESC);

-- ============================================
-- SECTION 11: Create Saved/Bookmarked Reels
-- ============================================

CREATE TABLE IF NOT EXISTS saved_reels (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    reel_id BIGINT NOT NULL,
    saved_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT unique_saved_reel UNIQUE(user_id, reel_id),
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_saved_reels_user ON saved_reels(user_id);
CREATE INDEX IF NOT EXISTS idx_saved_reels_reel ON saved_reels(reel_id);
CREATE INDEX IF NOT EXISTS idx_saved_reels_saved_at ON saved_reels(saved_at DESC);

-- ============================================
-- SECTION 12: Create Functions and Triggers
-- ============================================

-- Function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Triggers for updated_at
DROP TRIGGER IF EXISTS update_reels_updated_at ON reels;
CREATE TRIGGER update_reels_updated_at
    BEFORE UPDATE ON reels
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_comments_updated_at ON reel_comments;
CREATE TRIGGER update_comments_updated_at
    BEFORE UPDATE ON reel_comments
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_playlists_updated_at ON playlists;
CREATE TRIGGER update_playlists_updated_at
    BEFORE UPDATE ON playlists
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Function to update reel stats (to be called by aggregation job)
CREATE OR REPLACE FUNCTION update_reel_stats(p_reel_id BIGINT)
RETURNS VOID AS $$
BEGIN
    UPDATE reels
    SET
        views = (SELECT COUNT(*) FROM reel_views WHERE reel_id = p_reel_id),
        likes = (SELECT COUNT(*) FROM reel_reactions WHERE reel_id = p_reel_id AND reaction_type = 'LIKE'),
        shares = (SELECT COUNT(*) FROM reel_shares WHERE reel_id = p_reel_id)
    WHERE id = p_reel_id;
END;
$$ LANGUAGE plpgsql;

COMMIT;

-- ============================================
-- Verification Queries
-- ============================================

SELECT 'Reels count:' as metric, COUNT(*) as value FROM reels
UNION ALL
SELECT 'Comments tables exists:', CASE WHEN EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'reel_comments') THEN 1 ELSE 0 END
UNION ALL
SELECT 'Reactions tables exists:', CASE WHEN EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'reel_reactions') THEN 1 ELSE 0 END
UNION ALL
SELECT 'Views tables exists:', CASE WHEN EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'reel_views') THEN 1 ELSE 0 END
UNION ALL
SELECT 'Playlists tables exists:', CASE WHEN EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'playlists') THEN 1 ELSE 0 END
UNION ALL
SELECT 'Reports tables exists:', CASE WHEN EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'content_reports') THEN 1 ELSE 0 END;

-- List all indexes on reels table
SELECT
    indexname,
    indexdef
FROM pg_indexes
WHERE tablename = 'reels'
ORDER BY indexname;

