# 🐳 Container Orchestration Roadmap

## 📋 Overview

This document outlines the complete container orchestration strategy for the social media backend platform, covering three phases:

1. **Phase 1**: Docker for Development (Current/Enhanced)
2. **Phase 2**: Podman for Production
3. **Phase 3**: Kubernetes for Scale

---

## 🎯 Strategy Summary

| Phase | Technology | Environment | Timeline | Status |
|-------|-----------|-------------|----------|---------|
| **Phase 1** | Docker Compose | Development & Local Testing | Q4 2025 | ✅ Current |
| **Phase 2** | Podman | Production Deployment | Q1 2026 | 🟡 Planned |
| **Phase 3** | Kubernetes | Cloud-Native Scale | Q2-Q3 2026 | 🟡 Planned |

### Why This Approach?

- **Docker** → Best developer experience, industry standard tooling
- **Podman** → Rootless containers, better security, drop-in Docker replacement
- **Kubernetes** → Production-grade orchestration, auto-scaling, high availability

---

## 📦 Phase 1: Docker for Development (Enhanced)

### Current Status
✅ **Complete** - All services containerized with Docker Compose

### Services Containerized
- ✅ Eureka Server (Service Discovery)
- ✅ API Gateway
- ✅ Auth Service
- ✅ User Service
- ✅ Media Service
- ✅ Feed Service
- ✅ ML Model (Python)
- ✅ Content Generator Testing
- ✅ Content Viewer Testing

### Database Services
- ✅ PostgreSQL (auth-db, media-db, user-db)
- ✅ Redis (caching)
- ✅ MinIO (object storage)

### Enhancements Needed

#### 1.1 Multi-Stage Builds Optimization
**Priority**: HIGH  
**Status**: 🟡 To Be Implemented

**Benefits**:
- Smaller final images (50-70% reduction)
- Faster build and pull times
- Better layer caching
- Separate build and runtime dependencies

**Implementation Example**:
```dockerfile
# Build stage
FROM maven:3.9-eclipse-temurin-17-alpine AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
RUN addgroup -g 1000 appuser && \
    adduser -D -u 1000 -G appuser appuser && \
    chown -R appuser:appuser /app
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Files to Update**:
- `eureka-server/Dockerfile`
- `api-gateway/Dockerfile`
- `auth-service/Dockerfile`
- `user-service/Dockerfile`
- `media-service/Dockerfile`
- `feed-service/Dockerfile`
- `content-generator-testing/Dockerfile`
- `content-viewer-testing/Dockerfile`

---

#### 1.2 Development vs Production Profiles
**Priority**: HIGH  
**Status**: 🟡 To Be Implemented

**Strategy**:
- `docker-compose.dev.yml` → Development (hot reload, debug ports)
- `docker-compose.prod.yml` → Production-like testing
- `docker-compose.override.yml` → Local overrides

**Development Features**:
```yaml
# docker-compose.dev.yml
services:
  api-gateway:
    build:
      context: ./api-gateway
      dockerfile: Dockerfile.dev
    volumes:
      - ./api-gateway/src:/app/src  # Hot reload
    ports:
      - "5005:5005"  # Debug port
    environment:
      - SPRING_DEVTOOLS_ENABLED=true
      - JAVA_TOOL_OPTIONS=-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005
```

---

#### 1.3 Docker Build Optimization
**Priority**: MEDIUM  
**Status**: 🟡 To Be Implemented

**Optimizations**:
1. **BuildKit** - Parallel builds, better caching
2. **Layer Caching** - Order dependencies before source code
3. **Build Cache Mounts** - Speed up Maven/npm downloads
4. **.dockerignore** - Exclude unnecessary files

**Example .dockerignore**:
```
target/
*.log
*.md
.git
.github
.idea
*.iml
node_modules/
```

**BuildKit Example**:
```dockerfile
# syntax=docker/dockerfile:1.4
FROM maven:3.9-eclipse-temurin-17-alpine AS builder
WORKDIR /app
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 \
    mvn dependency:go-offline
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn clean package -DskipTests
```

---

#### 1.4 Health Checks & Dependencies
**Priority**: HIGH  
**Status**: 🟢 Partially Implemented

**Current State**: Basic health checks exist  
**Enhancement Needed**: More sophisticated checks

**Improved Health Checks**:
```yaml
services:
  api-gateway:
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 5
      start_period: 60s
    depends_on:
      eureka-server:
        condition: service_healthy
      auth-service:
        condition: service_healthy
```

---

#### 1.5 Development Tools Integration
**Priority**: MEDIUM  
**Status**: 🟡 To Be Implemented

**Tools to Add**:
1. **Mailhog** - Email testing
2. **Adminer** - Database GUI
3. **Redis Commander** - Redis GUI
4. **Portainer** - Docker GUI management

```yaml
# docker-compose.dev-tools.yml
services:
  mailhog:
    image: mailhog/mailhog:latest
    ports:
      - "1025:1025"  # SMTP
      - "8025:8025"  # Web UI
  
  adminer:
    image: adminer:latest
    ports:
      - "8081:8080"
    environment:
      - ADMINER_DEFAULT_SERVER=postgres
  
  redis-commander:
    image: rediscommander/redis-commander:latest
    ports:
      - "8082:8081"
    environment:
      - REDIS_HOSTS=local:redis:6379
```

---

#### 1.6 Docker Compose Extensions
**Priority**: LOW  
**Status**: 🟡 To Be Implemented

**Features**:
- Common configuration with anchors
- Environment-specific overrides
- Secrets management (Docker secrets)

**Example with Anchors**:
```yaml
x-common-java-service: &common-java-service
  networks:
    - social-network
  restart: unless-stopped
  environment: &common-env
    EUREKA_CLIENT_SERVICEURL_DEFAULTZONE: http://eureka-server:8761/eureka/
  healthcheck: &common-healthcheck
    interval: 30s
    timeout: 10s
    retries: 5

