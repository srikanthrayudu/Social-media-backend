# AI Agent Quick Reference - Social Media Backend

## 🚀 Quick Start

**Base URL:** `http://localhost:8080`

**Demo Login:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier": "demotest", "password": "Demo@test1"}'
```

**Use Token in Requests:**
```
Authorization: Bearer {your-token-here}
```

---

## 📋 Endpoint Quick List

### Authentication (/api/v1/auth/**)
| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| POST | `/register` | ❌ | Create new user |
| POST | `/login` | ❌ | Login (get JWT token) |
| GET | `/me` | ✅ | Get current user info |
| POST | `/forgot-password` | ❌ | Request password reset |
| POST | `/reset-password` | ❌ | Reset password with token |
| GET | `/verify-email?token=` | ❌ | Verify email address |
| POST | `/resend-verification` | ❌ | Resend verification email |

### User Accounts (/api/v1/accounts/**)
| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| POST | `/` | ❌ | Create account |
| GET | `/{userId}` | ✅ | Get account by ID |
| GET | `/email/{email}` | ✅ | Get account by email |
| PUT | `/{userId}` | ✅ | Update account |

### User Profiles (/api/v1/profiles/**)
| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| GET | `/{userId}` | ❌ | Get public profile |
| GET | `/username/{username}` | ❌ | Get profile by username |
| GET | `/me` | ✅ | Get own full profile |
| PUT | `/me` | ✅ | Update own profile |

### User Management (/api/v1/users/**) - Admin/Internal
| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| GET | `/` | ✅ | Get all users |
| GET | `/{id}` | ✅ | Get user by ID |
| GET | `/email/{email}` | ✅ | Get user by email |
| GET | `/username/{username}` | ✅ | Get user by username |
| POST | `/` | ❌ | Create user |
| PUT | `/{id}` | ✅ | Update user |
| DELETE | `/{id}` | ✅ | Delete user |
| GET | `/{userId}/settings` | ✅ | Get user settings |
| PUT | `/{userId}/settings` | ✅ | Update settings |
| GET | `/{userId}/preferences` | ✅ | Get preferences |
| PUT | `/{userId}/preferences` | ✅ | Update preferences |

### Posts (/api/v1/media/posts/**)
| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| POST | `/text` | ✅ | Create text post |
| POST | `/` | ✅ | Create image post (multipart) |
| GET | `/{postId}` | ❌ | Get post by ID |
| GET | `/creator/{creatorId}` | ❌ | Get user's posts |
| PUT | `/{postId}` | ✅ | Update post |
| DELETE | `/{postId}` | ✅ | Delete post |

### Reels (/api/v1/media/reels/**)
| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| POST | `/` | ✅ | Upload reel (multipart) |
| POST | `/chunked/init` | ✅ | Init chunked upload |
| POST | `/chunked/upload/{sessionId}` | ✅ | Upload chunk |
| POST | `/chunked/complete/{sessionId}` | ✅ | Complete upload |
| GET | `/{reelId}` | ❌ | Get reel by ID |
| GET | `/creator/{creatorId}` | ❌ | Get user's reels |
| GET | `/search?query=` | ❌ | Search reels |
| POST | `/{reelId}/interactions` | ✅ | Record interaction |
| PUT | `/{reelId}` | ✅ | Update reel |
| DELETE | `/{reelId}` | ✅ | Delete reel |

### Feed (/api/v1/feed/**)
| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| GET | `/?userId={id}&count=100` | ❌ | Get personalized feed |
| GET | `/recommend?userId={id}&count=100` | ❌ | Get recommendations |
| POST | `/interaction` | ❌ | Record interaction |

### Comments (/api/v1/comments/**)
| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| POST | `/` | ✅ | Create comment |
| POST | `/replies` | ✅ | Create reply |
| GET | `/{commentId}` | ❌ | Get comment |
| GET | `/post/{postId}` | ❌ | Get post comments |
| GET | `/{commentId}/replies` | ❌ | Get comment replies |
| PUT | `/{commentId}` | ✅ | Update comment |
| DELETE | `/{commentId}` | ✅ | Delete comment |
| POST | `/{commentId}/like` | ✅ | Like comment |
| DELETE | `/{commentId}/like` | ✅ | Unlike comment |

### Conversations (/api/v1/conversations/**)
| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| POST | `/` | ✅ | Create conversation |
| GET | `/` | ✅ | Get user's conversations |
| GET | `/{conversationId}` | ✅ | Get conversation |
| POST | `/{id}/participants/{userId}` | ✅ | Add participant |
| DELETE | `/{id}/participants/{userId}` | ✅ | Remove participant |
| POST | `/{id}/leave` | ✅ | Leave conversation |

### Messages (/api/v1/messages/**)
| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| POST | `/` | ✅ | Send message |
| GET | `/?conversationId={id}` | ✅ | Get messages |
| GET | `/{messageId}` | ✅ | Get message |
| PUT | `/{messageId}` | ✅ | Update message |
| DELETE | `/{messageId}` | ✅ | Delete message |
| POST | `/{messageId}/read` | ✅ | Mark as read |

### Social Graph (/api/v1/social-graph/**)
| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| POST | `/follow` | ✅ | Follow user |
| POST | `/unfollow` | ✅ | Unfollow user |
| POST | `/block` | ✅ | Block user |
| GET | `/users/{id}/connections?type=` | ❌ | Get connections |
| GET | `/users/{id1}/mutual/{id2}` | ❌ | Get mutual connections |
| GET | `/users/{id}/followers/count` | ❌ | Get follower count |
| GET | `/users/{id}/following/count` | ❌ | Get following count |

---

## 🔑 Request Examples

### 1. Complete Authentication Flow

```javascript
// Register
const register = await fetch('http://localhost:8080/api/v1/auth/register', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    username: 'alice',
    email: 'alice@example.com',
    password: 'SecurePass@123'
  })
});

