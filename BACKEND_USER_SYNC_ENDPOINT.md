# User Sync Endpoint Implementation Guide

## 📋 Purpose

Create an admin endpoint to sync all existing users from Auth Service to User Service.

This is a **one-time operation** needed to fix users who registered before the automatic sync was implemented.

---

## 🎯 What This Does

### Problem
- Users registered before November 27, 2025
- Exist in Auth Service but NOT in User Service
- Get 404 errors when trying to edit profile

### Solution
- Admin endpoint: `POST /api/admin/sync-users`
- Fetches all users from Auth Service
- Creates missing users in User Service
- Skips users that already exist
- Returns detailed report

---

## 🔧 Implementation

### Step 1: Create AdminController

**File:** `auth-service/src/main/java/com/pm/authservice/controller/AdminController.java`

```java
package com.pm.authservice.controller;

import com.pm.authservice.client.UserServiceClient;
import com.pm.authservice.model.AppUser;
import com.pm.authservice.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    private final AppUserRepository userRepository;
    private final UserServiceClient userServiceClient;

    public AdminController(AppUserRepository userRepository,
                          UserServiceClient userServiceClient) {
        this.userRepository = userRepository;
        this.userServiceClient = userServiceClient;
    }

    /**
     * Syncs all existing users from Auth Service to User Service.
     * This is a one-time operation for users who registered before automatic sync.
     *
     * @return Summary of sync operation
     */
    @PostMapping("/sync-users")
    public ResponseEntity<?> syncAllUsers() {
        log.info("🔄 Starting user sync for all existing users...");

        List<AppUser> allUsers = userRepository.findAll();
        int total = allUsers.size();
        int synced = 0;
        int failed = 0;
        int skipped = 0;
        List<String> failedUsers = new ArrayList<>();

        for (AppUser user : allUsers) {
            Long authUserId = user.getAuthUser() != null ?
                    user.getAuthUser().getId() : null;

            if (authUserId == null) {
                log.warn("⚠️ User {} has no authUserId, skipping", user.getUsername());
                skipped++;
                continue;
            }

            // Check if user already exists in User Service
            if (userServiceClient.userExists(authUserId)) {
                log.debug("User {} (ID: {}) already exists in User Service, skipping",
                        user.getUsername(), authUserId);
                skipped++;
                continue;
            }

            // Sync user to User Service
            log.info("Syncing user: {} (ID: {})", user.getUsername(), authUserId);
            boolean success = userServiceClient.createUser(
                    user.getUsername(),
                    user.getEmail(),
                    user.getUsername()
            );

            if (success) {
                log.info("✅ Successfully synced user: {}", user.getUsername());
                synced++;
            } else {
                log.error("❌ Failed to sync user: {}", user.getUsername());
                failed++;
                failedUsers.add(user.getUsername());
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "completed");
        result.put("total", total);
        result.put("synced", synced);
        result.put("failed", failed);
        result.put("skipped", skipped);
        result.put("failedUsers", failedUsers);
        result.put("timestamp", Instant.now());

        log.info("✅ User sync completed: synced={}, failed={}, skipped={}, total={}",
                synced, failed, skipped, total);

        return ResponseEntity.ok(result);
    }

    /**
     * Syncs a single user by username.
     * Useful for fixing individual users.
     *
     * @param username The username to sync
     * @return Sync result
     */
    @PostMapping("/sync-user/{username}")
    public ResponseEntity<?> syncUser(@PathVariable String username) {
        log.info("🔄 Syncing single user: {}", username);

        Optional<AppUser> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        AppUser user = userOpt.get();
        Long authUserId = user.getAuthUser() != null ?
                user.getAuthUser().getId() : null;

        if (authUserId == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "User has no authUserId"));
        }

        // Check if already exists
        if (userServiceClient.userExists(authUserId)) {
            return ResponseEntity.ok(Map.of(
                    "status", "skipped",
                    "message", "User already exists in User Service",
                    "username", username
            ));
        }

        // Sync user
        boolean success = userServiceClient.createUser(
                user.getUsername(),
                user.getEmail(),
                user.getUsername()
        );

        if (success) {
            log.info("✅ Successfully synced user: {}", username);
            return ResponseEntity.ok(Map.of(
                    "status", "synced",
                    "message", "User successfully synced to User Service",
                    "username", username
            ));
        } else {
            log.error("❌ Failed to sync user: {}", username);
            return ResponseEntity.status(500)
                    .body(Map.of(
                            "status", "failed",
                            "message", "Failed to sync user to User Service",
                            "username", username
                    ));
        }
    }

    /**
     * Gets sync status and statistics.
     *
     * @return Sync status information
     */
    @GetMapping("/sync-status")
    public ResponseEntity<?> getSyncStatus() {
        List<AppUser> allUsers = userRepository.findAll();
        int total = allUsers.size();
        int synced = 0;
        int notSynced = 0;

        for (AppUser user : allUsers) {
            Long authUserId = user.getAuthUser() != null ?
                    user.getAuthUser().getId() : null;

            if (authUserId == null) {
                continue;
            }

            if (userServiceClient.userExists(authUserId)) {
                synced++;
            } else {
                notSynced++;
            }
        }

        Map<String, Object> status = new LinkedHashMap<>();
        status.put("total", total);
        status.put("synced", synced);
        status.put("notSynced", notSynced);
        status.put("syncPercentage", total > 0 ? (synced * 100.0 / total) : 0);
        status.put("timestamp", Instant.now());

        return ResponseEntity.ok(status);
    }
}
```

