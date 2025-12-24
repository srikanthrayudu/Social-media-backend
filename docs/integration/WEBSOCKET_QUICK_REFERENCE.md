# WebSocket Quick Reference Guide

## Connection URLs

### Development
```javascript
// HTTP APIs (through gateway)
const API_URL = 'http://localhost:8080';

// WebSocket (direct to messaging service)
const WS_URL = 'http://localhost:8087';
```

### Production
```javascript
// HTTP APIs (through gateway)
const API_URL = 'https://api.yourdomain.com';

// WebSocket (direct to service or through nginx)
const WS_URL = 'https://ws.yourdomain.com';
```

## Frontend Implementation

### React/JavaScript Example

```javascript
import SockJS from 'sockjs-client';
import { Stomp } from '@stomp/stompjs';

// Configuration
const config = {
  apiUrl: process.env.REACT_APP_API_URL || 'http://localhost:8080',
  wsUrl: process.env.REACT_APP_WS_URL || 'http://localhost:8087'
};

// WebSocket Connection
class MessagingService {
  constructor() {
    this.stompClient = null;
    this.connected = false;
  }

  connect(token) {
    const socket = new SockJS(`${config.wsUrl}/ws/messages`);
    this.stompClient = Stomp.over(socket);
    
    // Optional: Add headers for authentication
    const headers = {
      'Authorization': `Bearer ${token}`
    };

    this.stompClient.connect(headers, 
      (frame) => {
        console.log('Connected to WebSocket');
        this.connected = true;
        this.subscribeToConversations();
      },
      (error) => {
        console.error('WebSocket connection error:', error);
        this.connected = false;
      }
    );
  }

  subscribeToConversations() {
    // Subscribe to a specific conversation
    this.stompClient.subscribe('/topic/conversations/CONV_ID/messages', 
      (message) => {
        const msg = JSON.parse(message.body);
        console.log('New message:', msg);
        // Handle new message
      }
    );

    // Subscribe to typing indicators
    this.stompClient.subscribe('/topic/conversations/CONV_ID/typing',
      (message) => {
        const typing = JSON.parse(message.body);
        console.log('Typing indicator:', typing);
        // Show/hide typing indicator
      }
    );
  }

  sendTypingIndicator(conversationId, isTyping) {
    if (this.connected) {
      this.stompClient.send(
        `/app/conversations/${conversationId}/typing`,
        {},
        JSON.stringify({ userId: 'USER_ID', isTyping })
      );
    }
  }

  disconnect() {
    if (this.stompClient) {
      this.stompClient.disconnect();
      this.connected = false;
    }
  }
}

// HTTP API Calls (through gateway)
async function sendMessage(conversationId, content, token) {
  const response = await fetch(
    `${config.apiUrl}/api/v1/conversations/${conversationId}/messages`,
    {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({ content })
    }
  );
  return response.json();
}

async function getConversations(token) {
  const response = await fetch(
    `${config.apiUrl}/api/v1/conversations`,
    {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    }
  );
  return response.json();
}

// Usage
const messaging = new MessagingService();

// After login, get token and connect
const token = 'YOUR_JWT_TOKEN';
messaging.connect(token);

// Send message via HTTP API
await sendMessage('conv123', 'Hello!', token);

// Receive via WebSocket (subscribed in connect())
```

## Environment Variables

### `.env.development`
```bash
REACT_APP_API_URL=http://localhost:8080
REACT_APP_WS_URL=http://localhost:8087
```

### `.env.production`
```bash
REACT_APP_API_URL=https://api.yourdomain.com
REACT_APP_WS_URL=https://ws.yourdomain.com
```

## WebSocket Endpoints

### STOMP Endpoint
- **URL**: `/ws/messages`
- **Full URL**: `http://localhost:8087/ws/messages`
- **Protocol**: STOMP over SockJS
- **Authentication**: JWT token in headers (optional during handshake)

### Subscribe Destinations

| Destination | Purpose | Example |
|-------------|---------|---------|
| `/topic/conversations/{id}/messages` | New messages in conversation | `/topic/conversations/conv123/messages` |
| `/topic/conversations/{id}/updates` | Message updates (edit/delete) | `/topic/conversations/conv123/updates` |
| `/topic/conversations/{id}/typing` | Typing indicators | `/topic/conversations/conv123/typing` |
| `/user/queue/notifications` | Personal notifications | `/user/queue/notifications` |

