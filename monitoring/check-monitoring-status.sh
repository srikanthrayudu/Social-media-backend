#!/bin/bash

echo "============================================"
echo "Observability Stack Status"
echo "============================================"
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

check_service() {
    local name=$1
    local url=$2
    local type=$3

    if curl -sf "$url" > /dev/null 2>&1; then
        echo -e "${GREEN}✓${NC} $name - ${GREEN}Running${NC}"
        return 0
    else
        echo -e "${RED}✗${NC} $name - ${RED}Not responding${NC}"
        return 1
    fi
}

check_service_auth() {
    local name=$1
    local url=$2
    local auth=$3

    if curl -k -sf -u "$auth" "$url" > /dev/null 2>&1; then
        echo -e "${GREEN}✓${NC} $name - ${GREEN}Running${NC}"
        return 0
    else
        echo -e "${RED}✗${NC} $name - ${RED}Not responding${NC}"
        return 1
    fi
}

echo -e "${BLUE}📊 Metrics & Visualization:${NC}"
check_service "Prometheus" "http://localhost:9090/-/healthy" "metrics"
check_service "Grafana" "http://localhost:3000/api/health" "visualization"
echo ""

echo -e "${BLUE}🔍 Distributed Tracing:${NC}"
check_service "Jaeger" "http://localhost:14269/" "tracing"
check_service "OpenTelemetry Collector" "http://localhost:13133/" "telemetry"
echo ""

echo -e "${BLUE}📝 Logging:${NC}"
check_service_auth "OpenSearch" "https://localhost:9200/_cluster/health" "admin:Admin@123"
check_service "OpenSearch Dashboards" "http://localhost:5601/api/status" "dashboards"
check_service "Fluent Bit" "http://localhost:2020/" "log-forwarder"
echo ""

echo -e "${BLUE}🚨 Alerting:${NC}"
check_service "Alertmanager" "http://localhost:9093/-/healthy" "alerting"
echo ""

echo -e "${BLUE}📦 Infrastructure Monitoring:${NC}"
check_service "Node Exporter" "http://localhost:9100/metrics" "host-metrics"
echo ""

echo "============================================"
echo "Container Status:"
echo "============================================"
podman ps --filter "name=prometheus" --filter "name=grafana" --filter "name=jaeger" \
    --filter "name=otel-collector" --filter "name=opensearch" --filter "name=fluent-bit" \
    --filter "name=alertmanager" --filter "name=node-exporter" --filter "name=cadvisor" \
    --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

echo ""
echo "============================================"
echo "Volume Status:"
echo "============================================"
podman volume ls --filter "name=prometheus-data" --filter "name=grafana-data" \
    --filter "name=alertmanager-data" --filter "name=jaeger-data" \
    --filter "name=opensearch-data" \
    --format "table {{.Name}}\t{{.Driver}}\t{{.Mountpoint}}"

echo ""

