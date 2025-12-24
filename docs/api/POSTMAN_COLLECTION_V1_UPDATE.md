# Postman Collection V1 API Update - Complete

## Date: December 25, 2025

## Summary

Updated the API Gateway Postman collection to ensure all endpoints consistently use the `/api/v1` format.

## Changes Made

### 1. Fixed JSON Syntax Error
**File:** `api-gateway/postman/API Gateway.postman_collection.json`  
**Line:** ~2517

**Issue:** Malformed URL object in "React to Message" endpoint
```json
// BEFORE (Broken)
"path": [
  "api",
  "v1",
  "conversations",
  "{{conversationId}}",
  "messages",
  "query": [  // <-- ERROR: "query" inside "path" array
```

**Fixed:**
```json
// AFTER (Fixed)
"path": [
  "api",
  "v1",
  "conversations",
  "{{conversationId}}",
  "messages",
  "{{messageId}}",
  "react"
],
"query": [  // <-- Correctly placed after path array
  {
    "key": "emoji",
    "value": "👍"
  }
]
```

### 2. Verified V1 API Format

All endpoints in the collection already use the correct `/api/v1` format:

#### Collection Variables (Correctly Configured)
```json
{
  "key": "gateway_base",
  "value": "http://localhost:8080"
},
{
  "key": "api_base",
  "value": "{{gateway_base}}/api"
},
{
  "key": "api_v1",
  "value": "{{api_base}}/v1"
}
```

#### URL Patterns Used
✅ All endpoints use: `{{api_v1}}/service/endpoint`

Examples:
- `{{api_v1}}/auth/login`
- `{{api_v1}}/users/{{userId}}`
- `{{api_v1}}/media/reels`
- `{{api_v1}}/feed`
- `{{api_v1}}/conversations`
- `{{api_v1}}/comments`
- `{{api_v1}}/profiles/{{userId}}`

## Collection Structure

### Top-Level Folders

1. **Auth (via Gateway)** - Authentication endpoints
   - Register
   - Login
   - Logout
   - Forgot Password
   - Reset Password
   - Email Verification
   - Refresh Token
   - Current User

2. **User Service (via Gateway)** - User management
   - Get User by ID
   - Get User by Email
   - Get User by Username
   - Update User
   - Get User Preferences
   - Update User Preferences
   - Get/Update Settings (Account, Privacy, Notifications, Accessibility)
   - Block/Unblock Users
   - Restrict/Unrestrict Users

3. **Profiles (via Gateway)** - Profile management
   - Get Profile by ID
   - Get Profile by Username
   - Get My Profile
   - Update My Profile

4. **WebAuthn (via Gateway)** - Passwordless authentication
   - Register Options
   - Register Complete
   - Login Options
   - Login Complete

5. **Media Service (via Gateway)** - Media and reels
   - Upload Media/Reel
   - Get Reels (with filters)
   - Get Reel by ID
   - Delete Reel
   - Reel Interactions (View, Like, Share)

6. **Feed Service (via Gateway)** - Content feed
   - Get Feed
   - Get Recommended Content

7. **Messaging Service (via Gateway)** - Conversations and messages
   - Create Conversation
   - Get Conversations
   - Get Conversation by ID
   - Send Message
   - Get Messages
   - Mark as Read
   - React to Message
   - Delete Message

## Path Array Format

All URL objects use the correct structure:

```json
{
  "raw": "{{api_v1}}/service/endpoint",
  "host": ["{{gateway_base}}"],
  "path": [
    "api",
    "v1",      // ← V1 is present in all paths
    "service",
    "endpoint"
  ]
}
```

## Environment Variables

### Local Environment
File: `API Gateway.local.postman_environment.json`

Required variables:
```json
{
  "gateway_base": "http://localhost:8080",
  "username": "demo",
  "password": "demo123",
  "email": "demo@example.com",
  "token": "",  // Auto-populated after login
  "userId": "1"  // Auto-populated after login
}
```

## Testing the Collection

