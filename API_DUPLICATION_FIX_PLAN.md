# Implementation Plan: Fix Users vs Profiles Duplication

**Date**: December 18, 2025  
**Priority**: HIGH  
**Estimated Time**: 2-3 hours

---

## Goal

Eliminate API duplication between `/api/users/{userId}` and `/api/profiles/{userId}` while maintaining backward compatibility and fixing security issues.

---

## Proposed Architecture

### `/api/v1/profiles/*` - Public Profile API (User-Facing)

**Purpose**: View and manage user profiles (privacy-aware, context-sensitive)

```
GET    /api/v1/profiles/{userId}        # View public profile (filtered data)
GET    /api/v1/profiles/me              # View your own profile (full data)
GET    /api/v1/profiles/username/{name} # Find profile by username
PUT    /api/v1/profiles/me              # Update your profile
```

**Features**:
- ✅ Privacy-aware (hides email, phone from public view)
- ✅ Context-sensitive (shows more to self)
- ✅ User-friendly
- ✅ Mobile-app ready

---

### `/api/v1/users/*` - Admin/Internal API

**Purpose**: User management, admin operations, system functions

```
GET    /api/v1/users                # List all users (admin only)
POST   /api/v1/users                # Create user (registration/admin)
GET    /api/v1/users/{id}           # Get user (admin/internal only)
PUT    /api/v1/users/{id}           # Update user (admin only)
DELETE /api/v1/users/{id}           # Delete user (admin only)
GET    /api/v1/users/email/{email}  # Find by email (internal/auth)
```

**Features**:
- ✅ Admin-only access
- ✅ Full data access (with auth)
- ✅ CRUD operations
- ✅ Internal system use

---

## Implementation Steps

### Step 1: Add Privacy-Aware Profile Responses

Create two DTOs:

**PublicProfileResponse** - What others see:
```java
public record PublicProfileResponse(
    Long id,
    String username,
    String displayName,
    String avatarUrl,
    String bio,
    String pronouns,
    String websiteLink,
    List<String> storyHighlights,
    Long postsCount,
    Long reelsCount,
    Long followersCount,
    Long followingCount,
    Instant createdAt
    // NO email, phone, dateOfBirth
)
```

**PrivateProfileResponse** - What you see (your own profile):
```java
public record PrivateProfileResponse(
    Long id,
    String username,
    String name,
    String email,              // Only visible to self
    String displayName,
    String avatarUrl,
    String bio,
    String pronouns,
    String websiteLink,
    String gender,
    String phoneNumber,        // Only visible to self
    LocalDate dateOfBirth,     // Only visible to self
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

### Step 2: Update ProfileController

```java
@RestController
@RequestMapping("/profiles")
public class ProfileController {

    @GetMapping("/{userId}")
    @Operation(summary = "Get public profile")
    public PublicProfileResponse getProfile(@PathVariable Long userId) {
        return profileService.getPublicProfile(userId);
    }

    @GetMapping("/me")
    @Operation(summary = "Get your own profile (full data)")
    public PrivateProfileResponse getMyProfile(@AuthenticationPrincipal Long currentUserId) {
        return profileService.getPrivateProfile(currentUserId);
    }

    @GetMapping("/username/{username}")
    @Operation(summary = "Get profile by username")
    public PublicProfileResponse getProfileByUsername(@PathVariable String username) {
        return profileService.getPublicProfileByUsername(username);
    }

    @PutMapping("/me")
    @Operation(summary = "Update your profile")
    public PrivateProfileResponse updateMyProfile(
            @AuthenticationPrincipal Long currentUserId,
            @RequestBody ProfileUpdateRequest request) {
        return profileService.updateProfile(currentUserId, request);
    }
}
```

---

### Step 3: Add Admin Security to UserController

```java
@RestController
@RequestMapping("/users")
@PreAuthorize("hasRole('ADMIN')") // Require admin role
public class UserController {

    @GetMapping
    @Operation(summary = "List all users (admin only)")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID (admin only)")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PostMapping
    @PreAuthorize("permitAll()") // Allow registration
    @Operation(summary = "Create user (registration)")
    public ResponseEntity<User> createUser(@Valid @RequestBody User user) {
        User created = userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user (admin only)")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @Valid @RequestBody User user) {
        return ResponseEntity.ok(userService.updateUser(id, user));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user (admin only)")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // Keep these for internal/auth service use
    @GetMapping("/email/{email}")
    @PreAuthorize("hasRole('SYSTEM') or hasRole('ADMIN')")
    @Operation(summary = "Get user by email (internal only)")
    public ResponseEntity<User> getUserByEmail(@PathVariable String email) {
        return ResponseEntity.ok(userService.getUserByEmail(email));
    }

    @GetMapping("/username/{username}")
    @PreAuthorize("hasRole('SYSTEM') or hasRole('ADMIN')")
    @Operation(summary = "Get user by username (internal only)")
    public ResponseEntity<User> getUserByUsername(@PathVariable String username) {
        return ResponseEntity.ok(userService.getUserByUsername(username));
    }
}
```

---

### Step 4: Update ProfileService

```java
@Service
public class ProfileService {

