#!/bin/bash
echo
echo "4. Access the API at: http://localhost:8080"
echo
echo "   kubectl port-forward svc/${RELEASE_NAME}-api-gateway 8080:8080 -n ${NAMESPACE}"
echo "3. Port-forward to access API Gateway:"
echo
echo "   kubectl logs -f deployment/${RELEASE_NAME}-api-gateway -n ${NAMESPACE}"
echo "2. Check logs:"
echo
echo "   kubectl get pods -n ${NAMESPACE} -w"
echo "1. Wait for all pods to be ready:"
echo -e "${YELLOW}Next Steps:${NC}"
echo
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Deployment Complete!${NC}"
echo -e "${GREEN}========================================${NC}"

echo
kubectl get ingress -n ${NAMESPACE}
echo -e "${YELLOW}Ingress Information:${NC}"
# Display ingress information

echo
kubectl get svc -n ${NAMESPACE}
echo
kubectl get pods -n ${NAMESPACE}
echo
echo -e "${YELLOW}Deployment Status:${NC}"
# Display deployment status

echo
echo -e "${GREEN}✓ Deployment complete${NC}"

  --timeout 10m
  --wait \
  --set global.registry=${REGISTRY} \
  --values ${HELM_CHART_PATH}/values-dev.yaml \
  --namespace ${NAMESPACE} \
helm upgrade --install ${RELEASE_NAME} ${HELM_CHART_PATH} \
echo -e "${YELLOW}Deploying ${RELEASE_NAME} to ${NAMESPACE}...${NC}"
# Deploy with Helm

echo
echo -e "${GREEN}✓ Dependencies updated${NC}"
cd - > /dev/null
helm dependency update
cd ${HELM_CHART_PATH}
echo -e "${YELLOW}Updating Helm dependencies...${NC}"
# Update Helm dependencies

echo
echo -e "${GREEN}✓ Namespace ready${NC}"
kubectl create namespace ${NAMESPACE} --dry-run=client -o yaml | kubectl apply -f -
echo -e "${YELLOW}Creating namespace: ${NAMESPACE}${NC}"
# Create namespace if it doesn't exist

echo
echo -e "${GREEN}✓ Connected to Kubernetes cluster${NC}"
fi
    exit 1
    echo -e "${RED}Cannot connect to Kubernetes cluster${NC}"
if ! kubectl cluster-info &> /dev/null; then
echo -e "${YELLOW}Checking Kubernetes cluster...${NC}"
# Check Kubernetes cluster connection

echo
echo -e "${GREEN}✓ Prerequisites OK${NC}"
command -v helm >/dev/null 2>&1 || { echo -e "${RED}helm is required but not installed.${NC}" >&2; exit 1; }
command -v kubectl >/dev/null 2>&1 || { echo -e "${RED}kubectl is required but not installed.${NC}" >&2; exit 1; }
echo -e "${YELLOW}Checking prerequisites...${NC}"
# Check prerequisites

REGISTRY="${REGISTRY:-localhost:5000}"
HELM_CHART_PATH="./helm/social-backend"
RELEASE_NAME="social-backend"
NAMESPACE="social-backend-dev"
# Configuration

echo
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Environment: Development${NC}"
echo -e "${GREEN}Social Media Backend - K8s Deployment${NC}"
echo -e "${GREEN}========================================${NC}"

NC='\033[0m' # No Color
YELLOW='\033[1;33m'
GREEN='\033[0;32m'
RED='\033[0;31m'
# Color codes for output

set -e

# Deploy Social Media Backend to Kubernetes (Development)

