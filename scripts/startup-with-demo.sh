#!/bin/bash

# Master Startup Script for Social Media Backend
# Ensures demo credentials are properly initialized across all services

set -e

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m'

echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   Social Media Backend - Complete Startup                 ║${NC}"
echo -e "${BLUE}║   with Demo Credentials Initialization                    ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

cd "$PROJECT_ROOT"

# Step 1: Verify docker-compose.yml has demo credentials
echo -e "${CYAN}Step 1: Verifying Configuration${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

if grep -q "AUTH_DEV_ENABLED=true" docker-compose.yml; then
    echo -e "${GREEN}✓${NC} Demo user creation is enabled"
else
    echo -e "${YELLOW}⚠${NC} Demo user creation not found in docker-compose.yml"
fi

if grep -q "AUTH_DEV_USERNAME=demotest" docker-compose.yml; then
    echo -e "${GREEN}✓${NC} Demo username configured: demotest"
else
    echo -e "${YELLOW}⚠${NC} Demo username not configured"
fi

if grep -q "AUTH_DEV_PASSWORD=Demo@test1" docker-compose.yml; then
    echo -e "${GREEN}✓${NC} Demo password configured: Demo@test1"
else
    echo -e "${YELLOW}⚠${NC} Demo password not configured"
fi

# Step 2: Start services
echo ""
echo -e "${CYAN}Step 2: Starting All Services${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

docker-compose up -d

echo -e "${GREEN}✓${NC} All services started"
echo ""

# Step 3: Wait for services to become healthy
echo -e "${CYAN}Step 3: Waiting for Services to Initialize${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "This may take up to 90 seconds..."
echo ""

for i in {1..90}; do
    echo -ne "\rWaiting: $i/90 seconds "
    sleep 1
done
echo ""
echo -e "${GREEN}✓${NC} Wait complete"
echo ""

# Step 4: Check service health
echo -e "${CYAN}Step 4: Checking Service Health${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

docker ps --format "table {{.Names}}\t{{.Status}}" | grep -E "api-gateway|auth-service|user-service|media-service|feed-service|messaging-service"

echo ""

# Step 5: Verify demo user creation
echo -e "${CYAN}Step 5: Verifying Demo User Creation${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

sleep 5  # Give logs time to flush

if docker logs auth-service 2>&1 | grep -q "Demo user created successfully"; then
    echo -e "${GREEN}✓${NC} Demo user was created in auth-service"
    docker logs auth-service 2>&1 | grep -A 3 "Demo user created successfully"
else
    echo -e "${YELLOW}⚠${NC} Could not confirm demo user creation from logs"
    echo "  Checking if demo user exists by testing login..."
fi

echo ""

# Step 6: Run comprehensive validation
echo -e "${CYAN}Step 6: Running Comprehensive Validation${NC}"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

if [ -f "$SCRIPT_DIR/validate-demo-credentials.sh" ]; then
    "$SCRIPT_DIR/validate-demo-credentials.sh"
else
    echo -e "${YELLOW}⚠${NC} Validation script not found, running basic test..."

    # Basic authentication test
    echo "Testing authentication..."
    RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/login \
      -H "Content-Type: application/json" \
      -d '{"identifier":"demotest","password":"Demo@test1"}')

    if echo "$RESPONSE" | grep -q "token"; then
        echo -e "${GREEN}✓${NC} Authentication successful!"
        TOKEN=$(echo "$RESPONSE" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
        echo "JWT Token: ${TOKEN:0:50}..."
    else
        echo -e "${RED}✗${NC} Authentication failed"
        echo "Response: $RESPONSE"
    fi
fi

echo ""
echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   Startup Complete!                                       ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""
echo -e "${GREEN}Demo Credentials:${NC}"
echo "  Username: demotest"
echo "  Email:    demotest@example.com"
echo "  Password: Demo@test1"
echo ""
echo -e "${BLUE}Next Steps:${NC}"
echo "  1. Run content generator:"
echo "     ${CYAN}./scripts/run-content-generator-via-gateway.sh${NC}"
echo ""
echo "  2. Or test manually:"
echo "     ${CYAN}curl -X POST http://localhost:8080/api/auth/login \\${NC}"
echo "     ${CYAN}  -H 'Content-Type: application/json' \\${NC}"
echo "     ${CYAN}  -d '{\"identifier\":\"demotest\",\"password\":\"Demo@test1\"}'${NC}"
echo ""
echo -e "${BLUE}Documentation:${NC}"
echo "  • Demo Credentials Guide: DEMO_CREDENTIALS_STARTUP.md"
echo "  • Content Generator Guide: content-generator-testing/RUN_VIA_GATEWAY.md"
echo ""

