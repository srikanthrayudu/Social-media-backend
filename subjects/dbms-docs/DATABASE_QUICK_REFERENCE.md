# Database Quick Reference Guide
## Social Media Backend Platform
**Version:** 1.0  
**Date:** November 12, 2025
---
## Quick Database Overview
| Database | Type | Service | Port | Tables/Collections | Purpose |
|----------|------|---------|------|-------------------|---------|
| **authdb** | PostgreSQL | Auth Service | 5432 | 5 tables | Authentication & Authorization |
| **userdb** | PostgreSQL | User Service | 5434 | 3 tables | User Profiles & Preferences |
| **mediadb** | PostgreSQL | Media Service | 5433 | 4 tables | Media Content Metadata |
| **messaging** | MongoDB | Messaging Service | 27017 | 2 collections | Real-time Messaging |
| **Redis** | Redis | Multiple | 6379 | - | Caching & Sessions |
| **MinIO** | Object Store | Media Service | 9000 | - | Media File Storage |
---
## All Tables/Collections Reference
### Auth Service (authdb) - 5 Tables
| Table | Primary Key | Foreign Keys | Purpose |
|-------|-------------|--------------|---------|
| `auth_user` | id | - | Core authentication entity |
| `userapp` | id | auth_user_id → auth_user(id) | Application user details |
| `passkey` | id | auth_user_id → auth_user(id) | Passkey credentials |
| `email_verification` | id | auth_user_id → auth_user(id) | Email verification tokens |
| `password_reset_token` | id | user_id → userapp(id) | Password reset tokens |
### User Service (userdb) - 3 Tables
| Table | Primary Key | Foreign Keys | Purpose |
|-------|-------------|--------------|---------|
| `users` | id | - | User profiles |
| `user_preferences` | id | user_id → users(id) | User settings & preferences |
| `user_priority` | id | user_id → users(id) | Content category priorities |
### Media Service (mediadb) - 4 Tables
| Table | Primary Key | Foreign Keys | Purpose |
|-------|-------------|--------------|---------|
| `reels` | id | - | Media content metadata |
| `reel_hashtags` | - | reel_id → reels(id) | Hashtags for reels |
| `reel_tags` | - | reel_id → reels(id) | Tags for reels |
| `reel_category_boxes` | - | reel_id → reels(id) | Categories for reels |
### Messaging Service (messaging) - 2 Collections
| Collection | Primary Key | Indexed Fields | Purpose |
|------------|-------------|----------------|---------|
| `conversations` | _id | participants | Chat conversations |
| `messages` | _id | conversationId | Chat messages |
---
## Critical Fields Quick Reference
### User Identification Across Services
| Service | Table/Collection | User ID Field | Type | Notes |
|---------|------------------|---------------|------|-------|
| Auth | auth_user | id | BIGINT | Core auth ID |
| Auth | userapp | id | BIGINT | App user ID |
| User | users | id | BIGINT | User profile ID |
| Media | reels | creator_id | VARCHAR | References users.id |
| Messaging | conversations | participants[] | Array | Array of user IDs |
| Messaging | messages | sender | Object | Embedded user reference |
### Timestamps Across All Tables
All tables/collections include timestamp fields for auditing:
- **PostgreSQL:** `created_at`, `updated_at` (TIMESTAMP)
- **MongoDB:** `createdAt`, `updatedAt` (Date)
---
## Database Connection Strings
### Development (Local)
```bash
# Auth Service - H2 (in-memory)
jdbc:h2:mem:authdb;DB_CLOSE_DELAY=-1
# User Service - H2 (in-memory)
jdbc:h2:mem:userdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL
# Media Service - H2 (in-memory)
jdbc:h2:mem:mediadb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL
# Messaging Service - MongoDB (local)
mongodb://localhost:27017/messaging
# Redis (local)
redis://localhost:6379
# MinIO (local)
http://localhost:9000
```
### Docker Environment
```bash
# Auth Service - PostgreSQL
jdbc:postgresql://postgres-auth:5432/authdb
User: postgres / Password: postgres
# User Service - PostgreSQL
jdbc:postgresql://postgres-user:5432/userdb
User: postgres / Password: postgres
# Media Service - PostgreSQL
jdbc:postgresql://postgres-media:5432/mediadb
User: postgres / Password: postgres
# Messaging Service - MongoDB
mongodb://mongodb:27017/messaging
(No auth in dev)
# Redis
redis://redis:6379
(No password in dev)
# MinIO
http://minio:9000
User: minioadmin / Password: minioadmin
```
---
## Essential Queries
### Auth Service Queries
```sql
-- Find user by username
SELECT * FROM userapp WHERE username = 'demo';
-- Find user by email
SELECT * FROM userapp WHERE email = 'demo@example.com';
-- Check email verification status
SELECT u.username, u.email, u.email_verified 
FROM userapp u WHERE u.id = 1;
-- List all passkeys for a user
SELECT p.credential_id, p.status, p.created_at, p.last_used_at
FROM passkey p 
JOIN auth_user au ON p.auth_user_id = au.id
JOIN userapp u ON u.auth_user_id = au.id
WHERE u.username = 'demo';
```
### User Service Queries
```sql
-- Get user profile
SELECT * FROM users WHERE username = 'demo';
-- Get user with preferences
SELECT u.*, up.language, up.theme, up.notifications_enabled
FROM users u
LEFT JOIN user_preferences up ON u.id = up.user_id
WHERE u.id = 1;
-- Get user priorities
SELECT category, weight 
FROM user_priority 
WHERE user_id = 1 
ORDER BY weight DESC;
```
### Media Service Queries
```sql
-- Get recent reels
SELECT id, title, creator_id, views, likes, upload_timestamp
FROM reels 
WHERE status = 'READY'
ORDER BY upload_timestamp DESC
LIMIT 20;
-- Get reels by creator
SELECT * FROM reels WHERE creator_id = '1' ORDER BY upload_timestamp DESC;
-- Get reel with hashtags
SELECT r.title, rh.hashtag
FROM reels r
LEFT JOIN reel_hashtags rh ON r.id = rh.reel_id
WHERE r.id = 1;
-- Get trending reels (most views)
SELECT id, title, views, likes, score
FROM reels
WHERE status = 'READY'
ORDER BY views DESC
LIMIT 10;
```
### Messaging Service Queries (MongoDB)
```javascript
// Find conversations for a user
db.conversations.find({ "participants.userId": "1" })
// Get messages in a conversation
db.messages.find({ conversationId: "conv123" })
  .sort({ timestamp: -1 })
  .limit(50)
// Get unread messages
db.messages.find({
  conversationId: "conv123",
  "readReceipts.reader.userId": { $ne: "1" }
})
// Count conversations
db.conversations.countDocuments({ "participants.userId": "1" })
```
---
## Common Database Operations
### User Registration
```sql
-- 1. Create auth_user
INSERT INTO auth_user (roles, status, created_at, updated_at) 
VALUES ('USER', 'ACTIVE', NOW(), NOW());
-- 2. Create userapp
INSERT INTO userapp (auth_user_id, username, password_hash, email, enabled, created_at, updated_at)
VALUES (1, 'newuser', '$2a$12$...', 'user@example.com', true, NOW(), NOW());
-- 3. Create user profile (in userdb)
INSERT INTO users (name, email, username, created_at, updated_at)
VALUES ('New User', 'user@example.com', 'newuser', NOW(), NOW());
-- 4. Create user preferences (in userdb)
INSERT INTO user_preferences (user_id, language, theme, created_at, updated_at)
VALUES (1, 'en', 'light', NOW(), NOW());
```
### Content Upload
```sql
-- 1. Create reel (UPLOADING status)
INSERT INTO reels (creator_id, title, description, status, upload_timestamp)
VALUES ('1', 'My First Video', 'Check this out!', 'UPLOADING', NOW());
-- 2. Add hashtags
INSERT INTO reel_hashtags (reel_id, hashtag) VALUES (1, 'funny');
INSERT INTO reel_hashtags (reel_id, hashtag) VALUES (1, 'viral');
-- 3. Update reel (READY status) after upload
UPDATE reels 
SET status = 'READY', 
    media_url = 'https://cdn.example.com/video123.mp4',
    thumbnail_url = 'https://cdn.example.com/thumb123.jpg',
    duration = 30
WHERE id = 1;
```
### Update Interaction Stats
```sql
-- Increment view count
UPDATE reels SET views = views + 1 WHERE id = 1;
-- Increment like count
UPDATE reels SET likes = likes + 1 WHERE id = 1;
-- Update ranking score
UPDATE reels SET score = 95.5 WHERE id = 1;
```
---
## Backup Commands
### PostgreSQL Backup
```bash
# Backup single database
docker exec postgres-auth pg_dump -U postgres authdb > authdb_backup.sql
# Backup all databases
docker exec postgres-auth pg_dumpall -U postgres > all_databases_backup.sql
# Restore database
docker exec -i postgres-auth psql -U postgres authdb < authdb_backup.sql
```
### MongoDB Backup
```bash
# Backup messaging database
docker exec messaging-service mongodump --db messaging --out /backup
# Restore messaging database
docker exec messaging-service mongorestore --db messaging /backup/messaging
```
### Redis Backup
```bash
# Create RDB snapshot
docker exec redis redis-cli BGSAVE
# Export Redis data to file
docker exec redis redis-cli --rdb /data/dump.rdb
```
### MinIO Backup
```bash
# Mirror bucket to backup location
mc mirror minio/media-bucket backup/media-bucket
```
---
## Database Health Check Commands
### PostgreSQL
```bash
# Check connection
docker exec postgres-auth psql -U postgres -c "SELECT 1"
# Check database size
docker exec postgres-auth psql -U postgres -d authdb -c "
  SELECT pg_size_pretty(pg_database_size('authdb')) AS size;"
# Check table sizes
docker exec postgres-auth psql -U postgres -d authdb -c "
  SELECT schemaname, tablename, 
         pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) AS size
  FROM pg_tables WHERE schemaname = 'public'
  ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC;"
# Check active connections
docker exec postgres-auth psql -U postgres -c "
  SELECT datname, count(*) FROM pg_stat_activity GROUP BY datname;"
```
### MongoDB
```bash
# Check connection
docker exec messaging-service mongo --eval "db.adminCommand('ping')"
# Check database stats
docker exec messaging-service mongo messaging --eval "db.stats()"
# Check collection sizes
docker exec messaging-service mongo messaging --eval "
  db.getCollectionNames().forEach(function(col) {
    print(col + ': ' + db[col].count());
  })"
```
### Redis
```bash
# Check connection
docker exec redis redis-cli PING
# Get info
docker exec redis redis-cli INFO
# Check memory usage
docker exec redis redis-cli INFO memory
# Check keyspace
docker exec redis redis-cli INFO keyspace
```
---
## Index Management
### Create Missing Indexes
```sql
-- Auth Service
CREATE INDEX IF NOT EXISTS idx_userapp_auth_user_id ON userapp(auth_user_id);
CREATE INDEX IF NOT EXISTS idx_passkey_auth_user_id ON passkey(auth_user_id);
CREATE INDEX IF NOT EXISTS idx_email_verification_auth_user_id ON email_verification(auth_user_id);
-- User Service
CREATE INDEX IF NOT EXISTS idx_user_priority_user_id_category ON user_priority(user_id, category);
-- Media Service
CREATE INDEX IF NOT EXISTS idx_reels_creator_upload ON reels(creator_id, upload_timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_reels_status_upload ON reels(status, upload_timestamp DESC);
```
### Analyze Index Usage
```sql
-- Check index usage (PostgreSQL)
SELECT schemaname, tablename, indexname, idx_scan, idx_tup_read, idx_tup_fetch
FROM pg_stat_user_indexes
ORDER BY idx_scan DESC;
-- Find unused indexes
SELECT schemaname, tablename, indexname
FROM pg_stat_user_indexes
WHERE idx_scan = 0 AND indexname NOT LIKE '%_pkey';
```
---
## Performance Tuning Quick Tips
### PostgreSQL
```sql
-- Enable query logging
ALTER SYSTEM SET log_min_duration_statement = 1000; -- Log queries > 1s
SELECT pg_reload_conf();
-- Analyze tables
ANALYZE users;
ANALYZE reels;
ANALYZE userapp;
-- Vacuum tables
VACUUM ANALYZE users;
VACUUM ANALYZE reels;
```
### MongoDB
```javascript
// Explain query plan
db.messages.find({ conversationId: "conv123" }).explain("executionStats")
// Create compound index
db.messages.createIndex({ conversationId: 1, timestamp: -1 })
// Get slow queries
db.currentOp({ "secs_running": { "$gt": 5 } })
```
### Redis
```bash
# Monitor commands in real-time
redis-cli MONITOR
# Get slow queries
redis-cli SLOWLOG GET 10
# Check memory usage by key pattern
redis-cli --bigkeys
```
---
## Troubleshooting Guide
### Connection Issues
```bash
# Test PostgreSQL connection
docker exec postgres-auth psql -U postgres -c "\l"
# Test MongoDB connection
docker exec messaging-service mongo --eval "db.serverStatus().ok"
# Test Redis connection
docker exec redis redis-cli PING
# Check if service is listening
docker exec postgres-auth netstat -tuln | grep 5432
```
### Lock Issues
```sql
-- Check PostgreSQL locks
SELECT * FROM pg_locks WHERE NOT granted;
-- Kill blocking query
SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE pid = 12345;
```
### Disk Space Issues
```bash
# Check Docker volumes
docker system df -v
# Check database sizes
docker exec postgres-auth psql -U postgres -c "
  SELECT datname, pg_size_pretty(pg_database_size(datname)) 
  FROM pg_database;"
```
---
## Security Checklist
- [ ] Change default passwords in production
- [ ] Enable SSL/TLS for database connections
- [ ] Restrict database access to application IPs only
- [ ] Use separate database users per service
- [ ] Enable database audit logging
- [ ] Encrypt sensitive data (passwords, emails)
- [ ] Implement database backup strategy
- [ ] Set up monitoring and alerting
- [ ] Regular security updates for database software
- [ ] Implement rate limiting on authentication endpoints
---
## Useful Resources
- **PostgreSQL Docs:** https://www.postgresql.org/docs/
- **MongoDB Docs:** https://docs.mongodb.com/
- **Redis Docs:** https://redis.io/documentation
- **MinIO Docs:** https://min.io/docs/minio/linux/index.html
- **JPA/Hibernate:** https://hibernate.org/orm/documentation/
- **Spring Data:** https://spring.io/projects/spring-data
---
**For detailed information, see:**
- [DATABASE_MANAGEMENT_SYSTEM_REPORT.md](DATABASE_MANAGEMENT_SYSTEM_REPORT.md) - Complete database documentation
- [DATABASE_SCHEMA_DIAGRAM.md](DATABASE_SCHEMA_DIAGRAM.md) - Visual diagrams and relationships
- [DATABASE_CREDENTIALS.md](DATABASE_CREDENTIALS.md) - Credential management guide
---
**Last Updated:** November 12, 2025  
**Version:** 1.0
