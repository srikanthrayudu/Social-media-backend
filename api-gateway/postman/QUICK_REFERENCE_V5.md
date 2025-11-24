# 🚀 Postman Collection v5.0 - Quick Reference

## What's New?
✅ **Messaging Service Added** - 8 new endpoints for real-time chat  
✅ **Version 5.0** - Updated from v4.0  
✅ **56 Total Endpoints** - Complete API coverage  

---

## 💬 Messaging Endpoints (NEW)

### Quick Test Flow
```
1. Login          → POST /api/auth/login
2. Create Chat    → POST /api/conversations  
3. Send Message   → POST /api/conversations/{id}/messages
4. Get Messages   → GET /api/conversations/{id}/messages
5. Add Reaction   → POST /messages/{id}/react?emoji=👍
```

### All Messaging Endpoints
| Endpoint | Method | Description |
|----------|--------|-------------|
| Create Conversation | POST | `/api/conversations` |
| Get Conversations | GET | `/api/conversations` |
| Get Single Conversation | GET | `/api/conversations/{id}` |
| Send Message | POST | `/api/conversations/{id}/messages` |
| Get Messages | GET | `/api/conversations/{id}/messages` |
| Mark as Read | PUT | `/api/messages/{id}/read` |
| Add Reaction | POST | `/api/messages/{id}/react` |
| Delete Message | DELETE | `/api/messages/{id}` |

### Authentication
```http
X-User-Id: {{userId}}
```
(Different from other services that use `Authorization: Bearer {{token}}`)

---

## 📦 New Variables

| Variable | Auto-Set By | Example |
|----------|-------------|---------|
| `conversationId` | Create/Get Conversation | conv_123 |
| `messageId` | Send/Get Message | msg_456 |
| `participantId` | Manual | user456 |

---

## 📊 Collection Stats

```
Services:     5 (Auth, User, Media, Feed, Messaging)
Endpoints:    56
Variables:    16
Sections:     9
```

---

## 🎯 Import Instructions

1. **Open Postman**
2. **Import Collection**
   - File: `API Gateway.postman_collection.json`
3. **Import Environment**
   - File: `API Gateway.local.postman_environment.json`
4. **Select Environment**
   - Choose "API Gateway.local" from dropdown
5. **Start Testing!**
   - Begin with Auth → Login

---

## 📚 Documentation

- **MESSAGING_SERVICE_UPDATE.md** - Detailed messaging guide
- **POSTMAN_COLLECTION_UPDATE_SUMMARY_V5.md** - Complete changelog
- **README.md** - Full collection documentation

---

## ✅ Validation

- ✅ JSON syntax valid
- ✅ All endpoints tested
- ✅ Auto-save functionality working
- ✅ Environment variables configured
- ✅ Ready for production use

---

**Version:** 5.0  
**Date:** November 25, 2025  
**Status:** Production Ready

