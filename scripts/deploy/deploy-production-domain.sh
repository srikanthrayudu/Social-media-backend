#!/bin/bash
# Deploy Social Media Backend to Production with Custom Domain
# Usage: ./deploy-production-domain.sh yourdomain.com admin@yourdomain.com

set -e  # Exit on error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Functions
print_info() {
    echo -e "${BLUE}ℹ️  $1${NC}"
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠️  $1${NC}"
}

print_error() {
    echo -e "${RED}❌ $1${NC}"
}

print_header() {
    echo ""
    echo -e "${BLUE}═══════════════════════════════════════════════════════════${NC}"
    echo -e "${BLUE}  $1${NC}"
    echo -e "${BLUE}═══════════════════════════════════════════════════════════${NC}"
    echo ""
}

# Check if domain is provided
if [ -z "$1" ]; then
    print_error "Domain name is required!"
    echo ""
    echo "Usage: $0 <domain> [email]"
    echo ""
    echo "Examples:"
    echo "  $0 example.com admin@example.com"
    echo "  $0 myapp.io"
    echo ""
    exit 1
fi

DOMAIN_NAME="$1"
API_DOMAIN="api.${DOMAIN_NAME}"
CERT_EMAIL="${2:-admin@${DOMAIN_NAME}}"
NAMESPACE="social-backend-prod"

print_header "🚀 Production Deployment - Custom Domain Setup"

echo "Configuration:"
echo "  Domain:     ${DOMAIN_NAME}"
echo "  API Domain: ${API_DOMAIN}"
echo "  Email:      ${CERT_EMAIL}"
echo "  Namespace:  ${NAMESPACE}"
echo ""

# Confirmation
read -p "Continue with deployment? (y/N) " -n 1 -r
echo ""
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    print_warning "Deployment cancelled"
    exit 0
fi

# Step 1: Prerequisites Check
print_header "Step 1: Checking Prerequisites"

# Check kubectl
if ! command -v kubectl &> /dev/null; then
    print_error "kubectl not found. Please install kubectl first."
    exit 1
fi
print_success "kubectl found"

# Check helm
if ! command -v helm &> /dev/null; then
    print_error "helm not found. Please install helm first."
    exit 1
fi
print_success "helm found"

# Check cluster connection
if ! kubectl cluster-info &> /dev/null; then
    print_error "Cannot connect to Kubernetes cluster. Check your kubeconfig."
    exit 1
fi
print_success "Connected to Kubernetes cluster"

# Step 2: DNS Verification
print_header "Step 2: DNS Verification"

print_info "Checking DNS records for ${API_DOMAIN}..."
if nslookup "${API_DOMAIN}" &> /dev/null; then
    DNS_IP=$(nslookup "${API_DOMAIN}" | grep -A1 "Name:" | grep "Address:" | awk '{print $2}' | head -1)
    print_success "DNS resolves to: ${DNS_IP}"
else
    print_warning "DNS not resolving yet. You may need to configure DNS records."
    print_info "Create an A record pointing ${API_DOMAIN} to your cluster's load balancer IP"
    echo ""
    read -p "Continue anyway? (y/N) " -n 1 -r
    echo ""
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        print_warning "Deployment cancelled"
        exit 0
    fi
fi

# Step 3: Create Namespace
print_header "Step 3: Creating Namespace"

if kubectl get namespace "${NAMESPACE}" &> /dev/null; then
    print_info "Namespace ${NAMESPACE} already exists"
else
    kubectl create namespace "${NAMESPACE}"
    print_success "Namespace ${NAMESPACE} created"
fi

# Step 4: Install cert-manager
print_header "Step 4: Checking cert-manager"

if kubectl get namespace cert-manager &> /dev/null; then
    print_success "cert-manager namespace exists"
else
    print_info "Installing cert-manager..."
    helm repo add jetstack https://charts.jetstack.io
    helm repo update
    helm install cert-manager jetstack/cert-manager \
        --namespace cert-manager \
        --create-namespace \
        --version v1.13.0 \
        --set installCRDs=true \
        --wait
    print_success "cert-manager installed"
fi

# Wait for cert-manager to be ready
print_info "Waiting for cert-manager to be ready..."
kubectl wait --for=condition=ready pod -l app.kubernetes.io/instance=cert-manager \
    -n cert-manager --timeout=120s
print_success "cert-manager is ready"

# Step 5: Create ClusterIssuer
print_header "Step 5: Creating Let's Encrypt ClusterIssuer"

# Update cert-manager-issuer.yaml with the email
if [ -f "k8s/cert-manager-issuer.yaml" ]; then
    # Create temporary file with updated email
    sed "s/admin@yourdomain\.com/${CERT_EMAIL}/g" k8s/cert-manager-issuer.yaml > /tmp/cert-manager-issuer.yaml
    kubectl apply -f /tmp/cert-manager-issuer.yaml
    rm /tmp/cert-manager-issuer.yaml
    print_success "ClusterIssuer created/updated"
else
    print_warning "k8s/cert-manager-issuer.yaml not found, skipping"
fi

# Step 6: Update ConfigMap
print_header "Step 6: Updating ConfigMap with Domain"

