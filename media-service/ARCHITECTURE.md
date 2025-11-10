# Media Service - Architecture Documentation

## Overview

The Media Service is responsible for managing video content (reels) in the social media platform. It handles video uploads, thumbnail generation, metadata management, and interaction tracking. The service follows **Domain-Driven Design (DDD)** and **Clean Architecture** principles.

## Architecture Pattern

### Clean Architecture Layers

```
┌─────────────────────────────────────────────────────────────┐
│                    Presentation Layer                       │
│                  (Controllers/API/REST)                     │
│                     MediaController                         │
└──────────────────────┬──────────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────────┐
│                   Application Layer                         │
│              (Use Cases/Orchestration)                      │
│          ReelApplicationService + DTOs/Mappers              │
└──────────────────────┬──────────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────────┐
│                     Domain Layer                            │
│               (Business Logic/Entities)                     │
│    ReelAggregate + Value Objects + Domain Services          │
└──────────────────────┬──────────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────────┐
│                  Infrastructure Layer                       │
│         (Persistence/Storage/External Systems)              │
│   JPA Repositories + Storage Services + Health Checks       │
└─────────────────────────────────────────────────────────────┘
```

## Domain Model

### Aggregate Root: ReelAggregate

The `ReelAggregate` is the core domain entity representing a video reel. It encapsulates:

- **CreatorInfo**: Information about the content creator
- **MediaMetadata**: Title, description, hashtags, tags, categories, duration
- **MediaUrls**: URLs for video and thumbnail
- **InteractionStats**: Views, likes, shares, engagement score
- **ProcessingStatus**: Upload lifecycle (UPLOADING → READY/FAILED)

### Value Objects

1. **CreatorInfo** - Immutable creator identification
2. **MediaMetadata** - Content descriptive information
3. **MediaUrls** - Media location references
4. **InteractionStats** - Engagement metrics

### Enumerations

- **ProcessingStatus**: `UPLOADING`, `READY`, `FAILED`

## Layer Responsibilities

### 1. Presentation Layer (`presentation/`)

**Purpose**: HTTP API endpoints and request/response handling

- `MediaController`: REST endpoints for reel operations
  - `POST /media/reels` - Upload new reel
  - `GET /media/reels/{id}` - Get reel by ID
  - `GET /media/reels` - List reels (with filters)
  - `POST /media/reels/{id}/interaction` - Record interaction
  - `POST /media/reels/autogen` - Generate demo data

**Key Features**:
- OpenAPI/Swagger documentation
- Input validation
- Multipart file upload handling
- Pagination support

### 2. Application Layer (`application/`)

**Purpose**: Orchestrate use cases, coordinate domain and infrastructure

**Components**:

#### ReelApplicationService
Coordinates business workflows:
- Upload workflow: File handling → Domain creation → Storage → Thumbnail generation
- Query operations: Fetch by ID, list with filters
- Interaction recording: Update statistics
- Auto-generation: Create demo content

#### DTOs (Data Transfer Objects)
- `UploadReelCommand` - Upload request
- `RecordInteractionCommand` - Interaction event
- `ReelResponse` - API response representation

#### Mappers
- `ReelApplicationMapper` - Convert between domain models and DTOs

### 3. Domain Layer (`domain/`)

**Purpose**: Core business logic and rules

**Components**:

#### ReelAggregate (Aggregate Root)
Business methods:
- `createNew()` - Factory method for new reels
- `markAsReady()` - Complete processing
- `markAsFailed()` - Handle failures
- `recordView()`, `recordLike()`, `recordShare()` - Track interactions
- `updateScore()` - Update engagement metrics

#### ReelDomainService
Cross-aggregate business logic:
- `calculateEngagementScore()` - Scoring algorithm
- `isValidForPublishing()` - Content validation

#### IReelRepository
Domain interface for persistence (implemented in infrastructure)

### 4. Infrastructure Layer (`infrastructure/`)

**Purpose**: Technical concerns and external system integration

