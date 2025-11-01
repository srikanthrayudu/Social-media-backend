# social-backend

Monorepo for the social app backend services.

Modules:
- api-gateway: Spring Cloud Gateway (and optional Eureka Server)
- auth-service: Authentication service (see module README if present)
- user-service: User management and profiles
- media-service: Short-video uploads to S3 with ffmpeg thumbnailing
- feed-service: Ranked feed orchestration with optional Python ML ranking
- ml-model: FastAPI + PyTorch ranking service (see module readme and flow.mmd)
- content-generator-testing: Testing client for generating content
- content-viewer-testing: Testing client for consuming content

## Quick start (Windows cmd.exe)
Prerequisites per service:
- Common: JDK 25, Maven Wrapper
- media-service: PostgreSQL, S3/MinIO, ffmpeg+ffprobe
- feed-service: optional Python ML service at http://localhost:5000 (fallback exists)
- ml-model: Python 3.12, PyTorch CPU, FastAPI/uvicorn

Run each service in separate terminals:

```
cd api-gateway && mvnw.cmd spring-boot:run
```

```
cd media-service && mvnw.cmd spring-boot:run
```

```
cd feed-service && mvnw.cmd spring-boot:run
```

auth-service may require its own configuration; consult its README if available.

## Testing Services

Two dedicated testing services are included for integration testing:

### Quick Test Commands
```cmd
# Test through API Gateway
test-generator-gateway.bat    # Generate random content via gateway
test-viewer-gateway.bat        # View content and post interactions via gateway
test-e2e-gateway.bat          # Complete end-to-end test
```

### content-generator-testing
- Generates and uploads random reels to media-service
- Can route directly or through API Gateway
- Run with: `cd content-generator-testing && mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=gateway`
- See [content-generator-testing/README.md](content-generator-testing/README.md)

### content-viewer-testing
- Fetches feeds and posts interactions to feed-service
- Simulates end-user content consumption behavior
- Can route directly or through API Gateway
- Run with: `cd content-viewer-testing && mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=gateway`
- See [content-viewer-testing/README.md](content-viewer-testing/README.md)

**For detailed testing guide:** [TESTING_SERVICES_GATEWAY_GUIDE.md](docs/TESTING_SERVICES_GATEWAY_GUIDE.md)

## System overview
- API Gateway fronts the backend services. Define routes (see `api-gateway/README.md`).
- Feed Service provides GET /feed and optionally calls an external Python ML service.
- Media Service exposes /media/reels for multipart uploads, stores media to S3, and uses ffmpeg for thumbnails.
- ML Model service exposes /health and /rank for scoring candidates.

Open `system.mmd` for a Mermaid diagram of the overall flow.

For an end-to-end GET /feed request path across services, open `feed-e2e.mmd`.

## Frontend Integration

🎨 **Building a React Frontend?**

This project uses **Feature-Sliced Design (FSD)** - a modern, DDD-inspired architecture for frontend applications that aligns perfectly with our microservices backend.

### 📚 Complete FSD Documentation

