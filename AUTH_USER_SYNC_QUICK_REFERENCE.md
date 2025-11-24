# Auth-User Service Sync - Quick Reference

## 🎯 Overview

When a user registers in **auth-service**, it automatically:
1. Creates user in `authdb` 
2. Syncs to `user-service` with same ID
3. Initializes all tables with default values

## 🔄 Sync Flow

```
Registration → Auth-Service → User-Service → Initialize All Tables
                   ↓              ↓               ↓
                authdb         userdb       • users
                                            • user_preferences  
                                            • user_settings
                                            • user_priority (empty)
```

## 📋 Data Synchronized

From auth-service to user-service:
- ✅ **User ID** (authUserId)
- ✅ **Username** 
- ✅ **Email**

## 🗄️ Tables Initialized with Defaults

### 1. `users` table
- Basic profile (username, email, name)
- Counts set to 0
- Empty category weights

### 2. `user_preferences` table
- language: "en"
- notificationsEnabled: true
- theme: "light"

### 3. `user_settings` table
- All privacy settings
- All security settings
- All notification settings
- Theme: "LIGHT"

### 4. `user_priority` table
- Empty initially
- Populated as user interacts with content

## 🔧 Key Components

### Auth-Service

**File**: `auth-service/src/main/java/com/pm/authservice/service/AuthService.java`
- Method: `register()` → Triggers sync
- Method: `syncUserToUserService()` → Calls UserServiceClient

**File**: `auth-service/src/main/java/com/pm/authservice/client/UserServiceClient.java`
- Method: `createUser()` → POSTs to user-service

### User-Service

**File**: `user-service/src/main/java/com/pm/userservice/infrastructure/controller/InternalController.java`
- Endpoint: `POST /internal/sync-user` → Receives sync request

**File**: `user-service/src/main/java/com/pm/userservice/application/service/UserService.java`
- Method: `create()` → Creates user with provided ID
- Method: `initializeUserDefaults()` → Initializes all tables

## 🧪 Testing

### Register a User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john",
    "email": "john@example.com",
    "password": "SecurePass123!"
  }'
```

### Verify Sync
```bash
# Check user profile
curl http://localhost:8081/users/<USER_ID>

# Check preferences (should have defaults)
curl http://localhost:8081/users/<USER_ID>/preferences

# Check settings (should have defaults)
curl http://localhost:8081/settings/<USER_ID>
```

## ⚙️ Configuration

### Auth-Service
```yaml
# application.yml
services:
  user-service:
    url: ${USER_SERVICE_URL:http://localhost:8081}
    sync-enabled: ${USER_SERVICE_SYNC_ENABLED:true}
```

## 🐛 Troubleshooting

### User exists in authdb but not userdb

**Manual Sync:**
```bash
curl -X POST http://localhost:8081/internal/sync-user \
  -H "Content-Type: application/json" \
  -d '{
    "id": <USER_ID>,
    "username": "<USERNAME>",
    "email": "<EMAIL>",
    "name": "<NAME>",
    "demoUser": false
  }'
```

### Check Sync Logs

**Auth-Service:**
```
✅ User sync completed successfully: testuser
   → User profile, preferences, and settings initialized with defaults
```

**User-Service:**
```
📥 Received user sync request from Auth Service for user: testuser (ID: 123)
🔄 Initializing default values for user testuser (ID: 123)
✅ Successfully initialized all default values for user 123
```

## 📊 Default Values Reference

| Table | Field | Default Value |
|-------|-------|---------------|
| **users** | posts_count | 0 |
| | reels_count | 0 |
| | followers_count | 0 |
| | following_count | 0 |
| | demo_user | false |
| | category_weights | {} |
| **user_preferences** | language | "en" |
| | notifications_enabled | true |
| | theme | "light" |
| **user_settings** | private_account | false |
| | allow_comments_from_everyone | true |
| | push_notifications_enabled | true |
| | theme | "LIGHT" |
| | sensitive_content_level | "STANDARD" |
| **user_priority** | (entries) | empty list |

## 🔐 Security Notes

- `/internal/sync-user` should only be accessible from auth-service
- Protect with network-level security or API keys
- Consider API Gateway routing for internal endpoints

## 📚 Full Documentation

See [AUTH_USER_SERVICE_SYNC_IMPLEMENTATION.md](AUTH_USER_SERVICE_SYNC_IMPLEMENTATION.md) for complete details.

## ✨ Benefits

1. ✅ **Automatic Sync**: No manual intervention needed
2. ✅ **Consistent IDs**: Same ID across both services  
3. ✅ **Default Values**: All tables initialized properly
4. ✅ **Error Handling**: Registration succeeds even if sync fails
5. ✅ **Complete Logging**: Full visibility into sync process

