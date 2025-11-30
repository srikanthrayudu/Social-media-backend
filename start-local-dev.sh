#!/usr/bin/env bash
# Local Development Startup Guide
# Run infrastructure in Docker, all app services on host

set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$REPO_ROOT"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

print_header() {
    echo -e "${BLUE}===================================================${NC}"
    echo -e "${BLUE}$1${NC}"
    echo -e "${BLUE}===================================================${NC}"
}

print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

print_info() {
    echo -e "${BLUE}ℹ $1${NC}"
}

# Check prerequisites
check_prerequisites() {
    print_header "Checking Prerequisites"

    # Check Java 25
    if command -v java &> /dev/null; then
        JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
        if [[ "$JAVA_VERSION" == "25" ]]; then
            print_success "Java 25 found: $(java -version 2>&1 | head -n 1)"
        else
            print_warning "Java version is $JAVA_VERSION, but 25 is recommended"
            print_info "Set JAVA_HOME to JDK 25 if you have it installed"
        fi
    else
        print_error "Java not found in PATH"
        exit 1
    fi

    # Check Maven
    if command -v mvn &> /dev/null; then
        print_success "Maven found: $(mvn -version | head -n 1)"
    else
        print_error "Maven not found. Please install Maven."
        exit 1
    fi

    # Check Python
    if command -v python3 &> /dev/null; then
        print_success "Python3 found: $(python3 --version)"
    else
        print_error "Python3 not found"
        exit 1
    fi

    # Check Docker
    if command -v docker &> /dev/null; then
        print_success "Docker found: $(docker --version)"
    else
        print_error "Docker not found"
        exit 1
    fi

    echo ""
}

# Start infrastructure
start_infra() {
    print_header "Starting Infrastructure (Docker)"

    print_info "Starting databases, Redis, MinIO, MongoDB, RabbitMQ..."
    docker compose -f docker-compose.infra-only.yml up -d

    print_info "Waiting for healthchecks..."
    sleep 5

    # Check container status
    if docker ps --filter "name=postgres-auth" --filter "status=running" | grep -q postgres-auth; then
        print_success "postgres-auth (port 5432) is running"
    else
        print_warning "postgres-auth may not be ready yet"
    fi

    if docker ps --filter "name=postgres-media" --filter "status=running" | grep -q postgres-media; then
        print_success "postgres-media (port 5433) is running"
    else
        print_warning "postgres-media may not be ready yet"
    fi

    if docker ps --filter "name=postgres-user" --filter "status=running" | grep -q postgres-user; then
        print_success "postgres-user (port 5434) is running"
    else
        print_warning "postgres-user may not be ready yet"
    fi

    if docker ps --filter "name=redis" --filter "status=running" | grep -q redis; then
        print_success "Redis (port 6379) is running"
    else
        print_warning "Redis may not be ready yet"
    fi

    if docker ps --filter "name=minio" --filter "status=running" | grep -q minio; then
        print_success "MinIO (ports 9000, 9001) is running"
        print_info "MinIO Console: http://localhost:9001 (minioadmin/minioadmin)"
    else
        print_warning "MinIO may not be ready yet"
    fi

    if docker ps --filter "name=mongodb" --filter "status=running" | grep -q mongodb; then
        print_success "MongoDB (port 27017) is running"
    else
        print_warning "MongoDB may not be ready yet"
    fi

    if docker ps --filter "name=rabbitmq" --filter "status=running" | grep -q rabbitmq; then
        print_success "RabbitMQ (ports 5672, 15672) is running"
        print_info "RabbitMQ Management: http://localhost:15672 (guest/guest)"
    else
        print_warning "RabbitMQ may not be ready yet"
    fi

    echo ""
}

