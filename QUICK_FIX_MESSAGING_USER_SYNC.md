# Quick Fix: Messaging-Service ↔ User-Service Synchronization

## 🎯 Objective

Implement user validation in messaging-service to prevent ghost users and enable user profile display.

**Priority:** 🔴 **P0 - Critical**  
**Estimated Time:** 2-3 days  
**Risk Level:** Low (additive changes, no breaking changes)

---

## 📋 Implementation Checklist

### Step 1: Create UserServiceClient in messaging-service

**File:** `/messaging-service/src/main/java/com/pm/messagingservice/infrastructure/external/UserServiceClient.java`

```java
package com.pm.messagingservice.infrastructure.external;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class UserServiceClient {
    
    private static final Logger log = LoggerFactory.getLogger(UserServiceClient.class);
    
    private final RestTemplate restTemplate;
    private final String userServiceUrl;
    
    public UserServiceClient(
            RestTemplate restTemplate,
            @Value("${services.user-service.url:http://user-service:8081}") String userServiceUrl) {
        this.restTemplate = restTemplate;
        this.userServiceUrl = userServiceUrl;
    }
    
    /**
     * Get user by ID with basic profile info
     */
    public Optional<UserDTO> getUser(String userId) {
        try {
            String url = userServiceUrl + "/users/" + userId;
            UserDTO user = restTemplate.getForObject(url, UserDTO.class);
            log.debug("✅ Fetched user: {}", userId);
            return Optional.ofNullable(user);
        } catch (RestClientException e) {
            log.warn("❌ User not found or service unavailable: {}", userId);
            return Optional.empty();
        }
    }
    
    /**
     * Check if user exists (lightweight)
     */
    public boolean userExists(String userId) {
        try {
            String url = userServiceUrl + "/users/" + userId + "/exists";
            Boolean exists = restTemplate.getForObject(url, Boolean.class);
            return exists != null && exists;
        } catch (RestClientException e) {
            // Fallback to full user fetch if exists endpoint not available
            return getUser(userId).isPresent();
        }
    }
    
    /**
     * Get multiple users in batch (for conversation participants)
     */
    public Map<String, UserDTO> getUsers(List<String> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }
        
        return userIds.stream()
                .map(this::getUser)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toMap(
                        UserDTO::getId,
                        user -> user
                ));
    }
    
    /**
     * Search users by username (for adding to conversations)
     */
    public List<UserDTO> searchUsers(String query, int limit) {
        try {
            String url = userServiceUrl + "/users/search?q=" + query + "&limit=" + limit;
            UserDTO[] users = restTemplate.getForObject(url, UserDTO[].class);
            return users != null ? List.of(users) : List.of();
        } catch (RestClientException e) {
            log.warn("Failed to search users: {}", e.getMessage());
            return List.of();
        }
    }
}
```

---

### Step 2: Create UserDTO

**File:** `/messaging-service/src/main/java/com/pm/messagingservice/infrastructure/external/UserDTO.java`

```java
package com.pm.messagingservice.infrastructure.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserDTO {
    private String id;
    private String username;
    private String name;
    private String email;
    private String profilePictureUrl;
    private String bio;
    private boolean active;
    
    // Constructors
    public UserDTO() {}
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getProfilePictureUrl() { return profilePictureUrl; }
    public void setProfilePictureUrl(String profilePictureUrl) { 
        this.profilePictureUrl = profilePictureUrl; 
    }
    
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
```

---

### Step 3: Update MessageController with Validation

**File:** `/messaging-service/src/main/java/com/pm/messagingservice/presentation/api/MessageController.java`

```java
// Add field
private final UserServiceClient userServiceClient;

// Update constructor
public MessageController(
        MessageApplicationService messageApplicationService,
        UserServiceClient userServiceClient) {
    this.messageApplicationService = messageApplicationService;
    this.userServiceClient = userServiceClient;
}

// Update sendMessage method
@PostMapping
public ResponseEntity<MessageDTO> sendMessage(
        @RequestHeader("X-User-Id") String userId,
        @PathVariable String conversationId,
        @Valid @RequestBody SendMessageCommand command) {
    
    log.info("POST /api/conversations/{}/messages - User: {}", conversationId, userId);
    
    // ✅ NEW: Validate user exists
    if (!userServiceClient.userExists(userId)) {
        log.warn("❌ User not found: {}", userId);
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(null);
    }
    
    command.setConversationId(conversationId);
    command.setSenderId(userId);
    
    MessageDTO response = messageApplicationService.sendMessage(command);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}
```

---

### Step 4: Update ConversationController with Validation

