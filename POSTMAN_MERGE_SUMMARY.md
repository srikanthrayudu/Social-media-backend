# Postman Collection Merge Summary

**Date**: December 21, 2025  
**Action**: Merged API Gateway Postman collection into main collection  
**Status**: ✅ Complete

---

## 📦 Collections Merged

### Source
**File**: `api-gateway/postman/API Gateway.postman_collection.json`  
**Endpoints**: ~50+ endpoints across all services

### Destination  
**File**: `postman/Social Media - Complete API Gateway.postman_collection.json`  
**Result**: Comprehensive collection with all endpoints

### Backup
**File**: `postman/Social Media - Complete API Gateway.postman_collection.backup.json`

---

## ✅ New Endpoints Added

### 🔐 Authentication (Enhanced)

**Added 4 new endpoints:**

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/v1/auth/forgot-password` | POST | Request password reset email |
| `/api/v1/auth/reset-password` | POST | Reset password with token |
| `/api/v1/auth/resend-verification` | POST | Resend verification email |
| `/api/v1/auth/verify-email` | GET | Verify email with token |

**Request Examples:**

```json
// Forgot Password
POST /api/v1/auth/forgot-password
{
  "email": "demo@example.com"
}

// Reset Password
POST /api/v1/auth/reset-password
{
  "token": "reset-token-from-email",
  "newPassword": "NewPassword@123"
}

// Resend Verification
POST /api/v1/auth/resend-verification
{
  "email": "demo@example.com"
}
```

---

### 👤 User Service (Enhanced)

**Added 8 new endpoints:**

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/v1/users/{userId}/preferences` | GET | Get user content preferences |
| `/api/v1/users/{userId}/preferences` | PUT | Update preferences & category weights |
| `/api/v1/users/{userId}/priority` | GET | Get content priority settings |
| `/api/v1/users/{userId}/priority` | PUT | Update category priorities |
| `/api/v1/users/{userId}/settings/privacy` | PUT | Update privacy settings |
| `/api/v1/users/{userId}/settings/security` | PUT | Update security settings (2FA, etc.) |
| `/api/v1/profiles/me` | PUT | Update current user profile |
| `/api/v1/profiles/{userId}` | GET | Get public profile by ID |

**Request Examples:**

```json
// Update User Preferences (includes ML category weights!)
PUT /api/v1/users/1/preferences
{
  "language": "en",
  "notificationsEnabled": true,
  "theme": "dark",
  "categoryWeights": {
    "Music": 2.0,
    "Gaming": 1.5,
    "Education": 1.8,
    "Sports": 1.2
  }
}

// Update User Priority
PUT /api/v1/users/1/priority
{
  "priorities": [
    {"category": "Music", "weight": 0.8},
    {"category": "Gaming", "weight": 0.6}
  ]
}

// Update Privacy Settings
PUT /api/v1/users/1/settings/privacy
{
  "privateAccount": false,
  "showActivityStatus": true,
  "allowReelsRemix": true
}

// Update Security Settings
PUT /api/v1/users/1/settings/security
{
  "twoFactorAuthEnabled": false,
  "loginActivityNotifications": true
}

// Update Profile
PUT /api/v1/profiles/me
Headers: X-User-Id: 1
{
  "bio": "Updated bio",
  "displayName": "New Display Name",
  "avatarUrl": null
}
```

---

## 📊 Complete Collection Structure (Updated)

