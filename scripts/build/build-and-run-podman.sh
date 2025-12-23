#!/bin/bash

# Script to build Podman images and run containers for all services
# Date: December 23, 2025

set -e  # Exit on error

echo "=============================================="
echo "🐳 Building Podman Images & Running Containers"
echo "=============================================="
echo ""

# Color codes
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

BASE_DIR="/home/srikanth-r/Desktop/social-media-backend"

# Services with Containerfiles
SERVICES=(
    "auth-service"
    "user-service"
    "media-service"
    "feed-service"
    "comment-service"
    "social-graph-service"
    "messaging-service"
    "api-gateway"
)

# Network name
NETWORK_NAME="social-backend-network"

# Track results
SUCCESS_COUNT=0
FAIL_COUNT=0
FAILED_SERVICES=()

echo "📋 Services to build:"
for service in "${SERVICES[@]}"; do
    echo "   - $service"
done
echo ""

# Create network if it doesn't exist
echo -e "${BLUE}🌐 Creating Podman network: ${NETWORK_NAME}${NC}"
if podman network exists ${NETWORK_NAME} 2>/dev/null; then
    echo "   ✓ Network already exists"
else
    podman network create ${NETWORK_NAME}
    echo "   ✓ Network created"
fi
echo ""

# Function to build image
build_image() {
    local service=$1
    local service_dir="${BASE_DIR}/${service}"

    echo -e "${YELLOW}🔨 Building image: ${service}${NC}"
    echo "----------------------------------------------"

    if [ ! -d "$service_dir" ]; then
        echo -e "${RED}❌ Directory not found: ${service_dir}${NC}"
        return 1
    fi

    if [ ! -f "${service_dir}/Containerfile" ]; then
        echo -e "${RED}❌ Containerfile not found in ${service_dir}${NC}"
        return 1
    fi

    # Check if JAR exists
    JAR_FILE=$(find "${service_dir}/target" -name "*.jar" -not -name "*-sources.jar" -not -name "*-javadoc.jar" 2>/dev/null | head -1)
    if [ -z "$JAR_FILE" ]; then
        echo -e "${RED}❌ No JAR file found in ${service_dir}/target${NC}"
        echo "   Run build-all-services.sh first!"
        return 1
    fi

    echo "   📦 Found JAR: $(basename $JAR_FILE)"

    # Build image
    cd "$service_dir"

    IMAGE_NAME="social-backend/${service}:latest"

    echo "   🏗️  Building image: ${IMAGE_NAME}"
    if podman build -t "${IMAGE_NAME}" -f Containerfile . 2>&1 | grep -v "^STEP"; then
        echo -e "${GREEN}   ✅ Image built successfully${NC}"
        return 0
    else
        echo -e "${RED}   ❌ Image build failed${NC}"
        return 1
    fi
}

# Function to stop existing container
stop_container() {
    local service=$1
    local container_name="${service}"

    if podman ps -a --format "{{.Names}}" | grep -q "^${container_name}$"; then
        echo "   🛑 Stopping existing container: ${container_name}"
        podman stop ${container_name} 2>/dev/null || true
        podman rm ${container_name} 2>/dev/null || true
    fi
}

