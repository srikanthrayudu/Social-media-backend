# API Endpoint Duplication Analysis: Users vs Profiles

**Date**: December 18, 2025  
**Status**: ⚠️ CRITICAL DUPLICATION FOUND

---

## Executive Summary

**YOU ARE ABSOLUTELY CORRECT!** 

The endpoints `/api/users/{userId}` and `/api/profiles/{userId}` are **FUNCTIONALLY DUPLICATE**. They both:
- Access the **same database table** (`users`)
- Return **nearly identical data**
- Use the **same underlying User entity**
- Serve the **same purpose** (retrieving user information)

This is redundant API design that should be consolidated.

---

## Detailed Analysis

### 1. User Controller: `GET /api/users/{userId}`

**Endpoint**: `/api/v1/users/{userId}`  
**Controller**: `UserController.java`  
**Method**: `getUserById(Long id)`

**Returns**: Full `User` entity with ALL fields:
```java
@Entity
public class User {
    private Long id;
    private String name;
    private String email;           // ⚠️ Sensitive data
    private String username;
    private String avatarUrl;
    private String bio;
    private String pronouns;
    private String websiteLink;
    private String displayName;
    private String gender;
    private String phoneNumber;      // ⚠️ Sensitive data
    private LocalDate dateOfBirth;   // ⚠️ Sensitive data
    private List<String> storyHighlights;
    private Long postsCount;
    private Long reelsCount;
    private Long followersCount;
    private Long followingCount;
    private boolean demoUser;
    private Instant createdAt;
    private Instant updatedAt;
    // ... all fields exposed
}
```

---

### 2. Profile Controller: `GET /api/profiles/{userId}`

**Endpoint**: `/api/v1/profiles/{userId}`  
**Controller**: `ProfileController.java`  
**Method**: `getProfile(Long userId)`

**Returns**: `ProfileResponse` DTO with the SAME fields:
```java
public record ProfileResponse(
    Long id,
    String name,
    String username,
    String email,           // ⚠️ Sensitive data
    String avatarUrl,
    String bio,
    String pronouns,
    String websiteLink,
    String displayName,
    String gender,
    String phoneNumber,     // ⚠️ Sensitive data
    LocalDate dateOfBirth,  // ⚠️ Sensitive data
    List<String> storyHighlights,
    Long postsCount,
    Long reelsCount,
    Long followersCount,
    Long followingCount,
    Instant createdAt,
    Instant updatedAt
)
```

---

## The Problem: They're Identical!

### Data Source
- **Both** query the `users` table via `UserRepository`
- **Both** use the same `User` entity
- **Both** return nearly identical data structures

### Functionality
- **Both** fetch user information by ID
- **Both** fetch user information by username
- **Both** allow updating user profile data

### Comparison Table

| Feature | `/api/users/{id}` | `/api/profiles/{id}` | Verdict |
|---------|-------------------|----------------------|---------|
| Data Source | `users` table | `users` table | ✅ SAME |
| Entity Used | `User` entity | `User` entity | ✅ SAME |
| Fields Returned | All User fields | All User fields (via DTO) | ✅ SAME |
| Sensitive Data | Yes (email, phone) | Yes (email, phone) | ✅ SAME |
| Get by ID | ✅ | ✅ | ✅ DUPLICATE |
| Get by Username | ✅ | ✅ | ✅ DUPLICATE |
| Update | ✅ | ✅ | ✅ DUPLICATE |
| Create | ✅ | ❌ | Slight diff |
| Delete | ✅ | ❌ | Slight diff |

---

## Why This Duplication Exists

Looking at the code, it appears:

1. **`UserController`** - Was created for **administrative/internal** user management
   - CRUD operations (Create, Read, Update, Delete)
   - Direct entity exposure
   - Admin-focused

2. **`ProfileController`** - Was created for **public profile viewing**
   - Should be read-focused
   - Should use DTOs for security
   - User-facing

**BUT**: They ended up doing the same thing! The ProfileController exposes just as much data as the UserController.

---

## Security Issues

### Both endpoints expose sensitive data:
- ❌ Email addresses
- ❌ Phone numbers
- ❌ Date of birth
- ❌ No privacy controls
- ❌ No distinction between "viewing your own profile" vs "viewing others' profiles"

