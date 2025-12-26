#!/bin/bash

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m'

echo "╔══════════════════════════════════════════════════════════════╗"
echo "║   Pre-Flight Check: Verify All Connections                   ║"
echo "╚══════════════════════════════════════════════════════════════╝"
echo ""

ERRORS=0
WARNINGS=0

# Function to check service
check_service() {
    local name=$1
    local cmd=$2

    if eval "$cmd" &>/dev/null; then
        echo -e "  ${GREEN}✓${NC} $name"
        return 0
    else
        echo -e "  ${RED}✗${NC} $name"
        ((ERRORS++))
        return 1
    fi
}

# Function to check optional service
check_optional() {
    local name=$1
    local cmd=$2

    if eval "$cmd" &>/dev/null; then
        echo -e "  ${GREEN}✓${NC} $name"
        return 0
    else
        echo -e "  ${YELLOW}⚠${NC} $name (optional)"
        ((WARNINGS++))
        return 1
    fi
}

echo -e "${CYAN}1. Infrastructure Services${NC}"
echo "───────────────────────────────────────────────────────────────"
check_service "PostgreSQL" "systemctl is-active postgresql"
check_service "MongoDB" "systemctl is-active mongod"
check_service "RabbitMQ" "systemctl is-active rabbitmq-server"
check_optional "Redis" "systemctl is-active redis || systemctl is-active redis-server"

echo ""
echo -e "${CYAN}2. PostgreSQL Databases${NC}"
echo "───────────────────────────────────────────────────────────────"
check_service "authdb exists" "sudo -u postgres psql -lqt | cut -d \| -f 1 | grep -qw authdb"
check_service "userdb exists" "sudo -u postgres psql -lqt | cut -d \| -f 1 | grep -qw userdb"
check_service "mediadb exists" "sudo -u postgres psql -lqt | cut -d \| -f 1 | grep -qw mediadb"

echo ""
echo -e "${CYAN}3. Database Connectivity${NC}"
echo "───────────────────────────────────────────────────────────────"
check_service "PostgreSQL connection (port 5432)" "PGPASSWORD=postgres psql -h localhost -p 5432 -U postgres -d authdb -c 'SELECT 1'"
check_service "MongoDB connection (port 27017)" "mongosh --quiet mongodb://admin:admin123@localhost:27017/?authSource=admin --eval 'db.adminCommand({ping:1})' 2>/dev/null"

echo ""
echo -e "${CYAN}4. Service Ports Available${NC}"
echo "───────────────────────────────────────────────────────────────"
for port in 8080 8081 8082 8083 8084 8085 8086 8087 5000; do
    if ! lsof -Pi :$port -sTCP:LISTEN -t >/dev/null 2>&1; then
        echo -e "  ${GREEN}✓${NC} Port $port available"
    else
        echo -e "  ${YELLOW}⚠${NC} Port $port in use (will be stopped)"
    fi
done

echo ""
echo -e "${CYAN}5. Build Tools${NC}"
echo "───────────────────────────────────────────────────────────────"
check_service "Java installed" "command -v java"
check_service "Maven installed" "command -v mvn"

echo ""
echo "═══════════════════════════════════════════════════════════════"

if [ $ERRORS -eq 0 ]; then
    echo -e "${GREEN}✅ All required services are ready!${NC}"
    if [ $WARNINGS -gt 0 ]; then
        echo -e "${YELLOW}⚠️  $WARNINGS optional service(s) not available${NC}"
    fi
    echo ""
    echo "You can now start the services with:"
    echo "  ./run-all-native.sh"
    exit 0
else
    echo -e "${RED}❌ Found $ERRORS error(s) that must be fixed${NC}"
    echo ""
    echo "Please fix the errors above before starting services."
    echo "Run: ./setup-native-local.sh"
    exit 1
fi

