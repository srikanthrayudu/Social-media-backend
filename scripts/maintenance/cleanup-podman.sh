#!/bin/bash

# Complete Podman Cleanup Script
# This will remove ALL containers, images, volumes, networks, and cache

set +e  # Don't exit on error

echo "=============================================="
echo "🧹 Complete Podman Cleanup"
echo "=============================================="
echo ""

# Color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print status
print_status() {
    local status=$1
    local message=$2
    if [ "$status" = "success" ]; then
        echo -e "${GREEN}✅ ${message}${NC}"
    elif [ "$status" = "info" ]; then
        echo -e "${BLUE}ℹ️  ${message}${NC}"
    elif [ "$status" = "warning" ]; then
        echo -e "${YELLOW}⚠️  ${message}${NC}"
    else
        echo -e "${RED}❌ ${message}${NC}"
    fi
}

# Step 1: Stop all running containers
echo -e "${BLUE}Step 1: Stopping all running containers...${NC}"
RUNNING_CONTAINERS=$(podman ps -q)
if [ -n "$RUNNING_CONTAINERS" ]; then
    podman stop $(podman ps -q) 2>/dev/null
    print_status "success" "All running containers stopped"
else
    print_status "info" "No running containers found"
fi
echo ""

# Step 2: Remove all containers (running and stopped)
echo -e "${BLUE}Step 2: Removing all containers...${NC}"
ALL_CONTAINERS=$(podman ps -aq)
if [ -n "$ALL_CONTAINERS" ]; then
    podman rm -f $(podman ps -aq) 2>/dev/null
    print_status "success" "All containers removed"
else
    print_status "info" "No containers to remove"
fi
echo ""

# Step 3: Remove all images
echo -e "${BLUE}Step 3: Removing all images...${NC}"
ALL_IMAGES=$(podman images -q)
if [ -n "$ALL_IMAGES" ]; then
    podman rmi -f $(podman images -q) 2>/dev/null
    print_status "success" "All images removed"
else
    print_status "info" "No images to remove"
fi
echo ""

# Step 4: Remove all volumes
echo -e "${BLUE}Step 4: Removing all volumes...${NC}"
ALL_VOLUMES=$(podman volume ls -q)
if [ -n "$ALL_VOLUMES" ]; then
    podman volume rm -f $(podman volume ls -q) 2>/dev/null
    print_status "success" "All volumes removed"
else
    print_status "info" "No volumes to remove"
fi
echo ""

# Step 5: Remove all networks (except default ones)
echo -e "${BLUE}Step 5: Removing custom networks...${NC}"
CUSTOM_NETWORKS=$(podman network ls --format "{{.Name}}" | grep -v "^podman$")
if [ -n "$CUSTOM_NETWORKS" ]; then
    echo "$CUSTOM_NETWORKS" | while read network; do
        podman network rm "$network" 2>/dev/null && echo "  Removed: $network"
    done
    print_status "success" "Custom networks removed"
else
    print_status "info" "No custom networks to remove"
fi
echo ""

# Step 6: Prune system (cleanup dangling resources)
echo -e "${BLUE}Step 6: Pruning system (removing dangling resources)...${NC}"
podman system prune -af --volumes 2>/dev/null
print_status "success" "System pruned"
echo ""

# Step 7: Clean build cache
echo -e "${BLUE}Step 7: Cleaning build cache...${NC}"
podman builder prune -af 2>/dev/null || print_status "info" "No build cache to clean"
echo ""

# Step 8: Reset storage (optional, commented out by default)
# Uncomment the following lines if you want to completely reset Podman storage
# echo -e "${BLUE}Step 8: Resetting storage...${NC}"
# podman system reset -f
# print_status "success" "Storage reset complete"
# echo ""

echo "=============================================="
echo "📊 Cleanup Summary"
echo "=============================================="

echo ""
echo "Current Podman state:"
echo "-------------------"

# Check containers
CONTAINER_COUNT=$(podman ps -a | wc -l)
if [ $CONTAINER_COUNT -le 1 ]; then
    print_status "success" "Containers: 0"
else
    print_status "warning" "Containers: $((CONTAINER_COUNT - 1))"
fi

# Check images
IMAGE_COUNT=$(podman images | wc -l)
if [ $IMAGE_COUNT -le 1 ]; then
    print_status "success" "Images: 0"
else
    print_status "warning" "Images: $((IMAGE_COUNT - 1))"
fi

# Check volumes
VOLUME_COUNT=$(podman volume ls | wc -l)
if [ $VOLUME_COUNT -le 1 ]; then
    print_status "success" "Volumes: 0"
else
    print_status "warning" "Volumes: $((VOLUME_COUNT - 1))"
fi

# Check networks
NETWORK_COUNT=$(podman network ls | wc -l)
print_status "info" "Networks: $((NETWORK_COUNT - 1))"

echo ""
echo "Disk space reclaimed:"
echo "-------------------"
du -sh ~/.local/share/containers 2>/dev/null || echo "Unable to check storage size"

echo ""
echo "=============================================="
print_status "success" "Podman cleanup complete! 🎉"
echo "=============================================="
echo ""
echo "💡 To rebuild and run services:"
echo "   1. bash build-all-services.sh"
echo "   2. bash build-and-run-podman.sh"
echo ""

