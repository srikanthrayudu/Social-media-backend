# Service Mesh Implementation Guide

## 🌐 Service Mesh: The Final 1%

A service mesh provides advanced traffic management, security, and observability for microservices communication.

---

## 📊 Why Service Mesh?

### Benefits:
- **mTLS**: Automatic encryption between all services
- **Traffic Control**: Advanced routing, retries, timeouts
- **Observability**: Distributed tracing, detailed metrics
- **Security**: Zero-trust networking
- **Resilience**: Circuit breakers, fault injection

---

## 🎯 Option 1: Istio (Full-Featured)

### Installation

```bash
# Install Istio CLI
curl -L https://istio.io/downloadIstio | sh -
cd istio-*
export PATH=$PWD/bin:$PATH

# Install Istio with production profile
istioctl install --set profile=production -y

# Enable sidecar injection for namespace
kubectl label namespace social-backend istio-injection=enabled
```

### Configuration Files

#### 1. Istio Gateway
**File**: `istio/gateway.yaml`

```yaml
apiVersion: networking.istio.io/v1beta1
kind: Gateway
metadata:
  name: social-backend-gateway
  namespace: social-backend
spec:
  selector:
    istio: ingressgateway
  servers:
  - port:
      number: 80
      name: http
      protocol: HTTP
    hosts:
    - "api.socialbackend.example.com"
    tls:
      httpsRedirect: true
  - port:
      number: 443
      name: https
      protocol: HTTPS
    hosts:
    - "api.socialbackend.example.com"
    tls:
      mode: SIMPLE
      credentialName: social-backend-tls
```

#### 2. Virtual Services
**File**: `istio/virtual-services.yaml`

```yaml
apiVersion: networking.istio.io/v1beta1
kind: VirtualService
metadata:
  name: api-gateway
  namespace: social-backend
spec:
  hosts:
  - "api.socialbackend.example.com"
  gateways:
  - social-backend-gateway
  http:
  - match:
    - uri:
        prefix: "/api/"
    route:
    - destination:
        host: api-gateway
        port:
          number: 8080
    timeout: 30s
    retries:
      attempts: 3
      perTryTimeout: 10s
      retryOn: 5xx,reset,connect-failure,refused-stream

---
apiVersion: networking.istio.io/v1beta1
kind: VirtualService
metadata:
  name: auth-service
  namespace: social-backend
spec:
  hosts:
  - auth-service
  http:
  - route:
    - destination:
        host: auth-service
        port:
          number: 8081
        subset: v1
      weight: 90
    - destination:
        host: auth-service
        port:
          number: 8081
        subset: canary
      weight: 10
    timeout: 10s
    retries:
      attempts: 2
      perTryTimeout: 3s

---
apiVersion: networking.istio.io/v1beta1
kind: VirtualService
metadata:
  name: user-service
  namespace: social-backend
spec:
  hosts:
  - user-service
  http:
  - route:
    - destination:
        host: user-service
        port:
          number: 8082
    timeout: 10s

---
apiVersion: networking.istio.io/v1beta1
kind: VirtualService
metadata:
  name: media-service
  namespace: social-backend
spec:
  hosts:
  - media-service
  http:
  - match:
    - uri:
        prefix: "/upload"
    timeout: 300s  # 5 minutes for large uploads
    route:
    - destination:
        host: media-service
        port:
          number: 8083
  - route:
    - destination:
        host: media-service
        port:
          number: 8083
    timeout: 30s
```

#### 3. Destination Rules
**File**: `istio/destination-rules.yaml`

