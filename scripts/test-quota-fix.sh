#!/bin/bash
# Test if quota fix is working

echo "🧪 Testing Media Service Quota Fix"
echo "===================================="
echo ""

# Step 1: Get JWT Token
echo "1. Getting JWT token..."
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -z "$TOKEN" ]; then
    echo "❌ Failed to get JWT token"
    exit 1
fi

echo "✅ Got JWT token: ${TOKEN:0:30}..."
echo ""

# Step 2: Create a tiny test file
echo "2. Creating test video file..."
dd if=/dev/zero of=/tmp/test-video.mp4 bs=1024 count=50 2>/dev/null
echo "✅ Created 50KB test file"
echo ""

# Step 3: Try to upload
echo "3. Testing upload to media-service..."
RESPONSE=$(curl -s -w "\n%{http_code}" -X POST http://localhost:8080/api/v1/media/reels \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@/tmp/test-video.mp4" \
  -F "title=Test Upload" \
  -F "description=Testing quota fix" \
  -F "visibility=PUBLIC")

HTTP_CODE=$(echo "$RESPONSE" | tail -n1)
BODY=$(echo "$RESPONSE" | head -n-1)

echo "HTTP Status: $HTTP_CODE"
echo "Response: $BODY"
echo ""

# Step 4: Check result
if [ "$HTTP_CODE" = "201" ] || [ "$HTTP_CODE" = "200" ]; then
    echo "✅ SUCCESS! Upload worked - Quota fix is applied!"
    echo ""
    echo "🎉 You can now run the content generator for 200 reels:"
    echo "   cd content-generator-testing"
    echo "   ./mvnw spring-boot:run"
elif [ "$HTTP_CODE" = "413" ]; then
    echo "❌ FAILED! Still getting 413 Quota Exceeded"
    echo ""
    echo "The quota is: $(echo "$BODY" | grep -o '"quota":"[^"]*')"
    echo ""
    echo "This means the container is still using OLD code."
    echo ""
    echo "Try manual JAR replacement:"
    echo "  cd /home/srikanth-r/Desktop/social-media-backend/media-service"
    echo "  podman cp target/media-service-0.0.1-SNAPSHOT.jar media-service:/app/app.jar"
    echo "  podman restart media-service"
else
    echo "⚠️ Unexpected HTTP status: $HTTP_CODE"
    echo "Response: $BODY"
fi

# Cleanup
rm -f /tmp/test-video.mp4

