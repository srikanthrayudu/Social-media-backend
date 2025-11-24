# Auth-Service and User-Service Integration Guide

## Overview

This document describes the internal communication between **auth-service** and **user-service** during user registration. When a new user registers in the auth-service, it automatically triggers the user-service to create the corresponding user profile and initialize all related database tables with default values.

## Architecture

```
┌─────────────────────┐
│   Registration      │
│   (Frontend)        │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│   Auth-Service      │
│  /api/auth/register │
└──────────┬──────────┘
           │
           │ 1. Create user in authdb
           │ 2. Sync to user-service
           │
           ▼
┌─────────────────────┐
│   User-Service      │
│  /internal/sync-user│
└──────────┬──────────┘
           │
           │ Initialize all tables:
           │ • users
           │ • user_preferences
           │ • user_settings
           │ • user_priority (empty)
           │
           ▼
    ✅ Registration Complete
```

## Flow Diagram

### User Registration Flow

1. **Frontend** calls `POST /api/auth/register` with:
   - username
   - email
   - password

2. **Auth-Service** (`AuthService.register()`):
   - Creates `AuthUser` record (gets auto-generated ID)
   - Creates `AppUser` record with:
     - `authUserId` (links to AuthUser)
     - `username`
     - `email`
     - `passwordHash`
   - Sends email verification
   - **Triggers sync to User-Service**

3. **UserServiceClient** calls User-Service:
   - Endpoint: `POST /internal/sync-user`
   - Payload:
     ```json
     {
       "id": 123,           // authUserId from auth-service
       "username": "john",
       "email": "john@example.com",
       "name": "john",      // defaults to username
       "demoUser": false
     }
     ```

4. **User-Service** (`UserService.create()`):
   - Creates `User` record with provided ID
   - **Initializes default values** in all related tables:
     - `UserPreferences` (language, theme, notifications)
     - `UserSettings` (privacy, security, notifications)
     - `UserPriority` (empty initially, populated as user interacts)

## Database Tables Initialized

### 1. `users` Table (userdb)
Created with data from auth-service:
- `id` = authUserId (from auth-service)
- `username` = username (from auth-service)
- `email` = email (from auth-service)
- `name` = display name (defaults to username)
- `avatar_url` = NULL (can be updated later)
- `bio` = NULL
- `demo_user` = false
- `category_weights` = {} (empty JSON object)
- `posts_count` = 0
- `reels_count` = 0
- `followers_count` = 0
- `following_count` = 0
- `created_at` = current timestamp
- `updated_at` = current timestamp

### 2. `user_preferences` Table
Initialized with defaults:
- `user_id` = authUserId
- `language` = "en"
- `notifications_enabled` = true
- `theme` = "light"
- `other_settings_json` = NULL
- `created_at` = current timestamp
- `updated_at` = current timestamp

### 3. `user_settings` Table
Initialized with comprehensive defaults:

**Account Settings:**
- `password_change_required` = false

**Privacy Settings:**
- `private_account` = false
- `allow_comments_from_everyone` = true
- `allow_comments_from_following` = true
- `allow_comments_from_followers` = true
- `allow_message_requests` = true
- `allow_story_sharing` = true
- `allow_story_replies` = true
- `hide_story_from` = false
- `hidden_story_user_ids` = []
- `allow_reels_remix` = true
- `show_activity_status` = true
- `blocked_user_ids` = []
- `restricted_user_ids` = []

**Security Settings:**
- `two_factor_auth_enabled` = false
- `two_factor_auth_method` = NULL
- `login_activity_notifications` = true
- `emails_from_instagram` = true
- `sensitive_content_level` = "STANDARD"

**Notification Settings:**
- `push_notifications_enabled` = true
- `notify_on_likes` = true
- `notify_on_comments` = true
- `notify_on_follows` = true
- `notify_on_messages` = true
- `notify_on_story_views` = false
- `notify_on_mentions` = true
- `email_notifications_enabled` = true
- `sms_notifications_enabled` = false

**Theme Settings:**
- `theme` = "LIGHT"

### 4. `user_priority` Table
Initialized as empty. Will be populated as the user:
- Views content
- Interacts with categories
- Receives personalized recommendations

## Implementation Details

### Auth-Service Components

#### 1. `AuthService.register()`
Location: `/auth-service/src/main/java/com/pm/authservice/service/AuthService.java`