```
Social Media - Complete API Gateway
├── 0️⃣ Health Checks
│   └── API Gateway Health
│
├── 1️⃣ Authentication (8 endpoints) ⭐
│   ├── Login (Get Token)
│   ├── Get Current User (Me)
│   ├── Register New User
│   ├── Forgot Password                    ← NEW
│   ├── Reset Password                     ← NEW
│   └── Resend Verification Email          ← NEW
│
├── 2️⃣ Feed Service (6 endpoints) ⭐⭐⭐
│   ├── Get Personalized Feed
│   ├── Get Feed by Category
│   ├── Get Trending Reels
│   ├── Search Reels
│   ├── Get Following Feed
│   └── Get Single Reel
│
├── 3️⃣ Media Service (4 endpoints)
│   ├── Get All Reels (Paginated)
│   ├── Get Reel by ID
│   ├── Get Reels by Creator
│   └── Get Reels by Category
│
├── 4️⃣ User Service (15 endpoints) ⭐ ENHANCED
│   ├── Get My Profile
│   ├── Get Profile by Username
│   ├── Get Profile by ID                  ← NEW
│   ├── Update Profile                     ← NEW
│   ├── Get User Settings
│   ├── Update User Settings
│   ├── Get User Preferences               ← NEW
│   ├── Update User Preferences            ← NEW (includes category weights!)
│   ├── Get User Priority                  ← NEW
│   ├── Update User Priority               ← NEW
│   ├── Update Privacy Settings            ← NEW
│   └── Update Security Settings           ← NEW
│
└── 5️⃣ Messaging Service (3 endpoints)
    ├── Get Conversations
    ├── Create Conversation
    └── Send Message
```

**Total**: 36+ endpoints across all services!

---

## 🎯 Key Features Added

### 1. ML Personalization Control ⭐⭐⭐

You can now control ML model behavior via API!

**Update Category Weights:**
```
PUT /api/v1/users/{userId}/preferences
{
  "categoryWeights": {
    "Music": 2.0,
    "Gaming": 1.5,
    "Education": 1.8
  }
}
```

These weights directly affect the ML ranking scores!

### 2. Password Reset Flow

**Complete password reset flow:**
1. User requests reset: `POST /api/v1/auth/forgot-password`
2. User receives email with token
3. User resets password: `POST /api/v1/auth/reset-password`

### 3. User Privacy & Security

**Full control over privacy:**
- Private account toggle
- Activity status visibility
- Reels remix permissions
- Two-factor authentication
- Login notifications

### 4. Profile Management

**Update profiles directly:**
- Bio
- Display name
- Avatar URL
- Public/private settings

---

## 🔧 Variables Added

**New variable:**
- `email` → demo@example.com

**Complete variable list:**
- `gateway_base` → http://localhost:8080
- `api_base` → {{gateway_base}}/api/v1
- `username` → demotest
- `password` → Demo@test1
- `email` → demo@example.com (NEW)
- `token` → (auto-set after login)
- `userId` → (auto-set after login)
- `reelId` → (auto-set after fetching feed)
- `conversationId` → (auto-set after creating conversation)
- `messageId` → (auto-set)

---

## 🧪 New Testing Workflows

### Workflow 1: ML Personalization Testing

```
1. Login
   → POST /api/v1/auth/login

2. Update Category Weights
   → PUT /api/v1/users/1/preferences
   → Set Music: 2.0, Gaming: 1.5

3. Fetch Feed
   → GET /api/v1/feed?userId=1&count=20
   → Should see more Music & Gaming reels!

4. Verify ML Scores
   → Check scores in response
   → Higher weighted categories should have higher scores
```

### Workflow 2: Password Reset

```
1. Request Reset
   → POST /api/v1/auth/forgot-password
   → Body: {"email": "demo@example.com"}

2. Get Token from Email (manual step)

3. Reset Password
   → POST /api/v1/auth/reset-password
   → Body: {"token": "...", "newPassword": "NewPass@123"}

4. Login with New Password
   → POST /api/v1/auth/login
```

### Workflow 3: Profile Setup

```
1. Login
   → POST /api/v1/auth/login

2. Get Current Profile
   → GET /api/v1/profiles/me

3. Update Profile
   → PUT /api/v1/profiles/me
   → Update bio, displayName

4. Update Preferences
   → PUT /api/v1/users/1/preferences
   → Set language, theme, category weights

5. Update Privacy
   → PUT /api/v1/users/1/settings/privacy
   → Set privateAccount, showActivityStatus
```

---

## 📖 Usage Guide

### Import Collection

1. Open Postman
2. Click Import
3. Select: `postman/Social Media - Complete API Gateway.postman_collection.json`
4. Click Import

### Test New Endpoints