services:
  api-gateway:
    <<: *common-java-service
    build: ./api-gateway
    # ... specific config
```

---

## 🦭 Phase 2: Podman for Production

### Why Podman?

| Feature | Docker | Podman |
|---------|--------|--------|
| **Architecture** | Daemon-based (root) | Daemonless (rootless) |
| **Security** | Runs as root | Runs as regular user |
| **Systemd** | Limited support | Native integration |
| **Docker Compatible** | N/A | Drop-in replacement |
| **Kubernetes YAML** | No | Can generate K8s YAML |
| **OCI Compliant** | Yes | Yes |

**Key Benefits**:
- ✅ **Rootless containers** - Better security posture
- ✅ **No daemon** - Lower attack surface
- ✅ **Systemd integration** - Easy service management
- ✅ **Docker compatibility** - Same CLI commands
- ✅ **Red Hat backing** - Enterprise support

---

### 2.1 Podman Migration Strategy
**Priority**: HIGH  
**Timeline**: Q1 2026

#### Phase 2.1.1: Compatibility Testing (2 weeks)
**Tasks**:
1. Install Podman on staging environment
2. Test `docker-compose.yml` with `podman-compose`
3. Identify compatibility issues
4. Document differences and workarounds

**Commands**:
```bash
# Install Podman (RHEL/CentOS/Fedora)
sudo dnf install podman podman-compose podman-docker

# Install Podman (Ubuntu/Debian)
sudo apt install podman podman-compose

# Alias for Docker compatibility
alias docker=podman
alias docker-compose=podman-compose

# Test existing docker-compose.yml
podman-compose up -d

# Verify services
podman ps
podman-compose ps
```

---

#### Phase 2.1.2: Rootless Configuration (1 week)
**Tasks**:
1. Configure user namespaces
2. Set up subuid/subgid ranges
3. Configure storage for rootless
4. Test all services in rootless mode

**Configuration**:
```bash
# Configure subuid/subgid
sudo usermod --add-subuids 100000-165535 --add-subgids 100000-165535 $USER

# Configure storage
mkdir -p ~/.config/containers
cat > ~/.config/containers/storage.conf << EOF
[storage]
driver = "overlay"
runroot = "/run/user/1000/containers"
graphroot = "/home/$USER/.local/share/containers/storage"
EOF

# Test rootless podman
podman run --rm -it alpine echo "Rootless container works!"
```

---

#### Phase 2.1.3: Systemd Integration (1 week)
**Tasks**:
1. Generate systemd unit files
2. Configure auto-start on boot
3. Set up logging with journald
4. Configure restart policies

**Generate Systemd Units**:
```bash
# Generate systemd unit for a pod
podman generate systemd --new --name social-backend-pod > ~/.config/systemd/user/social-backend.service

# Enable and start service
systemctl --user enable social-backend.service
systemctl --user start social-backend.service

# View logs
journalctl --user -u social-backend.service -f
```

**Example Systemd Unit**:
```ini
# ~/.config/systemd/user/eureka-server.service
[Unit]
Description=Eureka Server Container
After=network.target

[Service]
Type=simple
ExecStartPre=-/usr/bin/podman rm -f eureka-server
ExecStart=/usr/bin/podman run \
    --name eureka-server \
    --network social-network \
    -p 8761:8761 \
    -e SPRING_PROFILES_ACTIVE=production \
    eureka-server:latest
ExecStop=/usr/bin/podman stop eureka-server
Restart=always
RestartSec=10

[Install]
WantedBy=default.target
```

---

#### Phase 2.1.4: Podman Compose Migration (2 weeks)
**Tasks**:
1. Create `podman-compose.yml` (if needed)
2. Test service dependencies
3. Validate health checks
4. Document Podman-specific configurations

**Key Differences to Handle**:
```yaml
# Podman-specific configurations
services:
  postgres:
    # Podman uses different volume syntax for rootless
    volumes:
      - postgres-data:/var/lib/postgresql/data:Z  # :Z for SELinux
    
    # Podman rootless can't bind to ports < 1024 without sysctl
    ports:
      - "5432:5432"  # May need: sysctl net.ipv4.ip_unprivileged_port_start=80
```

---

### 2.2 Podman Production Deployment
**Priority**: HIGH  
**Timeline**: Q1 2026

#### 2.2.1 Server Setup Checklist

**Prerequisites**:
- [ ] Linux server (RHEL 8+, Ubuntu 22.04+, or Fedora 35+)
- [ ] Podman 4.0+ installed
- [ ] Firewall configured
- [ ] SELinux policies (if applicable)
- [ ] User accounts for rootless operation

**Installation Script**:
```bash
#!/bin/bash
# install-podman-production.sh

set -e

echo "🦭 Installing Podman for Production..."

# Install Podman (adjust for your distribution)
if [ -f /etc/redhat-release ]; then
    sudo dnf install -y podman podman-compose podman-plugins
elif [ -f /etc/debian_version ]; then
    sudo apt update
    sudo apt install -y podman podman-compose podman-plugins
else
    echo "Unsupported distribution"
    exit 1
fi

# Configure rootless
sudo usermod --add-subuids 100000-165535 --add-subgids 100000-165535 $USER

# Create directories
mkdir -p ~/.config/containers
mkdir -p ~/.local/share/containers

# Configure storage
cat > ~/.config/containers/storage.conf << 'EOF'
[storage]
driver = "overlay"
runroot = "/run/user/$(id -u)/containers"
graphroot = "$HOME/.local/share/containers/storage"

