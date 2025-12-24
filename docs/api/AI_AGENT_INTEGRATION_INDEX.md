# AI Agent Backend Integration - Documentation Index

**Created:** December 25, 2025  
**Purpose:** Guide AI agents to connect to the Social Media Backend

---

## 📚 Documentation Files

| File | Purpose | Use When |
|------|---------|----------|
| **AI_AGENT_API_DOCUMENTATION.md** | Complete API reference | You need detailed endpoint documentation |
| **AI_AGENT_QUICK_REFERENCE.md** | Quick lookup guide | You need fast access to common operations |
| **ENDPOINT_MAP.md** | Visual endpoint hierarchy | You need to understand the API structure |

---

## 🎯 Quick Start for AI Agent

### Step 1: Verify Services are Running
```bash
./check-services-health.sh
```

### Step 2: Test Authentication
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier": "demotest", "password": "Demo@test1"}'
```

### Step 3: Save the Token
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1
}
```

### Step 4: Make Authenticated Requests
```bash
curl -X GET http://localhost:8080/api/v1/profiles/me \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

---

## 🔑 Essential Information

### Base URL
```
http://localhost:8080
```

### Demo Credentials
```
Username: demotest
Password: Demo@test1
Email: demotest@example.com
```

### Authentication Header Format
```
Authorization: Bearer {your-jwt-token}
```

### Common Request Pattern
```javascript
const response = await fetch('http://localhost:8080/api/v1/endpoint', {
  method: 'POST',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  },
  body: JSON.stringify({ data: 'here' })
});
```

---

## 📋 Service Endpoints Summary

### Authentication
- **Base:** `/api/v1/auth/**`
- **Key Endpoints:** `/register`, `/login`, `/me`, `/forgot-password`

### User Management (3 Controllers!)
- **Accounts:** `/api/v1/accounts/**` - Core account data
- **Profiles:** `/api/v1/profiles/**` - Public profiles with privacy
- **Users:** `/api/v1/users/**` - Admin/internal operations

### Content
- **Posts:** `/api/v1/media/posts/**` - Text & image posts
- **Reels:** `/api/v1/media/reels/**` - Video content

### Social Features
- **Feed:** `/api/v1/feed/**` - Personalized content feed
- **Comments:** `/api/v1/comments/**` - Comment system
- **Social Graph:** `/api/v1/social-graph/**` - Follow/unfollow

### Messaging
- **Conversations:** `/api/v1/conversations/**` - Chat conversations
- **Messages:** `/api/v1/messages/**` - Direct messages
- **WebSocket:** `ws://localhost:8087/ws` - Real-time messaging

---

## 🗺️ Documentation Structure

```
AI Agent Documentation
│
├── AI_AGENT_API_DOCUMENTATION.md (MAIN REFERENCE)
│   ├── Architecture Overview
│   ├── Authentication Guide
│   │   ├── Register
│   │   ├── Login
│   │   ├── JWT Usage
│   │   └── Password Reset
│   ├── API Endpoints by Service
│   │   ├── Auth Service
│   │   ├── User Service (3 controllers)
│   │   ├── Media Service (Posts & Reels)
│   │   ├── Feed Service
│   │   ├── Comment Service
│   │   ├── Messaging Service
│   │   └── Social Graph Service
│   ├── Common Patterns
│   │   ├── Pagination
│   │   ├── File Uploads
│   │   └── Response Formats
│   ├── Error Handling
│   ├── Demo Credentials
│   ├── Rate Limiting
│   ├── WebSocket Guide
│   └── Troubleshooting
│
├── AI_AGENT_QUICK_REFERENCE.md (QUICK LOOKUP)
│   ├── Quick Start
│   ├── Endpoint Tables
│   ├── Code Examples
│   ├── Common Patterns
│   ├── Service Ports
│   └── Troubleshooting Tips
│
└── ENDPOINT_MAP.md (VISUAL STRUCTURE)
    ├── Complete Endpoint Tree
    ├── User Service Controllers Explained
    ├── Gateway Routing Logic
    ├── Data Flow Examples
    ├── Architecture Diagram
    └── Getting Started Checklist
```

---

## 💡 Common Use Cases

### 1. User Registration & Login
```
1. POST /api/v1/auth/register
2. POST /api/v1/auth/login
3. Store token from response
4. Use token in Authorization header
```
**See:** AI_AGENT_API_DOCUMENTATION.md → Authentication Section

### 2. Creating Content
```
1. Login to get token
2. POST /api/v1/media/posts/text (with auth header)
3. Get post ID from response
```
**See:** AI_AGENT_QUICK_REFERENCE.md → Create Text Post

### 3. Viewing Feed
```
1. GET /api/v1/feed?userId={id}&count=50
2. Parse array of reels
3. Display to user
```
**See:** AI_AGENT_API_DOCUMENTATION.md → Feed Service

### 4. Social Interactions
```
1. POST /api/v1/social-graph/follow (follow user)
2. POST /api/v1/comments (comment on post)
3. POST /api/v1/comments/{id}/like (like comment)
```
**See:** ENDPOINT_MAP.md → Social Graph Service

### 5. Direct Messaging
```
1. POST /api/v1/conversations (create conversation)
2. POST /api/v1/messages (send message)
3. GET /api/v1/messages?conversationId={id} (get messages)
```
**See:** AI_AGENT_API_DOCUMENTATION.md → Messaging Service

---

## 🔍 Finding Information

### "How do I authenticate?"
→ See **AI_AGENT_API_DOCUMENTATION.md** - Authentication Section

### "What endpoints are available?"
→ See **ENDPOINT_MAP.md** - Complete Endpoint Tree

### "Quick code example for X?"
→ See **AI_AGENT_QUICK_REFERENCE.md** - Request Examples

### "What's the difference between /users, /accounts, /profiles?"
→ See **ENDPOINT_MAP.md** - User Service - Three Controllers Explained

### "How does the API Gateway work?"
→ See **ENDPOINT_MAP.md** - Gateway Routing Logic

### "What are the error codes?"
→ See **AI_AGENT_API_DOCUMENTATION.md** - Error Handling

### "WebSocket connection?"
→ See **AI_AGENT_API_DOCUMENTATION.md** - WebSocket Connections

---

## ⚠️ Important Notes

### 1. Always Use API Gateway
- ✅ Correct: `http://localhost:8080/api/v1/...`
- ❌ Wrong: `http://localhost:8081/v1/...` (direct to service)

### 2. Include /api Prefix
- ✅ Correct: `/api/v1/users/123`
- ❌ Wrong: `/v1/users/123`

### 3. Authentication Format
- ✅ Correct: `Authorization: Bearer eyJhbG...`
- ❌ Wrong: `Authorization: eyJhbG...`

### 4. User Service Has 3 Controllers
- `/api/v1/accounts/**` - Account management
- `/api/v1/users/**` - Admin operations
- `/api/v1/profiles/**` - Public profiles

### 5. WebSocket Bypasses Gateway
- ✅ WebSocket: `ws://localhost:8087/ws`
- ❌ Not through gateway

---

## 🛠️ Testing Tools

### cURL
```bash
# Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier": "demotest", "password": "Demo@test1"}'

# Authenticated request
curl -X GET http://localhost:8080/api/v1/profiles/me \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### JavaScript (Fetch API)
```javascript
const response = await fetch('http://localhost:8080/api/v1/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    identifier: 'demotest',
    password: 'Demo@test1'
  })
});
const { token } = await response.json();
```

### Health Checks
```bash
./check-services-health.sh
curl http://localhost:8080/actuator/health
```

---

## 📊 Service Architecture

```
Client (AI Agent)
      ↓
API Gateway :8080 (Entry Point)
      ↓
┌─────┴─────┬──────┬───────┬─────────┬──────────┬────────┬──────────┐
│           │      │       │         │          │        │          │
Auth      User   Media   Feed   Comment   Messaging   Social    
:8084     :8081  :8082   :8083   :8085      :8087     Graph
                                                       :8086
```

---

## 🚀 Next Steps

1. **Read the main documentation:**
   - Open `AI_AGENT_API_DOCUMENTATION.md`
   - Understand authentication flow
   - Review available endpoints

2. **Test with demo credentials:**
   - Login as `demotest` / `Demo@test1`
   - Get JWT token
   - Make authenticated requests

3. **Explore the API:**
   - Create posts
   - Get feed
   - Comment on content
   - Follow users

4. **Integrate into your agent:**
   - Use the code examples
   - Handle errors properly
   - Implement rate limiting awareness

---

## 📞 Support Files

- `LOCAL_SETUP_GUIDE.md` - How to run services locally
- `DEMO_CREDENTIALS_UPDATED.md` - Demo user details
- `check-services-health.sh` - Health check script
- `HOW_TO_RUN_SERVICES.md` - Service startup guide

---

## ✅ Checklist for AI Agent

Before starting development:
- [ ] Services are running (`./check-services-health.sh`)
- [ ] Can login with demo credentials
- [ ] Understand JWT token usage
- [ ] Know the base URL: `http://localhost:8080`
- [ ] Understand the 3 user service controllers
- [ ] Have error handling strategy
- [ ] Know rate limits: 100 req/sec

---

**Ready to Connect!**

Your AI agent now has complete documentation to interact with the Social Media Backend. Start with authentication, then explore the various services based on your needs.

For detailed information on any endpoint, refer to **AI_AGENT_API_DOCUMENTATION.md**.

