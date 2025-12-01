#!/bin/bash
set -euo pipefail

echo "============================================"
echo "Starting Observability Stack"
echo "============================================"
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

# Check if podman-compose is installed
if ! command -v podman-compose >/dev/null 2>&1; then
    echo -e "${RED}Error: podman-compose is not installed${NC}"
    exit 1
fi

# Create network if it doesn't exist
echo -e "${YELLOW}Creating network...${NC}"
podman network exists social-network || podman network create social-network

# Start main services first
echo -e "${YELLOW}Starting main services...${NC}"
podman-compose -f podman-compose.yml up -d

# Wait for services to be ready
echo -e "${YELLOW}Waiting for services to be ready...${NC}"
sleep 10

# Start monitoring stack
echo -e "${YELLOW}Starting monitoring stack...${NC}"
podman-compose -f monitoring/docker-compose.monitoring.yml up -d

# Wait for monitoring services
echo -e "${YELLOW}Waiting for monitoring services...${NC}"
sleep 10

echo ""
echo -e "${GREEN}============================================${NC}"
echo -e "${GREEN}Observability Stack Started Successfully!${NC}"
echo -e "${GREEN}============================================${NC}"
echo ""
echo "Access Points:"
echo "  📊 Grafana:       http://localhost:3000 (admin/admin)"
echo "  📈 Prometheus:    http://localhost:9090"
echo "  🚨 AlertManager:  http://localhost:9093"
echo "  📦 cAdvisor:      http://localhost:8080"
echo ""
echo "Services Status:"
podman-compose -f monitoring/docker-compose.monitoring.yml ps
echo ""
echo -e "${YELLOW}Note: Default Grafana credentials are admin/admin${NC}"
echo -e "${YELLOW}You will be prompted to change the password on first login${NC}"

