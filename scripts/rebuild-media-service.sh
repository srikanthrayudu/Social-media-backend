#!/bin/bash
# Rebuild and restart media-service with quota fixes

set -e

echo "🔨 Rebuilding Media Service with Quota Fixes"
echo "=============================================="
echo ""

cd /home/srikanth-r/Desktop/social-media-backend/media-service

echo "📦 Building media-service..."
./mvnw clean package -DskipTests

if [ $? -eq 0 ]; then
    echo "✅ Build successful!"
    echo ""
    echo "🔄 Restarting media-service container..."

    cd ..

    # Try docker-compose first
    if command -v docker-compose &> /dev/null; then
        docker-compose restart media-service
    elif command -v podman-compose &> /dev/null; then
        podman-compose restart media-service
    else
        echo "❌ Neither docker-compose nor podman-compose found"
        exit 1
    fi

    echo ""
    echo "⏳ Waiting for service to start..."
    sleep 5

    echo ""
    echo "📋 Recent logs:"
    if command -v docker &> /dev/null; then
        docker logs media-service --tail 30
    elif command -v podman &> /dev/null; then
        podman logs media-service --tail 30
    fi

    echo ""
    echo "✅ Media service rebuilt and restarted!"
    echo ""
    echo "🚀 Now run the content generator:"
    echo "   cd content-generator-testing"
    echo "   ./mvnw spring-boot:run"
else
    echo "❌ Build failed!"
    exit 1
fi

