# Media Service - Database Schema Documentation

## Overview

The Media Service uses a relational database (H2 for development, PostgreSQL for production) with JPA/Hibernate for ORM. The schema is designed to support video content management with embedded value objects and collection tables.

## Entity Relationship Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                         REELS                               │
├─────────────────────────────────────────────────────────────┤
│ PK  id: BIGINT                                              │
│     creator_info_creator_id: VARCHAR(255)                   │
│     metadata_title: VARCHAR(255) NOT NULL                   │
│     metadata_description: VARCHAR(4000)                     │
│     metadata_type: VARCHAR(255)                             │
│     metadata_duration: BIGINT                               │
│     metadata_duration_unit: VARCHAR(255)                    │
│     media_urls_media_url: VARCHAR(512)                      │
│     media_urls_thumbnail_url: VARCHAR(512)                  │
│     stats_views: BIGINT DEFAULT 0                           │
│     stats_likes: BIGINT DEFAULT 0                           │
│     stats_shares: BIGINT DEFAULT 0                          │
│     stats_score: DOUBLE DEFAULT 0.0                         │
│     status: VARCHAR(50) NOT NULL                            │
│     upload_timestamp: TIMESTAMP NOT NULL                    │
└─────────────────────────────────────────────────────────────┘
           │
           │ 1:N
           ├────────────────┐
           │                │
           ▼                ▼
┌──────────────────┐  ┌──────────────────┐
│ REEL_HASHTAGS    │  │ REEL_TAGS        │
├──────────────────┤  ├──────────────────┤
│ FK reel_id       │  │ FK reel_id       │
│    hashtag       │  │    tag           │
└──────────────────┘  └──────────────────┘
           │
           ▼
┌──────────────────────┐
│ REEL_CATEGORY_BOXES  │
├──────────────────────┤
│ FK reel_id           │
│    category          │
└──────────────────────┘
```

## Tables

### 1. REELS (Main Table)

The primary table storing reel aggregate data.

```sql
CREATE TABLE reels (
    -- Primary Key
    id BIGSERIAL PRIMARY KEY,
    
    -- Embedded: CreatorInfo
    creator_info_creator_id VARCHAR(255) NOT NULL,
    
    -- Embedded: MediaMetadata
    metadata_title VARCHAR(255) NOT NULL,
    metadata_description VARCHAR(4000),
    metadata_type VARCHAR(255),
    metadata_duration BIGINT DEFAULT 0,
    metadata_duration_unit VARCHAR(255) DEFAULT 'seconds',
    
    -- Embedded: MediaUrls
    media_urls_media_url VARCHAR(512),
    media_urls_thumbnail_url VARCHAR(512),
    
    -- Embedded: InteractionStats
    stats_views BIGINT DEFAULT 0,
    stats_likes BIGINT DEFAULT 0,
    stats_shares BIGINT DEFAULT 0,
    stats_score DOUBLE PRECISION DEFAULT 0.0,
    
    -- Enumeration: ProcessingStatus
    status VARCHAR(50) NOT NULL,
    
    -- Timestamp
    upload_timestamp TIMESTAMP NOT NULL,
    
    -- Indexes
    CONSTRAINT chk_status CHECK (status IN ('UPLOADING', 'READY', 'FAILED'))
);

