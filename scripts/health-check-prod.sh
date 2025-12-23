#!/bin/bash
# Complete Health Check Script for Production

set -e

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

NAMESPACE="${NAMESPACE:-social-backend-prod}"
THRESHOLD_CPU=80
THRESHOLD_MEMORY=80
THRESHOLD_ERROR_RATE=5

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Production Health Check${NC}"
echo -e "${GREEN}Namespace: ${NAMESPACE}${NC}"
echo -e "${GREEN}========================================${NC}"
echo

# Function to check service health
check_service_health() {
    local service=$1
    local port=$2

    echo -e "${YELLOW}Checking ${service}...${NC}"

    # Port forward in background
    kubectl port-forward svc/${service} ${port}:${port} -n ${NAMESPACE} > /dev/null 2>&1 &
    PF_PID=$!
    sleep 2

    # Check health endpoint
    if curl -sf http://localhost:${port}/actuator/health > /dev/null; then
        echo -e "${GREEN}✓ ${service} is healthy${NC}"
        HEALTH_STATUS=$(curl -s http://localhost:${port}/actuator/health | jq -r '.status')
        echo "  Status: $HEALTH_STATUS"
    else
        echo -e "${RED}✗ ${service} is unhealthy${NC}"
        FAILED_SERVICES+=("${service}")
    fi

    # Kill port-forward
    kill $PF_PID 2>/dev/null || true
    echo
}

# Check all services
FAILED_SERVICES=()

echo "=== Service Health Checks ==="
check_service_health "social-backend-api-gateway" 8080
check_service_health "social-backend-auth-service" 8084
check_service_health "social-backend-user-service" 8081
check_service_health "social-backend-media-service" 8082
check_service_health "social-backend-feed-service" 8083

# Check pod status
echo "=== Pod Status ==="
NOT_READY=$(kubectl get pods -n ${NAMESPACE} --field-selector=status.phase!=Running --no-headers 2>/dev/null | wc -l)
if [ $NOT_READY -gt 0 ]; then
    echo -e "${RED}✗ ${NOT_READY} pod(s) not running${NC}"
    kubectl get pods -n ${NAMESPACE} --field-selector=status.phase!=Running
else
    echo -e "${GREEN}✓ All pods are running${NC}"
fi
echo

# Check resource usage
echo "=== Resource Usage ==="
kubectl top pods -n ${NAMESPACE} 2>/dev/null | while read line; do
    if [[ $line == NAME* ]]; then
        echo "$line"
        continue
    fi

    POD=$(echo $line | awk '{print $1}')
    CPU=$(echo $line | awk '{print $2}' | sed 's/m//')
    MEMORY=$(echo $line | awk '{print $3}' | sed 's/Mi//')

    # Check CPU threshold
    if [ $CPU -gt $((THRESHOLD_CPU * 10)) ]; then
        echo -e "${RED}⚠ ${POD}: High CPU usage (${CPU}m)${NC}"
    fi

    # Check Memory threshold
    if [ $MEMORY -gt $((THRESHOLD_MEMORY * 10)) ]; then
        echo -e "${RED}⚠ ${POD}: High Memory usage (${MEMORY}Mi)${NC}"
    fi
done
echo

# Check HPA status
echo "=== Autoscaler Status ==="
kubectl get hpa -n ${NAMESPACE}
echo

# Check PVC status
echo "=== Storage Status ==="
kubectl get pvc -n ${NAMESPACE}
echo

# Check recent events
echo "=== Recent Events (Last 10) ==="
kubectl get events -n ${NAMESPACE} --sort-by='.lastTimestamp' | tail -10
echo

# Check error logs
echo "=== Recent Errors ==="
for pod in $(kubectl get pods -n ${NAMESPACE} -o jsonpath='{.items[*].metadata.name}'); do
    ERROR_COUNT=$(kubectl logs $pod -n ${NAMESPACE} --tail=100 2>/dev/null | grep -i "error" | wc -l)
    if [ $ERROR_COUNT -gt 10 ]; then
        echo -e "${YELLOW}⚠ ${pod}: ${ERROR_COUNT} errors in last 100 logs${NC}"
    fi
done
echo

# Database connectivity check
echo "=== Database Connectivity ==="
for db in postgres-auth postgres-media postgres-user mongodb; do
    POD=$(kubectl get pod -n ${NAMESPACE} -l app.kubernetes.io/component=database-${db#postgres-} -o jsonpath="{.items[0].metadata.name}" 2>/dev/null || \
          kubectl get pod -n ${NAMESPACE} -l app.kubernetes.io/component=${db} -o jsonpath="{.items[0].metadata.name}" 2>/dev/null)

    if [ ! -z "$POD" ]; then
        if kubectl exec -n ${NAMESPACE} $POD -- echo "OK" > /dev/null 2>&1; then
            echo -e "${GREEN}✓ ${db} is accessible${NC}"
        else
            echo -e "${RED}✗ ${db} is not accessible${NC}"
        fi
    fi
done
echo

# Generate report
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Health Check Summary${NC}"
echo -e "${GREEN}========================================${NC}"

if [ ${#FAILED_SERVICES[@]} -eq 0 ] && [ $NOT_READY -eq 0 ]; then
    echo -e "${GREEN}✓ All systems operational${NC}"
    exit 0
else
    echo -e "${RED}✗ Issues detected:${NC}"
    if [ ${#FAILED_SERVICES[@]} -gt 0 ]; then
        echo -e "${RED}  Failed services: ${FAILED_SERVICES[*]}${NC}"
    fi
    if [ $NOT_READY -gt 0 ]; then
        echo -e "${RED}  Pods not ready: ${NOT_READY}${NC}"
    fi
    exit 1
fi

