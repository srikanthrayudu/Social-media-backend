# 🚀 Messaging Service - Quick Start Guide

## ✅ Implementation Status

The messaging-service has been **successfully refactored** to use **Domain-Driven Design (DDD)** architecture **WITHOUT Lombok**.

## 📋 Prerequisites

Before running the service, ensure you have:

1. ✅ **Java 25** or higher installed
2. ✅ **MongoDB** running on `localhost:27017`
3. ✅ **Redis** running on `localhost:6379`
4. ✅ **Eureka Server** running on `localhost:8761`

## 🔨 Build the Service

### Option 1: Using the build script (Recommended)
```cmd
cd messaging-service
build.bat
```

### Option 2: Using Maven directly
```cmd
cd messaging-service
.\mvnw.cmd clean compile
```

## 🚀 Run the Service

### Start the service
```cmd
.\mvnw.cmd spring-boot:run
```

The service will start on **port 8087**.

### 🌐 Access via API Gateway (Recommended)

For production use, access the service through the API Gateway on **port 8080**:

```cmd
# Via Gateway (Load Balanced)
curl http://localhost:8080/api/conversations

# Direct Access (For Testing)
curl http://localhost:8087/api/conversations
```

**📖 See [GATEWAY_INTEGRATION.md](GATEWAY_INTEGRATION.md) for complete gateway setup and testing.**

### Verify it's running
```cmd
# Via Gateway
curl http://localhost:8080/api/health

# Direct Access
curl http://localhost:8087/api/health
```

Expected response:
```json
{
  "status": "UP",
  "service": "messaging-service",
  "timestamp": "2025-11-02T..."
}
```

## 📝 Test the API

### 1. Create a One-to-One Conversation
```cmd
curl -X POST http://localhost:8087/api/conversations ^
  -H "Content-Type: application/json" ^
  -H "X-User-Id: user1" ^
  -d "{\"type\":\"ONE_TO_ONE\",\"participantIds\":[\"user2\"]}"
```

### 2. Create a Group Conversation
```cmd
curl -X POST http://localhost:8087/api/conversations ^
  -H "Content-Type: application/json" ^
  -H "X-User-Id: user1" ^
  -d "{\"type\":\"GROUP\",\"participantIds\":[\"user2\",\"user3\"],\"name\":\"Team Chat\"}"
```

### 3. Send a Message
```cmd
curl -X POST http://localhost:8087/api/conversations/{conversationId}/messages ^
  -H "Content-Type: application/json" ^
  -H "X-User-Id: user1" ^
  -d "{\"content\":\"Hello, World!\",\"type\":\"TEXT\",\"encrypted\":false}"
```

### 4. Get Messages
```cmd
curl -X GET "http://localhost:8087/api/conversations/{conversationId}/messages?page=0&size=50" ^
  -H "X-User-Id: user1"
```

### 5. Add a Reaction
```cmd
curl -X POST "http://localhost:8087/api/conversations/{conversationId}/messages/{messageId}/react?emoji=👍" ^
  -H "X-User-Id: user2"
```

## 🔌 Test WebSocket

### Using the HTML Test Client
1. Open `postman/websocket-test.html` in a browser
2. Enter User ID and Conversation ID
3. Click "Connect"
4. Test typing indicators and real-time messages

### Using JavaScript
```javascript
const socket = new SockJS('http://localhost:8087/ws/messages');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    console.log('Connected: ' + frame);
    
    // Subscribe to messages
    stompClient.subscribe('/topic/conversations/conv123/messages', function(message) {
        const msg = JSON.parse(message.body);
        console.log('New message:', msg);
    });
    
    // Send typing indicator
    stompClient.send('/app/conversations/conv123/typing', {}, 
        JSON.stringify({ userId: 'user1', isTyping: true }));
});
```

## 📦 Import Postman Collection

1. Open Postman
2. Click **Import**
3. Select `postman/messaging-service.postman_collection.json`
4. Update the `X-User-Id` header in requests
5. Test all endpoints

## 🐳 Docker Support

### Build Docker Image
```cmd
docker build -t messaging-service:latest .
```

### Run with Docker
```cmd
docker run -p 8087:8087 ^
  -e SPRING_DATA_MONGODB_URI=mongodb://host.docker.internal:27017/messaging ^
  -e SPRING_REDIS_HOST=host.docker.internal ^
  -e EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://host.docker.internal:8761/eureka/ ^
  messaging-service:latest
```

## 🧪 Run Tests

