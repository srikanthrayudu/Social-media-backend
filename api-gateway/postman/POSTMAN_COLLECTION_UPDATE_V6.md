# API Gateway Postman Collection - v6 Update

**Date:** November 29, 2025  
**Collection:** API Gateway.postman_collection.json  
**Version:** api-gateway-v6

## 📋 Summary

The API Gateway Postman collection has been updated with the latest endpoints from all microservices. The collection now contains **67 endpoints** across **9 sections**, providing comprehensive API testing coverage.

---

## 🆕 What's New in v6

### Media Service Enhancements (6 New Endpoints)

1. **Upload Reel (Metadata Only)** - `POST /api/media/reels/metadata`
   - Create reels using existing video URLs from MinIO
   - Saves storage by reusing video files
   - Supports all reel metadata fields

2. **Record Interaction on Reel** - `POST /api/media/reels/{reelId}/interaction`
   - Track user interactions: VIEW, LIKE, SHARE
   - Updates reel engagement metrics
   - Used by analytics and recommendation systems

3. **Auto-Generate Demo Reels** - `POST /api/media/reels/autogen`
   - Generate test data (1-1000 reels)
   - Simulated CDN URLs for development
   - Useful for testing feed algorithms

4. **List Reels by Creator** - `GET /api/media/reels?creatorId={id}`
   - Filter reels by specific creator
   - Supports pagination
   - User profile view support

5. **List Reels by Category** - `GET /api/media/reels?category={name}`
   - Filter reels by category (Education, Entertainment, etc.)
   - Category-based browsing
   - Supports pagination

### User Service Enhancements (5 New Endpoints)

1. **Get Profile by ID** - `GET /api/users/profiles/{userId}`
   - Retrieve user profile information
   - Public profile data

2. **Get Profile by Username** - `GET /api/users/profiles/username/{username}`
   - Lookup profiles by username
   - User search functionality

3. **Update Profile** - `PUT /api/users/profiles/{userId}`
   - Update bio, avatar, display name
   - Profile customization

4. **Get Account by ID** - `GET /api/users/accounts/{accountId}`
   - Retrieve account details
   - Administrative functions

5. **Get Account by Email** - `GET /api/users/accounts/email/{email}`
   - Lookup accounts by email
   - User verification flows

---

## 📦 Collection Structure

### Complete Endpoint Breakdown

| Section | Endpoints | Description |
|---------|-----------|-------------|
| **Auth (via Gateway)** | 7 | User authentication, registration, password reset |
| **WebAuthn (via Gateway)** | 4 | Passwordless authentication with WebAuthn |
| **Users (via Gateway)** | 22 | User management, profiles, settings, relationships |
| **Feed (via Gateway)** | 3 | Personalized feed, recommendations, category weights |
| **Interactions (via Gateway)** | 4 | Record user interactions: like, view, share, comment |
| **Media (via Gateway)** | 10 | Reel upload, retrieval, filtering, interactions |
| **Messaging (via Gateway)** | 8 | Conversations, messages, reactions, read receipts |
| **Health & Monitoring** | 4 | Gateway health checks, route information |
| **Gateway Testing** | 5 | Test routes for each microservice |
| **TOTAL** | **67** | Complete API coverage |

---

## 🔧 Collection Variables

The collection includes these pre-configured variables:

```
userId              = 1
authUserId          = (empty)
creatorId           = 42
username            = demo
password            = demo
email               = demo@example.com
token               = (empty - set by Login request)
resetToken          = (empty)
emailVerifyToken    = (empty)
rawId               = (empty)
reelId              = (empty - set by Upload Reel)
accountId           = (empty)
profileUsername     = (empty)
conversationId      = (empty)
messageId           = (empty)
participantId       = user456
```

---

## 🚀 How to Use

### 1. Import the Collection

```bash
# In Postman:
# 1. Click "Import" button
# 2. Navigate to: api-gateway/postman/
# 3. Select: "API Gateway.postman_collection.json"
# 4. Click "Import"
```

### 2. Import the Environment

```bash
# In Postman:
# 1. Click "Import" button
# 2. Select: "API Gateway.local.postman_environment.json"
# 3. Click "Import"
# 4. Set as active environment
```

### 3. Typical Test Flow

```
1. Register → Creates user, saves credentials
2. Login → Gets JWT token, saves to {{token}} variable
3. Get Feed → Test personalized feed
4. Upload Reel → Create content, saves {{reelId}}
5. Record Interaction → Test engagement tracking
6. Get Messages → Test messaging service
```

---

## 📊 Detailed Endpoint Reference

### Auth (via Gateway) - 7 Endpoints

