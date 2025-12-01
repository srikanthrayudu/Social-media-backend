# Posts Feature - Complete Guide

## 🎉 Overview

The media-service now supports **post uploads** in addition to video reels! Users can create:

- ✅ **Text-only posts** - Simple status updates
- ✅ **Image posts** - Single or multiple images (up to 10)
- ✅ **Mixed posts** - Text + images combined

---

## 📋 Table of Contents

1. [Features](#features)
2. [Database Schema](#database-schema)
3. [API Endpoints](#api-endpoints)
4. [Usage Examples](#usage-examples)
5. [Migration](#migration)
6. [Testing](#testing)

---

## ✨ Features

### Post Types

| Type | Description | Images | Text | Use Case |
|------|-------------|--------|------|----------|
| **TEXT_ONLY** | Text status update | No | Required | Quick thoughts, status updates |
| **IMAGE** | Single image | 1 | Optional | Photo sharing |
| **IMAGES** | Multiple images | 2-10 | Optional | Photo albums, galleries |
| **MIXED** | Text + images | 1-10 | Required | Rich content posts |

### Capabilities

- ✅ **Secure Upload** - Creator ID from JWT (no forgery)
- ✅ **Image Processing** - Automatic upload to MinIO
- ✅ **Hashtags & Tags** - Full categorization support
- ✅ **Visibility Control** - PUBLIC, PRIVATE, FOLLOWERS_ONLY
- ✅ **Interactions** - Views, likes, shares tracking
- ✅ **Content Editing** - Update post content
- ✅ **Pagination** - Efficient feed loading
- ✅ **Analytics** - View counts, engagement stats

---

## 🗄️ Database Schema

### Main Table: `posts`

```sql
CREATE TABLE posts (
    id BIGSERIAL PRIMARY KEY,
    
    -- Creator
    creator_id VARCHAR(255) NOT NULL,
    
    -- Content
    title VARCHAR(500),
    content TEXT,
    post_type VARCHAR(50) NOT NULL,
    
    -- Metadata
    language VARCHAR(50),
    location VARCHAR(255),
    visibility VARCHAR(50) DEFAULT 'PUBLIC',
    
    -- Stats
    views BIGINT DEFAULT 0,
    likes BIGINT DEFAULT 0,
    shares BIGINT DEFAULT 0,
    score DOUBLE PRECISION DEFAULT 0.0,
    
    -- Status
    status VARCHAR(50) NOT NULL,
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
```

### Related Tables

- **post_images** - Stores image URLs for posts
- **post_hashtags** - Hashtags for content discovery
- **post_tags** - Tags for categorization
- **post_categories** - Category classification

### Indexes

15+ performance indexes on:
- `creator_id` - Fast user queries
- `created_at` - Feed sorting
- `visibility` - Access control
- `hashtags`, `tags` - Content discovery
- `views`, `likes` - Trending content

---

## 🔌 API Endpoints

### Base URL
```
http://localhost:8082/media/posts
```

### Authentication
All write operations require JWT authentication:
```
Authorization: Bearer <your-jwt-token>
```

---

### 1. Create Text Post

**Endpoint:** `POST /media/posts/text`  
**Content-Type:** `application/json`  
**Authentication:** Required

**Request Body:**
```json
{
  "title": "My First Post",
  "content": "Hello world! This is my first text post.",
  "hashtags": ["#hello", "#first"],
  "tags": ["general", "introduction"],
  "categories": ["lifestyle"],
  "language": "en",
  "visibility": "PUBLIC",
  "location": "New York, NY"
}
```

**cURL Example:**
```bash
curl -X POST http://localhost:8082/media/posts/text \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "My First Post",
    "content": "Hello world!",
    "hashtags": ["#hello"],
    "visibility": "PUBLIC"
  }'
```

**Response (201 Created):**
```json
{
  "id": 1,
  "creatorId": "1",
  "title": "My First Post",
  "content": "Hello world! This is my first text post.",
  "postType": "TEXT_ONLY",
  "imageUrls": [],
  "hashtags": ["#hello", "#first"],
  "tags": ["general", "introduction"],
  "categories": ["lifestyle"],
  "views": 0,
  "likes": 0,
  "shares": 0,
  "score": 0.0,
  "visibility": "PUBLIC",
  "language": "en",
  "location": "New York, NY",
  "status": "READY",
  "createdAt": "2025-12-04T10:30:00Z",
  "updatedAt": "2025-12-04T10:30:00Z"
}
```

---

### 2. Create Image Post

**Endpoint:** `POST /media/posts`  
**Content-Type:** `multipart/form-data`  
**Authentication:** Required

**Form Data:**
- `images` (required) - One or more image files (max 10)
- `title` (optional) - Post title
- `content` (optional) - Post caption/description
- `hashtags` (optional) - Array of hashtags
- `tags` (optional) - Array of tags
- `categories` (optional) - Array of categories
- `language` (optional) - Content language
- `visibility` (optional) - PUBLIC/PRIVATE/FOLLOWERS_ONLY
- `location` (optional) - Geographic location

**cURL Example (Single Image):**
```bash
curl -X POST http://localhost:8082/media/posts \
  -H "Authorization: Bearer $TOKEN" \
  -F "images=@photo1.jpg" \
  -F "title=Beautiful Sunset" \
  -F "content=Amazing sunset view today!" \
  -F "hashtags=#sunset,#photography" \
  -F "visibility=PUBLIC"
```

**cURL Example (Multiple Images):**
```bash
curl -X POST http://localhost:8082/media/posts \
  -H "Authorization: Bearer $TOKEN" \
  -F "images=@photo1.jpg" \
  -F "images=@photo2.jpg" \
  -F "images=@photo3.jpg" \
  -F "title=My Photo Album" \
  -F "content=Check out these cool photos!" \
  -F "hashtags=#photography" \
  -F "visibility=PUBLIC"
```

**Response (201 Created):**
```json
{
  "id": 2,
  "creatorId": "1",
  "title": "Beautiful Sunset",
  "content": "Amazing sunset view today!",
  "postType": "MIXED",
  "imageUrls": [
    "http://localhost:9000/media-files/posts/2/image-0.jpg"
  ],
  "hashtags": ["#sunset", "#photography"],
  "tags": [],
  "categories": [],
  "views": 0,
  "likes": 0,
  "shares": 0,
  "score": 0.0,
  "visibility": "PUBLIC",
  "status": "READY",
  "createdAt": "2025-12-04T10:35:00Z",
  "updatedAt": "2025-12-04T10:35:00Z"
}
```

---

### 3. Get Post by ID

**Endpoint:** `GET /media/posts/{id}`  
**Authentication:** Not required

```bash
curl http://localhost:8082/media/posts/1
```

**Note:** Viewing a post increments the view count.

---

### 4. Get Posts Feed

**Endpoint:** `GET /media/posts/feed`  
**Authentication:** Not required

**Query Parameters:**
- `page` (optional) - Page number (default: 0)
- `size` (optional) - Items per page (default: 20, max: 100)

```bash
curl "http://localhost:8082/media/posts/feed?page=0&size=10"
```

**Response:**
```json
[
  {
    "id": 2,
    "creatorId": "1",
    "title": "Beautiful Sunset",
    "postType": "MIXED",
    "imageUrls": ["http://..."],
    "views": 42,
    "likes": 15,
    ...
  },
  {
    "id": 1,
    "creatorId": "1",
    "title": "My First Post",
    "postType": "TEXT_ONLY",
    "views": 100,
    "likes": 30,
    ...
  }
]
```

---

### 5. Get Posts by Creator

**Endpoint:** `GET /media/posts/creator/{creatorId}`  
**Authentication:** Not required

```bash
curl "http://localhost:8082/media/posts/creator/1?page=0&size=10"
```

---

### 6. Record Interaction

**Endpoint:** `POST /media/posts/{id}/interaction`  
**Authentication:** Not required

**Query Parameters:**
- `type` - Interaction type: VIEW, LIKE, SHARE

```bash
# Like a post
curl -X POST "http://localhost:8082/media/posts/1/interaction?type=LIKE"

# Share a post
curl -X POST "http://localhost:8082/media/posts/1/interaction?type=SHARE"
```

---

### 7. Update Post Content

**Endpoint:** `PUT /media/posts/{id}`  
**Content-Type:** `application/json`  
**Authentication:** Required

```bash
curl -X PUT http://localhost:8082/media/posts/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"content": "Updated post content!"}'
```

---

### 8. Delete Post

**Endpoint:** `DELETE /media/posts/{id}`  
**Authentication:** Required

```bash
curl -X DELETE http://localhost:8082/media/posts/1 \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🧪 Usage Examples

### Example 1: Simple Text Status

```bash
TOKEN="your-jwt-token"

curl -X POST http://localhost:8082/media/posts/text \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "content": "Feeling great today! 😊",
    "hashtags": ["#mood", "#happy"],
    "visibility": "PUBLIC"
  }'
```

---

### Example 2: Photo with Caption

```bash
curl -X POST http://localhost:8082/media/posts \
  -H "Authorization: Bearer $TOKEN" \
  -F "images=@vacation.jpg" \
  -F "content=Best vacation ever! 🏖️" \
  -F "hashtags=#vacation,#beach,#summer" \
  -F "location=Maldives"
```

---

### Example 3: Photo Album

```bash
curl -X POST http://localhost:8082/media/posts \
  -H "Authorization: Bearer $TOKEN" \
  -F "images=@pic1.jpg" \
  -F "images=@pic2.jpg" \
  -F "images=@pic3.jpg" \
  -F "images=@pic4.jpg" \
  -F "title=My Trip to Paris" \
  -F "content=Amazing journey through the city of lights! 🗼" \
  -F "hashtags=#paris,#travel,#adventure"
```

---

### Example 4: Get User's Posts

```bash
# Get all posts by user ID 1
curl "http://localhost:8082/media/posts/creator/1?page=0&size=20"
```

---

### Example 5: Like and Share

```bash
POST_ID=1

# Like the post
curl -X POST "http://localhost:8082/media/posts/$POST_ID/interaction?type=LIKE"

# Share the post
curl -X POST "http://localhost:8082/media/posts/$POST_ID/interaction?type=SHARE"

# View updated stats
curl "http://localhost:8082/media/posts/$POST_ID"
```

---

## 🚀 Migration

### Apply Database Migration

```bash
# Run the migration script
./scripts/apply-posts-migration.sh
```

**Or manually:**
```bash
# Copy migration file to container
docker cp media-service/database-migration-posts.sql postgres-media:/tmp/

# Execute migration
docker exec -i postgres-media psql -U postgres -d mediadb -f /tmp/migration-posts.sql
```

### Verify Migration

```bash
# Check tables exist
docker exec postgres-media psql -U postgres -d mediadb -c "\dt" | grep post

# Expected output:
# posts
# post_images
# post_hashtags
# post_tags
# post_categories
```

---

## 🧪 Testing

### Test Text Post Creation

```bash
# 1. Login
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demo_user","password":"demo123"}' \
  | jq -r '.token')

# 2. Create text post
curl -X POST http://localhost:8082/media/posts/text \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "content": "Test post from API",
    "hashtags": ["#test"],
    "visibility": "PUBLIC"
  }' | jq '.'
```

### Test Image Post Creation

```bash
# Create a test image (if needed)
convert -size 800x600 xc:blue test-image.jpg

# Upload image post
curl -X POST http://localhost:8082/media/posts \
  -H "Authorization: Bearer $TOKEN" \
  -F "images=@test-image.jpg" \
  -F "content=Test image post" \
  -F "hashtags=#test" | jq '.'
```

### Test Feed Retrieval

```bash
# Get public feed
curl http://localhost:8082/media/posts/feed | jq '.'
```

---

## 📊 Comparison: Reels vs Posts

| Feature | Reels | Posts |
|---------|-------|-------|
| **Media Type** | Video only | Text, images, or both |
| **Max Files** | 1 video | Up to 10 images |
| **Processing** | Video + thumbnail | Image upload |
| **Endpoint** | `/media/reels` | `/media/posts` |
| **Use Case** | Short videos | Status updates, photos |
| **Content Length** | Video duration | Up to 10,000 characters |

---

## ✅ Features Summary

### What's Supported

- ✅ Text-only posts
- ✅ Single image posts
- ✅ Multiple images (up to 10)
- ✅ Mixed text + images
- ✅ Hashtags and tags
- ✅ Visibility control
- ✅ Interactions (view, like, share)
- ✅ Content editing
- ✅ Post deletion
- ✅ Pagination
- ✅ Creator filtering
- ✅ Secure authentication

### Coming Soon

- 🔜 Comments on posts
- 🔜 Post reactions (beyond likes)
- 🔜 Mentions (@username)
- 🔜 Post scheduling
- 🔜 Draft posts
- 🔜 Poll posts
- 🔜 Carousel posts

---

## 📝 Notes

### Image Requirements

- **Format:** JPG, PNG, GIF, WEBP
- **Max Size:** 10MB per image
- **Max Count:** 10 images per post
- **Storage:** MinIO (S3-compatible)

### Character Limits

- **Title:** 500 characters
- **Content:** 10,000 characters
- **Hashtag:** 255 characters each
- **Tag:** 255 characters each

### Visibility Options

- **PUBLIC** - Visible to everyone
- **PRIVATE** - Only creator can see
- **FOLLOWERS_ONLY** - Only followers can see

---

## 🆘 Troubleshooting

### Posts not appearing in feed?

Check status and visibility:
```bash
curl http://localhost:8082/media/posts/1 | jq '.status, .visibility'
```

Only posts with `status: "READY"` and `visibility: "PUBLIC"` appear in feed.

### Image upload failing?

Check:
1. File size (max 10MB per image)
2. File format (JPG, PNG, GIF, WEBP)
3. MinIO is running: `docker ps | grep minio`
4. MinIO bucket exists: Check MinIO console at http://localhost:9001

### Database migration failed?

Revert and retry:
```bash
# Check database logs
docker logs postgres-media

# Retry migration
./scripts/apply-posts-migration.sh
```

---

## 📚 Related Documentation

- [Media Service Overview](README.md)
- [Reels Feature Guide](QUICK_REFERENCE.md)
- [API Gateway](../api-gateway/README.md)
- [Authentication](docs/active/AUTHENTICATION_TESTING_GUIDE.md)

---

**Status:** ✅ READY TO USE  
**Date:** December 4, 2025  
**Version:** 3.0

