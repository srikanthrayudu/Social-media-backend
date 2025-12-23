# ML Model Service - DDD Architecture

## Overview

This is a Machine Learning service for ranking reels/content in a social media feed. The service is built using **Domain-Driven Design (DDD)** principles and clean architecture patterns.

## Architecture

The application follows a layered architecture with clear separation of concerns:

```
ml-model/
├── domain/                    # Domain Layer (Core Business Logic)
│   ├── entities/             # Business entities
│   │   └── reel.py          # Reel entity with business rules
│   ├── value_objects/       # Immutable value objects
│   │   └── ranking_parameters.py
│   ├── repositories/        # Repository interfaces
│   │   └── ranker_repository.py
│   └── services/            # Domain services
│       └── ranking_service.py
│
├── application/              # Application Layer (Use Cases)
│   ├── use_cases/           # Application use cases
│   │   └── rank_reels_use_case.py
│   └── services/            # Application services
│       └── model_training_service.py
│
├── infrastructure/          # Infrastructure Layer (External Concerns)
│   ├── ml/                 # ML model implementations
│   │   └── reelranker_model.py
│   └── repositories/       # Repository implementations
│       └── torch_model_repository.py
│
├── presentation/           # Presentation Layer (API)
│   ├── dtos/              # Data Transfer Objects
│   │   └── api_dtos.py
│   └── mappers/           # DTO <-> Domain mappers
│       └── dto_mappers.py
│
├── model/                 # Legacy model code (to be deprecated)
└── main.py               # Application entry point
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

- **ML Models**: PyTorch neural network implementations
  - `ReelRanker`: Neural network for ranking

- **Repository Implementations**: Concrete implementations of repository interfaces
  - `TorchModelRepository`: Manages PyTorch model persistence

### 4. Presentation Layer
**Purpose**: Handles API requests and responses.

- **DTOs**: Data structures for API contracts
  - Separate from domain entities
  - Handle JSON serialization

- **Mappers**: Convert between DTOs and domain entities
  - Implement Anti-Corruption Layer pattern
  - Protect domain model from external changes

## Key DDD Patterns Implemented

### 1. **Entity Pattern**
```python
@dataclass
class Reel:
    """Domain entity with identity and business rules"""
    id: str
    title: str
    # ... other fields
    
    def assign_score(self, score: float) -> None:
        """Business rule: Assign ranking score"""
        self.score = score
```

### 2. **Value Object Pattern**
```python
@dataclass(frozen=True)
class RankingParameters:
    """Immutable value object representing weights"""
    views_weight: float
    likes_weight: float
    # ... validates constraints in __post_init__
```

### 3. **Repository Pattern**
```python
class IRankerRepository(ABC):
    """Abstract interface for model persistence"""
    @abstractmethod
    def load_model(self) -> Any: pass
    
class TorchModelRepository(IRankerRepository):
    """Concrete implementation for PyTorch"""
    def load_model(self) -> nn.Module:
        # Implementation details
```

### 4. **Use Case Pattern**
```python
class RankReelsUseCase:
    """Orchestrates the ranking workflow"""
    def execute(self, reels, parameters):
        # Validates input
        # Prepares features (domain logic)
        # Runs ML inference (infrastructure)
        # Returns sorted results (domain logic)
```

### 5. **Anti-Corruption Layer Pattern**
DTOs and Mappers protect the domain model from external API changes:
```python
# API uses DTOs
def rank_reels(request: RankRequestDTO):
    # Convert to domain entities
    reels_domain = ReelMapper.to_domain_list(request.reels)
    # Use domain logic
    # Convert back to DTOs
```

## Benefits of DDD Structure

1. **Separation of Concerns**: Each layer has a single, well-defined responsibility
2. **Testability**: Domain logic can be tested without external dependencies
3. **Maintainability**: Changes are localized to specific layers
4. **Flexibility**: Easy to swap implementations (e.g., change ML framework)
5. **Domain Focus**: Business logic is explicit and well-organized
6. **Independence**: Domain layer has no framework dependencies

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
python main.py
```

### With Docker
```bash
podman build -t ml-model .
podman run -p 5000:5000 ml-model
```

### Environment Variables
- `PORT`: Server port (default: 5000)
- `SKIP_DUMMY_TRAIN`: Skip dummy training ("1" to skip)
- `DUMMY_TRAIN_SEED`: Random seed for training (default: 1337)
- `DUMMY_TRAIN_SAMPLES`: Number of training samples (default: 100)
- `DUMMY_TRAIN_EPOCHS`: Training epochs (default: 100)
- `MODEL_PATH`: Path to saved model (default: "model/checkpoint.pth")
- `CORS_ALLOW_ORIGINS`: CORS origins (default: "*")

## Testing

The DDD structure makes testing straightforward:

```python
# Test domain entities
def test_reel_validation():
    with pytest.raises(ValueError):
        Reel(id="1", views=-1, ...)  # Should fail

# Test domain services
def test_ranking_service():
    service = RankingService()
    ranked = service.sort_reels_by_score(reels)
    assert ranked[0].score > ranked[1].score

# Test use cases with mocked infrastructure
def test_rank_reels_use_case():
    mock_model = Mock()
    use_case = RankReelsUseCase(mock_model)
    result = use_case.execute(reels, parameters)
    assert len(result) == len(reels)
```

## Migration from Old Structure

The old structure had all logic in `main.py` and `model/` directory. The new DDD structure provides:

- **Before**: Tight coupling between API, business logic, and ML model
- **After**: Clear separation with defined boundaries between layers

### Migration Path
1. ✅ Domain entities and value objects created
2. ✅ Domain services extracted
3. ✅ Repository pattern implemented
4. ✅ Use cases defined
5. ✅ DTOs and mappers for API layer
6. ✅ Main.py refactored to use DDD layers

The old `model/` directory can be kept for reference or removed once confident in the new structure.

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
- [Hexagonal Architecture](https://alistair.cockburn.us/hexagonal-architecture/)

