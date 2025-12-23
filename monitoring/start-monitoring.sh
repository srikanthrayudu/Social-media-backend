#!/bin/bash
set -euo pipefail

echo "============================================"
echo "Starting Complete Observability Stack"
echo "============================================"
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# Check if podman-compose is installed
if ! command -v podman-compose >/dev/null 2>&1; then
    echo -e "${RED}Error: podman-compose is not installed${NC}"
    exit 1
fi

# Create network if it doesn't exist
echo -e "${YELLOW}Checking network...${NC}"
if ! podman network exists social-network 2>/dev/null; then
    echo -e "${YELLOW}Creating social-network...${NC}"
    podman network create social-network
else
    echo -e "${GREEN}Network social-network already exists${NC}"
fi

# Navigate to monitoring directory
cd "$(dirname "$0")"

# Start monitoring stack
echo -e "${YELLOW}Starting monitoring stack...${NC}"
podman-compose -f podman-compose.monitoring.yml up -d

# Wait for core services
echo -e "${YELLOW}Waiting for core monitoring services...${NC}"
sleep 5

# Health checks
echo ""
echo -e "${BLUE}Checking service health...${NC}"

check_service() {
    local name=$1
    local url=$2
    local max_attempts=30
    local attempt=1

    while [ $attempt -le $max_attempts ]; do
        if curl -sf "$url" > /dev/null 2>&1; then
            echo -e "${GREEN}✓ $name is ready${NC}"
            return 0
        fi
        echo -n "."
        sleep 2
        attempt=$((attempt + 1))
    done
    echo -e "${RED}✗ $name failed to start${NC}"
    return 1
}

# Check services
check_service "Prometheus" "http://localhost:9090/-/healthy"
check_service "Grafana" "http://localhost:3000/api/health"
check_service "Jaeger" "http://localhost:14269/"
check_service "OpenTelemetry Collector" "http://localhost:13133/"
check_service "Alertmanager" "http://localhost:9093/-/healthy"

# OpenSearch needs more time and different check
echo -n "Checking OpenSearch"
for i in {1..30}; do
    if curl -k -sf -u admin:Admin@123 https://localhost:9200/_cluster/health > /dev/null 2>&1; then
        echo -e " ${GREEN}✓ OpenSearch is ready${NC}"
        break
    fi
    echo -n "."
    sleep 2
done

echo ""
echo -e "${GREEN}============================================${NC}"
echo -e "${GREEN}Observability Stack Started Successfully!${NC}"
echo -e "${GREEN}============================================${NC}"
echo ""
echo -e "${BLUE}📊 Metrics & Visualization:${NC}"
echo "  • Grafana:              http://localhost:3000"
echo "    └─ Credentials:       admin / admin"
echo "  • Prometheus:           http://localhost:9090"
echo ""
echo -e "${BLUE}🔍 Distributed Tracing:${NC}"
echo "  • Jaeger UI:            http://localhost:16686"
echo "  • OTLP gRPC:            localhost:4317"
echo "  • OTLP HTTP:            localhost:4318"
echo ""
echo -e "${BLUE}📝 Logging:${NC}"
echo "  • OpenSearch:           https://localhost:9200"
echo "    └─ Credentials:       admin / Admin@123"
echo "  • OpenSearch Dashboards: http://localhost:5601"
echo "  • Fluent Bit:           localhost:24224"
echo ""
echo -e "${BLUE}🚨 Alerting:${NC}"
echo "  • Alertmanager:         http://localhost:9093"
echo ""
echo -e "${BLUE}📦 Infrastructure Monitoring:${NC}"
echo "  • cAdvisor:             http://localhost:8080"
echo "  • Node Exporter:        http://localhost:9100"
echo ""
echo -e "${YELLOW}Next Steps:${NC}"
echo "  1. Open Grafana and explore pre-configured dashboards"
echo "  2. Check Prometheus targets: http://localhost:9090/targets"
echo "  3. View traces in Jaeger: http://localhost:16686"
echo "  4. Configure log index in OpenSearch Dashboards"
echo "  5. Review monitoring guide: ./MONITORING_STACK_GUIDE.md"
echo ""
echo "Services Status:"
podman-compose -f monitoring/podman-compose.monitoring.yml ps
echo ""
echo -e "${YELLOW}Note: Default Grafana credentials are admin/admin${NC}"
echo -e "${YELLOW}You will be prompted to change the password on first login${NC}"