```yaml
apiVersion: networking.istio.io/v1beta1
kind: DestinationRule
metadata:
  name: auth-service
  namespace: social-backend
spec:
  host: auth-service
  trafficPolicy:
    connectionPool:
      tcp:
        maxConnections: 100
      http:
        http1MaxPendingRequests: 50
        http2MaxRequests: 100
        maxRequestsPerConnection: 2
    loadBalancer:
      simple: LEAST_REQUEST
    outlierDetection:
      consecutiveErrors: 5
      interval: 30s
      baseEjectionTime: 30s
      maxEjectionPercent: 50
  subsets:
  - name: v1
    labels:
      version: v1
  - name: canary
    labels:
      version: canary

---
apiVersion: networking.istio.io/v1beta1
kind: DestinationRule
metadata:
  name: user-service
  namespace: social-backend
spec:
  host: user-service
  trafficPolicy:
    connectionPool:
      tcp:
        maxConnections: 100
      http:
        http1MaxPendingRequests: 50
        http2MaxRequests: 100
    loadBalancer:
      consistentHash:
        httpHeaderName: "user-id"

---
apiVersion: networking.istio.io/v1beta1
kind: DestinationRule
metadata:
  name: media-service
  namespace: social-backend
spec:
  host: media-service
  trafficPolicy:
    connectionPool:
      tcp:
        maxConnections: 200
      http:
        http1MaxPendingRequests: 100
        http2MaxRequests: 200
        maxRequestsPerConnection: 1  # For large uploads

---
apiVersion: networking.istio.io/v1beta1
kind: DestinationRule
metadata:
  name: feed-service
  namespace: social-backend
spec:
  host: feed-service
  trafficPolicy:
    loadBalancer:
      simple: ROUND_ROBIN
    connectionPool:
      http:
        http2MaxRequests: 100
        maxRequestsPerConnection: 2
```

#### 4. Peer Authentication (mTLS)
**File**: `istio/peer-authentication.yaml`

```yaml
apiVersion: security.istio.io/v1beta1
kind: PeerAuthentication
metadata:
  name: default
  namespace: social-backend
spec:
  mtls:
    mode: STRICT  # Enforce mTLS for all services
```

#### 5. Authorization Policies
**File**: `istio/authorization-policies.yaml`

```yaml
apiVersion: security.istio.io/v1beta1
kind: AuthorizationPolicy
metadata:
  name: api-gateway-policy
  namespace: social-backend
spec:
  selector:
    matchLabels:
      app: api-gateway
  action: ALLOW
  rules:
  - from:
    - source:
        namespaces: ["social-backend", "istio-system"]

---
apiVersion: security.istio.io/v1beta1
kind: AuthorizationPolicy
metadata:
  name: auth-service-policy
  namespace: social-backend
spec:
  selector:
    matchLabels:
      app: auth-service
  action: ALLOW
  rules:
  - from:
    - source:
        principals: ["cluster.local/ns/social-backend/sa/api-gateway"]
        namespaces: ["social-backend"]
    to:
    - operation:
        methods: ["GET", "POST"]
        paths: ["/api/auth/*"]

---
apiVersion: security.istio.io/v1beta1
kind: AuthorizationPolicy
metadata:
  name: database-access-policy
  namespace: social-backend
spec:
  selector:
    matchLabels:
      app: postgres-auth
  action: ALLOW
  rules:
  - from:
    - source:
        principals: ["cluster.local/ns/social-backend/sa/auth-service"]
```

#### 6. Circuit Breaker & Retry
**File**: `istio/resilience.yaml`

```yaml
apiVersion: networking.istio.io/v1beta1
kind: DestinationRule
metadata:
  name: ml-model-circuit-breaker
  namespace: social-backend
spec:
  host: ml-model
  trafficPolicy:
    connectionPool:
      tcp:
        maxConnections: 50
      http:
        http1MaxPendingRequests: 10
        maxRequestsPerConnection: 1
    outlierDetection:
      consecutiveErrors: 3
      interval: 30s
      baseEjectionTime: 60s
      maxEjectionPercent: 100
      minHealthPercent: 50
```

#### 7. Request Authentication (JWT)
**File**: `istio/request-authentication.yaml`

```yaml
apiVersion: security.istio.io/v1beta1
kind: RequestAuthentication
metadata:
  name: jwt-auth
  namespace: social-backend
spec:
  selector:
    matchLabels:
      app: api-gateway
  jwtRules:
  - issuer: "https://auth.socialbackend.example.com"
    jwksUri: "https://auth.socialbackend.example.com/.well-known/jwks.json"
    audiences:
    - "social-backend-api"
```

#### 8. Telemetry Configuration
**File**: `istio/telemetry.yaml`

```yaml
apiVersion: telemetry.istio.io/v1alpha1
kind: Telemetry
metadata:
  name: social-backend-telemetry
  namespace: social-backend
spec:
  tracing:
  - providers:
    - name: jaeger
    randomSamplingPercentage: 10.0
    customTags:
      environment:
        literal:
          value: production
      service.name:
        environment:
          name: POD_NAME
  metrics:
  - providers:
    - name: prometheus
    dimensions:
      user_id:
        header:
          name: "x-user-id"
```

