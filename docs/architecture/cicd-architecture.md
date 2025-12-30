```mermaid
%%{init: {'theme': 'base', 'themeVariables': { 'primaryColor': '#326ce5', 'primaryTextColor': '#fff', 'primaryBorderColor': '#1a4db3', 'lineColor': '#5c6bc0', 'secondaryColor': '#81c784', 'tertiaryColor': '#ffb74d', 'background': '#fafafa'}}}%%

flowchart LR
    subgraph DEV["👨‍💻 Development"]
        CODE["Code Changes"]
        PR["Pull Request"]
        REVIEW["Code Review"]
    end

    subgraph CI["🔄 CI Pipeline"]
        direction TB
        LINT["Lint"]
        BUILD["Build"]
        TEST["Unit Tests"]
        SCAN["Security Scan"]
        CONTAINER["Container Build"]
        PUSH["Push to Registry"]
    end

    subgraph STAGING["🧪 Staging"]
        DEPLOY_S["Deploy"]
        SMOKE_S["Smoke Tests"]
        E2E["E2E Tests"]
    end

    subgraph PROD["🚀 Production"]
        APPROVE["Approval"]
        DEPLOY_P["Deploy"]
        VERIFY["Verify"]
    end

    CODE --> PR --> REVIEW --> LINT
    LINT --> BUILD --> TEST --> SCAN --> CONTAINER --> PUSH
    PUSH --> DEPLOY_S --> SMOKE_S --> E2E
    E2E --> APPROVE --> DEPLOY_P --> VERIFY
```

# CI/CD Architecture Diagram

## Pipeline Flow (Simplified)

The above diagram shows the simplified CI/CD pipeline flow from development to production.

## Detailed Flow

```mermaid
sequenceDiagram
    autonumber
    participant Dev as Developer
    participant GH as GitHub
    participant CI as CI Pipeline
    participant REG as Container Registry
    participant K8S_S as K8s Staging
    participant K8S_P as K8s Production
    participant ARGO as ArgoCD
    participant MON as Monitoring

    Dev->>GH: Push code / Create PR
    GH->>CI: Trigger CI workflow
    
    rect rgb(230, 240, 255)
        Note over CI: CI Pipeline
        CI->>CI: Lint & Format Check
        CI->>CI: Build Services
        CI->>CI: Run Unit Tests
        CI->>CI: Security Scanning
        CI->>CI: Build Containers
        CI->>CI: Trivy Scan
        CI->>REG: Push Images
    end
    
    rect rgb(230, 255, 230)
        Note over K8S_S: Staging Deployment
        REG->>K8S_S: Pull Images
        CI->>K8S_S: Helm Deploy
        K8S_S->>K8S_S: Wait for Pods
        K8S_S->>CI: Smoke Tests
        K8S_S->>CI: E2E Tests
    end
    
    CI->>Dev: Request Approval
    Dev->>CI: Approve Production
    
    rect rgb(255, 240, 230)
        Note over K8S_P: Production Deployment
        CI->>K8S_P: Database Backup
        REG->>K8S_P: Pull Images
        CI->>K8S_P: Helm Deploy (atomic)
        K8S_P->>K8S_P: Wait for Pods
        K8S_P->>CI: Smoke Tests
    end
    
    K8S_P->>MON: Send Metrics
    MON->>MON: Update Dashboards
    
    opt On Failure
        K8S_P->>K8S_P: Auto Rollback
        K8S_P->>Dev: Alert
    end
```

## Component Interactions

```mermaid
graph TB
    subgraph "Source Control"
        GIT[GitHub Repository]
        PR[Pull Requests]
        TAGS[Git Tags]
    end

    subgraph "CI/CD Platform"
        GHA[GitHub Actions]
        WORKFLOWS[Workflows]
    end

    subgraph "Artifact Storage"
        GHCR[GitHub Container Registry]
        ARTIFACTS[Build Artifacts]
    end

    subgraph "GitOps"
        ARGOCD[ArgoCD]
        HELM[Helm Charts]
    end

    subgraph "Kubernetes Clusters"
        DEV_K8S[Dev Cluster]
        STG_K8S[Staging Cluster]
        PRD_K8S[Production Cluster]
    end

    subgraph "Observability"
        PROM[Prometheus]
        GRAF[Grafana]
        ALERT[AlertManager]
    end

    GIT --> GHA
    PR --> GHA
    TAGS --> GHA
    
    GHA --> WORKFLOWS
    WORKFLOWS --> GHCR
    WORKFLOWS --> ARTIFACTS
    
    GHCR --> ARGOCD
    HELM --> ARGOCD
    
    ARGOCD --> DEV_K8S
    ARGOCD --> STG_K8S
    ARGOCD --> PRD_K8S
    
    DEV_K8S --> PROM
    STG_K8S --> PROM
    PRD_K8S --> PROM
    
    PROM --> GRAF
    PROM --> ALERT
```

## Environment Promotion Flow

```mermaid
stateDiagram-v2
    [*] --> Development
    Development --> CI_Build: Push to develop
    CI_Build --> Testing: Build Success
    Testing --> Staging: Tests Pass
    Staging --> SmokeTests: Deploy
    SmokeTests --> E2ETests: Pass
    E2ETests --> Approval: Pass
    Approval --> Production: Approved
    Production --> Verify: Deploy
    Verify --> [*]: Success
    
    Testing --> Development: Fail
    SmokeTests --> Development: Fail
    E2ETests --> Staging: Fail
    Verify --> Rollback: Fail
    Rollback --> Production: Rollback Complete
```

## Services Deployed

| Service | Type | Port | Health Check |
|---------|------|------|--------------|
| api-gateway | Deployment | 8080 | /actuator/health |
| auth-service | Deployment | 8084 | /actuator/health |
| user-service | Deployment | 8081 | /actuator/health |
| media-service | Deployment | 8083 | /actuator/health |
| feed-service | Deployment | 8085 | /actuator/health |
| messaging-service | Deployment | 8086 | /actuator/health |
| social-graph-service | Deployment | 8087 | /actuator/health |
| comment-service | Deployment | 8088 | /actuator/health |
| ml-model-v1 | Deployment | 5000 | /health |

## Infrastructure Dependencies

| Component | Type | Purpose |
|-----------|------|---------|
| PostgreSQL (Auth) | StatefulSet | Auth database |
| PostgreSQL (Media) | StatefulSet | Media metadata |
| PostgreSQL (User) | StatefulSet | User profiles |
| MongoDB | StatefulSet | Feed & comments |
| Redis | StatefulSet | Caching & sessions |
| RabbitMQ | StatefulSet | Message queue |
| MinIO | StatefulSet | Object storage |