[storage.options]
pull_options = {enable_partial_images = "true", use_hard_links = "true"}
EOF

# Configure registries
cat > ~/.config/containers/registries.conf << 'EOF'
[registries.search]
registries = ['docker.io', 'quay.io', 'ghcr.io']
EOF

# Enable lingering (for systemd services to run without login)
loginctl enable-linger $USER

echo "✅ Podman production setup complete!"
echo "🔄 Please log out and back in for changes to take effect."
```

---

#### 2.2.2 Production Deployment Scripts

**Build and Deploy Script**:
```bash
#!/bin/bash
# deploy-podman-production.sh

set -e

PROJECT_ROOT="/home/appuser/social-backend"
REGISTRY="your-registry.com"
VERSION=$(git describe --tags --always)

echo "🚀 Deploying Social Backend with Podman"
echo "Version: $VERSION"

# Build all services
services=("eureka-server" "api-gateway" "auth-service" "user-service" "media-service" "feed-service")

for service in "${services[@]}"; do
    echo "Building $service..."
    cd "$PROJECT_ROOT/$service"
    podman build -t $REGISTRY/$service:$VERSION -t $REGISTRY/$service:latest .
done

# Push to registry (if using)
if [ ! -z "$REGISTRY" ]; then
    for service in "${services[@]}"; do
        echo "Pushing $service..."
        podman push $REGISTRY/$service:$VERSION
        podman push $REGISTRY/$service:latest
    done
fi

# Deploy with podman-compose
cd "$PROJECT_ROOT"
podman-compose -f podman-compose.production.yml down
podman-compose -f podman-compose.production.yml up -d

echo "✅ Deployment complete!"
echo "📊 Check status: podman-compose ps"
```

---

#### 2.2.3 Production Configuration

**podman-compose.production.yml**:
```yaml
version: '3.8'

services:
  eureka-server:
    image: your-registry.com/eureka-server:latest
    container_name: eureka-server
    restart: always
    ports:
      - "8761:8761"
    environment:
      - SPRING_PROFILES_ACTIVE=production
      - JAVA_OPTS=-Xmx512m -Xms256m
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8761/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 5
    networks:
      - social-network
    logging:
      driver: journald
      options:
        tag: "eureka-server"

  api-gateway:
    image: your-registry.com/api-gateway:latest
    container_name: api-gateway
    restart: always
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=production
      - EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka/
      - JAVA_OPTS=-Xmx1g -Xms512m
    depends_on:
      eureka-server:
        condition: service_healthy
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 5
    networks:
      - social-network
    logging:
      driver: journald
      options:
        tag: "api-gateway"

  # ... other services

  postgres:
    image: postgres:15-alpine
    container_name: postgres
    restart: always
    environment:
      - POSTGRES_USER=${POSTGRES_USER}
      - POSTGRES_PASSWORD=${POSTGRES_PASSWORD}
    volumes:
      - postgres-data:/var/lib/postgresql/data:Z
    ports:
      - "5432:5432"
    healthcheck:
      test: ["CMD", "pg_isready", "-U", "postgres"]
      interval: 10s
      timeout: 5s
      retries: 5
    networks:
      - social-network
    logging:
      driver: journald

  redis:
    image: redis:7-alpine
    container_name: redis
    restart: always
    command: redis-server --requirepass ${REDIS_PASSWORD}
    volumes:
      - redis-data:/data:Z
    ports:
      - "6379:6379"
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5
    networks:
      - social-network

volumes:
  postgres-data:
  redis-data:

networks:
  social-network:
    driver: bridge
```

---

#### 2.2.4 Monitoring & Logging

**Podman with Prometheus**:
```bash
# Enable Podman metrics endpoint
mkdir -p ~/.config/systemd/user/podman.service.d/
cat > ~/.config/systemd/user/podman.service.d/metrics.conf << 'EOF'
[Service]
Environment="PODMAN_METRICS=true"
Environment="PODMAN_METRICS_ADDRESS=0.0.0.0:9090"
EOF

systemctl --user daemon-reload
systemctl --user restart podman.socket
```

**Logging with Journald**:
```bash
# View logs for a container
journalctl CONTAINER_NAME=api-gateway -f

# View logs for all containers
journalctl -u "container-*" -f

# Export logs
journalctl --since "2026-01-01" --until "2026-01-31" > logs.txt
```

---

### 2.3 Podman Security Best Practices
**Priority**: HIGH

#### Security Checklist
- [x] Run containers rootless
- [ ] Use SELinux labels (:Z, :z)
- [ ] Limit capabilities (--cap-drop=ALL)
- [ ] Use read-only root filesystem (--read-only)
- [ ] Set resource limits (--memory, --cpus)
- [ ] Use secrets for sensitive data
- [ ] Regular image scanning (Trivy)
- [ ] Non-root user in Dockerfiles

**Example Secure Dockerfile**:
```dockerfile
FROM eclipse-temurin:17-jre-alpine

# Create non-root user
RUN addgroup -g 1000 appuser && \
    adduser -D -u 1000 -G appuser appuser

