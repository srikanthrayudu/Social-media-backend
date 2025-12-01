#!/bin/bash

# Clear all Podman volumes
# WARNING: This will delete all data in Podman volumes!

set -e

echo "🗑️  Podman Volumes Cleanup"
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
echo -e "${RED}⚠️  WARNING ⚠️${NC}"
echo -e "${YELLOW}This will stop all containers and DELETE ALL VOLUMES!${NC}"
echo -e "${YELLOW}All database data, media files, and caches will be LOST!${NC}"
echo ""
echo "Volumes that will be removed:"
echo "  - PostgreSQL databases (auth, media, user)"
echo "  - MongoDB data"
echo "  - Redis cache"
echo "  - MinIO object storage"
echo ""
read -p "Are you sure you want to continue? (type 'yes' to confirm): " -r
echo

if [[ ! $REPLY == "yes" ]]; then
    echo -e "${GREEN}Cancelled. No volumes were removed.${NC}"
    exit 0
fi

echo ""
echo -e "${YELLOW}Step 1: Stopping all containers...${NC}"
$PODMAN_COMPOSE down
echo -e "${GREEN}✓ Containers stopped${NC}"
echo ""

echo -e "${YELLOW}Step 2: Removing volumes...${NC}"
$PODMAN_COMPOSE down -v
echo -e "${GREEN}✓ Volumes removed${NC}"
echo ""

echo -e "${YELLOW}Step 3: Cleaning up dangling volumes (optional)...${NC}"
DANGLING_VOLUMES=$(podman volume ls -qf dangling=true)
if [ -n "$DANGLING_VOLUMES" ]; then
    echo "Found dangling volumes:"
    podman volume ls -f dangling=true
    echo ""
    read -p "Remove dangling volumes too? (y/n): " -r
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        podman volume prune -f
        echo -e "${GREEN}✓ Dangling volumes removed${NC}"
    else
        echo "Skipped dangling volumes"
    fi
else
    echo -e "${GREEN}✓ No dangling volumes found${NC}"
fi

echo ""
echo "=============================="
echo -e "${GREEN}🎉 Cleanup Complete!${NC}"
echo "=============================="
echo ""
echo "All volumes have been removed."
echo ""
echo "Next steps:"
echo "  1. Run: ./quick-start.sh"
echo "  2. Or: ./build-all-services.sh && ./run-podman.sh"
echo ""
echo "This will create fresh databases and volumes."
echo ""

