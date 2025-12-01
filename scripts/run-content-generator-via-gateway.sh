#!/bin/bash

# Content Generator Testing Script (via API Gateway)
# This script runs the content-generator-testing service through the API Gateway
# with proper JWT authentication using demo credentials

set -e

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}╔═══════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   Content Generator Testing via API Gateway              ║${NC}"
echo -e "${BLUE}╚═══════════════════════════════════════════════════════════╝${NC}"
echo ""

# Configuration
API_GATEWAY="http://localhost:8080"
AUTH_ENDPOINT="/api/v1/auth/login"
MEDIA_ENDPOINT="/api/v1/media/reels"
DEMO_USERNAME="demotest"
DEMO_PASSWORD="Demo@test1"

# Get script directory
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

echo -e "${YELLOW}🔍 Step 1: Checking if services are running...${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

# Check if Docker containers are running
if ! docker ps | grep -q "api-gateway"; then
    echo -e "${RED}❌ API Gateway is not running!${NC}"
    echo "Please start services with: docker-compose up -d"
    exit 1
fi

if ! docker ps | grep -q "auth-service"; then
    echo -e "${RED}❌ Auth Service is not running!${NC}"
    echo "Please start services with: docker-compose up -d"
    exit 1
fi

if ! docker ps | grep -q "media-service"; then
    echo -e "${RED}❌ Media Service is not running!${NC}"
    echo "Please start services with: docker-compose up -d"
    exit 1
fi

echo -e "${GREEN}✓ All required services are running${NC}"
echo ""

echo -e "${YELLOW}🔑 Step 2: Testing authentication through API Gateway...${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Endpoint: ${API_GATEWAY}${AUTH_ENDPOINT}"
echo "Username: ${DEMO_USERNAME}"
echo "Password: ${DEMO_PASSWORD}"
echo ""

# Test authentication
AUTH_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "${API_GATEWAY}${AUTH_ENDPOINT}" \
  -H "Content-Type: application/json" \
  -d "{\"identifier\":\"${DEMO_USERNAME}\",\"password\":\"${DEMO_PASSWORD}\"}" \
  2>/dev/null)

HTTP_CODE=$(echo "$AUTH_RESPONSE" | tail -n1)
RESPONSE_BODY=$(echo "$AUTH_RESPONSE" | head -n-1)

if [ "$HTTP_CODE" = "200" ]; then
    echo -e "${GREEN}✓ Authentication successful (HTTP 200)${NC}"
    TOKEN=$(echo "$RESPONSE_BODY" | grep -o '"token":"[^"]*' | cut -d'"' -f4)

    if [ -z "$TOKEN" ]; then
        echo -e "${RED}❌ Token not found in response${NC}"
        echo "Response: $RESPONSE_BODY"
        exit 1
    fi

    echo -e "${GREEN}✓ JWT Token received${NC}"
    echo "Token preview: ${TOKEN:0:50}..."
    echo ""
elif [ "$HTTP_CODE" = "401" ]; then
    echo -e "${RED}❌ Authentication failed (HTTP 401 Unauthorized)${NC}"
    echo "Response: $RESPONSE_BODY"
    echo ""
    echo -e "${YELLOW}Possible solutions:${NC}"
    echo "  1. Verify demo user exists: docker logs auth-service | grep -i demo"
    echo "  2. Check credentials in docker-compose.yml AUTH_DEV_* environment variables"
    echo "  3. Restart auth-service: docker-compose restart auth-service"
    exit 1
elif [ "$HTTP_CODE" = "000" ] || [ -z "$HTTP_CODE" ]; then
    echo -e "${RED}❌ Cannot connect to API Gateway${NC}"
    echo "Please ensure API Gateway is running and healthy"
    echo "Check: docker logs api-gateway"
    exit 1
else
    echo -e "${RED}❌ Unexpected HTTP response code: $HTTP_CODE${NC}"
    echo "Response: $RESPONSE_BODY"
    exit 1
fi

echo -e "${YELLOW}🏗️  Step 3: Building content-generator-testing...${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
cd "$PROJECT_ROOT/content-generator-testing"

if ! ./mvnw clean package -DskipTests -q; then
    echo -e "${RED}❌ Build failed${NC}"
    exit 1
fi

echo -e "${GREEN}✓ Build successful${NC}"
echo ""

echo -e "${YELLOW}🚀 Step 4: Running content-generator-testing...${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "Configuration:"
echo "  • API Gateway: ${API_GATEWAY}"
echo "  • Media Endpoint: ${MEDIA_ENDPOINT}"
echo "  • Authentication: Enabled (JWT)"
echo "  • Demo User: ${DEMO_USERNAME}"
echo "  • Video Count: 5"
echo "  • Video Duration: 60 seconds"
echo ""

# Run the content generator
./mvnw spring-boot:run

echo ""
echo -e "${GREEN}╔═══════════════════════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║   ✓ Content Generator Testing Completed                  ║${NC}"
echo -e "${GREEN}╚═══════════════════════════════════════════════════════════╝${NC}"
echo ""
echo -e "${BLUE}📊 Next Steps:${NC}"
echo "  • Check media-service logs: docker logs media-service"
echo "  • Verify uploads in database"
echo "  • View generated content via API"
echo ""

