#!/bin/bash

################################################################################
# HTTP 308 Troubleshooting and Fix Script
################################################################################

set -e

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
BOLD='\033[1m'
NC='\033[0m'

echo -e "${BLUE}${BOLD}"
echo "╔═══════════════════════════════════════════════════════════════╗"
echo "║          HTTP 308 Troubleshooting                             ║"
echo "╚═══════════════════════════════════════════════════════════════╝"
echo -e "${NC}"
echo ""

# Check if services are running
echo -e "${CYAN}Step 1: Checking if services are running...${NC}"
SERVICES_RUNNING=0

for port in 8080 8081 8082 8083 8084 8085 8086 8087; do
    if lsof -i :$port -sTCP:LISTEN >/dev/null 2>&1; then
        SERVICE_NAME=$(case $port in
            8080) echo "API Gateway" ;;
            8081) echo "User Service" ;;
            8082) echo "Media Service" ;;
            8083) echo "Feed Service" ;;
            8084) echo "Auth Service" ;;
            8085) echo "Comment Service" ;;
            8086) echo "Social Graph Service" ;;
            8087) echo "Messaging Service" ;;
        esac)
        echo -e "${GREEN}  ✓${NC} Port $port: $SERVICE_NAME is listening"
        SERVICES_RUNNING=1
    fi
done

if [ $SERVICES_RUNNING -eq 0 ]; then
    echo -e "${RED}  ✗ No services are running!${NC}"
    echo ""
    echo -e "${YELLOW}Solution: Start the services first${NC}"
    echo "  ./run-local-complete.sh start"
    echo ""
    exit 1
fi

echo ""

# Test API Gateway
echo -e "${CYAN}Step 2: Testing API Gateway connectivity...${NC}"

if ! lsof -i :8080 -sTCP:LISTEN >/dev/null 2>&1; then
    echo -e "${RED}  ✗ API Gateway is not listening on port 8080${NC}"
    echo ""
    echo -e "${YELLOW}Solution: Start API Gateway${NC}"
    echo "  cd api-gateway && mvn spring-boot:run"
    exit 1
fi

echo -e "${GREEN}  ✓${NC} API Gateway is listening on port 8080"
echo ""

# Detailed HTTP test
echo -e "${CYAN}Step 3: Detailed HTTP request test...${NC}"
echo ""

