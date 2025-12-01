# Quick Fix - Content Generator Upload Endpoint

## Issue
Content generator was getting `500 Internal Server Error` when trying to upload reels.

## Root Cause
Wrong endpoint path in configuration:
- ❌ **Wrong:** `/api/v1/media/reels/upload` 
- ✅ **Correct:** `/api/v1/media/reels`

The MediaController has:
```java
@RequestMapping("/v1/media/reels")
public class MediaController {
    
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload(...) {
        // Upload endpoint is at base path: POST /v1/media/reels
    }
}
```

Note: The `/upload/*` endpoints are for **chunked uploads**, not regular uploads.

## Fix Applied
Updated `content-generator-testing/src/main/resources/application.properties`:
```properties
contentgen.path=/api/v1/media/reels
```

## Current Correct Endpoints

### Via API Gateway
- **Upload:** `POST /api/v1/media/reels` (multipart/form-data)
- **Metadata:** `POST /api/v1/media/reels/metadata` (form-urlencoded)
- **Auth:** `POST /api/v1/auth/login`

### Direct Service Calls
- **Upload:** `POST /v1/media/reels`
- **Metadata:** `POST /v1/media/reels/metadata`
- **Auth:** `POST /v1/auth/login`

## Status
✅ Fixed - Ready to run 200 reels

Run with:
```bash
cd content-generator-testing
./mvnw spring-boot:run
```