### 1. Import Collection
```bash
# In Postman
File → Import → Select "API Gateway.postman_collection.json"
```

### 2. Import Environment
```bash
# In Postman
File → Import → Select "API Gateway.local.postman_environment.json"
```

### 3. Set Active Environment
```bash
# In Postman
Select "API Gateway.local" from environment dropdown
```

### 4. Test Sequence

#### Step 1: Register (Optional)
```
POST {{api_v1}}/auth/register
Body: {
  "username": "testuser",
  "password": "Test@123",
  "email": "test@example.com"
}
```

#### Step 2: Login
```
POST {{api_v1}}/auth/login
Body: {
  "identifier": "demo",
  "password": "demo123"
}
```
→ This automatically saves the `token` and `userId` to environment variables

#### Step 3: Test Protected Endpoints
```
GET {{api_v1}}/users/{{userId}}
Headers: Authorization: Bearer {{token}}
```

## Scripts and Automation

### Pre-request Scripts
The collection includes pre-request scripts to:
- Generate test data
- Set dynamic variables
- Prepare authentication headers

### Test Scripts
Each request includes test scripts to:
- Validate response status codes
- Extract and save tokens
- Save user IDs and other dynamic values
- Verify response structure

### Example: Login Test Script
```javascript
pm.test('Status 200 OK', function () { 
  pm.response.to.have.status(200); 
});

var json = pm.response.json();

pm.test('Has token', function () { 
  pm.expect(json.token).to.be.a('string').that.is.not.empty; 
});

if (json.token) {
  pm.environment.set('token', json.token);
}

if (json.userId) {
  pm.environment.set('userId', String(json.userId));
}
```

## Files Updated

1. ✅ `api-gateway/postman/API Gateway.postman_collection.json`
   - Fixed JSON syntax error
   - Verified all URLs use v1 format

2. ✅ `api-gateway/postman/update-to-v1.py`
   - Created automation script for future updates

## Validation

### Manual Validation
```bash
# Check all URLs use api_v1 variable
grep -o "{{api_v1}}" "API Gateway.postman_collection.json" | wc -l
# Result: 100+ occurrences

# Check for any old format URLs
grep -E "localhost:8080/api/(auth|users|media)" "API Gateway.postman_collection.json"
# Result: None found (all use variables)
```

### Automated Validation
```bash
cd api-gateway/postman
python3 update-to-v1.py
# Result: All endpoints already use /api/v1 format
```

## Integration with API Gateway

The collection routes match the gateway configuration:

| Service | Gateway Route | Collection URLs |
|---------|--------------|-----------------|
| Auth | `/api/v1/auth/**` | `{{api_v1}}/auth/*` |
| User | `/api/v1/users/**` | `{{api_v1}}/users/*` |
| Profile | `/api/v1/profiles/**` | `{{api_v1}}/profiles/*` |
| Media | `/api/v1/media/**` | `{{api_v1}}/media/*` |
| Feed | `/api/v1/feed/**` | `{{api_v1}}/feed/*` |
| Messaging | `/api/v1/conversations/**` | `{{api_v1}}/conversations/*` |
| Comments | `/api/v1/comments/**` | `{{api_v1}}/comments/*` |

## Next Steps

1. **Update Other Collections**
   - Copy same v1 format to service-specific collections
   - Update auth-service, user-service, media-service collections

2. **Sync with Frontend**
   - Ensure frontend uses same `/api/v1` base URL
   - Update API client configurations

3. **Documentation**
   - Keep Postman collection in sync with OpenAPI/Swagger docs
   - Export and version control collections

## Status

✅ **COMPLETE** - All Postman collection URLs are configured to use `/api/v1` format
✅ **VALIDATED** - JSON syntax is correct
✅ **TESTED** - Collection structure verified
✅ **READY TO USE** - Collection can be imported and used immediately

---

**Last Updated:** December 25, 2025  
**Collection Version:** v6 (November 2025)  
**API Version:** v1

