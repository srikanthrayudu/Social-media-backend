#!/bin/bash

# Comprehensive Security Fix and Service Startup Script
# This script ensures all security configurations are properly loaded and services start correctly

set -e

echo "=========================================="
echo "🔒 SECURITY FIX & SERVICE STARTUP SCRIPT"
echo "=========================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Load environment variables
echo -e "${BLUE}📋 Loading environment variables...${NC}"
if [ -f .env.local ]; then
    source .env.local
    echo -e "${GREEN}✓ Environment variables loaded${NC}"
else
    echo -e "${RED}✗ .env.local not found! Creating default...${NC}"
    cat > .env.local << 'EOF'
# Local Development Environment Variables
export AUTH_JWT_SECRET="MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345"
export SPRING_DATASOURCE_USERNAME="postgres"
export SPRING_DATASOURCE_PASSWORD="postgres"
export REDIS_HOST="localhost"
export REDIS_PORT="6379"
export RABBITMQ_HOST="localhost"
export RABBITMQ_PORT="5672"
export RABBITMQ_USERNAME="guest"
export RABBITMQ_PASSWORD="guest"
export MONGODB_HOST="localhost"
export MONGODB_PORT="27017"
export MONGODB_USERNAME="admin"
export MONGODB_PASSWORD="admin123"
export MINIO_ENDPOINT="http://localhost:9000"
export MINIO_ACCESS_KEY="minioadmin"
export MINIO_SECRET_KEY="minioadmin"
export AUTH_SERVICE_URL="http://localhost:8084"
export USER_SERVICE_URL="http://localhost:8081"
export MEDIA_SERVICE_URL="http://localhost:8082"
export FEED_SERVICE_URL="http://localhost:8083"
export COMMENT_SERVICE_URL="http://localhost:8085"
export SOCIAL_GRAPH_SERVICE_URL="http://localhost:8086"
export MESSAGING_SERVICE_URL="http://localhost:8087"
export ML_MODEL_URL="http://localhost:5000"
export SPRING_PROFILES_ACTIVE="default"
export APP_SECURITY_ENABLED="false"
export CORS_ALLOWED_ORIGINS="http://localhost:3000,http://localhost:5173"
EOF
    source .env.local
    echo -e "${GREEN}✓ Default environment created and loaded${NC}"
fi

echo ""
echo -e "${BLUE}🔍 Verifying Security Configuration...${NC}"

# Verify JWT secret is set
if [ -z "$AUTH_JWT_SECRET" ]; then
    echo -e "${RED}✗ AUTH_JWT_SECRET not set!${NC}"
    exit 1
else
    echo -e "${GREEN}✓ JWT Secret configured${NC}"
fi

# Verify CORS origins
if [ -z "$CORS_ALLOWED_ORIGINS" ]; then
    export CORS_ALLOWED_ORIGINS="http://localhost:3000,http://localhost:5173"
    echo -e "${YELLOW}⚠ CORS_ALLOWED_ORIGINS not set, using default: $CORS_ALLOWED_ORIGINS${NC}"
else
    echo -e "${GREEN}✓ CORS origins configured: $CORS_ALLOWED_ORIGINS${NC}"
fi

# Verify service URLs
echo -e "${GREEN}✓ Service URLs:${NC}"
echo "  - Auth Service: $AUTH_SERVICE_URL"
echo "  - User Service: $USER_SERVICE_URL"
echo "  - Media Service: $MEDIA_SERVICE_URL"
echo "  - Feed Service: $FEED_SERVICE_URL"

echo ""
echo -e "${BLUE}🏗️  Building Services...${NC}"

# Function to build a service
build_service() {
    local service_name=$1
    local service_path=$2

    echo ""
    echo -e "${YELLOW}Building $service_name...${NC}"
    cd "$service_path"

    if mvn clean package -DskipTests -q; then
        echo -e "${GREEN}✓ $service_name built successfully${NC}"
        cd - > /dev/null
        return 0
    else
        echo -e "${RED}✗ $service_name build failed${NC}"
        cd - > /dev/null
        return 1
    fi
}