# Function to run container
run_container() {
    local service=$1
    local image_name="social-backend/${service}:latest"
    local container_name="${service}"

    echo -e "${BLUE}🚀 Running container: ${service}${NC}"

    # Stop existing container
    stop_container "$service"

    # Service-specific ports and environment
    case "$service" in
        "auth-service")
            PORT=8080
            ENV_VARS="-e SPRING_PROFILES_ACTIVE=container"
            ;;
        "user-service")
            PORT=8081
            ENV_VARS="-e SPRING_PROFILES_ACTIVE=container"
            ;;
        "media-service")
            PORT=8082
            ENV_VARS="-e SPRING_PROFILES_ACTIVE=container -e MEDIA_S3_SIMULATE=false"
            ;;
        "feed-service")
            PORT=8083
            ENV_VARS="-e SPRING_PROFILES_ACTIVE=container"
            ;;
        "comment-service")
            PORT=8084
            ENV_VARS="-e SPRING_PROFILES_ACTIVE=container"
            ;;
        "social-graph-service")
            PORT=8085
            ENV_VARS="-e SPRING_PROFILES_ACTIVE=container"
            ;;
        "messaging-service")
            PORT=8086
            ENV_VARS="-e SPRING_PROFILES_ACTIVE=container"
            ;;
        "api-gateway")
            PORT=8000
            ENV_VARS="-e SPRING_PROFILES_ACTIVE=container"
            ;;
        "content-generator-testing")
            PORT=9091
            ENV_VARS="-e SPRING_PROFILES_ACTIVE=container"
            ;;
        *)
            echo "   ⚠️  Unknown service, using default port 8080"
            PORT=8080
            ENV_VARS=""
            ;;
    esac

    echo "   🔌 Port: ${PORT}"

    # Run container
    if podman run -d \
        --name "${container_name}" \
        --network "${NETWORK_NAME}" \
        -p "${PORT}:${PORT}" \
        ${ENV_VARS} \
        "${image_name}"; then
        echo -e "${GREEN}   ✅ Container started: ${container_name}${NC}"
        echo "   🌐 Access at: http://localhost:${PORT}"
        return 0
    else
        echo -e "${RED}   ❌ Failed to start container${NC}"
        return 1
    fi
}

# Main execution
echo "=============================================="
echo "🔨 PHASE 1: Building Images"
echo "=============================================="
echo ""

for service in "${SERVICES[@]}"; do
    if build_image "$service"; then
        SUCCESS_COUNT=$((SUCCESS_COUNT + 1))
    else
        FAIL_COUNT=$((FAIL_COUNT + 1))
        FAILED_SERVICES+=("$service")
    fi
    echo ""
done

echo "=============================================="
echo "📊 Build Summary"
echo "=============================================="
echo -e "${GREEN}✅ Successful: ${SUCCESS_COUNT}${NC}"
echo -e "${RED}❌ Failed: ${FAIL_COUNT}${NC}"

if [ $FAIL_COUNT -gt 0 ]; then
    echo ""
    echo "Failed services:"
    for service in "${FAILED_SERVICES[@]}"; do
        echo "  - $service"
    done
fi
echo ""

# Only proceed to run containers if all builds succeeded
if [ $FAIL_COUNT -eq 0 ]; then
    echo "=============================================="
    echo "🚀 PHASE 2: Running Containers"
    echo "=============================================="
    echo ""

    RUN_SUCCESS=0
    RUN_FAIL=0
    FAILED_RUNS=()

    for service in "${SERVICES[@]}"; do
        if run_container "$service"; then
            RUN_SUCCESS=$((RUN_SUCCESS + 1))
        else
            RUN_FAIL=$((RUN_FAIL + 1))
            FAILED_RUNS+=("$service")
        fi
        echo ""
        sleep 2  # Wait a bit between container starts
    done

    echo "=============================================="
    echo "📊 Container Run Summary"
    echo "=============================================="
    echo -e "${GREEN}✅ Started: ${RUN_SUCCESS}${NC}"
    echo -e "${RED}❌ Failed: ${RUN_FAIL}${NC}"

    if [ $RUN_FAIL -gt 0 ]; then
        echo ""
        echo "Failed to start:"
        for service in "${FAILED_RUNS[@]}"; do
            echo "  - $service"
        done
    fi
    echo ""

    echo "=============================================="
    echo "📋 Container Status"
    echo "=============================================="
    podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
    echo ""

    echo "=============================================="
    echo "💡 Useful Commands"
    echo "=============================================="
    echo "View logs:        podman logs -f <service-name>"
    echo "Stop all:         podman stop \$(podman ps -q)"
    echo "Remove all:       podman rm \$(podman ps -aq)"
    echo "View status:      podman ps"
    echo "Restart service:  podman restart <service-name>"
    echo ""

else
    echo ""
    echo -e "${RED}⚠️  Skipping container deployment due to build failures${NC}"
    echo "   Fix the build issues and run this script again"
fi

echo "✅ Script complete!"

