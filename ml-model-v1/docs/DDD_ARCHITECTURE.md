# ML Model Service v1 - DDD Architecture

## Overview

This is a Machine Learning service for ranking reels/content in a social media feed. The service is built using **Domain-Driven Design (DDD)** principles and clean architecture patterns, implemented in **Java** with **Spring Boot**.

This is the Java port of the original Python FastAPI service, maintaining the same DDD structure.

## Architecture

The application follows a layered architecture with clear separation of concerns:

```
ml-model-v1/
├── src/main/java/com/example/mlmodelv1/
│   ├── domain/                    # Domain Layer (Core Business Logic)
│   │   ├── entity/               # Business entities
│   │   │   └── Reel.java         # Reel entity with business rules
│   │   ├── valueobject/          # Immutable value objects
│   │   │   └── RankingParameters.java
│   │   ├── repository/           # Repository interfaces
│   │   │   └── RankerRepository.java
│   │   └── service/              # Domain services
│   │       └── RankingService.java
│   │
│   ├── application/              # Application Layer (Use Cases)
│   │   ├── usecase/              # Application use cases
│   │   │   └── RankReelsUseCase.java
│   │   └── service/              # Application services
│   │       └── ModelTrainingService.java
│   │
│   ├── infrastructure/           # Infrastructure Layer (External Concerns)
│   │   ├── ml/                   # ML model implementations
│   │   │   └── ReelRankerModel.java
│   │   └── repository/           # Repository implementations
│   │       └── DjlModelRepository.java
│   │
│   ├── presentation/             # Presentation Layer (API)
│   │   ├── controller/           # REST controllers
│   │   │   └── RankingController.java
│   │   ├── dto/                  # Data Transfer Objects
│   │   │   ├── RankRequest.java
│   │   │   └── RankResponse.java
│   │   ├── mapper/               # DTO <-> Domain mappers
│   │   │   └── ReelMapper.java
│   │   └── exception/            # Exception handlers
│   │       └── GlobalExceptionHandler.java
│   │
│   └── config/                   # Configuration classes
│       └── AppConfig.java
│
└── src/main/resources/
    └── application.properties    # Application configuration
```

## DDD Layers Explained

### 1. Domain Layer
**Purpose**: Contains core business logic and rules. Has no dependencies on external frameworks.

- **Entities**: Objects with identity (e.g., `Reel`)
  - Encapsulate business rules
  - Validate domain invariants
  - Contain behavior related to the entity

- **Value Objects**: Immutable objects without identity (e.g., `RankingParameters`)
  - Represent domain concepts
  - Validate their own consistency
  - Implemented as Java records

- **Domain Services**: Business logic that doesn't naturally belong to an entity
  - `RankingService`: Handles ranking operations across multiple reels

- **Repository Interfaces**: Contracts for data persistence (implementation in infrastructure layer)

### 2. Application Layer
**Purpose**: Orchestrates use cases and coordinates between domain and infrastructure.

- **Use Cases**: Application-specific business logic
  - `RankReelsUseCase`: Orchestrates the ranking workflow
  - Coordinates domain services, repositories, and infrastructure

- **Application Services**: Services that support use cases
  - `ModelTrainingService`: Handles ML model training

### 3. Infrastructure Layer
**Purpose**: Implements external concerns (databases, ML models, APIs, etc.)

- **ML Models**: DJL (Deep Java Library) neural network implementations
  - `ReelRankerModel`: Neural network for ranking using PyTorch backend

- **Repository Implementations**: Concrete implementations of repository interfaces
  - `DjlModelRepository`: Manages model persistence

### 4. Presentation Layer
**Purpose**: Handles API requests and responses.

- **Controllers**: REST endpoints using Spring Web
  - Handle HTTP requests
  - Delegate to use cases

- **DTOs**: Data structures for API contracts
  - Separate from domain entities
  - Handle JSON serialization with Jackson

- **Mappers**: Convert between DTOs and domain entities
  - Implement Anti-Corruption Layer pattern
  - Protect domain model from external changes

## Key DDD Patterns Implemented

### 1. **Entity Pattern**
```java
public class Reel {
    private final String id;
    private final String title;
    private Double score;
    
    // Business rule: Assign ranking score
    public void assignScore(double score) {
        if (score < 0 || score > 1) {
            throw new IllegalArgumentException("Score must be between 0 and 1");
        }
        this.score = score;
    }
}
```

### 2. **Value Object Pattern**
```java
// Immutable value object using Java record
public record RankingParameters(
    double viewsWeight,
    double likesWeight,
    double watchTimeWeight,
    double sharesWeight
) {
    public RankingParameters {
        // Validation in compact constructor
        if (viewsWeight < 0 || likesWeight < 0 || watchTimeWeight < 0 || sharesWeight < 0) {
            throw new IllegalArgumentException("Weights must be non-negative");
        }
    }
}
```

### 3. **Repository Pattern**
```java
public interface RankerRepository {
    void loadModel();
    void saveModel();
    double[] predict(double[][] features);
}

@Repository
public class DjlModelRepository implements RankerRepository {
    private final Predictor<float[], float[]> predictor;
    
    @Override
    public double[] predict(double[][] features) {
        // DJL implementation details
    }
}
```

