# Postman Collection - Final Updates

**Date**: December 21, 2025  
**Status**: ✅ All Updates Complete

---

## ✅ Updates Applied

### 1. Token Made Shareable in Environment ✅

**File**: `Social Media - E2E via API Gateway.local.postman_environment.json`

**Change**:
```json
// Before (secret - not shareable)
{ "key": "token", "value": "", "type": "secret", "enabled": true }

// After (default - shareable)
{ "key": "token", "value": "", "type": "default", "enabled": true }
```

**Benefit**:
- Token can now be shared across team
- Visible in exported collections
- Easier to debug authentication issues

---

### 2. Upload Reel Endpoint Added ✅

**Location**: `3️⃣ Media Service → Upload Reel` (First endpoint)

**Request**:
```
POST {{api_base}}/media/reels/upload
Headers:
  Authorization: Bearer {{token}}
  X-User-Id: {{userId}}

Body: form-data
  video:       [Select File]         ← Your video file
  title:       "My Awesome Reel"
  description: "Check out my reel!"
  category:    "Music"
  hashtags:    "music,fun,awesome"
```

**How to Use in Postman**:
1. Expand `3️⃣ Media Service`
2. Click `Upload Reel`
3. In Body tab (form-data):
   - Click on `video` field
   - Click `Select Files` button
   - Choose your video file (MP4, MOV, AVI, etc.)
   - Fill in title, category, etc.
4. Click `Send`

**Response (201 Created)**:
```json
{
  "id": "123",
  "title": "My Awesome Reel",
  "category": "Music",
  "videoUrl": "http://minio:9000/media-files/media/123/video.mp4",
  "thumbnailUrl": "http://minio:9000/media-files/thumbs/123/thumb.jpg",
  "creatorId": "1"
}
```

**Supported Categories**:
- Music
- Gaming
- Education
- Sports
- Comedy
- News
- Food
- Travel
- Fitness
- Fashion
- Art
- Business
- Lifestyle
- Entertainment
- Tech

**Auto-Save**:
- Reel ID automatically saved to `{{reelId}}` variable
- Can be used in other requests

---

### 3. User Preferences Endpoint - Known Issue ⚠️

**Endpoint**: `GET {{api_base}}/users/{{userId}}/preferences`

**Error**:
```json
{
    "status": 500,
    "message": "An unexpected error occurred: Cannot serialize",
    "timestamp": "2025-12-21T11:29:50.398824809Z"
}
```

**Root Cause**:
The endpoint exists and works in the backend, but there's a serialization issue with the `Instant` timestamp field in the response.

**Workaround - Use Alternative Endpoint**:

Instead of:
```
GET /api/v1/users/{userId}/preferences
```

Use the category weights endpoint:
```
GET /api/v1/users/{userId}/preferences/categories
```

**Working Request**:
```
GET {{api_base}}/users/{{userId}}/preferences/categories
Authorization: Bearer {{token}}
```

**Response (200 OK)**:
```json
{
  "Music": 2.0,
  "Education": 1.8,
  "Gaming": 1.5,
  "Sports": 1.2,
  "Comedy": 1.3,
  ...
}
```

**Update Preferences** (This works fine):
```
PUT {{api_base}}/users/{{userId}}/preferences
Authorization: Bearer {{token}}

Body:
{
  "language": "en",
  "notificationsEnabled": true,
  "theme": "dark",
  "categoryWeights": {
    "Music": 2.0,
    "Gaming": 1.5,
    "Education": 1.8
  }
}
```

**Note**: The PUT request works fine, only the GET has serialization issues.

---

## 📊 Updated Collection Structure

```
Social Media - Complete API Gateway
├── 0️⃣ Health Checks (1)
├── 1️⃣ Authentication (6)
├── 2️⃣ Feed Service (6)
├── 3️⃣ Media Service (5) ⬆️ +1 NEW
│   ├── Upload Reel                    ← NEW! ⭐
│   ├── Get All Reels (Paginated)
│   ├── Get Reel by ID
│   ├── Get Reels by Creator
│   └── Get Reels by Category
├── 4️⃣ User Service (12)
│   ├── Get My Profile
│   ├── Get Profile by Username
│   ├── Get User Settings
│   ├── Update User Settings
│   ├── Get User Preferences          ⚠️ Has serialization issue
│   ├── Update User Preferences       ✅ Works fine
│   ├── Get Category Weights          ✅ Use this instead!
│   ├── Update Category Weights
│   ├── Get User Priority
│   ├── Update User Priority
│   ├── Update Privacy Settings
│   └── Update Security Settings
└── 5️⃣ Messaging Service (4)
    ├── Get Conversations
    ├── Create Conversation
    ├── Create Group Conversation
    └── Send Message
```

**Total**: 38 endpoints (was 37)

---

## 🎯 Upload Reel - Detailed Guide

### Step-by-Step in Postman

**1. Select the Request**:
```
3️⃣ Media Service → Upload Reel
```

**2. Configure Headers** (Auto-configured):
- `Authorization: Bearer {{token}}` (from collection auth)
- `X-User-Id: {{userId}}` (already set)

**3. Select Video File**:
- Go to **Body** tab
- Select **form-data** (already selected)
- Find the `video` row
- Click in the VALUE column
- Click **Select Files** button
- Choose your video file

**4. Fill Metadata**:
- `title`: Give your reel a catchy title
- `description`: (Optional) Describe your reel
- `category`: Choose from supported categories
- `hashtags`: (Optional) Comma-separated tags