---

### Step 2: Security Configuration (Optional but Recommended)

#### Option A: Simple API Key

**Update application.properties:**
```properties
# Admin API Security
admin.api.key=${ADMIN_API_KEY:change-me-in-production}
```

**Update AdminController:**
```java
@PostMapping("/sync-users")
public ResponseEntity<?> syncAllUsers(
        @RequestHeader(value = "X-Admin-Key", required = false) String adminKey) {
    
    if (adminKey == null || !adminKey.equals(expectedAdminKey)) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Invalid or missing admin key"));
    }
    
    // ... rest of the code ...
}
```

**Usage:**
```bash
curl -X POST http://localhost:8080/api/admin/sync-users \
  -H "X-Admin-Key: your-secret-key"
```

---

#### Option B: JWT-Based Authentication

**Update AdminController:**
```java
@PostMapping("/sync-users")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<?> syncAllUsers(Principal principal) {
    log.info("Admin user {} initiated user sync", principal.getName());
    // ... rest of the code ...
}
```

**Usage:**
```bash
# 1. Login as admin
TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"admin","password":"admin123"}' \
  | jq -r '.token')

# 2. Call sync endpoint
curl -X POST http://localhost:8080/api/admin/sync-users \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🧪 Testing

### Test 1: Check Sync Status (Before)

```bash
curl http://localhost:8080/api/admin/sync-status

# Response:
# {
#   "total": 150,
#   "synced": 20,
#   "notSynced": 130,
#   "syncPercentage": 13.33,
#   "timestamp": "2025-11-27T10:00:00Z"
# }
```

### Test 2: Sync All Users

```bash
curl -X POST http://localhost:8080/api/admin/sync-users

# Response:
# {
#   "status": "completed",
#   "total": 150,
#   "synced": 125,
#   "failed": 5,
#   "skipped": 20,
#   "failedUsers": ["user1", "user2", "user3", "user4", "user5"],
#   "timestamp": "2025-11-27T10:05:00Z"
# }
```

### Test 3: Check Sync Status (After)

```bash
curl http://localhost:8080/api/admin/sync-status

# Response:
# {
#   "total": 150,
#   "synced": 145,
#   "notSynced": 5,
#   "syncPercentage": 96.67,
#   "timestamp": "2025-11-27T10:10:00Z"
# }
```

### Test 4: Sync Single User

```bash
curl -X POST http://localhost:8080/api/admin/sync-user/johndoe

# Response:
# {
#   "status": "synced",
#   "message": "User successfully synced to User Service",
#   "username": "johndoe"
# }
```

### Test 5: Sync Already Synced User

```bash
curl -X POST http://localhost:8080/api/admin/sync-user/johndoe

