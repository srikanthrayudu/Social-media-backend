# Webhook Communication Between User-Service and Feed-Service

## 📋 Overview

This document describes the webhook-based communication system between `user-service` and `feed-service`. Webhooks enable **event-driven, asynchronous communication** where user-service notifies feed-service about important user events without waiting for responses.

**Implementation Date**: November 25, 2025  
**Status**: ✅ Complete

---

## 🏗️ Architecture

### Communication Flow

```
┌─────────────────────────────────────────────────────────────────┐
│                     User Service                                 │
│                                                                  │
│  User updates preferences                                        │
│         ↓                                                        │
│  PreferencesService.update()                                     │
│         ↓                                                        │
│  Create WebhookEvent                                             │
│         ↓                                                        │
│  WebhookService.sendToFeedService() [@Async]                    │
│         ↓                                                        │
│  HTTP POST with signature                                        │
└─────────────────────────┬────────────────────────────────────────┘
                          │
                          │ Webhook Request
                          │ Headers:
                          │   X-Webhook-Event: user.category_weights.updated
                          │   X-Webhook-Source: user-service
                          │   X-Webhook-ID: uuid
                          │   X-Webhook-Timestamp: ISO-8601
                          │   X-Webhook-Signature: HMAC-SHA256
                          │
                          ↓
┌─────────────────────────────────────────────────────────────────┐
│                     Feed Service                                 │
│                                                                  │
│  WebhookReceiverController.handleCategoryWeightsUpdate()        │
│         ↓                                                        │
│  Validate webhook signature (HMAC-SHA256)                       │
│         ↓                                                        │
│  Update CategoryWeightsStore                                     │
│         ↓                                                        │
│  Return success response                                         │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🔑 Key Components

### User Service Components

#### 1. **WebhookEvent.java**
- Represents a webhook event with ID, type, timestamp, and payload
- Automatically generates unique event ID and timestamp
- Immutable event data structure

#### 2. **WebhookEventType.java**
- Enum defining supported webhook event types:
  - `CATEGORY_WEIGHTS_UPDATED` - User's category preferences changed
  - `USER_PREFERENCES_UPDATED` - General preference updates
  - `USER_PROFILE_UPDATED` - Profile information changed
  - `USER_SETTINGS_UPDATED` - Settings modified
  - `USER_DELETED` - User account deleted

#### 3. **WebhookService.java**
- Sends webhook events asynchronously to feed-service
- Features:
  - **Async execution** using dedicated thread pool (`webhookExecutor`)
  - **Retry mechanism** with exponential backoff (3 attempts: 1s, 2s, 4s)
  - **HMAC-SHA256 signature** generation for security
  - **Dynamic URL routing** based on event type
  - **Graceful error handling** with detailed logging

#### 4. **WebhookAsyncConfig.java**
- Configures async thread pool for webhook delivery
- Pool settings:
  - Core pool size: 2
  - Max pool size: 5
  - Queue capacity: 100
  - Thread prefix: "webhook-"

#### 5. **PreferencesService.java** (Updated)
- Triggers webhooks when user preferences change
- Uses new `WebhookService` instead of direct RestTemplate calls

### Feed Service Components

#### 1. **WebhookReceiverController.java**
- REST controller receiving webhook events
- Endpoints:
  - `POST /webhooks/users/{userId}/categories` - Category weights update
  - `POST /webhooks/users/{userId}/profile` - Profile update
  - `POST /webhooks/users/{userId}/deleted` - User deletion
- Validates webhook signatures before processing

#### 2. **WebhookSignatureValidator.java**
- Validates HMAC-SHA256 signatures from incoming webhooks
- Prevents unauthorized webhook calls
- Can be disabled for development (`webhook.validation.enabled=false`)

#### 3. **CategoryWeightsStore.java** (Updated)
- Added `remove(Long userId)` method for user deletion handling
- In-memory cache of user category weights

---

## 🔒 Security

### HMAC-SHA256 Signature Verification

**Algorithm:**
```
payload = eventId + "." + timestamp + "." + eventType
signature = Base64(HMAC-SHA256(payload, webhook.secret))
```

**Headers:**
```http
X-Webhook-Signature: <Base64-encoded-HMAC>
X-Webhook-ID: <UUID>
X-Webhook-Timestamp: <ISO-8601>
X-Webhook-Event: <event-type>
```

**Validation:**
- Feed-service regenerates signature using same algorithm
- Compares with received signature
- Rejects request if signatures don't match

**Configuration:**
```properties
# Both services MUST use the same secret
webhook.secret=production-webhook-secret-2025
```

---

## 📡 Webhook Events

### 1. Category Weights Updated

**Event Type:** `user.category_weights.updated`

**Triggered When:** User's category preferences are modified

**Endpoint:** `POST /webhooks/users/{userId}/categories`

**Payload:**
```json
{
  "eventId": "550e8400-e29b-41d4-a716-446655440000",
  "eventType": "user.category_weights.updated",
  "timestamp": "2025-11-25T03:15:30.123Z",
  "categoryWeights": {
    "Tech": 0.8,
    "Music": 0.6,
    "Sports": 0.4
  },
  "replace": true
}
```

**Feed Service Action:**
- Updates in-memory category weights store
- If `replace=true`: Replaces all weights
- If `replace=false`: Merges with existing weights

### 2. User Profile Updated

**Event Type:** `user.profile.updated`

**Endpoint:** `POST /webhooks/users/{userId}/profile`

**Purpose:** Notify feed-service of profile changes (future use)

### 3. User Deleted

**Event Type:** `user.deleted`

**Endpoint:** `POST /webhooks/users/{userId}/deleted`

**Feed Service Action:**
- Removes user's category weights from cache
- Can be extended to clean up other user data

---

## ⚙️ Configuration

### User Service (`application.properties`)

```properties
# Feed Service URL for webhook delivery
feed.service.url=${FEED_SERVICE_URL:http://localhost:8083}

# Webhook security secret (MUST match feed-service)
webhook.secret=${WEBHOOK_SECRET:change-this-secret-in-production}

# Enable/disable webhook sending
webhook.enabled=${WEBHOOK_ENABLED:true}
```

### Feed Service (`application.properties`)

```properties
# Webhook security secret (MUST match user-service)
webhook.secret=${WEBHOOK_SECRET:change-this-secret-in-production}

# Enable/disable signature validation
webhook.validation.enabled=${WEBHOOK_VALIDATION_ENABLED:true}
```

### Docker Compose

```yaml
user-service:
  environment:
    - FEED_SERVICE_URL=http://feed-service:8083
    - WEBHOOK_SECRET=production-webhook-secret-2025
    - WEBHOOK_ENABLED=true

feed-service:
  environment:
    - WEBHOOK_SECRET=production-webhook-secret-2025
    - WEBHOOK_VALIDATION_ENABLED=true
```

---

## 🔄 Retry Logic

### Exponential Backoff Strategy

| Attempt | Delay | Total Time |
|---------|-------|------------|
| 1       | 0s    | 0s         |
| 2       | 1s    | 1s         |
| 3       | 2s    | 3s         |
| 4       | 4s    | 7s         |

**After 3 failed attempts:**
- Error logged with full context
- No further retries
- Original transaction continues successfully (webhook failure doesn't block user operations)

---

## 🧪 Testing

### Manual Testing

#### 1. Update User Category Weights

```bash
# Update user preferences (triggers webhook)
curl -X PUT http://localhost:8081/users/1/preferences \
  -H "Content-Type: application/json" \
  -d '{
    "categoryWeights": {
      "Tech": 0.9,
      "Music": 0.7
    }
  }'
