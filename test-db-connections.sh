#!/bin/bash

# Database Connection Testing Script
# Tests all database connections for the social media backend

echo "=========================================="
echo "🔍 Database Connection Testing Script"
echo "=========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to test PostgreSQL connection
test_postgres() {
    local name=$1
    local host=$2
    local port=$3
    local db=$4
    local user=$5

    echo -n "Testing ${name}... "

    if command -v psql &> /dev/null; then
        if PGPASSWORD=postgres psql -h ${host} -p ${port} -U ${user} -d ${db} -c "SELECT 1" &> /dev/null; then
            echo -e "${GREEN}✅ Connected${NC}"
            return 0
        else
            echo -e "${RED}❌ Failed${NC}"
            return 1
        fi
    else
        echo -e "${YELLOW}⚠️  psql not installed, using docker${NC}"
        if docker exec -it postgres-${name} psql -U ${user} -d ${db} -c "SELECT 1" &> /dev/null; then
            echo -e "${GREEN}✅ Connected (via docker)${NC}"
            return 0
        else
            echo -e "${RED}❌ Failed${NC}"
            return 1
        fi
    fi
}

# Function to test MongoDB connection
test_mongodb() {
    echo -n "Testing MongoDB... "

    if command -v mongosh &> /dev/null; then
        if mongosh "mongodb://localhost:27017/messaging" --eval "db.adminCommand('ping')" &> /dev/null; then
            echo -e "${GREEN}✅ Connected${NC}"
            return 0
        else
            echo -e "${RED}❌ Failed${NC}"
            return 1
        fi
    else
        echo -e "${YELLOW}⚠️  mongosh not installed, using docker${NC}"
        if docker exec -it mongodb mongosh messaging --eval "db.adminCommand('ping')" &> /dev/null; then
            echo -e "${GREEN}✅ Connected (via docker)${NC}"
            return 0
        else
            echo -e "${RED}❌ Failed${NC}"
            return 1
        fi
    fi
}

# Function to test Redis connection
test_redis() {
    echo -n "Testing Redis... "

    if command -v redis-cli &> /dev/null; then
        if redis-cli -h localhost -p 6379 ping &> /dev/null; then
            echo -e "${GREEN}✅ Connected${NC}"
            return 0
        else
            echo -e "${RED}❌ Failed${NC}"
            return 1
        fi
    else
        echo -e "${YELLOW}⚠️  redis-cli not installed, using docker${NC}"
        if docker exec -it redis redis-cli ping &> /dev/null; then
            echo -e "${GREEN}✅ Connected (via docker)${NC}"
            return 0
        else
            echo -e "${RED}❌ Failed${NC}"
            return 1
        fi
    fi
}

# Function to test MinIO connection
test_minio() {
    echo -n "Testing MinIO... "

    if curl -s -f http://localhost:9000/minio/health/live &> /dev/null; then
        echo -e "${GREEN}✅ Connected${NC}"
        return 0
    else
        echo -e "${RED}❌ Failed${NC}"
        return 1
    fi
}

# Function to test RabbitMQ connection
test_rabbitmq() {
    echo -n "Testing RabbitMQ... "

    if curl -s -f -u guest:guest http://localhost:15672/api/overview &> /dev/null; then
        echo -e "${GREEN}✅ Connected${NC}"
        return 0
    else
        echo -e "${RED}❌ Failed${NC}"
        return 1
    fi
}

# Check if Docker is running
echo "1️⃣  Checking Docker status..."
if ! docker info &> /dev/null; then
    echo -e "${RED}❌ Docker is not running!${NC}"
    exit 1
fi
echo -e "${GREEN}✅ Docker is running${NC}"
echo ""

# Check if containers are running
echo "2️⃣  Checking Docker containers..."
RUNNING=$(docker-compose ps --services --filter "status=running" 2>/dev/null | wc -l)
TOTAL=$(docker-compose ps --services 2>/dev/null | wc -l)
echo "Running containers: ${RUNNING}/${TOTAL}"

if [ "$RUNNING" -eq 0 ]; then
    echo -e "${RED}❌ No containers running. Start with: docker-compose up -d${NC}"
    exit 1
fi
echo ""

# Test PostgreSQL databases
echo "3️⃣  Testing PostgreSQL Databases..."
test_postgres "auth" "localhost" "5432" "authdb" "postgres"
test_postgres "media" "localhost" "5433" "mediadb" "postgres"
test_postgres "user" "localhost" "5434" "userdb" "postgres"
echo ""

# Test MongoDB
echo "4️⃣  Testing MongoDB..."
test_mongodb
echo ""

# Test Redis
echo "5️⃣  Testing Redis Cache..."
test_redis
echo ""

# Test MinIO
echo "6️⃣  Testing MinIO Object Storage..."
test_minio
echo ""

# Test RabbitMQ
echo "7️⃣  Testing RabbitMQ Message Queue..."
test_rabbitmq
echo ""

# Test application services
echo "8️⃣  Testing Application Services..."
SERVICES=("eureka-server:8761" "api-gateway:8080" "auth-service:8084" "user-service:8081" "media-service:8082" "feed-service:8083" "messaging-service:8087" "ml-model:5000")

for SERVICE in "${SERVICES[@]}"; do
    IFS=':' read -r NAME PORT <<< "$SERVICE"
    echo -n "Testing ${NAME}... "

    if curl -s -f http://localhost:${PORT}/actuator/health &> /dev/null; then
        echo -e "${GREEN}✅ Healthy${NC}"
    elif curl -s -f http://localhost:${PORT}/health &> /dev/null; then
        echo -e "${GREEN}✅ Healthy${NC}"
    else
        echo -e "${RED}❌ Unhealthy${NC}"
    fi
done
echo ""

# Network connectivity test inside Docker
echo "9️⃣  Testing Internal Docker Network..."
echo -n "Auth Service -> Database... "
if docker exec -it auth-service sh -c "nc -zv postgres-auth 5432" &> /dev/null; then
    echo -e "${GREEN}✅ Connected${NC}"
else
    echo -e "${RED}❌ Failed${NC}"
fi

echo -n "Media Service -> Database... "
if docker exec -it media-service sh -c "nc -zv postgres-media 5432" &> /dev/null; then
    echo -e "${GREEN}✅ Connected${NC}"
else
    echo -e "${RED}❌ Failed${NC}"
fi

echo -n "User Service -> Database... "
if docker exec -it user-service sh -c "nc -zv postgres-user 5432" &> /dev/null; then
    echo -e "${GREEN}✅ Connected${NC}"
else
    echo -e "${RED}❌ Failed${NC}"
fi

echo -n "Messaging Service -> MongoDB... "
if docker exec -it messaging-service sh -c "nc -zv mongodb 27017" &> /dev/null; then
    echo -e "${GREEN}✅ Connected${NC}"
else
    echo -e "${RED}❌ Failed${NC}"
fi
echo ""

echo "=========================================="
echo "✨ Connection Testing Complete!"
echo "=========================================="
echo ""
echo "📝 Note: If you see failures, check:"
echo "   1. Docker containers are running: docker-compose ps"
echo "   2. Check logs: docker-compose logs [service-name]"
echo "   3. Restart services: docker-compose restart"
echo ""

