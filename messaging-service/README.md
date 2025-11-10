# 💌 Messaging Service

Real-time direct messaging and group chat service for the social media platform.

## 🎯 Features

### Core Messaging
- ✅ One-to-one direct messages
- ✅ Group chats (up to 100 users)
- ✅ Message read receipts
- ✅ Typing indicators
- ✅ Message reactions (emojis)
- ✅ Message replies
- ✅ Message deletion
- ✅ Real-time WebSocket communication

### Conversation Management
- ✅ Create conversations (1-on-1 and group)
- ✅ List user conversations
- ✅ Add/remove participants (group chats)
- ✅ Delete conversations
- ✅ Last message preview

### Message Types
- 📝 Text messages
- 🖼️ Image messages
- 🎥 Video messages
- 🎵 Audio messages

## 🏗️ Architecture

### Technology Stack
- **Framework**: Spring Boot 3.5.7
- **Database**: MongoDB (messages & conversations)
- **Cache**: Redis (online status, typing indicators)
- **Real-time**: WebSocket (STOMP over SockJS)
- **Service Discovery**: Eureka Client

### Port
- **Service Port**: `8087`
- **WebSocket Endpoint**: `ws://localhost:8087/ws/messages`

## 📡 API Endpoints

### REST API

#### Conversations
```
POST   /api/conversations                            - Create conversation
GET    /api/conversations                            - Get user's conversations
GET    /api/conversations/{id}                       - Get conversation details
POST   /api/conversations/{id}/participants/{userId} - Add participant
DELETE /api/conversations/{id}/participants/{userId} - Remove participant
DELETE /api/conversations/{id}                       - Delete conversation
```

#### Messages
```
POST   /api/conversations/{id}/messages              - Send message
GET    /api/conversations/{id}/messages              - Get messages (paginated)
PUT    /api/conversations/{id}/messages/{msgId}/read - Mark as read
POST   /api/conversations/{id}/messages/{msgId}/react?emoji={emoji} - React to message
DELETE /api/conversations/{id}/messages/{msgId}/react - Remove reaction
DELETE /api/conversations/{id}/messages/{msgId}      - Delete message
```

### WebSocket API

#### Connect
```javascript
const socket = new SockJS('http://localhost:8087/ws/messages');
const stompClient = Stomp.over(socket);
```

#### Subscribe to Messages
```javascript
stompClient.subscribe('/topic/conversations/{conversationId}/messages', (message) => {
    const newMessage = JSON.parse(message.body);
    console.log('New message:', newMessage);
});
```

#### Subscribe to Updates (read receipts, reactions)
```javascript
stompClient.subscribe('/topic/conversations/{conversationId}/updates', (message) => {
    const updatedMessage = JSON.parse(message.body);
    console.log('Message updated:', updatedMessage);
});
```

#### Subscribe to Typing Indicators
```javascript
stompClient.subscribe('/topic/conversations/{conversationId}/typing', (message) => {
    const typingInfo = JSON.parse(message.body);
    console.log('User typing:', typingInfo.userId, typingInfo.isTyping);
});
```

#### Send Typing Indicator
```javascript
stompClient.send('/app/conversations/{conversationId}/typing', {}, 
    JSON.stringify({ userId: 'user123', isTyping: true }));
```

## 🚀 Quick Start

### Prerequisites
- Java 25+
- MongoDB running (default: `mongodb://localhost:27017`)
- Redis running (default: `localhost:6379`)
- Eureka Server running (default: `http://localhost:8761`)

### Run Locally
```bash
cd messaging-service
./mvnw spring-boot:run
```

### Run with Docker
```bash
docker build -t messaging-service .
docker run -p 8087:8087 \
  -e SPRING_DATA_MONGODB_URI=mongodb://host.docker.internal:27017/messaging \
  -e SPRING_REDIS_HOST=host.docker.internal \
  -e EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://host.docker.internal:8761/eureka/ \
  messaging-service
```

## 📝 Configuration

### Environment Variables

