# Social Backend Helm Chart

Production-ready Helm chart for deploying the complete Social Media Backend platform to Kubernetes.

## 📋 Overview

This Helm chart deploys a complete microservices-based social media backend with:

- **9 Microservices**: API Gateway, Auth, User, Media, Feed, ML Model, Messaging, Social Graph, Comment
- **Multiple Databases**: PostgreSQL (3 instances), MongoDB
- **Infrastructure**: Redis, MinIO, RabbitMQ
- **Auto-scaling**: Horizontal Pod Autoscaling for all services
- **Health Checks**: Liveness and readiness probes
- **Persistence**: StatefulSets with PVCs for all stateful components

## 🚀 Quick Start

### Prerequisites

- Kubernetes 1.24+
- Helm 3.8+
- kubectl configured
- Container registry for images

### Install Development

```bash
# From project root
helm install social-backend ./helm/social-backend \
  --namespace social-backend-dev \
  --create-namespace \
  --values ./helm/social-backend/values-dev.yaml \
  --set global.registry=localhost:5000
```

### Install Production

```bash
# Set required secrets
export JWT_SECRET=$(openssl rand -base64 64)
export POSTGRES_PASSWORD=$(openssl rand -base64 32)
export REDIS_PASSWORD=$(openssl rand -base64 32)

# Deploy
helm install social-backend ./helm/social-backend \
  --namespace social-backend-prod \
  --create-namespace \
  --values ./helm/social-backend/values-prod.yaml \
  --set global.registry=your-registry.com \
  --set global.jwtSecret=$JWT_SECRET \
  --set postgresqlAuth.auth.password=$POSTGRES_PASSWORD \
  --set postgresqlMedia.auth.password=$POSTGRES_PASSWORD \
  --set postgresqlUser.auth.password=$POSTGRES_PASSWORD \
  --set redis.auth.password=$REDIS_PASSWORD
```

## 📦 Components

### Microservices

| Service | Port | Purpose |
|---------|------|---------|
| api-gateway | 8080 | API Gateway and routing |
| auth-service | 8084 | Authentication & JWT management |
| user-service | 8081 | User profiles and management |
| media-service | 8082 | Media upload and storage |
| feed-service | 8083 | Content feed generation |
| ml-model-v1 | 5000 | ML predictions (Java/Spring Boot) |
| messaging-service | 8087 | Real-time messaging |
| social-graph-service | 8086 | Social connections |
| comment-service | 8085 | Comments management |

### Infrastructure

- **PostgreSQL**: 3 separate instances for Auth, Media, and User services
- **MongoDB**: Document store for messaging
- **Redis**: Cache and session storage
- **MinIO**: S3-compatible object storage
- **RabbitMQ**: Message queue

## ⚙️ Configuration

### Values Files

- `values.yaml` - Default production values
- `values-dev.yaml` - Development overrides
- `values-prod.yaml` - Production overrides

### Key Configuration Options

#### Global Settings

```yaml
global:
  registry: "your-registry.com"
  namespace: "social-backend"
  storageClass: "standard"
  jwtSecret: ""  # Override via --set
```

#### Service Configuration

```yaml
apiGateway:
  enabled: true
  replicaCount: 3
  image:
    repository: api-gateway
    tag: "latest"
  resources:
    requests:
      memory: "1Gi"
      cpu: "500m"
  autoscaling:
    enabled: true
    minReplicas: 3
    maxReplicas: 10
```

#### Database Configuration

```yaml
postgresqlAuth:
  enabled: true
  auth:
    database: authdb
    password: ""  # Override via --set
  persistence:
    size: 50Gi
```

### Ingress Configuration

```yaml
apiGateway:
  ingress:
    enabled: true
    className: "nginx"
    hosts:
      - host: api.yourdomain.com
        paths:
          - path: /
            pathType: Prefix
    tls:
      - secretName: api-gateway-tls
        hosts:
          - api.yourdomain.com
```

## 🔐 Secrets Management

### Method 1: Kubernetes Secrets

```bash
kubectl create secret generic social-backend-secrets \
  --namespace social-backend-prod \
  --from-literal=JWT_SECRET=$(openssl rand -base64 64) \
  --from-literal=POSTGRES_PASSWORD=$(openssl rand -base64 32)
```

### Method 2: Helm --set

```bash
helm install social-backend ./helm/social-backend \
  --set global.jwtSecret=$JWT_SECRET \
  --set postgresqlAuth.auth.password=$POSTGRES_PASSWORD
```

### Method 3: External Secrets Operator

