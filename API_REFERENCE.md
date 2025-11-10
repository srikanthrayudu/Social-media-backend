# API Reference

Complete API documentation for all microservices.

**Base URL:** `http://localhost:8080` (API Gateway)

---

## 🔐 Authentication

All endpoints (except `/api/auth/register` and `/api/auth/login`) require JWT authentication.

**Header:**
```
Authorization: Bearer <your_jwt_token>
```

---

## Auth Service

### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "SecurePass123!"
}
```

**Response:** `201 Created`
```json
{
  "userId": "123e4567-e89b-12d3-a456-426614174000",
  "username": "johndoe",
  "email": "john@example.com",
  "message": "User registered successfully"
}
```

---

### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "johndoe",
  "password": "SecurePass123!"
}
```

**Response:** `200 OK`
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIs...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
  "tokenType": "Bearer",
  "expiresIn": 86400
}
```

---

### Refresh Token
```http
POST /api/auth/refresh
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzI1NiIs..."
}
```

**Response:** `200 OK`
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIs...",
  "expiresIn": 86400
}
```

---

### Logout
```http
POST /api/auth/logout
Authorization: Bearer <token>
```

**Response:** `200 OK`
```json
{
  "message": "Logged out successfully"
}
```

---

## User Service

### Get Current User
```http
GET /api/users/me
Authorization: Bearer <token>
```

**Response:** `200 OK`
```json
{
  "userId": "123e4567-e89b-12d3-a456-426614174000",
  "username": "johndoe",
  "email": "john@example.com",
  "displayName": "John Doe",
  "bio": "Content creator",
  "avatarUrl": "https://s3.../avatar.jpg",
  "createdAt": "2025-01-15T10:30:00Z"
}
```

---

### Update Profile
```http
PUT /api/users/me
Authorization: Bearer <token>
Content-Type: application/json

{
  "displayName": "John Doe",
  "bio": "Tech enthusiast & content creator",
  "avatarUrl": "https://s3.../new-avatar.jpg"
}
```

**Response:** `200 OK`
```json
{
  "message": "Profile updated successfully",
  "user": { ... }
}
```

---

### Get User by ID
```http
GET /api/users/{userId}
Authorization: Bearer <token>
```

**Response:** `200 OK`
```json
{
  "userId": "123e4567-e89b-12d3-a456-426614174000",
  "username": "johndoe",
  "displayName": "John Doe",
  "bio": "Content creator",
  "avatarUrl": "https://s3.../avatar.jpg",
  "followersCount": 1250,
  "followingCount": 380
}
```

---

## Media Service

### Upload Video (Reel)
```http
POST /api/media/reels
Authorization: Bearer <token>
Content-Type: multipart/form-data

file: <video_file.mp4>
title: "My Amazing Video"
description: "Check out this cool content!"
hashtags: ["tech", "tutorial", "coding"]
category: "Education"
language: "en"
visibility: "PUBLIC"
```

**Response:** `201 Created`
```json
{
  "reelId": "789e4567-e89b-12d3-a456-426614174999",
  "title": "My Amazing Video",
  "description": "Check out this cool content!",
  "videoUrl": "https://s3.../videos/789e4567....mp4",
  "thumbnailUrl": "https://s3.../thumbnails/789e4567....jpg",
  "duration": 45,
  "hashtags": ["tech", "tutorial", "coding"],
  "category": "Education",
  "uploadTimestamp": "2025-11-08T14:30:00Z",
  "viewCount": 0,
  "likeCount": 0
}
```

---

### Get All Reels
```http
GET /api/media/reels?page=0&size=20&sort=uploadTimestamp,desc
Authorization: Bearer <token>
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "reelId": "789e4567-e89b-12d3-a456-426614174999",
      "creatorId": "123e4567-e89b-12d3-a456-426614174000",
      "creatorUsername": "johndoe",
      "title": "My Amazing Video",
      "videoUrl": "https://s3.../videos/...",
      "thumbnailUrl": "https://s3.../thumbnails/...",
      "duration": 45,
      "viewCount": 1250,
      "likeCount": 150,
      "uploadTimestamp": "2025-11-08T14:30:00Z"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "totalPages": 10,
    "totalElements": 195
  }
}
```

---

### Get Reel by ID
```http
GET /api/media/reels/{reelId}
Authorization: Bearer <token>
```

**Response:** `200 OK`
```json
{
  "reelId": "789e4567-e89b-12d3-a456-426614174999",
  "creatorId": "123e4567-e89b-12d3-a456-426614174000",
  "creatorUsername": "johndoe",
  "title": "My Amazing Video",
  "description": "Check out this cool content!",
  "videoUrl": "https://s3.../videos/...",
  "thumbnailUrl": "https://s3.../thumbnails/...",
  "duration": 45,
  "hashtags": ["tech", "tutorial", "coding"],
  "category": "Education",
  "language": "en",
  "visibility": "PUBLIC",
  "uploadTimestamp": "2025-11-08T14:30:00Z",
  "viewCount": 1250,
  "likeCount": 150
}
```

---

### Update Reel
```http
PUT /api/media/reels/{reelId}
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Updated Title",
  "description": "Updated description",
  "visibility": "PRIVATE"
}
```

**Response:** `200 OK`

---

### Delete Reel
```http
DELETE /api/media/reels/{reelId}
Authorization: Bearer <token>
```

**Response:** `204 No Content`

---

## Feed Service

