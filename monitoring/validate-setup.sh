#!/bin/bash

echo "============================================"
echo "Monitoring Stack Validation"
echo "============================================"
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

FAILED=0

echo -e "${BLUE}Checking Prerequisites...${NC}"

# Check podman-compose
if command -v podman-compose &> /dev/null; then
    echo -e "${GREEN}✓${NC} podman-compose is installed"
else
    echo -e "${RED}✗${NC} podman-compose is not installed"
    FAILED=1
fi

# Check if network exists
if podman network exists social-network 2>/dev/null; then
    echo -e "${GREEN}✓${NC} social-network exists"
else
    echo -e "${YELLOW}⚠${NC} social-network does not exist (will be created on startup)"
fi

echo ""
echo -e "${BLUE}Validating Configuration Files...${NC}"

# Check podman-compose file
if [ -f "podman-compose.monitoring.yml" ]; then
    echo -e "${GREEN}✓${NC} podman-compose.monitoring.yml exists"

    # Validate YAML syntax
    if podman-compose -f podman-compose.monitoring.yml config > /dev/null 2>&1; then
        echo -e "${GREEN}✓${NC} podman-compose.monitoring.yml is valid"
    else
        echo -e "${RED}✗${NC} podman-compose.monitoring.yml has syntax errors"
        FAILED=1
    fi
else
    echo -e "${RED}✗${NC} podman-compose.monitoring.yml not found"
    FAILED=1
fi

# Check Prometheus config
if [ -f "prometheus/prometheus.yml" ]; then
    echo -e "${GREEN}✓${NC} prometheus/prometheus.yml exists"
else
    echo -e "${RED}✗${NC} prometheus/prometheus.yml not found"
    FAILED=1
fi

# Check Prometheus alerts
if [ -f "prometheus/alerts.yml" ]; then
    echo -e "${GREEN}✓${NC} prometheus/alerts.yml exists"
else
    echo -e "${RED}✗${NC} prometheus/alerts.yml not found"
    FAILED=1
fi

# Check Alertmanager config
if [ -f "alertmanager/config.yml" ]; then
    echo -e "${GREEN}✓${NC} alertmanager/config.yml exists"
else
    echo -e "${RED}✗${NC} alertmanager/config.yml not found"
    FAILED=1
fi

# Check Grafana datasource
if [ -f "grafana/provisioning/datasources/prometheus.yml" ]; then
    echo -e "${GREEN}✓${NC} grafana/provisioning/datasources/prometheus.yml exists"
else
    echo -e "${RED}✗${NC} grafana datasource config not found"
    FAILED=1
fi

# Check OTel Collector config
if [ -f "otel-collector/otel-collector-config.yml" ]; then
    echo -e "${GREEN}✓${NC} otel-collector/otel-collector-config.yml exists"
else
    echo -e "${RED}✗${NC} otel-collector config not found"
    FAILED=1
fi

# Check Fluent Bit config
if [ -f "fluent-bit/fluent-bit.conf" ]; then
    echo -e "${GREEN}✓${NC} fluent-bit/fluent-bit.conf exists"
else
    echo -e "${RED}✗${NC} fluent-bit config not found"
    FAILED=1
fi

# Check Fluent Bit parsers
if [ -f "fluent-bit/parsers.conf" ]; then
    echo -e "${GREEN}✓${NC} fluent-bit/parsers.conf exists"
else
    echo -e "${RED}✗${NC} fluent-bit parsers not found"
    FAILED=1
fi

echo ""
echo -e "${BLUE}Checking Scripts...${NC}"

# Check scripts
for script in start-monitoring.sh stop-monitoring.sh check-monitoring-status.sh; do
    if [ -f "$script" ]; then
        if [ -x "$script" ]; then
            echo -e "${GREEN}✓${NC} $script exists and is executable"
        else
            echo -e "${YELLOW}⚠${NC} $script exists but is not executable (run: chmod +x $script)"
        fi
    else
        echo -e "${RED}✗${NC} $script not found"
        FAILED=1
    fi
done

echo ""
echo -e "${BLUE}Checking Documentation...${NC}"

# Check documentation
for doc in README.md QUICKSTART.md MONITORING_STACK_GUIDE.md SPRING_BOOT_INTEGRATION.md SETUP_COMPLETE.md; do
    if [ -f "$doc" ]; then
        echo -e "${GREEN}✓${NC} $doc exists"
    else
        echo -e "${YELLOW}⚠${NC} $doc not found"
    fi
done

echo ""
echo "============================================"

if [ $FAILED -eq 0 ]; then
    echo -e "${GREEN}✓ Validation Passed!${NC}"
    echo ""
    echo "Your monitoring stack is ready to deploy."
    echo ""
    echo "Next steps:"
    echo "  1. Start the stack: ./start-monitoring.sh"
    echo "  2. Check status: ./check-monitoring-status.sh"
    echo "  3. Read the quick start: cat QUICKSTART.md"
    echo ""
else
    echo -e "${RED}✗ Validation Failed!${NC}"
    echo ""
    echo "Please fix the errors above before deploying."
    echo ""
    exit 1
fi

# Show expected services
echo -e "${BLUE}Expected Services (11 total):${NC}"
echo "  • Prometheus"
echo "  • Grafana"
echo "  • Jaeger"
echo "  • OpenTelemetry Collector"
echo "  • OpenSearch"
echo "  • OpenSearch Dashboards"
echo "  • Fluent Bit"
echo "  • Alertmanager"
echo "  • Node Exporter"
echo "  • cAdvisor"
echo ""

# Show ports
echo -e "${BLUE}Service Ports:${NC}"
echo "  • Grafana:              3000"
echo "  • Prometheus:           9090"
echo "  • Jaeger UI:            16686"
echo "  • Jaeger OTLP gRPC:     4317"
echo "  • Jaeger OTLP HTTP:     4318"
echo "  • OTel Collector:       13133"
echo "  • OpenSearch:           9200"
echo "  • OpenSearch Dashboards: 5601"
echo "  • Fluent Bit:           24224"
echo "  • Alertmanager:         9093"
echo "  • Node Exporter:        9100"
echo "  • cAdvisor:             8080"
echo ""

echo -e "${GREEN}Ready to monitor! 📊🔍📝${NC}"