See [KUBERNETES_DEPLOYMENT_GUIDE.md](../../KUBERNETES_DEPLOYMENT_GUIDE.md#using-external-secrets-operator)

## 🔍 Monitoring & Health

### Health Endpoints

All Spring Boot services expose:
- `/actuator/health/liveness` - Liveness probe
- `/actuator/health/readiness` - Readiness probe

### Prometheus Metrics

All services expose metrics at `/actuator/prometheus`

### Check Status

```bash
# Pod status
kubectl get pods -n social-backend-prod

# Service endpoints
kubectl get svc -n social-backend-prod

# Ingress
kubectl get ingress -n social-backend-prod

# HPA status
kubectl get hpa -n social-backend-prod
```

## 🔄 Upgrade

```bash
# Upgrade to new version
helm upgrade social-backend ./helm/social-backend \
  --namespace social-backend-prod \
  --values ./helm/social-backend/values-prod.yaml \
  --set apiGateway.image.tag=v2.0.0

# Check rollout status
kubectl rollout status deployment/social-backend-api-gateway -n social-backend-prod
```

## 🔙 Rollback

```bash
# View history
helm history social-backend -n social-backend-prod

# Rollback to previous
helm rollback social-backend -n social-backend-prod

# Rollback to specific revision
helm rollback social-backend 3 -n social-backend-prod
```

## 🗑️ Uninstall

```bash
# Uninstall release
helm uninstall social-backend -n social-backend-prod

# Delete namespace (including PVCs)
kubectl delete namespace social-backend-prod
```

## 📁 Chart Structure

```
social-backend/
├── Chart.yaml                          # Chart metadata
├── values.yaml                         # Default values
├── values-dev.yaml                     # Development overrides
├── values-prod.yaml                    # Production overrides
├── templates/
│   ├── _helpers.tpl                   # Helper templates
│   ├── namespace.yaml                 # Namespace
│   ├── configmap.yaml                 # Configuration
│   ├── secrets.yaml                   # Secrets
│   ├── serviceaccount.yaml            # Service account
│   ├── rbac.yaml                      # RBAC rules
│   │
│   ├── api-gateway-deployment.yaml    # API Gateway
│   ├── api-gateway-service.yaml
│   ├── api-gateway-hpa.yaml
│   ├── api-gateway-ingress.yaml
│   │
│   ├── auth-service-deployment.yaml   # Auth Service
│   ├── user-service-deployment.yaml   # User Service
│   ├── media-service-deployment.yaml  # Media Service
│   ├── feed-service-deployment.yaml   # Feed Service
│   ├── ml-model-deployment.yaml       # ML Model v1 (Java/Spring Boot)
│   ├── messaging-service-deployment.yaml
│   ├── social-graph-service-deployment.yaml
│   ├── comment-service-deployment.yaml
│   ├── services-hpa.yaml              # HPAs for all services
│   │
│   ├── postgres-auth-statefulset.yaml # PostgreSQL instances
│   ├── postgres-media-statefulset.yaml
│   ├── postgres-user-statefulset.yaml
│   ├── mongodb-statefulset.yaml       # MongoDB
│   ├── minio-statefulset.yaml         # MinIO
│   └── rabbitmq-statefulset.yaml      # RabbitMQ
```

## 🛠️ Development

### Lint Chart

```bash
helm lint ./helm/social-backend
```

### Test Rendering

```bash
helm template social-backend ./helm/social-backend \
  --values ./helm/social-backend/values-dev.yaml
```

### Dry Run

```bash
helm install social-backend ./helm/social-backend \
  --dry-run --debug \
  --values ./helm/social-backend/values-dev.yaml
```

## 📚 Additional Resources

- [Main Deployment Guide](../../KUBERNETES_DEPLOYMENT_GUIDE.md)
- [Container Orchestration Index](../../CONTAINER_ORCHESTRATION_INDEX.md)
- [Helm Documentation](https://helm.sh/docs/)

## 🔄 CI/CD Integration

This Helm chart can be deployed using either CI/CD platform:

### GitHub Actions
```bash
# Automatically triggered on push to main or tag creation
# See: .github/workflows/cd-gitops-improved.yml
```

### Jenkins
```bash
# Run Jenkins pipeline with DEPLOY=true parameter
# See: Jenkinsfile and JENKINS_PIPELINE_GUIDE.md
```

For detailed CI/CD documentation, see:
- [CI/CD Flow Diagram](../../docs/CICD_FLOW_DIAGRAM.md)
- [Jenkins Pipeline Guide](../../JENKINS_PIPELINE_GUIDE.md)

## 🆘 Troubleshooting

### Pods Not Starting

```bash
kubectl describe pod <pod-name> -n social-backend-prod
kubectl logs <pod-name> -n social-backend-prod
```

### Service Discovery Issues

```bash
kubectl get endpoints -n social-backend-prod
```

### Storage Issues

```bash
kubectl get pvc -n social-backend-prod
kubectl describe pvc <pvc-name> -n social-backend-prod
```

## 📝 Version History

- **1.0.0** - Initial release with all services

---

**Maintainer**: Social Backend Team  
**Last Updated**: January 1, 2026

