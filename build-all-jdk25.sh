#!/usr/bin/env bash
# Build all services with JDK 25

set -e

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${YELLOW}Building all services with JDK 25...${NC}"

# Set JAVA_HOME to JDK 25
export JAVA_HOME=/opt/jdk-25
export PATH=$JAVA_HOME/bin:$PATH

# Verify Java version
echo -e "${YELLOW}Checking Java version...${NC}"
java -version 2>&1 | head -1

cd /home/srikanth-r/Desktop/social-media-backend

# Build services
services=(
    "eureka-server"
    "api-gateway"
    "auth-service"
    "user-service"
    "media-service"
    "feed-service"
    "messaging-service"
)

for service in "${services[@]}"; do
    echo -e "${YELLOW}Building $service...${NC}"
    if mvn -f $service/pom.xml clean package -DskipTests -q; then
        echo -e "${GREEN}✓ $service built successfully${NC}"
    else
        echo -e "${RED}✗ $service build failed${NC}"
        exit 1
    fi
done

echo -e "${GREEN}✓ All services built successfully!${NC}"

