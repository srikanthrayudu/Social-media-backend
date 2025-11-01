# 🏗️ Architecture Documentation

Complete architecture overview of the social-backend microservices system.

## Table of Contents
- [System Overview](#system-overview)
- [Microservices Architecture](#microservices-architecture)
- [Domain-Driven Design (DDD)](#domain-driven-design-ddd)
- [Service Communication](#service-communication)
- [Data Flow](#data-flow)

---

## System Overview

The social-backend is a microservices-based system following Domain-Driven Design principles.

### Architecture Diagram

```
                    ┌─────────────────────┐
                    │   API GATEWAY       │
                    │   Port: 8080        │
                    └──────────┬──────────┘
                               │
        ┌──────────────────────┼──────────────────────┐
        │                      │                      │
        ▼                      ▼                      ▼
   ┌─────────┐          ┌──────────┐          ┌──────────┐
   │  AUTH   │          │   FEED   │──────────▶│  MEDIA   │
   │  :8084  │          │   :8083  │          │  :8082   │
   └─────────┘          └────┬─────┘          └────┬─────┘
                             │                      │
                             ▼                      ▼
                        ┌─────────┐          ┌──────────┐
                        │ML MODEL │          │PostgreSQL│
                        │  :5000  │          │  :5432   │
                        └─────────┘          └──────────┘
                                                   ▲
                        ┌──────────┐              │
                        │  USER    │──────────────┘
                        │  :8081   │
                        └──────────┘
```

---

## Microservices Architecture

### Service Overview

| Service | Port | Technology | Purpose |
|---------|------|------------|---------|
| api-gateway | 8080 | Spring Cloud Gateway | API Gateway, routing, auth |
| auth-service | 8084 | Spring Boot | Authentication, JWT, WebAuthn |
| user-service | 8081 | Spring Boot | User profiles, preferences |
| media-service | 8082 | Spring Boot | Video upload, S3 storage, thumbnails |
| feed-service | 8083 | Spring Boot | Feed orchestration, ranking |
| ml-model | 5000 | FastAPI + PyTorch | ML-based feed ranking |

### Infrastructure Components

| Component | Port | Purpose |
|-----------|------|---------|
| PostgreSQL | 5432 | Shared relational database |
| MinIO | 9000/9001 | S3-compatible object storage |
| Docker | - | Container orchestration |

---

## Domain-Driven Design (DDD)

All Java microservices follow DDD principles with clean architecture layers.

### DDD Layers

```
┌───────────────────────────────────────┐
│  🔴 Presentation Layer (Controllers)  │  ← REST API endpoints
├───────────────────────────────────────┤
│  🟠 Application Layer (Use Cases)     │  ← Orchestration, DTOs
├───────────────────────────────────────┤
│  🟡 Domain Layer (Business Logic)     │  ← Core business rules
├───────────────────────────────────────┤
│  🔵 Infrastructure Layer (External)   │  ← DB, APIs, S3, etc.
└───────────────────────────────────────┘
```

### Layer Responsibilities

#### 1. Domain Layer (Core)
**Purpose**: Pure business logic, framework-independent

**Contains**:
- **Entities/Aggregates**: Business objects with identity (e.g., Reel, User)
- **Value Objects**: Immutable objects without identity (e.g., MediaMetadata)
- **Domain Services**: Business logic spanning multiple entities
- **Repository Interfaces**: Contracts for data access
- **Domain Events**: Business event definitions

**Rules**:
- ✅ No dependencies on other layers
- ✅ Pure Java/business logic
- ❌ No Spring annotations
- ❌ No database/external dependencies

**Example** (Media Service):
```java
// domain/model/ReelAggregate.java
public class ReelAggregate {
    private String reelId;
    private MediaMetadata metadata;
    private ProcessingStatus status;
    private InteractionStats stats;
    
    public static ReelAggregate createNew(String title, String creatorId) {
        // Factory method with business rules
        validateTitle(title);
        return new ReelAggregate(/*...*/);
    }
    
    public void markAsReady(MediaUrls urls) {
        // Business logic
        if (!this.status.canTransitionToReady()) {
            throw new InvalidStateException();
        }
        this.status = ProcessingStatus.READY;
        this.urls = urls;
    }
}
```

#### 2. Application Layer (Use Cases)
**Purpose**: Orchestrate use cases, coordinate domain objects

**Contains**:
- **Application Services**: Use case implementations
- **DTOs**: Data Transfer Objects for API
- **Mappers**: Convert between domain models and DTOs
- **Commands/Queries**: CQRS pattern support

**Rules**:
- ✅ Can use domain layer
- ✅ Orchestration logic
- ❌ No direct database access
- ❌ No external API calls

**Example** (Media Service):
```java
// application/service/ReelApplicationService.java
@Service
public class ReelApplicationService {
    private final IReelRepository reelRepository;
    private final StorageService storageService;
    
    @Transactional
    public ReelResponse uploadReel(UploadReelCommand command) {
        // 1. Create domain aggregate
        ReelAggregate reel = ReelAggregate.createNew(
            command.title(), 
            command.creatorId()
        );
        
        // 2. Upload to storage
        MediaUrls urls = storageService.upload(command.file());
        
        // 3. Update domain model
        reel.markAsReady(urls);
        
        // 4. Persist
        reelRepository.save(reel);
        
        // 5. Map to DTO
        return ReelApplicationMapper.toResponse(reel);
    }
}
```

#### 3. Infrastructure Layer (External)
**Purpose**: Handle external concerns (DB, APIs, S3, etc.)

**Contains**:
- **Repository Implementations**: JPA repositories
- **External API Clients**: WebClient, RestTemplate
- **Storage Services**: S3/MinIO integration
- **Configuration**: Spring configuration classes
- **Persistence Entities**: JPA entities

**Rules**:
- ✅ Implements domain repository interfaces
- ✅ Spring annotations allowed
- ✅ Database and external dependencies
- ❌ No business logic

**Example** (Media Service):
```java
// infrastructure/persistence/ReelJpaRepository.java
public interface ReelJpaRepository extends JpaRepository<ReelEntity, String> {
    // Spring Data JPA methods
}

// infrastructure/persistence/ReelRepositoryImpl.java
@Repository
public class ReelRepositoryImpl implements IReelRepository {
    private final ReelJpaRepository jpaRepository;
    private final ReelInfrastructureMapper mapper;
    
    @Override
    public void save(ReelAggregate aggregate) {
        ReelEntity entity = mapper.toEntity(aggregate);
        jpaRepository.save(entity);
    }
}
```

#### 4. Presentation Layer (API)
**Purpose**: Expose REST APIs

**Contains**:
- **Controllers**: REST endpoints
- **Request/Response models**: API contracts
- **Exception handlers**: Global error handling
- **API documentation**: OpenAPI/Swagger

**Rules**:
- ✅ Uses application services
- ✅ HTTP-specific concerns
- ❌ No business logic
- ❌ No direct domain access

**Example** (Media Service):
```java
// presentation/controller/MediaController.java
@RestController
@RequestMapping("/media")
public class MediaController {
    private final ReelApplicationService applicationService;
    
    @PostMapping("/reels")
    public ResponseEntity<ReelResponse> uploadReel(
        @RequestPart("file") MultipartFile file,
        @RequestPart("metadata") ReelMetadataRequest metadata
    ) {
        UploadReelCommand command = new UploadReelCommand(file, metadata);
        ReelResponse response = applicationService.uploadReel(command);
        return ResponseEntity.ok(response);
    }
}
```

---

## Service Communication

### Communication Matrix

| From Service | To Service | Purpose | Protocol | Configuration |
|-------------|-----------|---------|----------|---------------|
| API Gateway | All Services | Route requests | HTTP | application-docker.yml |
| Feed Service | User Service | Get preferences | HTTP | FEED_USER_BASE_URL |
| Feed Service | Media Service | Fetch media | HTTP | FEED_MEDIA_BASE_URL |
| Feed Service | ML Model | Rank items | HTTP | FEED_ML_BASE_URL |
| User Service | Feed Service | Notify changes | HTTP | FEED_BASE_URL |
| Media Service | MinIO | Store/retrieve | S3 API | S3_ENDPOINT |

### Service Discovery

**Current**: Static configuration via environment variables
**Future**: Spring Cloud Eureka for dynamic service discovery

### Authentication Flow

```
1. Client → API Gateway: POST /auth/login
2. API Gateway → Auth Service: Forward request
3. Auth Service: Validate credentials
4. Auth Service → API Gateway: Return JWT token
5. API Gateway → Client: Return JWT token

6. Client → API Gateway: GET /feed (with JWT header)
7. API Gateway: Validate JWT
8. API Gateway → Feed Service: Forward request
9. Feed Service: Process request
10. Feed Service → Client: Return response
```

---

## Data Flow

### Feed Generation Flow

```
User Request
    ↓
API Gateway (8080)
    ↓
Feed Service (8083)
    ├─→ User Service (8081) - Get user preferences
    ├─→ Media Service (8082) - Fetch candidate reels
    ├─→ ML Model (5000) - Rank reels
    └─→ Return ranked feed
```

### Video Upload Flow

```
User Upload
    ↓
API Gateway (8080)
    ↓
Media Service (8082)
    ├─→ PostgreSQL - Save metadata
    ├─→ MinIO/S3 - Store video file
    ├─→ ffmpeg - Generate thumbnail
    ├─→ MinIO/S3 - Store thumbnail
    └─→ Return reel URL
```

### ML Ranking Flow

```
Feed Service
    ↓
ML Model Service (5000)
    ↓
PyTorch Model
    ├─→ Load user preferences
    ├─→ Extract reel features
    ├─→ Calculate scores
    └─→ Return ranked list
```

---

## ML Model Service Architecture (Python + DDD)

The ML service also follows DDD principles with Python/FastAPI:

### Layer Structure

```
ml-model/
├── domain/                    # Domain Layer
│   ├── entities/             # Business entities (Reel)
│   ├── value_objects/        # Value objects (RankingParameters)
│   ├── repositories/         # Repository interfaces
│   └── services/             # Domain services (RankingService)
│
├── application/              # Application Layer
│   ├── use_cases/           # Use cases (RankReelsUseCase)
│   └── services/            # Application services
│
├── infrastructure/          # Infrastructure Layer
│   ├── ml/                 # PyTorch model implementation
│   └── repositories/       # Repository implementations
│
└── presentation/           # Presentation Layer
    ├── dtos/              # API DTOs
    └── api/               # FastAPI routes
```

### PyTorch Model Integration

```python
# infrastructure/ml/reelranker_model.py
class ReelRankerModel(nn.Module):
    def __init__(self, user_dim=64, reel_dim=128):
        super().__init__()
        self.user_encoder = nn.Linear(user_dim, 32)
        self.reel_encoder = nn.Linear(reel_dim, 32)
        self.scorer = nn.Linear(64, 1)
    
    def forward(self, user_features, reel_features):
        u = torch.relu(self.user_encoder(user_features))
        r = torch.relu(self.reel_encoder(reel_features))
        combined = torch.cat([u, r], dim=-1)
        return torch.sigmoid(self.scorer(combined))
```

---

## Design Patterns Used

### 1. Repository Pattern
Abstracts data access, domain layer defines interface

### 2. Factory Pattern
Domain aggregates use factory methods for creation

### 3. CQRS (Command Query Responsibility Segregation)
Separate commands (write) from queries (read)

### 4. Mapper Pattern
Convert between layers (Domain ↔ DTO ↔ Entity)

### 5. Aggregate Pattern
Domain objects with clear boundaries and consistency rules

### 6. Service Layer Pattern
Application and domain services for orchestration

---

## Technology Stack

### Backend Services
- **Java 21/25** (LTS versions)
- **Spring Boot 3.x**
- **Spring Cloud Gateway**
- **Spring Data JPA**
- **Hibernate**
- **Maven**

### ML Service
- **Python 3.12**
- **FastAPI**
- **PyTorch 2.x**
- **Pydantic**
- **Uvicorn**

### Infrastructure
- **PostgreSQL 12+**
- **MinIO** (S3-compatible)
- **Docker & Docker Compose**
- **ffmpeg/ffprobe**

### Frontend (Reference)
- **React 18+**
- **TypeScript**
- **Feature-Sliced Design (FSD)**
- **TanStack Query**
- **Zustand/Redux**

---

## Best Practices

### 1. Layer Isolation
- Each layer has clear responsibilities
- Dependencies only flow downward
- Domain layer remains pure

### 2. Ubiquitous Language
- Use business terms in code
- Match domain expert vocabulary
- Consistent naming across layers

### 3. Bounded Contexts
- Each service owns its domain
- Clear service boundaries
- No shared domain models between services

### 4. API Versioning
- Version APIs from the start
- Use URL versioning: `/api/v1/`
- Maintain backward compatibility

### 5. Error Handling
- Domain exceptions for business rules
- Application exceptions for use case errors
- Infrastructure exceptions for external failures

---

## Testing Strategy

### Unit Tests
- **Domain Layer**: Pure business logic tests
- **Application Layer**: Use case tests with mocks
- **Mocking**: External dependencies mocked

### Integration Tests
- **Repository Tests**: Database integration
- **API Tests**: Controller endpoints
- **Service Communication**: Cross-service calls

### End-to-End Tests
- Full workflow tests through API Gateway
- Use test services: content-generator-testing, content-viewer-testing

---

## Further Reading

- [SETUP.md](../SETUP.md) - Setup and installation guide
- [MICROSERVICES_COMMUNICATION.md](MICROSERVICES_COMMUNICATION.md) - Service communication details
- [TODO_ROADMAP.md](../TODO_ROADMAP.md) - Future architecture plans
- Service-specific README files in each service directory

