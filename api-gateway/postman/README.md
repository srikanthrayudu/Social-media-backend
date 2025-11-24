# API Gateway Postman Collection

## 📦 What's Inside

This directory contains the complete Postman collection and environment for testing all API Gateway routes and backend microservices.

### Files

| File | Description |
|------|-------------|
| `API Gateway.postman_collection.json` | Main collection with 67 endpoints |
| `API Gateway.local.postman_environment.json` | Local development environment |
| `POSTMAN_COLLECTION_UPDATE_V6.md` | Full documentation and update notes |
| `POSTMAN_QUICK_REFERENCE.md` | Quick reference guide |
| `README.md` | This file |

---

## 🚀 Quick Start

### 1. Import into Postman

1. Open Postman
2. Click **Import** button
3. Select both files:
   - `API Gateway.postman_collection.json`
   - `API Gateway.local.postman_environment.json`
4. Click **Import**
5. Select **API Gateway (local)** environment from the dropdown

### 2. Start Testing

Run these requests in order:

```
1. Auth → Register
2. Auth → Login (saves JWT token automatically)
3. Media → List Reels
4. Feed → Get Feed
```

---

## 📊 Collection Overview

**Version:** v6  
**Last Updated:** November 29, 2025  
**Total Endpoints:** 67

### Sections

- **Auth** (7) - Authentication and user management
- **WebAuthn** (4) - Passwordless authentication
- **Users** (22) - User profiles, settings, relationships
- **Feed** (3) - Personalized content feed
- **Interactions** (4) - User engagement tracking
- **Media** (10) - Reel upload and management
- **Messaging** (8) - Conversations and messages
- **Health** (4) - Gateway monitoring
- **Testing** (5) - Route validation

---

## 🆕 What's New in v6

### Media Service Enhancements
- ✨ Upload Reel (Metadata Only) - Reuse existing videos
- ✨ Record Interaction - Track views, likes, shares
- ✨ Auto-Generate Demo Reels - Test data creation
- ✨ List by Creator - Filter by user
- ✨ List by Category - Filter by category

### User Service Enhancements
- ✨ Profile endpoints (get by ID/username, update)
- ✨ Account endpoints (get by ID/email)

---

## 🔐 Authentication

Most endpoints require JWT authentication:

```
Authorization: Bearer {{token}}
```

The token is automatically saved after successful login.

---

## 💡 Common Workflows

### Content Creation
```
1. Login → Get JWT token
2. Upload Reel → Create content
3. Get Feed → View personalized feed
4. Record Interaction → Track engagement
```

### User Management
```
1. Register → Create account
2. Login → Authenticate
3. Get Profile by Username → View profile
4. Update Preferences → Set interests
```

### Messaging
```
1. Create Conversation → Start chat
2. Send Message → Post message
3. Get Messages → View history
4. Add Reaction → React with emoji
```

---

## 🔗 Gateway Routes

| Service | Port | Path Prefix |
|---------|------|-------------|
| Gateway | 8080 | Entry point |
| Auth | 8084 | `/api/auth/**` |
| User | 8081 | `/api/users/**` |
| Media | 8082 | `/api/media/**` |
| Feed | 8083 | `/api/feed/**` |
| Messaging | 8087 | `/api/conversations/**` |

---

## 📚 Documentation

- **Quick Reference:** [POSTMAN_QUICK_REFERENCE.md](./POSTMAN_QUICK_REFERENCE.md)
- **Full Documentation:** [POSTMAN_COLLECTION_UPDATE_V6.md](./POSTMAN_COLLECTION_UPDATE_V6.md)
- **API Reference:** [../../API_REFERENCE.md](../../API_REFERENCE.md)

---

## 🐛 Troubleshooting

### 401 Unauthorized
- Ensure you've logged in first
- Check `{{token}}` variable is set in environment
- Token expires after 24 hours

### 404 Not Found
- Verify gateway is running: `http://localhost:8080`
- Check Eureka service discovery
- Ensure backend services are running

### 500 Server Error
- Check backend service logs
- Verify database connectivity
- Review service-to-service communication

---

## 🧪 Testing Tips

### Generate Test Data
```bash
POST /api/media/reels/autogen?count=50
```

### Check Gateway Health
```bash
GET /actuator/health
GET /actuator/gateway/routes
```

### Debug Requests
Enable Postman Console (View → Show Postman Console) to see:
- Request/response details
- Test script output
- Variable updates

---

## 🔄 Version History

### v6 (November 2025) - Current
- Added 11 new endpoints
- Enhanced Media service coverage
- Added Profile/Account endpoints
- Improved test scripts

### v5 (Previous)
- Initial comprehensive collection
- Core CRUD operations
- Basic authentication flows

---

## 📞 Support

For issues:
1. Check service logs: `docker-compose logs [service-name]`
2. Verify Eureka: `http://localhost:8761`
3. Test gateway health: `http://localhost:8080/actuator/health`

---

**Collection:** API Gateway v6  
**Status:** ✅ Production Ready  
**Maintained by:** Backend Team