# Response:
# {
#   "status": "skipped",
#   "message": "User already exists in User Service",
#   "username": "johndoe"
# }
```

---

## 📊 Expected Results

### Logs (Successful Sync)

```
INFO: 🔄 Starting user sync for all existing users...
INFO: Syncing user: alice (ID: 1)
INFO: ✅ Successfully synced user: alice
INFO: User bob (ID: 2) already exists in User Service, skipping
INFO: Syncing user: charlie (ID: 3)
INFO: ✅ Successfully synced user: charlie
ERROR: ❌ Failed to sync user: dave
INFO: ✅ User sync completed: synced=125, failed=5, skipped=20, total=150
```

### Response Breakdown

```json
{
  "status": "completed",
  "total": 150,           // Total users in Auth Service
  "synced": 125,          // Newly synced users
  "failed": 5,            // Failed to sync (User Service down?)
  "skipped": 20,          // Already existed in User Service
  "failedUsers": [
    "user1",
    "user2",
    "user3",
    "user4",
    "user5"
  ],
  "timestamp": "2025-11-27T10:05:00Z"
}
```

---

## 🔄 Retry Failed Users

If some users failed, you can retry them individually:

```bash
# Retry failed users one by one
for user in user1 user2 user3 user4 user5; do
  echo "Retrying $user..."
  curl -X POST http://localhost:8080/api/admin/sync-user/$user
  echo ""
done
```

Or create a batch retry script:

```bash
#!/bin/bash
# retry-failed-users.sh

FAILED_USERS=(user1 user2 user3 user4 user5)

echo "Retrying ${#FAILED_USERS[@]} failed users..."

