# Content Generator Testing - API Endpoint Updates

**Date:** December 20, 2025  
**Status:** ✅ Updated to use v1 API endpoints

## Changes Made

### 1. Authentication Endpoint Updated
**File:** `content-generator-testing/src/main/java/com/pm/contentgeneratortesting/client/AuthServiceClient.java`

- **Old:** `/api/auth/login`
- **New:** `/api/v1/auth/login` (via gateway) or `/v1/auth/login` (direct)

```java
private String buildAuthUrl() {
    String baseUrl = props.isUseGateway()
        ? props.getGatewayBaseUrl()
        : props.getAuthServiceUrl();

    if (props.isUseGateway()) {
        return baseUrl.endsWith("/")
            ? baseUrl + "api/v1/auth/login"
            : baseUrl + "/api/v1/auth/login";
    } else {
        return baseUrl.endsWith("/")
            ? baseUrl + "v1/auth/login"
            : baseUrl + "/v1/auth/login";
    }
}
```

### 2. Media Upload Endpoint Updated
**File:** `content-generator-testing/src/main/resources/application.properties`

- **Old:** `contentgen.path=/api/media/reels`
- **New:** `contentgen.path=/api/v1/media/reels`

### 3. Metadata-Only Upload Endpoint Updated
**File:** `content-generator-testing/src/main/java/com/pm/contentgeneratortesting/client/MediaServiceClient.java`

```java
if (props.isUseGateway()) {
    url = baseUrl + "/api/v1/media/reels/metadata";
} else {
    url = baseUrl + "/v1/media/reels/metadata";
}
```

### 4. Generation Count Set to 200
**File:** `content-generator-testing/src/main/resources/application.properties`

- **Old:** `contentgen.count=100`
- **New:** `contentgen.count=200`

### 5. Shell Script Updated
**File:** `scripts/run-content-generator-via-gateway.sh`

- **Auth Endpoint:** Updated to `/api/v1/auth/login`
- **Media Endpoint:** Updated to `/api/v1/media/reels`

---

## Current Configuration

### application.properties
```properties
contentgen.path=/api/v1/media/reels
contentgen.count=200
contentgen.use-gateway=true
contentgen.gateway-base-url=http://localhost:8080
contentgen.authenticate-first=true
contentgen.auth-service-url=http://localhost:8080
contentgen.auth-username=demotest
contentgen.auth-password=Demo@test1
```

---

## API Endpoints (v1 Standard)

### Auth Service
- **Login:** `POST /api/v1/auth/login`
  - Body: `{"identifier": "username", "password": "password"}`
  - Response: `{"token": "jwt-token", "userId": 1}`

### Media Service
- **Upload Reel:** `POST /api/v1/media/reels`
  - Headers: `Authorization: Bearer {token}`
  - Content-Type: `multipart/form-data`
  - Fields: file, creatorId, title, description, hashtags, tags, categoryBoxes, language, visibility, location

- **Metadata-Only Upload:** `POST /api/v1/media/reels/metadata`
  - Headers: `Authorization: Bearer {token}`
  - Content-Type: `application/x-www-form-urlencoded`
  - Fields: creatorId, title, description, hashtags, tags, categoryBoxes, language, visibility, location, mediaUrl, thumbnailUrl, duration

---

## Running the Content Generator

### Option 1: Using Maven (200 reels)
```bash
cd content-generator-testing
./mvnw spring-boot:run
```

### Option 2: Using Script
```bash
./scripts/run-content-generator-via-gateway.sh
```

### Option 3: Custom Count
```bash
cd content-generator-testing
./mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.count=200"
```

---

## Troubleshooting

### Issue: 308 PERMANENT_REDIRECT
**Cause:** Incorrect API endpoint path  
**Solution:** ✅ Fixed - Now using `/api/v1/auth/login` instead of `/api/auth/login`

### Issue: Authentication Failed
**Possible Causes:**
1. Auth service not running
2. Wrong credentials
3. Gateway routing misconfiguration

**Check:**
```bash
# Verify services are running
docker ps | grep -E "auth-service|api-gateway|media-service"

# Test auth endpoint directly
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'
```

### Issue: Upload Failed
**Check:**
1. JWT token is valid
2. Media service is running
3. MinIO storage is accessible

---

## Expected Output

When running successfully, you should see:
```
✓ Authentication successful! JWT token obtained. Using creatorId: 1
Generating 60s (1.0 minute) test video
Generated 60s test video at: /tmp/test-video-*.mp4
Uploaded reel id=1 title=... language=en visibility=PUBLIC location=...
```

For 200 reels:
- **Total Time:** ~10-15 minutes (with 500ms delay between uploads)
- **Storage:** ~200 video files in MinIO
- **Database:** 200 reel records in media_service database

---

## Status
✅ All endpoints updated to v1 API standard  
✅ Authentication endpoint fixed  
✅ Media upload endpoint updated  
✅ Count set to 200 reels  
✅ Script updated  
🚀 Ready to run

