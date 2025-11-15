# 🚀 Container Orchestration Quick Start Guide

## 📋 Overview

This is a quick reference guide for the container orchestration strategy across Docker (Development), Podman (Production), and Kubernetes (Scale).

> **Full Documentation**: [CONTAINER_ORCHESTRATION_ROADMAP.md](CONTAINER_ORCHESTRATION_ROADMAP.md)

---

## 🎯 Current Status (Q4 2025)

### ✅ What Works Now

**Docker Development Environment**:
- All 9 services containerized
- Docker Compose orchestration
- 3 PostgreSQL databases
- Redis and MinIO integration

**Quick Start**:
```bash
# Start entire stack
docker compose up -d

# View services
docker compose ps

# View logs
docker compose logs -f api-gateway

# Stop everything
docker compose down
```

---

## 🔮 Future Phases

### Phase 1: Docker Enhancement (Current → Q1 2026)

**Goals**:
- [ ] Multi-stage Dockerfile optimization
- [ ] Separate dev/prod profiles
- [ ] BuildKit integration
- [ ] Better health checks

**Quick Implementation**:
```bash
# Enable BuildKit
export DOCKER_BUILDKIT=1

# Build with cache
docker compose build --parallel

# Use dev profile
docker compose -f docker-compose.yml -f docker-compose.dev.yml up
```

---

### Phase 2: Podman Production (Q1 2026)

**Why Podman?**
- ✅ Rootless (better security)
- ✅ Daemonless (no single point of failure)
- ✅ Docker CLI compatible
- ✅ Systemd integration

**Migration Steps**:

#### Step 1: Install Podman
```bash
# RHEL/CentOS/Fedora
sudo dnf install podman podman-compose

# Ubuntu/Debian
sudo apt install podman podman-compose

# Verify
podman --version
```

#### Step 2: Test Compatibility
```bash
# Alias for convenience
alias docker=podman
alias docker-compose=podman-compose

# Test existing docker-compose.yml
podman-compose up -d

# Verify
podman ps
```

#### Step 3: Configure Rootless
```bash
# Setup user namespaces
sudo usermod --add-subuids 100000-165535 --add-subgids 100000-165535 $USER

# Enable lingering (for systemd services)
loginctl enable-linger $USER

# Log out and back in
```

#### Step 4: Production Deployment
```bash
# Pull images
podman-compose pull

# Start services
podman-compose -f podman-compose.production.yml up -d

# Generate systemd units
podman generate systemd --new --name eureka-server > ~/.config/systemd/user/eureka-server.service

# Enable service
systemctl --user enable eureka-server.service
systemctl --user start eureka-server.service
```

#### Step 5: Monitor
```bash
# View all containers
podman ps

# View logs with journald
journalctl CONTAINER_NAME=api-gateway -f

# Check systemd services
systemctl --user status eureka-server.service
```

---

### Phase 3: Kubernetes Scale (Q2-Q3 2026)

**When to Use Kubernetes**:
- 🚀 Traffic exceeds single server
- 🌍 Multi-region required
- 📈 Need auto-scaling
- 🔄 Complex deployments (canary, blue-green)

**Quick Setup (Local Development)**:

#### Option 1: Minikube
```bash
# Install Minikube
curl -LO https://storage.googleapis.com/minikube/releases/latest/minikube-linux-amd64
sudo install minikube-linux-amd64 /usr/local/bin/minikube

# Start cluster
minikube start --cpus=4 --memory=8192

# Enable addons
minikube addons enable ingress
minikube addons enable metrics-server

# View dashboard
minikube dashboard
```

#### Option 2: Kind (Kubernetes in Docker)
```bash
# Install Kind
curl -Lo ./kind https://kind.sigs.k8s.io/dl/v0.20.0/kind-linux-amd64
chmod +x ./kind
sudo mv ./kind /usr/local/bin/kind

# Create cluster
kind create cluster --name social-backend

# Verify
kubectl cluster-info
```

**Convert Docker Compose to Kubernetes**:
```bash
# Install Kompose
curl -L https://github.com/kubernetes/kompose/releases/download/v1.31.2/kompose-linux-amd64 -o kompose
chmod +x kompose
sudo mv kompose /usr/local/bin/

# Convert
kompose convert -f docker-compose.yml -o k8s/

# Apply to cluster
kubectl apply -f k8s/
```

**Production Deployment with Helm**:
```bash
# Install Helm
curl https://raw.githubusercontent.com/helm/helm/main/scripts/get-helm-3 | bash

# Deploy application
helm install social-backend ./helm/social-backend \
  --namespace production \
  --create-namespace \
  --values ./helm/social-backend/values-prod.yaml

# Check status
kubectl get pods -n production
helm status social-backend -n production

# Upgrade
helm upgrade social-backend ./helm/social-backend \
  --namespace production \
  --values ./helm/social-backend/values-prod.yaml

# Rollback if needed
helm rollback social-backend -n production
```

