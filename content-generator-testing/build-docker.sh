#!/bin/bash

# Build script for content-generator-testing Docker image
# Usage: ./build-docker.sh [tag]

set -e

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Default tag
TAG=${1:-latest}
IMAGE_NAME="content-generator-testing"

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}Building Content Generator Docker Image${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

echo -e "${YELLOW}Image: ${IMAGE_NAME}:${TAG}${NC}"
echo ""

# Build the image
echo -e "${BLUE}Step 1: Building Docker image...${NC}"
docker build -t ${IMAGE_NAME}:${TAG} .

if [ $? -eq 0 ]; then
    echo ""
    echo -e "${GREEN}✓ Build successful!${NC}"
    echo ""

    # Show image details
    echo -e "${BLUE}Image details:${NC}"
    docker images ${IMAGE_NAME}:${TAG}
    echo ""

    # Verify FFmpeg
    echo -e "${BLUE}Step 2: Verifying FFmpeg installation...${NC}"
    docker run --rm ${IMAGE_NAME}:${TAG} ffmpeg -version | head -3
    echo ""

    echo -e "${GREEN}========================================${NC}"
    echo -e "${GREEN}✓ Image ready to use!${NC}"
    echo -e "${GREEN}========================================${NC}"
    echo ""

    echo -e "${BLUE}Run the container:${NC}"
    echo -e "  docker run -d --name content-generator \\"
    echo -e "    --network social-backend_default \\"
    echo -e "    -e CONTENTGEN_GATEWAY_BASE_URL=http://api-gateway:8080 \\"
    echo -e "    ${IMAGE_NAME}:${TAG}"
    echo ""

    echo -e "${BLUE}View logs:${NC}"
    echo -e "  docker logs -f content-generator"
    echo ""
else
    echo ""
    echo -e "${RED}✗ Build failed!${NC}"
    exit 1
fi