```cmd
.\mvnw.cmd test
```

## 📦 Build JAR

```cmd
.\mvnw.cmd clean package
```

The JAR will be created in `target/messaging-service-0.0.1-SNAPSHOT.jar`

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────────┐
│                   PRESENTATION LAYER                     │
│  ┌────────────────┐        ┌─────────────────────┐     │
│  │  REST API      │        │  WebSocket API      │     │
│  │  Controllers   │        │  (STOMP)            │     │
│  └────────────────┘        └─────────────────────┘     │
└─────────────────────────────────────────────────────────┘
                           ▼
┌─────────────────────────────────────────────────────────┐
│                   APPLICATION LAYER                      │
│  ┌─────────────────────────────────────────────────┐   │
│  │  Use Cases / Application Services                │   │
│  │  - ConversationApplicationService                │   │
│  │  - MessageApplicationService                     │   │
│  └─────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────┘
                           ▼
┌─────────────────────────────────────────────────────────┐
│                     DOMAIN LAYER                         │
│  ┌──────────────────┐     ┌─────────────────────┐      │
│  │  Conversation    │     │  Message            │      │
│  │  (Aggregate)     │◄────│  (Entity)           │      │
│  └──────────────────┘     └─────────────────────┘      │
│  Value Objects: ParticipantId, MessageContent, etc.     │
│  Domain Services: ConversationDomainService             │
└─────────────────────────────────────────────────────────┘
                           ▼
┌─────────────────────────────────────────────────────────┐
│                 INFRASTRUCTURE LAYER                     │
│  ┌────────────────┐        ┌─────────────────────┐     │
│  │  MongoDB       │        │  WebSocket          │     │
│  │  Repositories  │        │  Notifications      │     │
│  └────────────────┘        └─────────────────────┘     │
└─────────────────────────────────────────────────────────┘
```

## 🎯 Key Features

✅ One-to-one and group conversations  
✅ Real-time messaging via WebSocket  
✅ Message read receipts  
✅ Emoji reactions  
✅ Typing indicators  
✅ Message replies  
✅ Pagination support  
✅ Participant management  
✅ Service discovery (Eureka)  

## 📚 Documentation

- **DDD_ARCHITECTURE.md** - Detailed DDD architecture guide
- **README.md** - Full service documentation
- **IMPLEMENTATION_COMPLETE.md** - Implementation summary

## 🔧 Troubleshooting

### Port Already in Use
```cmd
netstat -ano | findstr :8087
taskkill /PID <process_id> /F
```

### MongoDB Connection Error
```cmd
# Check if MongoDB is running
mongosh --eval "db.runCommand({ ping: 1 })"

# Set MongoDB URI if needed
set SPRING_DATA_MONGODB_URI=mongodb://localhost:27017/messaging
```

### Redis Connection Error
```cmd
# Check if Redis is running
redis-cli ping
# Should return: PONG
```

### Eureka Registration Issues
Check that Eureka Server is running on `http://localhost:8761`

## 🎉 What's Different from Before?

### Before (Old Implementation)
- ❌ Used Lombok annotations
- ❌ Anemic domain models
- ❌ Business logic scattered across services
- ❌ No clear layer boundaries

### After (DDD Implementation)
- ✅ **NO Lombok** - Pure Java
- ✅ **Rich domain models** with business logic
- ✅ **Clear layer separation** (Domain, Application, Infrastructure, Presentation)
- ✅ **Aggregate patterns** with invariants
- ✅ **Value Objects** for type safety
- ✅ **Domain Services** for cross-aggregate operations
- ✅ **Factory methods** for object creation
- ✅ **Repository pattern** for persistence abstraction

## 💡 Tips

1. **Always start MongoDB and Redis** before running the service
2. **Use Postman collection** for easy API testing
3. **Check logs** in console for debugging
4. **Use WebSocket test HTML** for real-time features
5. **Read DDD_ARCHITECTURE.md** to understand the design decisions

## 🚀 Next Steps

1. ✅ Build the service: `build.bat`
2. ✅ Start dependencies (MongoDB, Redis, Eureka)
3. ✅ Run the service: `mvnw.cmd spring-boot:run`
4. ✅ Test with Postman
5. ✅ Integrate with other microservices

---

**Service**: messaging-service  
**Port**: 8087  
**Architecture**: Domain-Driven Design (DDD)  
**No Lombok**: ✅ Pure Java Implementation  
**Status**: ✅ Ready to Run  
**Last Updated**: November 2, 2025