for user in "${FAILED_USERS[@]}"; do
  echo "Syncing $user..."
  
  RESPONSE=$(curl -s -X POST http://localhost:8080/api/admin/sync-user/$user)
  STATUS=$(echo $RESPONSE | jq -r '.status')
  
  if [ "$STATUS" == "synced" ]; then
    echo "✅ $user synced successfully"
  else
    echo "❌ $user failed"
  fi
  
  sleep 1
done

echo "Retry completed!"
```

---

## 📈 Monitoring

### Create a Scheduled Job (Optional)

If you want to continuously sync missing users:

```java
@Component
@ConditionalOnProperty(name = "admin.sync.scheduled.enabled", havingValue = "true")
public class UserSyncScheduler {

    private static final Logger log = LoggerFactory.getLogger(UserSyncScheduler.class);

    private final AppUserRepository userRepository;
    private final UserServiceClient userServiceClient;

    public UserSyncScheduler(AppUserRepository userRepository,
                            UserServiceClient userServiceClient) {
        this.userRepository = userRepository;
        this.userServiceClient = userServiceClient;
    }

    /**
     * Runs every hour to check for and sync missing users.
     */
    @Scheduled(cron = "0 0 * * * *") // Every hour
    public void syncMissingUsers() {
        log.info("🔄 Running scheduled user sync check...");

        List<AppUser> allUsers = userRepository.findAll();
        int synced = 0;

        for (AppUser user : allUsers) {
            Long authUserId = user.getAuthUser() != null ?
                    user.getAuthUser().getId() : null;

            if (authUserId == null) {
                continue;
            }

            // Only sync if doesn't exist
            if (!userServiceClient.userExists(authUserId)) {
                boolean success = userServiceClient.createUser(
                        user.getUsername(),
                        user.getEmail(),
                        user.getUsername()
                );

                if (success) {
                    synced++;
                    log.info("✅ Auto-synced missing user: {}", user.getUsername());
                }
            }
        }

        if (synced > 0) {
            log.info("✅ Scheduled sync completed: {} users synced", synced);
        } else {
            log.debug("No missing users to sync");
        }
    }
}
```

**Enable in application.properties:**
```properties
# Enable scheduled user sync
admin.sync.scheduled.enabled=${ADMIN_SYNC_SCHEDULED_ENABLED:false}
```

---

## 🚀 Deployment Steps

### Step 1: Build and Deploy

```bash
# 1. Add AdminController to auth-service
cd auth-service

# 2. Build
./mvnw clean install

# 3. Restart service
./mvnw spring-boot:run
```

### Step 2: Verify Endpoint

```bash
# Check endpoint is available
curl http://localhost:8080/api/admin/sync-status

# Should return sync status
```

### Step 3: Run Sync

```bash
# Sync all users
curl -X POST http://localhost:8080/api/admin/sync-users

# Monitor logs
tail -f logs/auth-service.log
```

### Step 4: Verify Results

```bash
# 1. Check sync status
curl http://localhost:8080/api/admin/sync-status

# 2. Test with a synced user
# Login and try to edit profile
# Should work without 404 errors
```

---

## 🔐 Production Recommendations

### 1. Add Rate Limiting

```java
@RateLimiter(name = "adminEndpoint")
@PostMapping("/sync-users")
public ResponseEntity<?> syncAllUsers() {
    // ...
}
```

### 2. Add Async Processing

For large datasets:

```java
@Async
@PostMapping("/sync-users")
public CompletableFuture<ResponseEntity<?>> syncAllUsers() {
    // ... sync logic ...
    return CompletableFuture.completedFuture(ResponseEntity.ok(result));
}
```

### 3. Add Progress Tracking

```java
private final Map<String, SyncProgress> activeSyncs = new ConcurrentHashMap<>();

@PostMapping("/sync-users")
public ResponseEntity<?> syncAllUsers() {
    String syncId = UUID.randomUUID().toString();
    
    // Start async sync
    asyncService.syncUsers(syncId);
    
    return ResponseEntity.accepted()
            .body(Map.of("syncId", syncId, "status", "started"));
}

@GetMapping("/sync-users/{syncId}")
public ResponseEntity<?> getSyncProgress(@PathVariable String syncId) {
    SyncProgress progress = activeSyncs.get(syncId);
    if (progress == null) {
        return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(progress);
}
```

### 4. Add Notification

```java
private void notifyAdminOfSyncCompletion(Map<String, Object> result) {
    emailService.sendEmail(
        "admin@example.com",
        "User Sync Completed",
        "Sync results: " + result.toString()
    );
}
```

---

## 📋 Checklist

Before running in production:

- [ ] **Security**: Add API key or JWT authentication
- [ ] **Testing**: Test with small dataset first
- [ ] **Backup**: Backup databases before sync
- [ ] **Monitoring**: Have logs and metrics ready
- [ ] **Communication**: Notify team before running
- [ ] **Rollback Plan**: Have plan if something goes wrong
- [ ] **Maintenance Window**: Run during low-traffic period
- [ ] **Verification**: Plan to verify results after sync

---

## 🐛 Troubleshooting

### Issue: Sync Takes Too Long

**Solution 1: Add Pagination**
```java
int pageSize = 100;
int page = 0;
Page<AppUser> userPage;

do {
    userPage = userRepository.findAll(PageRequest.of(page, pageSize));
    // Process users...
    page++;
} while (userPage.hasNext());
```

**Solution 2: Add Parallel Processing**
```java
allUsers.parallelStream()
    .forEach(user -> {
        // Sync logic...
    });
```

### Issue: User Service Returns 409 Conflict

**Meaning:** User already exists  
**Action:** Skip and continue (this is handled in the code)

### Issue: High Failure Rate

**Check:**
1. Is User Service running?
2. Network connectivity issues?
3. User Service database issues?

**Solution:**
```bash
# Check User Service health
curl http://localhost:8081/actuator/health

# Check User Service logs
docker-compose logs user-service
```

---

## 🎉 Success Criteria

After running sync:

- ✅ 90%+ users synced successfully
- ✅ No critical errors in logs
- ✅ All synced users can edit their profiles
- ✅ Failed users documented and addressed
- ✅ Sync status shows high completion rate

---

## 📚 Next Steps

1. ✅ Run sync for all existing users
2. ✅ Verify Edit Profile works for all users
3. ✅ Document failed users (if any)
4. 📄 Remove browser console workaround from docs
5. 🔄 Consider scheduled sync job for safety
6. 📊 Add monitoring dashboard

---

**Created:** November 27, 2025  
**Purpose:** One-time sync of existing users  
**Status:** Ready to implement  
**Estimated Time:** 15 minutes implementation + sync time

