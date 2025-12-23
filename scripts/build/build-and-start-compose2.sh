#!/bin/bash
# ╔════════════════════════════════════════════════════════════════╗
# ║     Build JARs and Start Podman Compose 2                      ║
# ╚════════════════════════════════════════════════════════════════╝
#
# This script:
# 1. Builds all Java service JARs
# 2. Starts all services using podman-compose2.yml
# 3. Shows logs and status

set -e

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "════════════════════════════════════════════════════════════"
echo "  Building All Services and Starting with Podman Compose"
echo "════════════════════════════════════════════════════════════"
echo ""

cd "$PROJECT_DIR"

# Java services to build
JAVA_SERVICES=(
    "auth-service"
    "user-service"
    "media-service"
    "feed-service"
    "comment-service"
    "social-graph-service"
    "messaging-service"
    "api-gateway"
)

# ============================================
# STEP 1: Build all Java services
# ============================================
echo "📦 STEP 1: Building Java Services (JARs)"
echo "════════════════════════════════════════════════════════════"
echo "Note: ML-Model (Python) doesn't need pre-building - it will"
echo "      build automatically when starting the containers."
echo ""

BUILD_FAILED=false
FAILED_SERVICES=()

for service in "${JAVA_SERVICES[@]}"; do
    echo "🔨 Building $service..."

    if [ -d "$service" ]; then
        cd "$service"

        # Check if pom.xml exists
        if [ ! -f "pom.xml" ]; then
            echo "  ⚠️  No pom.xml found, skipping..."
            cd "$PROJECT_DIR"
            continue
        fi

        # Build with Maven
        if ./mvnw clean package -DskipTests > "../build-${service}.log" 2>&1; then
            # Check if JAR was created
            if [ -f "target/${service}-1.0.jar" ] || [ -f "target/${service}-1.0-SNAPSHOT.jar" ] || ls target/*.jar 1> /dev/null 2>&1; then
                echo "  ✅ $service built successfully"
            else
                echo "  ❌ $service build succeeded but no JAR found"
                BUILD_FAILED=true
                FAILED_SERVICES+=("$service (no JAR)")
            fi
        else
            echo "  ❌ $service build FAILED (see build-${service}.log)"
            BUILD_FAILED=true
            FAILED_SERVICES+=("$service")
        fi

        cd "$PROJECT_DIR"
    else
        echo "  ⚠️  Directory not found: $service"
    fi
    echo ""
done

# Check if any builds failed
if [ "$BUILD_FAILED" = true ]; then
    echo "════════════════════════════════════════════════════════════"
    echo "❌ BUILD FAILURES DETECTED"
    echo "════════════════════════════════════════════════════════════"
    echo ""
    echo "The following services failed to build:"
    for failed in "${FAILED_SERVICES[@]}"; do
        echo "  • $failed"
    done
    echo ""
    echo "Check the build-*.log files for details."
    echo ""
    read -p "Continue anyway? (y/N) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        echo "Aborting."
        exit 1
    fi
fi

echo "✅ Build phase complete!"
echo ""

# ============================================
# STEP 2: Stop any running services
# ============================================
echo "🛑 STEP 2: Stopping any running services"
echo "════════════════════════════════════════════════════════════"
echo ""

podman compose -f podman-compose2.yml down 2>/dev/null || true

echo "✅ Cleanup complete!"
echo ""

# ============================================
# STEP 3: Start all services
# ============================================
echo "🚀 STEP 3: Starting all services with Podman Compose"
echo "════════════════════════════════════════════════════════════"
echo ""
echo "This will start:"
echo "  • 6 Infrastructure services (Postgres, Redis, MongoDB, RabbitMQ, MinIO)"
echo "  • 8 Java microservices (from pre-built JARs)"
echo "  • 1 Python service (ml-model - builds during startup)"
echo ""

# Start services
echo "Starting services (this may take a few minutes)..."
echo ""

if podman compose -f podman-compose2.yml up -d 2>&1 | tee compose-startup.log; then
    echo ""
    echo "✅ Services started successfully!"
else
    echo ""
    echo "❌ Failed to start services. Check compose-startup.log for details."
    exit 1
fi

echo ""

# ============================================
# STEP 4: Show status
# ============================================
echo "📊 STEP 4: Service Status"
echo "════════════════════════════════════════════════════════════"
echo ""

# Wait a bit for containers to start
sleep 5

# Show container status
podman compose -f podman-compose2.yml ps

echo ""
echo "════════════════════════════════════════════════════════════"
echo "✅ Setup Complete!"
echo "════════════════════════════════════════════════════════════"
echo ""
echo "📋 Services:"
echo "   • API Gateway:        http://localhost:8000"
echo "   • Auth Service:       http://localhost:8080"
echo "   • User Service:       http://localhost:8081"
echo "   • Media Service:      http://localhost:8082"
echo "   • Feed Service:       http://localhost:8083"
echo "   • Comment Service:    http://localhost:8084"
echo "   • Social Graph:       http://localhost:8085"
echo "   • Messaging Service:  http://localhost:8086"
echo "   • ML Model:           http://localhost:5000"
echo ""
echo "   • MinIO Console:      http://localhost:9001"
echo "   • RabbitMQ Console:   http://localhost:15672"
echo ""
echo "📋 Useful commands:"
echo "   View logs:       podman compose -f podman-compose2.yml logs -f"
echo "   View logs:       podman compose -f podman-compose2.yml logs -f <service-name>"
echo "   Stop all:        podman compose -f podman-compose2.yml down"
echo "   Restart service: podman compose -f podman-compose2.yml restart <service-name>"
echo ""
echo "🔍 To check for issues:"
echo "   podman compose -f podman-compose2.yml ps"
echo "   podman compose -f podman-compose2.yml logs <service-name>"
echo ""

