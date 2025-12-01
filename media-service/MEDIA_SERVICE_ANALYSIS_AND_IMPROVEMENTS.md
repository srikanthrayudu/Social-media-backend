# Media Service & Database - Comprehensive Analysis & Improvements

## Executive Summary
**Date:** December 3, 2025  
**Status:** ✅ Service is functional but needs enhancements for production readiness

---

## 📊 Current Database Schema Analysis

### Main Entity: `reels` Table
Based on JPA entity `ReelAggregate`, the following schema is auto-generated:

```sql
CREATE TABLE reels (
    -- Primary Key
    id BIGSERIAL PRIMARY KEY,
    
    -- Creator Information (Embedded: CreatorInfo)
    creator_id VARCHAR(255) NOT NULL,
    
    -- Media Metadata (Embedded: MediaMetadata)
    title VARCHAR(255) NOT NULL,
    description VARCHAR(4000),
    type VARCHAR(255),
    duration BIGINT,
    duration_unit VARCHAR(255),
    language VARCHAR(255),
    visibility VARCHAR(255),
    location VARCHAR(255),
    
    -- Media URLs (Embedded: MediaUrls)
    media_url VARCHAR(255),
    thumbnail_url VARCHAR(255),
    
    -- Interaction Statistics (Embedded: InteractionStats)
    views BIGINT DEFAULT 0,
    likes BIGINT DEFAULT 0,
    shares BIGINT DEFAULT 0,
    score DOUBLE PRECISION DEFAULT 0.0,
    
    -- Processing Status
    status VARCHAR(255) NOT NULL,
    
    -- Timestamps
    upload_timestamp TIMESTAMP NOT NULL
);
```

### Related Collection Tables

```sql
-- Hashtags (Many-to-One)
CREATE TABLE reel_hashtags (
    reel_id BIGINT NOT NULL,
    hashtag VARCHAR(255),
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);

-- Tags (Many-to-One)
CREATE TABLE reel_tags (
    reel_id BIGINT NOT NULL,
    tag VARCHAR(255),
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);

-- Category Boxes (Many-to-One)
CREATE TABLE reel_category_boxes (
    reel_id BIGINT NOT NULL,
    category VARCHAR(255),
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);
```

---

## ✅ What's Working Well

### 1. **Upload Functionality**
- ✅ Multipart file upload via `MediaController`
- ✅ Video storage to MinIO (S3-compatible)
- ✅ Automatic thumbnail generation
- ✅ Duration detection using FFmpeg
- ✅ Support for metadata-only creation (URL reuse)
- ✅ Chunked upload support via `ChunkedUploadService`

### 2. **Business Logic**
- ✅ Domain-driven design with aggregate root
- ✅ Proper encapsulation of business rules
- ✅ Validation at domain level
- ✅ Interaction tracking (views, likes, shares)

### 3. **Security**
- ✅ JWT authentication filter
- ✅ User quota validation
- ✅ Creator existence check
- ✅ CORS configuration

### 4. **Infrastructure**
- ✅ PostgreSQL database (postgres-media:5432)
- ✅ MinIO object storage (9000:9000)
- ✅ Redis caching
- ✅ RabbitMQ messaging
- ✅ Service discovery (Eureka)

---

## 🚨 Critical Gaps & Missing Features

### 1. **Database Schema Issues**

#### ❌ Missing Indexes
**Problem:** No indexes defined - will cause slow queries as data grows

**Impact:**
- Slow search by creator_id
- Slow filtering by status
- Slow sorting by upload_timestamp
- Poor performance on hashtag/tag searches

#### ❌ No Audit Trail
**Problem:** No tracking of modifications

**Missing Fields:**
- `created_at` timestamp
- `updated_at` timestamp
- `created_by` user
- `updated_by` user
- `version` for optimistic locking

#### ❌ No Soft Delete Support
**Problem:** Once deleted, data is permanently lost

**Missing:**
- `deleted_at` timestamp
- `is_deleted` boolean flag

