#!/bin/bash

# Clean all Podman containers and images
# WARNING: This will delete ALL containers and images on your system!

set -e

echo "🧹 Podman Complete Cleanup"
echo "=========================="
echo ""

# Get the directory where this script is located
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# Get the project root directory (parent of scripts)
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

# Change to project root
cd "$PROJECT_ROOT"

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

# Detect podman compose command
if command -v podman-compose > /dev/null 2>&1; then
    PODMAN_COMPOSE="podman-compose"
elif podman compose version > /dev/null 2>&1; then
    PODMAN_COMPOSE="podman compose"
else
    echo -e "${RED}❌ Podman Compose not found${NC}"
    exit 1
fi

# Warning
echo -e "${RED}⚠️  EXTREME WARNING ⚠️${NC}"
echo -e "${YELLOW}This will delete ALL Podman containers and images on your system!${NC}"
echo -e "${YELLOW}Not just this project - EVERYTHING!${NC}"
echo ""
echo "What will be deleted:"
echo "  ❌ ALL running containers"
echo "  ❌ ALL stopped containers"
echo "  ❌ ALL Podman images"
echo "  ❌ ALL volumes (optional)"
echo "  ❌ ALL networks (custom)"
echo "  ❌ ALL build cache"
echo ""
echo -e "${RED}This affects ALL Podman projects on your system!${NC}"
echo ""
read -p "Are you ABSOLUTELY sure? (type 'DELETE EVERYTHING' to confirm): " -r
echo

if [[ ! $REPLY == "DELETE EVERYTHING" ]]; then
    echo -e "${GREEN}Cancelled. Nothing was deleted.${NC}"
    exit 0
fi

echo ""
echo -e "${BLUE}Starting cleanup process...${NC}"
echo ""

# Step 1: Stop all running containers
echo -e "${YELLOW}Step 1: Stopping all running containers...${NC}"
RUNNING_CONTAINERS=$(podman ps -q)
if [ -n "$RUNNING_CONTAINERS" ]; then
    podman stop $(podman ps -q)
    echo -e "${GREEN}✓ All containers stopped${NC}"
else
    echo -e "${GREEN}✓ No running containers${NC}"
fi
echo ""

# Step 2: Remove all containers
echo -e "${YELLOW}Step 2: Removing all containers...${NC}"
ALL_CONTAINERS=$(podman ps -a -q)
if [ -n "$ALL_CONTAINERS" ]; then
    podman rm -f $(podman ps -a -q)
    echo -e "${GREEN}✓ All containers removed${NC}"
else
    echo -e "${GREEN}✓ No containers to remove${NC}"
fi
echo ""

# Step 3: Remove all images
echo -e "${YELLOW}Step 3: Removing all images...${NC}"
ALL_IMAGES=$(podman images -q)
if [ -n "$ALL_IMAGES" ]; then
    podman rmi -f $(podman images -q)
    echo -e "${GREEN}✓ All images removed${NC}"
else
    echo -e "${GREEN}✓ No images to remove${NC}"
fi
echo ""

# Step 4: Optional - Remove volumes
echo -e "${YELLOW}Step 4: Remove all volumes?${NC}"
echo "This will delete all persistent data from all Podman projects."
read -p "Remove all volumes? (y/n): " -r
if [[ $REPLY =~ ^[Yy]$ ]]; then
    ALL_VOLUMES=$(podman volume ls -q)
    if [ -n "$ALL_VOLUMES" ]; then
        podman volume rm $(podman volume ls -q)
        echo -e "${GREEN}✓ All volumes removed${NC}"
    else
        echo -e "${GREEN}✓ No volumes to remove${NC}"
    fi
else
    echo -e "${BLUE}⊘ Skipped volume removal${NC}"
fi
echo ""

# Step 5: Remove all custom networks
echo -e "${YELLOW}Step 5: Removing custom networks...${NC}"
CUSTOM_NETWORKS=$(podman network ls --filter type=custom -q)
if [ -n "$CUSTOM_NETWORKS" ]; then
    podman network rm $(podman network ls --filter type=custom -q) 2>/dev/null || echo "Some networks are in use, skipped"
    echo -e "${GREEN}✓ Custom networks removed${NC}"
else
    echo -e "${GREEN}✓ No custom networks to remove${NC}"
fi
echo ""

# Step 6: Clean build cache
echo -e "${YELLOW}Step 6: Cleaning build cache...${NC}"
podman system prune -af
echo -e "${GREEN}✓ Build cache cleaned${NC}"
echo ""

# Step 7: System prune
echo -e "${YELLOW}Step 7: Running system prune...${NC}"
podman system prune -af
echo -e "${GREEN}✓ System pruned${NC}"
echo ""

# Show disk space reclaimed
echo ""
echo "=============================="
echo -e "${GREEN}🎉 Cleanup Complete!${NC}"
echo "=============================="
echo ""
echo "Podman system is now clean."
echo ""
echo "Current Podman status:"
podman system df
echo ""
echo "Next steps to rebuild this project:"
echo "  1. Run: ./quick-start.sh"
echo "  2. Or: ./build-all-services.sh && ./run-podman.sh"
echo ""

