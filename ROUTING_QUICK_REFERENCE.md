# Quick Routing Reference Guide

**Last Updated:** December 19, 2025

---

## 🎯 Quick Access

All requests go through: **http://localhost:8080** (API Gateway)

---

## 📋 Authentication Endpoints

```bash
# Register new user
POST http://localhost:8080/api/auth/register
Body: { "email": "...", "password": "...", "username": "..." }

# Login
POST http://localhost:8080/api/auth/login
Body: { "email": "...", "password": "..." }
Response: { "token": "...", "refreshToken": "..." }

# Logout
POST http://localhost:8080/api/auth/logout
Header: Authorization: Bearer <token>

# Refresh token
POST http://localhost:8080/api/auth/refresh
Body: { "refreshToken": "..." }
```

---

## 👤 User Management Endpoints

```bash
# List all users (admin)
GET http://localhost:8080/api/v1/users
Header: Authorization: Bearer <token>

# Get user by ID
GET http://localhost:8080/api/v1/users/{userId}
Header: Authorization: Bearer <token>

# Create user
POST http://localhost:8080/api/v1/users
Header: Authorization: Bearer <token>
Body: { "email": "...", "username": "..." }

# Update user
PUT http://localhost:8080/api/v1/users/{userId}
Header: Authorization: Bearer <token>
Body: { "username": "...", ... }

# Delete user
DELETE http://localhost:8080/api/v1/users/{userId}
Header: Authorization: Bearer <token>
```

---

## 📱 Profile Endpoints

```bash
# Get public profile
GET http://localhost:8080/api/v1/profiles/{userId}
Header: Authorization: Bearer <token>

# Update profile
PUT http://localhost:8080/api/v1/profiles/{userId}
Header: Authorization: Bearer <token>
Body: { "bio": "...", "displayName": "..." }

# Get followers
GET http://localhost:8080/api/v1/profiles/{userId}/followers
Header: Authorization: Bearer <token>

# Get following
GET http://localhost:8080/api/v1/profiles/{userId}/following
Header: Authorization: Bearer <token>
```

---

## ⚙️ Settings & Preferences

```bash
# Get user settings
GET http://localhost:8080/api/v1/users/{userId}/settings
Header: Authorization: Bearer <token>

# Update user settings
PUT http://localhost:8080/api/v1/users/{userId}/settings
Header: Authorization: Bearer <token>
Body: { "privacy": "...", "notifications": { ... } }

# Get user preferences
GET http://localhost:8080/api/v1/users/{userId}/preferences
Header: Authorization: Bearer <token>

# Update user preferences
PUT http://localhost:8080/api/v1/users/{userId}/preferences
Header: Authorization: Bearer <token>
Body: { "language": "en", "theme": "dark" }

# Get user priority
GET http://localhost:8080/api/v1/users/{userId}/priority
Header: Authorization: Bearer <token>

# Update user priority
PUT http://localhost:8080/api/v1/users/{userId}/priority
Header: Authorization: Bearer <token>
Body: { "priority": "high" }
```

---

## 🎥 Media - Reels

```bash
# Upload reel
POST http://localhost:8080/api/v1/media/reels/upload
Header: Authorization: Bearer <token>
Content-Type: multipart/form-data
Body: 
  - file: <video file>
  - title: "..."
  - description: "..."
  - category: "..."

# Get reel by ID
GET http://localhost:8080/api/v1/media/reels/{reelId}
Header: Authorization: Bearer <token>

# List reels
GET http://localhost:8080/api/v1/media/reels?page=0&size=20
Header: Authorization: Bearer <token>

# Delete reel
DELETE http://localhost:8080/api/v1/media/reels/{reelId}
Header: Authorization: Bearer <token>

# Record interaction
POST http://localhost:8080/api/v1/media/reels/{reelId}/interactions
Header: Authorization: Bearer <token>
Body: { "type": "like", "timestamp": "..." }
```

---

## 📸 Media - Posts

