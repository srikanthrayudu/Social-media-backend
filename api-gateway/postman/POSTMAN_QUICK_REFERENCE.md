# API Gateway Postman Collection - Quick Reference

**Version:** v6 | **Date:** November 29, 2025 | **Total Endpoints:** 67

---

## 🚀 Quick Start

### 1. Import Collection
```
File → Import → api-gateway/postman/API Gateway.postman_collection.json
```

### 2. Import Environment
```
File → Import → api-gateway/postman/API Gateway.local.postman_environment.json
```

### 3. Basic Flow
```
1. Register  →  2. Login  →  3. Upload Reel  →  4. Get Feed
```

---

## ⚡ Most Common Endpoints

| Endpoint | Method | Path | Auth |
|----------|--------|------|------|
| **Register** | POST | `/api/auth/register` | ❌ |
| **Login** | POST | `/api/auth/login` | ❌ |
| **Get Me** | GET | `/api/auth/me` | ✅ |
| **Get Feed** | GET | `/api/feed/feed?userId={id}&count=20` | ✅ |
| **Upload Reel** | POST | `/api/media/reels` | ✅ |
| **List Reels** | GET | `/api/media/reels?page=0&size=20` | ✅ |
| **Send Message** | POST | `/api/conversations/{id}/messages` | ✅ |
| **Get Messages** | GET | `/api/conversations/{id}/messages` | ✅ |

---

## 🆕 New in v6

### Media Service (6 new)
- ✨ Upload Reel (Metadata Only) - Reuse existing video URLs
- ✨ Record Interaction - Track likes, views, shares
- ✨ Auto-Generate Demo Reels - Create test data
- ✨ List by Creator - Filter reels by user
- ✨ List by Category - Filter reels by category

### User Service (5 new)
- ✨ Get Profile by ID
- ✨ Get Profile by Username
- ✨ Update Profile
- ✨ Get Account by ID
- ✨ Get Account by Email

---

## 📊 Endpoint Count by Section

```
Auth             ████████  7 endpoints
WebAuthn         ████      4 endpoints
Users            ██████████████████████  22 endpoints
Feed             ███       3 endpoints
Interactions     ████      4 endpoints
Media            ██████████  10 endpoints
Messaging        ████████  8 endpoints
Health           ████      4 endpoints
Testing          █████     5 endpoints
─────────────────────────────────────
TOTAL                      67 endpoints
```

---

## 🔐 Authentication

Most endpoints require JWT:
```
Authorization: Bearer {{token}}
```

The `{{token}}` variable is automatically set after login.

---

## 💡 Pro Tips

### Generate Test Data
```bash
POST /api/media/reels/autogen?count=50
```

### Reuse Video URLs
```bash
POST /api/media/reels/metadata
Body: creatorId, title, mediaUrl, thumbnailUrl
```

### Test All Routes
```bash
GET /actuator/gateway/routes
```

### Check Gateway Health
```bash
GET /actuator/health
```

---

## 🔗 Service Ports

| Service | Port | Gateway Path |
|---------|------|--------------|
| Gateway | 8080 | Entry point |
| User Service | 8081 | `/api/users/**` |
| Media Service | 8082 | `/api/media/**` |
| Feed Service | 8083 | `/api/feed/**` |
| Auth Service | 8084 | `/api/auth/**` |
| Messaging | 8087 | `/api/conversations/**` |

---

## 🧪 Example Flows

### Content Creation Flow
```
1. Login → Get token
2. Upload Reel → Get reelId
3. Record Interaction → Like/View
4. Get Feed → See personalized content
```

### Messaging Flow
```
1. Login → Get token
2. Create Conversation → Get conversationId
3. Send Message → Get messageId
4. Get Messages → View conversation
5. Add Reaction → React to message
```

### User Management Flow
```
1. Register → Create account
2. Login → Get token
3. Update Profile → Set bio, avatar
4. Get Profile by Username → View profile
5. Update Preferences → Set categories
```

---

## 🐛 Common Issues

| Error | Solution |
|-------|----------|
| 401 Unauthorized | Login first, check `{{token}}` variable |
| 404 Not Found | Ensure gateway is running on :8080 |
| 500 Server Error | Check backend service logs |

---

## 📁 Files

```
api-gateway/postman/
├── API Gateway.postman_collection.json  ← Main file
├── API Gateway.local.postman_environment.json
├── POSTMAN_COLLECTION_UPDATE_V6.md      ← Full docs
└── POSTMAN_QUICK_REFERENCE.md           ← This file
```

---

## 📚 Full Documentation

See [POSTMAN_COLLECTION_UPDATE_V6.md](./POSTMAN_COLLECTION_UPDATE_V6.md) for:
- Complete endpoint reference
- Detailed usage examples
- Troubleshooting guide
- Contributing guidelines

---

**Collection:** API Gateway v6  
**Last Updated:** November 29, 2025  
**Status:** ✅ Production Ready

