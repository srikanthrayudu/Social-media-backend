# Kubernetes Deployment Guide - Social Media Backend

Complete guide for deploying the Social Media Backend platform to Kubernetes using Helm.

## 📋 Table of Contents

- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Architecture Overview](#architecture-overview)
- [Installation](#installation)
- [Configuration](#configuration)
- [Secrets Management](#secrets-management)
- [Monitoring](#monitoring)
- [Troubleshooting](#troubleshooting)

## 🚀 Prerequisites

### Required Tools

- **Kubernetes**: v1.24 or higher
- **Helm**: v3.8 or higher
- **kubectl**: Configured to access your cluster
- **Container Registry**: For storing Docker images

### System Requirements

**Development Environment:**
- 8 GB RAM minimum
- 4 CPU cores minimum
- 50 GB storage

**Production Environment:**
- 32 GB RAM minimum
- 16 CPU cores minimum
- 500 GB storage (depending on load)

## 🎯 Quick Start

### 1. Build and Push Container Images

```bash
# Build all service images
./scripts/build-all-images.sh

# Tag and push to your registry
export REGISTRY="your-registry.com"
podman tag api-gateway:latest $REGISTRY/api-gateway:latest
podman push $REGISTRY/api-gateway:latest
# Repeat for all services...
```

### 2. Install Helm Dependencies

```bash
cd helm/social-backend
helm dependency update
```

### 3. Create Namespace

```bash
kubectl create namespace social-backend-dev
```

### 4. Deploy to Development

```bash
helm install social-backend ./helm/social-backend \
  --namespace social-backend-dev \
  --values ./helm/social-backend/values-dev.yaml \
  --set global.registry=localhost:5000
```

### 5. Verify Installation

```bash
# Check pod status
kubectl get pods -n social-backend-dev

# Check services
kubectl get svc -n social-backend-dev

# View logs
kubectl logs -f deployment/social-backend-api-gateway -n social-backend-dev
```

## 🏗️ Architecture Overview

### Services Deployed

| Service | Port | Replicas (Dev/Prod) | Purpose |
|---------|------|---------------------|---------|
| API Gateway | 8080 | 1 / 3 | Entry point, routing |
| Auth Service | 8084 | 1 / 3 | Authentication & authorization |
| User Service | 8081 | 1 / 3 | User profile management |
| Media Service | 8082 | 1 / 3 | Media upload & storage |
| Feed Service | 8083 | 1 / 3 | Content feed generation |
| ML Model | 5000 | 1 / 3 | Machine learning predictions |
| Messaging Service | 8087 | 1 / 3 | Real-time messaging |
| Social Graph Service | 8086 | 1 / 3 | Follow/connection management |
| Comment Service | 8085 | 1 / 3 | Comment management |

### Infrastructure Components

| Component | Purpose | Storage (Dev/Prod) |
|-----------|---------|-------------------|
| PostgreSQL (Auth) | Auth service database | 5 GB / 50 GB |
| PostgreSQL (Media) | Media service database | 5 GB / 100 GB |
| PostgreSQL (User) | User service database | 5 GB / 50 GB |
| MongoDB | Messaging database | 5 GB / 50 GB |
| Redis | Cache & session store | 5 GB / 20 GB |
| MinIO | Object storage (S3-compatible) | 10 GB / 500 GB |
| RabbitMQ | Message queue | 5 GB / 20 GB |

## 📦 Installation

### Development Environment

```bash
# Install with development values
helm install social-backend ./helm/social-backend \
  --namespace social-backend-dev \
  --create-namespace \
  --values ./helm/social-backend/values-dev.yaml \
  --set global.registry=localhost:5000
```

### Production Environment

```bash
# Create production namespace
kubectl create namespace social-backend-prod

# Create secrets (see Secrets Management section)
kubectl create secret generic production-secrets \
  --namespace social-backend-prod \
  --from-literal=JWT_SECRET=$JWT_SECRET \
  --from-literal=POSTGRES_PASSWORD=$POSTGRES_PASSWORD \
  --from-literal=REDIS_PASSWORD=$REDIS_PASSWORD

# Install with production values
helm install social-backend ./helm/social-backend \
  --namespace social-backend-prod \
  --values ./helm/social-backend/values-prod.yaml \
  --set global.registry=your-registry.com \
  --set global.jwtSecret=$JWT_SECRET \
  --set postgresqlAuth.auth.password=$POSTGRES_PASSWORD \
  --set postgresqlMedia.auth.password=$POSTGRES_PASSWORD \
  --set postgresqlUser.auth.password=$POSTGRES_PASSWORD \
  --set redis.auth.password=$REDIS_PASSWORD \
  --set mongodb.auth.password=$MONGO_PASSWORD \
  --set minio.rootUser=$MINIO_USER \
  --set minio.rootPassword=$MINIO_PASSWORD \
  --set rabbitmq.auth.password=$RABBITMQ_PASSWORD \
  --set apiGateway.ingress.hosts[0].host=api.yourdomain.com
```

## ⚙️ Configuration

### Custom Values Override

Create a custom values file:

```yaml
# my-values.yaml
global:
  registry: "my-registry.com"
  namespace: "my-namespace"

apiGateway:
  replicaCount: 5
  ingress:
    hosts:
      - host: api.mycompany.com
        paths:
          - path: /
            pathType: Prefix

authService:
  resources:
    requests:
      memory: "2Gi"
      cpu: "1000m"
```

Apply custom values:

```bash
helm upgrade social-backend ./helm/social-backend \
  --namespace social-backend-prod \
  --values ./helm/social-backend/values-prod.yaml \
  --values my-values.yaml
```

### Service-Specific Configuration

#### Enable/Disable Services

```yaml
# Disable specific services
commentService:
  enabled: false

socialGraphService:
  enabled: false
```

#### Resource Tuning

```yaml
# Increase resources for media service
mediaService:
  resources:
    requests:
      memory: "4Gi"
      cpu: "2000m"
    limits:
      memory: "8Gi"
      cpu: "4000m"
```

#### Autoscaling Configuration

```yaml
# Adjust autoscaling thresholds
feedService:
  autoscaling:
    enabled: true
    minReplicas: 5
    maxReplicas: 20
    targetCPUUtilizationPercentage: 60
    targetMemoryUtilizationPercentage: 70
```

## 🔐 Secrets Management

### Using Kubernetes Secrets

Create secrets before installation:

```bash
# Create namespace
kubectl create namespace social-backend-prod

# Create secrets
kubectl create secret generic social-backend-secrets \
  --namespace social-backend-prod \
  --from-literal=JWT_SECRET=$(openssl rand -base64 64) \
  --from-literal=POSTGRES_PASSWORD=$(openssl rand -base64 32) \
  --from-literal=REDIS_PASSWORD=$(openssl rand -base64 32) \
  --from-literal=MONGO_PASSWORD=$(openssl rand -base64 32) \
  --from-literal=MINIO_ROOT_PASSWORD=$(openssl rand -base64 32) \
  --from-literal=RABBITMQ_PASSWORD=$(openssl rand -base64 32)
```

### Using External Secrets Operator

Install External Secrets Operator:

```bash
helm repo add external-secrets https://charts.external-secrets.io
helm install external-secrets external-secrets/external-secrets \
  --namespace external-secrets-system \
  --create-namespace
```

Create SecretStore and ExternalSecret:

```yaml
apiVersion: external-secrets.io/v1beta1
kind: SecretStore
metadata:
  name: vault-backend
  namespace: social-backend-prod
spec:
  provider:
    vault:
      server: "https://vault.example.com"
      path: "secret"
      version: "v2"
      auth:
        tokenSecretRef:
          name: "vault-token"
          key: "token"
---
apiVersion: external-secrets.io/v1beta1
kind: ExternalSecret
metadata:
  name: social-backend-secrets
  namespace: social-backend-prod
spec:
  refreshInterval: 1h
  secretStoreRef:
    name: vault-backend
    kind: SecretStore
  target:
    name: social-backend-secrets
  data:
  - secretKey: JWT_SECRET
    remoteRef:
      key: social-backend/jwt-secret
  - secretKey: POSTGRES_PASSWORD
    remoteRef:
      key: social-backend/postgres-password
```

### Using Sealed Secrets

Install Sealed Secrets:

```bash
helm repo add sealed-secrets https://bitnami-labs.github.io/sealed-secrets
helm install sealed-secrets sealed-secrets/sealed-secrets \
  --namespace kube-system
```

Create and seal secrets:

```bash
# Create secret locally
kubectl create secret generic social-backend-secrets \
  --dry-run=client \
  --from-literal=JWT_SECRET=$JWT_SECRET \
  -o yaml > secret.yaml

# Seal the secret
kubeseal -f secret.yaml -w sealed-secret.yaml

# Apply sealed secret
kubectl apply -f sealed-secret.yaml -n social-backend-prod
```

## 🔍 Monitoring

### Health Checks

All services expose actuator health endpoints:

```bash
# Check API Gateway health
kubectl port-forward svc/social-backend-api-gateway 8080:8080 -n social-backend-prod
curl http://localhost:8080/actuator/health

# Check all services
for svc in api-gateway auth-service user-service media-service feed-service; do
  echo "Checking $svc..."
  kubectl exec -it deployment/social-backend-$svc -n social-backend-prod -- \
    curl -s localhost:8080/actuator/health
done
```

### View Logs

```bash
# Stream logs from a specific service
kubectl logs -f deployment/social-backend-api-gateway -n social-backend-prod

# View logs from all replicas
kubectl logs -l app.kubernetes.io/component=api-gateway -n social-backend-prod

# View recent errors
kubectl logs deployment/social-backend-auth-service -n social-backend-prod | grep ERROR
```

### Metrics

Install Prometheus and Grafana:

```bash
# Add Prometheus Helm repository
helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
helm repo update

# Install Prometheus
helm install prometheus prometheus-community/kube-prometheus-stack \
  --namespace monitoring \
  --create-namespace

# Access Grafana
kubectl port-forward svc/prometheus-grafana 3000:80 -n monitoring
# Default credentials: admin/prom-operator
```

## 🔧 Troubleshooting

### Pod Not Starting

```bash
# Check pod status
kubectl get pods -n social-backend-prod

# Describe pod for events
kubectl describe pod <pod-name> -n social-backend-prod

# Check logs
kubectl logs <pod-name> -n social-backend-prod --previous
```

### Database Connection Issues

```bash
# Check database pod
kubectl get pods -l app.kubernetes.io/component=database-auth -n social-backend-prod

# Test database connectivity
kubectl exec -it deployment/social-backend-auth-service -n social-backend-prod -- \
  bash -c 'pg_isready -h social-backend-postgres-auth -U postgres'
```

### Service Discovery Issues

```bash
# Check service endpoints
kubectl get endpoints -n social-backend-prod

# Test service connectivity
kubectl run -it --rm debug --image=busybox --restart=Never -n social-backend-prod -- \
  wget -O- http://social-backend-user-service:8081/actuator/health
```

### Ingress Not Working

```bash
# Check ingress status
kubectl get ingress -n social-backend-prod

# Describe ingress
kubectl describe ingress social-backend-api-gateway -n social-backend-prod

# Check ingress controller logs
kubectl logs -n ingress-nginx -l app.kubernetes.io/component=controller
```

### Storage Issues

```bash
# Check PVC status
kubectl get pvc -n social-backend-prod

# Check PV status
kubectl get pv

# Describe PVC for events
kubectl describe pvc <pvc-name> -n social-backend-prod
```

## 🔄 Upgrade & Rollback

### Upgrade Deployment

```bash
# Update images
helm upgrade social-backend ./helm/social-backend \
  --namespace social-backend-prod \
  --values ./helm/social-backend/values-prod.yaml \
  --set global.registry=your-registry.com \
  --set apiGateway.image.tag=v2.0.0

# Check rollout status
kubectl rollout status deployment/social-backend-api-gateway -n social-backend-prod
```

### Rollback Deployment

```bash
# View revision history
helm history social-backend -n social-backend-prod

# Rollback to previous version
helm rollback social-backend -n social-backend-prod

# Rollback to specific revision
helm rollback social-backend 3 -n social-backend-prod
```

## 🗑️ Uninstall

### Remove Deployment

```bash
# Uninstall Helm release
helm uninstall social-backend -n social-backend-prod

# Delete namespace (including PVCs)
kubectl delete namespace social-backend-prod
```

### Keep Data (PVCs)

```bash
# Uninstall but keep PVCs
helm uninstall social-backend -n social-backend-prod

# PVCs remain and can be reused in next installation
kubectl get pvc -n social-backend-prod
```

## 📚 Additional Resources

- [Helm Documentation](https://helm.sh/docs/)
- [Kubernetes Documentation](https://kubernetes.io/docs/)
- [Container Orchestration Index](../CONTAINER_ORCHESTRATION_INDEX.md)
- [Service-Specific Documentation](../docs/)

## 🆘 Support

For issues and questions:
- Check [Troubleshooting](#troubleshooting) section
- Review service logs
- Consult service-specific documentation in each service's directory

---

**Version**: 1.0.0  
**Last Updated**: December 22, 2025

