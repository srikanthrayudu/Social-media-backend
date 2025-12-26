#!/bin/bash

# Script to verify which configuration file a service is using
# Usage: ./check-active-config.sh [service-port] [service-name]

SERVICE_PORT=${1:-8081}
SERVICE_NAME=${2:-user-service}

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo "╔══════════════════════════════════════════════════════════════╗"
echo "║  Active Configuration Checker                                ║"
echo "╚══════════════════════════════════════════════════════════════╝"
echo ""
echo "Checking: $SERVICE_NAME on port $SERVICE_PORT"
echo "═══════════════════════════════════════════════════════════════"
echo ""

# Check if service is running
echo -n "1. Checking if service is running... "
if curl -s http://localhost:$SERVICE_PORT/actuator/health > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Running${NC}"
else
    echo -e "${RED}✗ Not running${NC}"
    echo ""
    echo "Start the service first:"
    echo "  cd $SERVICE_NAME && mvn spring-boot:run"
    exit 1
fi

echo ""
echo "2. Checking active configuration..."
echo "───────────────────────────────────────────────────────────────"

# Check datasource URL (for services that use database)
DB_URL=$(curl -s http://localhost:$SERVICE_PORT/actuator/env/spring.datasource.url 2>/dev/null | jq -r '.property.value' 2>/dev/null)

if [ ! -z "$DB_URL" ] && [ "$DB_URL" != "null" ]; then
    echo "Database URL: $DB_URL"
    echo ""

    if [[ "$DB_URL" == *"localhost"* ]]; then
        echo -e "${GREEN}✓ Using LOCAL configuration${NC}"
        echo "  Source: application.properties"
        echo "  Connection: localhost infrastructure"
    elif [[ "$DB_URL" == *"postgres-"* ]] || [[ "$DB_URL" == *"mongodb"* ]]; then
        echo -e "${YELLOW}⚠ Using DOCKER configuration${NC}"
        echo "  Source: application.yml"
        echo "  Connection: Docker service names"
        echo ""
        echo -e "${RED}WARNING: This is wrong for local deployment!${NC}"
    else
        echo -e "${YELLOW}⚠ Unknown database URL pattern${NC}"
    fi
fi

# Check MongoDB URI (for MongoDB services)
MONGO_URI=$(curl -s http://localhost:$SERVICE_PORT/actuator/env/spring.data.mongodb.uri 2>/dev/null | jq -r '.property.value' 2>/dev/null)

if [ ! -z "$MONGO_URI" ] && [ "$MONGO_URI" != "null" ]; then
    echo "MongoDB URI: $MONGO_URI"
    echo ""

    if [[ "$MONGO_URI" == *"localhost"* ]]; then
        echo -e "${GREEN}✓ Using LOCAL configuration${NC}"
        echo "  Source: application.properties"
        echo "  Connection: localhost:27017"
    elif [[ "$MONGO_URI" == *"mongodb:"* ]]; then
        echo -e "${YELLOW}⚠ Using DOCKER configuration${NC}"
        echo "  Source: application.yml"
        echo "  Connection: Docker mongodb service"
    fi
fi

echo ""
echo "3. Checking active Spring profiles..."
echo "───────────────────────────────────────────────────────────────"

PROFILES=$(curl -s http://localhost:$SERVICE_PORT/actuator/env/spring.profiles.active 2>/dev/null | jq -r '.property.value' 2>/dev/null)

if [ -z "$PROFILES" ] || [ "$PROFILES" == "null" ]; then
    echo "Active profiles: ${YELLOW}none (default)${NC}"
    echo ""
    echo "No profile means Spring Boot loads ALL config files:"
    echo "  • application.properties"
    echo "  • application.yml"
    echo "  → .properties takes precedence for duplicate keys"
else
    echo -e "Active profiles: ${GREEN}$PROFILES${NC}"
fi

echo ""
echo "4. Configuration sources loaded..."
echo "───────────────────────────────────────────────────────────────"

CONFIG_SOURCES=$(curl -s http://localhost:$SERVICE_PORT/actuator/env 2>/dev/null | \
  jq -r '.propertySources[] | select(.name | contains("application")) | .name' 2>/dev/null)

if [ ! -z "$CONFIG_SOURCES" ]; then
    echo "$CONFIG_SOURCES" | while read source; do
        if [[ "$source" == *"application.properties"* ]]; then
            echo -e "${GREEN}✓${NC} $source"
        elif [[ "$source" == *"application.yml"* ]]; then
            echo -e "${BLUE}→${NC} $source"
        else
            echo "  $source"
        fi
    done
else
    echo "Could not retrieve configuration sources"
    echo "Make sure actuator endpoints are exposed:"
    echo "  management.endpoints.web.exposure.include=env,health"
fi

echo ""
echo "5. Key configuration values..."
echo "───────────────────────────────────────────────────────────────"

# Check Redis host (if applicable)
REDIS_HOST=$(curl -s http://localhost:$SERVICE_PORT/actuator/env/spring.data.redis.host 2>/dev/null | jq -r '.property.value' 2>/dev/null)
if [ ! -z "$REDIS_HOST" ] && [ "$REDIS_HOST" != "null" ]; then
    echo "Redis host: $REDIS_HOST"
    if [ "$REDIS_HOST" == "localhost" ]; then
        echo -e "  ${GREEN}✓ Local configuration${NC}"
    else
        echo -e "  ${YELLOW}⚠ Docker configuration${NC}"
    fi
fi

# Check RabbitMQ host (if applicable)
RABBITMQ_HOST=$(curl -s http://localhost:$SERVICE_PORT/actuator/env/spring.rabbitmq.host 2>/dev/null | jq -r '.property.value' 2>/dev/null)
if [ ! -z "$RABBITMQ_HOST" ] && [ "$RABBITMQ_HOST" != "null" ]; then
    echo "RabbitMQ host: $RABBITMQ_HOST"
    if [ "$RABBITMQ_HOST" == "localhost" ]; then
        echo -e "  ${GREEN}✓ Local configuration${NC}"
    else
        echo -e "  ${YELLOW}⚠ Docker configuration${NC}"
    fi
fi

# Check MinIO endpoint (if applicable)
MINIO_ENDPOINT=$(curl -s http://localhost:$SERVICE_PORT/actuator/env/media.s3.endpoint 2>/dev/null | jq -r '.property.value' 2>/dev/null)
if [ ! -z "$MINIO_ENDPOINT" ] && [ "$MINIO_ENDPOINT" != "null" ]; then
    echo "MinIO endpoint: $MINIO_ENDPOINT"
    if [[ "$MINIO_ENDPOINT" == *"localhost"* ]]; then
        echo -e "  ${GREEN}✓ Local configuration${NC}"
    else
        echo -e "  ${YELLOW}⚠ Docker configuration${NC}"
    fi
fi

echo ""
echo "═══════════════════════════════════════════════════════════════"
echo "Verification complete!"
echo "═══════════════════════════════════════════════════════════════"

