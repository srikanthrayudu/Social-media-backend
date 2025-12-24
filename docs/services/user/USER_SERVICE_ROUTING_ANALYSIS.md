# User Service API Gateway Routing Analysis

## Summary of All User Service Endpoints

### 1. **User Management** (`/v1/users/**`)
Controller: `UserController.java`
- `GET /v1/users` - Get all users (admin)
- `GET /v1/users/{id}` - Get user by ID
- `GET /v1/users/email/{email}` - Get user by email
- `GET /v1/users/username/{username}` - Get user by username
- `POST /v1/users` - Create new user (registration)
- `PUT /v1/users/{id}` - Update user
- `DELETE /v1/users/{id}` - Delete user

### 2. **Account Management** (`/v1/accounts/**`)
Controller: `AccountController.java`
- `POST /v1/accounts` - Create account
- `GET /v1/accounts/{userId}` - Get account by user ID
- `GET /v1/accounts/email/{email}` - Get account by email
- `PUT /v1/accounts/{userId}` - Update account

### 3. **Profile Management** (`/v1/profiles/**`)
Controller: `ProfileController.java`
- `GET /v1/profiles/{userId}` - Get profile by user ID (public)
- `GET /v1/profiles/username/{username}` - Get profile by username (public)
- `GET /v1/profiles/me` - Get current user's profile (authenticated)
- `PUT /v1/profiles/me` - Update current user's profile
- `GET /v1/profiles/{userId}/legacy` - Get legacy profile
- `PUT /v1/profiles/{userId}` - Update profile by user ID

### 4. **User Preferences** (`/v1/users/{userId}/preferences/**`)
Controller: `PreferencesController.java`
- `GET /v1/users/{userId}/preferences` - Get user preferences
- `PUT /v1/users/{userId}/preferences` - Update user preferences
- `GET /v1/users/{userId}/preferences/categories` - Get category weights
- `POST /v1/users/{userId}/preferences/categories` - Update category weights

### 5. **User Settings** (`/v1/users/{userId}/settings/**`)
Controller: `SettingsController.java`
- `GET /v1/users/{userId}/settings` - Get all settings
- `PUT /v1/users/{userId}/settings/account` - Update account settings
- `PUT /v1/users/{userId}/settings/privacy` - Update privacy settings
- `PUT /v1/users/{userId}/settings/security` - Update security settings
- `PUT /v1/users/{userId}/settings/notifications` - Update notification settings
- `PUT /v1/users/{userId}/settings/theme` - Update theme settings
- `POST /v1/users/{userId}/settings/privacy/block` - Block user
- `DELETE /v1/users/{userId}/settings/privacy/block/{userIdToUnblock}` - Unblock user
- `POST /v1/users/{userId}/settings/privacy/restrict` - Restrict user
- `DELETE /v1/users/{userId}/settings/privacy/restrict/{userIdToUnrestrict}` - Unrestrict user

### 6. **User Priority** (`/v1/users/{userId}/priority/**`)
Controller: `PriorityController.java`
- `GET /v1/users/{userId}/priority` - Get priority list
- `PUT /v1/users/{userId}/priority` - Update priority list

### 7. **Internal Endpoints** (Not exposed via API Gateway)
Controller: `InternalController.java`
- `/internal/sync-user`
- `/internal/users/{userId}/exists`
- `/internal/users/{userId}/quota`
- `/internal/users/{userId}`

Controller: `AuthEventReceiverController.java`
- `/internal/auth-events` - Webhook receiver

---

## API Gateway Configuration

### Current Gateway Route:
```yaml
- id: user-service
  uri: http://localhost:8081
  predicates:
    - Path=/api/v1/users/**, /api/v1/accounts/**, /api/v1/profiles/**
  filters:
    - StripPrefix=1
```

### How Routing Works:

**Frontend Request → Gateway → User Service**

1. `/api/v1/users/1/preferences` → StripPrefix=1 → `/v1/users/1/preferences` ✅
2. `/api/v1/users/1/settings` → StripPrefix=1 → `/v1/users/1/settings` ✅
3. `/api/v1/users/1/priority` → StripPrefix=1 → `/v1/users/1/priority` ✅
4. `/api/v1/accounts/1` → StripPrefix=1 → `/v1/accounts/1` ✅
5. `/api/v1/profiles/me` → StripPrefix=1 → `/v1/profiles/me` ✅
6. `/api/v1/profiles/username/john` → StripPrefix=1 → `/v1/profiles/username/john` ✅

---

## Coverage Analysis

### ✅ COVERED - All public endpoints are accessible:

1. **`/api/v1/users/**`** covers:
   - ✅ `/v1/users` (list, create)
   - ✅ `/v1/users/{id}` (get, update, delete)
   - ✅ `/v1/users/email/{email}`
   - ✅ `/v1/users/username/{username}`
   - ✅ `/v1/users/{userId}/preferences/**` (get, update, categories)
   - ✅ `/v1/users/{userId}/settings/**` (all settings endpoints)
   - ✅ `/v1/users/{userId}/priority/**` (get, update)

2. **`/api/v1/accounts/**`** covers:
   - ✅ `/v1/accounts` (create)
   - ✅ `/v1/accounts/{userId}` (get, update)
   - ✅ `/v1/accounts/email/{email}`

3. **`/api/v1/profiles/**`** covers:
   - ✅ `/v1/profiles/{userId}` (get, update)
   - ✅ `/v1/profiles/username/{username}`
   - ✅ `/v1/profiles/me` (get, update)
   - ✅ `/v1/profiles/{userId}/legacy`

### 🔒 NOT COVERED (Intentionally - Internal Only):

These endpoints should NOT be exposed via the API Gateway:
- ❌ `/internal/**` - Service-to-service only
- ❌ `/internal/auth-events` - Webhook receiver only
- ❌ `/internal/sync-user` - Internal sync only
- ❌ `/internal/users/**` - Internal queries only

---

## Conclusion

### ✅ **ALL USER-FACING ENDPOINTS ARE COVERED**

The current API Gateway configuration correctly routes all public user-service endpoints:
- All `/v1/users/**` paths (including preferences, settings, priority)
- All `/v1/accounts/**` paths
- All `/v1/profiles/**` paths

The StripPrefix=1 correctly strips `/api` from the path before forwarding to the user-service.

### No Missing Routes ✅

The error you experienced (`/api/v1/users/1/preferences`) will be resolved once you:
1. Rebuild the API Gateway with the updated configuration
2. Restart the API Gateway service

All nested user endpoints like:
- `/api/v1/users/{id}/preferences`
- `/api/v1/users/{id}/settings`
- `/api/v1/users/{id}/priority`

...are already covered by the wildcard pattern `/api/v1/users/**`