-- Indexes for query optimization
CREATE INDEX idx_reels_creator_id ON reels(creator_info_creator_id);
CREATE INDEX idx_reels_status ON reels(status);
CREATE INDEX idx_reels_upload_timestamp ON reels(upload_timestamp DESC);
CREATE INDEX idx_reels_score ON reels(stats_score DESC);
CREATE INDEX idx_reels_views ON reels(stats_views DESC);
```

#### Column Details

| Column Name | Type | Constraints | Description |
|------------|------|-------------|-------------|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier |
| `creator_info_creator_id` | VARCHAR(255) | NOT NULL | User ID who created the reel |
| `metadata_title` | VARCHAR(255) | NOT NULL | Reel title |
| `metadata_description` | VARCHAR(4000) | NULL | Optional description |
| `metadata_type` | VARCHAR(255) | NULL | Media type (e.g., "reel") |
| `metadata_duration` | BIGINT | DEFAULT 0 | Video duration value |
| `metadata_duration_unit` | VARCHAR(255) | DEFAULT 'seconds' | Duration unit |
| `media_urls_media_url` | VARCHAR(512) | NULL | URL to video file |
| `media_urls_thumbnail_url` | VARCHAR(512) | NULL | URL to thumbnail image |
| `stats_views` | BIGINT | DEFAULT 0 | View count |
| `stats_likes` | BIGINT | DEFAULT 0 | Like count |
| `stats_shares` | BIGINT | DEFAULT 0 | Share count |
| `stats_score` | DOUBLE | DEFAULT 0.0 | Engagement score |
| `status` | VARCHAR(50) | NOT NULL, CHECK | Processing status |
| `upload_timestamp` | TIMESTAMP | NOT NULL | Creation timestamp |

### 2. REEL_HASHTAGS (Collection Table)

Stores hashtags associated with reels (many-to-one relationship).

```sql
CREATE TABLE reel_hashtags (
    reel_id BIGINT NOT NULL,
    hashtag VARCHAR(255) NOT NULL,
    
    CONSTRAINT fk_reel_hashtags_reel 
        FOREIGN KEY (reel_id) 
        REFERENCES reels(id) 
        ON DELETE CASCADE
);

-- Indexes
CREATE INDEX idx_reel_hashtags_reel_id ON reel_hashtags(reel_id);
CREATE INDEX idx_reel_hashtags_hashtag ON reel_hashtags(hashtag);
```

#### Column Details

| Column Name | Type | Constraints | Description |
|------------|------|-------------|-------------|
| `reel_id` | BIGINT | FK, NOT NULL | Reference to reels table |
| `hashtag` | VARCHAR(255) | NOT NULL | Hashtag value (e.g., "technology") |

### 3. REEL_TAGS (Collection Table)

Stores tags associated with reels (many-to-one relationship).

```sql
CREATE TABLE reel_tags (
    reel_id BIGINT NOT NULL,
    tag VARCHAR(255) NOT NULL,
    
    CONSTRAINT fk_reel_tags_reel 
        FOREIGN KEY (reel_id) 
        REFERENCES reels(id) 
        ON DELETE CASCADE
);

-- Indexes
CREATE INDEX idx_reel_tags_reel_id ON reel_tags(reel_id);
CREATE INDEX idx_reel_tags_tag ON reel_tags(tag);
```

#### Column Details

| Column Name | Type | Constraints | Description |
|------------|------|-------------|-------------|
| `reel_id` | BIGINT | FK, NOT NULL | Reference to reels table |
| `tag` | VARCHAR(255) | NOT NULL | Tag value |

### 4. REEL_CATEGORY_BOXES (Collection Table)

Stores category associations for reels (many-to-one relationship).

```sql
CREATE TABLE reel_category_boxes (
    reel_id BIGINT NOT NULL,
    category VARCHAR(255) NOT NULL,
    
    CONSTRAINT fk_reel_category_boxes_reel 
        FOREIGN KEY (reel_id) 
        REFERENCES reels(id) 
        ON DELETE CASCADE
);