// Login
const login = await fetch('http://localhost:8080/api/v1/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    identifier: 'alice',  // username or email
    password: 'SecurePass@123'
  })
});
const { token, userId } = await login.json();

// Store token for future requests
const authHeaders = {
  'Authorization': `Bearer ${token}`,
  'Content-Type': 'application/json'
};
```

### 2. Create Text Post

```javascript
const response = await fetch('http://localhost:8080/api/v1/media/posts/text', {
  method: 'POST',
  headers: authHeaders,
  body: JSON.stringify({
    title: 'My Post Title',
    content: 'Post content here',
    hashtags: ['tech', 'coding'],
    categories: ['Technology'],
    visibility: 'PUBLIC'
  })
});
```

### 3. Upload Reel with FormData

```javascript
const formData = new FormData();
formData.append('file', videoFile);
formData.append('title', 'My Video');
formData.append('description', 'Check this out!');
formData.append('hashtags', 'funny');
formData.append('hashtags', 'viral');
formData.append('visibility', 'PUBLIC');

const response = await fetch('http://localhost:8080/api/v1/media/reels', {
  method: 'POST',
  headers: { 'Authorization': `Bearer ${token}` },
  body: formData
});
```

### 4. Get Personalized Feed

```javascript
const feed = await fetch(
  `http://localhost:8080/api/v1/feed?userId=${userId}&count=50`,
  { headers: authHeaders }
);
const reels = await feed.json();
```

### 5. Create Comment

```javascript
const comment = await fetch('http://localhost:8080/api/v1/comments', {
  method: 'POST',
  headers: authHeaders,
  body: JSON.stringify({
    postId: 'post123',
    authorId: userId.toString(),
    content: 'Great post!',
    authorUsername: 'alice'
  })
});
```

### 6. Follow User

```javascript
const follow = await fetch('http://localhost:8080/api/v1/social-graph/follow', {
  method: 'POST',
  headers: authHeaders,
  body: JSON.stringify({
    followerId: userId.toString(),
    followeeId: '2'
  })
});
```

### 7. Send Direct Message

```javascript
// First create or get conversation
const conv = await fetch('http://localhost:8080/api/v1/conversations', {
  method: 'POST',
  headers: authHeaders,
  body: JSON.stringify({
    participantIds: ['user2'],
    isGroup: false
  })
});
const { id: conversationId } = await conv.json();

// Send message
const message = await fetch('http://localhost:8080/api/v1/messages', {
  method: 'POST',
  headers: authHeaders,
  body: JSON.stringify({
    conversationId: conversationId,
    content: 'Hello!',
    type: 'TEXT'
  })
});
```

---

## 🎯 Common Patterns

### Pagination
```
?page=0&size=20&sortBy=createdAt&sortDir=DESC
```

### Authentication Header
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### User ID Header (Auto-added by Gateway)
```
X-User-Id: 123
```

### File Upload (Multipart)
```javascript
const formData = new FormData();
formData.append('file', fileObject);
formData.append('title', 'Title');
// ... other fields

fetch(url, {
  method: 'POST',
  headers: { 'Authorization': `Bearer ${token}` },
  body: formData  // Don't set Content-Type, browser will set it
});
```

---

## 📦 Response Formats

### Success Response (200/201)
```json
{
  "id": "123",
  "title": "Example",
  "createdAt": "2025-12-25T10:30:00.000Z",
  ...
}
```

### Paginated Response
```json
{
  "content": [...],
  "totalElements": 150,
  "totalPages": 8,
  "size": 20,
  "number": 0
}
```

### Error Response (4xx/5xx)
```json
{
  "error": "Error Type",
  "message": "Detailed error message",
  "timestamp": "2025-12-25T10:30:00.000Z"
}
```

---

## 🔧 Service Ports

| Service | Port | Direct URL |
|---------|------|------------|
| **API Gateway** | 8080 | http://localhost:8080 |
| Auth Service | 8084 | http://localhost:8084 |
| User Service | 8081 | http://localhost:8081 |
| Media Service | 8082 | http://localhost:8082 |
| Feed Service | 8083 | http://localhost:8083 |
| Comment Service | 8085 | http://localhost:8085 |
| Social Graph Service | 8086 | http://localhost:8086 |
| Messaging Service | 8087 | http://localhost:8087 |

**Always use API Gateway (8080) for client requests!**

---

## 🛡️ Security Notes

1. **JWT Tokens expire after 24 hours** - Re-login to get new token
2. **Password requirements:** Min 8 chars, uppercase, lowercase, number, special char
3. **Rate Limiting:** 100 requests per second per IP
4. **CORS:** Only localhost:3000 and localhost:5173 allowed
5. **X-User-Id header** is automatically added by gateway from JWT token

---

## 🐛 Troubleshooting

| Issue | Solution |
|-------|----------|
| 401 Unauthorized | Check if token is valid and included in header |
| 404 Not Found | Verify path includes `/api` prefix |
| CORS Error | Ensure frontend is on localhost:3000 or :5173 |
| 429 Rate Limit | Wait 1 second and retry |
| Connection refused | Check if services are running: `./check-services-health.sh` |

---

## 📚 Full Documentation

See **AI_AGENT_API_DOCUMENTATION.md** for complete details on:
- All endpoints with full request/response examples
- WebSocket connections
- Chunked file uploads
- Error handling
- Infrastructure details

---

**Demo Credentials:**
- Username: `demotest`
- Password: `Demo@test1`
- Email: `demotest@example.com`

