#!/bin/bash
# Build all services locally and prepare for Docker deployment
set -e  # Exit on error

echo "🔨 Building All Social Media Backend Services Locally"
echo "======================================================"
echo ""

# Get the directory where this script is located
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# Get the project root directory (parent of scripts)
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

# Change to project root
cd "$PROJECT_ROOT"

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color
# Track build status
SERVICES_TO_BUILD=(
    "eureka-server"
    "api-gateway"
    "auth-service"
    "user-service"
    "media-service"
    "feed-service"
    "messaging-service"
)
SUCCESSFUL_BUILDS=()
FAILED_BUILDS=()
# Function to build a service
build_service() {
    local service=$1
    if [ ! -d "$service" ]; then
        echo -e "${YELLOW}⚠️  Skipping $service (directory not found)${NC}"
        return
    fi
    echo ""
    echo -e "${GREEN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${GREEN}📦 Building: $service${NC}"
    echo -e "${GREEN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    cd "$service"
    # Clean and package
    if ./mvnw clean package -DskipTests; then
        echo -e "${GREEN}✅ Successfully built $service${NC}"
        SUCCESSFUL_BUILDS+=("$service")
    else
        echo -e "${RED}❌ Failed to build $service${NC}"
        FAILED_BUILDS+=("$service")
    fi
    cd ..
}
# Start building
echo "Starting build process at $(date)"
echo ""
for service in "${SERVICES_TO_BUILD[@]}"; do
    build_service "$service"
done
# Build Python ML model (if exists)
if [ -d "ml-model" ]; then
    echo ""
    echo -e "${GREEN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${GREEN}🐍 Checking ML Model (Python)${NC}"
    echo -e "${GREEN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    if [ -f "ml-model/requirements.txt" ]; then
        echo -e "${GREEN}✅ ML Model ready (Python - no build needed)${NC}"
        SUCCESSFUL_BUILDS+=("ml-model")
    fi
fi
# Summary
echo ""
echo "======================================================"
echo "📊 Build Summary"
echo "======================================================"
echo ""
echo -e "${GREEN}✅ Successful builds (${#SUCCESSFUL_BUILDS[@]}):${NC}"
for service in "${SUCCESSFUL_BUILDS[@]}"; do
    echo "   ✓ $service"
done
if [ ${#FAILED_BUILDS[@]} -gt 0 ]; then
    echo ""
    echo -e "${RED}❌ Failed builds (${#FAILED_BUILDS[@]}):${NC}"
    for service in "${FAILED_BUILDS[@]}"; do
        echo "   ✗ $service"
    done
fi
echo ""
echo "======================================================"
if [ ${#FAILED_BUILDS[@]} -eq 0 ]; then
    echo -e "${GREEN}🎉 All services built successfully!${NC}"
    echo ""
    echo "Next steps:"
    echo "  1. Run with Podman: ./run-podman.sh"
    echo "  2. Stop Podman: ./stop-podman.sh"
    echo ""
    exit 0
else
    echo -e "${RED}⚠️  Some services failed to build${NC}"
    echo ""
    echo "Please fix the errors above before proceeding with Podman deployment."
    echo ""
    exit 1
fi