# Print manual startup commands
print_service_commands() {
    print_header "Run Application Services (Host)"

    cat <<'EOF'

Export shared environment variables (run in your terminal):

export EUREKA_CLIENT_SERVICEURL_DEFAULTZONE="http://localhost:8761/eureka/"
export JWT_SECRET="a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ"
export CORS_ALLOWED_ORIGINS="http://localhost:3000,http://localhost:5173"
export SPRING_DATASOURCE_USERNAME="postgres"
export SPRING_DATASOURCE_PASSWORD="postgres"
export SPRING_REDIS_HOST="localhost"
export SPRING_REDIS_PORT="6379"
export MINIO_URL="http://localhost:9000"
export MINIO_ACCESS_KEY="minioadmin"
export MINIO_SECRET_KEY="minioadmin"
export SPRING_DATA_MONGODB_URI="mongodb://localhost:27017/messaging"

-------------------------------------------------------------------

1. Start Eureka Server (Terminal 1, port 8761):

   mvn -f eureka-server/pom.xml spring-boot:run

   Verify: http://localhost:8761

-------------------------------------------------------------------

2. Start User Service (Terminal 2, port 8081):

   export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5434/userdb"
   mvn -f user-service/pom.xml spring-boot:run

   Health: curl -s http://localhost:8081/actuator/health

-------------------------------------------------------------------

3. Start Media Service (Terminal 3, port 8082):

   export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5433/mediadb"
   mvn -f media-service/pom.xml spring-boot:run

   Health: curl -s http://localhost:8082/actuator/health

-------------------------------------------------------------------

4. Start Messaging Service (Terminal 4, port 8087):

   export WEBSOCKET_ALLOWED_ORIGINS="http://localhost:3000,http://localhost:5173"
   mvn -f messaging-service/pom.xml spring-boot:run

   Health: curl -s http://localhost:8087/actuator/health

-------------------------------------------------------------------

5. Start Auth Service (Terminal 5, port 8084):

   export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/authdb"
   mvn -f auth-service/pom.xml spring-boot:run

   Health: curl -s http://localhost:8084/actuator/health

-------------------------------------------------------------------

6. Start ML Model Service (Terminal 6, port 5000):

   cd ml-model
   bash setup-venv.sh
   source venv/bin/activate
   export PORT=5000
   python main.py

   Health: curl -s http://localhost:5000/health

-------------------------------------------------------------------

7. Start Feed Service (Terminal 7, port 8083):

   export FEED_ML_BASE_URL="http://localhost:5000"
   export FEED_USER_BASE_URL="http://localhost:8081"
   export FEED_MEDIA_BASE_URL="http://localhost:8082"
   mvn -f feed-service/pom.xml spring-boot:run

   Health: curl -s http://localhost:8083/actuator/health

-------------------------------------------------------------------

8. Start API Gateway (Terminal 8, port 8080):

   mvn -f api-gateway/pom.xml spring-boot:run

   Health: curl -s http://localhost:8080/actuator/health
   Eureka UI: http://localhost:8761

-------------------------------------------------------------------

9. (Optional) Start Frontend (Terminal 9):

   cd frontend
   npm install
   npm run dev

   Access: http://localhost:3000 or http://localhost:5173

-------------------------------------------------------------------

VERIFICATION:

Check Eureka Dashboard:
  http://localhost:8761
  All services should be registered.

Test via Gateway:
  curl -s http://localhost:8080/actuator/health

Quick health check script:
  for port in 8761 8081 8082 8083 8084 8087 8080 5000; do
    echo -n "Port $port: "
    curl -s -o /dev/null -w "%{http_code}" http://localhost:$port/actuator/health || \
    curl -s -o /dev/null -w "%{http_code}" http://localhost:$port/health
    echo ""
  done

-------------------------------------------------------------------

TROUBLESHOOTING:

Port conflicts:
  lsof -i :8080  # check what's using port 8080
  # Change port: mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"

Eureka not connecting:
  # Make sure EUREKA_CLIENT_SERVICEURL_DEFAULTZONE is set to localhost:8761

JWT errors:
  # Ensure JWT_SECRET matches across gateway and auth-service

CORS errors:
  # Verify CORS_ALLOWED_ORIGINS includes your frontend URL

Database connection errors:
  # Confirm docker containers are running: docker ps
  # Check logs: docker logs postgres-auth

-------------------------------------------------------------------

STOP INFRA:

  docker compose -f docker-compose.infra-only.yml down

STOP INFRA AND CLEAN VOLUMES:

  docker compose -f docker-compose.infra-only.yml down -v

-------------------------------------------------------------------
EOF

    echo ""
}

# Main script
main() {
    print_header "Local Development Setup"
    echo "Infrastructure in Docker, App Services on Host"
    echo ""

    check_prerequisites
    start_infra
    print_service_commands

    print_success "Infrastructure is up! Follow the commands above to start services."
    print_info "TIP: Use tmux or terminator to manage multiple terminals easily."
}

main "$@"

