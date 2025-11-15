# Helm Charts for Social Media Backend

This directory contains Helm charts for deploying the Social Media Backend platform to Kubernetes.

## 📦 Available Charts

### social-backend
Complete Helm chart for all microservices, databases, and infrastructure components.

**Location**: `social-backend/`  
**Version**: 1.0.0  
**Status**: Production-ready

## 🚀 Quick Start

### Prerequisites
- Kubernetes 1.24+
- Helm 3.8+
- kubectl configured

### Installation

```bash
# Add required repositories
helm repo add bitnami https://charts.bitnami.com/bitnami
helm repo update

# Install to development
helm install social-backend ./social-backend \
  --namespace social-backend-dev \
  --create-namespace \
  --values ./social-backend/values-dev.yaml

# Install to production
helm install social-backend ./social-backend \
  --namespace social-backend-prod \
  --create-namespace \
  --values ./social-backend/values-prod.yaml \
  --set postgresql.auth.password=$POSTGRES_PASSWORD \
  --set redis.auth.password=$REDIS_PASSWORD
```

## 📚 Documentation

- **[social-backend/README.md](social-backend/README.md)** - Complete chart documentation
- **[../CONTAINER_ORCHESTRATION_INDEX.md](../CONTAINER_ORCHESTRATION_INDEX.md)** - Full orchestration guide
- **[../CONTAINER_ORCHESTRATION_ROADMAP.md](../CONTAINER_ORCHESTRATION_ROADMAP.md)** - Kubernetes implementation guide

## 🎯 Chart Features

- ✅ All microservices configured
- ✅ PostgreSQL with persistence
- ✅ Redis cluster
- ✅ Horizontal Pod Autoscaling (HPA)
- ✅ Ingress with SSL/TLS
- ✅ Resource limits and requests
- ✅ Liveness and readiness probes
- ✅ ConfigMaps and Secrets
- ✅ Multi-environment support

## 🛠️ Development

```bash
# Lint chart
helm lint ./social-backend

# Test rendering
helm template social-backend ./social-backend \
  --values ./social-backend/values-dev.yaml

# Dry-run installation
helm install social-backend ./social-backend \
  --dry-run --debug \
  --values ./social-backend/values-dev.yaml
```

## 📖 Learn More

See [CONTAINER_ORCHESTRATION_INDEX.md](../CONTAINER_ORCHESTRATION_INDEX.md) for complete documentation.

---

**Created**: November 15, 2025  
**Version**: 1.0