```properties
# MongoDB
SPRING_DATA_MONGODB_URI=mongodb://localhost:27017/messaging
SPRING_DATA_MONGODB_DATABASE=messaging

# Redis
SPRING_REDIS_HOST=localhost
SPRING_REDIS_PORT=6379
SPRING_REDIS_PASSWORD=

# Eureka
EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://localhost:8761/eureka/

# WebSocket
WEBSOCKET_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173

# Messaging Limits
messaging.max-message-length=5000
messaging.max-group-size=100
messaging.typing-indicator-timeout-seconds=5
```

## 📊 Data Models

### Conversation
```json
{
  "id": "conv123",
  "type": "ONE_TO_ONE | GROUP",
  "participantIds": ["user1", "user2"],
  "name": "Team Chat",
  "avatarUrl": "https://...",
  "creatorId": "user1",
  "lastMessage": { ... },
  "createdAt": "2025-01-01T00:00:00Z",
  "updatedAt": "2025-01-01T00:00:00Z"
}
```

### Message
```json
{
  "id": "msg123",
  "conversationId": "conv123",
  "senderId": "user1",
  "content": "Hello!",
  "type": "TEXT | IMAGE | VIDEO | AUDIO",
  "mediaUrl": null,
  "timestamp": "2025-01-01T00:00:00Z",
  "readBy": [
    { "userId": "user1", "readAt": "2025-01-01T00:00:00Z" }
  ],
  "reactions": [
    { "userId": "user2", "emoji": "👍", "timestamp": "2025-01-01T00:00:01Z" }
  ],
  "isEncrypted": false,
  "replyToMessageId": null,
  "isDeleted": false
}
```

## 🧪 Testing

### Create a One-to-One Conversation
```bash
curl -X POST http://localhost:8087/api/conversations \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user1" \
  -d '{
    "type": "ONE_TO_ONE",
    "participantIds": ["user2"]
  }'
```

### Send a Message
```bash
curl -X POST http://localhost:8087/api/conversations/conv123/messages \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user1" \
  -d '{
    "content": "Hello, how are you?",
    "type": "TEXT",
    "isEncrypted": false
  }'
```

### Get Messages
```bash
curl -X GET "http://localhost:8087/api/conversations/conv123/messages?page=0&size=50" \
  -H "X-User-Id: user1"
```

### React to Message
```bash
curl -X POST "http://localhost:8087/api/conversations/conv123/messages/msg123/react?emoji=👍" \
  -H "X-User-Id: user2"
```

## 🔐 Security Notes

- **Authentication**: Currently uses `X-User-Id` header for simplicity. In production, integrate with JWT tokens from auth-service.
- **Authorization**: Users can only access conversations they're participants in.
- **CORS**: Configure `WEBSOCKET_ALLOWED_ORIGINS` appropriately for production.
- **Encryption**: End-to-end encryption support available via `isEncrypted` flag (client-side implementation required).

## 📈 Future Enhancements

- [ ] Voice and video calling
- [ ] Message search
- [ ] Message forwarding
- [ ] Voice notes
- [ ] File attachments
- [ ] Message pinning
- [ ] Conversation archiving
- [ ] Delivery receipts (sent/delivered/read)
- [ ] Message threading
- [ ] Presence indicators (online/offline/away)
- [ ] Push notifications integration

## 🐛 Troubleshooting

### MongoDB Connection Issues
```bash
# Check MongoDB is running
mongosh --eval "db.runCommand({ ping: 1 })"

# Set connection string
export SPRING_DATA_MONGODB_URI=mongodb://localhost:27017/messaging
```

### Redis Connection Issues
```bash
# Check Redis is running
redis-cli ping

# Should return: PONG
```

### WebSocket Connection Issues
- Verify allowed origins in configuration
- Check browser console for CORS errors
- Ensure SockJS fallback is enabled

## 📚 Related Services

- **auth-service** (8084): User authentication
- **user-service** (8081): User profiles
- **notification-service** (8088): Push notifications for new messages
- **api-gateway** (8080): API routing and load balancing

## 🤝 Contributing

Follow the project's microservices architecture guidelines and ensure all tests pass before submitting changes.

---

**Service**: messaging-service  
**Port**: 8087  
**Status**: ✅ Implemented  
**Version**: 1.0.0