**File:** `/messaging-service/src/main/java/com/pm/messagingservice/presentation/api/ConversationController.java`

```java
// Add field
private final UserServiceClient userServiceClient;

// Update createConversation method
@PostMapping
public ResponseEntity<ConversationDTO> create(
        @RequestHeader("X-User-Id") String userId,
        @Valid @RequestBody CreateConversationCommand command) {
    
    log.info("POST /api/conversations - User: {}", userId);
    
    // ✅ NEW: Validate all participants exist
    List<String> allParticipants = new ArrayList<>(command.getParticipantIds());
    allParticipants.add(userId);
    
    Map<String, UserDTO> users = userServiceClient.getUsers(allParticipants);
    
    if (users.size() != allParticipants.size()) {
        List<String> missing = allParticipants.stream()
                .filter(id -> !users.containsKey(id))
                .collect(Collectors.toList());
        
        log.warn("❌ Invalid participants: {}", missing);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
    
    command.setCreatorId(userId);
    ConversationDTO response = conversationApplicationService.create(command);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}
```

---

### Step 5: Enrich Conversation Response with User Details

**File:** `/messaging-service/src/main/java/com/pm/messagingservice/application/conversation/ConversationApplicationService.java`

```java
// Add field
private final UserServiceClient userServiceClient;

// Update getConversations method
public Page<ConversationDTO> getConversations(String userId, int page, int size) {
    Page<Conversation> conversations = conversationService.getConversationsByUserId(userId, page, size);
    
    // ✅ NEW: Enrich with user details
    return conversations.map(conv -> {
        ConversationDTO dto = conversationMapper.toDTO(conv);
        
        // Fetch participant details
        Map<String, UserDTO> users = userServiceClient.getUsers(conv.getParticipantIds());
        dto.setParticipants(users);
        
        // Set conversation display name based on participants
        if (conv.getType() == ConversationType.DIRECT) {
            String otherUserId = conv.getParticipantIds().stream()
                    .filter(id -> !id.equals(userId))
                    .findFirst()
                    .orElse(null);
            
            if (otherUserId != null && users.containsKey(otherUserId)) {
                UserDTO otherUser = users.get(otherUserId);
                dto.setDisplayName(otherUser.getName());
                dto.setDisplayPicture(otherUser.getProfilePictureUrl());
            }
        }
        
        return dto;
    });
}
```

---

### Step 6: Add Configuration

**File:** `/messaging-service/src/main/resources/application.properties`

```properties
# User Service Integration
services.user-service.url=${USER_SERVICE_URL:http://user-service:8081}
```

---

### Step 7: Create RestTemplate Bean

**File:** `/messaging-service/src/main/java/com/pm/messagingservice/config/RestClientConfig.java`

```java
package com.pm.messagingservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestClientConfig {
    
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
```

---

### Step 8: Update ConversationDTO

**File:** `/messaging-service/src/main/java/com/pm/messagingservice/application/conversation/ConversationDTO.java`

```java
// Add new fields
private Map<String, UserDTO> participants;
private String displayName;
private String displayPicture;

// Add getters and setters
public Map<String, UserDTO> getParticipants() { return participants; }
public void setParticipants(Map<String, UserDTO> participants) { 
    this.participants = participants; 
}

public String getDisplayName() { return displayName; }
public void setDisplayName(String displayName) { 
    this.displayName = displayName; 
}

public String getDisplayPicture() { return displayPicture; }
public void setDisplayPicture(String displayPicture) { 
    this.displayPicture = displayPicture; 
}
```

---

## 🧪 Testing

### Unit Tests

```java
@ExtendWith(MockitoExtension.class)
class MessageControllerTest {
    
    @Mock
    private UserServiceClient userServiceClient;
    
    @Mock
    private MessageApplicationService messageApplicationService;
    
    @InjectMocks
    private MessageController controller;
    
    @Test
    void sendMessage_userNotFound_returnsForbidden() {
        // Given
        when(userServiceClient.userExists("invalid-user")).thenReturn(false);
        
        SendMessageCommand command = new SendMessageCommand();
        command.setContent("Hello");
        
        // When
        ResponseEntity<MessageDTO> response = controller.sendMessage(
                "invalid-user", "conv-123", command);
        
        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(messageApplicationService, never()).sendMessage(any());
    }
    
    @Test
    void sendMessage_validUser_success() {
        // Given
        when(userServiceClient.userExists("user-123")).thenReturn(true);
        when(messageApplicationService.sendMessage(any())).thenReturn(new MessageDTO());
        
        SendMessageCommand command = new SendMessageCommand();
        command.setContent("Hello");
        
        // When
        ResponseEntity<MessageDTO> response = controller.sendMessage(
                "user-123", "conv-123", command);
        
        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(messageApplicationService).sendMessage(any());
    }
}
```