```bash
# Create text post
POST http://localhost:8080/api/v1/media/posts/text
Header: Authorization: Bearer <token>
Body: { "content": "...", "visibility": "public" }

# Create image post
POST http://localhost:8080/api/v1/media/posts/image
Header: Authorization: Bearer <token>
Content-Type: multipart/form-data
Body:
  - file: <image file>
  - caption: "..."

# Create video post
POST http://localhost:8080/api/v1/media/posts/video
Header: Authorization: Bearer <token>
Content-Type: multipart/form-data
Body:
  - file: <video file>
  - caption: "..."

# Get post by ID
GET http://localhost:8080/api/v1/media/posts/{postId}
Header: Authorization: Bearer <token>

# List posts
GET http://localhost:8080/api/v1/media/posts?userId={userId}&page=0&size=20
Header: Authorization: Bearer <token>

# Delete post
DELETE http://localhost:8080/api/v1/media/posts/{postId}
Header: Authorization: Bearer <token>
```

---

## 📰 Feed Endpoints

```bash
# Get personalized feed
GET http://localhost:8080/api/v1/feed/{userId}?page=0&size=20
Header: Authorization: Bearer <token>

# Record interaction
POST http://localhost:8080/api/v1/feed/{userId}/interactions
Header: Authorization: Bearer <token>
Body: { "reelId": "...", "type": "like", "duration": 30 }

# Get category weights
GET http://localhost:8080/api/v1/feed/{userId}/weights
Header: Authorization: Bearer <token>

# Update category weights
PUT http://localhost:8080/api/v1/feed/{userId}/weights
Header: Authorization: Bearer <token>
Body: { "sports": 0.8, "music": 0.6, "comedy": 0.5 }

# Refresh feed
POST http://localhost:8080/api/v1/feed/{userId}/refresh
Header: Authorization: Bearer <token>
```

---

## 💬 Messaging - Conversations

```bash
# Create conversation
POST http://localhost:8080/api/v1/conversations
Header: Authorization: Bearer <token>
Header: X-User-Id: {userId}
Body: { "participantIds": ["user2", "user3"], "type": "direct" }

# List conversations
GET http://localhost:8080/api/v1/conversations?page=0&size=20
Header: Authorization: Bearer <token>
Header: X-User-Id: {userId}

# Get conversation by ID
GET http://localhost:8080/api/v1/conversations/{conversationId}
Header: Authorization: Bearer <token>
Header: X-User-Id: {userId}

# Update conversation
PUT http://localhost:8080/api/v1/conversations/{conversationId}
Header: Authorization: Bearer <token>
Header: X-User-Id: {userId}
Body: { "name": "Updated Name" }

# Delete conversation
DELETE http://localhost:8080/api/v1/conversations/{conversationId}
Header: Authorization: Bearer <token>
Header: X-User-Id: {userId}
```

---

## 💬 Messaging - Messages

```bash
# Send message
POST http://localhost:8080/api/v1/conversations/{conversationId}/messages
Header: Authorization: Bearer <token>
Header: X-User-Id: {userId}
Body: { "content": "Hello!", "type": "text" }

# Get messages
GET http://localhost:8080/api/v1/conversations/{conversationId}/messages?page=0&size=50
Header: Authorization: Bearer <token>
Header: X-User-Id: {userId}

# Edit message
PUT http://localhost:8080/api/v1/conversations/{conversationId}/messages/{messageId}
Header: Authorization: Bearer <token>
Header: X-User-Id: {userId}
Body: { "content": "Updated message" }

# Delete message
DELETE http://localhost:8080/api/v1/conversations/{conversationId}/messages/{messageId}
Header: Authorization: Bearer <token>
Header: X-User-Id: {userId}
```

---

## 🔌 WebSocket Connection

```javascript
// Connect to WebSocket
const socket = new WebSocket('ws://localhost:8080/ws/messaging');

// Send authentication
socket.send(JSON.stringify({
  type: 'auth',
  token: 'your-jwt-token'
}));

// Listen for messages
socket.onmessage = (event) => {
  const message = JSON.parse(event.data);
  console.log('Received:', message);
};

// Send message
socket.send(JSON.stringify({
  type: 'message',
  conversationId: '123',
  content: 'Hello!'
}));
```

---

## 🔍 Health Checks

