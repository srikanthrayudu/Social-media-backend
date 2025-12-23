#!/bin/bash
# ╔════════════════════════════════════════════════════════════════╗
# ║     Rebuild API Gateway Service                                 ║
# ╚════════════════════════════════════════════════════════════════╝

set -e

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "════════════════════════════════════════════════════════════"
echo "  Rebuilding API Gateway Service"
echo "════════════════════════════════════════════════════════════"
echo ""

cd "$PROJECT_DIR"

# ============================================
# STEP 1: Build the JAR
# ============================================
echo "📦 STEP 1: Building API Gateway JAR"
echo "════════════════════════════════════════════════════════════"
echo ""

cd api-gateway

if [ ! -f "pom.xml" ]; then
    echo "❌ pom.xml not found in api-gateway directory"
    exit 1
fi

echo "🔨 Building JAR with Maven..."
if mvn clean package -DskipTests > ../build-api-gateway-rebuild.log 2>&1; then
    if ls target/*.jar 1> /dev/null 2>&1; then
        echo "✅ JAR built successfully"
        echo "   Location: $(ls target/*.jar | head -1)"
    else
        echo "❌ Build succeeded but no JAR found"
        exit 1
    fi
else
    echo "❌ Maven build failed. Check build-api-gateway-rebuild.log"
    exit 1
fi

cd "$PROJECT_DIR"
echo ""

# ============================================
# STEP 2: Stop the running container
# ============================================
echo "🛑 STEP 2: Stopping API Gateway container"
echo "════════════════════════════════════════════════════════════"
echo ""

podman compose -f podman-compose2.yml stop api-gateway 2>/dev/null || true
podman compose -f podman-compose2.yml rm -f api-gateway 2>/dev/null || true

echo "✅ Container stopped"
echo ""

# ============================================
# STEP 3: Rebuild the container image
# ============================================
echo "🔨 STEP 3: Building container image"
echo "════════════════════════════════════════════════════════════"
echo ""

echo "Building api-gateway image with no cache..."
if podman compose -f podman-compose2.yml build --no-cache api-gateway 2>&1 | tee build-container-api-gateway.log; then
    echo ""
    echo "✅ Container image built successfully"
else
    echo ""
    echo "❌ Failed to build container image. Check build-container-api-gateway.log"
    exit 1
fi

echo ""

# ============================================
# STEP 4: Start the new container
# ============================================
echo "🚀 STEP 4: Starting API Gateway"
echo "════════════════════════════════════════════════════════════"
echo ""

if podman compose -f podman-compose2.yml up -d api-gateway 2>&1; then
    echo ""
    echo "✅ API Gateway started successfully"
else
    echo ""
    echo "❌ Failed to start API Gateway"
    exit 1
fi

echo ""

# ============================================
# STEP 5: Show status
# ============================================
echo "📊 STEP 5: Service Status"
echo "════════════════════════════════════════════════════════════"
echo ""

# Wait a bit for container to start
sleep 3

# Show container status
podman compose -f podman-compose2.yml ps api-gateway

echo ""
echo "════════════════════════════════════════════════════════════"
echo "✅ Rebuild Complete!"
echo "════════════════════════════════════════════════════════════"
echo ""
echo "📋 API Gateway: http://localhost:8000"
echo ""
echo "📋 Useful commands:"
echo "   View logs:       podman compose -f podman-compose2.yml logs -f api-gateway"
echo "   Restart:         podman compose -f podman-compose2.yml restart api-gateway"
echo "   Stop:            podman compose -f podman-compose2.yml stop api-gateway"
echo ""
echo "🔍 Check logs:"
echo "   podman compose -f podman-compose2.yml logs api-gateway"
echo ""

