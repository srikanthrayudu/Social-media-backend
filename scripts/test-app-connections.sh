#!/bin/bash

# Quick test to verify all services are running

GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m'

echo "Checking all services..."
echo ""

SERVICES_UP=0
SERVICES_DOWN=0

for port in 8084 8081 8082 8085 8083 8086 8087 8080; do
    case $port in
        8080) name="api-gateway" ;;
        8081) name="user-service" ;;
        8082) name="media-service" ;;
        8083) name="feed-service" ;;
        8084) name="auth-service" ;;
        8085) name="comment-service" ;;
        8086) name="social-graph-service" ;;
        8087) name="messaging-service" ;;
    esac

    printf "  %-25s (port %d): " "$name" "$port"

    if curl -s "http://localhost:$port/actuator/health" 2>&1 | grep -q "UP"; then
        echo -e "${GREEN}✓ UP${NC}"
        ((SERVICES_UP++))
    else
        echo -e "${RED}✗ DOWN${NC}"
        ((SERVICES_DOWN++))
    fi
done

echo ""
echo "Summary: $SERVICES_UP UP, $SERVICES_DOWN DOWN"
echo ""

if [ $SERVICES_UP -eq 8 ]; then
    echo -e "${GREEN}✅ All services running!${NC}"
    exit 0
else
    echo -e "${RED}⚠️  Some services are down${NC}"
    exit 1
fi