#### ❌ Missing Important Columns
- `file_size` - Track storage usage
- `file_format` - Video codec/format
- `resolution` - Video dimensions (e.g., 1920x1080)
- `bitrate` - Quality indicator
- `aspect_ratio` - Display ratio
- `fps` - Frames per second
- `original_filename` - Track source
- `checksum` - File integrity verification
- `processing_attempts` - Retry tracking
- `error_message` - Failure diagnostics
- `published_at` - Scheduled publishing
- `expires_at` - Content expiration
- `view_count_last_updated` - Analytics tracking

### 2. **Missing Content Features**

#### ❌ No Comments System
**Need:** Separate `reel_comments` table

```sql
CREATE TABLE reel_comments (
    id BIGSERIAL PRIMARY KEY,
    reel_id BIGINT NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    parent_comment_id BIGINT, -- For replies
    content TEXT NOT NULL,
    likes_count BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE,
    FOREIGN KEY (parent_comment_id) REFERENCES reel_comments(id) ON DELETE CASCADE
);
```

#### ❌ No User Reactions
**Need:** Track who liked/viewed/shared

```sql
CREATE TABLE reel_reactions (
    id BIGSERIAL PRIMARY KEY,
    reel_id BIGINT NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    reaction_type VARCHAR(50) NOT NULL, -- LIKE, LOVE, LAUGH, etc.
    created_at TIMESTAMP NOT NULL,
    UNIQUE(reel_id, user_id, reaction_type),
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);

CREATE TABLE reel_views (
    id BIGSERIAL PRIMARY KEY,
    reel_id BIGINT NOT NULL,
    user_id VARCHAR(255),
    ip_address INET,
    watched_duration_seconds BIGINT,
    completed BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL,
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);
```

#### ❌ No Playlists/Collections
**Need:** User-created collections

```sql
CREATE TABLE playlists (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    is_public BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);

CREATE TABLE playlist_reels (
    id BIGSERIAL PRIMARY KEY,
    playlist_id BIGINT NOT NULL,
    reel_id BIGINT NOT NULL,
    position INTEGER NOT NULL,
    added_at TIMESTAMP NOT NULL,
    FOREIGN KEY (playlist_id) REFERENCES playlists(id) ON DELETE CASCADE,
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE,
    UNIQUE(playlist_id, reel_id)
);
```

#### ❌ No Content Moderation
**Need:** Flagging and review system

```sql
CREATE TABLE content_reports (
    id BIGSERIAL PRIMARY KEY,
    reel_id BIGINT NOT NULL,
    reporter_user_id VARCHAR(255) NOT NULL,
    reason VARCHAR(100) NOT NULL, -- SPAM, INAPPROPRIATE, COPYRIGHT, etc.
    description TEXT,
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, REVIEWED, ACTIONED
    reviewed_by VARCHAR(255),
    reviewed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);
```

### 3. **Performance Optimizations**

#### ❌ No Caching Strategy
**Missing:**
- Cache popular reels
- Cache user feeds
- Cache thumbnail URLs
- TTL configuration

#### ❌ No Read Replicas Support
**Missing:**
- Separate read/write data sources
- Load balancing configuration

#### ❌ No Partitioning Strategy
**Missing:**
- Table partitioning by date
- Archive old content

### 4. **Analytics & Reporting**

#### ❌ No Analytics Tables
**Need:** Aggregated statistics

```sql
CREATE TABLE daily_reel_stats (
    id BIGSERIAL PRIMARY KEY,
    reel_id BIGINT NOT NULL,
    date DATE NOT NULL,
    views_count BIGINT DEFAULT 0,
    unique_viewers BIGINT DEFAULT 0,
    likes_count BIGINT DEFAULT 0,
    shares_count BIGINT DEFAULT 0,
    comments_count BIGINT DEFAULT 0,
    avg_watch_duration DOUBLE PRECISION,
    completion_rate DOUBLE PRECISION,
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE,
    UNIQUE(reel_id, date)
);
```

### 5. **Content Discovery**

#### ❌ No Full-Text Search
**Missing:**
- PostgreSQL full-text search indexes
- Search ranking
- Search history

#### ❌ No Recommendation Tracking
**Missing:**
- User preferences
- Watch history
- Content similarity scoring

---

## 🔧 Recommended Improvements

### Phase 1: Critical Fixes (Immediate)

#### 1.1 Add Essential Indexes

