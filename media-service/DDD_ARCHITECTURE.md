# Domain-Driven Design (DDD) Architecture - Media Service

## Overview
The Media Service has been refactored to follow Domain-Driven Design (DDD) principles with clean architecture layers.

## Architecture Layers

### 1. Domain Layer (`domain/`)
**Core business logic - Framework independent**

#### Aggregates (`domain/model/`)
- **ReelAggregate** - Aggregate root representing a media reel with all business logic
  - Factory methods for creation (`createNew()`)
  - Business methods (`markAsReady()`, `recordView()`, `recordLike()`, etc.)
  - Invariant validation
  
#### Value Objects (`domain/model/`)
- **CreatorInfo** - Encapsulates creator information
- **MediaMetadata** - Encapsulates media metadata (title, description, tags, etc.)
- **MediaUrls** - Encapsulates media and thumbnail URLs
- **InteractionStats** - Encapsulates engagement statistics
- **ProcessingStatus** - Enum for reel status

#### Domain Services (`domain/service/`)
- **ReelDomainService** - Domain logic that doesn't fit in a single aggregate
  - `calculateEngagementScore()` - Calculates engagement metrics
  - `isValidForPublishing()` - Validates reel readiness

#### Repository Interfaces (`domain/repository/`)
- **IReelRepository** - Domain repository contract (implemented by infrastructure)

### 2. Application Layer (`application/`)
**Use cases and orchestration**

#### Application Services (`application/service/`)
- **ReelApplicationService** - Orchestrates use cases
  - `uploadReel()` - Upload reel use case
  - `getReelById()` - Retrieve reel use case
  - `listReels()` - List reels use case
  - `recordInteraction()` - Record interaction use case
  - `autoGenerateReels()` - Generate demo data use case

#### DTOs (`application/dto/`)
- **ReelResponse** - Response DTO for API
- **UploadReelCommand** - Command DTO for upload
- **RecordInteractionCommand** - Command DTO for interactions

#### Mappers (`application/mapper/`)
- **ReelApplicationMapper** - Maps domain models to DTOs

### 3. Infrastructure Layer (`infrastructure/`)
**External concerns - Database, Storage, etc.**

#### Persistence (`infrastructure/persistence/`)
- **ReelJpaRepository** - JPA repository interface
- **ReelRepositoryImpl** - Implementation of domain repository interface

#### Storage (`infrastructure/storage/`)
- **IStorageService** - Storage service interface
- **S3StorageServiceImpl** - S3 storage implementation
- **IThumbnailService** - Thumbnail service interface
- **ThumbnailServiceImpl** - FFmpeg thumbnail implementation

### 4. Presentation Layer (`controller/`)
**API endpoints**

- **MediaController** - REST API endpoints
  - Depends only on Application Service
  - Handles HTTP concerns
  - Maps requests to commands

## Key DDD Patterns Applied

### 1. Aggregate Pattern
- **ReelAggregate** is the aggregate root
- Encapsulates all business logic
- Controls access to internal entities and value objects
- Enforces invariants

### 2. Value Objects
- Immutable objects that represent concepts
- No identity, defined by their values
- Examples: MediaMetadata, MediaUrls, InteractionStats

### 3. Repository Pattern
- Domain interface, infrastructure implementation
- Provides collection-like access to aggregates
- Abstracts persistence details from domain

### 4. Domain Services
- Business logic that doesn't naturally fit in an entity
- Operates on multiple aggregates or external data

### 5. Application Services
- Orchestrate use cases
- Coordinate between domain, infrastructure
- Transaction boundaries

### 6. Dependency Inversion
- Domain layer has no dependencies
- All layers depend on abstractions (interfaces)
- Infrastructure implements domain interfaces

## Benefits

1. **Separation of Concerns** - Each layer has clear responsibilities
2. **Testability** - Domain logic can be tested without frameworks
3. **Maintainability** - Changes in one layer don't affect others
4. **Business Logic Clarity** - Domain model expresses business rules explicitly
5. **Flexibility** - Easy to swap infrastructure implementations
6. **Scalability** - Clear boundaries for future growth

## Package Structure

```
com.pm.mediaservice/
├── domain/
│   ├── model/
│   │   ├── ReelAggregate.java
│   │   ├── ProcessingStatus.java
│   │   ├── CreatorInfo.java
│   │   ├── MediaMetadata.java
│   │   ├── MediaUrls.java
│   │   └── InteractionStats.java
│   ├── repository/
│   │   └── IReelRepository.java
│   └── service/
│       └── ReelDomainService.java
├── application/
│   ├── service/
│   │   └── ReelApplicationService.java
│   ├── dto/
│   │   ├── ReelResponse.java
│   │   ├── UploadReelCommand.java
│   │   └── RecordInteractionCommand.java
│   └── mapper/
│       └── ReelApplicationMapper.java
├── infrastructure/
│   ├── persistence/
│   │   ├── ReelJpaRepository.java
│   │   └── ReelRepositoryImpl.java
│   └── storage/
│       ├── IStorageService.java
│       ├── S3StorageServiceImpl.java
│       ├── IThumbnailService.java
│       └── ThumbnailServiceImpl.java
├── controller/
│   └── MediaController.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   └── NotFoundException.java
├── health/
│   └── MediaHealthIndicator.java
└── MediaServiceApplication.java
```

## Dependencies Flow

```
Presentation Layer (Controller)
        ↓
Application Layer (Use Cases)
        ↓
Domain Layer (Business Logic)
        ↑
Infrastructure Layer (Implementations)
```

## Example Flow: Upload Reel

1. **Controller** receives HTTP request with file and metadata
2. **Controller** creates `UploadReelCommand` DTO
3. **Application Service** receives command and file
4. **Application Service** calls domain factory `ReelAggregate.createNew()`
5. **Domain Aggregate** validates business rules
6. **Application Service** saves initial state via repository
7. **Application Service** uses infrastructure services (storage, thumbnail)
8. **Application Service** calls domain method `reel.markAsReady()`
9. **Domain Aggregate** updates its state
10. **Application Service** saves updated state via repository
11. **Application Service** maps aggregate to `ReelResponse` DTO
12. **Controller** returns HTTP response

## Testing Strategy

- **Unit Tests** - Test domain logic in isolation (no frameworks)
- **Integration Tests** - Test application services with real repositories
- **API Tests** - Test controllers with full Spring context

## Migration Notes

The old structure has been preserved but the new DDD structure should be used:
- Old `model/Reel.java` → New `domain/model/ReelAggregate.java`
- Old `service/MediaService.java` → New `application/service/ReelApplicationService.java`
- Old `repository/ReelRepository.java` → New `infrastructure/persistence/ReelJpaRepository.java`
- Old `storage/*` → New `infrastructure/storage/*`