### Deployment Script
**File**: `scripts/deploy-istio.sh`

```bash
#!/bin/bash

set -e

echo "🌐 Deploying Istio Service Mesh..."

# Install Istio
echo "Installing Istio..."
istioctl install --set profile=production -y

# Enable sidecar injection
echo "Enabling sidecar injection..."
kubectl label namespace social-backend istio-injection=enabled --overwrite

# Deploy Istio configurations
echo "Deploying Istio configurations..."
kubectl apply -f istio/

# Wait for rollout
echo "Waiting for pod restarts..."
kubectl rollout restart deployment -n social-backend
kubectl rollout status deployment -n social-backend --timeout=5m

# Verify installation
echo "Verifying installation..."
istioctl verify-install

echo "✅ Istio deployed successfully!"
echo ""
echo "Access Kiali dashboard:"
echo "kubectl port-forward -n istio-system svc/kiali 20001:20001"
echo ""
echo "Access Jaeger dashboard:"
echo "kubectl port-forward -n istio-system svc/tracing 16686:80"
```

---

## 🎯 Option 2: Linkerd (Lightweight)

### Installation

```bash
# Install Linkerd CLI
curl --proto '=https' --tlsv1.2 -sSfL https://run.linkerd.io/install | sh
export PATH=$PATH:$HOME/.linkerd2/bin

# Install Linkerd control plane
linkerd install --crds | kubectl apply -f -
linkerd install | kubectl apply -f -

# Enable injection
kubectl annotate namespace social-backend linkerd.io/inject=enabled
```

### Configuration

#### 1. Service Profiles
**File**: `linkerd/auth-service-profile.yaml`

```yaml
apiVersion: linkerd.io/v1alpha2
kind: ServiceProfile
metadata:
  name: auth-service.social-backend.svc.cluster.local
  namespace: social-backend
spec:
  routes:
  - name: POST /api/auth/login
    condition:
      method: POST
      pathRegex: /api/auth/login
    timeout: 10s
    retries:
      limit: 3
      backoff:
        minBackoff: 100ms
        maxBackoff: 1s
        jitterRatio: 0.5
  - name: POST /api/auth/register
    condition:
      method: POST
      pathRegex: /api/auth/register
    timeout: 15s
```

#### 2. Traffic Split (Canary)
**File**: `linkerd/auth-service-split.yaml`

```yaml
apiVersion: split.smi-spec.io/v1alpha1
kind: TrafficSplit
metadata:
  name: auth-service-split
  namespace: social-backend
spec:
  service: auth-service
  backends:
  - service: auth-service-stable
    weight: 90
  - service: auth-service-canary
    weight: 10
```

### Deployment Script
**File**: `scripts/deploy-linkerd.sh`

```bash
#!/bin/bash

set -e

echo "🌐 Deploying Linkerd Service Mesh..."

# Install Linkerd
echo "Installing Linkerd CRDs..."
linkerd install --crds | kubectl apply -f -

echo "Installing Linkerd control plane..."
linkerd install | kubectl apply -f -

# Wait for Linkerd to be ready
linkerd check

# Enable injection
echo "Enabling sidecar injection..."
kubectl annotate namespace social-backend linkerd.io/inject=enabled --overwrite

# Deploy configurations
echo "Deploying Linkerd configurations..."
kubectl apply -f linkerd/

# Restart deployments
echo "Restarting deployments..."
kubectl rollout restart deployment -n social-backend
kubectl rollout status deployment -n social-backend --timeout=5m

# Install viz extension
echo "Installing Linkerd viz..."
linkerd viz install | kubectl apply -f -

echo "✅ Linkerd deployed successfully!"
echo ""
echo "Access Linkerd dashboard:"
echo "linkerd viz dashboard"
```

---

## 🔄 Migration Strategy

### Phase 1: Preparation (Day 1)
1. Install service mesh control plane
2. Test with one service (comment-service)
3. Validate metrics and tracing

### Phase 2: Gradual Rollout (Days 2-3)
1. Enable injection for namespace
2. Restart deployments in waves:
   - Wave 1: Non-critical services (comment, messaging)
   - Wave 2: Backend services (feed, social-graph)
   - Wave 3: Core services (auth, user, media)
   - Wave 4: API Gateway