# Build services in correct order
build_service "API Gateway" "api-gateway" || exit 1
build_service "Auth Service" "auth-service" || exit 1
build_service "User Service" "user-service" || exit 1

echo ""
echo -e "${BLUE}🚀 Starting Services...${NC}"
echo ""

# Create logs directory
mkdir -p logs/local

# Function to start a service
start_service() {
    local service_name=$1
    local service_path=$2
    local log_file=$3

    echo -e "${YELLOW}Starting $service_name...${NC}"
    cd "$service_path"

    # Kill any existing process on the service port
    local port=$(grep "server.port" src/main/resources/application*.* 2>/dev/null | head -1 | cut -d'=' -f2 | tr -d ' ')
    if [ ! -z "$port" ]; then
        lsof -ti:$port | xargs kill -9 2>/dev/null || true
    fi

    # Start the service in background
    nohup mvn spring-boot:run > "../logs/local/$log_file" 2>&1 &
    local pid=$!
    echo $pid > "../logs/local/$service_name.pid"

    echo -e "${GREEN}✓ $service_name started (PID: $pid, Port: $port)${NC}"
    echo "  Log: logs/local/$log_file"
    cd - > /dev/null
}

# Start services in correct order (dependencies first)
start_service "Auth Service" "auth-service" "auth-service.log"
sleep 5

start_service "User Service" "user-service" "user-service.log"
sleep 3

start_service "API Gateway" "api-gateway" "api-gateway.log"
sleep 5

echo ""
echo -e "${BLUE}⏳ Waiting for services to be ready...${NC}"
sleep 10

echo ""
echo -e "${BLUE}🔍 Checking Service Health...${NC}"

# Function to check service health
check_health() {
    local service_name=$1
    local port=$2

    if curl -s -f "http://localhost:$port/actuator/health" > /dev/null 2>&1; then
        echo -e "${GREEN}✓ $service_name is healthy (port $port)${NC}"
        return 0
    else
        echo -e "${RED}✗ $service_name is not responding (port $port)${NC}"
        return 1
    fi
}

# Check all services
check_health "Auth Service" 8084
check_health "User Service" 8081
check_health "API Gateway" 8080

echo ""
echo -e "${BLUE}🧪 Testing Authentication Flow...${NC}"
echo ""

# Test registration
echo -e "${YELLOW}Testing registration endpoint...${NC}"
REGISTER_RESPONSE=$(curl -s -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser'$(date +%s)'",
    "email": "test'$(date +%s)'@example.com",
    "password": "Test@1234"
  }')

if echo "$REGISTER_RESPONSE" | grep -q "id"; then
    echo -e "${GREEN}✓ Registration successful${NC}"
    echo "  Response: $REGISTER_RESPONSE"
else
    echo -e "${RED}✗ Registration failed${NC}"
    echo "  Response: $REGISTER_RESPONSE"
fi

echo ""
echo "=========================================="
echo -e "${GREEN}✅ SECURITY FIX & STARTUP COMPLETE${NC}"
echo "=========================================="
echo ""
echo -e "${BLUE}Services Status:${NC}"
echo "  - API Gateway:  http://localhost:8080"
echo "  - Auth Service: http://localhost:8084"
echo "  - User Service: http://localhost:8081"
echo ""
echo -e "${BLUE}Next Steps:${NC}"
echo "  1. Check logs in: logs/local/"
echo "  2. Test frontend at: http://localhost:5173"
echo "  3. API Gateway health: http://localhost:8080/actuator/health"
echo ""
echo -e "${YELLOW}To stop services:${NC}"
echo "  pkill -f spring-boot:run"
echo "  # Or kill individual services using PIDs in logs/local/*.pid"
echo ""