```

**Expected Logs:**

**User Service:**
```
Webhook queued for user 1 category weights update
Webhook delivered successfully: event=user.category_weights.updated, url=http://feed-service:8083/webhooks/users/1/categories, attempt=1
```

**Feed Service:**
```
Webhook processed: event=user.category_weights.updated, source=user-service, userId=1, replace=true, weights=2
Feed Service: replaced category weights for user 1 with 2 entries
```

#### 2. Verify Signature Validation

```bash
# Send webhook with invalid signature (should be rejected)
curl -X POST http://localhost:8083/webhooks/users/1/categories \
  -H "Content-Type: application/json" \
  -H "X-Webhook-Event: user.category_weights.updated" \
  -H "X-Webhook-Source: user-service" \
  -H "X-Webhook-ID: test-id" \
  -H "X-Webhook-Timestamp: 2025-11-25T00:00:00Z" \
  -H "X-Webhook-Signature: invalid-signature" \
  -d '{
    "categoryWeights": {"Tech": 0.5},
    "replace": true
  }'
```

**Expected Response:**
```json
{
  "success": false,
  "message": "Invalid webhook signature"
}
```

**Status Code:** 401 Unauthorized

#### 3. Test Retry Mechanism

```bash
# Stop feed-service to simulate failure
docker-compose stop feed-service

