# Postman Collection - Final Version

**Date**: December 21, 2025  
**Status**: ✅ Cleaned and Consolidated

---

## 📦 Files in `/postman` Directory

### 1. Social Media - Complete API Gateway.postman_collection.json
**Size**: 32 KB  
**Type**: Main Collection  
**Status**: ✅ **USE THIS ONE**

**Contains**:
- 36+ endpoints across all services
- Complete authentication flow (login, register, password reset, etc.)
- Full feed service (personalized, category, trending, search)
- Media service (reels CRUD)
- User service (profiles, settings, preferences with ML weights)
- Messaging service (conversations, messages)

**Features**:
- ✅ All correct `/api/v1/` paths
- ✅ Auto-saves token and userId
- ✅ Comprehensive test scripts
- ✅ ML personalization control via preferences
- ✅ Ready for production testing

### 2. Social Media - E2E via API Gateway.local.postman_environment.json
**Size**: 1.4 KB  
**Type**: Environment Configuration (Optional)  
**Status**: ✅ Keep for environment variables

**Contains**:
- Environment-specific variables
- Can be used alongside the collection

---

## 🚀 Quick Start

### Import Collection

1. **Open Postman**
2. **Click Import**
3. **Select**: `postman/Social Media - Complete API Gateway.postman_collection.json`
4. **Click Import**

### (Optional) Import Environment

1. **Click Import** again
2. **Select**: `postman/Social Media - E2E via API Gateway.local.postman_environment.json`
3. **Click Import**
4. **Select environment** from dropdown in top-right

---

## 📋 What Was Removed

### Removed Files (No longer needed):
- ❌ `Social Media - Complete API Gateway.postman_collection.backup.json` (backup)
- ❌ `Social Media - E2E via API Gateway.postman_collection.backup.json` (old backup)
- ❌ `Social Media - E2E via API Gateway.postman_collection.json` (old version, 8KB only)

**Why removed**:
- Backups were temporary and not needed
- Old E2E collection was incomplete (only 8KB vs 32KB complete version)
- Complete collection has all endpoints from both sources merged

---

## 🎯 Collection Structure

```
Social Media - Complete API Gateway (36+ endpoints)
├── 0️⃣ Health Checks (1)
├── 1️⃣ Authentication (6)
│   ├── Login (Get Token) ⭐
│   ├── Get Current User (Me)
│   ├── Register New User
│   ├── Forgot Password
│   ├── Reset Password
│   └── Resend Verification Email
├── 2️⃣ Feed Service (6) ⭐⭐⭐
│   ├── Get Personalized Feed
│   ├── Get Feed by Category
│   ├── Get Trending Reels
│   ├── Search Reels
│   ├── Get Following Feed
│   └── Get Single Reel
├── 3️⃣ Media Service (4)
│   ├── Get All Reels (Paginated)
│   ├── Get Reel by ID
│   ├── Get Reels by Creator
│   └── Get Reels by Category
├── 4️⃣ User Service (12) ⭐
│   ├── Get My Profile
│   ├── Get Profile by Username
│   ├── Get User Settings
│   ├── Update User Settings
│   ├── Get User Preferences (includes category weights!)
│   ├── Update User Preferences (control ML!)
│   ├── Get User Priority
│   ├── Update User Priority
│   ├── Update Privacy Settings
│   ├── Update Security Settings
│   └── Update Profile
└── 5️⃣ Messaging Service (3)
    ├── Get Conversations
    ├── Create Conversation
    └── Send Message
```

---

## 🔧 Variables

**Pre-configured**:
- `gateway_base`: http://localhost:8080
- `api_base`: {{gateway_base}}/api/v1
- `username`: demotest
- `password`: Demo@test1
- `email`: demo@example.com
- `userId`: 1

**Auto-set** (after running requests):
- `token`: JWT token from login
- `userId`: User ID from login
- `reelId`: Reel ID from feed
- `conversationId`: Conversation ID from messaging

---

## 🎯 Key Features

### 1. ML Personalization Control ⭐⭐⭐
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

### 2. Complete Auth Flow
- Login → Get token (auto-saved)
- Register new users
- Password reset flow
- Email verification

### 3. Feed Service
- Personalized feed with ML ranking
- Category filtering
- Trending reels
- Search functionality
- Following feed

### 4. Auto Token Management
- Login automatically saves token
- All requests use Bearer token auth
- No manual copying needed

---

## 📖 Usage Examples

### Example 1: Basic Flow
```
1. Run: 1️⃣ Authentication → Login (Get Token)
   → Token auto-saved to {{token}}

2. Run: 2️⃣ Feed Service → Get Personalized Feed
   → Returns 20 ML-ranked reels

3. Run: 4️⃣ User Service → Get My Profile
   → See user details
```

### Example 2: ML Personalization Test
```
1. Login
2. Update User Preferences (set category weights)
3. Fetch Feed
4. Verify reels match your weights
```

### Example 3: Password Reset
```
1. Forgot Password (send email)
2. Reset Password (with token)
3. Login with new password
```

---

## ✅ Cleanup Summary

**Before**:
- 5 files (84 KB total)
- Multiple backups
- Outdated collections
- Confusing which to use

**After**:
- 2 files (36 KB total)
- 1 main collection (complete)
- 1 environment (optional)
- Clear which to import

**Space Saved**: 48 KB  
**Files Removed**: 3  
**Clarity**: 100% ✅

---

## 🚀 What to Do Next

1. **Import the collection** in Postman
2. **Run Login** to get token
3. **Test endpoints** as needed
4. **Share with team** - single file has everything

---

## 📝 Notes

- **All endpoints use correct `/api/v1/` paths**
- **All requests route through API Gateway (port 8080)**
- **Test scripts validate responses and auto-save variables**
- **Descriptions included for each endpoint**
- **Ready for production testing**

---

## 📁 File Locations

```
/postman/
├── Social Media - Complete API Gateway.postman_collection.json  ← IMPORT THIS
└── Social Media - E2E via API Gateway.local.postman_environment.json (optional)
```

---

**Status**: ✅ Cleaned and Ready  
**Last Updated**: December 21, 2025  
**Total Endpoints**: 36+  
**Collection Size**: 32 KB

