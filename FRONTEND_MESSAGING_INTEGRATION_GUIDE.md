# Frontend Messaging Service Integration Guide

This guide explains how to connect your frontend application to the messaging service for real-time chat functionality.

## Overview

The messaging service provides:
- **REST API** for creating conversations, sending messages, and retrieving message history
- **WebSocket/STOMP** for real-time message delivery, typing indicators, and user status updates

---

## Architecture

### Service URLs

When running locally:
- **Via API Gateway**: `http://localhost:8080/api/v1/`
- **Direct to Messaging Service**: `http://localhost:8087/`

**Recommended**: Use the API Gateway for all HTTP requests (handles authentication automatically).

**Important**: WebSocket connections should connect **DIRECTLY** to the messaging service (not through the gateway).

### Endpoints

#### REST API (via Gateway)
- `POST /api/v1/conversations` - Create a new conversation
- `GET /api/v1/conversations` - Get all user conversations
- `GET /api/v1/conversations/{id}` - Get specific conversation
- `POST /api/v1/conversations/{id}/messages` - Send a message
- `GET /api/v1/conversations/{id}/messages` - Get message history (paginated)
- `PUT /api/v1/conversations/{id}/messages/{messageId}/read` - Mark message as read

#### WebSocket (Direct Connection)
- **Connection URL**: `ws://localhost:8087/ws/messages`
- **Protocol**: STOMP over SockJS

---

## Step 1: Install Dependencies

### For React/Next.js

```bash
npm install @stomp/stompjs sockjs-client
# or
yarn add @stomp/stompjs sockjs-client
```

### For Vue

```bash
npm install @stomp/stompjs sockjs-client
# or
yarn add @stomp/stompjs sockjs-client
```

---

## Step 2: REST API Integration

### Create Conversation

```javascript
// Using fetch
async function createConversation(participantIds, title = null) {
  const token = localStorage.getItem('jwt_token'); // Your JWT token
  
  const response = await fetch('http://localhost:8080/api/v1/conversations', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({
      participantIds: participantIds, // Array of user IDs
      title: title, // Optional, for group chats
      isGroup: participantIds.length > 1
    })
  });
  
  if (!response.ok) {
    throw new Error('Failed to create conversation');
  }
  
  return await response.json();
}

// Example usage
const conversation = await createConversation(['user-id-123', 'user-id-456'], 'Team Chat');
```

### Get All Conversations

```javascript
async function getConversations() {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch('http://localhost:8080/api/v1/conversations', {
    headers: {
      'Authorization': `Bearer ${token}`
    }
  });
  
  return await response.json();
}
```

### Send Message

```javascript
async function sendMessage(conversationId, content, contentType = 'TEXT') {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(
    `http://localhost:8080/api/v1/conversations/${conversationId}/messages`,
    {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({
        content: content,
        contentType: contentType // TEXT, IMAGE, VIDEO, AUDIO, FILE
      })
    }
  );
  
  return await response.json();
}
```

### Get Message History

```javascript
async function getMessages(conversationId, page = 0, size = 50) {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(
    `http://localhost:8080/api/v1/conversations/${conversationId}/messages?page=${page}&size=${size}`,
    {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    }
  );
  
  return await response.json();
}
```

---

## Step 3: WebSocket Integration

### React Example

```javascript
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { useEffect, useState, useRef } from 'react';

