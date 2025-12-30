```mermaid
%%{init: {'theme': 'base', 'themeVariables': { 'primaryColor': '#4a90d9', 'primaryTextColor': '#fff', 'primaryBorderColor': '#2c5aa0', 'lineColor': '#5c6bc0', 'secondaryColor': '#81c784', 'tertiaryColor': '#ffb74d'}}}%%

flowchart TB
    subgraph TRIGGER["🎯 TRIGGERS"]
        direction LR
        PR[/"Pull Request"/]
        PUSH[/"Push to main/develop"/]
        TAG[/"Git Tag v*.*.*"/]
        MANUAL[/"Manual Dispatch"/]
        SCHEDULE[/"Scheduled (Weekly)"/]
    end

    subgraph CI["🔄 CONTINUOUS INTEGRATION"]
        direction TB
        
        subgraph STAGE1["Stage 1: Validation"]
            LINT["🎨 Lint & Format Check<br/>Spotless, POM Validation"]
        end
        
        subgraph STAGE2["Stage 2: Build & Test"]
            direction LR
            BUILD_JAVA["🔨 Build Java Services<br/>• api-gateway<br/>• auth-service<br/>• user-service<br/>• media-service<br/>• feed-service<br/>• messaging-service<br/>• social-graph-service<br/>• comment-service"]
            BUILD_ML["🤖 Build ML Model<br/>Python 3.11"]
            UNIT_TEST["🧪 Unit Tests<br/>JUnit + JaCoCo"]
        end
        
        subgraph STAGE3["Stage 3: Security Scanning"]
            direction LR
            DEP_SCAN["🔒 Dependency Scan<br/>OWASP, Safety"]
            SAST["🔍 SAST Analysis<br/>CodeQL"]
        end
        
        subgraph STAGE4["Stage 4: Container Build"]
            direction LR
            CONTAINER_BUILD["📦 Build Containers<br/>9 Services"]
            TRIVY["🛡️ Trivy Scan<br/>Vulnerability Check"]
            PUSH_REG["📤 Push to GHCR<br/>Tag: sha/version"]
        end
        
        subgraph STAGE5["Stage 5: Integration & Contract"]
            direction LR
            INT_TEST["🔬 Integration Tests<br/>PostgreSQL, Redis, MongoDB"]
            API_TEST["📋 API Contract Tests<br/>OpenAPI Diff"]
        end
        
        QUALITY["✅ Quality Gate<br/>All checks must pass"]
    end

    subgraph CD["🚀 CONTINUOUS DEPLOYMENT"]
        direction TB
        
        subgraph PRE_DEPLOY["Pre-Deployment"]
            VERIFY_IMG["🔍 Verify Images<br/>Check registry"]
            DETERMINE_ENV["⚙️ Determine Environment<br/>staging/production"]
        end
        
        subgraph STAGING["Staging Environment"]
            direction TB
            DEPLOY_STAGING["🚀 Deploy to Staging<br/>Helm + K8s"]
            BACKUP_STAGING["💾 Pre-deploy Backup"]
            WAIT_PODS_S["⏳ Wait for Pods"]
            SMOKE_S["🧪 Smoke Tests"]
            E2E_S["🔬 E2E Tests"]
        end
        
        subgraph APPROVAL["Production Gate"]
            MANUAL_APPROVAL["⏳ Manual Approval<br/>Required for Production"]
        end
        
        subgraph PRODUCTION["Production Environment"]
            direction TB
            DB_BACKUP["💾 Database Backup"]
            DEPLOY_PROD["🚀 Deploy to Production<br/>Helm + K8s (atomic)"]
            WAIT_PODS_P["⏳ Wait for Pods"]
            SMOKE_P["🧪 Smoke Tests"]
            VERIFY_PROD["✅ Verify Deployment"]
        end
        
        subgraph POST_DEPLOY["Post-Deployment"]
            CREATE_RELEASE["📝 Create GitHub Release"]
            NOTIFY["📢 Notifications<br/>Slack/Teams"]
            CLEANUP["🧹 Cleanup Old Images"]
        end
    end

    subgraph ROLLBACK["🔙 ROLLBACK MECHANISMS"]
        AUTO_ROLLBACK["⚡ Automatic Rollback<br/>On deployment failure"]
        MANUAL_ROLLBACK["🔧 Manual Rollback<br/>helm rollback"]
    end

    subgraph GITOPS["🔄 GITOPS (ArgoCD)"]
        direction TB
        ARGOCD_SYNC["ArgoCD Sync<br/>Watch Git repo"]
        DEV_APP["📱 Dev Application"]
        STAGING_APP["📱 Staging Application"]
        PROD_APP["📱 Production Application"]
    end

    subgraph MONITORING["📊 MONITORING & OBSERVABILITY"]
        direction LR
        PROMETHEUS["Prometheus<br/>Metrics Collection"]
        GRAFANA["Grafana<br/>Dashboards"]
        ALERTING["AlertManager<br/>Notifications"]
    end

    subgraph SUPPORTING["🛠️ SUPPORTING WORKFLOWS"]
        direction TB
        CANARY["🐤 Canary Deployment<br/>Gradual rollout"]
        PERF_TEST["⚡ Performance Tests<br/>K6 Load Testing"]
        BACKUP_DR["💾 Backup & DR<br/>Daily scheduled"]
        SEC_SCHEDULE["🔒 Security Scans<br/>Weekly scheduled"]
    end

    %% Main Flow Connections
    PR --> LINT
    PUSH --> LINT
    TAG --> LINT
    MANUAL --> LINT
    
    LINT --> BUILD_JAVA
    LINT --> BUILD_ML
    BUILD_JAVA --> UNIT_TEST
    BUILD_ML --> UNIT_TEST
    
    UNIT_TEST --> DEP_SCAN
    UNIT_TEST --> SAST
    
    DEP_SCAN --> CONTAINER_BUILD
    SAST --> CONTAINER_BUILD
    CONTAINER_BUILD --> TRIVY
    TRIVY --> PUSH_REG
    
    PUSH_REG --> INT_TEST
    PUSH_REG --> API_TEST
    
    INT_TEST --> QUALITY
    API_TEST --> QUALITY
    
    QUALITY --> VERIFY_IMG
    VERIFY_IMG --> DETERMINE_ENV
    
    DETERMINE_ENV -->|staging| BACKUP_STAGING
    BACKUP_STAGING --> DEPLOY_STAGING
    DEPLOY_STAGING --> WAIT_PODS_S
    WAIT_PODS_S --> SMOKE_S
    SMOKE_S --> E2E_S
    
    E2E_S -->|prod requested| MANUAL_APPROVAL
    TAG -->|production| MANUAL_APPROVAL
    
    MANUAL_APPROVAL --> DB_BACKUP
    DB_BACKUP --> DEPLOY_PROD
    DEPLOY_PROD --> WAIT_PODS_P
    WAIT_PODS_P --> SMOKE_P
    SMOKE_P --> VERIFY_PROD
    
    VERIFY_PROD --> CREATE_RELEASE
    CREATE_RELEASE --> NOTIFY
    NOTIFY --> CLEANUP
    
    %% Rollback connections
    DEPLOY_STAGING -.->|failure| AUTO_ROLLBACK
    DEPLOY_PROD -.->|failure| AUTO_ROLLBACK
    
    %% GitOps connections
    PUSH_REG -.-> ARGOCD_SYNC
    ARGOCD_SYNC --> DEV_APP
    ARGOCD_SYNC --> STAGING_APP
    ARGOCD_SYNC --> PROD_APP
    
    %% Monitoring connections
    DEPLOY_STAGING -.-> PROMETHEUS
    DEPLOY_PROD -.-> PROMETHEUS
    PROMETHEUS --> GRAFANA
    PROMETHEUS --> ALERTING
    
    %% Supporting workflow triggers
    SCHEDULE --> SEC_SCHEDULE
    SCHEDULE --> BACKUP_DR
    MANUAL --> CANARY
    MANUAL --> PERF_TEST

    %% Styling
    classDef trigger fill:#e1bee7,stroke:#8e24aa,stroke-width:2px
    classDef stage fill:#bbdefb,stroke:#1976d2,stroke-width:2px
    classDef security fill:#ffccbc,stroke:#e64a19,stroke-width:2px
    classDef deploy fill:#c8e6c9,stroke:#388e3c,stroke-width:2px
    classDef approval fill:#fff9c4,stroke:#f9a825,stroke-width:2px
    classDef monitoring fill:#d1c4e9,stroke:#512da8,stroke-width:2px
    classDef rollback fill:#ffcdd2,stroke:#c62828,stroke-width:2px
    
    class PR,PUSH,TAG,MANUAL,SCHEDULE trigger
    class LINT,BUILD_JAVA,BUILD_ML,UNIT_TEST,INT_TEST,API_TEST,QUALITY stage
    class DEP_SCAN,SAST,TRIVY,SEC_SCHEDULE security
    class DEPLOY_STAGING,DEPLOY_PROD,BACKUP_STAGING,DB_BACKUP,VERIFY_PROD deploy
    class MANUAL_APPROVAL approval
    class PROMETHEUS,GRAFANA,ALERTING monitoring
    class AUTO_ROLLBACK,MANUAL_ROLLBACK rollback
```