| # | Method | Endpoint | Description |
|---|--------|----------|-------------|
| 1 | POST | `/api/auth/register` | Register new user |
| 2 | POST | `/api/auth/login` | Login with username/email + password |
| 3 | GET | `/api/auth/me` | Get current user info |
| 4 | POST | `/api/auth/forgot-password` | Request password reset |
| 5 | POST | `/api/auth/reset-password` | Reset password with token |
| 6 | POST | `/api/auth/resend-verification` | Resend email verification |
| 7 | GET | `/api/auth/verify-email` | Verify email with token |

### Media (via Gateway) - 10 Endpoints

| # | Method | Endpoint | Description |
|---|--------|----------|-------------|
| 1 | GET | `/api/media/reels` | List all reels (paginated) |
| 2 | GET | `/api/media/reels/{id}` | Get specific reel |
| 3 | POST | `/api/media/reels` | Upload new reel (multipart) |
| 4 | DELETE | `/api/media/reels/{id}` | Delete reel |
| 5 | POST | `/api/media/reels/metadata` | Create reel (metadata only) ⭐ NEW |
| 6 | POST | `/api/media/reels/{id}/interaction` | Record interaction ⭐ NEW |
| 7 | POST | `/api/media/reels/autogen` | Auto-generate demo reels ⭐ NEW |
| 8 | GET | `/api/media/reels?creatorId={id}` | Filter by creator ⭐ NEW |
| 9 | GET | `/api/media/reels?category={name}` | Filter by category ⭐ NEW |

### Users (via Gateway) - 22 Endpoints

| # | Method | Endpoint | Description |
|---|--------|----------|-------------|
| 1 | POST | `/api/users` | Create user |
| 2 | GET | `/api/users/{id}` | Get user by ID |
| 3 | PUT | `/api/users/{id}` | Update user |
| 4 | GET | `/api/users/{id}/preferences` | Get preferences |
| 5 | PUT | `/api/users/{id}/preferences` | Update preferences |
| 6 | GET | `/api/users/{id}/priority` | Get user priority |
| 7 | PUT | `/api/users/{id}/priority` | Update priority |
| 8 | GET | `/api/users/{id}/settings` | Get all settings |
| 9 | PUT | `/api/users/{id}/settings/account` | Update account settings |
| 10 | PUT | `/api/users/{id}/settings/privacy` | Update privacy settings |
| 11 | PUT | `/api/users/{id}/settings/security` | Update security settings |
| 12 | PUT | `/api/users/{id}/settings/notifications` | Update notification settings |
| 13 | PUT | `/api/users/{id}/settings/theme` | Update theme settings |
| 14 | POST | `/api/users/{id}/block/{targetId}` | Block user |
| 15 | DELETE | `/api/users/{id}/block/{targetId}` | Unblock user |
| 16 | POST | `/api/users/{id}/restrict/{targetId}` | Restrict user |
| 17 | DELETE | `/api/users/{id}/restrict/{targetId}` | Unrestrict user |
| 18 | GET | `/api/users/profiles/{id}` | Get profile by ID ⭐ NEW |
| 19 | GET | `/api/users/profiles/username/{username}` | Get profile by username ⭐ NEW |
| 20 | PUT | `/api/users/profiles/{id}` | Update profile ⭐ NEW |
| 21 | GET | `/api/users/accounts/{id}` | Get account by ID ⭐ NEW |
| 22 | GET | `/api/users/accounts/email/{email}` | Get account by email ⭐ NEW |

### Feed (via Gateway) - 3 Endpoints

| # | Method | Endpoint | Description |
|---|--------|----------|-------------|
| 1 | GET | `/api/feed/feed?userId={id}&count={n}` | Get personalized feed |
| 2 | GET | `/api/feed/recommend?userId={id}&count={n}` | Get recommendations |
| 3 | POST | `/api/feed/users/{id}/categories` | Update category weights (webhook) |

### Messaging (via Gateway) - 8 Endpoints

| # | Method | Endpoint | Description |
|---|--------|----------|-------------|
| 1 | POST | `/api/conversations` | Create conversation |
| 2 | GET | `/api/conversations` | Get user's conversations |
| 3 | GET | `/api/conversations/{id}` | Get conversation details |
| 4 | POST | `/api/conversations/{id}/messages` | Send message |
| 5 | GET | `/api/conversations/{id}/messages` | Get messages (paginated) |
| 6 | PUT | `/api/conversations/{id}/messages/{msgId}/read` | Mark as read |
| 7 | POST | `/api/conversations/{id}/messages/{msgId}/react` | Add reaction |
| 8 | DELETE | `/api/conversations/{id}/messages/{msgId}` | Delete message |

---

## 🔄 Automated Test Scripts

Many requests include automated test scripts that:

- ✅ Validate response status codes
- ✅ Extract and save IDs to environment variables
- ✅ Verify response structure
- ✅ Log results to console

