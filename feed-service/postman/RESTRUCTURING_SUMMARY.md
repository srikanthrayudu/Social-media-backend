# Feed Service - Clean Architecture Restructuring

## Date: October 27, 2025

## Overview
The feed-service has been restructured following Clean Architecture principles with clear separation of concerns across three main layers: **Domain**, **Application**, and **Infrastructure**.

## New Directory Structure

```
feed-service/
├── application/                         # 💡 Application (use cases / orchestration)
│   ├── feed/
│   │   ├── FeedService.java             # Core feed orchestration
│   │   ├── FeedAssembler.java           # Splits reels into category boxes
│   │   └── FeedRankingService.java      # Ranking & merging strategies
│   ├── interaction/
│   │   └── InteractionService.java      # Handles user interactions
│   ├── recommendation/
│   │   ├── RecommendationService.java   # Recommendation logic
│   │   └── MLModelClient.java           # ML service integration
│   ├── analytics/                       # (Reserved for future)
│   ├── cache/                           # (Reserved for future)
│   ├── dto/
│   │   ├── ReelDto.java                 # API response DTO
│   │   ├── ReelMapper.java              # Domain to DTO mapper
│   │   ├── InteractionRequest.java      # Interaction request DTO
│   │   └── CategoryWeightsUpdateRequest.java
│   └── controller/
│       └── FeedController.java          # REST API endpoints
│
├── domain/                              # 🧠 Domain (business logic, core models)
│   ├── content/
│   │   ├── Reel.java                    # Core reel entity
│   │   └── MediaType.java               # Media type enum
│   ├── interaction/
│   │   └── InteractionType.java         # Interaction types enum
│   ├── feed/
│   │   └── BoxParams.java               # Ranking box parameters
│   ├── analytics/                       # (Reserved for future)
│   └── repository/                      # (Reserved for future - interfaces)
│
├── infrastructure/                      # ⚙️ Infrastructure (DB, config, integration)
│   ├── persistence/                     # (Reserved for JPA implementations)
│   ├── external/
│   │   ├── UserServiceClient.java       # User service HTTP client
│   │   └── MediaServiceClient.java      # Media service HTTP client
│   ├── cache/
│   │   └── CategoryWeightsStore.java    # In-memory weight cache
│   ├── config/
│   │   └── WebClientConfig.java         # WebClient bean configuration
│   ├── event/                           # (Reserved for event publishing)
│   └── exception/
│       └── GlobalExceptionHandler.java  # Centralized error handling
│
└── FeedServiceApplication.java          # Spring Boot entry point
```

## Layer Responsibilities

### 1. **Domain Layer** (`domain/`)
- Contains **pure business models** and **domain logic**
- No dependencies on frameworks or external services
- Represents the core business entities and rules
- **Classes:**
  - `Reel`: Core entity representing a video/reel
  - `BoxParams`: Ranking parameters for category boxes
  - `InteractionType`: Types of user interactions (VIEW, LIKE, SHARE, etc.)
  - `MediaType`: Types of media content

### 2. **Application Layer** (`application/`)
- Contains **use cases** and **application services**
- Orchestrates domain objects and infrastructure services
- Defines DTOs for API contracts
- Implements REST controllers
- **Key Services:**
  - `FeedService`: Main orchestrator for feed generation
  - `FeedAssembler`: Splits content into category-based boxes
  - `FeedRankingService`: Implements ranking and merging algorithms
  - `RecommendationService`: Handles recommendation logic
  - `InteractionService`: Processes user interactions
  - `MLModelClient`: Integrates with Python ML service

### 3. **Infrastructure Layer** (`infrastructure/`)
- Contains **technical implementation details**
- Database access, external API clients, caching, configuration
- Framework-specific code (Spring, WebClient, etc.)
- **Key Components:**
  - `UserServiceClient`: Fetches user preferences from user-service
  - `MediaServiceClient`: Fetches media content from media-service
  - `CategoryWeightsStore`: In-memory cache for user preferences
  - `WebClientConfig`: HTTP client configuration
  - `GlobalExceptionHandler`: Centralized error handling

## Migration Mapping

### Old Structure → New Structure

| Old Location | New Location |
|-------------|--------------|
| `model/Reel.java` | `domain/content/Reel.java` |
| `model/BoxParams.java` | `domain/feed/BoxParams.java` |
| `dto/InteractionType.java` | `domain/interaction/InteractionType.java` |
| `dto/ReelDto.java` | `application/dto/ReelDto.java` |
| `dto/ReelMapper.java` | `application/dto/ReelMapper.java` |
| `dto/InteractionRequest.java` | `application/dto/InteractionRequest.java` |
| `dto/CategoryWeightsUpdateRequest.java` | `application/dto/CategoryWeightsUpdateRequest.java` |
| `service/FeedOrchestratorService.java` | `application/feed/FeedService.java` |
| `service/CategoryBoxManager.java` | `application/feed/FeedAssembler.java` |
| `service/PythonMLClient.java` | `application/recommendation/MLModelClient.java` |
| `service/UserServiceClient.java` | `infrastructure/external/UserServiceClient.java` |
| `service/MediaServiceClient.java` | `infrastructure/external/MediaServiceClient.java` |
| `service/CategoryWeightsStore.java` | `infrastructure/cache/CategoryWeightsStore.java` |
| `config/WebClientConfig.java` | `infrastructure/config/WebClientConfig.java` |
| `controller/FeedController.java` | `application/controller/FeedController.java` |
| `controller/GlobalExceptionHandler.java` | `infrastructure/exception/GlobalExceptionHandler.java` |

## Key Changes

### 1. **FeedOrchestratorService → FeedService**
- Renamed for clarity and moved to `application/feed/`
- Split weighted merge logic into separate `FeedRankingService`
- Split box management into `FeedAssembler`

### 2. **CategoryBoxManager → FeedAssembler**
- Better name reflecting its responsibility
- Focuses on assembling and splitting feed items

### 3. **Service Clients**
- Moved from `service/` to `infrastructure/external/`
- Clear indication these are integration points

### 4. **DTOs**
- Moved from root `dto/` to `application/dto/`
- DTOs are application-layer concerns

### 5. **Domain Models**
- Separated pure domain models into `domain/` layer
- No Spring or framework dependencies

## Benefits

1. **Clear Separation of Concerns**: Each layer has distinct responsibilities
2. **Testability**: Domain logic can be tested independently
3. **Maintainability**: Easy to locate and modify specific functionality
4. **Scalability**: New features can be added with clear placement guidelines
5. **Framework Independence**: Domain layer is free from framework dependencies

## Next Steps

### Immediate
1. Delete old files from previous structure (`model/`, `service/`, `dto/`, `config/`, `controller/`)
2. Run Maven clean compile to verify all imports are resolved
3. Run existing tests to ensure functionality is preserved

### Future Enhancements
1. **Persistence Layer**: Add JPA repositories in `infrastructure/persistence/`
2. **Event System**: Implement event publishing in `infrastructure/event/`
3. **Analytics**: Add analytics services in `application/analytics/`
4. **Caching**: Implement Redis-based caching in `infrastructure/cache/`

## Testing Strategy

- **Domain Layer**: Pure unit tests, no mocks needed
- **Application Layer**: Unit tests with mocked infrastructure
- **Infrastructure Layer**: Integration tests with actual external services or test containers

## Notes

- Old structure files should be removed after verification
- All imports have been updated to reflect new package structure
- Maven/Gradle build files remain unchanged
- Spring Boot auto-scanning will detect components in new locations

