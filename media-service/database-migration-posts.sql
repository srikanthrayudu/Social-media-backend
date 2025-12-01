-- ============================================
-- Media Service - Posts Feature Migration
-- Version: 3.0
-- Date: December 4, 2025
-- Description: Adds post upload functionality
-- ============================================

BEGIN;

-- ============================================
-- SECTION 1: Create posts table
-- ============================================

CREATE TABLE IF NOT EXISTS posts (
    id BIGSERIAL PRIMARY KEY,

    -- Creator information
    creator_id VARCHAR(255) NOT NULL,

    -- Content
    title VARCHAR(500),
    content TEXT,

    -- Post type
    post_type VARCHAR(50) NOT NULL,

    -- Metadata
    language VARCHAR(50),
    location VARCHAR(255),
    visibility VARCHAR(50) NOT NULL DEFAULT 'PUBLIC',

    -- Interaction statistics
    views BIGINT DEFAULT 0,
    likes BIGINT DEFAULT 0,
    shares BIGINT DEFAULT 0,
    score DOUBLE PRECISION DEFAULT 0.0,

    -- Processing status
    status VARCHAR(50) NOT NULL,

    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- SECTION 2: Create related tables
-- ============================================

CREATE TABLE IF NOT EXISTS post_images (
    post_id BIGINT NOT NULL,
    image_url VARCHAR(512) NOT NULL,
    FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS post_hashtags (
    post_id BIGINT NOT NULL,
    hashtag VARCHAR(255) NOT NULL,
    FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS post_tags (
    post_id BIGINT NOT NULL,
    tag VARCHAR(255) NOT NULL,
    FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS post_categories (
    post_id BIGINT NOT NULL,
    category VARCHAR(255) NOT NULL,
    FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE
);

-- ============================================
-- SECTION 3: Create indexes for performance
-- ============================================

-- Posts table indexes
CREATE INDEX IF NOT EXISTS idx_posts_creator_id ON posts(creator_id);
CREATE INDEX IF NOT EXISTS idx_posts_created_at ON posts(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_posts_visibility ON posts(visibility);
CREATE INDEX IF NOT EXISTS idx_posts_status ON posts(status);
CREATE INDEX IF NOT EXISTS idx_posts_post_type ON posts(post_type);
CREATE INDEX IF NOT EXISTS idx_posts_creator_status ON posts(creator_id, status);
CREATE INDEX IF NOT EXISTS idx_posts_views ON posts(views DESC);
CREATE INDEX IF NOT EXISTS idx_posts_likes ON posts(likes DESC);

-- Related tables indexes
CREATE INDEX IF NOT EXISTS idx_post_images_post_id ON post_images(post_id);
CREATE INDEX IF NOT EXISTS idx_post_hashtags_post_id ON post_hashtags(post_id);
CREATE INDEX IF NOT EXISTS idx_post_hashtags_hashtag ON post_hashtags(hashtag);
CREATE INDEX IF NOT EXISTS idx_post_tags_post_id ON post_tags(post_id);
CREATE INDEX IF NOT EXISTS idx_post_tags_tag ON post_tags(tag);
CREATE INDEX IF NOT EXISTS idx_post_categories_post_id ON post_categories(post_id);
CREATE INDEX IF NOT EXISTS idx_post_categories_category ON post_categories(category);

-- ============================================
-- SECTION 4: Create triggers
-- ============================================

-- Trigger to update updated_at timestamp
DROP TRIGGER IF EXISTS update_posts_updated_at ON posts;
CREATE TRIGGER update_posts_updated_at
    BEFORE UPDATE ON posts
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- ============================================
-- SECTION 5: Create views for common queries
-- ============================================

-- View for public posts feed
CREATE OR REPLACE VIEW public_posts_feed AS
SELECT
    p.*,
    array_agg(DISTINCT pi.image_url) FILTER (WHERE pi.image_url IS NOT NULL) as image_urls,
    array_agg(DISTINCT ph.hashtag) FILTER (WHERE ph.hashtag IS NOT NULL) as hashtags
FROM posts p
LEFT JOIN post_images pi ON p.id = pi.post_id
LEFT JOIN post_hashtags ph ON p.id = ph.post_id
WHERE p.status = 'READY' AND p.visibility = 'PUBLIC'
GROUP BY p.id
ORDER BY p.created_at DESC;

-- ============================================
-- SECTION 6: Add constraints
-- ============================================

-- Ensure post_type is valid
ALTER TABLE posts ADD CONSTRAINT check_post_type
    CHECK (post_type IN ('TEXT_ONLY', 'IMAGE', 'IMAGES', 'MIXED'));

-- Ensure visibility is valid
ALTER TABLE posts ADD CONSTRAINT check_visibility
    CHECK (visibility IN ('PUBLIC', 'PRIVATE', 'FOLLOWERS_ONLY'));

-- Ensure status is valid
ALTER TABLE posts ADD CONSTRAINT check_status
    CHECK (status IN ('UPLOADING', 'READY', 'FAILED'));

COMMIT;

-- ============================================
-- Verification queries
-- ============================================

SELECT 'Posts table exists:' as metric,
    CASE WHEN EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'posts')
    THEN 'YES' ELSE 'NO' END as value
UNION ALL
SELECT 'Post images table exists:',
    CASE WHEN EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'post_images')
    THEN 'YES' ELSE 'NO' END
UNION ALL
SELECT 'Indexes created:', COUNT(*)::TEXT
FROM pg_indexes
WHERE tablename IN ('posts', 'post_images', 'post_hashtags', 'post_tags', 'post_categories');

-- Show table structure
SELECT
    column_name,
    data_type,
    is_nullable,
    column_default
FROM information_schema.columns
WHERE table_name = 'posts'
ORDER BY ordinal_position;