-- Indexes
CREATE INDEX idx_reel_category_boxes_reel_id ON reel_category_boxes(reel_id);
CREATE INDEX idx_reel_category_boxes_category ON reel_category_boxes(category);
```

#### Column Details

| Column Name | Type | Constraints | Description |
|------------|------|-------------|-------------|
| `reel_id` | BIGINT | FK, NOT NULL | Reference to reels table |
| `category` | VARCHAR(255) | NOT NULL | Category name |

## Embedded Objects Mapping

### JPA @Embeddable Objects

The following value objects are embedded into the `reels` table:

#### 1. CreatorInfo
```java
@Embeddable
class CreatorInfo {
    private String creatorId;
}
```
**Mapped Columns**: `creator_info_creator_id`

#### 2. MediaMetadata
```java
@Embeddable
class MediaMetadata {
    private String title;
    private String description;
    private String type;
    private long duration;
    private String durationUnit;
    // Collections mapped to separate tables
    private List<String> hashtags;
    private List<String> tags;
    private List<String> categoryBoxes;
}
```
**Mapped Columns**: `metadata_*`

#### 3. MediaUrls
```java
@Embeddable
class MediaUrls {
    private String mediaUrl;
    private String thumbnailUrl;
}
```
**Mapped Columns**: `media_urls_*`

#### 4. InteractionStats
```java
@Embeddable
class InteractionStats {
    private long views;
    private long likes;
    private long shares;
    private double score;
}
```
**Mapped Columns**: `stats_*`

## Enumeration Values

### ProcessingStatus
- `UPLOADING` - Initial state during upload
- `READY` - Processing complete, ready for viewing
- `FAILED` - Processing failed

## Query Patterns

### Common Queries

#### 1. Get Reel by ID
```sql
SELECT * FROM reels WHERE id = ?;
```

#### 2. List All Reels (Paginated)
```sql
SELECT * FROM reels 
WHERE status = 'READY' 
ORDER BY upload_timestamp DESC 
LIMIT ? OFFSET ?;
```

#### 3. List Reels by Creator
```sql
SELECT * FROM reels 
WHERE creator_info_creator_id = ? 
  AND status = 'READY'
ORDER BY upload_timestamp DESC 
LIMIT ? OFFSET ?;
```

#### 4. List Reels by Category
```sql
SELECT r.* 
FROM reels r
JOIN reel_category_boxes rcb ON r.id = rcb.reel_id
WHERE rcb.category = ? 
  AND r.status = 'READY'
ORDER BY r.upload_timestamp DESC
LIMIT ? OFFSET ?;
```

#### 5. Search by Hashtag
```sql
SELECT r.* 
FROM reels r
JOIN reel_hashtags rh ON r.id = rh.reel_id
WHERE rh.hashtag = ?
  AND r.status = 'READY'
ORDER BY r.stats_score DESC
LIMIT ? OFFSET ?;
```

#### 6. Top Viewed Reels
```sql
SELECT * FROM reels 
WHERE status = 'READY'
ORDER BY stats_views DESC 
LIMIT ?;
```

#### 7. Top Scored Reels (Trending)
```sql
SELECT * FROM reels 
WHERE status = 'READY'
  AND upload_timestamp > NOW() - INTERVAL '7 days'
ORDER BY stats_score DESC 
LIMIT ?;
```

#### 8. Update Interaction Stats
```sql
UPDATE reels 
SET stats_views = stats_views + 1,
    stats_score = ?
WHERE id = ?;
```

## Data Integrity

### Constraints

1. **Primary Key**: `id` on `reels` table
2. **Foreign Keys**: All collection tables reference `reels.id` with CASCADE DELETE
3. **NOT NULL**: Required fields enforce data completeness
4. **CHECK**: Status enum validation
5. **Cascade Delete**: Removing a reel removes all associated hashtags, tags, and categories

### Referential Integrity

```
reels (1) ───< (N) reel_hashtags
reels (1) ───< (N) reel_tags
reels (1) ───< (N) reel_category_boxes
```

## Indexing Strategy

### Performance Indexes

1. **Primary Lookups**
   - `PRIMARY KEY (id)` - Fast retrieval by ID

2. **Creator Queries**
   - `idx_reels_creator_id` - Filter by creator

3. **Status Filtering**
   - `idx_reels_status` - Filter ready/uploading reels

4. **Time-based Sorting**
   - `idx_reels_upload_timestamp` - Sort by newest

5. **Ranking Queries**
   - `idx_reels_score` - Sort by engagement
   - `idx_reels_views` - Sort by popularity

6. **Category/Tag Searches**
   - `idx_reel_hashtags_hashtag` - Search by hashtag
   - `idx_reel_tags_tag` - Search by tag
   - `idx_reel_category_boxes_category` - Filter by category

## Sample Data

### Insert Example

```sql
-- Insert reel
INSERT INTO reels (
    creator_info_creator_id,
    metadata_title,
    metadata_description,
    metadata_type,
    metadata_duration,
    metadata_duration_unit,
    media_urls_media_url,
    media_urls_thumbnail_url,
    stats_views,
    stats_likes,
    stats_shares,
    stats_score,
    status,
    upload_timestamp
) VALUES (
    'user123',
    'My First Reel',
    'This is an amazing video',
    'reel',
    45,
    'seconds',
    'https://cdn.example.com/videos/12345.mp4',
    'https://cdn.example.com/thumbnails/12345.jpg',
    0,
    0,
    0,
    0.0,
    'READY',
    CURRENT_TIMESTAMP
);

