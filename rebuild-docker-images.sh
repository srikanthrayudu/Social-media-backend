#!/bin/bash

# Docker Images Rebuild Script
# This script deletes existing images and rebuilds them from Dockerfiles

echo "=========================================="
echo "Docker Images Rebuild Script"
echo "=========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Stop all running containers first
echo -e "${BLUE}Step 1: Stopping all running containers...${NC}"
if [ "$(docker ps -q)" ]; then
    docker-compose down
    echo -e "${GREEN}✓ Containers stopped${NC}"
else
    echo -e "${YELLOW}⚠ No running containers found${NC}"
fi
echo ""

# Delete social-backend images
echo -e "${BLUE}Step 2: Deleting existing social-backend images...${NC}"
IMAGES_TO_DELETE=$(docker images | grep "social-backend-" | awk '{print $3}')

if [ -n "$IMAGES_TO_DELETE" ]; then
    echo "Found the following images to delete:"
    docker images | grep "social-backend-"
    echo ""
    docker rmi -f $IMAGES_TO_DELETE
    echo -e "${GREEN}✓ Social-backend images deleted${NC}"
else
    echo -e "${YELLOW}⚠ No social-backend images found${NC}"
fi
echo ""

# Delete content-generator-testing image
echo -e "${BLUE}Step 3: Deleting content-generator-testing image...${NC}"
CONTENT_GEN_IMAGE=$(docker images | grep "content-generator-testing" | awk '{print $3}')

if [ -n "$CONTENT_GEN_IMAGE" ]; then
    docker rmi -f $CONTENT_GEN_IMAGE
    echo -e "${GREEN}✓ Content-generator-testing image deleted${NC}"
else
    echo -e "${YELLOW}⚠ No content-generator-testing image found${NC}"
fi
echo ""

# Delete dangling images
echo -e "${BLUE}Step 4: Deleting dangling images (<none>)...${NC}"
DANGLING_IMAGES=$(docker images -f "dangling=true" -q)

if [ -n "$DANGLING_IMAGES" ]; then
    docker rmi -f $DANGLING_IMAGES
    echo -e "${GREEN}✓ Dangling images deleted${NC}"
else
    echo -e "${YELLOW}⚠ No dangling images found${NC}"
fi
echo ""

# Show remaining images
echo -e "${BLUE}Remaining Docker images:${NC}"
docker images
echo ""

# Build new images
echo "=========================================="
echo -e "${BLUE}Step 5: Building new Docker images...${NC}"
echo "=========================================="
echo ""

# Array of services and their directories
declare -A SERVICES=(
    ["eureka-server"]="eureka-server"
    ["api-gateway"]="api-gateway"
    ["auth-service"]="auth-service"
    ["user-service"]="user-service"
    ["media-service"]="media-service"
    ["feed-service"]="feed-service"
    ["messaging-service"]="messaging-service"
    ["ml-model"]="ml-model"
    ["content-generator-testing"]="content-generator-testing"
)

BUILD_SUCCESS=0
BUILD_FAILED=0

# Build each service
for service in "${!SERVICES[@]}"; do
    dir="${SERVICES[$service]}"
    echo "----------------------------------------"
    echo -e "${YELLOW}Building $service...${NC}"
    echo "----------------------------------------"

    if [ -f "$dir/Dockerfile" ]; then
        cd "$dir"

        # For Maven projects, package first
        if [ -f "pom.xml" ]; then
            echo "Packaging Maven project..."
            ./mvnw clean package -DskipTests
            if [ $? -ne 0 ]; then
                echo -e "${RED}✗ Maven build failed for $service${NC}"
                cd ..
                BUILD_FAILED=$((BUILD_FAILED + 1))
                continue
            fi
        fi

        # Build Docker image
        docker build -t social-backend-$service:latest .

        if [ $? -eq 0 ]; then
            echo -e "${GREEN}✓ Successfully built $service${NC}"
            BUILD_SUCCESS=$((BUILD_SUCCESS + 1))
        else
            echo -e "${RED}✗ Failed to build $service${NC}"
            BUILD_FAILED=$((BUILD_FAILED + 1))
        fi

        cd ..
    else
        echo -e "${RED}✗ Dockerfile not found in $dir${NC}"
        BUILD_FAILED=$((BUILD_FAILED + 1))
    fi
    echo ""
done

# Build content-generator-testing without social-backend prefix
if [ -f "content-generator-testing/Dockerfile" ]; then
    echo "----------------------------------------"
    echo -e "${YELLOW}Building content-generator-testing...${NC}"
    echo "----------------------------------------"
    cd content-generator-testing
    docker build -t content-generator-testing:latest .
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ Successfully built content-generator-testing${NC}"
        BUILD_SUCCESS=$((BUILD_SUCCESS + 1))
    else
        echo -e "${RED}✗ Failed to build content-generator-testing${NC}"
        BUILD_FAILED=$((BUILD_FAILED + 1))
    fi
    cd ..
fi

# Summary
echo ""
echo "=========================================="
echo "Build Summary"
echo "=========================================="
echo -e "${GREEN}Successfully built: $BUILD_SUCCESS${NC}"
echo -e "${RED}Failed builds: $BUILD_FAILED${NC}"
echo ""

# Show new images
echo "=========================================="
echo "New Docker Images:"
echo "=========================================="
docker images | grep -E "(REPOSITORY|social-backend-|content-generator-testing)"
echo ""

if [ $BUILD_FAILED -eq 0 ]; then
    echo -e "${GREEN}=========================================="
    echo "All images built successfully!"
    echo "==========================================${NC}"
    echo ""
    echo "You can now start the services with:"
    echo "  docker-compose up -d"
    echo ""
else
    echo -e "${YELLOW}=========================================="
    echo "Some builds failed. Check logs above."
    echo "==========================================${NC}"
    echo ""
fi