```sql
-- Performance indexes
CREATE INDEX idx_reels_creator_id ON reels(creator_id);
CREATE INDEX idx_reels_status ON reels(status);
CREATE INDEX idx_reels_upload_timestamp ON reels(upload_timestamp DESC);
CREATE INDEX idx_reels_visibility ON reels(visibility);
CREATE INDEX idx_reels_creator_status ON reels(creator_id, status);

-- Statistics indexes
CREATE INDEX idx_reels_views ON reels(views DESC);
CREATE INDEX idx_reels_likes ON reels(likes DESC);
CREATE INDEX idx_reels_score ON reels(score DESC);

-- Collection tables indexes
CREATE INDEX idx_hashtags_reel_id ON reel_hashtags(reel_id);
CREATE INDEX idx_hashtags_hashtag ON reel_hashtags(hashtag);
CREATE INDEX idx_tags_reel_id ON reel_tags(reel_id);
CREATE INDEX idx_tags_tag ON reel_tags(tag);
CREATE INDEX idx_categories_reel_id ON reel_category_boxes(reel_id);
CREATE INDEX idx_categories_category ON reel_category_boxes(category);
```

#### 1.2 Add Missing Columns to Reels Table

```sql
ALTER TABLE reels ADD COLUMN IF NOT EXISTS created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE reels ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE reels ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;
ALTER TABLE reels ADD COLUMN IF NOT EXISTS file_size BIGINT;
ALTER TABLE reels ADD COLUMN IF NOT EXISTS file_format VARCHAR(50);
ALTER TABLE reels ADD COLUMN IF NOT EXISTS resolution VARCHAR(50);
ALTER TABLE reels ADD COLUMN IF NOT EXISTS bitrate INTEGER;
ALTER TABLE reels ADD COLUMN IF NOT EXISTS aspect_ratio VARCHAR(20);
ALTER TABLE reels ADD COLUMN IF NOT EXISTS fps INTEGER;
ALTER TABLE reels ADD COLUMN IF NOT EXISTS original_filename VARCHAR(512);
ALTER TABLE reels ADD COLUMN IF NOT EXISTS checksum VARCHAR(64);
ALTER TABLE reels ADD COLUMN IF NOT EXISTS processing_attempts INTEGER DEFAULT 0;
ALTER TABLE reels ADD COLUMN IF NOT EXISTS error_message TEXT;
ALTER TABLE reels ADD COLUMN IF NOT EXISTS version INTEGER DEFAULT 0;
```

#### 1.3 Update Entity Class

Add these fields to `ReelAggregate.java`:

```java
@Column(name = "created_at", updatable = false)
private Instant createdAt;

@Column(name = "updated_at")
private Instant updatedAt;

@Column(name = "deleted_at")
private Instant deletedAt;

@Column(name = "file_size")
private Long fileSize;

@Column(name = "file_format", length = 50)
private String fileFormat;

@Column(name = "resolution", length = 50)
private String resolution;

@Column(name = "bitrate")
private Integer bitrate;

@Column(name = "aspect_ratio", length = 20)
private String aspectRatio;

@Column(name = "fps")
private Integer fps;

@Column(name = "original_filename", length = 512)
private String originalFilename;

@Column(name = "checksum", length = 64)
private String checksum;

@Column(name = "processing_attempts")
private Integer processingAttempts = 0;

@Column(name = "error_message", columnDefinition = "TEXT")
private String errorMessage;

@Version
@Column(name = "version")
private Integer version;

@PrePersist
protected void onCreate() {
    createdAt = Instant.now();
    updatedAt = Instant.now();
}

@PreUpdate
protected void onUpdate() {
    updatedAt = Instant.now();
}
```

### Phase 2: Feature Enhancements (Short-term)

#### 2.1 Implement Comments System
- Create `Comment` entity
- Add `CommentRepository`
- Add `CommentService`
- Add REST endpoints for CRUD operations
- Add pagination support

#### 2.2 Implement Reactions System
- Create `Reaction` entity
- Track individual user reactions
- Update aggregate counts asynchronously
- Add reaction analytics

#### 2.3 Add Content Moderation
- Create `ContentReport` entity
- Add reporting workflow
- Implement auto-flagging rules
- Admin review interface

#### 2.4 Implement Playlists
- Create `Playlist` and `PlaylistItem` entities
- Add playlist management APIs
- Support collaborative playlists

