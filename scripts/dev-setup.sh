#!/bin/bash

# ============================================
# Development Environment Setup
# One-command setup for new developers
# ============================================

set -e

GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo "=========================================="
echo "Social Media Backend - Dev Environment Setup"
echo "=========================================="
echo ""

# Check prerequisites
echo "1. Checking Prerequisites..."
echo "-------------------------------------------"

command -v docker >/dev/null 2>&1 || { echo -e "${YELLOW}⚠${NC} Docker not found. Please install Docker first."; exit 1; }
echo -e "${GREEN}✓${NC} Docker installed"

command -v docker-compose >/dev/null 2>&1 || { echo -e "${YELLOW}⚠${NC} Docker Compose not found. Please install Docker Compose first."; exit 1; }
echo -e "${GREEN}✓${NC} Docker Compose installed"

if command -v java >/dev/null 2>&1; then
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
    echo -e "${GREEN}✓${NC} Java $JAVA_VERSION installed"
else
    echo -e "${YELLOW}⚠${NC} Java not found (optional for Docker-only development)"
fi

if command -v mvn >/dev/null 2>&1; then
    echo -e "${GREEN}✓${NC} Maven installed"
else
    echo -e "${YELLOW}⚠${NC} Maven not found (optional for Docker-only development)"
fi

echo ""

# Create necessary directories
echo "2. Creating Project Structure..."
echo "-------------------------------------------"
mkdir -p logs
mkdir -p docs/active
mkdir -p docs/archive
mkdir -p scripts
echo -e "${GREEN}✓${NC} Directories created"
echo ""

# Copy environment file
echo "3. Setting up Environment Configuration..."
echo "-------------------------------------------"
if [ ! -f .env ]; then
    if [ -f .env.example ]; then
        cp .env.example .env
        echo -e "${GREEN}✓${NC} Created .env from .env.example"
    else
        echo -e "${YELLOW}⚠${NC} No .env.example found, skipping"
    fi
else
    echo -e "${BLUE}ℹ${NC} .env already exists"
fi
echo ""

# Pull Docker images
echo "4. Pulling Docker Images..."
echo "-------------------------------------------"
echo "This may take a few minutes..."
docker-compose pull
echo -e "${GREEN}✓${NC} Images pulled"
echo ""

# Build services
echo "5. Building Services..."
echo "-------------------------------------------"
echo "Building all microservices (this may take 5-10 minutes)..."
docker-compose build
echo -e "${GREEN}✓${NC} Services built"
echo ""

# Start infrastructure first
echo "6. Starting Infrastructure..."
echo "-------------------------------------------"
docker-compose up -d postgres-auth postgres-user postgres-media postgres-feed postgres-messaging redis rabbitmq minio
echo "Waiting for databases to initialize..."
sleep 10
echo -e "${GREEN}✓${NC} Infrastructure started"
echo ""

# Start Eureka
echo "7. Starting Service Discovery..."
echo "-------------------------------------------"
docker-compose up -d eureka-server
echo "Waiting for Eureka to start..."
sleep 15
echo -e "${GREEN}✓${NC} Eureka Server started"
echo ""

# Start all services
echo "8. Starting All Services..."
echo "-------------------------------------------"
docker-compose up -d
echo "Waiting for services to register..."
sleep 20
echo -e "${GREEN}✓${NC} All services started"
echo ""

# Create demo user
echo "9. Creating Demo User..."
echo "-------------------------------------------"
if [ -f "./scripts/startup-with-demo.sh" ]; then
    ./scripts/startup-with-demo.sh --skip-compose
    echo -e "${GREEN}✓${NC} Demo user created"
else
    echo -e "${YELLOW}⚠${NC} Demo user script not found, skipping"
fi
echo ""

# Run health check
echo "10. Running Health Check..."
echo "-------------------------------------------"
if [ -f "./scripts/health-check.sh" ]; then
    ./scripts/health-check.sh
else
    echo -e "${YELLOW}⚠${NC} Health check script not found, skipping"
fi
echo ""

echo "=========================================="
echo -e "${GREEN}✓ Development Environment Ready!${NC}"
echo "=========================================="
echo ""
echo "Access Points:"
echo "  - API Gateway: http://localhost:8080"
echo "  - Eureka Dashboard: http://localhost:8761"
echo "  - RabbitMQ Console: http://localhost:15672 (guest/guest)"
echo "  - MinIO Console: http://localhost:9001 (minioadmin/minioadmin)"
echo ""
echo "Demo Credentials:"
echo "  - Username: demo_user"
echo "  - Password: demo123"
echo ""
echo "Next Steps:"
echo "  1. Test authentication:"
echo "     curl -X POST http://localhost:8080/auth/login \\"
echo "       -H 'Content-Type: application/json' \\"
echo "       -d '{\"username\":\"demo_user\",\"password\":\"demo123\"}'"
echo ""
echo "  2. View logs:"
echo "     docker-compose logs -f"
echo ""
echo "  3. Run health check:"
echo "     ./scripts/health-check.sh"
echo ""
echo "Documentation: docs/active/"
echo ""

