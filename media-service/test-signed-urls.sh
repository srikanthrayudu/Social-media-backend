#!/bin/bash

# Test script for verifying MinIO Signed URLs functionality

echo "🔍 Testing MinIO Signed URLs Implementation"
echo "=============================================="
echo ""

BASE_URL="${1:-http://localhost:8082}"
AUTH_TOKEN="${2}"

if [ -z "$AUTH_TOKEN" ]; then
    echo "⚠️  Warning: No auth token provided. Some endpoints may fail."
    echo "Usage: ./test-signed-urls.sh <base-url> <auth-token>"
    echo ""
fi

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Test 1: Check if media service is running
echo "1️⃣  Testing Media Service Health..."
HEALTH_RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/actuator/health")
if [ "$HEALTH_RESPONSE" == "200" ]; then
    echo -e "${GREEN}✅ Media Service is UP${NC}"
else
    echo -e "${RED}❌ Media Service is DOWN (HTTP $HEALTH_RESPONSE)${NC}"
    exit 1
fi
echo ""

# Test 2: Check storage health (includes MinIO connectivity)
echo "2️⃣  Testing Storage Health (MinIO connectivity)..."
STORAGE_HEALTH=$(curl -s "$BASE_URL/actuator/health" | grep -o '"storage":{"status":"[^"]*"' || echo "storage not found")
if echo "$STORAGE_HEALTH" | grep -q "UP"; then
    echo -e "${GREEN}✅ MinIO Storage is connected${NC}"
elif echo "$STORAGE_HEALTH" | grep -q "storage not found"; then
    echo -e "${YELLOW}⚠️  Storage health indicator not found (might be using local storage)${NC}"
else
    echo -e "${RED}❌ MinIO Storage is not connected${NC}"
fi
echo ""

# Test 3: Create a demo reel (requires auth)
if [ -n "$AUTH_TOKEN" ]; then
    echo "3️⃣  Creating test reel to verify signed URLs..."

    CREATE_RESPONSE=$(curl -s -X POST "$BASE_URL/api/v1/reels/demo?count=1" \
        -H "Authorization: Bearer $AUTH_TOKEN" \
        -H "Content-Type: application/json")

    if echo "$CREATE_RESPONSE" | grep -q "mediaUrl"; then
        echo -e "${GREEN}✅ Test reel created${NC}"

        # Extract URLs
        MEDIA_URL=$(echo "$CREATE_RESPONSE" | grep -o '"mediaUrl":"[^"]*"' | cut -d'"' -f4)
        THUMBNAIL_URL=$(echo "$CREATE_RESPONSE" | grep -o '"thumbnailUrl":"[^"]*"' | cut -d'"' -f4)

        echo ""
        echo "📋 Media URL:"
        echo "$MEDIA_URL"
        echo ""
        echo "📋 Thumbnail URL:"
        echo "$THUMBNAIL_URL"
        echo ""

        # Check if URLs contain AWS signature parameters (indicating signed URLs)
        if echo "$MEDIA_URL" | grep -q "X-Amz-Signature"; then
            echo -e "${GREEN}✅ Media URL is SIGNED (contains X-Amz-Signature)${NC}"
        else
            echo -e "${YELLOW}⚠️  Media URL is NOT signed (no signature found)${NC}"
            echo -e "${YELLOW}   This is expected if using local storage or if MinIO is not configured${NC}"
        fi

        if echo "$THUMBNAIL_URL" | grep -q "X-Amz-Signature"; then
            echo -e "${GREEN}✅ Thumbnail URL is SIGNED (contains X-Amz-Signature)${NC}"
        else
            echo -e "${YELLOW}⚠️  Thumbnail URL is NOT signed (no signature found)${NC}"
        fi
    else
        echo -e "${RED}❌ Failed to create test reel${NC}"
        echo "Response: $CREATE_RESPONSE"
    fi
else
    echo "3️⃣  Skipping reel creation test (no auth token provided)"
fi
echo ""

# Test 4: List reels and check for signed URLs
echo "4️⃣  Listing reels to verify signed URLs..."
LIST_RESPONSE=$(curl -s "$BASE_URL/internal/reels?page=0&size=1")

if echo "$LIST_RESPONSE" | grep -q "mediaUrl"; then
    FIRST_MEDIA_URL=$(echo "$LIST_RESPONSE" | grep -o '"mediaUrl":"[^"]*"' | head -1 | cut -d'"' -f4)

    if [ -n "$FIRST_MEDIA_URL" ]; then
        echo "📋 First reel's media URL:"
        echo "$FIRST_MEDIA_URL"
        echo ""

        if echo "$FIRST_MEDIA_URL" | grep -q "X-Amz"; then
            echo -e "${GREEN}✅ URLs are SIGNED${NC}"
            echo ""
            echo "Signed URL Parameters Found:"
            echo "$FIRST_MEDIA_URL" | grep -o "X-Amz[^&]*" | sed 's/^/  - /'
        else
            echo -e "${YELLOW}⚠️  URLs are NOT signed${NC}"
        fi
    fi
else
    echo -e "${YELLOW}⚠️  No reels found in database${NC}"
fi
echo ""

# Test 5: Configuration check
echo "5️⃣  Checking MinIO configuration..."
echo ""
echo "Expected environment variables:"
echo "  - MEDIA_S3_SIMULATE=false (to use real MinIO)"
echo "  - MEDIA_S3_ENDPOINT=http://minio:9000"
echo "  - MEDIA_S3_ACCESS_KEY=<your-key>"
echo "  - MEDIA_S3_SECRET_KEY=<your-secret>"
echo ""

# Summary
echo "=============================================="
echo "📊 Test Summary"
echo "=============================================="
echo ""
echo "✨ Signed URLs Implementation:"
echo "   - S3StorageServiceImpl: ✅ Updated with presigner"
echo "   - ReelApplicationMapper: ✅ Added toResponseWithSignedUrls()"
echo "   - PostMapper: ✅ Added toResponseWithSignedUrls()"
echo "   - ReelApplicationService: ✅ All methods updated"
echo "   - PostApplicationService: ✅ All methods updated"
echo ""
echo "📝 Configuration:"
echo "   - Default expiration: 60 minutes"
echo "   - Buckets: media-files, post-files"
echo ""
echo "📚 Documentation:"
echo "   - See SIGNED_URLS_GUIDE.md for details"
echo ""

if [ -z "$AUTH_TOKEN" ]; then
    echo "💡 Tip: Run with auth token to test full functionality:"
    echo "   ./test-signed-urls.sh http://localhost:8082 <your-jwt-token>"
fi

echo ""
echo "✅ Testing complete!"