### Phase 3: Configuration (Day 4)
1. Apply traffic policies
2. Enable mTLS
3. Configure retries and timeouts

### Phase 4: Optimization (Day 5)
1. Fine-tune connection pools
2. Configure circuit breakers
3. Enable distributed tracing

---

## 📊 Monitoring & Observability

### Istio Dashboards
```bash
# Kiali (Service Graph)
kubectl port-forward -n istio-system svc/kiali 20001:20001
# Open: http://localhost:20001

# Jaeger (Distributed Tracing)
kubectl port-forward -n istio-system svc/tracing 16686:80
# Open: http://localhost:16686

# Grafana (Metrics)
kubectl port-forward -n istio-system svc/grafana 3000:3000
# Open: http://localhost:3000
```

### Linkerd Dashboards
```bash
# Linkerd Viz
linkerd viz dashboard
# Opens browser automatically

# Top command
linkerd viz top deploy -n social-backend

# Tap (Live traffic)
linkerd viz tap deploy/auth-service -n social-backend
```

---

## 🔒 Security Benefits

### With Service Mesh:
✅ **Automatic mTLS**: All service-to-service communication encrypted  
✅ **Zero-trust networking**: Explicit authorization policies  
✅ **Certificate rotation**: Automatic certificate management  
✅ **Traffic encryption**: No code changes required  
✅ **Identity-based auth**: Service identities for authorization  

### Without Service Mesh:
❌ Plain HTTP between services  
❌ Manual certificate management  
❌ Network-level security only  
❌ No service-to-service auth  

---

## 📈 Performance Impact

### Resource Overhead:
- **CPU**: +10-15% per pod (sidecar proxy)
- **Memory**: +50-100MB per pod
- **Latency**: +1-3ms per request

### Benefits:
- **Connection pooling**: Reduces connection overhead
- **Load balancing**: Intelligent traffic distribution
- **Retries**: Automatic failure recovery
- **Circuit breaking**: Prevents cascade failures

**Net Result**: Slightly higher resource usage, but **significantly improved reliability**

---

## 🎯 Recommendation

### For Your Project:

**Choose Istio if:**
- ✅ Need full feature set
- ✅ Want advanced traffic management
- ✅ Planning multi-cluster setup
- ✅ Need fine-grained control

**Choose Linkerd if:**
- ✅ Want simplicity
- ✅ Lower resource overhead important
- ✅ Getting started with service mesh
- ✅ Prefer operational simplicity

**My Recommendation**: Start with **Linkerd** for simplicity, migrate to **Istio** if you need advanced features.

---

## 🚀 Quick Start

### Deploy Linkerd (Recommended)
```bash
chmod +x scripts/deploy-linkerd.sh
./scripts/deploy-linkerd.sh
```

### Deploy Istio (Advanced)
```bash
chmod +x scripts/deploy-istio.sh
./scripts/deploy-istio.sh
```

---

## 📝 Testing Service Mesh

### 1. Verify mTLS
```bash
# Istio
istioctl authn tls-check api-gateway.social-backend.svc.cluster.local

# Linkerd
linkerd viz edges deployment -n social-backend
```

### 2. Test Traffic Splitting
```bash
# Send 100 requests
for i in {1..100}; do
  curl -s http://api-gateway/api/auth/health | jq .version
done | sort | uniq -c
```

### 3. Test Circuit Breaker
```bash
# Overload ML model
hey -n 1000 -c 50 http://api-gateway/api/ml/predict

# Check if circuit breaker triggered
kubectl logs -n social-backend deploy/ml-model-v1 -c istio-proxy | grep "overflow"
```

---

## 🎉 Benefits You Get

✅ **Zero-trust security**: mTLS between all services  
✅ **Advanced traffic control**: Canary, blue-green, A/B testing  
✅ **Resilience**: Retries, timeouts, circuit breakers  
✅ **Observability**: Distributed tracing out-of-the-box  
✅ **Performance**: Connection pooling, load balancing  
✅ **No code changes**: All functionality via configuration  

---

**Status**: 📋 Ready to Deploy  
**Complexity**: Medium  
**Value**: High  
**Recommendation**: Deploy when you need advanced traffic management or mTLS


