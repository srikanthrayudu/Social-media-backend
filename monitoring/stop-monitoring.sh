#!/bin/bash
set -euo pipefail

echo "============================================"
echo "Stopping Observability Stack"
echo "============================================"
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

# Navigate to monitoring directory
cd "$(dirname "$0")"

# Stop monitoring stack
echo -e "${YELLOW}Stopping monitoring services...${NC}"
podman-compose -f podman-compose.monitoring.yml down

echo ""
echo -e "${GREEN}Observability Stack Stopped${NC}"
echo ""
echo "To remove volumes (WARNING: This will delete all monitoring data):"
echo "  podman volume rm prometheus-data grafana-data alertmanager-data jaeger-data opensearch-data"
echo ""

