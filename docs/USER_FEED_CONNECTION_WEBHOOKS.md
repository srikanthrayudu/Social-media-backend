# User-Service ↔️ Feed-Service Connection & Webhook Implementation Guide

## 🔗 Current Connection Architecture

### Overview
User-service and feed-service communicate using a **hybrid approach**:
1. **Pull Model (REST API)**: Feed-service fetches user preferences when needed
2. **Push Model (HTTP Callback)**: User-service notifies feed-service when category weights change

---

## 📊 Current Architecture

```
┌────────────────────────────────────────────────────────────────┐
│                    CLIENT APPLICATION                          │
└───────────────────────────┬────────────────────────────────────┘
                            │
                            │ PUT /users/{id}/preferences/categories
                            ▼
┌────────────────────────────────────────────────────────────────┐
│                   USER-SERVICE (Port 8081)                     │
│  ┌──────────────────────────────────────────────────────────┐ │
│  │  PreferencesController                                    │ │
│  │  • Updates category weights in PostgreSQL                │ │
│  │  • Calls PreferencesService.updateCategoryWeights()      │ │
│  └─────────────────────┬────────────────────────────────────┘ │
│                        │                                        │
│                        ▼                                        │
│  ┌──────────────────────────────────────────────────────────┐ │
│  │  PreferencesService.notifyFeedService()                  │ │
│  │  • Makes HTTP POST to feed-service                       │ │
│  │  • Sends updated category weights                        │ │
│  │  • Uses RestTemplate (Spring)                            │ │
│  └─────────────────────┬────────────────────────────────────┘ │
└────────────────────────┼────────────────────────────────────────┘
                         │
                         │ POST /users/{userId}/categories
                         │ Body: {categoryWeights: {...}, replace: true}
                         │
                         ▼
┌────────────────────────────────────────────────────────────────┐
│                   FEED-SERVICE (Port 8083)                     │
│  ┌──────────────────────────────────────────────────────────┐ │
│  │  FeedController.upsertUserCategories()                   │ │
│  │  • Receives category weights update                      │ │
│  │  • Updates CategoryWeightsStore (in-memory cache)        │ │
│  │  • No database - uses cache for performance             │ │
│  └──────────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────────────┘

                  BIDIRECTIONAL COMMUNICATION

┌────────────────────────────────────────────────────────────────┐
│                   FEED-SERVICE (Port 8083)                     │
│  ┌──────────────────────────────────────────────────────────┐ │
│  │  UserServiceClient.fetchCategoryWeights()                │ │
│  │  • Makes HTTP GET to user-service                        │ │
│  │  • Pulls category weights on-demand                      │ │
│  │  • Uses WebClient (Spring)                               │ │
│  └─────────────────────┬────────────────────────────────────┘ │
└────────────────────────┼────────────────────────────────────────┘
                         │
                         │ GET /users/{id}/categories
                         │
                         ▼
┌────────────────────────────────────────────────────────────────┐
│                   USER-SERVICE (Port 8081)                     │
│  ┌──────────────────────────────────────────────────────────┐ │
│  │  PreferencesController.getCategoryWeights()              │ │
│  │  • Returns category weights from PostgreSQL              │ │
│  └──────────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Current Communication Patterns

### 1. **Pull Model (Feed → User)**

**When**: Feed-service needs user preferences during feed generation

**Implementation in Feed-Service:**
```java
// UserServiceClient.java
public Map<String, Double> fetchCategoryWeights(String userId) {
    CategoryWeightsResponse resp = webClient.get()
        .uri("/users/{id}/categories", userId)
        .accept(MediaType.APPLICATION_JSON)
        .retrieve()
        .bodyToMono(CategoryWeightsResponse.class)
        .blockOptional().orElse(null);
    
    return resp != null ? resp.categoryWeights : Collections.emptyMap();
}
```

**Endpoint in User-Service:**
```java
// PreferencesController.java
@GetMapping("/categories")
public Map<String, Double> getCategoryWeights(@PathVariable Long userId) {
    return preferencesService.getCategoryWeights(userId);
}
```

**Configuration:**
```properties
# feed-service/application.properties
feed.user.base.url=http://localhost:8081

