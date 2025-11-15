# API Gateway Postman Collection - Quick Reference

## Quick Start

1. **Import Collection & Environment**
   ```
   - Import: API Gateway.postman_collection.json
   - Import: API Gateway.local.postman_environment.json
   - Select: API Gateway.local environment
   ```

2. **First Time Setup**
   ```
   1. Register → Creates account
   2. Login → Gets JWT token (auto-saved)
   3. Create User → Creates user profile
   ```

3. **Test Data Setup**
   ```
   1. Auto-generate Demo Reels → Creates 20 test reels
   2. List Reels → Verifies content exists
   ```

## Service Endpoints Map

### Auth Service (`/api/auth/**`)
```
POST   /api/auth/register              # Create account
POST   /api/auth/login                 # Get JWT token
GET    /api/auth/me                    # Get current user
POST   /api/auth/forgot-password       # Request reset
POST   /api/auth/reset-password        # Reset with token
POST   /api/auth/resend-verification   # Resend email
GET    /api/auth/verify-email          # Verify email
```

### WebAuthn Service (`/api/webauthn/**`)
```
POST   /api/webauthn/register/options     # Start registration
POST   /api/webauthn/register/complete    # Finish registration
POST   /api/webauthn/authenticate/options # Start auth
POST   /api/webauthn/authenticate/complete# Finish auth
```

### User Service (`/api/users/**`)
```
# Core Users
POST   /api/users                      # Create user
GET    /api/users/{id}                 # Get user by ID
PUT    /api/users/{id}                 # Update user

# Preferences
GET    /api/users/{id}/preferences     # Get preferences
PUT    /api/users/{id}/preferences     # Update preferences

# Priority
GET    /api/users/{id}/priority        # Get priority
PUT    /api/users/{id}/priority        # Update priority

# Categories
GET    /api/users/{id}/categories      # Get category weights
POST   /api/users/{id}/categories      # Update category weights

# Profiles
GET    /api/users/profiles/{id}                # Get profile by ID
GET    /api/users/profiles/username/{username} # Get by username
PUT    /api/users/profiles/{id}                # Update profile

# Accounts
POST   /api/users/accounts                     # Create account
GET    /api/users/accounts/{id}                # Get account by ID
GET    /api/users/accounts/email/{email}       # Get by email
PUT    /api/users/accounts/{id}                # Update account

# Preferences (Alternative)
GET    /api/users/{id}/preferences             # Get preferences
PUT    /api/users/{id}/preferences             # Update preferences
GET    /api/users/{id}/preferences/categories  # Get category weights
POST   /api/users/{id}/preferences/categories  # Update categories
```

### Feed Service (`/api/feed/**`)
```
GET    /api/feed/feed                  # Get personalized feed
GET    /api/feed/recommend             # Get recommendations
POST   /api/feed/interaction           # Record interaction
POST   /api/feed/users/{id}/categories # Update categories (webhook)
```

### Media Service (`/api/media/**`)
```
GET    /api/media/media/reels          # List all reels
GET    /api/media/media/reels          # List by category (?category=tech)
GET    /api/media/media/reels          # List by creator (?creatorId=42)
GET    /api/media/media/reels/{id}     # Get reel by ID
POST   /api/media/media/reels          # Upload reel (multipart)
POST   /api/media/media/reels/{id}/interaction  # Record interaction
POST   /api/media/media/reels/autogen  # Generate demo reels
```

### Gateway Monitoring
```
GET    /actuator/health                # Health check
GET    /actuator/info                  # Gateway info
GET    /actuator/gateway/routes        # List routes
POST   /actuator/gateway/refresh       # Refresh routes
```

## Common Request Patterns

### Authentication Flow
```javascript
1. POST /api/auth/register
   Body: { username, password, email }
   
2. POST /api/auth/login
   Body: { identifier, password }
   Response: { token, userId }
   ✅ Token auto-saved to environment
   
3. GET /api/auth/me
   Header: Authorization: Bearer {{token}}
```

### User Management Flow
```javascript
1. POST /api/users
   Body: { name, email, username }
   Response: { id, ... }
   ✅ userId auto-saved
   
2. GET /api/users/{id}
   Header: Authorization: Bearer {{token}}
   
3. PUT /api/users/{id}
   Body: { name, avatarUrl, demoUser }
```

### Content Flow
```javascript
1. POST /api/media/media/reels/autogen?count=20
   Response: [{ id, ... }, ...]
   ✅ First reelId auto-saved
   
2. GET /api/media/media/reels?page=0&size=20
   Response: [{ id, title, ... }, ...]
   
3. GET /api/media/media/reels/{id}
   Response: { id, title, videoUrl, ... }
```

### Feed & Recommendations
```javascript
1. GET /api/feed/feed?userId={userId}&count=20
   Response: [{ id, score, ... }, ...]
   
2. POST /api/feed/interaction
   Body: { userId, contentId, interactionType, watchTimeSeconds }
   
3. GET /api/feed/recommend?userId={userId}&count=10
   Response: [{ id, score, ... }, ...]
```

