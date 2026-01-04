# 📚 Documentation Index

## 🎯 Overview

This is the central documentation hub for the social media backend microservices platform. All documentation is organized by category for easy navigation.

---

## 📁 Documentation Structure

```
social-media-backend/
├── README.md                    # Main project documentation
├── QUICK_REFERENCE.md           # Quick reference guide
├── DOCUMENTATION_INDEX.md       # This file
├── Jenkinsfile                  # Jenkins CI/CD pipeline
├── JENKINS_PIPELINE_GUIDE.md    # Jenkins setup documentation
├── docs/
│   ├── README.md                # Documentation overview
│   ├── architecture/            # Architecture & design docs
│   ├── deployment/              # Deployment guides (K8s, Podman)
│   ├── development/             # Development guides & tooling
│   ├── operations/              # Operations & maintenance
│   └── archive/                 # Historical/completed tasks
├── .github/
│   └── workflows/               # GitHub Actions CI/CD workflows
├── scripts/
│   ├── build/                   # Build scripts
│   ├── deploy/                  # Deployment scripts
│   ├── test/                    # Testing scripts
│   └── maintenance/             # Maintenance scripts
└── [service-name]/
    └── README.md                # Service-specific documentation
```

---

## 🎯 Quick Start

### Essential Guides
- **[README.md](README.md)** - Main project overview and quick start
- **[QUICK_REFERENCE.md](QUICK_REFERENCE.md)** - Quick reference for common tasks

---

## 📖 Documentation Categories

### 🏗️ Architecture
**Location:** `docs/architecture/`
- System architecture and design patterns
- Service communication diagrams
- CI/CD architecture
- Data flow documentation

### 🚀 Deployment
**Location:** `docs/deployment/`
- Kubernetes deployment guides
- Kubernetes implementation and quick references
- Deployment assessments

### 💻 Development
**Location:** `docs/development/`
- Podman setup and configuration guides
- Container tooling strategies
- Frontend integration guides
- Quick start and reference documentation
- Build standardization guides
- Technical comparison documents (JRE vs Alpine, Python vs Java, etc.)

### ⚙️ Operations
**Location:** `docs/operations/`
- Infrastructure as Code guides
- Service mesh configuration
- Domain configuration and DNS setup
- Health check and monitoring guides
- Disaster recovery planning
- SLO/SLI definitions

### 📦 Archive
**Location:** `docs/archive/completed-tasks/`
- Historical documentation
- Completed migration and fix summaries
- Legacy configuration guides

---

## 🔧 Scripts

### Build Scripts
**Location:** `scripts/build/`
- `build-all-services.sh` - Build all microservices
- `rebuild-all-fixed.sh` - Rebuild all services with fixes
- `quick-rebuild.sh` - Quick rebuild specific services
- And more...

### Deployment Scripts
**Location:** `scripts/deploy/`
- `deploy-compose2.sh` - Deploy using Podman Compose
- `start-all-services-direct.sh` - Start all services directly
- `stop-all-services.sh` - Stop all services
- And more...

### Test Scripts
**Location:** `scripts/test/`
- `test-backend.sh` - Backend API tests
- `test-login-via-gateway.sh` - Login flow tests
- `verify-podman.sh` - Verify Podman setup
- And more...

### Maintenance Scripts
**Location:** `scripts/maintenance/`
- `cleanup-podman.sh` - Clean up Podman resources
- `fix-health-checks.sh` - Fix health check issues
- `configure-podman-system.sh` - Configure Podman system-wide
- And more...

---

## 🎯 Service Documentation

Each microservice has its own README and documentation in its directory:

- **[api-gateway/](api-gateway/)** - API Gateway routing and configuration
- **[auth-service/](auth-service/)** - Authentication and JWT
- **[user-service/](user-service/)** - User management
- **[media-service/](media-service/)** - Media upload and storage
- **[feed-service/](feed-service/)** - Content feed and recommendations
- **[messaging-service/](messaging-service/)** - Real-time messaging
- **[comment-service/](comment-service/)** - Comment system with DDD
- **[social-graph-service/](social-graph-service/)** - Social relationships
- **[ml-model-v1/](ml-model-v1/)** - ML recommendation engine