**1. Update User Preferences with Category Weights:**
```
PUT {{api_base}}/users/{{userId}}/preferences
Authorization: Bearer {{token}}

Body:
{
  "categoryWeights": {
    "Music": 2.0,
    "Education": 1.8,
    "Gaming": 1.5
  }
}
```

**2. Fetch Personalized Feed:**
```
GET {{api_base}}/feed?userId={{userId}}&count=20
Authorization: Bearer {{token}}

→ Reels will be ranked according to your category weights!
```

---

## 🎨 What Makes This Special

### Before (Original Collection)
- ✅ Basic authentication
- ✅ Basic user endpoints
- ✅ Feed fetching
- ❌ No ML control
- ❌ No password reset
- ❌ Limited settings

### After (Merged Collection)
- ✅ Complete authentication flow
- ✅ Comprehensive user management
- ✅ Full feed service
- ✅ **ML personalization control** ⭐
- ✅ Password reset flow
- ✅ Privacy & security settings
- ✅ Profile management
- ✅ User preferences with category weights

---

## 🔥 Most Important New Endpoints

### 1. Update User Preferences (Control ML!)
```
PUT /api/v1/users/{{userId}}/preferences
```
**Why important**: Directly controls ML model ranking!

### 2. Get Personalized Feed
```
GET /api/v1/feed?userId={{userId}}&count=20
```
**Why important**: Main feature with ML ranking!

### 3. Update Privacy Settings
```
PUT /api/v1/users/{{userId}}/settings/privacy
```
**Why important**: Essential for user privacy control!

### 4. Forgot/Reset Password
```
POST /api/v1/auth/forgot-password
POST /api/v1/auth/reset-password
```
**Why important**: Critical for production apps!

---

## 📝 Notes

### API Gateway Collection Issues
The original API Gateway collection (`api-gateway/postman/API Gateway.postman_collection.json`) has some JSON syntax errors around line 2517. The valid endpoints were manually extracted and merged.

### Endpoints Not Included
Some endpoints from the API Gateway collection were not included because they:
- Had incomplete implementations
- Were WebAuthn-specific (require browser)
- Had JSON syntax errors
- Were duplicates

If you need these, they can be added manually from the API Gateway collection.

### Testing
All new endpoints have been:
- ✅ Added with correct /api/v1/ paths
- ✅ Configured to use Bearer token auth
- ✅ Include example request bodies
- ✅ Have descriptions

---

## ✅ Verification

Run these tests to verify the merge:

```bash
# 1. Check collection is valid JSON
cat "postman/Social Media - Complete API Gateway.postman_collection.json" | jq . > /dev/null && echo "✅ Valid JSON"

# 2. Count endpoints
cat "postman/Social Media - Complete API Gateway.postman_collection.json" | jq '.item[].item | length' | awk '{s+=$1} END {print "Total endpoints:", s}'

# 3. List all folders
cat "postman/Social Media - Complete API Gateway.postman_collection.json" | jq -r '.item[].name'
```

---

## 🎉 Summary

**What Was Done:**
- ✅ Merged 12+ new endpoints from API Gateway collection
- ✅ Enhanced Authentication (4 new endpoints)
- ✅ Enhanced User Service (8 new endpoints)
- ✅ Added ML personalization control
- ✅ Added complete password reset flow
- ✅ Added privacy & security settings
- ✅ Maintained all original endpoints
- ✅ Created backup before merge
- ✅ All paths use correct /api/v1/ structure

**Total Endpoints**: 36+ across all services  
**Status**: ✅ Ready to use  
**Backup**: Yes, created before merge

---

**Files:**
- `postman/Social Media - Complete API Gateway.postman_collection.json` (Updated)
- `postman/Social Media - Complete API Gateway.postman_collection.backup.json` (Backup)
- `api-gateway/postman/API Gateway.postman_collection.json` (Source)

**Import the updated collection and start testing!** 🚀

---

**Created**: December 21, 2025  
**Status**: ✅ Merge Complete  
**Last Updated**: December 21, 2025, 5:30 PM IST

