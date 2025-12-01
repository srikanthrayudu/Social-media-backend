#!/bin/bash

set -e  # Exit on error

echo "=========================================="
echo " Complete Rebuild: JAR → Images → Run"
echo "=========================================="
echo ""

cd /home/srikanth-r/Desktop/social-media-backend

# Step 1: Build all JAR files
echo "📦 Step 1: Building JAR files for all services..."
echo ""

services=("api-gateway" "auth-service" "user-service" "media-service" "feed-service" "messaging-service")

for service in "${services[@]}"; do
    echo "Building $service..."
    cd "$service"

    if [ -f "pom.xml" ]; then
        mvn clean package -DskipTests -q
        if [ $? -eq 0 ]; then
            echo "  ✅ $service JAR built successfully"
        else
            echo "  ❌ Failed to build $service"
            exit 1
        fi
    else
        echo "  ⚠️  No pom.xml found for $service"
    fi

    cd ..
    echo ""
done

# Step 2: Stop existing containers
echo "🛑 Step 2: Stopping existing containers..."
./podman-down.sh 2>/dev/null || podman stop --all 2>/dev/null || true
echo "  ✅ Containers stopped"
echo ""

# Step 3: Remove old images
echo "🗑️  Step 3: Removing old images..."
podman rmi -f social-media-backend_api-gateway 2>/dev/null || true
podman rmi -f social-media-backend_auth-service 2>/dev/null || true
podman rmi -f social-media-backend_user-service 2>/dev/null || true
podman rmi -f social-media-backend_media-service 2>/dev/null || true
podman rmi -f social-media-backend_feed-service 2>/dev/null || true
podman rmi -f social-media-backend_messaging-service 2>/dev/null || true
podman rmi -f social-media-backend_ml-model 2>/dev/null || true
echo "  ✅ Old images removed"
echo ""

# Step 4: Build new images
echo "🔨 Step 4: Building Podman images..."
./podman-build.sh --no-cache
echo "  ✅ Images built"
echo ""

# Step 5: Start all services
echo "🚀 Step 5: Starting all services..."
./podman-up.sh
echo ""

# Step 6: Wait for services to be ready
echo "⏳ Step 6: Waiting for services to start..."
sleep 10
echo ""

# Step 7: Check status
echo "📊 Step 7: Checking container status..."
./podman-ps.sh
echo ""

echo "=========================================="
echo " ✅ Rebuild Complete!"
echo "=========================================="
echo ""
echo "All services have been:"
echo "  ✅ JAR files rebuilt"
echo "  ✅ Images created"
echo "  ✅ Containers started"
echo ""
echo "Check status: ./podman-ps.sh"
echo "View logs: ./podman-logs.sh -f"
echo ""

