# Documentation Directory

This directory contains comprehensive documentation for the Social Media Backend microservices platform, organized by category.

## 📁 Structure

```
docs/
├── README.md                         # This file
├── architecture/                     # Architecture and design documents
├── deployment/                       # Kubernetes and deployment guides
├── development/                      # Development tools and guides
├── operations/                       # Operations and maintenance
├── archive/                          # Historical documentation
│   └── completed-tasks/              # Completed migration and fix docs
├── *.mmd                             # Mermaid architecture diagrams
├── CICD_FLOW_DIAGRAM.md             # CI/CD pipeline documentation
├── COMMENT_AND_SOCIAL_GRAPH_*.md    # Comment/Social Graph docs
├── DISASTER_RECOVERY_PLAN.md        # DR procedures
└── SLO_SLI_DEFINITIONS.md           # Service level objectives
```

## 📖 Categories

### 🏗️ Architecture (`architecture/`)
- System architecture and design patterns
- Service communication diagrams
- CI/CD architecture
- Architecture diagrams in Mermaid format

### 🚀 Deployment (`deployment/`)
- Kubernetes deployment guides
- Kubernetes implementation summaries
- Assessment reports

### 💻 Development (`development/`)
- Podman setup and configuration
- Container tooling strategies
- Frontend integration guides
- Build standardization
- Quick start guides

### ⚙️ Operations (`operations/`)
- Infrastructure as Code
- Service mesh configuration
- Domain and DNS setup
- Health check guides
- Monitoring setup

### 📦 Archive (`archive/`)
- Historical documentation
- Completed tasks and migrations
- Legacy configurations

## 🎨 Mermaid Diagrams

Current architecture visualizations in this directory:

- **system.mmd** - Current system architecture diagram
- **feed-e2e.mmd** - End-to-end feed flow diagram
- **feed-batch-sequence.mmd** - Feed batch processing sequence
- **shot-flow.mmd** - Shot/reel flow diagram
- **future-architecture.mmd** - Planned future architecture evolution

## 🏗️ Service-Specific Architecture

Each microservice contains its own architecture documentation:

- **api-gateway/** - Gateway routing and flow diagrams
- **auth-service/docs/** - Authentication flow and security architecture
- **user-service/docs/** - User service architecture
- **media-service/** - Media processing architecture with ER diagrams
- **feed-service/docs/** - Feed orchestration and ranking architecture
- **messaging-service/** - Real-time messaging architecture (DDD)
- **comment-service/** - Comment service architecture (DDD)
- **social-graph-service/** - Social graph architecture
- **ml-model-v1/** - ML model architecture (DDD) and future enhancements

## 📐 Architecture Patterns

### Domain-Driven Design (DDD)

Several services follow DDD architecture:
- **comment-service/DDD_ARCHITECTURE.md**
- **messaging-service/DDD_ARCHITECTURE.md**
- **ml-model-v1/DDD_ARCHITECTURE.md**

### Microservices Communication

Services communicate via:
- REST APIs through API Gateway (port 8080)
- Message queues (RabbitMQ)
- Direct service-to-service calls (where needed)

## 🔗 Key Diagrams

### System Overview
```
[Web/Mobile App] → [API Gateway:8080] → [Microservices]
                                       ├── auth-service:8084
                                       ├── user-service:8081
                                       ├── media-service:8082
                                       ├── feed-service:8083
                                       ├── messaging-service:8087
                                       ├── comment-service:8085
                                       └── social-graph-service:8086
```

### Data Flow
```
Upload → media-service → MinIO
Feed Request → feed-service → ml-model-v1:5000 → Ranked Feed
```

---

For implementation details and current status, refer to the main [README.md](../README.md).