### Phase 3: Advanced Features (Long-term)

#### 3.1 Advanced Search
- Add full-text search with PostgreSQL
- Implement Elasticsearch integration
- Add search suggestions
- Track search analytics

#### 3.2 Recommendation Engine
- Collaborative filtering
- Content-based filtering
- Hybrid recommendations
- A/B testing support

#### 3.3 Analytics Dashboard
- Real-time view tracking
- Creator analytics
- Platform-wide metrics
- Export capabilities

#### 3.4 Content Processing Pipeline
- Transcoding to multiple resolutions
- Adaptive bitrate streaming (HLS/DASH)
- AI-powered auto-tagging
- Auto-generated captions

---

## 📝 Database Migration Script

### Complete Migration SQL

```sql
-- ============================================
-- Media Service Database Enhancement Migration
-- Version: 2.0
-- Date: December 3, 2025
-- ============================================

BEGIN;

-- 1. Add missing columns to reels table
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

-- 2. Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_reels_creator_id ON reels(creator_id);
CREATE INDEX IF NOT EXISTS idx_reels_status ON reels(status);
CREATE INDEX IF NOT EXISTS idx_reels_upload_timestamp ON reels(upload_timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_reels_visibility ON reels(visibility);
CREATE INDEX IF NOT EXISTS idx_reels_creator_status ON reels(creator_id, status);
CREATE INDEX IF NOT EXISTS idx_reels_views ON reels(views DESC);
CREATE INDEX IF NOT EXISTS idx_reels_likes ON reels(likes DESC);
CREATE INDEX IF NOT EXISTS idx_reels_score ON reels(score DESC);
CREATE INDEX IF NOT EXISTS idx_reels_deleted_at ON reels(deleted_at) WHERE deleted_at IS NULL;

-- 3. Create indexes on collection tables
CREATE INDEX IF NOT EXISTS idx_hashtags_reel_id ON reel_hashtags(reel_id);
CREATE INDEX IF NOT EXISTS idx_hashtags_hashtag ON reel_hashtags(hashtag);
CREATE INDEX IF NOT EXISTS idx_tags_reel_id ON reel_tags(reel_id);
CREATE INDEX IF NOT EXISTS idx_tags_tag ON reel_tags(tag);
CREATE INDEX IF NOT EXISTS idx_categories_reel_id ON reel_category_boxes(reel_id);
CREATE INDEX IF NOT EXISTS idx_categories_category ON reel_category_boxes(category);

-- 4. Create comments table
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

-- 5. Create reactions table
CREATE TABLE IF NOT EXISTS reel_reactions (
    id BIGSERIAL PRIMARY KEY,
    reel_id BIGINT NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    reaction_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT unique_user_reaction UNIQUE(reel_id, user_id, reaction_type),
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_reactions_reel_id ON reel_reactions(reel_id);
CREATE INDEX IF NOT EXISTS idx_reactions_user_id ON reel_reactions(user_id);
CREATE INDEX IF NOT EXISTS idx_reactions_type ON reel_reactions(reaction_type);

-- 6. Create views tracking table
CREATE TABLE IF NOT EXISTS reel_views (
    id BIGSERIAL PRIMARY KEY,
    reel_id BIGINT NOT NULL,
    user_id VARCHAR(255),
    ip_address INET,
    watched_duration_seconds BIGINT,
    completed BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_views_reel_id ON reel_views(reel_id);
CREATE INDEX IF NOT EXISTS idx_views_user_id ON reel_views(user_id);
CREATE INDEX IF NOT EXISTS idx_views_created_at ON reel_views(created_at DESC);

-- 7. Create playlists table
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

-- 8. Create playlist items table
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

-- 9. Create content reports table
CREATE TABLE IF NOT EXISTS content_reports (
    id BIGSERIAL PRIMARY KEY,
    reel_id BIGINT NOT NULL,
    reporter_user_id VARCHAR(255) NOT NULL,
    reason VARCHAR(100) NOT NULL,
    description TEXT,
    status VARCHAR(50) DEFAULT 'PENDING',
    reviewed_by VARCHAR(255),
    reviewed_at TIMESTAMP,
    action_taken VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reel_id) REFERENCES reels(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_reports_reel_id ON content_reports(reel_id);
CREATE INDEX IF NOT EXISTS idx_reports_status ON content_reports(status);
CREATE INDEX IF NOT EXISTS idx_reports_created_at ON content_reports(created_at DESC);

-- 10. Create daily statistics table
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

-- 11. Create function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 12. Create triggers for updated_at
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

COMMIT;

-- Verification queries
SELECT 'Reels count:' as metric, COUNT(*) as value FROM reels
UNION ALL
SELECT 'Comments count:', COUNT(*) FROM reel_comments
UNION ALL
SELECT 'Reactions count:', COUNT(*) FROM reel_reactions
UNION ALL
SELECT 'Views count:', COUNT(*) FROM reel_views
UNION ALL
SELECT 'Playlists count:', COUNT(*) FROM playlists;
```