**Components**:

#### Persistence
- `ReelJpaRepository` - Spring Data JPA interface
- `ReelRepositoryImpl` - Repository implementation

#### Storage Services
- `IStorageService` - Storage abstraction
- `LocalStorageServiceImpl` - Local filesystem storage
- `S3StorageServiceImpl` - AWS S3 storage
- `IThumbnailService` - Thumbnail generation
- `ThumbnailServiceImpl` - FFmpeg-based thumbnail creation

#### Exception Handling
- `GlobalExceptionHandler` - Centralized error handling
- `NotFoundException` - Domain exception

#### Health Checks
- `MediaHealthIndicator` - Service health monitoring

## Key Design Patterns

### 1. **Aggregate Pattern**
- `ReelAggregate` is the transaction boundary
- Maintains consistency within the aggregate
- All state changes go through the aggregate root

### 2. **Repository Pattern**
- `IReelRepository` interface in domain layer
- Implementation in infrastructure layer
- Abstracts data access concerns

### 3. **Factory Pattern**
- `ReelAggregate.createNew()` ensures valid object creation
- Encapsulates creation logic

### 4. **Strategy Pattern**
- Storage service implementations (Local vs S3)
- Interchangeable storage backends

### 5. **Dependency Inversion**
- Domain defines interfaces
- Infrastructure provides implementations
- Application depends on abstractions

## Data Flow

### Upload Reel Flow

```
1. Client → POST /media/reels (multipart/form-data)
2. MediaController → validates input
3. ReelApplicationService → orchestrates workflow
4. ReelAggregate.createNew() → creates domain entity
5. Repository → saves initial state (UPLOADING)
6. StorageService → uploads video file
7. ThumbnailService → generates thumbnail
8. StorageService → uploads thumbnail
9. ReelAggregate.markAsReady() → updates status
10. Repository → saves final state (READY)
11. Mapper → converts to ReelResponse
12. MediaController → returns 201 Created
```

### Record Interaction Flow

```
1. Client → POST /media/reels/{id}/interaction?type=LIKE
2. MediaController → validates input
3. ReelApplicationService → loads aggregate
4. ReelAggregate.recordLike() → increments counter
5. ReelDomainService.calculateEngagementScore() → updates score
6. Repository → persists changes
7. MediaController → returns 202 Accepted
```

## Technology Stack

### Core Framework
- **Spring Boot 3.5.6** - Application framework
- **Spring Data JPA** - Data access
- **Spring Web** - REST API
- **Spring Cloud** - Service discovery

### Database
- **H2** (dev) / **PostgreSQL** (prod) - Relational database
- **Hibernate/JPA** - ORM

### Storage
- **AWS SDK 2.25.67** - S3 integration
- **Local Filesystem** - Development storage

### Media Processing
- **FFmpeg** - Video processing and thumbnail generation

### Documentation
- **SpringDoc OpenAPI 2.6.0** - API documentation

### Build
- **Maven** - Dependency management
- **Java 25** - Programming language

## Configuration

### Application Properties

```yaml
server:
  port: 8082

spring:
  application:
    name: media-service
  datasource:
    # Database configuration
  jpa:
    # JPA/Hibernate settings

storage:
  type: local # or s3
  local:
    base-path: ./media-storage
  s3:
    bucket: media-bucket
    region: us-east-1

ffmpeg:
  path: /usr/bin/ffmpeg # or C:\ffmpeg\bin\ffmpeg.exe
```

## Service Discovery

The media-service registers with Eureka Server for service discovery:
- Service Name: `media-service`
- Port: `8082`
- Instance ID: `media-service:8082`

## API Endpoints

### Upload Reel
```http
POST /media/reels
Content-Type: multipart/form-data

Parameters:
- file: MultipartFile (required)
- creatorId: String (required)
- title: String (required)
- description: String (optional)
- hashtags: List<String> (optional)
- tags: List<String> (optional)
- categoryBoxes: List<String> (optional)

Response: 201 Created
{
  "id": 1,
  "creatorId": "user123",
  "title": "My Video",
  "mediaUrl": "http://...",
  "thumbnailUrl": "http://...",
  "views": 0,
  "likes": 0,
  "shares": 0,
  ...
}
```