# feed-service/application-docker.properties
feed.user.base.url=http://user-service:8081
```

---

### 2. **Push Model (User → Feed) - EXISTING WEBHOOK-LIKE BEHAVIOR**

**When**: User preferences are updated in user-service

**Implementation in User-Service:**
```java
// PreferencesService.java
@Transactional
public PreferencesResponse updateCategoryWeights(
    Long userId, 
    Map<String, Double> categoryWeights, 
    boolean replace
) {
    // 1. Update in PostgreSQL
    CategoryWeights weights = prefs.getCategoryWeights();
    if (replace) {
        weights.replaceAll(categoryWeights);
    } else {
        weights.updateWeight(category, weight);
    }
    UserPreferences saved = preferencesRepository.save(prefs);
    
    // 2. NOTIFY FEED-SERVICE (webhook-like push)
    notifyFeedService(userId, weights.getWeights());
    
    return toResponse(userId, saved);
}

private void notifyFeedService(Long userId, Map<String, Double> categoryWeights) {
    try {
        String baseUrl = System.getenv()
            .getOrDefault("FEED_BASE_URL", "http://localhost:8083");
        String url = baseUrl + "/users/" + userId + "/categories";
        
        Map<String, Object> body = new HashMap<>();
        body.put("categoryWeights", categoryWeights);
        body.put("replace", true);
        
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        restTemplate.postForEntity(url, entity, Void.class);
        
        log.info("Notified Feed Service for user {}", userId);
    } catch (Exception ex) {
        log.warn("Failed to notify Feed Service: {}", ex.getMessage());
    }
}
```

**Webhook Endpoint in Feed-Service:**
```java
// FeedController.java
@PostMapping("/users/{userId}/categories")
public ResponseEntity<Void> upsertUserCategories(
    @PathVariable("userId") Long userId,
    @RequestBody CategoryWeightsUpdateRequest req
) {
    boolean replace = req != null && req.replace != null ? req.replace : false;
    
    if (replace) {
        categoryWeightsStore.replace(userId, req.categoryWeights);
    } else {
        categoryWeightsStore.merge(userId, req.categoryWeights);
    }
    
    log.info("Feed Service updated categories for user {} (replace={})", 
             userId, replace);
    return ResponseEntity.accepted().build();
}
```

**Configuration:**
```properties
# user-service environment variable
FEED_BASE_URL=http://localhost:8083  # Local
FEED_BASE_URL=http://feed-service:8083  # Docker
```

---

## ✅ What's Already Implemented

### ✅ 1. Webhook Endpoint in Feed-Service
- **Endpoint**: `POST /users/{userId}/categories`
- **Purpose**: Receive category weight updates from user-service
- **Action**: Updates in-memory cache (`CategoryWeightsStore`)

### ✅ 2. Webhook Trigger in User-Service
- **Method**: `PreferencesService.notifyFeedService()`
- **Trigger**: After category weights are updated
- **Transport**: HTTP POST via RestTemplate
- **Error Handling**: Logs warning but doesn't fail the transaction

### ✅ 3. In-Memory Cache in Feed-Service
- **Component**: `CategoryWeightsStore`
- **Purpose**: Fast access to frequently used category weights
- **Fallback**: Pulls from user-service if not in cache

---

## 🔧 Configuration Requirements

### User-Service Configuration:

**application.properties:**
```properties
# Not currently in config file - uses environment variable
# You should add this for clarity:
feed.base.url=${FEED_BASE_URL:http://localhost:8083}
```

**application-docker.properties:**
```properties
feed.base.url=http://feed-service:8083
```

**Update PreferencesService to use property:**
```java
@Value("${feed.base.url:http://localhost:8083}")
private String feedBaseUrl;

private void notifyFeedService(Long userId, Map<String, Double> categoryWeights) {
    try {
        String url = feedBaseUrl + "/users/" + userId + "/categories";
        // ... rest of implementation
    }
}
```

### Feed-Service Configuration:

Already configured correctly! ✅
```properties
feed.user.base.url=${FEED_USER_BASE_URL:http://localhost:8081}
```

---

## 🚀 Enhanced Webhook Implementation

### Current Limitations:

1. ❌ **Single Event Type**: Only supports category weight updates
2. ❌ **No Retry Logic**: If feed-service is down, update is lost
3. ❌ **No Webhook Verification**: No signature/authentication
4. ❌ **No Event History**: Can't replay missed events
5. ❌ **Synchronous**: Blocks the user-service transaction

### Recommended Enhancements:

#### **Option 1: Simple Webhook Improvements** (Quick Win)

**Add Retry Logic with Async:**

```java
// user-service: PreferencesService.java
@Async  // Make it non-blocking
@Retryable(
    value = {RestClientException.class},
    maxAttempts = 3,
    backoff = @Backoff(delay = 1000)
)
private void notifyFeedService(Long userId, Map<String, Double> categoryWeights) {
    // ... existing implementation
}
```

**Add Webhook Signature for Security:**

```java
// user-service: Add HMAC signature
private String generateSignature(String payload, String secret) {
    Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
    SecretKeySpec secret_key = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
    sha256_HMAC.init(secret_key);
    return Hex.encodeHexString(sha256_HMAC.doFinal(payload.getBytes()));
}

private void notifyFeedService(Long userId, Map<String, Double> categoryWeights) {
    String payload = objectMapper.writeValueAsString(body);
    String signature = generateSignature(payload, webhookSecret);
    
    headers.set("X-Webhook-Signature", signature);
    headers.set("X-Webhook-Event", "category_weights_updated");
    // ... rest
}
```

**Verify in Feed-Service:**

```java
// feed-service: FeedController.java
@PostMapping("/users/{userId}/categories")
public ResponseEntity<Void> upsertUserCategories(
    @PathVariable("userId") Long userId,
    @RequestBody CategoryWeightsUpdateRequest req,
    @RequestHeader("X-Webhook-Signature") String signature,
    @RequestHeader("X-Webhook-Event") String event
) {
    // Verify signature
    if (!webhookValidator.verify(req, signature)) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
    
    // Process event
    // ... existing implementation
}
```

---

#### **Option 2: Event-Driven Architecture** (Better Scalability)

**Use Message Queue (RabbitMQ/Kafka):**

```
┌─────────────┐         ┌─────────────┐         ┌─────────────┐
│ User-Service│────────>│  RabbitMQ   │────────>│Feed-Service │
└─────────────┘ Publish └─────────────┘ Subscribe└─────────────┘
                 Event      Queue         Process
```

**Implementation:**

```java
// user-service: PreferencesService.java
@Autowired
private RabbitTemplate rabbitTemplate;

private void publishCategoryWeightsEvent(Long userId, Map<String, Double> weights) {
    CategoryWeightsUpdatedEvent event = new CategoryWeightsUpdatedEvent(
        UUID.randomUUID().toString(),
        userId,
        weights,
        Instant.now()
    );
    
    rabbitTemplate.convertAndSend(
        "user-events-exchange",
        "user.preferences.category-weights.updated",
        event
    );
    
    log.info("Published category weights event for user {}", userId);
}
```

```java
// feed-service: CategoryWeightsEventListener.java
@Component
public class CategoryWeightsEventListener {
    
    @RabbitListener(queues = "feed-category-weights-queue")
    public void handleCategoryWeightsUpdate(CategoryWeightsUpdatedEvent event) {
        log.info("Received category weights update for user {}", event.getUserId());
        
        categoryWeightsStore.replace(
            event.getUserId(), 
            event.getCategoryWeights()
        );
    }
}
```

**Benefits:**
- ✅ **Guaranteed Delivery**: Messages persisted in queue
- ✅ **Decoupling**: Services don't need to know each other's URLs
- ✅ **Scalability**: Multiple feed-service instances can consume
- ✅ **Retry Logic**: Built-in dead letter queues
- ✅ **Event History**: Messages can be replayed

---

#### **Option 3: Webhook Registry Pattern** (Most Flexible)

**Allow Dynamic Webhook Registration:**

```java
// user-service: WebhookController.java
@RestController
@RequestMapping("/webhooks")
public class WebhookController {
    
    @PostMapping("/register")
    public WebhookRegistration register(@RequestBody RegisterWebhookRequest req) {
        // Store webhook configuration in database
        WebhookRegistration webhook = new WebhookRegistration(
            req.getService(),
            req.getUrl(),
            req.getEvents(),  // ["category_weights_updated", "user_deleted"]
            req.getSecret()
        );
        
        return webhookRepository.save(webhook);
    }
}
```

```java
// user-service: WebhookPublisher.java
@Component
public class WebhookPublisher {
    
    public void publishEvent(String eventType, Object payload) {
        List<WebhookRegistration> webhooks = webhookRepository
            .findByEventType(eventType)
            .stream()
            .filter(w -> w.isActive())
            .collect(Collectors.toList());
        
        for (WebhookRegistration webhook : webhooks) {
            CompletableFuture.runAsync(() -> {
                try {
                    sendWebhook(webhook, eventType, payload);
                } catch (Exception e) {
                    logFailure(webhook, e);
                    retryLater(webhook, eventType, payload);
                }
            });
        }
    }
}
```

---

## 📋 Comparison of Approaches

| Feature | Current (HTTP Callback) | Enhanced HTTP | Message Queue | Webhook Registry |
|---------|------------------------|---------------|---------------|-----------------|
| **Complexity** | ⭐ Simple | ⭐⭐ Medium | ⭐⭐⭐ Complex | ⭐⭐⭐⭐ Most Complex |
| **Reliability** | ❌ No retry | ✅ Retry logic | ✅✅ Guaranteed | ✅✅ Guaranteed + Replay |
| **Scalability** | ⚠️ Limited | ⚠️ Limited | ✅✅ Excellent | ✅✅ Excellent |
| **Decoupling** | ❌ Tight | ⚠️ Medium | ✅✅ Loose | ✅✅ Loose |
| **Setup Time** | ✅ Already done | ⭐⭐ 2-4 hours | ⭐⭐⭐ 1-2 days | ⭐⭐⭐⭐ 3-5 days |
| **Maintenance** | ✅ Low | ⭐⭐ Medium | ⭐⭐⭐ Medium | ⭐⭐⭐⭐ High |
| **Real-time** | ✅✅ Immediate | ✅✅ Immediate | ✅ Near-realtime | ✅ Near-realtime |
| **Event History** | ❌ None | ❌ None | ✅ Available | ✅✅ Full audit |

---

## 💡 Recommendations

### For Your Current System:

**Short-term (Next Sprint):**
1. ✅ **Already working** - Current webhook is functional!
2. 🔧 **Add configuration property** in user-service for feed URL
3. 🔧 **Add @Async and @Retryable** to notifyFeedService()
4. 🔧 **Add webhook signature** for security
5. 📝 **Add monitoring/logging** for webhook success/failure

**Medium-term (Next Month):**
1. 🚀 **Implement RabbitMQ** for event-driven architecture
2. 🚀 **Add more event types**: user_created, user_deleted, profile_updated
3. 🚀 **Add webhook delivery tracking** table
4. 🚀 **Implement dead letter queue** for failed webhooks

**Long-term (Future):**
1. 🔮 **Webhook registry** for multiple consumers
2. 🔮 **Event sourcing** pattern
3. 🔮 **GraphQL subscriptions** for real-time updates

---

## 🧪 Testing the Current Webhook

### Test 1: Update Category Weights
```bash
# Update category weights in user-service
curl -X POST "http://localhost:8081/users/1/preferences/categories" \
  -H "Content-Type: application/json" \
  -d '{
    "categoryWeights": {
      "Tech": 0.8,
      "Music": 0.5
    },
    "replace": false
  }'
```

### Test 2: Check Feed-Service Logs
```bash
# Should see in feed-service logs:
INFO  FeedController - Feed Service updated categories for user 1 (replace=false)
```

### Test 3: Verify Cache Updated
```bash
# Request feed - should use updated weights
curl "http://localhost:8083/feed?userId=1&count=20"
```

### Test 4: Check User-Service Logs
```bash
# Should see in user-service logs:
INFO  PreferencesService - Notified Feed Service for user 1 categories (2 entries)
```

---

## 📄 Files to Modify for Enhanced Webhooks

### User-Service:

1. **application.properties** - Add feed.base.url config
2. **PreferencesService.java** - Add @Async and @Retryable
3. **WebhookConfig.java** (new) - Configure async executor
4. **WebhookSecurity.java** (new) - Add signature generation

### Feed-Service:

1. **FeedController.java** - Add signature verification
2. **WebhookValidator.java** (new) - Verify signatures
3. **application.properties** - Add webhook.secret config

---

## ✅ Summary

### Current Status: **WEBHOOK-LIKE BEHAVIOR ALREADY IMPLEMENTED** ✅

Your system already has a webhook-like push mechanism:
- ✅ User-service pushes updates to feed-service
- ✅ Feed-service has endpoint to receive updates
- ✅ Works in both local and Docker environments
- ✅ Updates are applied to in-memory cache

### Next Steps:
1. Formalize the configuration
2. Add retry logic and async processing
3. Add security (signatures)
4. Consider message queue for better scalability

**Your webhook foundation is solid - now you can enhance it!** 🚀

---

**Documentation Created**: November 8, 2025
**Connection Status**: ✅ Active with Webhook-like Push Mechanism