---

## 🎯 Implementation Checklist

### Database Layer
- [ ] Run migration script on postgres-media database
- [ ] Verify all indexes created
- [ ] Test query performance
- [ ] Set up database monitoring

### Entity Layer
- [ ] Update `ReelAggregate` with new fields
- [ ] Create `Comment` entity
- [ ] Create `Reaction` entity  
- [ ] Create `ViewRecord` entity
- [ ] Create `Playlist` entity
- [ ] Create `ContentReport` entity
- [ ] Add JPA repositories

### Service Layer
- [ ] Implement `CommentService`
- [ ] Implement `ReactionService`
- [ ] Implement `ViewTrackingService`
- [ ] Implement `PlaylistService`
- [ ] Implement `ModerationService`
- [ ] Add soft delete support

### Controller Layer
- [ ] Add comment endpoints
- [ ] Add reaction endpoints
- [ ] Add view tracking endpoints
- [ ] Add playlist endpoints
- [ ] Add moderation endpoints
- [ ] Update OpenAPI documentation

### Testing
- [ ] Unit tests for new services
- [ ] Integration tests for new endpoints
- [ ] Performance testing with large datasets
- [ ] Load testing upload functionality

---

## 📈 Performance Considerations

### Current Bottlenecks
1. **No query optimization** - All queries hit primary table
2. **No caching layer** - Every request hits database
3. **No CDN** - All media served from MinIO
4. **No pagination limits** - Could return huge result sets

### Recommended Solutions
1. Add Redis caching for:
   - Popular reels (top 1000)
   - User feeds
   - Hashtag listings
   
2. Implement pagination:
   - Max 50 items per page
   - Cursor-based pagination for infinite scroll
   
3. Add CDN layer:
   - CloudFront / Cloudflare
   - Cache thumbnails aggressively
   - Geo-distributed content

4. Database optimizations:
   - Read replicas for queries
   - Connection pooling (HikariCP configured)
   - Query result caching

---

## 🔒 Security Enhancements

### Current Security
- ✅ JWT authentication
- ✅ User quota validation
- ✅ File type validation

### Additional Needs
- [ ] Rate limiting per user (currently global)
- [ ] Content scanning (virus/malware)
- [ ] NSFW content detection
- [ ] Copyright detection (ContentID-like)
- [ ] DDoS protection
- [ ] API key management for external access
- [ ] Audit logging for all operations

---

## 📊 Monitoring & Observability

### Add Metrics
- Upload success/failure rates
- Processing times
- Storage usage trends
- Popular content tracking
- Error rates by type

### Add Logging
- Structured logging (JSON format)
- Log levels per environment
- Centralized log aggregation (ELK/Loki)
- Request tracing (Zipkin/Jaeger)

---

## 🎬 Conclusion

The media-service has a solid foundation with:
- ✅ Working upload functionality
- ✅ Proper domain modeling
- ✅ Integration with MinIO storage
- ✅ Basic interaction tracking

**However**, it needs significant enhancements for production:
1. **Critical:** Add indexes and audit fields
2. **Important:** Implement comments, reactions, playlists
3. **Nice-to-have:** Advanced analytics and recommendations

**Next Steps:**
1. Apply Phase 1 improvements immediately
2. Plan Phase 2 features for next sprint
3. Research Phase 3 requirements

---

**Generated:** December 3, 2025  
**Author:** GitHub Copilot  
**Version:** 2.0