### Get Reel by ID
```http
GET /media/reels/{id}

Response: 200 OK
{
  "id": 1,
  "creatorId": "user123",
  ...
}
```

### List Reels
```http
GET /media/reels?page=0&size=20&category=tech&creatorId=user123

Response: 200 OK
[
  { "id": 1, ... },
  { "id": 2, ... }
]
```

### Record Interaction
```http
POST /media/reels/{id}/interaction?type=VIEW|LIKE|SHARE

Response: 202 Accepted
```

### Auto-Generate Demo Data
```http
POST /media/reels/autogen?count=20

Response: 200 OK
[
  { "id": 1, ... },
  ...
]
```

## Error Handling

The service uses a global exception handler that translates:
- `NotFoundException` → 404 Not Found
- `IllegalArgumentException` → 400 Bad Request
- `IllegalStateException` → 409 Conflict
- Generic `Exception` → 500 Internal Server Error

## Scalability Considerations

### Horizontal Scaling
- Stateless service design
- Multiple instances can run behind load balancer
- Shared database and storage

### Performance Optimizations
- Async thumbnail generation (can be improved)
- Pagination for list operations
- Database indexing on frequently queried fields

### Storage Strategy
- Cloud storage (S3) for production
- CDN integration for media delivery
- Thumbnail pre-generation

## Future Enhancements

1. **Async Processing**
   - Message queue for video processing
   - Webhook notifications on completion

2. **Enhanced Media Processing**
   - Video transcoding (multiple qualities)
   - Format conversion
   - Compression optimization

3. **Content Moderation**
   - AI-based content analysis
   - Automatic flagging

4. **Analytics**
   - Detailed engagement tracking
   - Viewer retention metrics
   - A/B testing support

5. **Caching**
   - Redis for popular reels
   - CDN integration

6. **Search & Discovery**
   - Elasticsearch integration
   - Full-text search
   - Recommendation engine

## Testing Strategy

### Unit Tests
- Domain logic (ReelAggregate methods)
- Domain service calculations
- Mappers

### Integration Tests
- Repository operations
- Storage service integration
- Controller endpoints

### E2E Tests
- Full upload workflow
- Interaction recording
- Error scenarios

## Monitoring & Observability

### Health Checks
- `/actuator/health` - Service health
- Storage connectivity check
- Database connectivity check

### Metrics
- Upload success/failure rates
- Processing times
- Storage usage
- API response times

### Logging
- Structured logging
- Request/response logging
- Error stack traces
- Performance metrics

## Security Considerations

### Current Implementation
- Input validation
- File type validation (in storage service)
- Size limits (Spring Boot default)

### Recommended Enhancements
- JWT authentication integration
- Rate limiting
- File content scanning
- Signed URLs for media access
- CORS configuration
- API key for inter-service communication

## Deployment

### Docker
```dockerfile
FROM openjdk:25-jdk-slim
RUN apt-get update && apt-get install -y ffmpeg
COPY target/media-service.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Environment Variables
- `SPRING_DATASOURCE_URL`
- `STORAGE_TYPE`
- `AWS_ACCESS_KEY_ID`
- `AWS_SECRET_ACCESS_KEY`
- `EUREKA_CLIENT_SERVICE_URL`

## Dependencies on Other Services

- **Eureka Server**: Service registration and discovery
- **API Gateway**: Request routing and authentication
- **User Service**: Creator information validation
- **Feed Service**: Consumption of uploaded reels

## API Gateway Integration

The service is accessed through the API Gateway:
- External: `http://gateway:8080/media/**`
- Internal: `http://media-service:8082/**`

## Database Connection

Uses Spring Data JPA with connection pooling for database access.

