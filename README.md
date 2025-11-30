# Social Media Backend - Microservices Platform

> **Modern microservices architecture** for short-form video content with AI-powered recommendations

[![Java](https://img.shields.io/badge/Java-25-orange.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4-green.svg)](https://spring.io/projects/spring-boot)
[![Python](https://img.shields.io/badge/Python-3.12-blue.svg)](https://www.python.org/)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue.svg)](https://www.docker.com/)
[![Kubernetes](https://img.shields.io/badge/Kubernetes-Ready-blue.svg)](https://kubernetes.io/)

---

## 🐳 Container Orchestration - NEW! ⭐

**Complete strategy for Docker → Podman → Kubernetes**

👉 **[START HERE: Container Orchestration Index](CONTAINER_ORCHESTRATION_INDEX.md)** - Complete navigation guide

| Phase | Technology | Status | Timeline | Documentation |
|-------|-----------|--------|----------|---------------|
| **Phase 1** | Docker | ✅ Working | Current | [Docker Docs](DOCKER_README.md) |
| **Phase 2** | Podman | 📖 Ready | Q1 2026 | [Podman Guide](CONTAINER_ORCHESTRATION_ROADMAP.md#phase-2-podman-for-production) |
| **Phase 3** | Kubernetes | 📖 Ready | Q2-Q3 2026 | [K8s Guide](CONTAINER_ORCHESTRATION_ROADMAP.md#phase-3-kubernetes-for-scale) + [Helm Charts](helm/social-backend/) |

**Quick Links**:
- 📚 [Documentation Index](CONTAINER_ORCHESTRATION_INDEX.md) - Navigate all docs
- 🚀 [Quick Start Guide](CONTAINER_ORCHESTRATION_QUICK_START.md) - Commands & troubleshooting
- 🗺️ [Complete Roadmap](CONTAINER_ORCHESTRATION_ROADMAP.md) - Technical deep dive (170 pages)
- 📋 [Implementation Summary](CONTAINER_ORCHESTRATION_IMPLEMENTATION_SUMMARY.md) - Status & timeline

---

## 🚀 What Is This?

A production-ready social media backend featuring:
- 🎬 **Short-form video platform** (TikTok/Reels style)
- 🤖 **AI-powered feed ranking** with PyTorch ML models
- 🏗️ **Microservices architecture** with service discovery
- 🔐 **Modern authentication** (JWT + WebAuthn)
- 📦 **Cloud storage** (S3-compatible)
- 💬 **Real-time messaging** with WebSocket

---

## 📋 Services

| Service | Port | Purpose |
|---------|------|---------|
| **api-gateway** | 8080 | API Gateway with routing & load balancing |
| **eureka-server** | 8761 | Service discovery & registration |
| **auth-service** | 8084 | Authentication & authorization |
| **user-service** | 8081 | User profiles & preferences |
| **media-service** | 8082 | Video upload, storage, processing |
| **feed-service** | 8083 | Personalized feed generation |
| **ml-model** ⭐ | 5000 | AI ranking service (Python/PyTorch) **[ENHANCED v2.0]** |
| **messaging-service** | 8085 | Direct messaging & conversations |

### ⭐ ML Model v2.0 - Recent Major Improvements

The ML model service has been significantly enhanced with state-of-the-art features:

- ✅ **Enhanced Neural Network** - 5-layer deep network (23K+ parameters vs 225 previously)
- ✅ **Rich Features** - 18+ features (temporal, content, social signals)
- ✅ **Advanced Algorithms** - MMR diversity, personalization, exploration
- ✅ **Multiple Architectures** - Enhanced DNN, Multi-Task, Wide & Deep, Attention
- ✅ **15-25% Expected Improvement** in ranking accuracy

📖 See [ml-model/ENHANCED_MODEL_QUICKSTART.md](ml-model/ENHANCED_MODEL_QUICKSTART.md) for details  
📖 See [ml-model/FUTURE_IMPLEMENTATION.md](ml-model/FUTURE_IMPLEMENTATION.md) for roadmap

---

### ⚡ Virtual Threads & Structured Concurrency - NOT YET IMPLEMENTED

**Status**: ⚠️ Ready to implement - Java 25 & Spring Boot 3.5.6 fully support these features!

#### Virtual Threads (Project Loom)
**Potential Benefits**:
- 🚀 **5-10x Throughput** - From 500 req/s to 2,500+ req/s per service
- 💾 **95% Memory Reduction** - 1 KB per virtual thread vs 1 MB per platform thread
- 📈 **100,000+ Concurrent Connections** - Support massive concurrency
- 🔧 **Zero Code Changes** - Just configuration!

#### Structured Concurrency (JEP 453/462)
**Potential Benefits**:
- 🔗 **Automatic Cleanup** - Child tasks cannot outlive parent scope
- 🛡️ **Clear Error Handling** - Failures propagate properly
- 🚫 **No Thread Leaks** - Guaranteed resource management
- 📊 **Better Observability** - Clear task hierarchy
- ✨ **Simplified Code** - Less boilerplate than CompletableFuture

**Implementation Priority**: 
- Virtual Threads: HIGH - Immediate performance gains (Week 1-4)
- Structured Concurrency: MEDIUM - Better concurrency patterns (Q2 2026)

📖 See [VIRTUAL_THREADS_IMPLEMENTATION.md](VIRTUAL_THREADS_IMPLEMENTATION.md) for complete guide  
📖 See [TODO_ROADMAP.md](TODO_ROADMAP.md#21-virtual-threads-project-loom-implementation--new) for roadmap

---

## ⚡ Quick Start

### Prerequisites
- **Java 25** JDK
- **Python 3.12** (for ML service)
- **PostgreSQL 16**
- **MinIO** or AWS S3
- **FFmpeg** (for video processing)
- **Docker** (optional, recommended)

### Docker Compose (Recommended)

```bash
docker-compose up -d
docker-compose ps
docker-compose logs -f
```

### Manual Start

```bash
cd eureka-server
mvnw spring-boot:run

cd api-gateway
mvnw spring-boot:run

cd auth-service
mvnw spring-boot:run

cd user-service
mvnw spring-boot:run

cd media-service
mvnw spring-boot:run

cd feed-service
mvnw spring-boot:run

cd ml-model
pip install -r requirements.txt
python main.py

cd messaging-service
mvnw spring-boot:run
```

---

## 🧩 IDE Setup: External Libraries (Maven + Python)

To make IntelliJ IDEA list all dependencies under External Libraries and recognize each service as a module:

1) Prefetch dependencies and set up Python venv

```bash
# from repo root
chmod +x scripts/setup-external-libs.sh
scripts/setup-external-libs.sh        # add --sources to download sources/javadocs
```

2) Import as a single Maven project (recommended)
- File > Open > select `pom.xml` at the repo root (the aggregator POM)
- Choose "Open as Project"; IntelliJ will create modules for each service automatically
- In the Maven tool window, enable Auto-Reload (optional)

Alternative: Attach POMs manually
- View > Tool Windows > Maven > + (Attach Maven Project) > add each module's pom.xml

3) Configure Python interpreter for ml-model
- Settings (Ctrl+Alt+S) > Python Interpreter > gear > Add > Existing env
- Select `ml-model/.venv/bin/python` and Apply

Verification:
- Maven: In the Maven tool window, each module shows Dependencies; External Libraries populates
- Python: External Libraries lists the venv site-packages for ml-model

If modules still don't appear:
- Right-click the project root > Add Framework Support… > ensure Maven is detected, or
- Maven tool window > Reimport All Maven Projects, or
- File > Invalidate Caches / Restart…

Note: Ensure the Python plugin is enabled in IntelliJ IDEA (Ultimate) or use PyCharm for full Python support.

---

## 🛠️ Technology Stack

### Backend Services
- **Java 25** with Spring Boot 3.4
- **Spring Cloud Gateway** for API routing
- **Netflix Eureka** for service discovery
- **Spring Security** with JWT
- **Spring Data JPA** with PostgreSQL
- **WebSocket** for real-time features

### ML & AI
- **Python 3.12** with FastAPI
- **PyTorch** for deep learning
- **scikit-learn** for ML utilities
- **NumPy** & **Pandas** for data processing

### Storage & Cache
- **PostgreSQL 16** for structured data
- **MongoDB** for messaging
- **MinIO/S3** for media storage
- **FFmpeg** for video processing

### DevOps
- **Docker** & **Docker Compose**
- **Maven** for build management
- **Git** for version control

---

## 📚 API Endpoints

### Authentication
```
POST   /api/auth/register
POST   /api/auth/login
POST   /api/auth/refresh
```

### Users
```
GET    /api/users/me
PUT    /api/users/me
GET    /api/users/{id}
```

### Media (Reels)
```
POST   /api/media/reels
GET    /api/media/reels
GET    /api/media/reels/{id}
DELETE /api/media/reels/{id}
```

### Feed
```
GET    /api/feed
POST   /api/feed/interactions
```

### Messaging
```
GET    /api/messaging/conversations
POST   /api/messaging/conversations
GET    /api/messaging/conversations/{id}
POST   /api/messaging/conversations/{id}
```

---

## 🎯 Key Features

### Current Implementation
- ✅ User registration and authentication (JWT + WebAuthn)
- ✅ Video upload with thumbnail generation
- ✅ S3-compatible cloud storage
- ✅ AI-powered feed ranking
- ✅ Service discovery with Eureka
- ✅ API Gateway with load balancing
- ✅ Direct messaging system
- ✅ Real-time notifications (WebSocket)

### Architecture Highlights
- **Domain-Driven Design (DDD)** for clean architecture
- **Event-driven patterns** for loose coupling
- **Microservices** for scalability
- **Cloud-native** design principles
- **Production-ready** error handling and logging

---

## 🔮 Future Roadmap

See **[TODO_ROADMAP.md](TODO_ROADMAP.md)** for the complete plan. Key upcoming features:

### Critical Priority
- 💬 **Comments System** - Nested comments with reactions
- 👥 **Social Graph** - Follow/unfollow functionality
- 🔔 **Notifications Service** - Push & in-app notifications
- 🔍 **Search Service** - Content and user search

### High Priority
- 📊 **Analytics Service** - User insights and metrics
- 📖 **Stories Feature** - 24-hour ephemeral content
- 🛡️ **Content Moderation** - AI-powered moderation
- 🎯 **Enhanced ML** - Improved recommendation algorithms

### Infrastructure
- 📨 **Message Queue** - Kafka for event streaming
- 🚀 **Redis Cache** - Performance optimization
- ☁️ **Kubernetes** - Container orchestration
- 📈 **Monitoring** - Prometheus & Grafana

---

## 📂 Project Structure

```
social-backend/
├── api-gateway/
├── eureka-server/
├── auth-service/
├── user-service/
├── media-service/
├── feed-service/
├── ml-model/
├── messaging-service/
├── content-generator-testing/
├── content-viewer-testing/
├── docs/
└── docker-compose.yml
```

---

## 🧪 Testing

### End-to-End Testing
```bash
cd content-generator-testing
mvnw spring-boot:run

cd content-viewer-testing
mvnw spring-boot:run
```

### API Testing
Import Postman collections from each service's `postman/` directory.

---

## 🔐 Configuration

### Environment Variables

```bash
DATABASE_URL=jdbc:postgresql://localhost:5432/socialdb
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=your_password

S3_ENDPOINT=http://localhost:9000
S3_ACCESS_KEY=minioadmin
S3_SECRET_KEY=minioadmin
S3_BUCKET_NAME=reels

JWT_SECRET=your-secret-key-change-in-production
JWT_EXPIRATION=86400000

EUREKA_SERVER_URL=http://localhost:8761/eureka/
```

See **[docs/CREDENTIALS.md](docs/CREDENTIALS.md)** for default development credentials.

---

## 📖 Documentation

### Current State
- **[README.md](README.md)** - This file
- **Service READMEs** - Each service has its own README
- **[docs/CREDENTIALS.md](docs/CREDENTIALS.md)** - Access credentials

### Container Orchestration ⭐ NEW
- **[CONTAINER_ORCHESTRATION_ROADMAP.md](CONTAINER_ORCHESTRATION_ROADMAP.md)** - Complete Docker → Podman → Kubernetes strategy
- **[CONTAINER_ORCHESTRATION_QUICK_START.md](CONTAINER_ORCHESTRATION_QUICK_START.md)** - Quick reference guide
- **[DOCKER_README.md](DOCKER_README.md)** - Current Docker setup
- **[helm/social-backend/](helm/social-backend/)** - Kubernetes Helm charts

### Future Plans
- **[TODO_ROADMAP.md](TODO_ROADMAP.md)** - Complete feature roadmap
- **[docs/FUTURE_ARCHITECTURE_INDEX.md](docs/FUTURE_ARCHITECTURE_INDEX.md)** - Future architecture plans
- **[docs/future-architecture.mmd](docs/future-architecture.mmd)** - Architecture diagrams

---

## 🤝 Contributing

This is a college/learning project. Contributions are welcome!

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request

---

## 📄 License

This project is for educational purposes.

---

## 🆘 Support

- Check service-specific READMEs for detailed documentation
- Review the TODO_ROADMAP.md for planned features
- Examine the docs/ folder for architecture guides

---

**Built with ❤️ using modern microservices architecture**
