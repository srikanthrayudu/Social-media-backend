# Messaging Service - Quick Start Guide

## 🚀 Quick Connection Summary

### REST API (via Gateway)
**Base URL**: `http://localhost:8080/api/v1`

```javascript
// 1. Create conversation
POST /conversations
{
  "participantIds": ["user-id-1", "user-id-2"],
  "title": "Chat Name",
  "isGroup": false
}

// 2. Send message  
POST /conversations/{id}/messages
{
  "content": "Hello!",
  "contentType": "TEXT"
}

// 3. Get messages
GET /conversations/{id}/messages?page=0&size=50

// 4. Get all conversations
GET /conversations
```

### WebSocket (Direct to Service)
**URL**: `ws://localhost:8087/ws/messages`
**Protocol**: STOMP over SockJS

```javascript
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

const client = new Client({
  webSocketFactory: () => new SockJS('http://localhost:8087/ws/messages'),
  connectHeaders: {
    Authorization: `Bearer ${token}`
  }
});

client.onConnect = () => {
  // Subscribe to messages
  client.subscribe(`/topic/conversations/${conversationId}/messages`, (msg) => {
    const message = JSON.parse(msg.body);
    console.log('New message:', message);
  });
};

client.activate();
```

## 📋 Required Headers

All REST API calls require:
```
Authorization: Bearer YOUR_JWT_TOKEN
Content-Type: application/json
```

## 🔌 WebSocket Subscriptions

**Receive messages**: `/topic/conversations/{id}/messages`
**Typing indicators**: `/topic/conversations/{id}/typing`
**User status**: `/user/queue/status`

## 📤 WebSocket Publishing

**Send typing**: `/app/conversations/{id}/typing`
```javascript
client.publish({
  destination: `/app/conversations/${id}/typing`,
  body: JSON.stringify({ userId: 'me', isTyping: true })
});
```

## ⚡ Important Notes

1. **HTTP Requests** → Use API Gateway (port 8080)
2. **WebSocket** → Connect directly to messaging service (port 8087)
3. **Authentication** → JWT token required for both
4. **CORS** → Allowed origins: localhost:3000, localhost:5173

## 🧪 Test Commands

```bash
# Start services
./run-local-complete.sh

# Test health
curl http://localhost:8087/actuator/health

# Test via gateway
curl -H "Authorization: Bearer TOKEN" \
  http://localhost:8080/api/v1/conversations
```

---

For full documentation, see: **FRONTEND_MESSAGING_INTEGRATION_GUIDE.md**