**Essential Kubernetes Commands**:
```bash
# View all resources
kubectl get all -n production

# View pods
kubectl get pods -n production

# View logs
kubectl logs -f deployment/api-gateway -n production

# Scale deployment
kubectl scale deployment api-gateway --replicas=5 -n production

# Port forward for testing
kubectl port-forward svc/api-gateway 8080:8080 -n production

# Execute command in pod
kubectl exec -it api-gateway-xxx -n production -- /bin/sh

# View resource usage
kubectl top pods -n production
kubectl top nodes

# Describe resource
kubectl describe pod api-gateway-xxx -n production
```

---

## 📊 Comparison Cheat Sheet

### Which to Use When?

| Use Case | Technology | Commands |
|----------|-----------|----------|
| **Local Development** | Docker Compose | `docker compose up -d` |
| **Single Server Production** | Podman | `podman-compose up -d` |
| **High Traffic / Multi-Server** | Kubernetes | `kubectl apply -f k8s/` |
| **Managed Deployment** | Kubernetes + Helm | `helm install myapp ./chart` |

### Command Equivalents

| Docker | Podman | Kubernetes |
|--------|--------|------------|
| `docker ps` | `podman ps` | `kubectl get pods` |
| `docker logs -f <container>` | `podman logs -f <container>` | `kubectl logs -f pod/<pod>` |
| `docker exec -it <container> sh` | `podman exec -it <container> sh` | `kubectl exec -it <pod> -- sh` |
| `docker compose up` | `podman-compose up` | `kubectl apply -f k8s/` |
| `docker compose down` | `podman-compose down` | `kubectl delete -f k8s/` |
| `docker compose restart <svc>` | `podman-compose restart <svc>` | `kubectl rollout restart deploy/<name>` |

---

## 🔧 Common Tasks

### Task 1: Update a Service

**Docker (Dev)**:
```bash
# Edit code, then:
docker compose build api-gateway
docker compose up -d api-gateway
```

**Podman (Production)**:
```bash
# Build new image
podman build -t api-gateway:latest ./api-gateway

# Stop and remove old container
podman stop api-gateway
podman rm api-gateway

# Start new container
podman-compose up -d api-gateway
```

**Kubernetes (Scale)**:
```bash
# Build and push image
docker build -t registry.io/api-gateway:v2 ./api-gateway
docker push registry.io/api-gateway:v2

# Update deployment
kubectl set image deployment/api-gateway api-gateway=registry.io/api-gateway:v2 -n production

# Or use Helm
helm upgrade social-backend ./helm/social-backend \
  --set apiGateway.image.tag=v2 \
  -n production
```

---

### Task 2: View Logs

**Docker**:
```bash
docker compose logs -f api-gateway
docker compose logs -f  # All services
```

**Podman**:
```bash
# Container logs
podman logs -f api-gateway

# Systemd/journald logs
journalctl CONTAINER_NAME=api-gateway -f
```

**Kubernetes**:
```bash
# Single pod
kubectl logs -f deployment/api-gateway -n production

# All pods of deployment
kubectl logs -f -l app=api-gateway -n production

# Previous crashed pod
kubectl logs -p pod/api-gateway-xxx -n production
```

---

### Task 3: Scale Service

**Docker**:
```bash
# Edit docker-compose.yml
services:
  api-gateway:
    deploy:
      replicas: 3

# Apply
docker compose up -d --scale api-gateway=3
```

**Podman**:
```bash
# Similar to Docker
podman-compose up -d --scale api-gateway=3

# Or use systemd instances
systemctl --user start api-gateway@{1..3}.service
```

**Kubernetes**:
```bash
# Manual scaling
kubectl scale deployment api-gateway --replicas=5 -n production

# Auto-scaling (HPA)
kubectl autoscale deployment api-gateway \
  --min=3 --max=10 \
  --cpu-percent=70 \
  -n production

# Check HPA status
kubectl get hpa -n production
```

---

### Task 4: Troubleshoot Issues

**Docker**:
```bash
# Check service status
docker compose ps

# View resource usage
docker stats

# Inspect container
docker inspect api-gateway

# Enter container
docker exec -it api-gateway bash
```

**Podman**:
```bash
# Check status
podman ps -a

# Inspect
podman inspect api-gateway

# View events
podman events

# Check logs
journalctl CONTAINER_NAME=api-gateway --since "5 minutes ago"
```

**Kubernetes**:
```bash
# Check pod status
kubectl get pods -n production

# Describe pod (see events)
kubectl describe pod api-gateway-xxx -n production

# Check events
kubectl get events -n production --sort-by='.lastTimestamp'

# Enter pod
kubectl exec -it api-gateway-xxx -n production -- bash

# Check resource usage
kubectl top pods -n production
```

---

### Task 5: Backup & Restore

**Docker/Podman (Database)**:
```bash
# Backup PostgreSQL
docker exec postgres pg_dump -U postgres social_media > backup.sql

# Restore
cat backup.sql | docker exec -i postgres psql -U postgres social_media

# Backup volume
docker run --rm -v postgres-data:/data -v $(pwd):/backup alpine tar czf /backup/postgres-backup.tar.gz /data
```