```java
@Transactional
public AppUser register(String username, String rawPassword, String email) {
    // ... user creation logic ...
    
    // Sync user to User Service
    if (userServiceSyncEnabled) {
        syncUserToUserService(au.getId(), uname, normEmail, uname);
    }
    
    return u;
}
```

#### 2. `UserServiceClient.createUser()`
Location: `/auth-service/src/main/java/com/pm/authservice/client/UserServiceClient.java`

```java
public boolean createUser(Long authUserId, String username, String email, String name) {
    Map<String, Object> userRequest = new HashMap<>();
    userRequest.put("id", authUserId);  // ⭐ Use authUserId as user ID
    userRequest.put("username", username);
    userRequest.put("email", email);
    userRequest.put("name", name);
    userRequest.put("demoUser", false);

    String url = userServiceUrl + "/internal/sync-user";
    
    ResponseEntity<Map> response = restTemplate.postForEntity(url, userRequest, Map.class);
    
    return response.getStatusCode() == HttpStatus.CREATED;
}
```

### User-Service Components

#### 1. `InternalController.syncUser()`
Location: `/user-service/src/main/java/com/pm/userservice/infrastructure/controller/InternalController.java`

```java
@PostMapping("/internal/sync-user")
public ResponseEntity<UserDtos.UserResponse> syncUser(@Valid @RequestBody UserDtos.CreateUserRequest req) {
    log.info("📥 Received user sync request from Auth Service for user: {} (ID: {})", 
             req.username, req.id);
    
    UserDtos.UserResponse response = userService.create(req);
    
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}
```

#### 2. `UserService.create()`
Location: `/user-service/src/main/java/com/pm/userservice/application/service/UserService.java`

```java
@Transactional
public UserDtos.UserResponse create(UserDtos.CreateUserRequest req) {
    // Create user with provided ID
    User u = new User();
    if (req.id != null) {
        u.setId(req.id);  // ⭐ Use ID from auth-service
    }
    u.setName(req.name);
    u.setEmail(req.email);
    u.setUsername(req.username);
    
    User saved = userRepository.save(u);
    
    // ⭐ Initialize default values for all related tables
    initializeUserDefaults(saved.getId());
    
    return toResponse(saved);
}

private void initializeUserDefaults(Long userId) {
    // Initialize UserPreferences
    preferencesService.get(userId);  // Auto-creates with defaults
    
    // Initialize UserSettings
    settingsService.getUserSettings(userId);  // Auto-creates with defaults
    
    // UserPriority starts empty, populated as user interacts
}
```

## Configuration

### Auth-Service Configuration
Location: `/auth-service/src/main/resources/application.yml`

```yaml
services:
  user-service:
    url: ${USER_SERVICE_URL:http://localhost:8081}
    sync-enabled: ${USER_SERVICE_SYNC_ENABLED:true}
```

Environment Variables:
- `USER_SERVICE_URL`: URL of the user-service (default: http://localhost:8081)
- `USER_SERVICE_SYNC_ENABLED`: Enable/disable user sync (default: true)

### User-Service Configuration
No special configuration needed. The internal endpoint is automatically available.

## Testing

### 1. Test User Registration

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "SecurePass123!"
  }'
```

Expected Response:
```json
{
  "id": 123,
  "username": "testuser",
  "email": "test@example.com"
}
```

### 2. Verify User in User-Service

```bash
# Get user profile
curl http://localhost:8081/users/123

# Get user preferences (should have defaults)
curl http://localhost:8081/users/123/preferences

# Get user settings (should have defaults)
curl http://localhost:8081/settings/123

