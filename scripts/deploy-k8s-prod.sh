#!/bin/bash
# Deploy Social Media Backend to Kubernetes (Production)

set -e

# Color codes for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Social Media Backend - K8s Deployment${NC}"
echo -e "${GREEN}Environment: Production${NC}"
echo -e "${GREEN}========================================${NC}"
echo

# Configuration
NAMESPACE="social-backend-prod"
RELEASE_NAME="social-backend"
HELM_CHART_PATH="./helm/social-backend"

# Required environment variables
REQUIRED_VARS=(
    "REGISTRY"
    "JWT_SECRET"
    "POSTGRES_PASSWORD"
    "REDIS_PASSWORD"
    "MONGO_PASSWORD"
    "MINIO_ROOT_USER"
    "MINIO_ROOT_PASSWORD"
    "RABBITMQ_PASSWORD"
    "INGRESS_HOST"
)

# Check prerequisites
echo -e "${YELLOW}Checking prerequisites...${NC}"
command -v kubectl >/dev/null 2>&1 || { echo -e "${RED}kubectl is required but not installed.${NC}" >&2; exit 1; }
command -v helm >/dev/null 2>&1 || { echo -e "${RED}helm is required but not installed.${NC}" >&2; exit 1; }
echo -e "${GREEN}✓ Prerequisites OK${NC}"
echo

# Check required environment variables
echo -e "${YELLOW}Checking required environment variables...${NC}"
MISSING_VARS=()
for var in "${REQUIRED_VARS[@]}"; do
    if [ -z "${!var}" ]; then
        MISSING_VARS+=("$var")
    fi
done

if [ ${#MISSING_VARS[@]} -ne 0 ]; then
    echo -e "${RED}Missing required environment variables:${NC}"
    for var in "${MISSING_VARS[@]}"; do
        echo -e "${RED}  - $var${NC}"
    done
    echo
    echo -e "${YELLOW}Example usage:${NC}"
    echo "export REGISTRY=your-registry.com"
    echo "export JWT_SECRET=\$(openssl rand -base64 64)"
    echo "export POSTGRES_PASSWORD=\$(openssl rand -base64 32)"
    echo "export REDIS_PASSWORD=\$(openssl rand -base64 32)"
    echo "export MONGO_PASSWORD=\$(openssl rand -base64 32)"
    echo "export MINIO_ROOT_USER=admin"
    echo "export MINIO_ROOT_PASSWORD=\$(openssl rand -base64 32)"
    echo "export RABBITMQ_PASSWORD=\$(openssl rand -base64 32)"
    echo "export INGRESS_HOST=api.yourdomain.com"
    echo "./scripts/deploy-k8s-prod.sh"
    exit 1
fi
echo -e "${GREEN}✓ All required variables set${NC}"
echo

# Check Kubernetes cluster connection
echo -e "${YELLOW}Checking Kubernetes cluster...${NC}"
if ! kubectl cluster-info &> /dev/null; then
    echo -e "${RED}Cannot connect to Kubernetes cluster${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Connected to Kubernetes cluster${NC}"
echo

# Confirmation prompt
echo -e "${RED}WARNING: This will deploy to PRODUCTION${NC}"
echo -e "${YELLOW}Namespace: ${NAMESPACE}${NC}"
echo -e "${YELLOW}Registry: ${REGISTRY}${NC}"
echo -e "${YELLOW}Ingress Host: ${INGRESS_HOST}${NC}"
echo
read -p "Are you sure you want to continue? (yes/no): " -r
echo
if [[ ! $REPLY =~ ^yes$ ]]; then
    echo -e "${YELLOW}Deployment cancelled${NC}"
    exit 0
fi

# Create namespace if it doesn't exist
echo -e "${YELLOW}Creating namespace: ${NAMESPACE}${NC}"
kubectl create namespace ${NAMESPACE} --dry-run=client -o yaml | kubectl apply -f -
echo -e "${GREEN}✓ Namespace ready${NC}"
echo

# Update Helm dependencies
echo -e "${YELLOW}Updating Helm dependencies...${NC}"
cd ${HELM_CHART_PATH}
helm dependency update
cd - > /dev/null
echo -e "${GREEN}✓ Dependencies updated${NC}"
echo

# Deploy with Helm
echo -e "${YELLOW}Deploying ${RELEASE_NAME} to ${NAMESPACE}...${NC}"
helm upgrade --install ${RELEASE_NAME} ${HELM_CHART_PATH} \
  --namespace ${NAMESPACE} \
  --values ${HELM_CHART_PATH}/values-prod.yaml \
  --set global.registry=${REGISTRY} \
  --set global.jwtSecret=${JWT_SECRET} \
  --set global.webhookSecret=${JWT_SECRET} \
  --set global.authWebhookSecret=${JWT_SECRET} \
  --set global.userSyncWebhookSecret=${JWT_SECRET} \
  --set postgresqlAuth.auth.password=${POSTGRES_PASSWORD} \
  --set postgresqlMedia.auth.password=${POSTGRES_PASSWORD} \
  --set postgresqlUser.auth.password=${POSTGRES_PASSWORD} \
  --set redis.auth.password=${REDIS_PASSWORD} \
  --set mongodb.auth.password=${MONGO_PASSWORD} \
  --set minio.rootUser=${MINIO_ROOT_USER} \
  --set minio.rootPassword=${MINIO_ROOT_PASSWORD} \
  --set rabbitmq.auth.password=${RABBITMQ_PASSWORD} \
  --set apiGateway.ingress.hosts[0].host=${INGRESS_HOST} \
  --set apiGateway.ingress.tls[0].hosts[0]=${INGRESS_HOST} \
  --wait \
  --timeout 15m

echo -e "${GREEN}✓ Deployment complete${NC}"
echo

# Display deployment status
echo -e "${YELLOW}Deployment Status:${NC}"
echo
kubectl get pods -n ${NAMESPACE}
echo
kubectl get svc -n ${NAMESPACE}
echo

# Display ingress information
echo -e "${YELLOW}Ingress Information:${NC}"
kubectl get ingress -n ${NAMESPACE}
echo

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Production Deployment Complete!${NC}"
echo -e "${GREEN}========================================${NC}"
echo
echo -e "${YELLOW}Next Steps:${NC}"
echo "1. Wait for all pods to be ready:"
echo "   kubectl get pods -n ${NAMESPACE} -w"
echo
echo "2. Check pod health:"
echo "   kubectl get pods -n ${NAMESPACE} -o wide"
echo
echo "3. Monitor deployment:"
echo "   kubectl logs -f deployment/${RELEASE_NAME}-api-gateway -n ${NAMESPACE}"
echo
echo "4. Access the API at: https://${INGRESS_HOST}"
echo
echo -e "${RED}IMPORTANT: Save all secrets securely!${NC}"
echo

