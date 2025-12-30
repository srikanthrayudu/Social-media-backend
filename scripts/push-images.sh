#!/bin/bash
# Push all Docker/Podman images to registry

set -e

# Color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Pushing All Service Images${NC}"
echo -e "${GREEN}========================================${NC}"
echo

# Use podman or docker
if command -v podman &> /dev/null; then
    CONTAINER_CMD="podman"
elif command -v docker &> /dev/null; then
    CONTAINER_CMD="docker"
else
    echo -e "${RED}Neither podman nor docker found${NC}"
    exit 1
fi

echo -e "${YELLOW}Using: ${CONTAINER_CMD}${NC}"
echo

# Registry configuration
REGISTRY="${REGISTRY:-localhost:5000}"
TAG="${TAG:-latest}"

if [ -z "$REGISTRY" ]; then
    echo -e "${RED}REGISTRY environment variable must be set${NC}"
    echo "Example: export REGISTRY=your-registry.com"
    exit 1
fi

echo -e "${YELLOW}Registry: ${REGISTRY}${NC}"
echo -e "${YELLOW}Tag: ${TAG}${NC}"
echo

# Services to push
SERVICES=(
    "api-gateway"
    "auth-service"
    "user-service"
    "media-service"
    "feed-service"
    "messaging-service"
    "social-graph-service"
    "comment-service"
    "ml-model-v1"
)

# Function to push service image
push_service() {
    local service=$1
    echo -e "${YELLOW}Pushing ${service}...${NC}"

    # Check if image exists
    if ! ${CONTAINER_CMD} image exists ${REGISTRY}/${service}:${TAG}; then
        echo -e "${RED}Image ${REGISTRY}/${service}:${TAG} not found${NC}"
        echo -e "${YELLOW}Build it first with: ./scripts/build-all-images.sh${NC}"
        return 1
    fi

    # Push the image
    ${CONTAINER_CMD} push ${REGISTRY}/${service}:${TAG}

    echo -e "${GREEN}✓ Pushed ${service}${NC}"
    echo
}

# Push all services
FAILED_SERVICES=()
for service in "${SERVICES[@]}"; do
    if ! push_service "${service}"; then
        FAILED_SERVICES+=("${service}")
    fi
done

echo -e "${GREEN}========================================${NC}"
if [ ${#FAILED_SERVICES[@]} -eq 0 ]; then
    echo -e "${GREEN}All Images Pushed Successfully!${NC}"
else
    echo -e "${YELLOW}Some images failed to push:${NC}"
    for service in "${FAILED_SERVICES[@]}"; do
        echo -e "${RED}  - ${service}${NC}"
    done
fi
echo -e "${GREEN}========================================${NC}"
echo
echo -e "${YELLOW}Pushed images:${NC}"
for service in "${SERVICES[@]}"; do
    if [[ ! " ${FAILED_SERVICES[@]} " =~ " ${service} " ]]; then
        echo "  ✓ ${REGISTRY}/${service}:${TAG}"
    fi
done
echo

