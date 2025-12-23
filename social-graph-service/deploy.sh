#!/bin/bash

# Social Graph Service - Deployment Script

echo "╔═══════════════════════════════════════════════════════╗"
echo "║   Social Graph Service - Integrated Deployment       ║"
echo "╚═══════════════════════════════════════════════════════╝"
echo ""

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Check if running from correct directory
if [ ! -f "pom.xml" ]; then
    echo -e "${RED}❌ Error: Must run from social-graph-service directory${NC}"
    exit 1
fi

echo -e "${YELLOW}📦 Building Social Graph Service...${NC}"
./mvnw clean package -DskipTests

if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Build failed!${NC}"
    exit 1
fi

echo -e "${GREEN}✅ Build successful!${NC}"
echo ""

echo -e "${YELLOW}🐳 Building container image...${NC}"
podman build -t social-graph-service:latest -f Containerfile .

if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Container build failed!${NC}"
    exit 1
fi

echo -e "${GREEN}✅ Container image built!${NC}"
echo ""

echo -e "${YELLOW}🔍 Checking if service is already running...${NC}"
if podman ps | grep -q social-graph-service; then
    echo -e "${YELLOW}⚠️  Service is running, stopping it...${NC}"
    podman stop social-graph-service
    podman rm social-graph-service
fi

echo ""
echo -e "${GREEN}✅ Deployment preparation complete!${NC}"
echo ""
echo "Next steps:"
echo "1. Start full stack: cd .. && podman-compose up -d"
echo "2. Or start standalone: podman run -p 8086:8086 social-graph-service:latest"
echo ""
echo "Integration checklist:"
echo "- [ ] Update Auth Service webhook configuration"
echo "- [ ] Update User Service sync configuration"
echo "- [ ] Update API Gateway routes"
echo "- [ ] Verify environment variables in podman-compose.yml"
echo ""

