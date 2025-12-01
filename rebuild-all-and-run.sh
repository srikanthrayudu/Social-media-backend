#!/bin/bash

set -e  # Exit on error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Log file
LOG_FILE="rebuild-$(date +%Y%m%d-%H%M%S).log"

log() {
    echo -e "${GREEN}[$(date +%Y-%m-%d\ %H:%M:%S)]${NC} $1" | tee -a "$LOG_FILE"
}

error() {
    echo -e "${RED}[ERROR]${NC} $1" | tee -a "$LOG_FILE"
}

warn() {
    echo -e "${YELLOW}[WARN]${NC} $1" | tee -a "$LOG_FILE"
}

info() {
    echo -e "${BLUE}[INFO]${NC} $1" | tee -a "$LOG_FILE"
}

# Stop existing containers
log "Step 1: Stopping existing containers..."
podman-compose down 2>/dev/null || true

# Clean up old images (optional - comment out if you want to keep them)
log "Step 2: Removing old service images..."
podman rmi -f social-media-backend-eureka-server 2>/dev/null || true
podman rmi -f social-media-backend-api-gateway 2>/dev/null || true
podman rmi -f social-media-backend-auth-service 2>/dev/null || true
podman rmi -f social-media-backend-user-service 2>/dev/null || true
podman rmi -f social-media-backend-media-service 2>/dev/null || true
podman rmi -f social-media-backend-feed-service 2>/dev/null || true
podman rmi -f social-media-backend-messaging-service 2>/dev/null || true
podman rmi -f social-media-backend-ml-model 2>/dev/null || true

# Clean Maven cache and build artifacts
log "Step 3: Cleaning Maven build artifacts..."
mvn clean -q

# Build all Java services
log "Step 4: Building all Java services with Maven..."
info "This may take several minutes..."
mvn clean package -DskipTests -T 1C | tee -a "$LOG_FILE"

if [ $? -ne 0 ]; then
    error "Maven build failed!"
    exit 1
fi

log "Maven build completed successfully!"

# Verify JAR files were created
log "Step 5: Verifying JAR files..."
SERVICES=("eureka-server" "api-gateway" "auth-service" "user-service" "media-service" "feed-service" "messaging-service")

for service in "${SERVICES[@]}"; do
    JAR_FILE=$(find "./$service/target" -name "*.jar" -not -name "*-sources.jar" -not -name "*-javadoc.jar" 2>/dev/null | head -n 1)
    if [ -n "$JAR_FILE" ]; then
        log "✓ Found JAR for $service: $JAR_FILE"
    else
        error "✗ JAR file not found for $service"
        exit 1
    fi
done

# Build container images with podman-compose
log "Step 6: Building container images..."
info "Building all service images with Podman..."

podman-compose build --no-cache 2>&1 | tee -a "$LOG_FILE"

if [ $? -ne 0 ]; then
    error "Container build failed!"
    exit 1
fi

log "All container images built successfully!"

# List built images
log "Step 7: Listing built images..."
podman images | grep social-media-backend

# Start all services
log "Step 8: Starting all services with Podman Compose..."
info "This will start all services in the background..."

podman-compose up -d 2>&1 | tee -a "$LOG_FILE"

if [ $? -ne 0 ]; then
    error "Failed to start services!"
    exit 1
fi

log "All services started!"

# Wait a moment for containers to initialize
log "Step 9: Waiting for services to initialize..."
sleep 10

# Check service status
log "Step 10: Checking service status..."
podman-compose ps

# Show logs for any failed services
log "Step 11: Checking for any immediate failures..."
FAILED=0
for service in "${SERVICES[@]}"; do
    STATUS=$(podman inspect --format='{{.State.Status}}' "$service" 2>/dev/null || echo "not-found")
    if [ "$STATUS" != "running" ]; then
        error "Service $service is not running (status: $STATUS)"
        FAILED=1
    else
        log "✓ Service $service is running"
    fi
done

# Check ML model (Python service)
ML_STATUS=$(podman inspect --format='{{.State.Status}}' "ml-model" 2>/dev/null || echo "not-found")
if [ "$ML_STATUS" != "running" ]; then
    error "ML Model service is not running (status: $ML_STATUS)"
    FAILED=1
else
    log "✓ ML Model service is running"
fi

if [ $FAILED -eq 1 ]; then
    warn "Some services failed to start. Check logs with: podman-compose logs <service-name>"
fi

# Display summary
echo ""
log "========================================="
log "         REBUILD COMPLETE!"
log "========================================="
echo ""
log "Services Status:"
podman-compose ps
echo ""
log "Important URLs:"
echo "  - Eureka Server: http://localhost:8761"
echo "  - API Gateway: http://localhost:8080"
echo "  - Auth Service: http://localhost:8084"
echo "  - User Service: http://localhost:8081"
echo "  - Media Service: http://localhost:8082"
echo "  - Feed Service: http://localhost:8083"
echo "  - Messaging Service: http://localhost:8087"
echo "  - ML Model: http://localhost:5000"
echo "  - MinIO Console: http://localhost:9001 (minioadmin/minioadmin)"
echo "  - RabbitMQ Management: http://localhost:15672 (guest/guest)"
echo ""
log "To view logs: podman-compose logs -f <service-name>"
log "To stop all services: podman-compose down"
log "Log file saved to: $LOG_FILE"
echo ""

