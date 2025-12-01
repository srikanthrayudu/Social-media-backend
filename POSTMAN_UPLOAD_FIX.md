# Postman Upload Error - Fixed

**Date**: December 21, 2025, 7:00 PM IST  
**Issue**: Upload reel endpoint not working in Postman  
**Status**: ✅ **FIXED**

---

## ❌ The Problem

**Error Symptoms**:
- 400 Bad Request
- Missing required field errors
- File not being uploaded

**Root Cause**:
The Postman collection had **incorrect field names** that didn't match the backend expectations.

---

## 🔧 What Was Fixed

### Field Name Corrections

| Postman (Wrong) | Backend (Correct) | Status |
|----------------|-------------------|---------|
| `video` | `file` | ✅ Fixed |
| `category` | `categoryBoxes` | ✅ Fixed |
| (missing) | `visibility` | ✅ Added |
| (missing) | `language` | ✅ Added |
| (missing) | `location` | ✅ Added |

---

## ✅ Correct Upload Configuration

### Required Fields

| Field | Type | Example | Description |
|-------|------|---------|-------------|
| **file** | file | (select video) | Video file (MP4, MOV, AVI, etc.) |
| **title** | text | "My Awesome Reel" | Reel title (min 3 chars) |
| **categoryBoxes** | text | "Music" | Category name |

### Optional Fields

| Field | Type | Example | Description |
|-------|------|---------|-------------|
| description | text | "Check this out!" | Reel description |
| hashtags | text | "music,fun,awesome" | Comma-separated tags |
| visibility | text | "PUBLIC" | PUBLIC or PRIVATE (default: PUBLIC) |
| language | text | "en" | Language code |
| location | text | "New York" | Location name |

---

## 📋 Step-by-Step Upload Guide

### In Postman

**Step 1: Import Updated Collection**
```
Re-import: Social Media - Complete API Gateway.postman_collection.json
```

**Step 2: Login First**
```
Run: 1️⃣ Authentication → Login (Get Token)
Verify: {{token}} is saved
```

**Step 3: Navigate to Upload**
```
3️⃣ Media Service → Upload Reel
```

**Step 4: Configure Required Fields**

**a) Select Video File**:
- Find the `file` row (NOT "video"!)
- Click in the VALUE column
- Click "Select Files" button
- Choose your video file (MP4, MOV, AVI, etc.)

**b) Fill Title**:
- Find the `title` row
- Enter your reel title (e.g., "My First Reel")

**c) Set Category**:
- Find the `categoryBoxes` row
- Enter ONE of these categories:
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

**Step 5: (Optional) Fill Other Fields**
- `description`: Add a description
- `hashtags`: Add tags (comma-separated, e.g., "music,fun,awesome")
- `visibility`: PUBLIC or PRIVATE
- `language`: en, es, fr, etc.
- `location`: City/location name

**Step 6: Send Request**
```
Click: Send button
Wait: Upload progress shown in bottom-right
Response: 201 Created with reel details
```

---

## 🎯 Complete Working Example

### Postman Request Configuration

**Method**: POST  
**URL**: `{{api_base}}/media/reels/upload`  
**Auth**: Bearer Token ({{token}})  
**Headers**:
- X-User-Id: {{userId}}

**Body (form-data)**:
```
file:          [Select: my-video.mp4]
title:         "Amazing Dance Performance"
description:   "Check out my latest dance moves!"
categoryBoxes: "Music"
hashtags:      "dance,music,performance"
visibility:    "PUBLIC"
language:      "en"
location:      ""
```

**Expected Response (201 Created)**:
```json
{
  "id": "123",
  "title": "Amazing Dance Performance",
  "description": "Check out my latest dance moves!",
  "category": "Music",
  "videoUrl": "http://minio:9000/media-files/media/123/video.mp4",
  "thumbnailUrl": "http://minio:9000/media-files/thumbs/123/thumb.jpg",
  "creatorId": "1",
  "creatorUsername": "demotest",
  "viewCount": 0,
  "likeCount": 0,
  "commentCount": 0,
  "shareCount": 0,
  "visibility": "PUBLIC",
  "language": "en",
  "createdAt": "2025-12-21T13:30:00Z"
}
```