**Kubernetes (Database)**:
```bash
# Backup
kubectl exec postgres-0 -n production -- pg_dump -U postgres social_media > backup.sql

# Restore
cat backup.sql | kubectl exec -i postgres-0 -n production -- psql -U postgres social_media

# Or use Velero for complete cluster backups
velero backup create social-backend-backup --include-namespaces production
```

---

## 🔐 Security Checklist

### Docker Development
- [ ] Use `.env` files for secrets (not committed to git)
- [ ] Run containers as non-root user
- [ ] Scan images: `docker scan <image>`
- [ ] Use official base images

### Podman Production
- [x] Run rootless containers
- [ ] Use SELinux labels (`:Z` in volume mounts)
- [ ] Limit capabilities (`--cap-drop=ALL`)
- [ ] Use read-only root filesystem where possible
- [ ] Scan images: `podman scan <image>` or `trivy image <image>`

### Kubernetes Scale
- [ ] Use RBAC (Role-Based Access Control)
- [ ] Network policies for pod-to-pod communication
- [ ] Use secrets for sensitive data (not ConfigMaps)
- [ ] Pod Security Standards/Policies
- [ ] Image pull policies (Always for production)
- [ ] Resource limits on all pods
- [ ] Use private container registry
- [ ] Regular security scans (Trivy, Snyk)

---

## 📚 Essential Resources

### Documentation
- [Docker Documentation](https://docs.docker.com/)
- [Podman Documentation](https://docs.podman.io/)
- [Kubernetes Documentation](https://kubernetes.io/docs/)
- [Helm Documentation](https://helm.sh/docs/)

### Tutorials
- [Docker Compose Tutorial](https://docs.docker.com/compose/gettingstarted/)
- [Podman Tutorial](https://docs.podman.io/en/latest/Tutorials.html)
- [Kubernetes Basics](https://kubernetes.io/docs/tutorials/kubernetes-basics/)
- [Helm Quickstart](https://helm.sh/docs/intro/quickstart/)

### Tools
- [Dive](https://github.com/wagoodman/dive) - Docker image analyzer
- [Trivy](https://github.com/aquasecurity/trivy) - Security scanner
- [K9s](https://k9scli.io/) - Kubernetes CLI UI
- [Lens](https://k8slens.dev/) - Kubernetes IDE

---

## 🚨 Common Issues & Solutions

### Issue 1: Container Won't Start

**Docker/Podman**:
```bash
# Check logs
docker logs api-gateway

# Check if port is already in use
sudo netstat -tlnp | grep 8080

# Check container configuration
docker inspect api-gateway
```

**Kubernetes**:
```bash
# Check pod status
kubectl describe pod api-gateway-xxx -n production

# Check events
kubectl get events -n production

# Common issues:
# - ImagePullBackOff: Check image name and registry credentials
# - CrashLoopBackOff: Check logs (kubectl logs)
# - Pending: Check resources and node capacity
```

---

### Issue 2: Service Not Accessible

**Docker/Podman**:
```bash
# Check port mapping
docker ps

# Check network
docker network inspect social-network

# Test from inside container
docker exec -it api-gateway curl localhost:8080/actuator/health
```

**Kubernetes**:
```bash
# Check service
kubectl get svc -n production

# Check endpoints
kubectl get endpoints api-gateway -n production

# Port forward to test
kubectl port-forward svc/api-gateway 8080:8080 -n production
curl localhost:8080/actuator/health
```

---

### Issue 3: High Memory/CPU Usage

**Docker/Podman**:
```bash
# Check resource usage
docker stats

# Set limits in docker-compose.yml
services:
  api-gateway:
    deploy:
      resources:
        limits:
          cpus: '1.0'
          memory: 1G
```

**Kubernetes**:
```bash
# Check resource usage
kubectl top pods -n production
kubectl top nodes

# View resource limits
kubectl describe pod api-gateway-xxx -n production

# Set limits in deployment
resources:
  requests:
    memory: "512Mi"
    cpu: "250m"
  limits:
    memory: "1Gi"
    cpu: "500m"
```

---

## ✅ Next Steps

### For Development (Now)
1. Start using Docker Compose for daily development
2. Familiarize with Docker commands
3. Review and optimize Dockerfiles

### For Production (Q1 2026)
1. Set up Podman on staging server
2. Test existing docker-compose.yml with podman-compose
3. Configure rootless containers
4. Set up systemd services

### For Scale (Q2-Q3 2026)
1. Learn Kubernetes basics (free courses)
2. Set up local K8s with Minikube
3. Convert manifests and create Helm charts
4. Deploy to cloud (GKE, EKS, or AKS)

---

## 📞 Getting Help

- **Docker Issues**: [Docker Forums](https://forums.docker.com/)
- **Podman Issues**: [Podman GitHub](https://github.com/containers/podman/issues)
- **Kubernetes Issues**: [Kubernetes Slack](https://slack.k8s.io/)
- **Project Issues**: Create an issue in the repository

---

**Last Updated**: November 2025  
**Quick Reference Version**: 1.0

---