### Get Personalized Feed
```http
GET /api/feed?page=0&size=20
Authorization: Bearer <token>
```

**Response:** `200 OK`
```json
{
  "reels": [
    {
      "reelId": "789e4567-e89b-12d3-a456-426614174999",
      "creatorId": "123e4567-e89b-12d3-a456-426614174000",
      "creatorUsername": "johndoe",
      "title": "My Amazing Video",
      "videoUrl": "https://s3.../videos/...",
      "thumbnailUrl": "https://s3.../thumbnails/...",
      "duration": 45,
      "viewCount": 1250,
      "likeCount": 150,
      "score": 0.95
    }
  ],
  "page": 0,
  "size": 20,
  "hasMore": true
}
```

---

### Record Interaction
```http
POST /api/feed/interactions
Authorization: Bearer <token>
Content-Type: application/json

{
  "reelId": "789e4567-e89b-12d3-a456-426614174999",
  "interactionType": "LIKE",
  "durationWatched": 42
}
```

**Interaction Types:** `VIEW`, `LIKE`, `SHARE`, `COMMENT`

**Response:** `201 Created`
```json
{
  "message": "Interaction recorded",
  "interactionId": "456e4567-e89b-12d3-a456-426614174888"
}
```

---

### Get Trending Reels
```http
GET /api/feed/trending?hours=24&limit=50
Authorization: Bearer <token>
```

**Response:** `200 OK`
```json
{
  "trending": [
    {
      "reelId": "...",
      "title": "...",
      "viewCount": 50000,
      "likeCount": 5000,
      "trendingScore": 0.98
    }
  ]
}
```

---

## Messaging Service

### Get Conversations
```http
GET /api/messaging/conversations
Authorization: Bearer <token>
```

**Response:** `200 OK`
```json
{
  "conversations": [
    {
      "conversationId": "conv-123",
      "participants": [
        {
          "userId": "123e4567...",
          "username": "johndoe"
        },
        {
          "userId": "456e4567...",
          "username": "janedoe"
        }
      ],
      "lastMessage": {
        "content": "Hey, how are you?",
        "timestamp": "2025-11-08T15:30:00Z",
        "senderId": "456e4567..."
      },
      "unreadCount": 2
    }
  ]
}
```

---

### Create Conversation
```http
POST /api/messaging/conversations
Authorization: Bearer <token>
Content-Type: application/json

{
  "participantIds": [
    "123e4567-e89b-12d3-a456-426614174000",
    "456e4567-e89b-12d3-a456-426614174111"
  ],
  "name": "Group Chat"
}
```

**Response:** `201 Created`
```json
{
  "conversationId": "conv-123",
  "participants": [...],
  "createdAt": "2025-11-08T15:30:00Z"
}
```

---

### Get Messages
```http
GET /api/messaging/conversations/{conversationId}/messages?page=0&size=50
Authorization: Bearer <token>
```

**Response:** `200 OK`
```json
{
  "messages": [
    {
      "messageId": "msg-789",
      "conversationId": "conv-123",
      "senderId": "456e4567...",
      "senderUsername": "janedoe",
      "content": "Hey, how are you?",
      "timestamp": "2025-11-08T15:30:00Z",
      "readBy": ["123e4567..."],
      "reactions": []
    }
  ],
  "page": 0,
  "hasMore": true
}
```

---

### Send Message
```http
POST /api/messaging/conversations/{conversationId}/messages
Authorization: Bearer <token>
Content-Type: application/json

{
  "content": "I'm doing great, thanks!"
}
```

**Response:** `201 Created`
```json
{
  "messageId": "msg-790",
  "timestamp": "2025-11-08T15:31:00Z"
}
```

---

### WebSocket Connection
```javascript
// Connect to WebSocket
const ws = new WebSocket('ws://localhost:8080/ws/messaging');

// Authenticate
ws.send(JSON.stringify({
  type: 'AUTH',
  token: 'your_jwt_token'
}));

// Subscribe to conversation
ws.send(JSON.stringify({
  type: 'SUBSCRIBE',
  conversationId: 'conv-123'
}));

// Receive messages
ws.onmessage = (event) => {
  const message = JSON.parse(event.data);
  console.log('New message:', message);
};
```

---

## Error Responses

All error responses follow this format:

```json
{
  "timestamp": "2025-11-08T15:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/media/reels",
  "errors": [
    {
      "field": "title",
      "message": "Title is required"
    }
  ]
}
```

### Common Status Codes
- `200 OK` - Success
- `201 Created` - Resource created
- `204 No Content` - Success with no body
- `400 Bad Request` - Invalid request data
- `401 Unauthorized` - Missing or invalid token
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `409 Conflict` - Resource conflict
- `500 Internal Server Error` - Server error

---

## Rate Limiting

Current limits (per user):
- Authentication endpoints: 10 requests/minute
- Upload endpoints: 5 requests/minute
- General endpoints: 100 requests/minute

**Headers:**
```
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 95
X-RateLimit-Reset: 1699450800
```

---

## Pagination

All list endpoints support pagination:

**Query Parameters:**
- `page` - Page number (0-indexed, default: 0)
- `size` - Items per page (default: 20, max: 100)
- `sort` - Sort field and direction (e.g., `createdAt,desc`)

---

## Testing with cURL

See examples in each service's `postman/` directory, or use these cURL commands as a starting point.

---

For more details, check individual service READMEs and Postman collections.