**This is a security vulnerability!** When viewing another user's profile, you shouldn't see their email, phone, or birthdate.

---

## Recommended Solution

### Option 1: Consolidate to ONE Endpoint (RECOMMENDED)

**Keep**: `/api/v1/profiles/{userId}` (more intuitive for profile viewing)  
**Remove**: `/api/v1/users/{userId}` (or make it internal-only)

**Redesign Profile API**:

```java
// Public profile view (what others see)
GET /api/v1/profiles/{userId}
Returns: {
    id, username, displayName, avatarUrl, bio, 
    postsCount, followersCount, followingCount
    // NO email, phone, birthday
}

// Your own profile (authenticated user viewing their data)
GET /api/v1/profiles/me
Returns: {
    // All fields including email, phone, settings
}

// Update your profile
PUT /api/v1/profiles/me
Body: { bio, avatarUrl, displayName, ... }
```

**Keep Users API for Admin Only**:
```java
// Admin operations (internal/admin access only)
GET    /api/v1/users          // List all users (admin)
POST   /api/v1/users          // Create user (registration)
DELETE /api/v1/users/{id}     // Delete user (admin)
```

---

### Option 2: Differentiate Their Purposes

If you want to keep both:

**Users API** - Internal/Admin operations:
- Create, delete users
- List all users
- Admin-level access
- Full data exposure (with proper auth)

**Profiles API** - Public user profiles:
- View public profile data ONLY
- Privacy-aware (hide email, phone from others)
- Context-aware (show more to self)
- No create/delete operations

---

## Impact on Postman Collection

### Current Duplication in Collection:

**Users Section**:
- ✅ `GET /api/v1/users/{userId}` - Get User
- ✅ `PUT /api/v1/users/{userId}` - Update User

**Profiles Section**:
- ✅ `GET /api/v1/profiles/{userId}` - Get Profile by ID
- ✅ `PUT /api/v1/profiles/{userId}` - Update Profile

**These are 100% functionally duplicate!**

---

## Action Items

### Immediate (Security Fix):
1. ✅ **Add privacy controls** to ProfileResponse
2. ✅ **Hide sensitive data** (email, phone) when viewing other users' profiles
3. ✅ **Add context-aware responses** (me vs. others)

### Short Term (API Cleanup):
1. ✅ **Decide on ONE endpoint** for profile viewing
2. ✅ **Deprecate the duplicate** endpoint
3. ✅ **Update Postman collection** to remove duplicates
4. ✅ **Update frontend** to use single endpoint

### Long Term (Architecture):
1. ✅ **Separate concerns**: Admin vs. Public APIs
2. ✅ **Implement privacy settings** (public/private profile)
3. ✅ **Add role-based access control**
4. ✅ **Document API contracts** clearly

---

## Recommendation

### ⭐ RECOMMENDED APPROACH ⭐

1. **Keep `/api/v1/profiles/*` for public use**
   - Make it privacy-aware
   - Context-sensitive (me vs. others)
   - User-facing

2. **Repurpose `/api/v1/users/*` for admin/internal**
   - Admin operations only
   - Keep create/delete here
   - Add proper auth checks

3. **Update Postman collection**
   - Remove duplicate profile endpoints from Users section
   - Keep profile endpoints in Profiles section
   - Add admin-only flag to Users section

4. **Fix security issues**
   - Add privacy filtering
   - Context-aware responses
   - Proper access controls

---

## Summary

**Your observation is 100% correct!**

- `/api/users/{userId}` and `/api/profiles/{userId}` are **functional duplicates**
- They access the **same data source**
- They return **nearly identical information**
- This creates **API confusion** and **maintenance overhead**
- It also exposes **security vulnerabilities** (no privacy controls)

**Action Required**: Consolidate or clearly differentiate these endpoints to avoid confusion and improve security.

---

## Files Affected

- `user-service/src/main/java/com/pm/userservice/domain/user/UserController.java`
- `user-service/src/main/java/com/pm/userservice/domain/profile/ProfileController.java`
- `user-service/src/main/java/com/pm/userservice/application/service/ProfileService.java`
- `user-service/postman/User Service.postman_collection.json`

