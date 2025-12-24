#!/bin/bash
echo "🌐 All services are now part of the service mesh"
echo "🔒 mTLS is enabled (STRICT mode)"
echo ""
echo "  Open: http://localhost:9090"
echo "  kubectl port-forward -n istio-system svc/prometheus 9090:9090"
echo "Prometheus (Metrics Backend):"
echo ""
echo "  Open: http://localhost:3000"
echo "  kubectl port-forward -n istio-system svc/grafana 3000:3000"
echo "Grafana (Metrics):"
echo ""
echo "  Open: http://localhost:16686"
echo "  kubectl port-forward -n istio-system svc/tracing 16686:80"
echo "Jaeger (Distributed Tracing):"
echo ""
echo "  Open: http://localhost:20001"
echo "  kubectl port-forward -n istio-system svc/kiali 20001:20001"
echo "Kiali (Service Mesh Visualization):"
echo ""
echo "📊 Access Istio dashboards:"
echo ""
echo "✅ Istio deployed successfully!"
echo ""

istioctl proxy-status
echo "🔍 Checking proxy status..."
# Check proxy status

istioctl verify-install
echo "✅ Verifying Istio installation..."
# Verify installation

kubectl rollout status deployment -n social-backend --timeout=10m
echo "⏳ Waiting for rollout to complete..."
# Wait for rollout to complete

kubectl rollout restart deployment -n social-backend
echo "🔄 Restarting deployments to inject Istio sidecars..."
# Restart deployments to inject sidecars

kubectl apply -f istio/telemetry.yaml
kubectl apply -f istio/authorization-policies.yaml
kubectl apply -f istio/peer-authentication.yaml
kubectl apply -f istio/destination-rules.yaml
kubectl apply -f istio/virtual-services.yaml
kubectl apply -f istio/gateway.yaml
echo "⚙️ Deploying Istio configurations..."
# Deploy Istio configurations

kubectl label namespace social-backend istio-injection=enabled --overwrite
echo "💉 Enabling sidecar injection for social-backend namespace..."
# Enable sidecar injection for namespace

kubectl wait --for=condition=available --timeout=300s deployment -n istio-system --all
echo "⏳ Waiting for Istio components to be ready..."
# Wait for Istio to be ready

istioctl install --set profile=production -y
echo "📦 Installing Istio control plane..."
# Install Istio with production profile

fi
    cd ..
    export PATH=$PWD/bin:$PATH
    cd istio-*
    curl -L https://istio.io/downloadIstio | sh -
    echo "❌ istioctl not found. Installing..."
if ! command -v istioctl &> /dev/null; then
# Check if istioctl is installed

echo "🌐 Deploying Istio Service Mesh..."

set -e


