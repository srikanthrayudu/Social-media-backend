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

### Service Documentation
- api-gateway/README.md
- media-service/README.md
- feed-service/README.md
- ml-model/README.md (includes architecture diagram at ml-model/flow.mmd)
- content-generator-testing/README.md
- content-viewer-testing/README.md

### Testing & Setup
- TESTING_SERVICES_GATEWAY_GUIDE.md
- docs/COMPLETE_SETUP_STATUS.md
- docs/DOCKER_RUN_GUIDE.md

### Planning & Development
- TODO_ROADMAP.md (Comprehensive future development roadmap)
- DEVELOPMENT_CHECKLIST.md (Quick reference checklist for development)

### College Project / Demo
- MVP_COLLEGE_PROJECT.md (Complete MVP guide for college project demo)
- docs/PRESENTATION_GUIDE.md (15-minute presentation outline and talking points)