WORKDIR /app
COPY --chown=appuser:appuser target/*.jar app.jar

# Switch to non-root user
USER appuser

# Read-only filesystem (write to /tmp)
VOLUME /tmp

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Podman Security Options**:
```bash
podman run \
    --read-only \
    --cap-drop=ALL \
    --security-opt=no-new-privileges \
    --memory=1g \
    --cpus=1.0 \
    --tmpfs /tmp:rw,noexec,nosuid,size=100m \
    your-image:latest
```

---

## ☸️ Phase 3: Kubernetes for Scale

### Why Kubernetes?

**Benefits**:
- ✅ **Auto-scaling** - Scale based on metrics
- ✅ **Self-healing** - Automatic restarts, replacements
- ✅ **Load balancing** - Built-in service discovery
- ✅ **Rolling updates** - Zero-downtime deployments
- ✅ **Multi-cloud** - Cloud provider agnostic
- ✅ **Declarative config** - Infrastructure as code
- ✅ **Ecosystem** - Huge ecosystem of tools

**When to Use Kubernetes**:
- 🚀 Traffic exceeds single server capacity
- 🌍 Need multi-region deployment
- 📈 Require advanced auto-scaling
- 🔄 Complex deployment strategies (blue-green, canary)
- 🏢 Enterprise production requirements

---

### 3.1 Kubernetes Migration Strategy
**Priority**: MEDIUM  
**Timeline**: Q2-Q3 2026

#### Phase 3.1.1: Local Kubernetes Development (2 weeks)
**Tasks**:
1. Set up Minikube or Kind
2. Convert docker-compose to K8s manifests
3. Test locally
4. Create Helm charts

**Tools**:
- **Minikube** - Local Kubernetes cluster
- **Kind** - Kubernetes in Docker
- **k3d** - Lightweight K8s with k3s
- **Kompose** - Convert docker-compose to K8s

**Setup Minikube**:
```bash
# Install Minikube
curl -LO https://storage.googleapis.com/minikube/releases/latest/minikube-linux-amd64
sudo install minikube-linux-amd64 /usr/local/bin/minikube

# Start Minikube
minikube start --cpus=4 --memory=8192 --driver=docker

# Enable addons
minikube addons enable ingress
minikube addons enable metrics-server
minikube addons enable dashboard

# View dashboard
minikube dashboard
```

**Convert docker-compose to K8s**:
```bash
# Install Kompose
curl -L https://github.com/kubernetes/kompose/releases/download/v1.31.2/kompose-linux-amd64 -o kompose
chmod +x kompose
sudo mv kompose /usr/local/bin/

# Convert docker-compose.yml
kompose convert -f docker-compose.yml -o k8s/

# Review generated manifests
ls k8s/
```

---

#### Phase 3.1.2: Create Kubernetes Manifests (3 weeks)

**Directory Structure**:
```
k8s/
├── base/
│   ├── namespace.yaml
│   ├── configmap.yaml
│   ├── secrets.yaml
│   └── services/
│       ├── eureka-server/
│       │   ├── deployment.yaml
│       │   ├── service.yaml
│       │   └── configmap.yaml
│       ├── api-gateway/
│       ├── auth-service/
│       └── ...
├── overlays/
│   ├── development/
│   │   └── kustomization.yaml
│   ├── staging/
│   │   └── kustomization.yaml
│   └── production/
│       └── kustomization.yaml
└── helm/
    └── social-backend/
        ├── Chart.yaml
        ├── values.yaml
        ├── values-dev.yaml
        ├── values-prod.yaml
        └── templates/
```

**Example: Eureka Server Deployment**:
```yaml
# k8s/base/services/eureka-server/deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: eureka-server
  labels:
    app: eureka-server
    tier: infrastructure
spec:
  replicas: 2
  selector:
    matchLabels:
      app: eureka-server
  template:
    metadata:
      labels:
        app: eureka-server
    spec:
      containers:
      - name: eureka-server
        image: your-registry.com/eureka-server:latest
        imagePullPolicy: Always
        ports:
        - containerPort: 8761
          name: http
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "kubernetes"
        - name: EUREKA_INSTANCE_HOSTNAME
          valueFrom:
            fieldRef:
              fieldPath: metadata.name
        - name: JAVA_OPTS
          value: "-Xmx512m -Xms256m"
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /actuator/health/liveness
            port: 8761
          initialDelaySeconds: 90
          periodSeconds: 10
          timeoutSeconds: 5
          failureThreshold: 3
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8761
          initialDelaySeconds: 60
          periodSeconds: 5
          timeoutSeconds: 3
          failureThreshold: 3
---
apiVersion: v1
kind: Service
metadata:
  name: eureka-server
  labels:
    app: eureka-server
spec:
  type: ClusterIP
  ports:
  - port: 8761
    targetPort: 8761
    name: http
  selector:
    app: eureka-server
```

**Example: API Gateway with Ingress**:
```yaml
# k8s/base/services/api-gateway/ingress.yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: api-gateway-ingress
  annotations:
    nginx.ingress.kubernetes.io/rewrite-target: /
    cert-manager.io/cluster-issuer: "letsencrypt-prod"
spec:
  ingressClassName: nginx
  tls:
  - hosts:
    - api.yourdomain.com
    secretName: api-gateway-tls
  rules:
  - host: api.yourdomain.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: api-gateway
            port:
              number: 8080
```

**Example: StatefulSet for PostgreSQL**:
```yaml
# k8s/base/databases/postgres-statefulset.yaml
apiVersion: apps/v1
kind: StatefulSet
metadata:
  name: postgres
spec:
  serviceName: postgres
  replicas: 1
  selector:
    matchLabels:
      app: postgres
  template:
    metadata:
      labels:
        app: postgres
    spec:
      containers:
      - name: postgres
        image: postgres:15-alpine
        ports:
        - containerPort: 5432
          name: postgres
        env:
        - name: POSTGRES_PASSWORD
          valueFrom:
            secretKeyRef:
              name: postgres-secret
              key: password
        - name: PGDATA
          value: /var/lib/postgresql/data/pgdata
        volumeMounts:
        - name: postgres-storage
          mountPath: /var/lib/postgresql/data
        resources:
          requests:
            memory: "1Gi"
            cpu: "500m"
          limits:
            memory: "2Gi"
            cpu: "1000m"
  volumeClaimTemplates:
  - metadata:
      name: postgres-storage
    spec:
      accessModes: ["ReadWriteOnce"]
      storageClassName: "standard"
      resources:
        requests:
          storage: 20Gi
```

---

#### Phase 3.1.3: Create Helm Charts (2 weeks)

**Helm Chart Structure**:
```bash
helm create social-backend
```

**Chart.yaml**:
```yaml
apiVersion: v2
name: social-backend
description: A Helm chart for Social Media Backend Platform
type: application
version: 1.0.0
appVersion: "1.0.0"

dependencies:
  - name: postgresql
    version: "12.x.x"
    repository: "https://charts.bitnami.com/bitnami"
    condition: postgresql.enabled
  
  - name: redis
    version: "17.x.x"
    repository: "https://charts.bitnami.com/bitnami"
    condition: redis.enabled
```

**values.yaml**:
```yaml
# Global values
global:
  registry: your-registry.com
  imagePullSecrets: []
  storageClass: "standard"

# Eureka Server
eurekaServer:
  enabled: true
  replicaCount: 2
  image:
    repository: eureka-server
    tag: "latest"
    pullPolicy: Always
  service:
    type: ClusterIP
    port: 8761
  resources:
    requests:
      memory: "512Mi"
      cpu: "250m"
    limits:
      memory: "1Gi"
      cpu: "500m"
  autoscaling:
    enabled: false

# API Gateway
apiGateway:
  enabled: true
  replicaCount: 3
  image:
    repository: api-gateway
    tag: "latest"
    pullPolicy: Always
  service:
    type: ClusterIP
    port: 8080
  ingress:
    enabled: true
    className: "nginx"
    annotations:
      cert-manager.io/cluster-issuer: "letsencrypt-prod"
    hosts:
      - host: api.yourdomain.com
        paths:
          - path: /
            pathType: Prefix
    tls:
      - secretName: api-gateway-tls
        hosts:
          - api.yourdomain.com
  resources:
    requests:
      memory: "1Gi"
      cpu: "500m"
    limits:
      memory: "2Gi"
      cpu: "1000m"
  autoscaling:
    enabled: true
    minReplicas: 3
    maxReplicas: 10
    targetCPUUtilizationPercentage: 70
    targetMemoryUtilizationPercentage: 80

# Auth Service
authService:
  enabled: true
  replicaCount: 2
  # ... similar structure

# PostgreSQL (using Bitnami chart)
postgresql:
  enabled: true
  auth:
    username: postgres
    password: ""  # Set via --set or secrets
    database: social_media
  primary:
    persistence:
      enabled: true
      size: 20Gi
      storageClass: "standard"
  resources:
    requests:
      memory: "1Gi"
      cpu: "500m"
    limits:
      memory: "2Gi"
      cpu: "1000m"

# Redis (using Bitnami chart)
redis:
  enabled: true
  auth:
    enabled: true
    password: ""  # Set via --set or secrets
  master:
    persistence:
      enabled: true
      size: 10Gi
  replica:
    replicaCount: 2
    persistence:
      enabled: true
      size: 10Gi
```

**values-production.yaml**:
```yaml
# Production-specific values
global:
  registry: your-registry.com

apiGateway:
  replicaCount: 5
  resources:
    requests:
      memory: "2Gi"
      cpu: "1000m"
    limits:
      memory: "4Gi"
      cpu: "2000m"
  autoscaling:
    minReplicas: 5
    maxReplicas: 20

authService:
  replicaCount: 3
  resources:
    requests:
      memory: "1Gi"
      cpu: "500m"
    limits:
      memory: "2Gi"
      cpu: "1000m"

postgresql:
  primary:
    persistence:
      size: 100Gi
      storageClass: "fast-ssd"
  resources:
    requests:
      memory: "4Gi"
      cpu: "2000m"
    limits:
      memory: "8Gi"
      cpu: "4000m"
```

**Deploy with Helm**:
```bash
# Create namespace
kubectl create namespace social-backend

# Add Bitnami repo for dependencies
helm repo add bitnami https://charts.bitnami.com/bitnami
helm repo update

# Install (development)
helm install social-backend ./helm/social-backend \
  --namespace social-backend \
  --values ./helm/social-backend/values-dev.yaml \
  --set postgresql.auth.password=devpassword \
  --set redis.auth.password=devpassword

# Install (production)
helm install social-backend ./helm/social-backend \
  --namespace social-backend \
  --values ./helm/social-backend/values-prod.yaml \
  --set postgresql.auth.password=$POSTGRES_PASSWORD \
  --set redis.auth.password=$REDIS_PASSWORD

# Upgrade
helm upgrade social-backend ./helm/social-backend \
  --namespace social-backend \
  --values ./helm/social-backend/values-prod.yaml

# Rollback
helm rollback social-backend 1 --namespace social-backend
```

---

#### Phase 3.1.4: CI/CD Pipeline for Kubernetes (2 weeks)

**GitHub Actions Workflow**:
```yaml
# .github/workflows/deploy-k8s.yml
name: Build and Deploy to Kubernetes

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

env:
  REGISTRY: ghcr.io
  IMAGE_PREFIX: ${{ github.repository_owner }}

jobs:
  build-and-push:
    runs-on: ubuntu-latest
    strategy:
      matrix:
        service:
          - eureka-server
          - api-gateway
          - auth-service
          - user-service
          - media-service
          - feed-service
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up Docker Buildx
        uses: docker/setup-buildx-action@v3

      - name: Log in to Container Registry
        uses: docker/login-action@v3
        with:
          registry: ${{ env.REGISTRY }}
          username: ${{ github.actor }}
          password: ${{ secrets.GITHUB_TOKEN }}

      - name: Extract metadata
        id: meta
        uses: docker/metadata-action@v5
        with:
          images: ${{ env.REGISTRY }}/${{ env.IMAGE_PREFIX }}/${{ matrix.service }}
          tags: |
            type=ref,event=branch
            type=ref,event=pr
            type=semver,pattern={{version}}
            type=semver,pattern={{major}}.{{minor}}
            type=sha

      - name: Build and push
        uses: docker/build-push-action@v5
        with:
          context: ./${{ matrix.service }}
          push: true
          tags: ${{ steps.meta.outputs.tags }}
          labels: ${{ steps.meta.outputs.labels }}
          cache-from: type=gha
          cache-to: type=gha,mode=max

  deploy-staging:
    needs: build-and-push
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/develop'
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up kubectl
        uses: azure/setup-kubectl@v3

      - name: Configure kubectl
        run: |
          mkdir -p ~/.kube
          echo "${{ secrets.KUBE_CONFIG_STAGING }}" | base64 -d > ~/.kube/config

      - name: Deploy with Helm
        run: |
          helm upgrade --install social-backend ./helm/social-backend \
            --namespace staging \
            --create-namespace \
            --values ./helm/social-backend/values-staging.yaml \
            --set global.registry=${{ env.REGISTRY }}/${{ env.IMAGE_PREFIX }} \
            --set global.imageTag=${{ github.sha }} \
            --wait --timeout 10m

  deploy-production:
    needs: build-and-push
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/main'
    environment:
      name: production
      url: https://api.yourdomain.com
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up kubectl
        uses: azure/setup-kubectl@v3

      - name: Configure kubectl
        run: |
          mkdir -p ~/.kube
          echo "${{ secrets.KUBE_CONFIG_PRODUCTION }}" | base64 -d > ~/.kube/config

      - name: Deploy with Helm
        run: |
          helm upgrade --install social-backend ./helm/social-backend \
            --namespace production \
            --create-namespace \
            --values ./helm/social-backend/values-prod.yaml \
            --set global.registry=${{ env.REGISTRY }}/${{ env.IMAGE_PREFIX }} \
            --set global.imageTag=${{ github.sha }} \
            --set postgresql.auth.password=${{ secrets.POSTGRES_PASSWORD }} \
            --set redis.auth.password=${{ secrets.REDIS_PASSWORD }} \
            --wait --timeout 15m

      - name: Verify deployment
        run: |
          kubectl rollout status deployment/api-gateway -n production
          kubectl rollout status deployment/auth-service -n production
```

---

### 3.2 Kubernetes Production Setup
**Priority**: HIGH  
**Timeline**: Q3 2026

#### 3.2.1 Cloud Provider Options

| Provider | Managed K8s | Pros | Cons |
|----------|-------------|------|------|
| **AWS** | EKS | Deep integration, mature | More expensive |
| **Google Cloud** | GKE | Best K8s experience, autopilot | Vendor lock-in |
| **Azure** | AKS | Good Windows support | Complex networking |
| **DigitalOcean** | DOKS | Simple, affordable | Limited features |
| **Linode** | LKE | Very affordable | Smaller ecosystem |

**Recommendation**: Start with **GKE** (best K8s) or **DigitalOcean DOKS** (cost-effective)

---

#### 3.2.2 Cluster Setup (GKE Example)

```bash
# Create GKE cluster
gcloud container clusters create social-backend-prod \
  --region us-central1 \
  --node-locations us-central1-a,us-central1-b,us-central1-c \
  --num-nodes 2 \
  --machine-type n2-standard-4 \
  --disk-type pd-ssd \
  --disk-size 100 \
  --enable-autoscaling \
  --min-nodes 2 \
  --max-nodes 10 \
  --enable-autorepair \
  --enable-autoupgrade \
  --enable-ip-alias \
  --network "default" \
  --subnetwork "default" \
  --enable-stackdriver-kubernetes \
  --addons HorizontalPodAutoscaling,HttpLoadBalancing,GcePersistentDiskCsiDriver

# Get credentials
gcloud container clusters get-credentials social-backend-prod --region us-central1

# Verify cluster
kubectl cluster-info
kubectl get nodes
```

---

#### 3.2.3 Essential Kubernetes Add-ons

**Install via Helm**:
```bash
# Nginx Ingress Controller
helm install ingress-nginx ingress-nginx/ingress-nginx \
  --namespace ingress-nginx \
  --create-namespace \
  --set controller.service.type=LoadBalancer

# Cert-Manager (for Let's Encrypt SSL)
helm install cert-manager jetstack/cert-manager \
  --namespace cert-manager \
  --create-namespace \
  --set installCRDs=true

# Prometheus + Grafana (monitoring)
helm install prometheus prometheus-community/kube-prometheus-stack \
  --namespace monitoring \
  --create-namespace

# External Secrets Operator (for secrets management)
helm install external-secrets external-secrets/external-secrets \
  --namespace external-secrets \
  --create-namespace

# Metrics Server (for HPA)
kubectl apply -f https://github.com/kubernetes-sigs/metrics-server/releases/latest/download/components.yaml
```

---

#### 3.2.4 Auto-scaling Configuration

**Horizontal Pod Autoscaler (HPA)**:
```yaml
# k8s/base/services/api-gateway/hpa.yaml
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: api-gateway-hpa
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: api-gateway
  minReplicas: 3
  maxReplicas: 20
  metrics:
  - type: Resource
    resource:
      name: cpu
      target:
        type: Utilization
        averageUtilization: 70
  - type: Resource
    resource:
      name: memory
      target:
        type: Utilization
        averageUtilization: 80
  behavior:
    scaleDown:
      stabilizationWindowSeconds: 300
      policies:
      - type: Percent
        value: 50
        periodSeconds: 60
    scaleUp:
      stabilizationWindowSeconds: 0
      policies:
      - type: Percent
        value: 100
        periodSeconds: 30
      - type: Pods
        value: 4
        periodSeconds: 30
      selectPolicy: Max
```

**Vertical Pod Autoscaler (VPA)**:
```yaml
# k8s/base/services/auth-service/vpa.yaml
apiVersion: autoscaling.k8s.io/v1
kind: VerticalPodAutoscaler
metadata:
  name: auth-service-vpa
spec:
  targetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: auth-service
  updatePolicy:
    updateMode: "Auto"
  resourcePolicy:
    containerPolicies:
    - containerName: auth-service
      minAllowed:
        cpu: 100m
        memory: 256Mi
      maxAllowed:
        cpu: 2000m
        memory: 4Gi
```

**Cluster Autoscaler (Node Auto-scaling)**:
```yaml
# Configured at cloud provider level (GKE example)
# --enable-autoscaling --min-nodes 2 --max-nodes 10
```

---

### 3.3 Advanced Kubernetes Features
**Priority**: MEDIUM  
**Timeline**: Q4 2026

#### 3.3.1 Service Mesh (Istio)

**Benefits**:
- Traffic management (canary, A/B testing)
- mTLS between services
- Observability (distributed tracing)
- Circuit breaking & retries
- Rate limiting

**Install Istio**:
```bash
# Download Istio
curl -L https://istio.io/downloadIstio | sh -
cd istio-*
export PATH=$PWD/bin:$PATH

# Install Istio
istioctl install --set profile=production -y

# Enable sidecar injection
kubectl label namespace social-backend istio-injection=enabled

# Install addons
kubectl apply -f samples/addons/prometheus.yaml
kubectl apply -f samples/addons/grafana.yaml
kubectl apply -f samples/addons/kiali.yaml
kubectl apply -f samples/addons/jaeger.yaml
```

**Istio Gateway**:
```yaml
# k8s/istio/gateway.yaml
apiVersion: networking.istio.io/v1beta1
kind: Gateway
metadata:
  name: social-backend-gateway
spec:
  selector:
    istio: ingressgateway
  servers:
  - port:
      number: 443
      name: https
      protocol: HTTPS
    tls:
      mode: SIMPLE
      credentialName: api-gateway-tls
    hosts:
    - api.yourdomain.com
---
apiVersion: networking.istio.io/v1beta1
kind: VirtualService
metadata:
  name: api-gateway
spec:
  hosts:
  - api.yourdomain.com
  gateways:
  - social-backend-gateway
  http:
  - match:
    - uri:
        prefix: /
    route:
    - destination:
        host: api-gateway
        port:
          number: 8080
```

**Canary Deployment**:
```yaml
# k8s/istio/canary-deployment.yaml
apiVersion: networking.istio.io/v1beta1
kind: VirtualService
metadata:
  name: auth-service
spec:
  hosts:
  - auth-service
  http:
  - match:
    - headers:
        canary:
          exact: "true"
    route:
    - destination:
        host: auth-service
        subset: v2
  - route:
    - destination:
        host: auth-service
        subset: v1
      weight: 90
    - destination:
        host: auth-service
        subset: v2
      weight: 10
---
apiVersion: networking.istio.io/v1beta1
kind: DestinationRule
metadata:
  name: auth-service
spec:
  host: auth-service
  subsets:
  - name: v1
    labels:
      version: v1
  - name: v2
    labels:
      version: v2
```

---

#### 3.3.2 GitOps with ArgoCD

**Benefits**:
- Declarative deployments
- Git as single source of truth
- Automated sync
- Rollback capability
- Multi-cluster support

**Install ArgoCD**:
```bash
# Install ArgoCD
kubectl create namespace argocd
kubectl apply -n argocd -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml

# Expose ArgoCD server
kubectl patch svc argocd-server -n argocd -p '{"spec": {"type": "LoadBalancer"}}'

# Get admin password
kubectl -n argocd get secret argocd-initial-admin-secret -o jsonpath="{.data.password}" | base64 -d
```

**ArgoCD Application**:
```yaml
# argocd/application.yaml
apiVersion: argoproj.io/v1alpha1
kind: Application
metadata:
  name: social-backend
  namespace: argocd
spec:
  project: default
  source:
    repoURL: https://github.com/your-org/social-backend
    targetRevision: main
    path: k8s/overlays/production
  destination:
    server: https://kubernetes.default.svc
    namespace: social-backend
  syncPolicy:
    automated:
      prune: true
      selfHeal: true
      allowEmpty: false
    syncOptions:
    - CreateNamespace=true
    retry:
      limit: 5
      backoff:
        duration: 5s
        factor: 2
        maxDuration: 3m
```

---

#### 3.3.3 Multi-Region Deployment

**Strategy**:
1. **Active-Active** - Multiple regions serving traffic
2. **Active-Passive** - Primary region + DR region
3. **Global Load Balancer** - Route to nearest region

**Google Cloud Example**:
```bash
# Create clusters in multiple regions
gcloud container clusters create social-backend-us \
  --region us-central1 \
  --num-nodes 2

gcloud container clusters create social-backend-eu \
  --region europe-west1 \
  --num-nodes 2

gcloud container clusters create social-backend-asia \
  --region asia-southeast1 \
  --num-nodes 2

# Configure multi-cluster with Istio or Cilium Cluster Mesh
```

---

## 📊 Comparison Matrix

### Development vs Production

| Aspect | Docker (Dev) | Podman (Prod) | Kubernetes (Scale) |
|--------|-------------|---------------|-------------------|
| **Ease of Use** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐ |
| **Security** | ⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ |
| **Performance** | ⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ |
| **Scalability** | ⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐⭐⭐ |
| **Cost** | Free | Free | $$$ (cloud) |
| **Learning Curve** | Easy | Easy | Steep |
| **Production Ready** | ⚠️ | ✅ | ✅ |

---

## 🗓️ Implementation Timeline

### Q4 2025 (Current)
- ✅ Docker Compose setup complete
- ✅ All services containerized
- ✅ Development workflow established

### Q1 2026
- 🟡 Phase 1 Enhancements (multi-stage builds, profiles)
- 🟡 Podman evaluation and testing
- 🟡 Podman production deployment scripts
- 🟡 Security hardening

### Q2 2026
- 🟡 Local Kubernetes development (Minikube)
- 🟡 K8s manifest creation
- 🟡 Helm charts development
- 🟡 CI/CD pipeline for K8s

### Q3 2026
- 🟡 Cloud K8s cluster setup
- 🟡 Production K8s deployment
- 🟡 Monitoring and observability
- 🟡 Auto-scaling configuration

### Q4 2026
- 🟡 Service mesh (Istio)
- 🟡 GitOps (ArgoCD)
- 🟡 Multi-region deployment
- 🟡 Advanced features

---

## 📚 Learning Resources

### Docker
- [Docker Documentation](https://docs.docker.com/)
- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [Best Practices for Writing Dockerfiles](https://docs.docker.com/develop/develop-images/dockerfile_best-practices/)

### Podman
- [Podman Documentation](https://docs.podman.io/)
- [Podman vs Docker](https://podman.io/whatis.html)
- [Transitioning from Docker to Podman](https://podman.io/getting-started/transition)

### Kubernetes
- [Kubernetes Documentation](https://kubernetes.io/docs/)
- [Kubernetes by Example](https://kubernetesbyexample.com/)
- [Helm Documentation](https://helm.sh/docs/)
- [Kubernetes Patterns](https://www.redhat.com/en/resources/kubernetes-patterns-e-book)

### Advanced Topics
- [Istio Documentation](https://istio.io/latest/docs/)
- [ArgoCD Documentation](https://argo-cd.readthedocs.io/)
- [CNCF Landscape](https://landscape.cncf.io/)

---

## 🎯 Success Metrics

### Phase 1 (Docker Development)
- ✅ All services start with `docker compose up`
- ✅ < 5 minute full stack startup
- ✅ Hot reload working for development
- ✅ Image sizes < 500MB per service

### Phase 2 (Podman Production)
- 🎯 All containers running rootless
- 🎯 Zero privilege escalation vulnerabilities
- 🎯 Systemd integration working
- 🎯 < 30 second service restart

### Phase 3 (Kubernetes Scale)
- 🎯 99.9% uptime SLA
- 🎯 Auto-scaling working (tested under load)
- 🎯 Zero-downtime deployments
- 🎯 < 5 second response time (p99)
- 🎯 Support 10,000+ concurrent users

---

## 🚨 Risks & Mitigation

### Risk 1: Complexity Overhead
**Risk**: Kubernetes is complex and may slow down development  
**Mitigation**: 
- Keep Docker Compose for local development
- Use Kubernetes only for staging/production
- Provide comprehensive documentation

### Risk 2: Cost
**Risk**: Cloud Kubernetes can be expensive  
**Mitigation**:
- Start small (2-3 nodes)
- Use auto-scaling to optimize costs
- Consider DigitalOcean or Linode for cost savings
- Use spot/preemptible instances where possible

### Risk 3: Learning Curve
**Risk**: Team needs to learn new technologies  
**Mitigation**:
- Gradual rollout (Docker → Podman → K8s)
- Training and documentation
- Pair programming and knowledge sharing
- Use managed services (GKE, EKS) to reduce ops burden

### Risk 4: Migration Challenges
**Risk**: Issues migrating from Docker to Podman/K8s  
**Mitigation**:
- Thorough testing in staging
- Blue-green deployment strategy
- Keep rollback plan ready
- Gradual traffic shifting

---

## 📞 Support & References

### Internal Documentation
- [DOCKER_README.md](DOCKER_README.md) - Current Docker setup
- [TODO_ROADMAP.md](TODO_ROADMAP.md) - Overall project roadmap
- [ARCHITECTURE.md](ARCHITECTURE.md) - System architecture

### External Resources
- [12-Factor App](https://12factor.net/)
- [Container Best Practices](https://cloud.google.com/architecture/best-practices-for-building-containers)
- [Kubernetes Best Practices](https://kubernetes.io/docs/concepts/configuration/overview/)

---

## ✅ Quick Reference

### Docker Commands
```bash
# Build and start
docker compose up -d --build

# View logs
docker compose logs -f [service]

# Restart service
docker compose restart [service]

# Stop all
docker compose down

# Clean up
docker system prune -a
```

### Podman Commands
```bash
# Same as Docker
podman-compose up -d

# Rootless info
podman info

# Generate systemd
podman generate systemd --new --name mycontainer

# System service
systemctl --user start container-myapp.service
```

### Kubernetes Commands
```bash
# Apply manifests
kubectl apply -f k8s/

# View resources
kubectl get pods,svc,deploy

# View logs
kubectl logs -f deployment/api-gateway

# Port forward
kubectl port-forward svc/api-gateway 8080:8080

# Scale
kubectl scale deployment api-gateway --replicas=5

# Rollout
kubectl rollout restart deployment/api-gateway
kubectl rollout status deployment/api-gateway
kubectl rollout undo deployment/api-gateway
```

### Helm Commands
```bash
# Install
helm install myapp ./chart

# Upgrade
helm upgrade myapp ./chart

# Rollback
helm rollback myapp 1

# List
helm list

# Uninstall
helm uninstall myapp
```

---

**Last Updated**: November 2025  
**Status**: Living Document - Updated as implementation progresses  
**Owner**: DevOps Team

---