Example from "Login":
```javascript
pm.test('Status 200 OK', function () { 
    pm.response.to.have.status(200); 
});

var json = pm.response.json();

pm.test('Has token', function () { 
    pm.expect(json.token).to.be.a('string').that.is.not.empty; 
});

if (json.token) { 
    pm.environment.set('token', json.token); 
}
```

---

## 🔐 Authentication

Most endpoints require JWT authentication:

```
Authorization: Bearer {{token}}
```

The token is automatically set after successful login.

---

## 📝 Service Routes

The API Gateway routes to these services:

| Service | Port | Path Prefix | Notes |
|---------|------|-------------|-------|
| Auth Service | 8084 | `/api/auth/**` | No prefix strip |
| User Service | 8081 | `/api/users/**` | StripPrefix=1 |
| Media Service | 8082 | `/api/media/**` | StripPrefix=1 |
| Feed Service | 8083 | `/api/feed/**` | StripPrefix=2 |
| Messaging Service | 8087 | `/api/conversations/**` | StripPrefix=1 |
| Gateway | 8080 | - | Entry point |

---

## 🛠️ Development Tips

### Test Full User Flow

```bash
# 1. Register user
POST /api/auth/register
→ Saves username, email to environment

# 2. Login
POST /api/auth/login
→ Saves JWT token

# 3. Create content
POST /api/media/reels
→ Saves reelId

# 4. Get personalized feed
GET /api/feed/feed?userId={{userId}}&count=20

# 5. Record interaction
POST /api/media/reels/{{reelId}}/interaction?type=LIKE
```

### Generate Test Data

```bash
# Generate 50 demo reels
POST /api/media/reels/autogen?count=50

# This creates reels with:
# - Random titles and descriptions
# - Simulated video URLs
# - Various categories
# - Realistic metadata
```

### Debug Gateway Routes

```bash
# See all configured routes
GET /actuator/gateway/routes

# Refresh routes after config change
POST /actuator/gateway/refresh

# Check gateway health
GET /actuator/health
```

---

## 📁 File Locations

```
api-gateway/postman/
├── API Gateway.postman_collection.json        # Main collection
├── API Gateway.local.postman_environment.json # Local environment
├── POSTMAN_COLLECTION_UPDATE_V6.md           # This file
└── *.backup.*                                 # Automatic backups
```

---

## 🔄 Update History

### v6 (November 2025)
- ✅ Added 11 new endpoints (6 Media, 5 User)
- ✅ Enhanced Media service coverage
- ✅ Added Profile and Account endpoints
- ✅ Improved test scripts
- ✅ Updated documentation

### v5 (Previous)
- Basic coverage of all services
- Core CRUD operations
- Authentication flows

---

## 🧪 Testing Checklist

Before deploying, test these critical flows:

- [ ] User registration and login
- [ ] JWT token authentication
- [ ] Media upload (multipart)
- [ ] Media upload (metadata only)
- [ ] Feed retrieval
- [ ] Interaction recording
- [ ] Message sending
- [ ] Conversation creation
- [ ] Profile updates
- [ ] Settings management

---

## 🐛 Troubleshooting

### Common Issues

**401 Unauthorized**
- Ensure you've logged in first
- Check that `{{token}}` variable is set
- Token may have expired (default: 24h)

**404 Not Found**
- Verify gateway is running on port 8080
- Check service discovery (Eureka)
- Ensure backend service is running

**500 Internal Server Error**
- Check backend service logs
- Verify database connectivity
- Check service-to-service communication

### Verify Setup

```bash
# 1. Check gateway is running
curl http://localhost:8080/actuator/health

# 2. Check routes are configured
curl http://localhost:8080/actuator/gateway/routes

# 3. Test without authentication
curl http://localhost:8080/actuator/info
```

---

## 📚 Additional Resources

- [API Reference](../../API_REFERENCE.md) - Complete API documentation
- [Architecture](../../ARCHITECTURE.md) - System architecture overview
- [Gateway Config](../src/main/resources/application.yml) - Gateway configuration
- [Service Discovery](../../eureka-server/) - Eureka server setup

---

## 🤝 Contributing

When adding new endpoints to the collection:

1. **Follow naming conventions** - `{Action} {Resource}`
2. **Add test scripts** - Validate responses
3. **Use variables** - Don't hardcode IDs
4. **Add descriptions** - Document what the endpoint does
5. **Update this file** - Keep documentation in sync

---

## 📞 Support

For issues or questions:
- Check service logs in `docker-compose logs {service-name}`
- Review gateway logs for routing issues
- Verify all services are registered in Eureka

---

**Last Updated:** November 29, 2025  
**Collection Version:** v6  
**Total Endpoints:** 67