-- Insert hashtags
INSERT INTO reel_hashtags (reel_id, hashtag) VALUES 
(1, 'technology'),
(1, 'coding'),
(1, 'tutorial');

-- Insert tags
INSERT INTO reel_tags (reel_id, tag) VALUES 
(1, 'java'),
(1, 'spring-boot');

-- Insert categories
INSERT INTO reel_category_boxes (reel_id, category) VALUES 
(1, 'Education'),
(1, 'Technology');
```

## Migration Strategy

### Hibernate Auto-DDL (Development)

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update  # or create-drop
```

### Flyway/Liquibase (Production)

For production, use migration tools:

**V1__initial_schema.sql**:
```sql
-- Create tables as shown above
```

**V2__add_indexes.sql**:
```sql
-- Add performance indexes
```

## Database Configuration

### H2 (Development)

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:mediadb
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  h2:
    console:
      enabled: true
```

### PostgreSQL (Production)

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/media_db
    driver-class-name: org.postgresql.Driver
    username: media_user
    password: ${DB_PASSWORD}
  jpa:
    database-platform: org.hibernate.dialect.PostgreSQLDialect
    properties:
      hibernate:
        jdbc:
          batch_size: 20
        order_inserts: true
        order_updates: true
```

## Scalability Considerations

### Read Replicas
- Configure read-only replicas for query-heavy operations
- Use `@Transactional(readOnly = true)` for read operations

### Partitioning
For large datasets, consider partitioning by:
- Upload date (time-based partitioning)
- Creator ID (hash partitioning)

### Archiving
Archive old reels with low engagement:
```sql
-- Archive reels older than 1 year with < 100 views
CREATE TABLE reels_archive AS
SELECT * FROM reels 
WHERE upload_timestamp < NOW() - INTERVAL '1 year'
  AND stats_views < 100;

DELETE FROM reels 
WHERE upload_timestamp < NOW() - INTERVAL '1 year'
  AND stats_views < 100;
```

## Backup Strategy

1. **Regular Backups**: Daily full backups
2. **Point-in-Time Recovery**: WAL archiving (PostgreSQL)
3. **Replication**: Master-slave replication
4. **Testing**: Regular restore testing

## Monitoring Queries

### Table Size
```sql
SELECT 
    pg_size_pretty(pg_total_relation_size('reels')) as reels_size,
    pg_size_pretty(pg_total_relation_size('reel_hashtags')) as hashtags_size;
```

### Statistics
```sql
SELECT 
    COUNT(*) as total_reels,
    COUNT(*) FILTER (WHERE status = 'READY') as ready_reels,
    COUNT(*) FILTER (WHERE status = 'UPLOADING') as uploading_reels,
    COUNT(*) FILTER (WHERE status = 'FAILED') as failed_reels,
    SUM(stats_views) as total_views,
    SUM(stats_likes) as total_likes
FROM reels;
```

## Performance Tips

1. **Use Pagination**: Always use LIMIT/OFFSET for lists
2. **Index Coverage**: Ensure queries use indexes
3. **Batch Operations**: Use batch inserts/updates
4. **Connection Pooling**: Configure HikariCP properly
5. **Query Analysis**: Use EXPLAIN ANALYZE for slow queries
6. **Avoid N+1**: Use JOIN FETCH in JPA queries

## Security

1. **SQL Injection**: JPA/Hibernate uses parameterized queries
2. **Least Privilege**: Database user should have minimal permissions
3. **Encryption**: Use TLS for database connections
4. **Audit Logging**: Enable database audit logs

