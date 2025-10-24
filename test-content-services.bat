@echo off
REM Test script for content-generator-testing and content-viewer-testing through API Gateway
echo ========================================
echo Testing Content Services via API Gateway
echo ========================================
echo.

REM Step 1: Register a test user
echo [1] Registering test user...
curl -X POST "http://localhost:8080/api/auth/register" ^
  -H "Content-Type: application/json" ^
  -d "{\"username\": \"testuser\", \"password\": \"Test123!\", \"email\": \"test@example.com\"}"
echo.
echo.

REM Step 2: Login to get JWT token
echo [2] Logging in to get JWT token...
curl -X POST "http://localhost:8080/api/auth/login" ^
  -H "Content-Type: application/json" ^
  -d "{\"identifier\": \"testuser\", \"password\": \"Test123!\"}" ^
  -o login_response.json
echo.
echo.

REM Parse JWT token from response (manual step for now)
echo [3] Please extract the token from login_response.json and set it as TOKEN variable
echo     Example: set TOKEN=your_jwt_token_here
echo.
pause

REM Step 3: Test Feed Service - Get Feed
echo [4] Testing Feed Service - GET /feed...
curl -X GET "http://localhost:8080/feed?userId=testuser&count=5" ^
  -H "Authorization: Bearer %TOKEN%" ^
  -H "Content-Type: application/json"
echo.
echo.

REM Step 4: Test Feed Service - Get Recommendations
echo [5] Testing Feed Service - GET /recommend...
curl -X GET "http://localhost:8080/recommend?userId=testuser&count=5" ^
  -H "Authorization: Bearer %TOKEN%" ^
  -H "Content-Type: application/json"
echo.
echo.

REM Step 5: Test Feed Service - Post Interaction
echo [6] Testing Feed Service - POST /interaction...
curl -X POST "http://localhost:8080/interaction" ^
  -H "Authorization: Bearer %TOKEN%" ^
  -H "Content-Type: application/json" ^
  -d "{\"userId\": \"testuser\", \"reelId\": \"test-reel-1\", \"type\": \"LIKE\", \"value\": 1, \"timestamp\": \"2025-10-29T10:00:00Z\"}"
echo.
echo.

REM Step 6: Test Media Service - Upload Reel (multipart/form-data)
echo [7] Testing Media Service - POST /media/reels...
echo Note: This requires a video file. Skipping for now.
echo To test manually, use:
echo curl -X POST "http://localhost:8080/media/reels" \
echo   -H "Authorization: Bearer YOUR_TOKEN" \
echo   -F "file=@path/to/video.mp4" \
echo   -F "creatorId=testuser" \
echo   -F "title=Test Video" \
echo   -F "description=Test Description"
echo.
echo.

REM Step 7: Test Media Service - Get Reels
echo [8] Testing Media Service - GET /media/reels/creator/{creatorId}...
curl -X GET "http://localhost:8080/media/reels/creator/testuser" ^
  -H "Authorization: Bearer %TOKEN%" ^
  -H "Content-Type: application/json"
echo.
echo.

echo ========================================
echo Testing Complete!
echo ========================================
pause

