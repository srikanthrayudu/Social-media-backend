# Social Media Backend - Microservices Architecture

> **⚠️ IMPORTANT: This project uses Podman, NOT Docker**  
> All Docker files have been removed. Use `podman` and `podman-compose` commands.  
> See [docs/migration/PODMAN_MIGRATION_COMPLETE.md](docs/migration/PODMAN_MIGRATION_COMPLETE.md) for details.

A scalable social media platform backend built with Spring Boot microservices, featuring AI-powered content recommendations, real-time messaging, and media management.

[![Java](https://img.shields.io/badge/Java-25-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.6-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Podman](https://img.shields.io/badge/Podman-Only-blue.svg)](https://www.podman.io/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## 📚 Documentation

**📖 [Architecture Documentation](docs/README.md)** - System architecture and design patterns

Quick Links:
- 🏗️ [Architecture Overview](docs/README.md) - Current and future architecture
- 📐 [System Diagrams](docs/) - Architecture diagrams (Mermaid)
- 🔧 [Service READMEs](.) - Individual service documentation in each service folder
- 🐳 [Podman Setup](podman-compose.yml) - Container orchestration
- 🚀 **[How to Run Services](HOW_TO_RUN_SERVICES.md)** - ⭐ **NEW!** Run Java vs Python services
- 🧠 **[ML Model Quick Start](ml-model/QUICKSTART.md)** - ⭐ **NEW!** FastAPI service setup
- 🗄️ **[MinIO Local Setup](MINIO_LOCAL_SETUP.md)** - ⭐ **NEW!** Connect Media Service to MinIO

## 🚀 ML Model Service Quick Start

The ML model is a **Python FastAPI service** (NOT a JAR or pickle file):

```bash
cd ml-model
./start-ml-service.sh
```

Access at: http://localhost:5000/docs

## 🗄️ Media Service + MinIO Quick Start

Connect media service to MinIO storage locally:

```bash
# Setup MinIO
./setup-minio-local.sh

# Start media service
./start-media-service-local.sh
```

MinIO Console: http://localhost:9001 (minioadmin/minioadmin)

**📖 See**: [HOW_TO_RUN_SERVICES.md](HOW_TO_RUN_SERVICES.md) for running all service types.

## 📋 Table of Contents

- [Architecture](#-architecture)
- [Quick Start](#-quick-start)
- [Services](#-services)
- [Development](#-development)
- [Security](#-security)
- [Monitoring](#-monitoring)

---

## 🏗️ Architecture

### Microservices Stack

| Service | Port | Purpose | Database | Status |
|---------|------|---------|----------|--------|
| **API Gateway** | 8080 | Routes & Load Balancing | - | ✅ Production Ready |
| **Eureka Server** | 8761 | Service Discovery | - | ✅ Production Ready |
| **Auth Service** | 8084 | Authentication & JWT | PostgreSQL (authdb) | ✅ Production Ready |
| **User Service** | 8081 | User Management | PostgreSQL (userdb) | ✅ Production Ready |
| **Media Service** | 8082 | Media Upload & Storage | PostgreSQL (mediadb) | ⚠️ Needs Migration |
| **Feed Service** | 8083 | Content Feed & Recommendations | PostgreSQL (feeddb) | ✅ Production Ready |
| **Messaging Service** | 8087 | Real-time Chat | PostgreSQL (messagingdb) | ✅ Production Ready |
| **ML Model** | 5000 | AI Recommendations | - | ✅ Production Ready |

### Infrastructure

| Component | Port | Purpose | Status |
|-----------|------|---------|--------|
| **MinIO** | 9000, 9001 | S3-Compatible Object Storage | ✅ Running |
| **Redis** | 6379 | Caching & Session Management | ✅ Running |
| **RabbitMQ** | 5672, 15672 | Message Queue | ✅ Running |
| **PostgreSQL** | 5432-5436 | Relational Databases | ✅ Running |

---

## 🚀 Quick Start

### Prerequisites

- **Docker or Podman** (required for infrastructure)
- **Java 25** (for local development)
- **Maven 3.9+** (for local development)
- **Node.js 18+** (for frontend development)

### Method 1: Local Development (Recommended) ⚡

**Infrastructure in containers, services running locally for fast development:**

```bash
# 1. Clone the repository
git clone <repository-url>
cd social-media-backend

# 2. Start infrastructure (PostgreSQL, Redis, MongoDB, RabbitMQ, MinIO)
./setup-local-infra.sh

# 3. Run services locally (in separate terminals or IDE)
cd auth-service && mvn spring-boot:run
cd user-service && mvn spring-boot:run
# ... etc

# Or use the helper script
./run-local-dev.sh run-service auth-service
```

📖 **See [INFRASTRUCTURE_SETUP_GUIDE.md](INFRASTRUCTURE_SETUP_GUIDE.md) for detailed instructions**

### Method 2: Full Stack in Containers

```bash
# 1. Clone the repository
git clone <repository-url>
cd social-media-backend

# 2. Start all services
podman-compose up -d
# or
docker compose up -d

# 3. Wait for services to initialize (30-60 seconds)
podman-compose logs -f

# 4. Verify services are healthy
curl http://localhost:8761  # Eureka Dashboard
```

### Method 3: With Demo User Setup

```bash
# One-command startup with automatic demo user
./scripts/startup-with-demo.sh
```

This automatically:
- ✅ Starts all microservices
- ✅ Creates demo user: `demo_user / demo123`
- ✅ Syncs across all services
- ✅ Generates JWT token

**Demo Credentials:**
```
Username: demo_user
Password: demo123
Email:    demo_user@example.com
```

### Access Points

| Service | URL | Credentials |
|---------|-----|-------------|
| **API Gateway** | http://localhost:8080 | - |
| **Eureka Dashboard** | http://localhost:8761 | - |
| **RabbitMQ Console** | http://localhost:15672 | guest / guest |
| **MinIO Console** | http://localhost:9001 | minioadmin / minioadmin |
| **Swagger UI** | http://localhost:8080/swagger-ui.html | - |

---

## 📦 Services

### 1. API Gateway (Port 8080)

Entry point for all client requests. Handles routing, load balancing, and rate limiting.

**Endpoints:**
```
/auth/**        → Auth Service
/users/**       → User Service
/media/**       → Media Service
/feed/**        → Feed Service
/messages/**    → Messaging Service
```

### 2. Auth Service (Port 8084)

Manages authentication, JWT tokens, and user sessions.

**Key Features:**
- JWT-based authentication
- Password encryption (BCrypt)
- Token refresh mechanism
- User sync webhooks

**API:**
```bash
# Register
POST /auth/register
{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "SecurePass123"
}

# Login
POST /auth/login
{
  "username": "johndoe",
  "password": "SecurePass123"
}
```

### 3. User Service (Port 8081)

User profile management, quotas, and preferences.

**Key Features:**
- Profile CRUD operations
- Upload quota management
- User verification
- Webhook integration

### 4. Media Service (Port 8082)

Video/image upload, processing, and storage.

**Key Features:**
- Multipart file upload
- Automatic thumbnail generation
- MinIO (S3-compatible) storage
- Quota validation
- **Security:** Creator ID from JWT (cannot be forged)

**API:**
```bash
# Upload video (secure - creator ID from JWT)
POST /media/reels
Content-Type: multipart/form-data
Authorization: Bearer <JWT>

file: video.mp4
title: "My Video"
description: "Description"
```

**⚠️ Action Required:**
```bash
# Apply database migration for enhanced tracking
./scripts/apply-media-migration.sh
```

### 5. Feed Service (Port 8083)

Content feed generation with AI-powered recommendations.

**Key Features:**
- Personalized feed
- ML-based recommendations
- Trending content
- Category filtering

### 6. Messaging Service (Port 8087)

Real-time chat and messaging.

**Key Features:**
- One-to-one messaging
- Message history
- Read receipts
- Pagination support

### 7. ML Model (Port 5000)

Python/Flask service for AI recommendations.

**Key Features:**
- Content-based filtering
- Collaborative filtering
- Real-time predictions

---

## 📚 Documentation

### Active Documentation

Located in `docs/active/`:

- **[Authentication Testing Guide](docs/active/AUTHENTICATION_TESTING_GUIDE.md)** - API testing examples
- **[Demo Credentials](docs/active/DEMO_CREDENTIALS.md)** - Default user setup
- **[Media Service Analysis](docs/active/MEDIA_SERVICE_COMPLETE_ANALYSIS.md)** - Media service deep dive
- **[Upload Security Fix](docs/active/UPLOAD_SECURITY_FIX_COMPLETE.md)** - Security improvements
- **[Creator Tracking](docs/active/CREATOR_TRACKING_CONFIRMED.md)** - Upload tracking system

### Service-Specific Documentation

- **API Gateway:** `api-gateway/README.md`
- **Auth Service:** `auth-service/docs/`
- **Media Service:** `media-service/QUICK_REFERENCE.md`
- **Feed Service:** `feed-service/FEED_SERVICE_COMPLETE.md`
- **Messaging Service:** `messaging-service/COMPLETION_REPORT.md`

### Architecture Diagrams

- **System Overview:** `docs/architecture/system.mmd`
- **Feed Flow:** `docs/architecture/feed-e2e.mmd`
- **Future Architecture:** `docs/architecture/future-architecture.mmd`

### Deployment & Configuration

- **[Domain Configuration Guide](DOMAIN_CONFIGURATION_GUIDE.md)** - Setup custom domain for production
- **[Kubernetes Deployment](KUBERNETES_DEPLOYMENT_GUIDE.md)** - Complete K8s deployment guide
- **[Podman Quick Reference](PODMAN_QUICK_REFERENCE.md)** - Container management guide

---
Password: Demo@test1
```

**Why apply the permanent fix?**
- ✅ Demo user created automatically on every startup
- ✅ Survives database resets and rebuilds
- ✅ No manual user creation needed
- ✅ Verbose logging shows exactly what's happening
- ✅ Clear error messages if something fails

See [PERMANENT_SOLUTION_DEMO_USER.md](PERMANENT_SOLUTION_DEMO_USER.md) for details.

### 🔍 Validate Demo Setup

```bash
# Comprehensive validation across all services
./scripts/validate-demo-credentials.sh
```

### 🎬 Run Content Generator Testing

```bash
# Upload test videos through API Gateway
./scripts/run-content-generator-via-gateway.sh
```

### One-Command Setup (Alternative)

```bash
# Clone the repository
git clone <repository-url>
cd social-media-backend

# Build and run everything with one command
./scripts/quick-start.sh
```

### Step-by-Step Setup

```bash
# Step 1: Build all services locally
./scripts/build-all-services.sh

# Step 2: Build Podman images and start services
./scripts/run-podman.sh

# Step 3: Stop all services when done
./scripts/stop-podman.sh

# Optional: Clear all volumes and start fresh
./scripts/clear-volumes.sh

# Nuclear option: Clean ALL Podman resources (affects all projects!)
./scripts/clean-podman.sh
```

### Manual Podman Setup

```bash
# Build all services locally and run in Podman
podman-compose build
podman-compose up -d

# Check service status
podman-compose ps

# View logs
podman-compose logs -f
```

> 📖 For detailed script documentation, see [scripts/SCRIPTS_GUIDE.md](scripts/SCRIPTS_GUIDE.md)

### Access Points

- **API Gateway**: http://localhost:8080
- **Eureka Dashboard**: http://localhost:8761
- **MinIO Console**: http://localhost:9001 (admin/password)
- **RabbitMQ Management**: http://localhost:15672 (guest/guest)

## 📚 Documentation

All documentation is organized in the `docs/` directory by category. See [docs/README.md](docs/README.md) for the complete index.

### Quick Links

**Getting Started**
- [Getting Started Guide](docs/deployment/GETTING_STARTED.md) - Setup and installation
- [Podman Deployment](docs/deployment/DOCKER_DEPLOYMENT.md) - Podman configuration
- [Quick Start](docs/deployment/QUICK_START.md) - Fast setup guide

**Architecture & Design**
- [Architecture Overview](docs/architecture/ARCHITECTURE.md) - System design
- [Service Communication](docs/architecture/SERVICE_COMMUNICATION_ARCHITECTURE.md) - Inter-service patterns
- [DDD Architecture](docs/architecture/DDD_ARCHITECTURE_INDEX.md) - Domain-driven design

**Services**
- [API Reference](docs/services/API_REFERENCE.md) - REST API endpoints
- [User Service](docs/services/USER_SERVICE_DOCUMENTATION_INDEX.md) - User management
- [Microservices Guide](docs/services/MICROSERVICES_QUICKSTART.md) - Service overview

**Security**
- [JWT Implementation](docs/security/JWT_IMPLEMENTATION_SUMMARY.md) - Authentication
- [Security Audit](docs/security/SECURITY_AUDIT_SUMMARY.md) - Security review

**Frontend**
- [Frontend Integration](docs/frontend/FRONTEND_INTEGRATION_SUMMARY.md) - Frontend setup
- [Frontend API Guide](docs/frontend/FRONTEND_API_GUIDE.md) - API usage

**Implementation Details**
- [15 Categories](docs/implementation/15_CATEGORIES_IMPLEMENTATION.md) - Content categories
- [AI/ML Documentation](docs/implementation/AIML_DOCUMENTATION_QUICK_REFERENCE.md) - ML integration
- [RabbitMQ Setup](docs/implementation/RABBITMQ_IMPLEMENTATION_SUMMARY.md) - Message queue
- [Webhook Implementation](docs/implementation/WEBHOOK_IMPLEMENTATION_SUMMARY.md) - Webhooks

**Future Plans**
- [Future Architecture](docs/future/FUTURE_ARCHITECTURE_INDEX.md) - Planned features
- [Roadmap](docs/future/FUTURE_ARCHITECTURE_COMPLETION.md) - Development roadmap

### Documentation Categories

Browse documentation by category in the `docs/` directory:

- 📁 **architecture/** - System architecture and design patterns
- 📁 **deployment/** - Setup, deployment, and Podman guides
- 📁 **services/** - Service-specific documentation and APIs
- 📁 **security/** - Security, authentication, and JWT
- 📁 **frontend/** - Frontend integration and APIs
- 📁 **implementation/** - Technical implementation details
- 📁 **testing/** - Testing guides and results
- 📁 **quick-reference/** - Quick reference cards and cheat sheets
- 📁 **future/** - Future architecture and roadmap
- 📁 **status/** - Project status and completion reports

### 🔑 Demo Credentials & Testing

- **[Demo Credentials Startup Guide](DEMO_CREDENTIALS_STARTUP.md)** - Complete initialization and validation guide
- **[Demo Credentials Reference](DEMO_CREDENTIALS.md)** - Configuration across all services
- **[Content Generator via Gateway](content-generator-testing/RUN_VIA_GATEWAY.md)** - Testing content uploads

See [Complete Documentation Index →](docs/README.md)

## 🛠️ Technology Stack

### Backend Services (Java)
- Spring Boot 3.x
- Spring Cloud Gateway
- Spring Cloud Netflix Eureka
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL
- MongoDB

### ML Service (Python)
- Flask
- PyTorch
- Transformers

### Infrastructure
- Podman & Podman Compose
- RabbitMQ (Message Queue)
- Redis (Caching)
- MinIO (Object Storage - S3 compatible)

## 🏃 Development

### Building Individual Services

```bash
# Build a specific service
podman-compose build <service-name>

# Example: Build auth-service
podman-compose build auth-service

# Restart a service
podman-compose restart <service-name>
```

### Local Development

Each service can be run locally for development:

```bash
cd <service-directory>
mvn spring-boot:run
```

Make sure required infrastructure (databases, Redis, RabbitMQ) is running.

## 🗄️ Database Setup

The system uses multiple databases:

- **PostgreSQL** (3 instances)
  - `authdb` (Port 5432) - Auth Service
  - `userdb` (Port 5434) - User Service  
  - `mediadb` (Port 5433) - Media Service

- **MongoDB** (Port 27017) - Messaging Service

All databases are automatically created and initialized via Podman Compose.

## 🔐 Security

- JWT-based authentication
- API Gateway enforces authentication
- Service-to-service communication via Eureka
- Secure password hashing with BCrypt

## 📊 Monitoring

- **Eureka Dashboard** - Service health and registration
- **Spring Actuator** - Health checks on all services
- **Podman Health Checks** - Container health monitoring

Access health endpoints:
```bash
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8084/actuator/health  # Auth Service
curl http://localhost:8081/actuator/health  # User Service
```

## 🧪 Testing

```bash
# Run tests for all services
./mvnw test

# Run tests for specific service
cd <service-directory>
mvn test
```

## 📝 API Usage

### Authentication

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
  }'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user@example.com",
    "password": "password123"
  }'
```

### Using the API

```bash
# Get user profile (with JWT token)
curl http://localhost:8080/api/users/profile \
  -H "Authorization: Bearer <your-jwt-token>"
```

## 🐛 Troubleshooting

### Services not starting
```bash
# Check logs
podman-compose logs <service-name>

# Check all containers
podman-compose ps

# Restart all services
podman-compose restart
```

### Database connection issues
```bash
# Restart databases
podman-compose restart postgres-auth postgres-user postgres-media mongodb

# Wait for databases to be ready, then restart services
podman-compose restart auth-service user-service media-service messaging-service
```

### Health check failures
```bash
# Check individual service health
podman inspect <container-name> --format='{{.State.Health.Status}}'

# View health check logs
podman logs <container-name> 2>&1 | grep health
```

## 📦 Project Structure

```
social-media-backend/
├── api-gateway/           # API Gateway service
├── auth-service/          # Authentication service
├── eureka-server/         # Service discovery
├── feed-service/          # Content feed service
├── media-service/         # Media management
├── messaging-service/     # Real-time messaging
├── user-service/          # User management
├── ml-model/              # ML recommendation service
├── docs/                  # Technical documentation
├── podman-compose.yml     # Podman orchestration
└── README.md             # This file
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## 📄 License

[Add your license information here]

## 🔗 Links

- [Full Architecture Documentation](ARCHITECTURE.md)
- [API Documentation](API_REFERENCE.md)
- [Podman Guide](DOCKER_DEPLOYMENT.md)
- [Technical Docs](docs/)

## 💡 Support

For issues and questions:
1. Check the documentation in `/docs`
2. Review [GETTING_STARTED.md](GETTING_STARTED.md)
3. Check Podman logs for errors
4. Open an issue on the repository

---

**Version:** 1.0.0  
**Last Updated:** December 2025

