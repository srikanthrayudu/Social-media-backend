#!/bin/bash

# Quick Start Script - Build and Run Everything
# This script builds all services and runs them in Podman

set -e

echo "🚀 Social Media Backend - Quick Start"
echo "====================================="
echo ""

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

echo -e "${YELLOW}Step 1: Building all services locally...${NC}"
echo ""

# Get the directory where this script is located
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

"$SCRIPT_DIR/build-all-services.sh"

if [ $? -eq 0 ]; then
    echo ""
    echo -e "${YELLOW}Step 2: Building and starting Podman containers...${NC}"
    echo ""
    "$SCRIPT_DIR/run-podman.sh"

    echo ""
    echo -e "${GREEN}🎉 Setup complete!${NC}"
    echo ""
    echo "The application is now running in Podman."

    # Detect compose command
    if command -v podman-compose > /dev/null 2>&1; then
        COMPOSE_CMD="podman-compose"
    elif podman compose version > /dev/null 2>&1; then
        COMPOSE_CMD="podman compose"
    else
        COMPOSE_CMD="podman-compose"
    fi

    echo "Check the logs with: $COMPOSE_CMD logs -f"
    echo "Stop all services with: $SCRIPT_DIR/stop-podman.sh"
else
    echo ""
    echo -e "${RED}❌ Build failed. Please fix the errors and try again.${NC}"
    exit 1
fi

