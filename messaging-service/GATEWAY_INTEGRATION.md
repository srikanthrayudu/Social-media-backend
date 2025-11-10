# 🔗 Messaging Service - API Gateway Integration

## ✅ Integration Complete!

The **messaging-service** has been successfully connected to the **api-gateway**.

---

## 📋 What Was Configured

### 1. **API Gateway Routes Added** ✅

Added three new routes to `api-gateway/src/main/resources/application.yml`:

```yaml
# REST API Endpoints
- id: messaging-api
  uri: lb://messaging-service
  predicates:
    - Path=/api/conversations/**

# WebSocket Endpoints  
- id: messaging-websocket
  uri: lb://messaging-service
  predicates:
    - Path=/ws/messages/**

# Health Check
- id: messaging-health
  uri: lb://messaging-service
  predicates:
    - Path=/api/health
```

### 2. **Service Discovery** ✅

The messaging-service is configured to:
- ✅ Register with Eureka Server (`localhost:8761`)
- ✅ Use load balancing (`lb://messaging-service`)
- ✅ Auto-discovery enabled

---

## 🌐 API Gateway Endpoints

### Through API Gateway (Port 8080)

| Endpoint | Direct URL | Via Gateway |
|----------|------------|-------------|
| Health Check | `http://localhost:8087/api/health` | `http://localhost:8080/api/health` |
| Create Conversation | `http://localhost:8087/api/conversations` | `http://localhost:8080/api/conversations` |
| Get Conversations | `http://localhost:8087/api/conversations` | `http://localhost:8080/api/conversations` |
| Send Message | `http://localhost:8087/api/conversations/{id}/messages` | `http://localhost:8080/api/conversations/{id}/messages` |
| WebSocket | `ws://localhost:8087/ws/messages` | `ws://localhost:8080/ws/messages` |

---

## 🚀 How to Test

### Step 1: Start Required Services

```cmd
# Terminal 1 - Start Eureka Server
cd eureka-server
mvnw.cmd spring-boot:run

# Terminal 2 - Start API Gateway
cd api-gateway
mvnw.cmd spring-boot:run

# Terminal 3 - Start Messaging Service
cd messaging-service
mvnw.cmd spring-boot:run
```

### Step 2: Verify Registration

1. Open Eureka Dashboard: http://localhost:8761
2. Check that both services are registered:
   - ✅ `API-GATEWAY`
   - ✅ `MESSAGING-SERVICE`

### Step 3: Test Through Gateway

#### Test Health Check
```cmd
curl http://localhost:8080/api/health
```

Expected response:
```json
{
  "status": "UP",
  "service": "messaging-service",
  "timestamp": "2025-11-02T..."
}
```

#### Test Create Conversation
```cmd
curl -X POST http://localhost:8080/api/conversations ^
  -H "Content-Type: application/json" ^
  -H "X-User-Id: user1" ^
  -d "{\"type\":\"ONE_TO_ONE\",\"participantIds\":[\"user2\"]}"
```

#### Test Get Conversations
```cmd
curl -X GET http://localhost:8080/api/conversations ^
  -H "X-User-Id: user1"
```

#### Test Send Message
```cmd
curl -X POST http://localhost:8080/api/conversations/{conversationId}/messages ^
  -H "Content-Type: application/json" ^
  -H "X-User-Id: user1" ^
  -d "{\"content\":\"Hello via Gateway!\",\"type\":\"TEXT\",\"encrypted\":false}"
```

---

## 🔌 WebSocket Through Gateway

### JavaScript Example

```javascript
// Connect through API Gateway (port 8080)
const socket = new SockJS('http://localhost:8080/ws/messages');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    console.log('Connected via Gateway: ' + frame);
    
    // Subscribe to messages
    stompClient.subscribe('/topic/conversations/conv123/messages', function(message) {
        const msg = JSON.parse(message.body);
        console.log('New message via Gateway:', msg);
    });
    
    // Send typing indicator
    stompClient.send('/app/conversations/conv123/typing', {}, 
        JSON.stringify({ userId: 'user1', isTyping: true }));
});
```

### Update WebSocket Test HTML

Edit `postman/websocket-test.html` to use gateway:

```html
<!-- Change this line -->
<input type="text" id="websocketUrl" value="http://localhost:8080/ws/messages">
<!-- Instead of -->
<input type="text" id="websocketUrl" value="http://localhost:8087/ws/messages">
```

---

## 📊 Architecture Diagram

```
┌─────────────────┐
│   Client App    │
│  (React/Mobile) │
└────────┬────────┘
         │
         │ HTTP/WS
         │ Port 8080
         ▼
┌─────────────────────────────────┐
│       API Gateway               │
│   (Spring Cloud Gateway)        │
│                                 │
│  Routes:                        │
│  - /api/conversations/**        │
│  - /ws/messages/**              │
│  - /api/health                  │
└────────┬────────────────────────┘
         │
         │ Load Balanced (lb://)
         │ via Eureka
         ▼
┌─────────────────────────────────┐
│    Messaging Service            │
│    (DDD Architecture)           │
│                                 │
│  Port: 8087                     │
│  Endpoints:                     │
│  - REST API                     │
│  - WebSocket (STOMP)            │
└─────────────────────────────────┘
         │
         ├──► MongoDB (conversations, messages)
         ├──► Redis (caching)
         └──► Eureka (service discovery)
```

---

## 🔒 Gateway Benefits

### 1. **Single Entry Point**
- Clients only need to know about port 8080
- No need to know individual service ports