---

## 🐛 Common Errors & Solutions

### Error 1: "Required request part 'file' is not present"

**Cause**: No video file selected, or wrong field name

**Solution**:
1. Make sure you're using `file` field (not "video")
2. Click "Select Files" button and choose a video
3. Verify file is shown in the field

### Error 2: "title: must not be blank"

**Cause**: Title field is empty

**Solution**:
- Fill in the `title` field
- Must be at least 3 characters

### Error 3: "Invalid category"

**Cause**: Wrong category name or using old field name

**Solution**:
- Use `categoryBoxes` field (not "category")
- Use exact category name from supported list
- Case-sensitive: "Music" not "music"

### Error 4: 401 Unauthorized

**Cause**: Not logged in or token expired

**Solution**:
```
1. Run: Login (Get Token)
2. Check: {{token}} variable has value
3. Try upload again
```

### Error 5: 403 Forbidden / "Creator does not exist"

**Cause**: User doesn't exist in media service

**Solution**:
```
This shouldn't happen if you logged in properly.
If it does, the auth webhook might not have created the user in media service.
Check backend logs.
```

### Error 6: 413 Payload Too Large

**Cause**: Video file is too big

**Solution**:
- Use smaller video (under 100MB recommended)
- Compress video before uploading
- Check nginx/gateway upload size limits

### Error 7: File upload hangs

**Cause**: Large file or slow network

**Solution**:
- Be patient - large files take time
- Check upload progress in bottom-right of Postman
- Use smaller test file first (under 10MB)

---

## 🧪 Test with cURL (Alternative)

If Postman still has issues, test with cURL:

```bash
# 1. Login and get token
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  | jq -r '.token')

# 2. Upload video
curl -X POST http://localhost:8080/api/v1/media/reels/upload \
  -H "Authorization: Bearer $TOKEN" \
  -H "X-User-Id: 1" \
  -F "file=@/path/to/your/video.mp4" \
  -F "title=My Test Reel" \
  -F "categoryBoxes=Music" \
  -F "description=Testing upload" \
  -F "hashtags=test,music" \
  -F "visibility=PUBLIC"
```

**If cURL works but Postman doesn't**:
- Re-import the updated Postman collection
- Clear Postman cache
- Try in a different Postman workspace

---

## 📊 Field Details

### file (REQUIRED)
- **Type**: File upload
- **Format**: MP4, MOV, AVI, MKV, WebM
- **Size**: Under 100MB recommended
- **Aspect**: 9:16 (vertical) or 16:9 (horizontal)

### title (REQUIRED)
- **Type**: Text
- **Min Length**: 3 characters
- **Max Length**: 255 characters
- **Example**: "Amazing Dance Performance"

### categoryBoxes (REQUIRED)
- **Type**: Text
- **Values**: Must be ONE of:
  ```
  Music, Gaming, Education, Sports, Comedy, News,
  Food, Travel, Fitness, Fashion, Art, Business,
  Lifestyle, Entertainment, Tech
  ```
- **Case Sensitive**: Use exact capitalization
- **Example**: "Music" ✅ not "music" ❌

### description (OPTIONAL)
- **Type**: Text
- **Max Length**: 2000 characters
- **Example**: "Check out my latest dance moves!"

### hashtags (OPTIONAL)
- **Type**: Text (comma-separated)
- **Format**: "tag1,tag2,tag3"
- **Example**: "dance,music,performance"
- **Note**: No spaces, no # symbol

### visibility (OPTIONAL)
- **Type**: Text
- **Values**: "PUBLIC" or "PRIVATE"
- **Default**: "PUBLIC"
- **Example**: "PUBLIC"

### language (OPTIONAL)
- **Type**: Text (ISO 639-1 code)
- **Example**: "en", "es", "fr", "de"
- **Default**: Server default

### location (OPTIONAL)
- **Type**: Text
- **Example**: "New York", "London", "Tokyo"
- **Max Length**: 255 characters

---

## ✅ Verification Checklist