# Update user preferences
curl -X PUT http://localhost:8081/users/1/preferences \
  -H "Content-Type: application/json" \
  -d '{"categoryWeights": {"Tech": 0.8}}'

# Check user-service logs for retry attempts
docker-compose logs user-service | grep -i webhook
```

**Expected Logs:**
```
Webhook delivery failed: ... attempt=1
Retrying webhook in 1000ms: ... attempt=2/3
Webhook delivery failed: ... attempt=2
Retrying webhook in 2000ms: ... attempt=3/3
Webhook delivery failed: ... attempt=3
Webhook delivery failed after 3 attempts: ...
```

---

## 📊 Monitoring

### Webhook Metrics to Monitor

1. **Delivery Success Rate**
   - Track successful vs failed webhook deliveries
   - Alert if success rate < 95%

2. **Delivery Latency**
   - Monitor time from event creation to successful delivery
   - Alert if p95 latency > 5 seconds

3. **Retry Rate**
   - Track how often retries are needed
   - High retry rate indicates feed-service reliability issues

4. **Signature Validation Failures**
   - Monitor rejected webhooks
   - May indicate security issues or configuration mismatch

### Log Patterns

**Successful Delivery:**
```
INFO  WebhookService - Webhook delivered successfully: event=user.category_weights.updated, url=http://feed-service:8083/webhooks/users/123/categories, attempt=1
INFO  WebhookReceiverController - Webhook processed: event=user.category_weights.updated, source=user-service, userId=123, replace=true, weights=5
```

**Failed Delivery:**
```
ERROR WebhookService - Webhook delivery failed: event=user.category_weights.updated, url=http://feed-service:8083/webhooks/users/123/categories, attempt=1, error=Connection refused
ERROR WebhookService - Webhook delivery failed after 3 attempts: event=user.category_weights.updated, url=http://feed-service:8083/webhooks/users/123/categories
```

**Invalid Signature:**
```
WARN  WebhookSignatureValidator - Invalid webhook signature: eventId=abc-123, eventType=user.category_weights.updated
WARN  WebhookReceiverController - Webhook signature validation failed: eventId=abc-123, source=user-service
```

---

## 🚀 Usage Example

### Updating User Preferences

```java
// In user-service PreferencesService
public PreferencesResponse updateCategoryWeights(Long userId, Map<String, Double> weights) {
    // 1. Update database
    UserPreferences prefs = updateDatabase(userId, weights);
    
    // 2. Trigger webhook (async, non-blocking)
    notifyFeedService(userId, weights);
    
    // 3. Return immediately
    return toResponse(userId, prefs);
}

private void notifyFeedService(Long userId, Map<String, Double> categoryWeights) {
    Map<String, Object> payload = new HashMap<>();
    payload.put("categoryWeights", categoryWeights);
    payload.put("replace", true);
    
    WebhookEvent event = new WebhookEvent(
        WebhookEventType.CATEGORY_WEIGHTS_UPDATED.getValue(),
        userId,
        payload
    );
    
    webhookService.sendToFeedService(event); // Async
}
```

### Receiving Webhook

```java
// In feed-service WebhookReceiverController
@PostMapping("/webhooks/users/{userId}/categories")
public ResponseEntity<WebhookResponse> handleCategoryWeightsUpdate(
        @PathVariable Long userId,
        @RequestBody CategoryWeightsWebhookPayload payload,
        @RequestHeader("X-Webhook-Signature") String signature,
        @RequestHeader("X-Webhook-ID") String eventId,
        @RequestHeader("X-Webhook-Timestamp") String timestamp,
        @RequestHeader("X-Webhook-Event") String eventType) {
    
    // 1. Validate signature
    if (!signatureValidator.validateSignature(signature, eventId, timestamp, eventType)) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(new WebhookResponse(false, "Invalid signature"));
    }
    
    // 2. Update cache
    categoryWeightsStore.replace(userId, payload.categoryWeights);
    
    // 3. Return success
    return ResponseEntity.ok(new WebhookResponse(true, "Updated"));
}
```

---

## 🔧 Troubleshooting

### Issue: Webhooks Not Being Sent

**Check:**
```bash
# Verify webhook.enabled is true
docker-compose exec user-service env | grep WEBHOOK_ENABLED

