#!/usr/bin/env bash
# Complete setup: Install JDK 25, build and run all services

set -euo pipefail

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

echo -e "${YELLOW}=== Social Media Backend - JDK 25 Setup & Build ===${NC}\n"

# Step 1: Check/Install JDK 25
if [ ! -d "/opt/jdk-25" ] || [ ! -f "/opt/jdk-25/bin/java" ]; then
    echo -e "${YELLOW}Installing JDK 25...${NC}"
    cd /tmp
    curl -L -o jdk25.tar.gz https://download.java.net/java/GA/jdk25/35/GPL/openjdk-25_linux-x64_bin.tar.gz
    tar -xzf jdk25.tar.gz
    sudo mkdir -p /opt/jdk-25
    sudo cp -r jdk-25*/* /opt/jdk-25/
    rm -rf jdk-25* jdk25.tar.gz
    echo -e "${GREEN}✓ JDK 25 installed${NC}"
else
    echo -e "${GREEN}✓ JDK 25 already installed${NC}"
fi

# Step 2: Set JAVA_HOME
export JAVA_HOME=/opt/jdk-25
export PATH=$JAVA_HOME/bin:$PATH

echo -e "\n${YELLOW}Java Version:${NC}"
java -version

# Step 3: Create toolchains.xml if not exists
mkdir -p ~/.m2
if [ ! -f ~/.m2/toolchains.xml ]; then
    cat > ~/.m2/toolchains.xml <<'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<toolchains>
  <toolchain>
    <type>jdk</type>
    <provides>
      <version>25</version>
    </provides>
    <configuration>
      <jdkHome>/opt/jdk-25</jdkHome>
    </configuration>
  </toolchain>
</toolchains>
EOF
    echo -e "${GREEN}✓ Created Maven toolchains.xml${NC}"
fi

# Step 4: Build all services
echo -e "\n${YELLOW}Building all services...${NC}\n"
cd /home/srikanth-r/Desktop/social-media-backend

services=(
    "eureka-server"
    "user-service"
    "media-service"
    "auth-service"
    "messaging-service"
    "feed-service"
    "api-gateway"
)

for service in "${services[@]}"; do
    echo -e "${YELLOW}Building $service...${NC}"
    if mvn -f $service/pom.xml clean package -DskipTests; then
        echo -e "${GREEN}✓ $service built${NC}\n"
    else
        echo -e "${RED}✗ $service failed${NC}"
        exit 1
    fi
done

echo -e "${GREEN}✓✓✓ All services built successfully! ✓✓✓${NC}\n"

# Step 5: Instructions to run
cat <<'INSTRUCTIONS'

=============================================================
NEXT: Run Services Locally
=============================================================

1. Start Infrastructure (if not running):
   docker compose -f docker-compose.infra-only.yml up -d

2. Set environment (add to ~/.bashrc for persistence):
   export JAVA_HOME=/opt/jdk-25
   export PATH=$JAVA_HOME/bin:$PATH
   export EUREKA_CLIENT_SERVICEURL_DEFAULTZONE="http://localhost:8761/eureka/"
   export JWT_SECRET="a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ"

3. Start services in separate terminals:

   # Terminal 1: Eureka
   mvn -f eureka-server/pom.xml spring-boot:run

   # Terminal 2: User Service
   export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5434/userdb"
   mvn -f user-service/pom.xml spring-boot:run

   # Terminal 3: Media Service
   export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5433/mediadb"
   mvn -f media-service/pom.xml spring-boot:run

   # Terminal 4: Messaging Service
   export WEBSOCKET_ALLOWED_ORIGINS="http://localhost:3000,http://localhost:5173"
   mvn -f messaging-service/pom.xml spring-boot:run

   # Terminal 5: Auth Service
   export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/authdb"
   mvn -f auth-service/pom.xml spring-boot:run

   # Terminal 6: ML Model
   cd ml-model && source venv/bin/activate && export PORT=5000 && python main.py

   # Terminal 7: Feed Service
   export FEED_ML_BASE_URL="http://localhost:5000"
   export FEED_USER_BASE_URL="http://localhost:8081"
   export FEED_MEDIA_BASE_URL="http://localhost:8082"
   mvn -f feed-service/pom.xml spring-boot:run

   # Terminal 8: API Gateway
   mvn -f api-gateway/pom.xml spring-boot:run

4. Verify:
   http://localhost:8761  (Eureka Dashboard)
   http://localhost:8080/actuator/health  (Gateway)

See LOCAL_DEV_QUICK_REFERENCE.md for detailed instructions.

=============================================================

INSTRUCTIONS