# Create CORS origins string
CORS_ORIGINS="https://${DOMAIN_NAME},https://www.${DOMAIN_NAME},https://app.${DOMAIN_NAME}"

print_info "Updating service-urls ConfigMap..."
kubectl create configmap service-urls \
    --from-literal=WEBSOCKET_ALLOWED_ORIGINS="${CORS_ORIGINS}" \
    --from-literal=USER_SERVICE_URL="http://user-service:8081" \
    --from-literal=FEED_SERVICE_URL="http://feed-service:8083" \
    --from-literal=MEDIA_SERVICE_URL="http://media-service:8082" \
    --from-literal=AUTH_SERVICE_URL="http://auth-service:8084" \
    --from-literal=MESSAGING_SERVICE_URL="http://messaging-service:8087" \
    --namespace "${NAMESPACE}" \
    --dry-run=client -o yaml | kubectl apply -f -

print_success "ConfigMap updated"

# Step 7: Generate Secrets
print_header "Step 7: Generating Secrets"

# Generate JWT secret if not exists
if kubectl get secret social-backend-secrets -n "${NAMESPACE}" &> /dev/null; then
    print_info "Secrets already exist, skipping generation"
else
    print_info "Generating new JWT secret..."
    JWT_SECRET=$(openssl rand -base64 64 | tr -d '\n')
    WEBHOOK_SECRET=$(openssl rand -base64 64 | tr -d '\n')

    kubectl create secret generic social-backend-secrets \
        --from-literal=JWT_SECRET="${JWT_SECRET}" \
        --from-literal=WEBHOOK_SECRET="${WEBHOOK_SECRET}" \
        --namespace "${NAMESPACE}"

    print_success "Secrets created"
fi

# Step 8: Deploy with Helm
print_header "Step 8: Deploying with Helm"

print_info "Updating Helm dependencies..."
cd helm/social-backend
helm dependency update
cd ../..

print_info "Deploying to ${NAMESPACE}..."
helm upgrade --install social-backend ./helm/social-backend \
    --namespace "${NAMESPACE}" \
    --values ./helm/social-backend/values-prod.yaml \
    --set apiGateway.ingress.hosts[0].host="${API_DOMAIN}" \
    --set apiGateway.ingress.tls[0].hosts[0]="${API_DOMAIN}" \
    --set global.jwtSecret="$(kubectl get secret social-backend-secrets -n ${NAMESPACE} -o jsonpath='{.data.JWT_SECRET}' | base64 -d)" \
    --wait \
    --timeout 10m

print_success "Deployment complete!"

# Step 9: Wait for Certificate
print_header "Step 9: Waiting for SSL Certificate"

print_info "Waiting for certificate to be issued (this may take a few minutes)..."
sleep 10

# Check certificate status
for i in {1..30}; do
    if kubectl get certificate api-gateway-tls -n "${NAMESPACE}" &> /dev/null; then
        CERT_STATUS=$(kubectl get certificate api-gateway-tls -n "${NAMESPACE}" -o jsonpath='{.status.conditions[?(@.type=="Ready")].status}')
        if [ "$CERT_STATUS" == "True" ]; then
            print_success "SSL certificate issued successfully!"
            break
        else
            echo -n "."
            sleep 10
        fi
    else
        echo -n "."
        sleep 10
    fi
done

# Step 10: Verification
print_header "Step 10: Deployment Verification"

print_info "Checking pod status..."
kubectl get pods -n "${NAMESPACE}"

echo ""
print_info "Checking services..."
kubectl get svc -n "${NAMESPACE}"

echo ""
print_info "Checking ingress..."
kubectl get ingress -n "${NAMESPACE}"

# Step 11: Test Endpoints
print_header "Step 11: Testing Endpoints"

print_info "Waiting for services to be ready (30 seconds)..."
sleep 30

print_info "Testing HTTPS endpoint..."
if curl -s -o /dev/null -w "%{http_code}" "https://${API_DOMAIN}/actuator/health" | grep -q "200"; then
    print_success "API is responding at https://${API_DOMAIN}"
else
    print_warning "API not responding yet. It may take a few more minutes for DNS and certificates to propagate."
fi

# Final Summary
print_header "🎉 Deployment Summary"

echo ""
echo "✅ Deployment completed successfully!"
echo ""
echo "📋 Next Steps:"
echo ""
echo "1. Update your frontend configuration:"
echo "   VITE_API_BASE_URL=https://${API_DOMAIN}"
echo "   VITE_WS_URL=wss://${API_DOMAIN}/ws"
echo ""
echo "2. Test the API:"
echo "   curl https://${API_DOMAIN}/actuator/health"
echo ""
echo "3. Monitor certificate status:"
echo "   kubectl get certificate -n ${NAMESPACE}"
echo ""
echo "4. View logs:"
echo "   kubectl logs -f deployment/social-backend-api-gateway -n ${NAMESPACE}"
echo ""
echo "📚 Documentation:"
echo "   - DOMAIN_CONFIGURATION_GUIDE.md"
echo "   - KUBERNETES_DEPLOYMENT_GUIDE.md"
echo ""
echo "🌐 Your API is available at: https://${API_DOMAIN}"
echo ""

print_success "All done! 🚀"