**5. Send Request**:
- Click **Send** button
- Wait for upload (may take time for large videos)

**6. Check Response**:
```json
{
  "id": "123",
  "title": "Your Title",
  "videoUrl": "...",
  "thumbnailUrl": "...",
  "creatorId": "1"
}
```

**7. Reel ID Auto-Saved**:
- Check collection variables
- `reelId` = "123"
- Use in other requests

---

## 🎬 Complete Upload Workflow

### Workflow: Create and Share Reel

```
1. Login
   → Run: 1️⃣ Authentication → Login (Get Token)
   → Token saved automatically

2. Upload Reel
   → Run: 3️⃣ Media Service → Upload Reel
   → Select video file
   → Fill metadata
   → Send
   → ReelId saved automatically

3. Verify Upload
   → Run: 3️⃣ Media Service → Get Reel by ID
   → Uses saved {{reelId}}
   → See your uploaded reel

4. Get All Your Reels
   → Run: 3️⃣ Media Service → Get Reels by Creator
   → Uses {{userId}}
   → See all your uploads

5. See in Feed
   → Run: 2️⃣ Feed Service → Get Personalized Feed
   → Your reel should appear in feed!
```

---

## 📋 File Upload Requirements

### Supported Video Formats
- MP4 (recommended)
- MOV
- AVI
- MKV
- WebM

### Recommended Specs
- **Resolution**: 1080p (1920x1080) or 720p (1280x720)
- **Aspect Ratio**: 9:16 (vertical) or 16:9 (horizontal)
- **Duration**: 15-60 seconds (optimal for reels)
- **File Size**: Under 100MB for faster upload
- **Codec**: H.264 or H.265

### What Happens After Upload
1. Video uploaded to MinIO storage
2. Thumbnail auto-generated
3. Media record created in database
4. Reel ID returned
5. Available in feed immediately

---

## 🔧 Environment Variables

### Updated Environment File
**File**: `Social Media - E2E via API Gateway.local.postman_environment.json`

**Variables**:
```json
{
  "gateway_base": "http://localhost:8080",
  "api_base": "{{gateway_base}}/api",
  "api_v1": "{{api_base}}/v1",
  "username": "demotest",
  "password": "Demo@test1",
  "token": "",              ← Now shareable!
  "userId": "1",
  "reelId": "",             ← Auto-filled after upload
  "conversationId": "",
  "messageId": ""
}
```

---

## ⚠️ Known Issues & Workarounds

### Issue 1: User Preferences GET Returns 500

**Problem**:
```
GET /api/v1/users/{userId}/preferences
→ 500 Internal Server Error: Cannot serialize
```

**Workaround**:
Use the category weights endpoint instead:
```
GET /api/v1/users/{userId}/preferences/categories
→ Returns just the category weights (what you need for ML)
```

**Update Still Works**:
```
PUT /api/v1/users/{userId}/preferences
→ Works fine, use this to set preferences
```

### Issue 2: Media URLs Use Internal Hostname

**Problem**:
Response contains `http://minio:9000/...` (won't work in browser)

**Workaround**:
Replace `minio:9000` with `localhost:9000`:
```javascript
// In frontend
const fixedUrl = videoUrl.replace('minio:9000', 'localhost:9000');
```

**Better Solution**:
Add media proxy to API Gateway (future enhancement)

---

## 📖 API Documentation Updates

### New Endpoint: Upload Reel

**URL**: `POST /api/v1/media/reels/upload`

**Headers**:
- `Authorization: Bearer {token}` (required)
- `X-User-Id: {userId}` (required)

**Request Body** (multipart/form-data):
```
video:       file          (required) - Video file
title:       string        (required) - Reel title
description: string        (optional) - Reel description
category:    string        (required) - Category name
hashtags:    string        (optional) - Comma-separated tags
```

**Response (201 Created)**:
```json
{
  "id": string,
  "title": string,
  "description": string,
  "category": string,
  "videoUrl": string,
  "thumbnailUrl": string,
  "creatorId": string,
  "createdAt": timestamp
}
```

**Validation**:
- Video file is required
- Title is required (min 3 chars)
- Category must be valid
- File must be video format

---

### Alternative Endpoint: Get Category Weights Only

**URL**: `GET /api/v1/users/{userId}/preferences/categories`

**Headers**:
- `Authorization: Bearer {token}` (required)

**Response (200 OK)**:
```json
{
  "Music": 2.0,
  "Education": 1.8,
  "Gaming": 1.5,
  "Sports": 1.2,
  ...
}
```

**Use Case**: Get ML personalization weights without full preferences

---

## ✅ Summary

**Updates Applied**:
1. ✅ Token made shareable in environment
2. ✅ Upload Reel endpoint added to Media Service
3. ⚠️ User Preferences GET has known issue (workaround provided)

**New Features**:
- Upload reels with video files
- Auto-save reel ID
- Comprehensive upload workflow
- Category weights alternative endpoint

**Files Updated**:
- `Social Media - Complete API Gateway.postman_collection.json`
- `Social Media - E2E via API Gateway.local.postman_environment.json`

**Action Required**:
- Re-import updated collection in Postman
- Import/update environment file
- Try uploading a test reel!

---

**Status**: ✅ Collection Updated and Ready  
**Total Endpoints**: 38  
**New Endpoints**: 1 (Upload Reel)  
**Last Updated**: December 21, 2025, 5:45 PM IST