### Send Destinations

| Destination | Purpose | Payload |
|-------------|---------|---------|
| `/app/conversations/{id}/typing` | Send typing indicator | `{userId, isTyping}` |
| `/app/users/status` | Update online status | `{userId, isOnline}` |

## Authentication

The messaging service validates JWT tokens. You can:

### Option 1: Send token in WebSocket headers
```javascript
const headers = {
  'Authorization': `Bearer ${token}`
};
stompClient.connect(headers, onConnect, onError);
```

### Option 2: Send token as query parameter
```javascript
const socket = new SockJS(`${wsUrl}/ws/messages?token=${token}`);
```

## Testing

### Using the Test HTML Page
```bash
# Open in browser
open messaging-service/postman/websocket-test.html

# Or
firefox messaging-service/postman/websocket-test.html
```

### Using JavaScript Console
```javascript
// In browser console
const socket = new SockJS('http://localhost:8087/ws/messages');
const client = Stomp.over(socket);

client.connect({}, (frame) => {
  console.log('Connected:', frame);
  
  client.subscribe('/topic/conversations/test/messages', (msg) => {
    console.log('Message:', JSON.parse(msg.body));
  });
});
```

## Common Issues

### CORS Errors
**Solution**: Ensure messaging service `allowed-origins` includes your frontend URL:
```yaml
messaging:
  websocket:
    allowed-origins: http://localhost:3000,http://localhost:5173
```

### Connection Refused
**Solution**: Ensure messaging service is running:
```bash
# Check if service is up
curl http://localhost:8087/actuator/health

# Check logs
docker logs messaging-service
```

### Authentication Failures
**Solution**: Verify JWT token is valid:
```bash
# Test HTTP API first
curl -H "Authorization: Bearer YOUR_TOKEN" \
  http://localhost:8080/api/v1/conversations
```

### SockJS Errors
**Solution**: Check browser console and messaging service logs:
```bash
# View messaging service logs
docker logs -f messaging-service
```

## Load Balancing (Production)

### Nginx Configuration
```nginx
upstream messaging_ws {
    ip_hash;  # Sticky sessions required for WebSocket
    server messaging-service-1:8087;
    server messaging-service-2:8087;
}

server {
    listen 443 ssl;
    server_name ws.yourdomain.com;

    location /ws/ {
        proxy_pass http://messaging_ws;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # Timeouts
        proxy_connect_timeout 7d;
        proxy_send_timeout 7d;
        proxy_read_timeout 7d;
    }
}
```

## Kubernetes Deployment

### Service Definition
```yaml
apiVersion: v1
kind: Service
metadata:
  name: messaging-service
spec:
  type: LoadBalancer
  sessionAffinity: ClientIP  # Sticky sessions
  ports:
    - name: http
      port: 8087
      targetPort: 8087
  selector:
    app: messaging-service
```

### Ingress for WebSocket
```yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: websocket-ingress
  annotations:
    nginx.ingress.kubernetes.io/websocket-services: messaging-service
    nginx.ingress.kubernetes.io/proxy-read-timeout: "3600"
    nginx.ingress.kubernetes.io/proxy-send-timeout: "3600"
spec:
  rules:
    - host: ws.yourdomain.com
      http:
        paths:
          - path: /ws
            pathType: Prefix
            backend:
              service:
                name: messaging-service
                port:
                  number: 8087
```

## Monitoring

### Health Check
```bash
curl http://localhost:8087/actuator/health
```

### Check WebSocket Connections
```bash
# View active connections in logs
docker logs messaging-service | grep "WebSocket"
```

### Metrics
Access Prometheus metrics:
```bash
curl http://localhost:8087/actuator/prometheus | grep websocket
```

## Summary

- ✅ **HTTP APIs**: Go through gateway at `http://localhost:8080`
- ✅ **WebSocket**: Connect directly to `http://localhost:8087/ws/messages`
- ✅ **Authentication**: Same JWT token for both
- ✅ **CORS**: Configured on messaging service
- ✅ **Production**: Use nginx or ingress for routing

For detailed explanation, see: `WEBSOCKET_GATEWAY_ANALYSIS.md`

