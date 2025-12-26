#!/bin/bash

echo "╔══════════════════════════════════════════════════════════════╗"
echo "║     Infrastructure Connection Verification                   ║"
echo "╚══════════════════════════════════════════════════════════════╝"
echo ""

# Color codes
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

check_service() {
    local service=$1
    local check_cmd=$2

    echo -n "Checking $service... "
    if eval "$check_cmd" &>/dev/null; then
        echo -e "${GREEN}✓ Connected${NC}"
        return 0
    else
        echo -e "${RED}✗ Failed${NC}"
        return 1
    fi
}

echo "📋 CHECKING SERVICES STATUS"
echo "═══════════════════════════════════════════════════════════════"

# PostgreSQL
echo ""
echo "🐘 PostgreSQL:"
echo "---"
check_service "PostgreSQL Service" "systemctl is-active postgresql"
check_service "PostgreSQL Connection" "sudo -u postgres psql -c '\l' -t"

# Check databases
echo ""
echo "PostgreSQL Databases:"
DB_LIST=$(sudo -u postgres psql -t -c "SELECT datname FROM pg_database WHERE datname IN ('authdb', 'userdb', 'mediadb');")
for db in authdb userdb mediadb; do
    if echo "$DB_LIST" | grep -q "$db"; then
        echo -e "  $db: ${GREEN}✓ Exists${NC}"
    else
        echo -e "  $db: ${YELLOW}⚠ Not found${NC}"
    fi
done

# MongoDB
echo ""
echo "🍃 MongoDB:"
echo "---"
check_service "MongoDB Service" "systemctl is-active mongod"
check_service "MongoDB Connection" "mongosh --quiet mongodb://admin:admin123@localhost:27017/?authSource=admin --eval 'db.adminCommand({ping:1})'"

# Check MongoDB databases
echo ""
echo "MongoDB Databases:"
MONGO_DBS=$(mongosh --quiet mongodb://admin:admin123@localhost:27017/?authSource=admin --eval "db.adminCommand('listDatabases').databases.map(d => d.name).join(' ')" 2>/dev/null)
for db in commentdb messaging socialgraphdb social_graph; do
    if echo "$MONGO_DBS" | grep -q "$db"; then
        echo -e "  $db: ${GREEN}✓ Exists${NC}"
    else
        echo -e "  $db: ${YELLOW}⚠ Not found (will be created on first use)${NC}"
    fi
done

# RabbitMQ
echo ""
echo "🐰 RabbitMQ:"
echo "---"
check_service "RabbitMQ Service" "systemctl is-active rabbitmq-server"
check_service "RabbitMQ Management" "curl -s -u guest:guest http://localhost:15672/api/overview"
check_service "RabbitMQ AMQP Port" "nc -zv localhost 5672"

# Redis
echo ""
echo "📦 Redis:"
echo "---"
if systemctl is-active redis &>/dev/null || systemctl is-active redis-server &>/dev/null; then
    check_service "Redis Service" "systemctl is-active redis || systemctl is-active redis-server"
    check_service "Redis Connection" "redis-cli ping"
else
    echo -e "${YELLOW}⚠ Redis is not installed/running (optional)${NC}"
fi

# MinIO
echo ""
echo "🗄️  MinIO:"
echo "---"
if curl -sf http://localhost:9000/minio/health/live &>/dev/null; then
    check_service "MinIO Server" "curl -sf http://localhost:9000/minio/health/live"
    check_service "MinIO Console" "curl -sf http://localhost:9001"
    echo -e "  MinIO: ${GREEN}✓ Running${NC}"
else
    echo -e "  ${YELLOW}⚠ MinIO is not running (optional)${NC}"
    echo -e "    Start with: systemctl start minio"
fi

# Java & Maven
echo ""
echo "☕ Java & Maven:"
echo "---"
if command -v java &>/dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | head -n 1)
    echo -e "  Java: ${GREEN}✓ Installed${NC}"
    echo "    Version: $JAVA_VERSION"
else
    echo -e "  Java: ${RED}✗ Not found${NC}"
fi

if command -v mvn &>/dev/null; then
    MVN_VERSION=$(mvn -version 2>&1 | head -n 1)
    echo -e "  Maven: ${GREEN}✓ Installed${NC}"
    echo "    Version: $MVN_VERSION"
else
    echo -e "  Maven: ${RED}✗ Not found${NC}"
fi

# Port availability check
echo ""
echo "🔌 PORT AVAILABILITY CHECK"
echo "═══════════════════════════════════════════════════════════════"
echo ""

check_port() {
    local port=$1
    local service=$2

    if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null 2>&1; then
        local pid=$(lsof -Pi :$port -sTCP:LISTEN -t)
        local process=$(ps -p $pid -o comm= 2>/dev/null || echo "unknown")
        echo -e "  Port $port ($service): ${YELLOW}⚠ In use by $process (pid: $pid)${NC}"
    else
        echo -e "  Port $port ($service): ${GREEN}✓ Available${NC}"
    fi
}

check_port 5432 "PostgreSQL"
check_port 27017 "MongoDB"
check_port 5672 "RabbitMQ AMQP"
check_port 15672 "RabbitMQ Management"
check_port 6379 "Redis"
check_port 9000 "MinIO Server"
check_port 9001 "MinIO Console"
check_port 8080 "API Gateway"
check_port 8081 "User Service"
check_port 8082 "Media Service"
check_port 8083 "Feed Service"
check_port 8084 "Auth Service"
check_port 8085 "Comment Service"
check_port 8086 "Social Graph Service"
check_port 8087 "Messaging Service"
check_port 5000 "ML Model Service"

# Summary
echo ""
echo "═══════════════════════════════════════════════════════════════"
echo "📊 CONNECTION STRING SUMMARY"
echo "═══════════════════════════════════════════════════════════════"
echo ""
echo "PostgreSQL:"
echo "  Auth DB:  jdbc:postgresql://localhost:5432/authdb"
echo "  User DB:  jdbc:postgresql://localhost:5432/userdb"
echo "  Media DB: jdbc:postgresql://localhost:5432/mediadb"
echo "  Username: postgres"
echo "  Password: postgres"
echo ""
echo "MongoDB:"
echo "  URI: mongodb://admin:admin123@localhost:27017/?authSource=admin"
echo "  Databases: commentdb, messaging, socialgraphdb"
echo ""
echo "RabbitMQ:"
echo "  Host: localhost"
echo "  Port: 5672"
echo "  Management UI: http://localhost:15672"
echo "  Username: guest"
echo "  Password: guest"
echo ""
echo "Redis:"
echo "  Host: localhost"
echo "  Port: 6379"
echo ""
echo "MinIO:"
echo "  Server: http://localhost:9000"
echo "  Console: http://localhost:9001"
echo "  Access Key: minioadmin"
echo "  Secret Key: minioadmin"
echo "  Buckets: reels (videos), posts (images)"
echo ""
echo "═══════════════════════════════════════════════════════════════"
echo "Verification complete!"
echo "═══════════════════════════════════════════════════════════════"

