#!/bin/bash

# Stop all Docker services

set -e

echo "🛑 Stopping Docker Services"
echo "============================"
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

# Detect docker compose command
if command -v docker-compose > /dev/null 2>&1; then
    DOCKER_COMPOSE="docker-compose"
elif docker compose version > /dev/null 2>&1; then
    DOCKER_COMPOSE="docker compose"
else
    echo -e "${RED}❌ Docker Compose not found${NC}"
    exit 1
fi

echo "Using: $DOCKER_COMPOSE"
echo ""

# Stop services
echo "Stopping all services..."
$DOCKER_COMPOSE down

echo ""
echo -e "${GREEN}✅ All Docker services stopped${NC}"
echo ""
echo "To remove volumes as well, run:"
echo "  $DOCKER_COMPOSE down -v"
echo ""

