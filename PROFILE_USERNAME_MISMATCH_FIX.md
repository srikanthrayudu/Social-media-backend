# Profile Username Mismatch Issue

## Problem
User registered with username "Srikanth3" in auth-service, but user-service shows profile username as "user_1766641404149"

## Root Cause Analysis

The username "user_1766641404149" follows a pattern like "user_{timestamp}", which suggests it might be:
1. A fallback/default username generated somewhere
2. Data from a previous registration attempt that didn't sync properly
3. The frontend sending a generated username instead of the actual one

## Investigation Steps

### 1. Check Auth Service Database
```sql
SELECT id, username, email FROM app_user WHERE id = 4;
```
Expected: Should show "Srikanth3"

### 2. Check User Service Database
```sql
SELECT id, username, email, name FROM users WHERE id = 4;
```
Expected: Should match auth service, but currently shows "user_1766641404149"

### 3. Check Auth Service Logs
Look for webhook sending logs:
```bash
# Check auth-service logs for user registration
cd /home/srikanth-r/Desktop/social-media-backend/auth-service
mvn spring-boot:run | grep -i "syncing user\|webhook"
```

Look for messages like:
- "🔄 Syncing user to User Service via webhook"
- "✅ User registration webhook sent successfully"

### 4. Check User Service Webhook Receiver Logs
```bash
# Check user-service logs for webhook reception
cd /home/srikanth-r/Desktop/social-media-backend/user-service  
mvn spring-boot:run | grep -i "processing USER_REGISTERED\|webhook"
```

Look for:
- "📥 Processing USER_REGISTERED event for user"
- "✅ User {username} successfully created"

## Possible Causes

### Cause 1: Webhook Data Mismatch
The auth-service might be sending the wrong data in the webhook. Check `AuthService.java` line 127:
```java
String displayName = deriveDisplayName(uname);  // This creates "Srikanth 3" from "Srikanth3"
syncUserToUserService(au.getId(), uname, normEmail, displayName);
```

The parameters sent are:
- authUserId: 4
- username: "Srikanth3" ✅
- email: "srikanthdaffodils3@gmail.com" ✅  
- name (display name): "Srikanth 3" ✅

### Cause 2: Old Data in Database
If you registered multiple times, there might be old data with ID=4 that has the wrong username.

### Cause 3: ID Not Being Set
**FIXED**: The `UserService.create()` method wasn't setting the ID from the webhook request.
The fix has been applied to set the ID from auth-service.

## Solution

### Quick Fix: Manual Database Update
If this is test data, you can manually fix it:

```sql
-- Connect to user-service database
UPDATE users 
SET username = 'Srikanth3', 
    name = 'Srikanth 3',
    updated_at = NOW()
WHERE id = 4;
```

### Proper Fix: Re-register or Trigger Webhook

**Option 1: Delete and Re-register**
1. Delete user from both services
2. Register again

```sql
-- In auth-service database
DELETE FROM app_user WHERE id = 4;

-- In user-service database  
DELETE FROM users WHERE id = 4;
```

Then register again through the frontend.

**Option 2: Manual Webhook Trigger**
Create an endpoint to manually sync user data from auth to user service.

## Code Changes Made

### File: `/user-service/src/main/java/com/pm/userservice/application/service/UserService.java`

Added ID setting from the request to ensure auth-service and user-service use the same ID:

```java
@Transactional
public User create(UserDtos.CreateUserRequest request) {
    // ... validation ...
    
    User user = new User();
    
    // ⭐ NEW: Set ID from auth-service to keep them in sync
    if (request.id() != null) {
        user.setId(request.id());
    }
    
    user.setName(request.name());
    user.setEmail(request.email());
    user.setUsername(request.username());
    // ...
}
```

## Testing

After applying the fix:

1. **Rebuild user-service**:
```bash
cd /home/srikanth-r/Desktop/social-media-backend/user-service
mvn clean package -DskipTests
```

2. **Restart user-service**

3. **Register a new user** and verify:
   - Auth service username matches user-service username
   - IDs are synchronized
   - Profile data displays correctly

4. **For existing user (Srikanth3)**: Use the manual database update shown above

## Verification Query

After fix, run this to verify sync:
```sql
-- Should show matching data
SELECT 
    'auth' as source, id, username, email 
FROM auth_service.app_user 
WHERE id = 4
UNION ALL
SELECT 
    'user' as source, id, username, email
FROM user_service.users
WHERE id = 4;
```

Both rows should have identical id, username, and email.

## Date
December 25, 2025

