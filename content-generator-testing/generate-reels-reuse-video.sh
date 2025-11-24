#!/bin/bash
# Quick Start Script - Generate Reels with Reuse Video URL Mode

echo "================================="
echo "Content Generator - Reuse Video URL Mode"
echo "================================="
echo ""

# Step 1: Check if MinIO video exists
echo "Step 1: Checking MinIO video..."
VIDEO_URL="http://localhost:9000/media/base-video.mp4"
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" "$VIDEO_URL")

if [ "$HTTP_CODE" = "200" ]; then
    echo "✅ Video found: $VIDEO_URL"
else
    echo "❌ Video not found at $VIDEO_URL"
    echo ""
    echo "Please upload a video to MinIO first:"
    echo "1. Open http://localhost:9001 (MinIO Console)"
    echo "2. Login: minioadmin / minioadmin"
    echo "3. Create bucket 'media' if not exists"
    echo "4. Upload a video file as 'base-video.mp4'"
    echo "5. Make it public"
    echo ""
    echo "Or use MinIO CLI:"
    echo "  mc alias set local http://localhost:9000 minioadmin minioadmin"
    echo "  mc cp your-video.mp4 local/media/base-video.mp4"
    echo "  mc policy set download local/media/base-video.mp4"
    echo ""
    exit 1
fi

# Step 2: Configuration
echo ""
echo "Step 2: Configuration"
echo "  Video URL: $VIDEO_URL"
echo "  Reels to generate: ${COUNT:-1500}"
echo "  Concurrent: ${CONCURRENT:-10}"
echo ""

# Step 3: Generate reels
echo "Step 3: Generating reels..."
echo "================================="
echo ""

cd "$(dirname "$0")"

mvn spring-boot:run \
  -Dspring-boot.run.arguments=" \
    --contentgen.enabled=true \
    --contentgen.reuse-video-url=true \
    --contentgen.shared-media-url=$VIDEO_URL \
    --contentgen.shared-thumbnail-url=http://localhost:9000/media/base-thumbnail.jpg \
    --contentgen.shared-duration-seconds=60 \
    --contentgen.count=${COUNT:-1500} \
    --contentgen.concurrent=${CONCURRENT:-10} \
    --contentgen.delay-millis=${DELAY:-100} \
    --contentgen.base-url=http://localhost:8082 \
    --contentgen.path=/media/reels"

echo ""
echo "================================="
echo "✅ Generation complete!"
echo ""
echo "Verify reels:"
echo "  curl http://localhost:8082/media/reels?size=10"
echo ""
echo "Check all reels use same video URL:"
echo "  curl http://localhost:8082/media/reels?size=100 | jq '.[] | .mediaUrl' | sort | uniq -c"
echo "================================="