RESPONSE=$(curl -v -s -w "\n%{http_code}\n%{redirect_url}" http://localhost:8080/actuator/health 2>&1)
HTTP_CODE=$(echo "$RESPONSE" | tail -2 | head -1)
REDIRECT_URL=$(echo "$RESPONSE" | tail -1)

echo "HTTP Response Code: $HTTP_CODE"

if [ "$HTTP_CODE" = "308" ]; then
    echo -e "${RED}  ✗ Receiving HTTP 308 Permanent Redirect${NC}"
    echo "  Redirect URL: $REDIRECT_URL"
    echo ""
    echo -e "${YELLOW}Common Causes:${NC}"
    echo "  1. Spring Security forcing HTTPS"
    echo "  2. Reverse proxy configuration"
    echo "  3. Load balancer settings"
    echo "  4. Application forcing secure channels"
    echo ""

    # Check for HTTPS redirect in logs
    echo -e "${CYAN}Checking API Gateway logs for clues...${NC}"
    if [ -f "logs/local/api-gateway.log" ]; then
        tail -100 logs/local/api-gateway.log | grep -i -E "308|redirect|https|ssl" | tail -10
    fi

    echo ""
    echo -e "${YELLOW}Potential Fixes:${NC}"
    echo ""
    echo "1. Check Spring Security configuration:"
    echo "   grep -r 'requiresChannel\\|requiresSecure' api-gateway/src/"
    echo ""
    echo "2. Disable HTTPS redirect in SecurityConfig:"
    echo "   Remove: .requiresChannel().anyRequest().requiresSecure()"
    echo ""
    echo "3. Check for proxy/gateway settings in application.properties:"
    echo "   grep -i 'forward\\|proxy\\|https' api-gateway/src/main/resources/"
    echo ""
    echo "4. Restart services without cache:"
    echo "   ./run-local-complete.sh stop-services"
    echo "   mvn clean install -DskipTests"
    echo "   ./run-local-complete.sh services"

elif [ "$HTTP_CODE" = "200" ]; then
    echo -e "${GREEN}  ✓ API Gateway responding correctly (HTTP 200)${NC}"
    echo ""
    curl -s http://localhost:8080/actuator/health | jq . 2>/dev/null || curl -s http://localhost:8080/actuator/health

elif [ "$HTTP_CODE" = "000" ] || [ -z "$HTTP_CODE" ]; then
    echo -e "${RED}  ✗ Cannot connect to API Gateway${NC}"
    echo "  Port might be blocked or service not fully started"
    echo ""
    echo -e "${YELLOW}Check logs:${NC}"
    echo "  tail -f logs/local/api-gateway.log"

else
    echo -e "${YELLOW}  ! Received HTTP $HTTP_CODE${NC}"
    echo "  This is not a 308 redirect"
fi

echo ""

# Test Auth Service directly
echo -e "${CYAN}Step 4: Testing Auth Service directly...${NC}"

if lsof -i :8084 -sTCP:LISTEN >/dev/null 2>&1; then
    AUTH_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8084/actuator/health)
    if [ "$AUTH_CODE" = "200" ]; then
        echo -e "${GREEN}  ✓${NC} Auth Service responding correctly (HTTP 200)"
    elif [ "$AUTH_CODE" = "308" ]; then
        echo -e "${RED}  ✗${NC} Auth Service also returning HTTP 308"
        echo "  This confirms HTTPS redirect is configured in Spring Security"
    else
        echo -e "${YELLOW}  !${NC} Auth Service returned HTTP $AUTH_CODE"
    fi
else
    echo -e "${YELLOW}  !${NC} Auth Service not listening on port 8084"
fi

echo ""

# Check for Spring Security HTTPS configuration
echo -e "${CYAN}Step 5: Checking Spring Security configuration...${NC}"

if grep -r "requiresSecure\|requiresChannel" api-gateway/src/ 2>/dev/null; then
    echo -e "${RED}  ✗ Found HTTPS redirect configuration in API Gateway${NC}"
    echo ""
    echo -e "${YELLOW}Fix: Remove or comment out the requiresSecure() configuration${NC}"
elif grep -r "requiresSecure\|requiresChannel" auth-service/src/ 2>/dev/null; then
    echo -e "${RED}  ✗ Found HTTPS redirect configuration in Auth Service${NC}"
    echo ""
    echo -e "${YELLOW}Fix: Remove or comment out the requiresSecure() configuration${NC}"
else
    echo -e "${GREEN}  ✓${NC} No explicit HTTPS redirect found in security configurations"
fi

echo ""

# Summary
echo -e "${BLUE}${BOLD}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${BLUE}${BOLD}Summary${NC}"
echo -e "${BLUE}${BOLD}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

if [ "$HTTP_CODE" = "308" ]; then
    echo -e "${RED}Issue: HTTP 308 Permanent Redirect detected${NC}"
    echo ""
    echo "This typically means the application is configured to redirect HTTP to HTTPS."
    echo ""
    echo -e "${YELLOW}Quick Fix:${NC}"
    echo "1. Check SecurityConfig for requiresSecure() or requiresChannel()"
    echo "2. For local development, disable HTTPS redirect"
    echo "3. Or access via HTTPS if configured: https://localhost:8080"
    echo ""
    echo -e "${YELLOW}To disable HTTPS redirect for local development:${NC}"
    echo "  Comment out in SecurityConfig.java:"
    echo "  // .requiresChannel().anyRequest().requiresSecure()"
else
    echo -e "${GREEN}No HTTP 308 detected at this time${NC}"
    echo ""
    echo "If you're still experiencing issues:"
    echo "1. Check application logs: tail -f logs/local/*.log"
    echo "2. Verify services are healthy: ./run-local-complete.sh status"
    echo "3. Try restarting services: ./run-local-complete.sh restart"
fi

echo ""