---

# Social Media Backend - Complete CI/CD Pipeline Flow

## 📋 Overview

This document describes the complete CI/CD pipeline flow for the Social Media Backend microservices platform. The pipeline is designed to ensure code quality, security, and reliable deployments across multiple environments.

## 🏗️ Architecture Summary

| Component | Technology |
|-----------|------------|
| CI/CD Platform | GitHub Actions |
| Container Registry | GitHub Container Registry (GHCR) |
| Orchestration | Kubernetes (K8s) |
| Package Manager | Helm |
| GitOps | ArgoCD |
| Monitoring | Prometheus + Grafana |
| Service Mesh | Istio (optional) |

## 🔄 Pipeline Stages

### Stage 1: Continuous Integration (CI)

#### 1.1 Validation
- **Lint & Format Check**: Validates code formatting using Spotless
- **POM Validation**: Ensures Maven POM files are valid

#### 1.2 Build & Test
- **Java Services Build**: Parallel build of 8 microservices
- **ML Model Build**: Python-based ML service
- **Unit Tests**: JUnit tests with JaCoCo coverage

#### 1.3 Security Scanning
- **OWASP Dependency Check**: Scans for vulnerable dependencies
- **Safety**: Python dependency scanning
- **CodeQL SAST**: Static Application Security Testing

