# Social Media Backend - AI Agent Integration Guide

**Version:** 1.0  
**Date:** December 25, 2025  
**Base URL:** `http://localhost:8080` (API Gateway)

---

## Table of Contents

1. [Architecture Overview](#architecture-overview)
2. [Authentication](#authentication)
3. [API Endpoints by Service](#api-endpoints-by-service)
4. [Common Request/Response Patterns](#common-requestresponse-patterns)
5. [Error Handling](#error-handling)
6. [Demo Credentials](#demo-credentials)
7. [Rate Limiting](#rate-limiting)
8. [WebSocket Connections](#websocket-connections)

---

## Architecture Overview

### Microservices Architecture

The backend consists of 8 microservices accessed through a unified API Gateway:

| Service | Internal Port | Purpose | Database |
|---------|--------------|---------|----------|
| **API Gateway** | 8080 | Unified entry point, routing, auth validation | Redis |
| **Auth Service** | 8084 | Authentication, registration, JWT tokens | PostgreSQL |
| **User Service** | 8081 | User accounts, profiles, settings | PostgreSQL |
| **Media Service** | 8082 | Posts, reels, media uploads | PostgreSQL + MinIO |
| **Feed Service** | 8083 | Personalized feeds, recommendations | MongoDB |
| **Comment Service** | 8085 | Comments, replies, threading | MongoDB |
| **Messaging Service** | 8087 | Direct messages, conversations | MongoDB |
| **Social Graph Service** | 8086 | Follow/unfollow, connections | MongoDB |

### API Gateway Routing

All requests go through the API Gateway (`http://localhost:8080`). The gateway:
- Routes requests to appropriate services
- Validates JWT tokens
- Adds `X-User-Id` header from JWT to requests
- Handles CORS
- Applies rate limiting

**Route Mapping:**
```
/api/v1/auth/**           → auth-service (port 8084)
/api/v1/webauthn/**       → auth-service (port 8084)
/api/v1/users/**          → user-service (port 8081)
/api/v1/accounts/**       → user-service (port 8081)
/api/v1/profiles/**       → user-service (port 8081)
/api/v1/media/**          → media-service (port 8082)
/api/v1/feed/**           → feed-service (port 8083)
/api/v1/comments/**       → comment-service (port 8085)
/api/v1/conversations/**  → messaging-service (port 8087)
/api/v1/messages/**       → messaging-service (port 8087)
/api/v1/social-graph/**   → social-graph-service (port 8086)
```

**Important:** The gateway uses `StripPrefix=1` filter, which removes `/api` from the path before forwarding.
- Client sends: `GET /api/v1/users/123`
- Gateway forwards to user-service: `GET /v1/users/123`

---

## Authentication

### JWT Token-Based Authentication

#### 1. Register a New User

**Endpoint:** `POST /api/v1/auth/register`

**Request:**
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "SecurePass@123"
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com"
}
```

#### 2. Login

**Endpoint:** `POST /api/v1/auth/login`

**Request:**
```json
{
  "identifier": "john_doe",
  "password": "SecurePass@123"
}
```

**Notes:**
- `identifier` can be either username OR email
- The system auto-detects which one you're using (email contains `@`)

**Response:** `200 OK`
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1
}
```

#### 3. Using the Token

For all authenticated endpoints, include the JWT token in the `Authorization` header:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

The API Gateway will:
1. Validate the token
2. Extract the user ID from the token
3. Add `X-User-Id` header to the request before forwarding to services
4. Return 401 Unauthorized if token is invalid/expired

#### 4. Get Current User Info

**Endpoint:** `GET /api/v1/auth/me`  
**Authentication:** Required

**Response:**
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com"
}
```

#### 5. Password Reset Flow

**Step 1: Request Reset**
```
POST /api/v1/auth/forgot-password
{
  "email": "john@example.com"
}
```

**Step 2: Reset Password**
```
POST /api/v1/auth/reset-password
{
  "token": "reset-token-from-email",
  "newPassword": "NewSecurePass@123"
}
```

#### 6. Email Verification

**Verify Email:**
```
GET /api/v1/auth/verify-email?token={verification-token}
```

**Resend Verification:**
```
POST /api/v1/auth/resend-verification
{
  "email": "john@example.com"
}
```

---

## API Endpoints by Service

### 🔷 User Service

The User Service has **3 separate controllers** with different purposes:

#### A. Accounts API (`/api/v1/accounts/**`)
Core account management - email, password, verification status

**Create Account**
```
POST /api/v1/accounts
{
  "email": "user@example.com",
  "password": "SecurePass@123",
  "username": "john_doe"
}
```

**Get Account by ID**
```
GET /api/v1/accounts/{userId}
Auth: Required
```

**Get Account by Email**
```
GET /api/v1/accounts/email/{email}
Auth: Required
```

**Update Account**
```
PUT /api/v1/accounts/{userId}
Auth: Required
{
  "email": "newemail@example.com",
  "verified": true
}
```

#### B. Users API (`/api/v1/users/**`)
Admin/internal operations - full user data

**Get All Users** (Admin only)
```
GET /api/v1/users
Auth: Required
```

**Get User by ID**
```
GET /api/v1/users/{id}
Auth: Required
```

**Get User by Email** (Internal)
```
GET /api/v1/users/email/{email}
Auth: Required
```

**Get User by Username** (Internal)
```
GET /api/v1/users/username/{username}
Auth: Required
```

**Create User** (Registration)
```
POST /api/v1/users
{
  "username": "john_doe",
  "email": "john@example.com",
  "fullName": "John Doe",
  "bio": "Software developer"
}
```

**Update User** (Admin)
```
PUT /api/v1/users/{id}
Auth: Required
{
  "fullName": "John Smith",
  "bio": "Updated bio"
}
```

**Delete User** (Admin)
```
DELETE /api/v1/users/{id}
Auth: Required
```

#### C. Profiles API (`/api/v1/profiles/**`)
Public-facing with privacy controls

**Get Public Profile by ID**
```
GET /api/v1/profiles/{userId}
```
Returns public info only (no email, phone, birthdate)

**Get Public Profile by Username**
```
GET /api/v1/profiles/username/{username}
```

**Get Your Own Profile**
```
GET /api/v1/profiles/me
Auth: Required
Header: X-User-Id (automatically added by gateway)
```
Returns full profile including private data

**Update Your Profile**
```
PUT /api/v1/profiles/me
Auth: Required
Header: X-User-Id (automatically added by gateway)
{
  "fullName": "John Doe",
  "bio": "Updated bio",
  "location": "New York",
  "website": "https://johndoe.com"
}
```

**User Settings**
```
GET /api/v1/users/{userId}/settings
PUT /api/v1/users/{userId}/settings
Auth: Required
```

**User Preferences**
```
GET /api/v1/users/{userId}/preferences
PUT /api/v1/users/{userId}/preferences
Auth: Required
```

---

### 🔷 Media Service

#### Posts API (`/api/v1/media/posts/**`)

**Create Text Post**
```
POST /api/v1/media/posts/text
Auth: Required
Content-Type: application/json

{
  "title": "My First Post",
  "content": "Hello, world!",
  "hashtags": ["hello", "firstpost"],
  "tags": ["@user1"],
  "categories": ["Technology", "Lifestyle"],
  "language": "en",
  "visibility": "PUBLIC",
  "location": "New York, NY"
}
```

**Create Image Post**
```
POST /api/v1/media/posts
Auth: Required
Content-Type: multipart/form-data

Form Data:
- images: [File, File, ...]
- title: "My Photo Post"
- content: "Check out these photos!"
- hashtags: ["photos", "travel"]
- categories: ["Travel"]
- visibility: "PUBLIC"
```

**Get Post by ID**
```
GET /api/v1/media/posts/{postId}
```

**Get Posts by Creator**
```
GET /api/v1/media/posts/creator/{creatorId}?page=0&size=20
```

**Update Post**
```
PUT /api/v1/media/posts/{postId}
Auth: Required
{
  "title": "Updated Title",
  "content": "Updated content"
}
```

**Delete Post**
```
DELETE /api/v1/media/posts/{postId}
Auth: Required
```

#### Reels API (`/api/v1/media/reels/**`)

**Upload Reel**
```
POST /api/v1/media/reels
Auth: Required
Content-Type: multipart/form-data

Form Data:
- file: [Video File]
- title: "My First Reel"
- description: "Check this out!"
- hashtags: ["reel", "video"]
- tags: ["@user1"]
- categoryBoxes: ["Entertainment"]
- language: "en"
- visibility: "PUBLIC"
- location: "Los Angeles, CA"
```

**Chunked Upload (for large videos)**

*Initialize:*
```
POST /api/v1/media/reels/chunked/init
Auth: Required
{
  "fileName": "large-video.mp4",
  "totalSize": 104857600,
  "chunkSize": 5242880,
  "title": "Large Video",
  "description": "Uploaded in chunks"
}

Response:
{
  "sessionId": "session-uuid-123",
  "uploadUrl": "/api/v1/media/reels/chunked/upload/session-uuid-123",
  "totalChunks": 20
}
```

*Upload Chunk:*
```
POST /api/v1/media/reels/chunked/upload/{sessionId}
Auth: Required
Content-Type: multipart/form-data

Form Data:
- chunk: [Binary data]
- chunkIndex: 0
```

*Complete Upload:*
```
POST /api/v1/media/reels/chunked/complete/{sessionId}
Auth: Required
```

**Get Reel by ID**
```
GET /api/v1/media/reels/{reelId}
```

**Get Reels by Creator**
```
GET /api/v1/media/reels/creator/{creatorId}?page=0&size=20
```

**Search Reels**
```
GET /api/v1/media/reels/search?query=funny&page=0&size=20
```

**Record Interaction**
```
POST /api/v1/media/reels/{reelId}/interactions
Auth: Required
{
  "type": "VIEW",
  "watchTimeMs": 15000,
  "completionRate": 0.85
}
```
Interaction types: `VIEW`, `LIKE`, `SHARE`, `SAVE`

**Update Reel**
```
PUT /api/v1/media/reels/{reelId}
Auth: Required
{
  "title": "Updated Title",
  "description": "Updated description"
}
```

**Delete Reel**
```
DELETE /api/v1/media/reels/{reelId}
Auth: Required
```

---

### 🔷 Feed Service

**Get Personalized Feed**
```
GET /api/v1/feed?userId={userId}&count=100
```
- Returns ranked list of reels based on user preferences
- `count`: 1-200 (default: 100)

**Get Recommendations**
```
GET /api/v1/feed/recommend?userId={userId}&count=100
```
- ML-powered recommendations
- `count`: 1-200 (default: 100)

**Record Interaction** (for ranking)
```
POST /api/v1/feed/interaction
{
  "userId": "user123",
  "reelId": "reel456",
  "interactionType": "LIKE",
  "watchTimeMs": 30000,
  "timestamp": "2025-12-25T10:30:00Z"
}
```

**Update User Category Weights** (Webhook - internal)
```
POST /api/v1/feed/users/{userId}/categories
{
  "categoryWeights": {
    "Technology": 0.8,
    "Sports": 0.6,
    "Music": 0.4
  },
  "replace": false
}
```

---

### 🔷 Comment Service

**Create Comment**
```
POST /api/v1/comments
Auth: Required
{
  "postId": "post123",
  "authorId": "user456",
  "content": "Great post!",
  "authorUsername": "john_doe",
  "authorAvatarUrl": "https://example.com/avatar.jpg"
}
```

**Create Reply**
```
POST /api/v1/comments/replies
Auth: Required
{
  "parentCommentId": "comment123",
  "postId": "post123",
  "authorId": "user456",
  "content": "Thanks!",
  "authorUsername": "john_doe"
}
```

**Get Comment**
```
GET /api/v1/comments/{commentId}
```

**Get Comments for Post**
```
GET /api/v1/comments/post/{postId}?page=0&size=20&sortBy=createdAt
```

**Get Replies to Comment**
```
GET /api/v1/comments/{commentId}/replies?page=0&size=10
```

**Update Comment**
```
PUT /api/v1/comments/{commentId}
Auth: Required
{
  "content": "Updated comment text"
}
```

**Delete Comment**
```
DELETE /api/v1/comments/{commentId}
Auth: Required
```

**Like Comment**
```
POST /api/v1/comments/{commentId}/like
Auth: Required
{
  "userId": "user456"
}
```

**Unlike Comment**
```
DELETE /api/v1/comments/{commentId}/like
Auth: Required
{
  "userId": "user456"
}
```

---

### 🔷 Messaging Service

#### Conversations API

**Create Conversation**
```
POST /api/v1/conversations
Auth: Required
Header: X-User-Id (auto-added by gateway)
{
  "title": "Project Discussion",
  "participantIds": ["user2", "user3"],
  "isGroup": true
}
```

**Get User's Conversations**
```
GET /api/v1/conversations
Auth: Required
Header: X-User-Id (auto-added by gateway)
```

**Get Conversation Details**
```
GET /api/v1/conversations/{conversationId}
Auth: Required
Header: X-User-Id (auto-added by gateway)
```

**Add Participant**
```
POST /api/v1/conversations/{conversationId}/participants/{participantId}
Auth: Required
Header: X-User-Id (auto-added by gateway)
```

**Remove Participant**
```
DELETE /api/v1/conversations/{conversationId}/participants/{participantId}
Auth: Required
Header: X-User-Id (auto-added by gateway)
```

**Leave Conversation**
```
POST /api/v1/conversations/{conversationId}/leave
Auth: Required
Header: X-User-Id (auto-added by gateway)
```

#### Messages API

**Send Message**
```
POST /api/v1/messages
Auth: Required
Header: X-User-Id (auto-added by gateway)
{
  "conversationId": "conv123",
  "content": "Hello, everyone!",
  "type": "TEXT"
}
```
Message types: `TEXT`, `IMAGE`, `VIDEO`, `FILE`

**Get Conversation Messages**
```
GET /api/v1/messages?conversationId={conversationId}&page=0&size=50
Auth: Required
Header: X-User-Id (auto-added by gateway)
```

**Get Message by ID**
```
GET /api/v1/messages/{messageId}
Auth: Required
Header: X-User-Id (auto-added by gateway)
```

**Update Message** (edit)
```
PUT /api/v1/messages/{messageId}
Auth: Required
Header: X-User-Id (auto-added by gateway)
{
  "content": "Updated message content"
}
```

**Delete Message**
```
DELETE /api/v1/messages/{messageId}
Auth: Required
Header: X-User-Id (auto-added by gateway)
```

**Mark as Read**
```
POST /api/v1/messages/{messageId}/read
Auth: Required
Header: X-User-Id (auto-added by gateway)
```

---

### 🔷 Social Graph Service

**Follow User**
```
POST /api/v1/social-graph/follow
Auth: Required
{
  "followerId": "user123",
  "followeeId": "user456"
}
```

**Unfollow User**
```
POST /api/v1/social-graph/unfollow
Auth: Required
{
  "followerId": "user123",
  "followeeId": "user456"
}
```

**Block User**
```
POST /api/v1/social-graph/block
Auth: Required
{
  "followerId": "user123",
  "followeeId": "user456"
}
```

**Get User Connections**
```
GET /api/v1/social-graph/users/{userId}/connections?type=FOLLOWERS
```
Types: `FOLLOWERS`, `FOLLOWING`, `BLOCKED`

**Get Mutual Connections**
```
GET /api/v1/social-graph/users/{userId1}/mutual/{userId2}
```

**Get Follower Count**
```
GET /api/v1/social-graph/users/{userId}/followers/count
```

**Get Following Count**
```
GET /api/v1/social-graph/users/{userId}/following/count
```

---

## Common Request/Response Patterns

### Pagination

Most list endpoints support pagination:

**Query Parameters:**
- `page` - Page number (0-based, default: 0)
- `size` - Items per page (default: 20, max varies by endpoint)
- `sortBy` - Sort field (default varies by endpoint)
- `sortDir` - Sort direction: `ASC` or `DESC`

**Example:**
```
GET /api/v1/media/posts/creator/123?page=0&size=20&sortBy=createdAt&sortDir=DESC
```

**Response Format:**
```json
{
  "content": [...],
  "totalElements": 150,
  "totalPages": 8,
  "size": 20,
  "number": 0,
  "first": true,
  "last": false
}
```

### File Uploads

**Single File:**
```
Content-Type: multipart/form-data

--boundary
Content-Disposition: form-data; name="file"; filename="image.jpg"
Content-Type: image/jpeg

[binary data]
--boundary--
```

**Multiple Files:**
```
Content-Type: multipart/form-data

--boundary
Content-Disposition: form-data; name="images"; filename="image1.jpg"
Content-Type: image/jpeg

[binary data]
--boundary
Content-Disposition: form-data; name="images"; filename="image2.jpg"
Content-Type: image/jpeg

[binary data]
--boundary--
```

### Response Timestamps

All timestamps are in ISO 8601 format with UTC timezone:
```
"2025-12-25T10:30:00.000Z"
```

---

## Error Handling

### Standard Error Response

```json
{
  "error": "Error Type",
  "message": "Human-readable error message",
  "timestamp": "2025-12-25T10:30:00.000Z",
  "path": "/api/v1/users/123"
}
```

### HTTP Status Codes

| Code | Meaning | Common Scenarios |
|------|---------|------------------|
| 200 | OK | Successful GET, PUT, DELETE |
| 201 | Created | Successful POST creating a resource |
| 204 | No Content | Successful DELETE with no response body |
| 400 | Bad Request | Validation errors, malformed request |
| 401 | Unauthorized | Missing or invalid JWT token |
| 403 | Forbidden | Valid token but insufficient permissions |
| 404 | Not Found | Resource doesn't exist |
| 409 | Conflict | Duplicate resource (e.g., username taken) |
| 429 | Too Many Requests | Rate limit exceeded |
| 500 | Internal Server Error | Server-side error |

### Common Error Scenarios

**Missing Authentication:**
```json
{
  "error": "Authentication required",
  "message": "You must be logged in to access this resource",
  "statusCode": 401
}
```

**Invalid Token:**
```json
{
  "error": "Invalid token",
  "message": "JWT token is expired or malformed",
  "statusCode": 401
}
```

**Validation Error:**
```json
{
  "error": "Validation failed",
  "message": "Invalid input data",
  "fields": {
    "email": "Email format is invalid",
    "password": "Password must be at least 8 characters"
  },
  "statusCode": 400
}
```

**Resource Not Found:**
```json
{
  "error": "Not found",
  "message": "User with ID 999 not found",
  "statusCode": 404
}
```

---

## Demo Credentials

For testing purposes, a demo user is pre-configured:

**Username:** `demotest`  
**Email:** `demotest@example.com`  
**Password:** `Demo@test1`

**Login Example:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "demotest",
    "password": "Demo@test1"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1
}
```

---

## Rate Limiting

The API Gateway implements rate limiting using Redis:

**Default Limits:**
- Capacity: 100 requests per time window
- Refill: 10 tokens per second
- Window: 1 second

**Headers in Response:**
```
X-RateLimit-Remaining: 95
X-RateLimit-Limit: 100
```

**When Rate Limit Exceeded:**
```
HTTP/1.1 429 Too Many Requests
{
  "error": "Rate limit exceeded",
  "message": "Too many requests. Please try again later.",
  "retryAfter": 10
}
```

---

## WebSocket Connections

### Messaging Service WebSocket

**Important:** WebSocket connections bypass the API Gateway and connect directly to the messaging service.

**Connection URL:**
```
ws://localhost:8087/ws
```

**Authentication:**
```javascript
const socket = new WebSocket('ws://localhost:8087/ws');

// Send authentication message immediately after connection
socket.onopen = () => {
  socket.send(JSON.stringify({
    type: 'AUTH',
    token: 'your-jwt-token-here'
  }));
};

socket.onmessage = (event) => {
  const message = JSON.parse(event.data);
  console.log('Received:', message);
};
```

**Send Message via WebSocket:**
```javascript
socket.send(JSON.stringify({
  type: 'MESSAGE',
  conversationId: 'conv123',
  content: 'Hello from WebSocket!',
  messageType: 'TEXT'
}));
```

**Message Types:**
- `AUTH` - Authentication
- `MESSAGE` - Send a message
- `TYPING` - Typing indicator
- `READ` - Mark as read
- `PING` - Keep-alive ping

---

## CORS Configuration

**Allowed Origins:**
- `http://localhost:3000` (React default)
- `http://localhost:5173` (Vite default)

**Allowed Methods:**
- GET, POST, PUT, DELETE, OPTIONS

**Allowed Headers:**
- `*` (all headers)

**Credentials:**
- Supported (cookies, authorization headers)

---

## Infrastructure Details

### Database Ports (for direct access if needed)

| Database | Port | Credentials |
|----------|------|-------------|
| PostgreSQL (Auth) | 5432 | postgres/postgres (authdb) |
| PostgreSQL (User) | 5433 | postgres/postgres (userdb) |
| PostgreSQL (Media) | 5434 | postgres/postgres (mediadb) |
| MongoDB | 27017 | admin/admin123 |
| Redis | 6379 | (no password) |
| MinIO | 9000 | minioadmin/minioadmin |
| MinIO Console | 9001 | minioadmin/minioadmin |

### Service Health Checks

**API Gateway Health:**
```
GET http://localhost:8080/actuator/health
```

**Individual Service Health:**
```
GET http://localhost:8081/actuator/health  (user-service)
GET http://localhost:8082/actuator/health  (media-service)
GET http://localhost:8083/actuator/health  (feed-service)
GET http://localhost:8084/actuator/health  (auth-service)
GET http://localhost:8085/actuator/health  (comment-service)
GET http://localhost:8086/actuator/health  (social-graph-service)
GET http://localhost:8087/actuator/health  (messaging-service)
```

---

## Quick Start Example

### Complete User Journey

```javascript
// 1. Register a new user
const registerResponse = await fetch('http://localhost:8080/api/v1/auth/register', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    username: 'alice',
    email: 'alice@example.com',
    password: 'SecurePass@123'
  })
});
const user = await registerResponse.json();
console.log('User created:', user);

// 2. Login
const loginResponse = await fetch('http://localhost:8080/api/v1/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    identifier: 'alice',
    password: 'SecurePass@123'
  })
});
const { token, userId } = await loginResponse.json();
console.log('Logged in, token:', token);

// 3. Create a post
const postResponse = await fetch('http://localhost:8080/api/v1/media/posts/text', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${token}`
  },
  body: JSON.stringify({
    title: 'Hello World',
    content: 'This is my first post!',
    hashtags: ['hello', 'firstpost'],
    visibility: 'PUBLIC'
  })
});
const post = await postResponse.json();
console.log('Post created:', post);

// 4. Get personalized feed
const feedResponse = await fetch(
  `http://localhost:8080/api/v1/feed?userId=${userId}&count=20`,
  {
    headers: { 'Authorization': `Bearer ${token}` }
  }
);
const feed = await feedResponse.json();
console.log('Feed:', feed);

// 5. Comment on a post
const commentResponse = await fetch('http://localhost:8080/api/v1/comments', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${token}`
  },
  body: JSON.stringify({
    postId: post.id,
    authorId: userId.toString(),
    content: 'Great post!',
    authorUsername: 'alice'
  })
});
const comment = await commentResponse.json();
console.log('Comment created:', comment);

// 6. Follow another user
const followResponse = await fetch('http://localhost:8080/api/v1/social-graph/follow', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${token}`
  },
  body: JSON.stringify({
    followerId: userId.toString(),
    followeeId: '2'
  })
});
console.log('Followed user 2');
```

---

## Additional Resources

- **API Gateway Config:** `/api-gateway/src/main/resources/application.yml`
- **Demo Credentials:** `DEMO_CREDENTIALS_UPDATED.md`
- **Local Setup Guide:** `LOCAL_SETUP_GUIDE.md`
- **Service Health Check Script:** `check-services-health.sh`

---

## Support & Troubleshooting

### Common Issues

**1. 401 Unauthorized on protected endpoints**
- Ensure you're including the JWT token in the `Authorization: Bearer {token}` header
- Check if the token has expired (tokens expire after 24 hours by default)
- Re-login to get a fresh token

**2. 404 Not Found on API calls**
- Verify you're using the correct base URL: `http://localhost:8080`
- Check that the API Gateway is running
- Ensure the path includes `/api` prefix (e.g., `/api/v1/users`, not `/v1/users`)

**3. CORS errors from browser**
- Ensure your frontend origin is in the allowed origins list (localhost:3000 or localhost:5173)
- Check if the API Gateway is properly configured

**4. Service not responding**
- Run health checks: `./check-services-health.sh`
- Check individual service logs
- Verify infrastructure services (PostgreSQL, MongoDB, Redis) are running

### Getting Logs

```bash
# API Gateway logs
docker logs api-gateway

# Individual service logs
docker logs user-service
docker logs media-service
docker logs feed-service
# etc.
```

---

**End of Documentation**

For the latest updates and detailed implementation guides, refer to the project's main README.md and documentation files.

