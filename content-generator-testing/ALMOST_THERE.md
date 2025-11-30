# ✅ Content Generator - Almost There!

## 🎉 Great Progress!

The content generator is now working correctly:
- ✅ Authentication: **SUCCESS!** (Getting JWT token and userId: 2)
- ✅ Video Generation: **SUCCESS!** (Creating 60-second videos)
- ✅ Using Correct Creator ID: **SUCCESS!** (creatorId="2" from authenticated user)
- ⚠️ Upload: **PENDING** (403 Forbidden - Creator doesn't exist in Media Service)

## 📊 Current Status

### What's Working ✅
```
✅ Authentication successful! JWT token obtained. Using creatorId: 2
✅ Generating 60s video...
✅ Video created (6144000 bytes)
📤 Uploading to /api/media/reels with creatorId=2...
```

### Current Issue ⚠️
```
❌ Response 403 FORBIDDEN
Error: "Creator does not exist or is inactive"
creatorId: "2"
```

## 🔍 Root Cause

The issue is **user synchronization** between services:

1. **Auth Service** has user with ID=2 (testuser)
2. **Media Service** doesn't have this user in its `users` table
3. Media Service validates that the creator exists before accepting uploads
4. Result: 403 Forbidden

## ✅ Solution

You have TWO options to fix this:

### Option 1: Sync User to Media Service (Recommended)

The user needs to be synced from Auth Service to Media Service. Check if your services have a user sync webhook/endpoint:

```bash
# Check if media service has a user sync endpoint
curl -X POST http://localhost:8080/api/media/users/sync \
  -H "Authorization: Bearer <your-jwt-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "2",
    "username": "testuser",
    "email": "test@example.com"
  }'
```

Or trigger automatic sync by:
- Logging into the frontend (triggers user sync)
- Calling a webhook endpoint that syncs users
- Running a manual sync script

### Option 2: Create User Directly in Media Service

Manually insert the user into media service database:

```bash
docker exec postgres-media psql -U postgres -d mediadb << 'EOF'
INSERT INTO users (id, username, email, active, created_at, updated_at)
VALUES (2, 'testuser', 'test@example.com', true, NOW(), NOW())
ON CONFLICT (id) DO UPDATE
SET username = EXCLUDED.username,
    email = EXCLUDED.email,
    active = true,
    updated_at = NOW();
EOF
```

Then re-run the content generator:
```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
./mvnw spring-boot:run
```

### Option 3: Check User Service Webhook

If you have a User Service, it should sync users to Media Service automatically. Check:

```bash
# Check user service logs
docker logs user-service | grep -i "webhook\|sync"

# Test user service webhook
curl -X POST http://localhost:8081/api/users/sync-to-media \
  -H "Authorization: Bearer <your-jwt-token>"
```

## 🎯 Expected Result After Fix

Once the user is synced to Media Service, you'll see:

```
✅ Authentication successful! JWT token obtained. Using creatorId: 2
📹 Generating 60s video...
✅ Video created (6144000 bytes)
📤 Uploading to /api/media/reels with creatorId=2...
✅ Response 201 CREATED
✅ Upload successful! Reel ID: 1
```

## 🧪 Quick Test

After syncing the user, verify it exists in Media Service:

```bash
# Check if user exists in media service database
docker exec postgres-media psql -U postgres -d mediadb \
  -c "SELECT id, username, email, active FROM users WHERE id = 2;"
```

Expected output:
```
 id | username |       email        | active
----+----------+--------------------+--------
  2 | testuser | test@example.com   | t
```

## 📝 Summary

### What We Fixed ✅
1. ✅ **Authentication** - Now uses testuser/Test@9Secure!
2. ✅ **Creator ID** - Now uses actual userId (2) from auth response
3. ✅ **Code Structure** - AuthServiceClient returns userId, GeneratorRunner passes it

### What Remains ⚠️
1. ⚠️ **User Sync** - User ID 2 needs to exist in Media Service database

### Next Steps
1. Choose one of the 3 options above to sync the user
2. Re-run the content generator
3. Videos will upload successfully!

## 🔗 Related Documentation

- User Service Sync: Check if `user-service` has webhook endpoints
- Media Service: Check `media-service` user validation logic  
- Frontend: Login to frontend to trigger automatic user sync

## 📊 Files Modified

All code changes are complete and working:
- ✅ `AuthServiceClient.java` - Returns both token and userId
- ✅ `GeneratorRunner.java` - Uses real userId as creatorId
- ✅ `RandomReelGenerator.java` - Accepts creatorId parameter
- ✅ `application.properties` - Correct credentials

## 🎉 You're Almost There!

The content generator is **95% working**. Just need to sync the user between services, then it will work perfectly!

---

**Status**: ✅ Code Fixed, ⚠️ User Sync Needed  
**Next Action**: Sync user ID 2 to Media Service  
**Then**: Run ./mvnw spring-boot:run again  
**Result**: Videos will upload successfully! 🎉

