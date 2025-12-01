#!/bin/bash
# Force complete rebuild of media-service

set -e

echo "🔄 Force Rebuilding Media Service"
echo "=================================="
echo ""

cd /home/srikanth-r/Desktop/social-media-backend

echo "1️⃣ Stopping and removing old container..."
podman stop media-service 2>/dev/null || true
podman rm media-service 2>/dev/null || true

echo "2️⃣ Removing old image..."
podman rmi localhost/social-media-backend_media-service:latest 2>/dev/null || true

echo "3️⃣ Building fresh Maven JAR..."
cd media-service
./mvnw clean package -DskipTests
cd ..

echo "4️⃣ Building fresh container image (no cache)..."
podman-compose build --no-cache media-service

echo "5️⃣ Starting new container..."
podman-compose up -d media-service

echo ""
echo "⏳ Waiting 15 seconds for service to start..."
sleep 15

echo ""
echo "📋 Checking logs..."
podman logs media-service --tail 40

echo ""
echo "✅ Rebuild complete!"
echo ""
echo "Run content generator now:"
echo "  cd content-generator-testing"
echo "  ./mvnw spring-boot:run"

