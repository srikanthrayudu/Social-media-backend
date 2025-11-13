#!/bin/bash

# Run script for content-generator-testing Docker container
# Usage: ./run-docker.sh [count] [duration]

set -e

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Configuration
IMAGE_NAME="content-generator-testing:latest"
CONTAINER_NAME="content-generator"
NETWORK="social-backend_default"

# Parameters
VIDEO_COUNT=${1:-5}
VIDEO_DURATION=${2:-60}

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}Running Content Generator${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Check if image exists
if ! docker images ${IMAGE_NAME} | grep -q content-generator-testing; then
    echo -e "${RED}✗ Image not found: ${IMAGE_NAME}${NC}"
    echo -e "${YELLOW}Build the image first:${NC}"
    echo -e "  ./build-docker.sh"
    exit 1
fi

# Check if container already exists
if docker ps -a | grep -q ${CONTAINER_NAME}; then
    echo -e "${YELLOW}Container '${CONTAINER_NAME}' already exists. Removing...${NC}"
    docker rm -f ${CONTAINER_NAME} > /dev/null 2>&1
fi

# Check if network exists
if ! docker network ls | grep -q ${NETWORK}; then
    echo -e "${YELLOW}⚠ Network '${NETWORK}' not found.${NC}"
    echo -e "${YELLOW}Creating network...${NC}"
    docker network create ${NETWORK}
fi

echo -e "${BLUE}Configuration:${NC}"
echo -e "  Video Count: ${VIDEO_COUNT}"
echo -e "  Video Duration: ${VIDEO_DURATION}s ($(echo "scale=1; ${VIDEO_DURATION}/60" | bc) minutes)"
echo -e "  Network: ${NETWORK}"
echo ""

# Run the container
echo -e "${BLUE}Starting container...${NC}"
docker run -d \
  --name ${CONTAINER_NAME} \
  --network ${NETWORK} \
  -e SPRING_PROFILES_ACTIVE=gateway \
  -e CONTENTGEN_COUNT=${VIDEO_COUNT} \
  -e CONTENTGEN_VIDEO_DURATION_SECONDS=${VIDEO_DURATION} \
  -e CONTENTGEN_GATEWAY_BASE_URL=http://api-gateway:8080 \
  -e CONTENTGEN_AUTH_SERVICE_URL=http://auth-service:8084 \
  -e CONTENTGEN_AUTH_USERNAME=demo \
  -e CONTENTGEN_AUTH_PASSWORD=demo \
  ${IMAGE_NAME}

if [ $? -eq 0 ]; then
    echo ""
    echo -e "${GREEN}✓ Container started successfully!${NC}"
    echo ""

    echo -e "${BLUE}Container details:${NC}"
    docker ps | grep ${CONTAINER_NAME}
    echo ""

    echo -e "${YELLOW}Following logs (Ctrl+C to exit)...${NC}"
    echo -e "${BLUE}========================================${NC}"
    echo ""

    # Follow logs
    docker logs -f ${CONTAINER_NAME}
else
    echo ""
    echo -e "${RED}✗ Failed to start container!${NC}"
    exit 1
fi