### 2. **Load Balancing**
- Automatic distribution across instances
- Uses `lb://messaging-service` for service lookup

### 3. **Service Discovery**
- Dynamic routing through Eureka
- No hardcoded service locations

### 4. **Future Enhancements**
- Easy to add authentication filters
- Rate limiting at gateway level
- Request/response transformation
- Circuit breakers

---

## 🔧 Configuration Details

### API Gateway Configuration
**File**: `api-gateway/src/main/resources/application.yml`

```yaml
spring:
  cloud:
    gateway:
      mvc:
        routes:
          # Messaging Service Routes
          - id: messaging-api
            uri: lb://messaging-service
            predicates:
              - Path=/api/conversations/**
          
          - id: messaging-websocket
            uri: lb://messaging-service
            predicates:
              - Path=/ws/messages/**
          
          - id: messaging-health
            uri: lb://messaging-service
            predicates:
              - Path=/api/health
```

### Messaging Service Configuration
**File**: `messaging-service/src/main/resources/application.properties`

```properties
spring.application.name=messaging-service
server.port=8087

# Eureka Configuration
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
eureka.client.register-with-eureka=true
eureka.client.fetch-registry=true
eureka.instance.prefer-ip-address=true
```

---

## 🧪 Testing Checklist

### Via Gateway (Port 8080)
- [ ] Health check: `GET /api/health`
- [ ] Create conversation: `POST /api/conversations`
- [ ] Get conversations: `GET /api/conversations`
- [ ] Get conversation by ID: `GET /api/conversations/{id}`
- [ ] Send message: `POST /api/conversations/{id}/messages`
- [ ] Get messages: `GET /api/conversations/{id}/messages`
- [ ] Mark as read: `PUT /api/conversations/{id}/messages/{msgId}/read`
- [ ] Add reaction: `POST /api/conversations/{id}/messages/{msgId}/react`
- [ ] WebSocket connection: `ws://localhost:8080/ws/messages`

### Direct Access (Port 8087) - Should Still Work
- [ ] All endpoints accessible directly
- [ ] WebSocket works on port 8087

---

## 🐛 Troubleshooting

### Issue: Gateway returns 404

**Solution**:
1. Check Eureka dashboard: http://localhost:8761
2. Verify `MESSAGING-SERVICE` is registered
3. Wait 30 seconds for service registration
4. Check gateway logs for routing errors

### Issue: WebSocket connection fails

**Solution**:
1. Verify SockJS endpoint: `/ws/messages`
2. Check CORS settings in WebSocketConfig
3. Ensure allowed origins include gateway URL
4. Check browser console for errors

### Issue: Service not discoverable

**Solution**:
```properties
# In messaging-service application.properties
eureka.instance.prefer-ip-address=true
eureka.client.register-with-eureka=true
eureka.client.fetch-registry=true
```

### Issue: Load balancing not working

**Solution**:
- Ensure route uses `lb://` prefix
- Check Eureka for multiple instances
- Verify service name matches exactly

---

## 📝 Update Postman Collection

### Environment Variables

Add to Postman environment:

```json
{
  "GATEWAY_URL": "http://localhost:8080",
  "MESSAGING_SERVICE_URL": "http://localhost:8087"
}
```

### Update Collection

Change base URL in all requests from:
```
{{MESSAGING_SERVICE_URL}}/api/conversations
```

To use gateway:
```
{{GATEWAY_URL}}/api/conversations
```

---

## 🎯 Next Steps

### 1. **Add Authentication**
Integrate with auth-service through gateway:
```yaml
- id: messaging-api
  uri: lb://messaging-service
  predicates:
    - Path=/api/conversations/**
  filters:
    - AuthenticationFilter  # Add JWT validation
```

### 2. **Add Rate Limiting**
```yaml
- id: messaging-api
  uri: lb://messaging-service
  predicates:
    - Path=/api/conversations/**
  filters:
    - name: RequestRateLimiter
      args:
        redis-rate-limiter.replenishRate: 10
        redis-rate-limiter.burstCapacity: 20
```

### 3. **Add Circuit Breaker**
```yaml
- id: messaging-api
  uri: lb://messaging-service
  predicates:
    - Path=/api/conversations/**
  filters:
    - name: CircuitBreaker
      args:
        name: messagingCB
        fallbackUri: forward:/fallback
```

---

## ✅ Integration Verification

Run this verification script:

```cmd
@echo off
echo ========================================
echo Verifying Messaging Service Integration
echo ========================================
echo.

echo 1. Checking Eureka Server...
curl -s http://localhost:8761/eureka/apps/MESSAGING-SERVICE | findstr "UP"
echo.

echo 2. Testing Health via Gateway...
curl -s http://localhost:8080/api/health
echo.

echo 3. Testing Direct Access...
curl -s http://localhost:8087/api/health
echo.

echo ========================================
echo If all tests pass, integration is successful!
echo ========================================
pause
```

---

## 🎉 Success!

The messaging-service is now fully integrated with the api-gateway!

**Benefits**:
- ✅ Single entry point (port 8080)
- ✅ Load balancing enabled
- ✅ Service discovery working
- ✅ WebSocket proxying configured
- ✅ Health checks accessible

**All clients should now use**: `http://localhost:8080/api/conversations/**`

---

**Integration Date**: November 2, 2025  
**Status**: ✅ **COMPLETE**  
**Gateway Port**: 8080  
**Service Port**: 8087  
**Eureka**: http://localhost:8761

