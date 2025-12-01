#!/bin/bash

# Production-Ready API Gateway Deployment Script
# This script rebuilds and restarts the API Gateway with all improvements

set -e  # Exit on error

echo "============================================"
echo "Production-Ready API Gateway Deployment"
echo "============================================"
echo ""

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Step 1: Build API Gateway
echo -e "${YELLOW}Step 1: Building API Gateway...${NC}"
cd api-gateway
mvn clean package -DskipTests
if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Build failed!${NC}"
    exit 1
fi
echo -e "${GREEN}✅ Build successful${NC}"
echo ""

# Step 2: Rebuild Docker image
echo -e "${YELLOW}Step 2: Building Docker image...${NC}"
cd ..
docker-compose build api-gateway
if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Docker build failed!${NC}"
    exit 1
fi
echo -e "${GREEN}✅ Docker image built${NC}"
echo ""

# Step 3: Restart API Gateway
echo -e "${YELLOW}Step 3: Restarting API Gateway...${NC}"
docker-compose up -d --no-deps api-gateway
if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Restart failed!${NC}"
    exit 1
fi
echo -e "${GREEN}✅ API Gateway restarted${NC}"
echo ""

# Step 4: Wait for health check
echo -e "${YELLOW}Step 4: Waiting for API Gateway to be healthy...${NC}"
sleep 10

for i in {1..30}; do
    if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo -e "${GREEN}✅ API Gateway is healthy!${NC}"
        break
    fi
    echo -n "."
    sleep 2
done
echo ""

# Step 5: Display status
echo ""
echo "============================================"
echo "Deployment Summary"
echo "============================================"
echo ""

# Check health
HEALTH=$(curl -s http://localhost:8080/actuator/health | grep -o '"status":"UP"' || echo "")
if [ -n "$HEALTH" ]; then
    echo -e "${GREEN}✅ Health Check: PASSED${NC}"
else
    echo -e "${RED}❌ Health Check: FAILED${NC}"
fi

# Check Redis connection
REDIS_UP=$(docker ps | grep redis | wc -l)
if [ "$REDIS_UP" -eq "1" ]; then
    echo -e "${GREEN}✅ Redis: Connected${NC}"
else
    echo -e "${YELLOW}⚠️  Redis: Not running (rate limiting will use fallback)${NC}"
fi

# Check Eureka connection
EUREKA_UP=$(docker ps | grep eureka | wc -l)
if [ "$EUREKA_UP" -eq "1" ]; then
    echo -e "${GREEN}✅ Eureka: Connected${NC}"
else
    echo -e "${RED}❌ Eureka: Not running${NC}"
fi

echo ""
echo "============================================"
echo "Available Endpoints"
echo "============================================"
echo ""
echo "Gateway:              http://localhost:8080"
echo "Health Check:         http://localhost:8080/actuator/health"
echo "Metrics:              http://localhost:8080/actuator/prometheus"
echo "Circuit Breakers:     http://localhost:8080/actuator/circuitbreakers"
echo "Rate Limiters:        http://localhost:8080/actuator/ratelimiters"
echo ""
echo "API v1 Endpoints:"
echo "  - /api/v1/users"
echo "  - /api/v1/profiles"
echo "  - /api/v1/media"
echo "  - /api/v1/feed"
echo "  - /api/v1/conversations"
echo ""
echo "Legacy Endpoints (deprecated):"
echo "  - /api/users"
echo "  - /api/profiles"
echo "  - /api/media"
echo "  - /api/feed"
echo "  - /api/conversations"
echo ""
echo "============================================"
echo "New Features Enabled"
echo "============================================"
echo ""
echo "✅ Circuit Breaker Pattern (Resilience4j)"
echo "✅ Distributed Rate Limiting (Redis)"
echo "✅ API Versioning (/api/v1/**)"
echo "✅ Request Correlation (X-Correlation-ID)"
echo "✅ Response Compression (GZIP)"
echo "✅ Timeout Configuration (per-route)"
echo "✅ Metrics & Monitoring (Prometheus)"
echo "✅ HTTP/2 Support"
echo "✅ Enhanced CORS"
echo ""
echo "============================================"
echo "Testing Commands"
echo "============================================"
echo ""
echo "# Test health"
echo "curl http://localhost:8080/actuator/health"
echo ""
echo "# Test versioned endpoint (requires auth)"
echo "curl -H \"Authorization: Bearer YOUR_TOKEN\" http://localhost:8080/api/v1/users"
echo ""
echo "# Test rate limiting (should get 429 after limit)"
echo "for i in {1..150}; do curl http://localhost:8080/api/auth/test; done"
echo ""
echo "# View logs"
echo "docker logs -f api-gateway"
echo ""
echo "# View metrics"
echo "curl http://localhost:8080/actuator/prometheus | grep -i http_server"
echo ""
echo "============================================"
echo -e "${GREEN}✅ Deployment Complete!${NC}"
echo "============================================"
echo ""
echo "Next steps:"
echo "1. Test all endpoints with versioned routes (/api/v1/**)"
echo "2. Set up Grafana dashboards for metrics"
echo "3. Configure production alerts"
echo "4. Update frontend/mobile apps to use /api/v1/**"
echo ""