## Environment Variables Reference

| Variable | Description | Auto-populated? |
|----------|-------------|-----------------|
| `gateway_base` | Gateway URL | No (default: http://localhost:8080) |
| `userId` | User ID | Yes (on login/create) |
| `creatorId` | Creator ID | No (set manually) |
| `username` | Test username | No (default: alice) |
| `password` | Test password | No (default: password123!) |
| `email` | Test email | No (default: a@a.com) |
| `token` | JWT token | Yes (on login) |
| `resetToken` | Password reset token | No (from email) |
| `emailVerifyToken` | Email verification token | No (from email) |
| `rawId` | WebAuthn credential ID | Yes (from WebAuthn) |
| `reelId` | Current reel ID | Yes (from list/create) |
| `accountId` | Account ID | Yes (from create) |
| `profileUsername` | Profile username | No (set manually) |

## Common Issues & Solutions

### 401 Unauthorized
```
Problem: Not authenticated
Solution: Run Login request first
Check: Environment variable 'token' is set
```

### 404 Not Found
```
Problem: Service not reachable or wrong path
Solution: 
  1. Check all services are running
  2. Verify path includes /api prefix
  3. Check gateway routes: GET /actuator/gateway/routes
```

### Connection Refused
```
Problem: Service is down
Solution:
  1. Start all microservices
  2. Start API Gateway (port 8080)
  3. Check: GET /actuator/health
```

### Token Expired
```
Problem: JWT token expired
Solution: Run Login request again to get new token
```

### File Upload Fails
```
Problem: Invalid file path or format
Solution:
  1. Update file path in Upload Reel request
  2. Use valid video file (mp4, mov, etc.)
  3. Check file size limits
```

## Testing Workflows

### Full Integration Test
```
1. Auth: Register → Login → Me
2. User: Create User → Get User → Update User
3. Preferences: Get Preferences → Update Preferences
4. Content: Autogen Reels → List Reels → Get Reel
5. Interactions: Record View → Record Like → Record Share
6. Feed: Get Feed → Get Recommendations
7. Health: Check all services
```

### Quick Smoke Test
```
1. GET /actuator/health (gateway)
2. POST /api/auth/login (auth)
3. GET /api/users/{id} (user service)
4. GET /api/media/media/reels (media service)
5. GET /api/feed/feed?userId={id}&count=5 (feed service)
```

### Performance Test Sequence
```
1. POST /api/media/media/reels/autogen?count=100
2. Loop: GET /api/feed/feed?userId={id}&count=20
3. Loop: POST /api/feed/interaction (various types)
4. GET /api/feed/recommend?userId={id}&count=20
```

## Tips & Best Practices

✅ **Always login first** - Most endpoints require authentication
✅ **Use auto-generated data** - Use autogen endpoint for test content
✅ **Check environment variables** - Verify token and IDs are saved
✅ **Run in sequence** - Some requests depend on previous ones
✅ **Monitor gateway routes** - Use /actuator/gateway/routes to verify routing
✅ **Check test results** - Review test tab for validation results
✅ **Use collection runner** - Run entire collection for regression testing

## Service Port Reference

| Service | Port | Status Endpoint |
|---------|------|-----------------|
| API Gateway | 8080 | http://localhost:8080/actuator/health |
| User Service | 8081 | http://localhost:8081/actuator/health |
| Media Service | 8082 | http://localhost:8082/actuator/health |
| Feed Service | 8083 | http://localhost:8083/actuator/health |
| Auth Service | 8084 | http://localhost:8084/actuator/health |
| Eureka Server | 8761 | http://localhost:8761 |

## Request Body Templates

### Register
```json
{
  "username": "alice",
  "password": "password123!",
  "email": "alice@example.com"
}
```

### Login
```json
{
  "identifier": "alice",
  "password": "password123!"
}
```

### Create User
```json
{
  "name": "Alice Cooper",
  "email": "alice@example.com",
  "username": "alice",
  "avatarUrl": "https://example.com/avatar.jpg",
  "demoUser": false
}
```

### Update Preferences
```json
{
  "language": "en",
  "notificationsEnabled": true,
  "theme": "dark",
  "categoryWeights": {
    "tech": 0.9,
    "sports": 0.7,
    "music": 0.5
  }
}
```

### Record Interaction
```json
{
  "userId": "1",
  "contentId": "42",
  "interactionType": "VIEW",
  "watchTimeSeconds": 15
}
```

### Upload Reel (multipart/form-data)
```
file: [binary video file]
creatorId: "42"
title: "Amazing Video"
description: "Check this out!"
hashtags: ["tech", "tutorial"]
categoryBoxes: ["Tech", "Education"]
visibility: "PUBLIC"
language: "en"
```

---

**Last Updated**: November 15, 2025
**Collection Version**: 3.0
**Total Endpoints**: 52