# Check logs for webhook queuing
docker-compose logs user-service | grep "Webhook queued"
```

**Solution:**
- Ensure `webhook.enabled=true` in configuration
- Verify async executor is configured

### Issue: Signature Validation Failing

**Check:**
```bash
# Verify both services have same secret
docker-compose exec user-service env | grep WEBHOOK_SECRET
docker-compose exec feed-service env | grep WEBHOOK_SECRET
```

**Solution:**
- Ensure both services use identical `webhook.secret` value
- For development, disable validation: `webhook.validation.enabled=false`

### Issue: High Retry Rate

**Check:**
```bash
# Monitor feed-service health
curl http://localhost:8083/actuator/health

# Check network connectivity
docker-compose exec user-service ping -c 3 feed-service
```

**Solution:**
- Ensure feed-service is running and healthy
- Check network configuration in docker-compose
- Verify feed-service URL is correct

---

## 📈 Benefits of Webhook Architecture

### vs. Synchronous REST Calls

| Aspect | Webhooks | Sync REST |
|--------|----------|-----------|
| **Blocking** | ❌ No (async) | ✅ Yes |
| **User Experience** | ⚡ Fast response | 🐌 Slower |
| **Reliability** | 🔁 Retries | ❌ Single attempt |
| **Decoupling** | ✅ Loose coupling | ❌ Tight coupling |
| **Failure Impact** | ✅ Isolated | ❌ Cascading |
| **Scalability** | ✅ High | ⚠️ Limited |

### vs. Message Queue (Kafka/RabbitMQ)

| Aspect | Webhooks | Message Queue |
|--------|----------|---------------|
| **Complexity** | ✅ Simple | ⚠️ Complex |
| **Infrastructure** | ✅ None | ❌ Requires broker |
| **Ordering** | ❌ Not guaranteed | ✅ Guaranteed |
| **Persistence** | ❌ No | ✅ Yes |
| **Best For** | Simple notifications | Complex workflows |

---

## 🔮 Future Enhancements

### 1. Webhook Persistence
- Store webhook delivery attempts in database
- Enable replay of failed webhooks
- Historical audit trail

### 2. Webhook Subscriptions
- Dynamic subscription management
- Multiple webhook endpoints per event
- Subscriber configuration UI

### 3. Advanced Retry Strategies
- Configurable retry policies per event type
- Dead letter queue for permanently failed webhooks
- Manual retry triggering

### 4. Enhanced Security
- Webhook IP whitelisting
- OAuth 2.0 authentication
- Request rate limiting

### 5. Observability
- Metrics export (Prometheus)
- Distributed tracing (Zipkin/Jaeger)
- Real-time webhook dashboard

---

## 📚 Related Documentation

- [MICROSERVICES_COMMUNICATION_IMPROVEMENTS.md](../MICROSERVICES_COMMUNICATION_IMPROVEMENTS.md) - Overall communication patterns
- [ARCHITECTURE.md](../ARCHITECTURE.md) - System architecture overview
- [API_REFERENCE.md](../API_REFERENCE.md) - API endpoints documentation

---

## ✅ Implementation Checklist

- [x] WebhookEvent domain model
- [x] WebhookEventType enum
- [x] WebhookService with async execution
- [x] HMAC-SHA256 signature generation
- [x] Exponential backoff retry logic
- [x] WebhookReceiverController in feed-service
- [x] WebhookSignatureValidator
- [x] Configuration properties
- [x] Docker compose environment variables
- [x] CategoryWeightsStore.remove() method
- [x] PreferencesService integration
- [x] Comprehensive documentation

---

**Last Updated:** November 25, 2025  
**Status:** ✅ Production Ready

