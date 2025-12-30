#!/bin/bash
echo
done
    echo "   ${CONTAINER_CMD} push ${REGISTRY}/${service}:${TAG}"
for service in "${SERVICES[@]}"; do
echo "2. Or push manually:"
echo
echo "   ./scripts/push-images.sh"
echo "1. Push images to registry:"
echo -e "${YELLOW}Next steps:${NC}"
echo
${CONTAINER_CMD} images | grep -E "(${REGISTRY}|REPOSITORY)"
echo -e "${YELLOW}Images created:${NC}"
echo
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}All Images Built Successfully!${NC}"
echo -e "${GREEN}========================================${NC}"

done
    build_service "${service}"
for service in "${SERVICES[@]}"; do
# Build all services

}
    echo
    echo -e "${GREEN}✓ Built ${service}${NC}"
    cd ..

    ${CONTAINER_CMD} tag ${service}:${TAG} ${REGISTRY}/${service}:${TAG}
    # Tag for registry

    fi
        ${CONTAINER_CMD} build -t ${service}:${TAG} -f Dockerfile .
    else
        ${CONTAINER_CMD} build -t ${service}:${TAG} -f Containerfile .
    if [ -f "Containerfile" ]; then
    # Build the image

    fi
        return
        cd ..
        echo -e "${RED}No Containerfile or Dockerfile found in ${service}, skipping...${NC}"
    if [ ! -f "Containerfile" ] && [ ! -f "Dockerfile" ]; then

    cd "${service}"

    fi
        return
        echo -e "${RED}Directory ${service} not found, skipping...${NC}"
    if [ ! -d "${service}" ]; then

    echo -e "${YELLOW}Building ${service}...${NC}"
    local service=$1
build_service() {
# Function to build service

)
    "ml-model-v1"
    "comment-service"
    "social-graph-service"
    "messaging-service"
    "feed-service"
    "media-service"
    "user-service"
    "auth-service"
    "api-gateway"
SERVICES=(
# Services to build

TAG="${TAG:-latest}"
REGISTRY="${REGISTRY:-localhost:5000}"
# Registry configuration

echo
echo -e "${YELLOW}Using: ${CONTAINER_CMD}${NC}"

fi
    exit 1
    echo -e "${RED}Neither podman nor docker found${NC}"
else
    CONTAINER_CMD="docker"
elif command -v docker &> /dev/null; then
    CONTAINER_CMD="podman"
if command -v podman &> /dev/null; then
# Use podman or docker

echo
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Building All Service Images${NC}"
echo -e "${GREEN}========================================${NC}"

NC='\033[0m'
YELLOW='\033[1;33m'
GREEN='\033[0;32m'
RED='\033[0;31m'
# Color codes

set -e

# Build all Docker/Podman images for Kubernetes deployment