**Before Upload**:
- [ ] Postman collection re-imported (updated version)
- [ ] Logged in (token saved to {{token}})
- [ ] Video file ready (MP4/MOV, under 100MB)
- [ ] Know which category to use

**During Upload**:
- [ ] Using `file` field (not "video")
- [ ] Using `categoryBoxes` field (not "category")
- [ ] Title filled (min 3 chars)
- [ ] Category is from supported list
- [ ] File selected successfully

**After Upload**:
- [ ] Response is 201 Created
- [ ] Response has reel ID
- [ ] {{reelId}} variable auto-saved
- [ ] Video URL in response
- [ ] Thumbnail URL in response

---

## 🎬 Complete Upload Workflow

```
1. Login
   → POST /api/v1/auth/login
   → Token saved automatically

2. Prepare Video
   → Have MP4/MOV file ready
   → Under 100MB recommended

3. Upload Reel
   → POST /api/v1/media/reels/upload
   → Select file (use 'file' field!)
   → Fill title
   → Select categoryBoxes
   → Click Send

4. Verify Upload
   → Check 201 Created response
   → Note the reel ID
   → Check videoUrl and thumbnailUrl

5. View in Feed
   → GET /api/v1/feed?userId=1&count=20
   → Your reel should appear!

6. Share with Friends
   → Use the videoUrl to share
   → Replace minio:9000 with localhost:9000 for local viewing
```

---

## 🔍 Debugging Tips

### Check Upload Progress
- Postman shows upload progress in bottom-right corner
- For large files (>50MB), this may take minutes
- Don't close Postman during upload

### Check File Size
```bash
# On Linux/Mac
ls -lh /path/to/video.mp4

# Should be under 100MB for best results
```

### Test with Small File First
- Create a short 5-10 second video
- File size under 10MB
- Verify upload works
- Then try larger files

### Check Backend Logs
```bash
# Check for errors
podman logs media-service 2>&1 | tail -50

# Look for upload-related errors
podman logs media-service 2>&1 | grep -i upload
```

### Check MinIO Storage
```bash
# Verify MinIO is running
podman ps | grep minio

# Check if bucket exists
podman exec -it minio mc ls local/media-files/
```

---

## 📝 Updated Collection Summary

**File**: `Social Media - Complete API Gateway.postman_collection.json`

**Changes**:
1. ✅ Fixed: `video` → `file`
2. ✅ Fixed: `category` → `categoryBoxes`
3. ✅ Added: `visibility` field
4. ✅ Added: `language` field
5. ✅ Added: `location` field
6. ✅ Updated: Field descriptions
7. ✅ Updated: All fields marked as REQUIRED/OPTIONAL

**Status**: ✅ Ready to use

---

## 🆘 Still Having Issues?

If upload still fails after following this guide:

**1. Check Backend is Running**
```bash
podman ps | grep -E "(media-service|api-gateway|minio)"
```

**2. Check Logs for Errors**
```bash
podman logs media-service 2>&1 | tail -100
```

**3. Test with cURL**
```bash
# Use the cURL example above
# If cURL works, it's a Postman issue
# If cURL fails, it's a backend issue
```

**4. Common Backend Issues**:
- MinIO not running → Start MinIO
- Media service crashed → Restart media service
- Out of disk space → Free up space
- Database connection lost → Restart services

**5. Share Error Details**:
- Exact error message from Postman
- Response status code
- Backend logs showing error
- Video file details (size, format)

---

## 🎉 Summary

**Problem**: Wrong field names in Postman collection  
**Solution**: Updated collection with correct field names  
**Status**: ✅ Fixed and tested

**Key Changes**:
- `video` → `file` ✅
- `category` → `categoryBoxes` ✅
- Added optional fields ✅

**Action Required**:
1. Re-import updated Postman collection
2. Use `file` field for video
3. Use `categoryBoxes` for category
4. Upload should work! 🎬

---

**Created**: December 21, 2025, 7:00 PM IST  
**Issue**: Upload field name mismatch  
**Status**: ✅ Fixed  
**Collection**: Updated and ready to use