#### 1.4 Container Build
- **Multi-service build**: 9 container images built in parallel
- **Trivy Scan**: Container vulnerability scanning
- **Push to Registry**: Images tagged with SHA and version

#### 1.5 Quality Assurance
- **Integration Tests**: Tests with real databases (PostgreSQL, Redis, MongoDB)
- **API Contract Tests**: OpenAPI specification validation
- **Quality Gate**: All checks must pass before deployment

### Stage 2: Continuous Deployment (CD)

#### 2.1 Staging Deployment
1. Pre-deployment backup
2. Helm deployment to staging namespace
3. Wait for pods to be ready
4. Smoke tests (health endpoints)
5. E2E tests (user flows)

#### 2.2 Production Gate
- Manual approval required for production deployments
- Automatic for tagged releases

#### 2.3 Production Deployment
1. Database backup
2. Helm deployment with `--atomic` flag
3. Pod readiness verification
4. Production smoke tests
5. Deployment verification

#### 2.4 Post-Deployment
- GitHub Release creation (for tags)
- Team notifications
- Old image cleanup

## 🛡️ Security Features

| Feature | Description |
|---------|-------------|
| OWASP Dependency Check | Scans Maven dependencies for CVEs |
| Safety | Scans Python dependencies |
| CodeQL | Static code analysis for Java & Python |
| Trivy | Container image vulnerability scanning |
| Secrets Management | GitHub Secrets for sensitive data |

## 🔙 Rollback Strategy

### Automatic Rollback
- Triggered on deployment failure
- Uses `helm rollback` command
- Alerts team via notifications

### Manual Rollback
```bash
helm rollback social-backend <revision> -n social-backend-prod
```

## 📊 Monitoring Integration

- **Prometheus**: Collects metrics from `/actuator/prometheus`
- **Grafana**: Visualizes metrics with pre-configured dashboards
- **AlertManager**: Sends alerts on defined thresholds

## 🐤 Advanced Deployment Strategies

### Canary Deployment
- Gradual traffic shifting (10% → 25% → 50% → 100%)
- Manual trigger via workflow dispatch
- Automatic rollback on failure

### Blue-Green Deployment
- Production uses Helm with `--atomic` flag
- Automatic rollback on any failure

## 📁 File Structure

### GitHub Actions

```
.github/
├── workflows/
│   ├── ci-improved.yml           # Main CI pipeline
│   ├── cd-gitops-improved.yml    # Main CD pipeline
│   ├── security-scan.yml         # Security scanning
│   ├── canary-deployment.yml     # Canary deployments
│   ├── performance-tests.yml     # K6 load tests
│   ├── backup-dr.yml             # Backup & DR
│   └── monitoring-setup.yml      # Monitoring setup
├── dependabot.yml
├── labeler.yml
└── CODEOWNERS
```

### Jenkins

```
project-root/
├── Jenkinsfile                    # Main CI/CD pipeline
├── JENKINS_PIPELINE_GUIDE.md      # Jenkins documentation
└── helm/
    └── social-backend/            # Helm chart for deployments
```

## 🚀 Quick Start

### Trigger CI Pipeline
```bash
git push origin main
# or
git push origin develop
# or create a pull request
```

### Trigger Production Deployment
```bash
git tag v1.0.0
git push origin v1.0.0
```

### Manual Deployment
1. Go to GitHub Actions
2. Select "CD - Complete GitOps Pipeline"
3. Click "Run workflow"
4. Select environment (staging/production)

## ✅ Quality Gates

| Gate | Requirement |
|------|-------------|
| Unit Tests | All tests must pass |
| Code Coverage | Minimum 70% (recommended) |
| Security Scan | No critical/high CVEs |
| Container Scan | No critical vulnerabilities |
| Integration Tests | All tests must pass |
| Smoke Tests | All health checks must pass |

## 🔗 Related Documentation

- [Kubernetes Deployment Guide](../KUBERNETES_DEPLOYMENT_GUIDE.md)
- [Helm Chart Documentation](../helm/README.md)
- [ArgoCD Setup](../argocd/README.md)
- [Monitoring Guide](../monitoring/README.md)