# Get user priority (should be empty initially)
curl http://localhost:8081/users/123/priority
```

### 3. Check Logs

**Auth-Service Logs:**
```
INFO  - User registered successfully: testuser
INFO  - 🔄 Syncing user to User Service: testuser (ID: 123)
INFO  - ✅ User sync completed successfully: testuser
INFO  -    → User profile, preferences, and settings initialized with defaults
```

**User-Service Logs:**
```
INFO  - 📥 Received user sync request from Auth Service for user: testuser (ID: 123)
INFO  - Creating user with provided ID: 123 (username: testuser)
INFO  - 🔄 Initializing default values for user testuser (ID: 123)
DEBUG - Initializing preferences for user 123
DEBUG - Initializing settings for user 123
DEBUG - Initializing priority for user 123
INFO  - ✅ Successfully initialized all default values for user 123
INFO  - ✅ User sync completed successfully for: testuser (ID: 123)
```

## Error Handling

### Scenario 1: User-Service is Down
- **Behavior**: Registration succeeds in auth-service
- **Impact**: User can login but won't have profile/preferences
- **Recovery**: Manual sync or automatic retry mechanism
- **Logs**: 
  ```
  ERROR - ❌ Failed to sync user to User Service: testuser (test@example.com)
  ERROR -    → Registration will continue, but user data may be incomplete.
  ERROR -    → Manual sync may be required for user ID: 123
  ```

### Scenario 2: Duplicate User ID
- **Behavior**: User-Service returns 500 error
- **Impact**: Same as Scenario 1
- **Recovery**: Check for existing user before retry

### Scenario 3: Network Timeout
- **Behavior**: Registration succeeds, sync logged as failed
- **Impact**: Same as Scenario 1
- **Recovery**: Implement retry mechanism with exponential backoff

## Manual Sync

If sync fails during registration, use this endpoint to manually sync:

```bash
curl -X POST http://localhost:8081/internal/sync-user \
  -H "Content-Type: application/json" \
  -d '{
    "id": 123,
    "username": "testuser",
    "email": "test@example.com",
    "name": "testuser",
    "demoUser": false
  }'
```

## Security Considerations

### Internal Endpoint Protection

The `/internal/sync-user` endpoint should be protected:

1. **Network Level**: Only allow requests from auth-service IP
2. **API Gateway**: Route internal endpoints only within service mesh
3. **API Key** (future): Add internal API key validation

Example API Gateway configuration:
```yaml
# Only allow internal services to access /internal/* endpoints
- id: user-service-internal
  uri: lb://user-service
  predicates:
    - Path=/internal/**
  filters:
    - name: CircuitBreaker
    - name: InternalServiceAuth  # Custom filter
```

## Monitoring and Alerts

### Metrics to Track

1. **Sync Success Rate**
   - Target: > 99.9%
   - Alert if < 95%

2. **Sync Latency**
   - Target: < 500ms
   - Alert if > 2s

3. **Failed Syncs Count**
   - Alert if > 10 in 5 minutes

### Sample Dashboard Query
```prometheus
# Sync success rate
rate(user_sync_success_total[5m]) / rate(user_sync_attempts_total[5m])

# Sync latency (p95)
histogram_quantile(0.95, rate(user_sync_duration_seconds_bucket[5m]))
```

## Troubleshooting

### Issue: User exists in authdb but not in userdb

**Check:**
1. Auth-service logs for sync errors
2. User-service availability
3. Network connectivity

**Fix:**
```bash
# Manual sync using internal endpoint
curl -X POST http://localhost:8081/internal/sync-user \
  -H "Content-Type: application/json" \
  -d '{
    "id": <AUTH_USER_ID>,
    "username": "<USERNAME>",
    "email": "<EMAIL>",
    "name": "<NAME>",
    "demoUser": false
  }'
```

### Issue: User has no preferences/settings

**Check:**
1. User-service logs for initialization errors
2. Database constraints/permissions

**Fix:**
```bash
# Trigger preference initialization
curl http://localhost:8081/users/<USER_ID>/preferences

# Trigger settings initialization
curl http://localhost:8081/settings/<USER_ID>
```

## Future Enhancements

### 1. Asynchronous Sync with Message Queue
- Use RabbitMQ/Kafka for reliable delivery
- Retry failed syncs automatically
- Better scalability

### 2. Sync Status Tracking
- Add `sync_status` column in authdb
- Track sync attempts and failures
- Admin dashboard for failed syncs

### 3. Bidirectional Sync
- Allow user-service to push updates to auth-service
- Keep username/email in sync

### 4. Bulk Sync Tool
- CLI tool to sync all users
- Useful for migrations and disaster recovery

## Related Documentation

- [Auth Service Documentation](AUTH_SERVICE_COMPLETE_SUMMARY.md)
- [User Service Documentation](USER_SERVICE_DELIVERY_SUMMARY.md)
- [Service Communication Architecture](SERVICE_COMMUNICATION_ARCHITECTURE.md)
- [Database Design Guide](DATABASE_DESIGN_CATEGORIES_GUIDE.md)

## Support

For issues or questions:
1. Check logs in both services
2. Verify configuration
3. Test with manual sync endpoint
4. Review this documentation

## Changelog

### 2024-11-27
- ✅ Implemented internal sync endpoint
- ✅ Added automatic initialization of all user tables
- ✅ Enhanced logging and error handling
- ✅ Created comprehensive documentation