    private final UserRepository userRepository;

    public PublicProfileResponse getPublicProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return toPublicResponse(user);
    }

    public PrivateProfileResponse getPrivateProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return toPrivateResponse(user);
    }

    public PublicProfileResponse getPublicProfileByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return toPublicResponse(user);
    }

    public PrivateProfileResponse updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        
        // Apply updates...
        
        User saved = userRepository.save(user);
        return toPrivateResponse(saved);
    }

    private PublicProfileResponse toPublicResponse(User user) {
        return new PublicProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getAvatarUrl(),
                user.getBio(),
                user.getPronouns(),
                user.getWebsiteLink(),
                user.getStoryHighlights(),
                user.getPostsCount(),
                user.getReelsCount(),
                user.getFollowersCount(),
                user.getFollowingCount(),
                user.getCreatedAt()
        );
    }

    private PrivateProfileResponse toPrivateResponse(User user) {
        return new PrivateProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getEmail(),
                user.getDisplayName(),
                user.getAvatarUrl(),
                user.getBio(),
                user.getPronouns(),
                user.getWebsiteLink(),
                user.getGender(),
                user.getPhoneNumber(),
                user.getDateOfBirth(),
                user.getStoryHighlights(),
                user.getPostsCount(),
                user.getReelsCount(),
                user.getFollowersCount(),
                user.getFollowingCount(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
```

---

### Step 5: Update Postman Collection

**Profiles Section** (User-facing):
```
GET    /api/v1/profiles/{userId}        - View public profile
GET    /api/v1/profiles/me              - View your profile
GET    /api/v1/profiles/username/{name} - Find by username
PUT    /api/v1/profiles/me              - Update your profile
```

**Users Section** (Admin-only):
```
GET    /api/v1/users                    - List all (admin)
POST   /api/v1/users                    - Create user
GET    /api/v1/users/{id}               - Get user (admin)
PUT    /api/v1/users/{id}               - Update user (admin)
DELETE /api/v1/users/{id}               - Delete user (admin)
```

---

## Migration Plan

### Phase 1: Add New Endpoints (Week 1)
- ✅ Add `GET /api/v1/profiles/me`
- ✅ Add `PUT /api/v1/profiles/me`
- ✅ Add privacy-aware responses
- ✅ Keep old endpoints working (backward compatibility)

### Phase 2: Update Clients (Week 2-3)
- ✅ Update frontend to use `/profiles/me`
- ✅ Update mobile apps
- ✅ Update tests
- ✅ Monitor usage metrics

### Phase 3: Deprecate Old Pattern (Week 4)
- ✅ Add deprecation warnings to old endpoints
- ✅ Document migration guide
- ✅ Notify API consumers

### Phase 4: Remove (Month 2)
- ✅ Remove `PUT /api/v1/profiles/{userId}` (use `/me` instead)
- ✅ Add admin auth to `/api/v1/users/*`
- ✅ Update documentation

---

## Benefits

### Security
- ✅ Privacy protection (no email/phone exposure)
- ✅ Context-aware responses
- ✅ Role-based access control

### API Clarity
- ✅ Clear separation: public vs admin
- ✅ No duplication
- ✅ Intuitive naming

### Maintainability
- ✅ Single source of truth
- ✅ Easier to test
- ✅ Less code duplication

### Developer Experience
- ✅ Clear documentation
- ✅ Predictable behavior
- ✅ RESTful design

---

## Testing Checklist

- [ ] Public profile shows limited data
- [ ] Private profile (`/me`) shows all data
- [ ] Non-admin cannot access `/api/v1/users/{id}`
- [ ] Admin can access all user endpoints
- [ ] Update profile only affects current user
- [ ] Privacy fields (email, phone) hidden from public
- [ ] Postman collection updated
- [ ] Frontend integration tested
- [ ] API documentation updated

---

## Timeline

- **Step 1-2**: 2 hours (Add DTOs and update ProfileController)
- **Step 3**: 1 hour (Add admin security to UserController)
- **Step 4**: 1 hour (Update ProfileService)
- **Step 5**: 30 minutes (Update Postman collection)
- **Testing**: 1 hour

**Total**: ~5-6 hours for complete implementation

---

## Files to Modify

1. `ProfileService.java` - Add privacy-aware methods
2. `ProfileController.java` - Add `/me` endpoints
3. `UserController.java` - Add admin security
4. `User Service.postman_collection.json` - Update endpoints
5. `application.yml` - Verify security config
6. `SecurityConfig.java` - Add role checks

---

## Next Steps

Would you like me to:
1. ✅ Implement this solution now?
2. ✅ Start with just the security fixes?
3. ✅ Create a deprecation plan first?

Let me know and I'll proceed with the implementation!

