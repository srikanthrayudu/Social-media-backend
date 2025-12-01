#!/bin/bash
# Rebuild and restart media-service with podman-compose

set -e

echo "╔═══════════════════════════════════════════════════════════════╗"
echo "║     Rebuilding Media Service with Quota Fixes (Podman)       ║"
echo "╚═══════════════════════════════════════════════════════════════╝"
echo ""

cd /home/srikanth-r/Desktop/social-media-backend

echo "🏗️  Building media-service with Maven..."
cd media-service
./mvnw clean package -DskipTests
BUILD_STATUS=$?
cd ..

if [ $BUILD_STATUS -ne 0 ]; then
    echo "❌ Maven build failed!"
    exit 1
fi

echo "✅ Maven build successful!"
echo ""

echo "🐳 Rebuilding Docker image with podman-compose..."
podman-compose build media-service

if [ $? -ne 0 ]; then
    echo "❌ Image build failed!"
    exit 1
fi

echo "✅ Image build successful!"
echo ""

echo "🔄 Restarting media-service container..."
podman-compose up -d media-service

if [ $? -ne 0 ]; then
    echo "❌ Container restart failed!"
    exit 1
fi

echo "✅ Container restarted!"
echo ""

echo "⏳ Waiting for service to start (10 seconds)..."
sleep 10

echo ""
echo "📋 Recent logs:"
podman logs media-service --tail 50 2>&1 | grep -E "Started|ERROR|WARN|quota|Quota" || podman logs media-service --tail 30

echo ""
echo "╔═══════════════════════════════════════════════════════════════╗"
echo "║              Media Service Rebuild Complete! ✅               ║"
echo "╚═══════════════════════════════════════════════════════════════╝"
echo ""
echo "🚀 Now run the content generator:"
echo "   cd content-generator-testing"
echo "   ./mvnw spring-boot:run"
echo ""