### Integration Test

```bash
#!/bin/bash
# test-messaging-user-sync.sh

echo "🧪 Testing Messaging-User Service Sync"

# Test 1: Send message with valid user
echo "Test 1: Valid user can send message"
curl -X POST http://localhost:8087/api/conversations/conv-1/messages \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 1" \
  -d '{"content": "Hello from valid user"}' \
  -w "\nStatus: %{http_code}\n"

# Test 2: Send message with invalid user
echo "Test 2: Invalid user cannot send message"
curl -X POST http://localhost:8087/api/conversations/conv-1/messages \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 99999" \
  -d '{"content": "Hello from ghost user"}' \
  -w "\nStatus: %{http_code}\n"

# Test 3: Get conversations with user details
echo "Test 3: Conversations include participant details"
curl -X GET http://localhost:8087/api/conversations \
  -H "X-User-Id: 1" \
  -w "\nStatus: %{http_code}\n"
```

---

## 📊 Expected Outcomes

### Before Implementation

```json
// Message sent by non-existent user
POST /api/conversations/conv-1/messages
X-User-Id: 99999
{
  "content": "Hello from ghost"
}

Response: 201 Created ❌ WRONG!
{
  "id": "msg-123",
  "senderId": "99999",
  "content": "Hello from ghost"
}
```

### After Implementation

```json
// Message rejected for non-existent user
POST /api/conversations/conv-1/messages
X-User-Id: 99999
{
  "content": "Hello from ghost"
}

Response: 403 Forbidden ✅ CORRECT!
```

```json
// Conversations enriched with user details
GET /api/conversations

Response: 200 OK ✅
{
  "content": [
    {
      "id": "conv-1",
      "type": "DIRECT",
      "displayName": "John Doe",
      "displayPicture": "https://...",
      "participants": {
        "1": {
          "id": "1",
          "username": "johndoe",
          "name": "John Doe",
          "profilePictureUrl": "https://..."
        },
        "2": {
          "id": "2",
          "username": "janedoe",
          "name": "Jane Doe"
        }
      }
    }
  ]
}
```

---

## 🚀 Deployment Steps

1. **Build messaging-service**
   ```bash
   cd messaging-service
   ./mvnw clean package -DskipTests
   ```

2. **Update Docker Compose** (if needed)
   ```yaml
   messaging-service:
     environment:
       - USER_SERVICE_URL=http://user-service:8081
   ```

3. **Deploy with zero downtime**
   ```bash
   # Stop old version
   docker-compose stop messaging-service
   
   # Deploy new version
   docker-compose up -d messaging-service
   
   # Monitor logs
   docker-compose logs -f messaging-service
   ```

4. **Verify**
   ```bash
   ./test-messaging-user-sync.sh
   ```

---

## 🔄 Rollback Plan

If issues occur:

1. **Revert code changes**
   ```bash
   git revert HEAD
   ```

2. **Redeploy previous version**
   ```bash
   docker-compose up -d messaging-service
   ```

3. **Verify services are healthy**
   ```bash
   curl http://localhost:8087/actuator/health
   ```

---

## 📈 Monitoring

Add these metrics:

```java
@Component
public class UserValidationMetrics {
    
    private final MeterRegistry registry;
    
    public void recordValidation(boolean success) {
        registry.counter("messaging.user.validation",
                "result", success ? "success" : "failure")
                .increment();
    }
    
    public void recordUserFetch(long durationMs) {
        registry.timer("messaging.user.fetch.duration")
                .record(Duration.ofMillis(durationMs));
    }
}
```

### Grafana Dashboard Queries

```promql
# User validation failure rate
rate(messaging_user_validation_total{result="failure"}[5m])

# User fetch latency p99
histogram_quantile(0.99, messaging_user_fetch_duration_bucket)
```

---

## ✅ Success Criteria

- [ ] No messages can be sent by non-existent users
- [ ] Conversation creation validates all participants
- [ ] User details displayed in conversation list
- [ ] User search works for adding to conversations
- [ ] <1% validation failures (cache misses acceptable)
- [ ] <100ms p99 user fetch latency
- [ ] Zero production errors after deployment

---

## 🎯 Next Steps After This Fix

1. Implement the same pattern for media-service ↔ user-service
2. Add webhook support for user deletion events
3. Implement caching for user details
4. Add batch user fetch optimization

---

**Status:** 📝 Ready for Implementation  
**Assignee:** Backend Team  
**Due Date:** Within 3 days