```bash
# API Gateway health
GET http://localhost:8080/actuator/health

# Eureka Server
GET http://localhost:8761/actuator/health

# Individual Services (if exposed)
GET http://localhost:8081/actuator/health  # User Service
GET http://localhost:8082/actuator/health  # Media Service
GET http://localhost:8083/actuator/health  # Feed Service
GET http://localhost:8084/actuator/health  # Auth Service
GET http://localhost:8087/actuator/health  # Messaging Service
```

---

## 🔄 Service Discovery

```bash
# List all registered services
GET http://localhost:8761/eureka/apps

# Get specific service
GET http://localhost:8761/eureka/apps/USER-SERVICE
GET http://localhost:8761/eureka/apps/MEDIA-SERVICE
GET http://localhost:8761/eureka/apps/FEED-SERVICE
GET http://localhost:8761/eureka/apps/MESSAGING-SERVICE
```

---

## 🔒 Authentication Flow

1. **Register/Login** → Get JWT token
2. **Store token** → Save in localStorage/sessionStorage
3. **Include in requests** → Add to Authorization header
4. **Token format:** `Authorization: Bearer <your-jwt-token>`

### Example JWT Token Structure:
```json
{
  "sub": "user123",
  "email": "user@example.com",
  "roles": ["USER"],
  "iat": 1702999999,
  "exp": 1703099999
}
```

---

## ⚡ Common Response Codes

| Code | Meaning | Action |
|------|---------|--------|
| 200 | Success | Request completed successfully |
| 201 | Created | Resource created successfully |
| 204 | No Content | Delete/Update successful, no data returned |
| 400 | Bad Request | Check request body/parameters |
| 401 | Unauthorized | Login required or token expired |
| 403 | Forbidden | Insufficient permissions |
| 404 | Not Found | Resource or endpoint doesn't exist |
| 409 | Conflict | Resource already exists |
| 500 | Server Error | Contact support or check logs |
| 503 | Service Unavailable | Service is down, retry later |

---

## 🚨 Troubleshooting

### Issue: 401 Unauthorized
```bash
# Check if token is valid
curl -H "Authorization: Bearer <token>" http://localhost:8080/api/v1/users
# If 401, refresh or re-login
```

### Issue: 404 Not Found
```bash
# Verify route is correct
# Check if service is registered in Eureka
curl http://localhost:8761/eureka/apps
```

### Issue: 500 Internal Server Error
```bash
# Check service logs
docker logs api-gateway
docker logs user-service
docker logs media-service
# etc.
```

### Issue: Connection Refused
```bash
# Check if services are running
docker ps
# Check if API Gateway is up
curl http://localhost:8080/actuator/health
```

---

## 🛠️ Useful Commands

```bash
# Start all services
docker-compose up -d

# Stop all services
docker-compose down

# View logs
docker-compose logs -f api-gateway
docker-compose logs -f user-service

# Restart specific service
docker-compose restart user-service

# Check service status
docker-compose ps

# Test routing
./verify-routing.sh
```

---

## 📊 Service Ports Quick Reference

| Service | Port | URL |
|---------|------|-----|
| API Gateway | 8080 | http://localhost:8080 |
| Eureka Server | 8761 | http://localhost:8761 |
| Auth Service | 8084 | http://localhost:8084 |
| User Service | 8081 | http://localhost:8081 |
| Media Service | 8082 | http://localhost:8082 |
| Feed Service | 8083 | http://localhost:8083 |
| Messaging Service | 8087 | http://localhost:8087 |

**Note:** Always access through API Gateway (port 8080) in production.

---

## 🔗 Related Documentation

- [Complete Routing Verification](./FINAL_ROUTING_VERIFICATION.md)
- [Routing Architecture Diagram](./ROUTING_ARCHITECTURE_DIAGRAM.md)
- [API Gateway Configuration](./api-gateway/src/main/resources/application.yml)

---

**Pro Tips:**
- Always include `Authorization: Bearer <token>` header for protected endpoints
- Use Postman collections for easier API testing
- Check Eureka dashboard (http://localhost:8761) to verify service registration
- Use health check endpoints to verify service status
- Check service logs when troubleshooting issues

---

**Questions?**
- Check the complete documentation in FINAL_ROUTING_VERIFICATION.md
- Review the architecture diagram in ROUTING_ARCHITECTURE_DIAGRAM.md
- Test routes using verify-routing.sh script