### 4. **Use Case Pattern**
```java
@Service
public class RankReelsUseCase {
    private final RankerRepository rankerRepository;
    private final RankingService rankingService;
    
    public List<Reel> execute(List<Reel> reels, RankingParameters parameters) {
        // Validates input
        // Prepares features (domain logic)
        // Runs ML inference (infrastructure)
        // Returns sorted results (domain logic)
    }
}
```

### 5. **Anti-Corruption Layer Pattern**
DTOs and Mappers protect the domain model from external API changes:
```java
@RestController
public class RankingController {
    private final RankReelsUseCase rankReelsUseCase;
    
    @PostMapping("/rank")
    public RankResponse rank(@RequestBody RankRequest request) {
        // Convert to domain entities
        List<Reel> reels = ReelMapper.toDomainList(request.getReels());
        RankingParameters params = ReelMapper.toParameters(request.getBoxParams());
        
        // Use domain logic
        List<Reel> rankedReels = rankReelsUseCase.execute(reels, params);
        
        // Convert back to DTOs
        return ReelMapper.toResponse(rankedReels);
    }
}
```

## Benefits of DDD Structure

1. **Separation of Concerns**: Each layer has a single, well-defined responsibility
2. **Testability**: Domain logic can be tested without external dependencies
3. **Maintainability**: Changes are localized to specific layers
4. **Flexibility**: Easy to swap implementations (e.g., change ML framework)
5. **Domain Focus**: Business logic is explicit and well-organized
6. **Independence**: Domain layer has no framework dependencies
7. **Type Safety**: Java's strong typing catches errors at compile time

## API Endpoints

### Health Check
```
GET /health
Response: {"status": "ok"}
```

### Rank Reels
```
POST /rank
Request:
{
  "reels": [
    {
      "id": "1",
      "title": "Reel 1",
      "views": 1000,
      "likes": 100,
      "watchTime": 45.5,
      "shares": 20,
      "category": "entertainment"
    }
  ],
  "boxParams": {
    "wViews": 0.3,
    "wLikes": 0.3,
    "wWatchTime": 0.3,
    "wShares": 0.1
  }
}

Response:
{
  "ranked_reels": [/* reels sorted by score */]
}
```

## Running the Service

### Development
```bash
./mvnw spring-boot:run
```

### With Docker/Podman
```bash
podman build -t ml-model-v1 .
podman run -p 5000:5000 ml-model-v1
```

### Environment Variables
- `PORT`: Server port (default: 5000)
- `SKIP_DUMMY_TRAIN`: Skip dummy training ("true" to skip)
- `DUMMY_TRAIN_SEED`: Random seed for training (default: 1337)
- `DUMMY_TRAIN_SAMPLES`: Number of training samples (default: 100)
- `DUMMY_TRAIN_EPOCHS`: Training epochs (default: 100)
- `MODEL_PATH`: Path to saved model (default: "model/checkpoint")

## Testing

The DDD structure makes testing straightforward:

```java
// Test domain entities
@Test
void testReelValidation() {
    Reel reel = new Reel("1", "Test", 1000, 100, 45.5, 20, "entertainment");
    assertThrows(IllegalArgumentException.class, () -> reel.assignScore(-1));
}

// Test domain services
@Test
void testRankingService() {
    RankingService service = new RankingService();
    List<Reel> ranked = service.sortReelsByScore(reels);
    assertTrue(ranked.get(0).getScore() >= ranked.get(1).getScore());
}

// Test use cases with mocked infrastructure
@Test
void testRankReelsUseCase() {
    RankerRepository mockRepo = mock(RankerRepository.class);
    when(mockRepo.predict(any())).thenReturn(new double[]{0.9, 0.7, 0.5});
    
    RankReelsUseCase useCase = new RankReelsUseCase(mockRepo, new RankingService());
    List<Reel> result = useCase.execute(reels, parameters);
    assertEquals(reels.size(), result.size());
}
```

## Comparison: Python vs Java Implementation

| Aspect | Python (FastAPI) | Java (Spring Boot) |
|--------|------------------|-------------------|
| Framework | FastAPI | Spring Boot 3.4 |
| ML Library | PyTorch | DJL (PyTorch backend) |
| Value Objects | @dataclass(frozen=True) | Java records |
| Type Safety | Runtime (Pydantic) | Compile-time |
| Async | Native async/await | Virtual threads |
| DI | Manual | Spring IoC |

## Future Enhancements

1. **Add Event Sourcing**: Track ranking events for analytics
2. **Implement CQRS**: Separate read/write models if needed
3. **Add Aggregates**: Group related entities (e.g., UserFeed aggregate)
4. **Domain Events**: Publish events when reels are ranked
5. **Specification Pattern**: Complex filtering rules for reels
6. **Factory Pattern**: Create complex domain objects

## References

- [Domain-Driven Design by Eric Evans](https://www.domainlanguage.com/ddd/)
- [Clean Architecture by Robert C. Martin](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [Deep Java Library (DJL)](https://djl.ai/)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)