---

## 🔍 Find What You Need

### "I want to..."
- **...get started quickly** → [README.md](README.md) + [QUICK_REFERENCE.md](QUICK_REFERENCE.md)
- **...migrate to Spring Boot 4** → [docs/SPRING_BOOT_4_MIGRATION.md](docs/SPRING_BOOT_4_MIGRATION.md)
- **...deploy to Kubernetes** → [docs/deployment/](docs/deployment/)
- **...set up CI/CD with GitHub Actions** → [.github/workflows/](.github/workflows/) + [docs/CICD_FLOW_DIAGRAM.md](docs/CICD_FLOW_DIAGRAM.md)
- **...set up CI/CD with Jenkins** → [Jenkinsfile](Jenkinsfile) + [JENKINS_PIPELINE_GUIDE.md](JENKINS_PIPELINE_GUIDE.md)
- **...set up my development environment** → [docs/development/](docs/development/)
- **...configure a custom domain** → [docs/operations/DOMAIN_CONFIGURATION_GUIDE.md](docs/operations/DOMAIN_CONFIGURATION_GUIDE.md)
- **...understand the architecture** → [docs/architecture/](docs/architecture/)
- **...build and deploy services** → [scripts/build/](scripts/build/) + [scripts/deploy/](scripts/deploy/)
- **...troubleshoot issues** → [docs/operations/](docs/operations/) + service READMEs

---

## 📊 Key Resources

### CI/CD & Deployment
- **[CICD Flow Diagram](docs/CICD_FLOW_DIAGRAM.md)** - CI/CD pipeline visualization
- **[Jenkins Pipeline Guide](JENKINS_PIPELINE_GUIDE.md)** - Jenkins CI/CD setup and configuration
- **[GitHub Actions Workflows](.github/workflows/)** - GitHub Actions CI/CD pipelines

### Architecture Documents
- **[Comment & Social Graph Flows](docs/COMMENT_AND_SOCIAL_GRAPH_FLOWS.md)** - Service interaction diagrams
- **[Comment & Social Graph Integration](docs/COMMENT_AND_SOCIAL_GRAPH_INTEGRATION.md)** - Integration patterns

### Migration & Upgrade Guides
- **[Spring Boot 4 Migration](docs/SPRING_BOOT_4_MIGRATION.md)** - Spring Boot 4.x migration guide (JSpecify, Jackson 3, Hibernate 7, Modularized Auto-Configuration)
- **[Java 25 + Spring Boot 4 CI/CD](docs/CICD_JAVA25_SPRINGBOOT4_MIGRATION.md)** - CI/CD pipeline updates for Java 25

### Operational Guides
- **[Infrastructure as Code](docs/operations/INFRASTRUCTURE_AS_CODE.md)** - IaC strategy
- **[Service Mesh Guide](docs/operations/SERVICE_MESH_GUIDE.md)** - Service mesh setup
- **[SLO/SLI Definitions](docs/SLO_SLI_DEFINITIONS.md)** - Service level objectives
- **[Disaster Recovery Plan](docs/DISASTER_RECOVERY_PLAN.md)** - DR procedures

### Development Resources
- **[Frontend API Quick Reference](docs/development/FRONTEND_API_QUICK_REFERENCE.md)** - API endpoints for frontend
- **[Frontend Configuration Guide](docs/development/FRONTEND_CONFIGURATION_GUIDE.md)** - Frontend setup
- **[Podman Quick Reference](docs/development/PODMAN_QUICK_REFERENCE.md)** - Podman commands

---

## 🆘 Support

If you can't find what you're looking for:
1. Check the service-specific README in each service directory
2. Look in the appropriate docs/ subdirectory
3. Search the archive for historical context
4. Check scripts/ directories for automation tools

---

**Last Updated:** December 2025
**Project:** Social Media Backend - Microservices Platform
