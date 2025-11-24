# Messaging Service - Frontend Integration Guide

**Last Updated:** November 25, 2025  
**Service:** Messaging Service  
**Port:** 8087 (Direct) / 8080 (via API Gateway)  
**Status:** ✅ Connected to API Gateway

---

## Table of Contents

1. [Overview](#overview)
2. [Architecture](#architecture)
3. [API Endpoints](#api-endpoints)
4. [WebSocket Integration](#websocket-integration)
5. [Frontend Implementation](#frontend-implementation)
6. [Authentication](#authentication)
7. [Data Models](#data-models)
8. [Code Examples](#code-examples)
9. [Testing](#testing)

---

## Overview

The Messaging Service provides real-time chat functionality with support for:
- ✅ One-on-one conversations
- ✅ Group chats
- ✅ Real-time message delivery via WebSocket
- ✅ Typing indicators
- ✅ Read receipts
- ✅ Message reactions (emoji)
- ✅ Media messages (images, videos)
- ✅ User online/offline status

**Technology Stack:**
- **Backend:** Spring Boot, MongoDB, Redis, WebSocket (STOMP)
- **Service Discovery:** Eureka
- **API Gateway:** Spring Cloud Gateway
- **Real-time:** WebSocket with SockJS and STOMP

---

## Architecture

### Service Communication

```
┌─────────────┐         ┌─────────────┐         ┌─────────────────┐
│   Frontend  │ ◄─────► │ API Gateway │ ◄─────► │ Messaging Svc   │
│  (React/    │   HTTP  │   :8080     │  HTTP   │    :8087        │
│   Vue/etc)  │   WS    │             │   WS    │                 │
└─────────────┘         └─────────────┘         └─────────────────┘
                                                         │
                                                         ├──► MongoDB
                                                         └──► Redis
```

### Endpoints via API Gateway

| Protocol | Endpoint | Proxied To |
|----------|----------|------------|
| HTTP | `http://localhost:8080/api/conversations/**` | `messaging-service:8087/api/conversations/**` |
| HTTP | `http://localhost:8080/api/messages/**` | `messaging-service:8087/api/messages/**` |
| WebSocket | `ws://localhost:8080/ws` | `messaging-service:8087/ws` |

---

## API Endpoints

### Base URL
- **Development:** `http://localhost:8080`
- **Production:** `https://your-domain.com`

### Authentication
All endpoints require the `X-User-Id` header:
```
X-User-Id: user123
```

---

### 1. Conversation Endpoints

#### Create Conversation
```http
POST /api/conversations
Content-Type: application/json
X-User-Id: user123

{
  "participantIds": ["user456", "user789"],
  "isGroup": false,
  "groupName": "Optional Group Name"
}
```

**Response:**
```json
{
  "id": "conv_123",
  "participantIds": ["user123", "user456"],
  "isGroup": false,
  "groupName": null,
  "createdAt": "2025-11-25T10:30:00Z",
  "lastMessageAt": null,
  "unreadCount": 0
}
```

#### Get User Conversations
```http
GET /api/conversations
X-User-Id: user123
```

**Response:**
```json
[
  {
    "id": "conv_123",
    "participantIds": ["user123", "user456"],
    "isGroup": false,
    "groupName": null,
    "createdAt": "2025-11-25T10:30:00Z",
    "lastMessageAt": "2025-11-25T11:00:00Z",
    "unreadCount": 3
  }
]
```

#### Get Single Conversation
```http
GET /api/conversations/{conversationId}
X-User-Id: user123
```

#### Add Participant to Group
```http
POST /api/conversations/{conversationId}/participants/{participantId}
X-User-Id: user123
```

#### Remove Participant from Group
```http
DELETE /api/conversations/{conversationId}/participants/{participantId}
X-User-Id: user123
```

#### Delete Conversation
```http
DELETE /api/conversations/{conversationId}
X-User-Id: user123
```

---

### 2. Message Endpoints

#### Send Message
```http
POST /api/conversations/{conversationId}/messages
Content-Type: application/json
X-User-Id: user123

{
  "content": "Hello, how are you?",
  "type": "TEXT",
  "mediaUrl": null,
  "replyToMessageId": null
}
```

**Message Types:**
- `TEXT` - Text message
- `IMAGE` - Image message (with mediaUrl)
- `VIDEO` - Video message (with mediaUrl)
- `FILE` - File message (with mediaUrl)

**Response:**
```json
{
  "id": "msg_456",
  "conversationId": "conv_123",
  "senderId": "user123",
  "content": "Hello, how are you?",
  "type": "TEXT",
  "mediaUrl": null,
  "timestamp": "2025-11-25T11:00:00Z",
  "readReceipts": [],
  "reactions": [],
  "deleted": false,
  "replyToMessageId": null
}
```

#### Get Messages
```http
GET /api/conversations/{conversationId}/messages?page=0&size=50
X-User-Id: user123
```

**Response:**
```json
{
  "content": [
    {
      "id": "msg_456",
      "conversationId": "conv_123",
      "senderId": "user123",
      "content": "Hello!",
      "type": "TEXT",
      "timestamp": "2025-11-25T11:00:00Z",
      "readReceipts": [
        {
          "userId": "user456",
          "readAt": "2025-11-25T11:01:00Z"
        }
      ],
      "reactions": []
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 50
  },
  "totalPages": 1,
  "totalElements": 10,
  "last": true
}
```

#### Mark Message as Read
```http
PUT /api/conversations/{conversationId}/messages/{messageId}/read
X-User-Id: user123
```

#### Add Reaction to Message
```http
POST /api/conversations/{conversationId}/messages/{messageId}/react?emoji=👍
X-User-Id: user123
```

**Supported Emojis:** 👍 ❤️ 😂 😮 😢 😡 🎉 etc.

#### Remove Reaction from Message
```http
DELETE /api/conversations/{conversationId}/messages/{messageId}/react
X-User-Id: user123
```

#### Delete Message
```http
DELETE /api/conversations/{conversationId}/messages/{messageId}
X-User-Id: user123
```

---

## WebSocket Integration

### Connection URL
```
ws://localhost:8080/ws
```

### Protocol
The service uses **STOMP over WebSocket** with **SockJS** fallback.

### Connection Flow

1. **Connect to WebSocket**
2. **Subscribe to Topics**
3. **Send/Receive Messages**

---

### Topics to Subscribe

#### 1. Conversation Messages
Subscribe to receive new messages in a conversation:
```
/topic/conversations/{conversationId}/messages
```

**Message Format:**
```json
{
  "id": "msg_789",
  "conversationId": "conv_123",
  "senderId": "user456",
  "content": "New message!",
  "type": "TEXT",
  "timestamp": "2025-11-25T11:30:00Z"
}
```

#### 2. Typing Indicators
Subscribe to typing indicators in a conversation:
```
/topic/conversations/{conversationId}/typing
```

**Message Format:**
```json
{
  "userId": "user456",
  "isTyping": true
}
```

#### 3. User Status
Subscribe to a user's online/offline status:
```
/topic/users/{userId}/status
```

**Message Format:**
```json
{
  "userId": "user456",
  "isOnline": true
}
```

#### 4. User Notifications
Subscribe to personal notifications:
```
/user/queue/notifications
```

---

### Send Messages via WebSocket

#### Send Typing Indicator
```
DESTINATION: /app/conversations/{conversationId}/typing
BODY:
{
  "userId": "user123",
  "isTyping": true
}
```

#### Update User Status
```
DESTINATION: /app/users/status
BODY:
{
  "userId": "user123",
  "isOnline": true
}
```

---

## Frontend Implementation

### Technology Options

#### 1. React with SockJS + STOMP
```bash
npm install sockjs-client @stomp/stompjs
```

#### 2. Vue with SockJS + STOMP
```bash
npm install sockjs-client @stomp/stompjs
```

#### 3. Plain JavaScript
```bash
npm install sockjs-client @stomp/stompjs
```

---

### React Implementation Example

#### 1. WebSocket Hook

```javascript
// hooks/useMessaging.js
import { useEffect, useRef, useState } from 'react';
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';

export const useMessaging = (userId) => {
  const stompClient = useRef(null);
  const [isConnected, setIsConnected] = useState(false);
  const [messages, setMessages] = useState([]);

  useEffect(() => {
    // Create WebSocket connection
    const socket = new SockJS('http://localhost:8080/ws');
    const client = new Client({
      webSocketFactory: () => socket,
      debug: (str) => console.log(str),
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
    });

    client.onConnect = () => {
      console.log('Connected to messaging service');
      setIsConnected(true);
    };

    client.onStompError = (frame) => {
      console.error('STOMP error', frame);
    };

    client.activate();
    stompClient.current = client;

    return () => {
      if (client.active) {
        client.deactivate();
      }
    };
  }, [userId]);

  const subscribeToConversation = (conversationId, onMessage) => {
    if (!stompClient.current || !isConnected) return null;

    return stompClient.current.subscribe(
      `/topic/conversations/${conversationId}/messages`,
      (message) => {
        const newMessage = JSON.parse(message.body);
        onMessage(newMessage);
      }
    );
  };

  const subscribeToTyping = (conversationId, onTyping) => {
    if (!stompClient.current || !isConnected) return null;

    return stompClient.current.subscribe(
      `/topic/conversations/${conversationId}/typing`,
      (message) => {
        const typingData = JSON.parse(message.body);
        onTyping(typingData);
      }
    );
  };

  const sendTypingIndicator = (conversationId, isTyping) => {
    if (!stompClient.current || !isConnected) return;

    stompClient.current.publish({
      destination: `/app/conversations/${conversationId}/typing`,
      body: JSON.stringify({ userId, isTyping }),
    });
  };

  const updateUserStatus = (isOnline) => {
    if (!stompClient.current || !isConnected) return;

    stompClient.current.publish({
      destination: '/app/users/status',
      body: JSON.stringify({ userId, isOnline }),
    });
  };

  return {
    isConnected,
    subscribeToConversation,
    subscribeToTyping,
    sendTypingIndicator,
    updateUserStatus,
  };
};
```

#### 2. Messaging Service Hook

```javascript
// hooks/useMessagingAPI.js
import { useState, useCallback } from 'react';
import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

export const useMessagingAPI = (userId) => {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const headers = {
    'X-User-Id': userId,
    'Content-Type': 'application/json',
  };

  // Get all conversations
  const getConversations = useCallback(async () => {
    setLoading(true);
    try {
      const response = await axios.get(`${API_BASE_URL}/conversations`, { headers });
      setLoading(false);
      return response.data;
    } catch (err) {
      setError(err.message);
      setLoading(false);
      throw err;
    }
  }, [userId]);

  // Create conversation
  const createConversation = useCallback(async (participantIds, isGroup = false, groupName = null) => {
    setLoading(true);
    try {
      const response = await axios.post(
        `${API_BASE_URL}/conversations`,
        { participantIds, isGroup, groupName },
        { headers }
      );
      setLoading(false);
      return response.data;
    } catch (err) {
      setError(err.message);
      setLoading(false);
      throw err;
    }
  }, [userId]);

  // Get messages
  const getMessages = useCallback(async (conversationId, page = 0, size = 50) => {
    setLoading(true);
    try {
      const response = await axios.get(
        `${API_BASE_URL}/conversations/${conversationId}/messages?page=${page}&size=${size}`,
        { headers }
      );
      setLoading(false);
      return response.data;
    } catch (err) {
      setError(err.message);
      setLoading(false);
      throw err;
    }
  }, [userId]);

  // Send message
  const sendMessage = useCallback(async (conversationId, content, type = 'TEXT', mediaUrl = null) => {
    setLoading(true);
    try {
      const response = await axios.post(
        `${API_BASE_URL}/conversations/${conversationId}/messages`,
        { content, type, mediaUrl },
        { headers }
      );
      setLoading(false);
      return response.data;
    } catch (err) {
      setError(err.message);
      setLoading(false);
      throw err;
    }
  }, [userId]);

  // Mark as read
  const markAsRead = useCallback(async (conversationId, messageId) => {
    try {
      const response = await axios.put(
        `${API_BASE_URL}/conversations/${conversationId}/messages/${messageId}/read`,
        {},
        { headers }
      );
      return response.data;
    } catch (err) {
      console.error('Error marking as read:', err);
      throw err;
    }
  }, [userId]);

  // Add reaction
  const addReaction = useCallback(async (conversationId, messageId, emoji) => {
    try {
      const response = await axios.post(
        `${API_BASE_URL}/conversations/${conversationId}/messages/${messageId}/react?emoji=${emoji}`,
        {},
        { headers }
      );
      return response.data;
    } catch (err) {
      console.error('Error adding reaction:', err);
      throw err;
    }
  }, [userId]);

  return {
    loading,
    error,
    getConversations,
    createConversation,
    getMessages,
    sendMessage,
    markAsRead,
    addReaction,
  };
};
```

#### 3. Chat Component Example

```javascript
// components/ChatWindow.jsx
import React, { useState, useEffect, useRef } from 'react';
import { useMessaging } from '../hooks/useMessaging';
import { useMessagingAPI } from '../hooks/useMessagingAPI';

export const ChatWindow = ({ userId, conversationId }) => {
  const [messages, setMessages] = useState([]);
  const [newMessage, setNewMessage] = useState('');
  const [typing, setTyping] = useState({});
  
  const { isConnected, subscribeToConversation, subscribeToTyping, sendTypingIndicator } = useMessaging(userId);
  const { getMessages, sendMessage } = useMessagingAPI(userId);
  
  const messagesEndRef = useRef(null);

  // Load initial messages
  useEffect(() => {
    const loadMessages = async () => {
      try {
        const response = await getMessages(conversationId);
        setMessages(response.content);
      } catch (error) {
        console.error('Failed to load messages:', error);
      }
    };
    loadMessages();
  }, [conversationId]);

  // Subscribe to real-time messages
  useEffect(() => {
    if (!isConnected) return;

    const subscription = subscribeToConversation(conversationId, (message) => {
      setMessages((prev) => [...prev, message]);
      scrollToBottom();
    });

    const typingSubscription = subscribeToTyping(conversationId, (typingData) => {
      setTyping((prev) => ({
        ...prev,
        [typingData.userId]: typingData.isTyping,
      }));
    });

    return () => {
      subscription?.unsubscribe();
      typingSubscription?.unsubscribe();
    };
  }, [isConnected, conversationId]);

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  const handleSendMessage = async (e) => {
    e.preventDefault();
    if (!newMessage.trim()) return;

    try {
      await sendMessage(conversationId, newMessage);
      setNewMessage('');
      sendTypingIndicator(conversationId, false);
    } catch (error) {
      console.error('Failed to send message:', error);
    }
  };

  const handleTyping = (e) => {
    setNewMessage(e.target.value);
    sendTypingIndicator(conversationId, e.target.value.length > 0);
  };

  return (
    <div className="chat-window">
      <div className="messages">
        {messages.map((msg) => (
          <div key={msg.id} className={`message ${msg.senderId === userId ? 'sent' : 'received'}`}>
            <div className="message-content">{msg.content}</div>
            <div className="message-time">{new Date(msg.timestamp).toLocaleTimeString()}</div>
          </div>
        ))}
        <div ref={messagesEndRef} />
      </div>

      {Object.entries(typing).some(([id, isTyping]) => id !== userId && isTyping) && (
        <div className="typing-indicator">Someone is typing...</div>
      )}

      <form onSubmit={handleSendMessage} className="message-input">
        <input
          type="text"
          value={newMessage}
          onChange={handleTyping}
          placeholder="Type a message..."
          disabled={!isConnected}
        />
        <button type="submit" disabled={!isConnected || !newMessage.trim()}>
          Send
        </button>
      </form>
    </div>
  );
};
```

---

## Data Models

### ConversationDTO
```typescript
interface ConversationDTO {
  id: string;
  participantIds: string[];
  isGroup: boolean;
  groupName?: string;
  createdAt: string; // ISO 8601
  lastMessageAt?: string; // ISO 8601
  unreadCount: number;
}
```

### MessageDTO
```typescript
interface MessageDTO {
  id: string;
  conversationId: string;
  senderId: string;
  content: string;
  type: 'TEXT' | 'IMAGE' | 'VIDEO' | 'FILE';
  mediaUrl?: string;
  timestamp: string; // ISO 8601
  readReceipts: ReadReceiptDTO[];
  reactions: ReactionDTO[];
  deleted: boolean;
  replyToMessageId?: string;
}
```

### ReadReceiptDTO
```typescript
interface ReadReceiptDTO {
  userId: string;
  readAt: string; // ISO 8601
}
```

### ReactionDTO
```typescript
interface ReactionDTO {
  userId: string;
  emoji: string;
  reactedAt: string; // ISO 8601
}
```

---

## Authentication

The messaging service uses the `X-User-Id` header for authentication. In production, you should:

1. **Get JWT token from Auth Service**
2. **Extract userId from token**
3. **Add X-User-Id header to all requests**

Example with JWT:
```javascript
const token = localStorage.getItem('accessToken');
const userId = parseJwt(token).sub; // Extract user ID from JWT

const headers = {
  'Authorization': `Bearer ${token}`,
  'X-User-Id': userId,
};
```

---

## Testing

### Test WebSocket Connection

```javascript
// test-websocket.js
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';

const socket = new SockJS('http://localhost:8080/ws');
const client = new Client({
  webSocketFactory: () => socket,
  debug: console.log,
});

client.onConnect = () => {
  console.log('✅ Connected to messaging service');
  
  // Subscribe to test topic
  client.subscribe('/topic/conversations/test123/messages', (message) => {
    console.log('Received:', message.body);
  });
};

client.activate();
```

### Test REST API

```bash
# Create conversation
curl -X POST http://localhost:8080/api/conversations \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user123" \
  -d '{
    "participantIds": ["user456"],
    "isGroup": false
  }'

# Send message
curl -X POST http://localhost:8080/api/conversations/{conversationId}/messages \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user123" \
  -d '{
    "content": "Hello!",
    "type": "TEXT"
  }'

# Get messages
curl -X GET "http://localhost:8080/api/conversations/{conversationId}/messages?page=0&size=50" \
  -H "X-User-Id: user123"
```

---

## Environment Variables

### Frontend
```env
REACT_APP_API_URL=http://localhost:8080
REACT_APP_WS_URL=ws://localhost:8080/ws
```

### Docker (Already Configured)
```yaml
messaging-service:
  environment:
    - WEBSOCKET_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173
```

---

## CORS Configuration

The messaging service already has CORS enabled for:
- `http://localhost:3000` (React default)
- `http://localhost:5173` (Vite default)

To add more origins, update the Docker environment variable:
```yaml
WEBSOCKET_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173,https://your-domain.com
```

---

## Next Steps

1. ✅ **API Gateway configured** - Messaging routes added
2. ⏳ **Rebuild services** - Run `docker-compose build api-gateway messaging-service`
3. ⏳ **Restart services** - Run `docker-compose up -d`
4. ⏳ **Frontend integration** - Use the React examples above
5. ⏳ **Test WebSocket** - Verify real-time messaging works

---

## Support & Documentation

- **Full API Reference:** See this document
- **WebSocket Protocol:** STOMP over WebSocket with SockJS
- **Service Port:** 8087 (direct) / 8080 (via gateway)
- **Status:** Check `http://localhost:8080/actuator/health`

---

**Ready to integrate! 🎉**