**Quick Start** (Choose your path):
- [FSD_VISUAL_GUIDE.md](frontend-docs/FSD_VISUAL_GUIDE.md) - 🎨 **Visual diagrams and flowcharts** (Start here if you're a visual learner!)
- [FSD_QUICK_REFERENCE.md](frontend-docs/FSD_QUICK_REFERENCE.md) - 📋 **One-page reference** with all FSD concepts
- [REACT_QUICK_START.md](frontend-docs/REACT_QUICK_START.md) - ⚡ **5-minute setup** with TypeScript and working code

**Deep Dive**:
- [FRONTEND_ARCHITECTURE_GUIDE.md](frontend-docs/FRONTEND_ARCHITECTURE_GUIDE.md) - 🏗️ **Complete architecture guide** with detailed examples
- [FRONTEND_INTEGRATION_GUIDE.md](frontend-docs/FRONTEND_INTEGRATION_GUIDE.md) - 🔌 **API integration** details and backend connection
- [FRONTEND_FSD_MIGRATION_SUMMARY.md](frontend-docs/FRONTEND_FSD_MIGRATION_SUMMARY.md) - 📝 **Migration summary** and checklist

### 🏗️ FSD 6-Layer Architecture

```
🔴 app       - Application initialization, routing, providers
🟠 pages     - Full-page route components  
🟡 widgets   - Complex composite UI blocks (header, sidebar, feed)
🟢 features  - User interactions (login, like, upload, comment)
🔵 entities  - Business entities (user, reel, comment)
🟣 shared    - Reusable utilities and UI kit
```

### ✨ Why Feature-Sliced Design?

- **🏗️ DDD-Aligned**: Matches backend microservices architecture
- **📦 Modular**: Isolated features, easy to add/remove
- **👥 Team-Friendly**: Multiple developers can work without conflicts
- **🧪 Testable**: Each layer independently tested
- **📈 Scalable**: Grows with your application
- **🎯 Clear Boundaries**: Each layer has specific responsibilities

## Future Development

📋 **Planning Your Next Sprint?** Check these resources:
- [TODO_ROADMAP.md](TODO_ROADMAP.md) - Comprehensive roadmap with 35+ features and microservices
- [DEVELOPMENT_CHECKLIST.md](DEVELOPMENT_CHECKLIST.md) - Quick reference checklist and sprint planning template
- [docs/future-architecture.mmd](docs/future-architecture.mmd) - Visual architecture diagram (current vs future)

🎓 **Preparing for College Project Demo?**
- [MVP_COLLEGE_PROJECT.md](MVP_COLLEGE_PROJECT.md) - Complete MVP guide, demo script, and Q&A preparation
- [docs/PRESENTATION_GUIDE.md](docs/PRESENTATION_GUIDE.md) - 15-minute presentation outline with slides and talking points

**Priority Focus Areas:**
1. 🔴 **Critical**: Comments, Following System, Direct Messaging, Notifications, Search
2. 🟡 **Important**: Analytics, Stories, Content Moderation, Enhanced ML Recommendations
3. 🔧 **Infrastructure**: Message Queue (Kafka), Redis Cache, Kubernetes, Monitoring Stack

## Links

**📖 [Documentation Quick Start](DOCS_QUICKSTART.md)** - "I want to..." guide for fast navigation  
**📚 [Complete Documentation Index](docs/DOCUMENTATION_INDEX.md)** - All documentation organized by topic and audience

### 🚀 Getting Started
- **[SETUP.md](SETUP.md)** - Complete setup guide (Docker & manual)
- **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)** - System architecture & DDD design
- **[docs/AI_FEATURES_GUIDE.md](docs/AI_FEATURES_GUIDE.md)** - 🤖 AI/ML features & integration
- **[DEMO_DAY_CHEAT_SHEET.md](DEMO_DAY_CHEAT_SHEET.md)** - Quick reference for demos

### 📚 Service Documentation
- [api-gateway/README.md](api-gateway/README.md)
- [media-service/README.md](media-service/README.md)
- [feed-service/README.md](feed-service/README.md)
- [ml-model/README.md](ml-model/README.md)
- [content-generator-testing/README.md](content-generator-testing/README.md)
- [content-viewer-testing/README.md](content-viewer-testing/README.md)

### 🧪 Testing
- [docs/TESTING_SERVICES_GATEWAY_GUIDE.md](docs/TESTING_SERVICES_GATEWAY_GUIDE.md) - Complete testing guide
- [docs/MICROSERVICES_COMMUNICATION.md](docs/MICROSERVICES_COMMUNICATION.md) - Service communication

### 📋 Planning & Development
- **[TODO_ROADMAP.md](TODO_ROADMAP.md)** - Comprehensive future development roadmap
- **[DEVELOPMENT_CHECKLIST.md](DEVELOPMENT_CHECKLIST.md)** - Quick reference checklist

### 🎓 College Project / Demo
- **[MVP_COLLEGE_PROJECT.md](MVP_COLLEGE_PROJECT.md)** - Complete MVP guide for demo
- **[docs/PRESENTATION_GUIDE.md](docs/PRESENTATION_GUIDE.md)** - 15-minute presentation outline

### 🎨 Frontend Integration
- **[frontend-docs/REACT_QUICK_START.md](frontend-docs/REACT_QUICK_START.md)** - 5-minute React setup
- **[frontend-docs/FRONTEND_ARCHITECTURE_GUIDE.md](frontend-docs/FRONTEND_ARCHITECTURE_GUIDE.md)** - Complete FSD guide
- **[frontend-docs/FSD_QUICK_REFERENCE.md](frontend-docs/FSD_QUICK_REFERENCE.md)** - One-page FSD reference
- **[frontend-docs/FSD_VISUAL_GUIDE.md](frontend-docs/FSD_VISUAL_GUIDE.md)** - Visual diagrams

