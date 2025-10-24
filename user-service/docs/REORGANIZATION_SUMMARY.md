# User Service Reorganization Summary

## New Module Structure

The user-service has been reorganized into three main modules with clearer separation of concerns:

### 1. **profile/** - User Profile Management
Handles public-facing user profile data (name, username, avatarUrl).

**Files:**
- `Profile.java` - ❌ (Using existing User entity)
- `ProfileRepository.java` - ✅ Repository interface for profile operations
- `ProfileService.java` - ✅ Service layer for profile business logic
- `ProfileController.java` - ✅ REST endpoints for profile management

**Endpoints:**
- `GET /profiles/{userId}` - Get profile by user ID
- `GET /profiles/username/{username}` - Get profile by username
- `PUT /profiles/{userId}` - Update profile (name, username, avatarUrl)

---

### 2. **account/** - User Account Management
Handles account-level data (email, authentication, demoUser flag).

**Files:**
- `Account.java` - ❌ (Using existing User entity)
- `AccountRepository.java` - ✅ Repository interface for account operations
- `AccountService.java` - ✅ Service layer for account business logic
- `AccountController.java` - ✅ REST endpoints for account management

**Endpoints:**
- `POST /accounts` - Create new user account
- `GET /accounts/{userId}` - Get account by user ID
- `GET /accounts/email/{email}` - Get account by email
- `PUT /accounts/{userId}` - Update account (email, demoUser)

---

### 3. **preferences/** - User Preferences & Category Weights (MERGED)
Handles user preferences AND category weights (merged into one module).

**Files:**
- `Preferences.java` - ❌ (Using existing UserPreferences entity)
- `PreferencesRepository.java` - ✅ Repository interface
- `PreferencesService.java` - ✅ Service with merged preferences + weights logic
- `PreferencesController.java` - ✅ REST endpoints
- **dto/**
  - `PreferencesRequest.java` - ✅ Request DTO (includes categoryWeights)
  - `PreferencesResponse.java` - ✅ Response DTO (includes categoryWeights)
- **model/**
  - `CategoryWeights.java` - ✅ Embedded value object for category weights
  - `UserPreferences.java` - ✅ Updated to include embedded CategoryWeights

**Endpoints:**
- `GET /users/{userId}/preferences` - Get all preferences (including category weights)
- `PUT /users/{userId}/preferences` - Update preferences (can include category weights)
- `GET /users/{userId}/preferences/categories` - Get only category weights
- `POST /users/{userId}/preferences/categories` - Update/replace category weights

---

## Key Changes

### ✅ CategoryWeights as Embedded Value Object
- Created `CategoryWeights.java` as an `@Embeddable` value object
- Stores weights as JSONB in database (Map<String, Double>)
- Provides methods: `updateWeight()`, `removeWeight()`, `clear()`, `replaceAll()`

### ✅ UserPreferences Updated
- Now includes `@Embedded CategoryWeights categoryWeights` field
- Single entity for all user personalization data

### ✅ Merged Functionality
- Old `PriorityService` logic merged into `PreferencesService`
- Old `UserPriority` table/entity can be deprecated
- Category weights now stored in `user_preferences` table as JSONB

### ✅ Clean Module Separation
```
user-service/
├── profile/          ← Public profile data
│   ├── ProfileRepository.java
│   ├── ProfileService.java
│   └── ProfileController.java
├── account/          ← Account/auth data
│   ├── AccountRepository.java
│   ├── AccountService.java
│   └── AccountController.java
├── preferences/      ← Preferences + CategoryWeights (merged)
│   ├── PreferencesRepository.java
│   ├── PreferencesService.java
│   ├── PreferencesController.java
│   ├── dto/
│   │   ├── PreferencesRequest.java
│   │   └── PreferencesResponse.java
│   └── model/
│       ├── CategoryWeights.java       ← Embedded value object
│       └── UserPreferences.java       ← Updated entity
└── UserServiceApplication.java
```

---

## Migration Notes

### Database Changes Required
The `user_preferences` table needs a new column:
```sql
ALTER TABLE user_preferences 
ADD COLUMN category_weights JSONB;
```

### Deprecated Components
The following can be removed after migration:
- `weights/` package (UserPriority entity, PriorityService, etc.)
- `user/` package (old structure)
- Old `UserController` endpoints that duplicate functionality

### Feed Service Integration
- `PreferencesService` now notifies Feed Service when category weights change
- Same REST API contract maintained for backward compatibility

---

## Benefits

1. **Clear Separation of Concerns**: Each module has a single, well-defined responsibility
2. **Simplified Data Model**: Category weights embedded in preferences (no separate table)
3. **Better Performance**: JSONB storage for weights (fewer joins, faster queries)
4. **Cleaner APIs**: Dedicated controllers for profile, account, and preferences
5. **Easier Maintenance**: Related code grouped together in modules
6. **Extensibility**: Easy to add new preference types or profile fields

---

## Next Steps

1. ✅ New structure created
2. ⏳ Compile and test
3. ⏳ Update integration tests
4. ⏳ Database migration script
5. ⏳ Remove deprecated code (old user/, weights/ packages)
6. ⏳ Update API documentation
7. ⏳ Update Postman collections