function useMessagingWebSocket(conversationId) {
  const [messages, setMessages] = useState([]);
  const [connected, setConnected] = useState(false);
  const clientRef = useRef(null);

  useEffect(() => {
    const token = localStorage.getItem('jwt_token');
    
    // Create WebSocket connection (DIRECT to messaging service)
    const client = new Client({
      webSocketFactory: () => new SockJS('http://localhost:8087/ws/messages'),
      connectHeaders: {
        Authorization: `Bearer ${token}`
      },
      debug: (str) => {
        console.log('[STOMP]', str);
      },
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
    });

    // On successful connection
    client.onConnect = (frame) => {
      console.log('Connected to messaging service:', frame);
      setConnected(true);

      // Subscribe to conversation messages
      client.subscribe(`/topic/conversations/${conversationId}/messages`, (message) => {
        const newMessage = JSON.parse(message.body);
        console.log('New message received:', newMessage);
        setMessages((prev) => [...prev, newMessage]);
      });

      // Subscribe to typing indicators
      client.subscribe(`/topic/conversations/${conversationId}/typing`, (message) => {
        const typingData = JSON.parse(message.body);
        console.log('Typing indicator:', typingData);
        // Handle typing indicator UI
      });

      // Subscribe to user status updates
      client.subscribe(`/user/queue/status`, (message) => {
        const statusData = JSON.parse(message.body);
        console.log('User status update:', statusData);
        // Handle user online/offline status
      });
    };

    // On connection error
    client.onStompError = (frame) => {
      console.error('STOMP error:', frame);
      setConnected(false);
    };

    // Activate the client
    client.activate();
    clientRef.current = client;

    // Cleanup on unmount
    return () => {
      if (client.active) {
        client.deactivate();
      }
    };
  }, [conversationId]);

  // Function to send typing indicator
  const sendTypingIndicator = (isTyping) => {
    if (clientRef.current?.connected) {
      const userId = localStorage.getItem('user_id'); // Your user ID
      clientRef.current.publish({
        destination: `/app/conversations/${conversationId}/typing`,
        body: JSON.stringify({ userId, isTyping })
      });
    }
  };

  return { messages, connected, sendTypingIndicator };
}

// Usage in component
function ChatComponent({ conversationId }) {
  const { messages, connected, sendTypingIndicator } = useMessagingWebSocket(conversationId);
  const [inputValue, setInputValue] = useState('');

  const handleTyping = () => {
    sendTypingIndicator(true);
    // Debounce and send false after user stops typing
    setTimeout(() => sendTypingIndicator(false), 1000);
  };

  const handleSendMessage = async () => {
    await sendMessage(conversationId, inputValue);
    setInputValue('');
  };

  return (
    <div>
      <div>Status: {connected ? '🟢 Connected' : '🔴 Disconnected'}</div>
      <div>
        {messages.map((msg, index) => (
          <div key={index}>{msg.content}</div>
        ))}
      </div>
      <input
        value={inputValue}
        onChange={(e) => {
          setInputValue(e.target.value);
          handleTyping();
        }}
      />
      <button onClick={handleSendMessage}>Send</button>
    </div>
  );
}
```

### Vue 3 Example

```javascript
import { ref, onMounted, onUnmounted } from 'vue';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

export function useMessagingWebSocket(conversationId) {
  const messages = ref([]);
  const connected = ref(false);
  let client = null;

  const connect = () => {
    const token = localStorage.getItem('jwt_token');

    client = new Client({
      webSocketFactory: () => new SockJS('http://localhost:8087/ws/messages'),
      connectHeaders: {
        Authorization: `Bearer ${token}`
      },
      debug: (str) => console.log('[STOMP]', str),
      reconnectDelay: 5000,
    });

    client.onConnect = () => {
      console.log('Connected to messaging service');
      connected.value = true;

      // Subscribe to messages
      client.subscribe(`/topic/conversations/${conversationId}/messages`, (message) => {
        const newMessage = JSON.parse(message.body);
        messages.value.push(newMessage);
      });
    };

    client.onStompError = (frame) => {
      console.error('STOMP error:', frame);
      connected.value = false;
    };

    client.activate();
  };

  const disconnect = () => {
    if (client?.active) {
      client.deactivate();
    }
  };

  const sendTypingIndicator = (isTyping) => {
    if (client?.connected) {
      const userId = localStorage.getItem('user_id');
      client.publish({
        destination: `/app/conversations/${conversationId}/typing`,
        body: JSON.stringify({ userId, isTyping })
      });
    }
  };

  onMounted(connect);
  onUnmounted(disconnect);

  return { messages, connected, sendTypingIndicator };
}
```

---

## Step 4: Complete Integration Flow

### 1. User Authentication
```javascript
// After login, store the JWT token
async function login(email, password) {
  const response = await fetch('http://localhost:8080/api/v1/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password })
  });
  
  const data = await response.json();
  localStorage.setItem('jwt_token', data.token);
  localStorage.setItem('user_id', data.userId);
}
```

### 2. Load Conversations on App Start
```javascript
useEffect(() => {
  async function loadConversations() {
    const convos = await getConversations();
    setConversations(convos);
  }
  loadConversations();
}, []);
```

### 3. Select Conversation and Connect WebSocket
```javascript
function handleSelectConversation(conversationId) {
  setSelectedConversation(conversationId);
  // WebSocket connection will be established via the hook
}
```

### 4. Send Messages
```javascript
async function handleSendMessage(content) {
  // Send via REST API
  const message = await sendMessage(selectedConversation, content);
  
  // WebSocket will deliver the message to all participants
  // including yourself (so you'll receive it via subscription)
}
```

---

## WebSocket Topics & Destinations

### Subscribe To (Receive):
- `/topic/conversations/{conversationId}/messages` - New messages in conversation
- `/topic/conversations/{conversationId}/typing` - Typing indicators
- `/user/queue/status` - User status updates (online/offline)

### Publish To (Send):
- `/app/conversations/{conversationId}/typing` - Send typing indicator
- `/app/users/status` - Update your online status

---

## Environment Configuration

### Development (Local)
```javascript
const config = {
  apiGateway: 'http://localhost:8080/api/v1',
  messagingWebSocket: 'http://localhost:8087/ws/messages'
};
```

### Production
```javascript
const config = {
  apiGateway: 'https://api.yourdomain.com/api/v1',
  messagingWebSocket: 'wss://messaging.yourdomain.com/ws/messages'
};
```

---

## Testing the Connection

### 1. Start the Services
```bash
./run-local-complete.sh
```

### 2. Test REST API
```bash
# Get conversations (replace with your JWT token)
curl -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  http://localhost:8080/api/v1/conversations
```

### 3. Test WebSocket
Open browser console and run:
```javascript
const socket = new SockJS('http://localhost:8087/ws/messages');
const stompClient = Stomp.over(socket);
stompClient.connect(
  { Authorization: 'Bearer YOUR_JWT_TOKEN' },
  (frame) => console.log('Connected:', frame),
  (error) => console.error('Error:', error)
);
```

---

## Common Issues & Solutions

### Issue 1: CORS Errors
**Solution**: The messaging service is configured to allow `http://localhost:3000` and `http://localhost:5173`. If your frontend runs on a different port, update:

```yaml
# messaging-service/src/main/resources/application.yml
messaging:
  websocket:
    allowed-origins: http://localhost:3000,http://localhost:5173,http://localhost:YOUR_PORT
```

### Issue 2: WebSocket Connection Fails
**Solution**: 
- Ensure messaging service is running: `curl http://localhost:8087/actuator/health`
- Check JWT token is valid
- Connect DIRECTLY to messaging service (port 8087), not via gateway

### Issue 3: 401 Unauthorized
**Solution**: 
- Ensure JWT token is included in headers
- Token must be obtained from auth service first
- Token format: `Authorization: Bearer YOUR_TOKEN`

### Issue 4: Messages Not Appearing in Real-time
**Solution**:
- Check WebSocket connection status
- Verify you're subscribed to correct topic: `/topic/conversations/{conversationId}/messages`
- Check browser console for STOMP errors

---

## Best Practices

1. **Connection Management**: 
   - Connect to WebSocket when user opens chat
   - Disconnect when leaving chat view to save resources

2. **Error Handling**:
   - Implement reconnection logic (built into `@stomp/stompjs`)
   - Show connection status to user

3. **Token Refresh**:
   - Monitor token expiration
   - Reconnect WebSocket with new token when refreshed

4. **Message Deduplication**:
   - Use message IDs to prevent duplicates
   - Messages sent via REST will also arrive via WebSocket

5. **Pagination**:
   - Load message history via REST API (paginated)
   - Use WebSocket only for real-time updates

---

## Complete Example App Structure

```
src/
├── services/
│   ├── authService.js       # Login, register, token management
│   ├── messagingApi.js      # REST API calls
│   └── messagingWebSocket.js # WebSocket connection
├── hooks/
│   └── useMessaging.js      # React hook for messaging
├── components/
│   ├── ConversationList.jsx
│   ├── ChatWindow.jsx
│   └── MessageInput.jsx
└── pages/
    └── MessagesPage.jsx
```

---

## Next Steps

1. Implement user authentication in your frontend
2. Create conversation list UI
3. Build chat window component
4. Add WebSocket connection with STOMP
5. Implement typing indicators and read receipts
6. Add file upload support for media messages

For more details, see:
- `messaging-service/src/main/java/com/pm/messagingservice/presentation/api/` - REST controllers
- `messaging-service/src/main/java/com/pm/messagingservice/config/WebSocketConfig.java` - WebSocket config
- API Gateway configuration: `api-gateway/src/main/resources/application.yml`

