# ML Model V2 - Java/Tribuo Implementation

## Overview
This is a Java-based implementation of the ML ranking model using **Tribuo** (Oracle's Java ML library), following the same Domain-Driven Design (DDD) architecture as the Python `ml-model` service.

## Architecture

This service mirrors the exact architecture from `ml-model` (Python/PyTorch/FastAPI) but uses:
- **Java 25** instead of Python
- **Spring Boot** instead of FastAPI
- **Tribuo** instead of PyTorch
- **Maven** for dependency management

### Layer Structure

```
com.pm.mlmodelv2/
├── domain/                       # Domain Layer (Business Logic)
│   ├── entities/
│   │   └── Reel.java            # Core domain entity
│   ├── valueobjects/
│   │   └── RankingParameters.java  # Immutable value object
│   ├── services/
│   │   └── RankingService.java  # Domain service for ranking logic
│   └── repositories/
│       └── IRankerRepository.java  # Repository interface
│
├── application/                  # Application Layer (Use Cases & Services)
│   ├── services/
│   │   └── ModelTrainingService.java  # Training service
│   └── usecases/
│       └── RankReelsUseCase.java  # Main ranking use case
│
├── infrastructure/               # Infrastructure Layer (Technical Implementation)
│   ├── ml/
│   │   └── ReelRankerConfig.java  # Tribuo model configuration
│   └── repositories/
│       └── TribuoModelRepository.java  # Concrete repository
│
└── presentation/                 # Presentation Layer (API & DTOs)
    ├── controllers/
    │   └── RankingController.java  # REST API controller
    ├── dtos/
    │   ├── ReelDTO.java
    │   ├── RankingParametersDTO.java
    │   ├── RankRequestDTO.java
    │   └── RankResponseDTO.java
    └── mappers/
        ├── ReelMapper.java
        └── RankingParametersMapper.java
```

## Key Components

### Domain Layer
- **Reel**: Core entity representing a content item with metrics (views, likes, watchTime, shares)
- **RankingParameters**: Immutable value object containing ranking weights
- **RankingService**: Domain service containing business rules for ranking
- **IRankerRepository**: Interface for model persistence

### Application Layer
- **ModelTrainingService**: Handles ML model training with dummy data
- **RankReelsUseCase**: Orchestrates the ranking workflow

### Infrastructure Layer
- **ReelRankerConfig**: Configures Tribuo Linear SGD trainer (equivalent to PyTorch neural network)
- **TribuoModelRepository**: Implements model loading/saving using Tribuo

### Presentation Layer
- **RankingController**: REST API endpoints (`/health`, `/rank`)
- **DTOs**: Data transfer objects for API contracts
- **Mappers**: Convert between DTOs and domain entities (Anti-Corruption Layer)

## ML Model Details

### Tribuo Configuration
- **Algorithm**: Linear SGD (Stochastic Gradient Descent)
- **Loss Function**: Squared Loss (equivalent to PyTorch's MSELoss)
- **Optimizer**: AdaGrad
- **Learning Rate**: 0.01
- **Epochs**: 100
- **Mini-batch Size**: 10

### Features
The model uses 4 weighted features:
1. **Views** (weighted)
2. **Likes** (weighted)
3. **Watch Time** (weighted)
4. **Shares** (weighted)

## API Endpoints

### Health Check
```
GET /health
Response: {"status": "ok"}
```

### Rank Reels
```
POST /rank
Request Body:
{
  "reels": [
    {
      "id": "1",
      "title": "Video 1",
      "views": 1000,
      "likes": 100,
      "watchTime": 45.5,
      "shares": 10,
      "category": "tech"
    }
  ],
  "boxParams": {
    "wViews": 0.2,
    "wLikes": 0.3,
    "wWatchTime": 0.4,
    "wShares": 0.1
  }
}

Response:
{
  "ranked_reels": [
    {
      "id": "1",
      "title": "Video 1",
      "views": 1000,
      "likes": 100,
      "watchTime": 45.5,
      "shares": 10,
      "category": "tech",
      "score": 82.3
    }
  ]
}
```

## Configuration

### application.properties
```properties
# Server
server.port=8087

# Model
model.path=model/checkpoint.tribuo

# Training
training.skip-dummy=false
training.dummy.samples=100
training.dummy.seed=1337

# Logging
logging.level.com.pm.mlmodelv2=INFO
logging.level.org.tribuo=WARN
```

## Building & Running

### Build
```bash
./mvnw clean package
```

### Run
```bash
./mvnw spring-boot:run
```

Or run the JAR:
```bash
java -jar target/ml-model-v2-0.0.1-SNAPSHOT.jar
```

### Docker (if Dockerfile exists)
```bash
docker build -t ml-model-v2 .
docker run -p 8087:8087 ml-model-v2
```

## Dependencies

- **Spring Boot 3.5.7**: Web framework
- **Tribuo 4.3.1**: ML library (Oracle's Java ML framework)
  - tribuo-core: Core ML functionality
  - tribuo-regression-core: Regression algorithms
  - tribuo-regression-sgd: SGD trainer for regression
- **SLF4J**: Logging

## Design Patterns Used

1. **Domain-Driven Design (DDD)**: Clear separation of domain, application, infrastructure, and presentation layers
2. **Repository Pattern**: Abstract data persistence
3. **Use Case Pattern**: Encapsulate business workflows
4. **Anti-Corruption Layer**: DTOs and mappers separate API contracts from domain
5. **Dependency Injection**: Spring's IoC container
6. **Immutable Value Objects**: RankingParameters

## Key Differences from Python ml-model

| Aspect | Python (ml-model) | Java (ml-model-v2) |
|--------|-------------------|-------------------|
| Language | Python 3.x | Java 25 |
| ML Library | PyTorch | Tribuo |
| Web Framework | FastAPI | Spring Boot |
| Dependency Injection | Manual | Spring IoC |
| Type System | Dynamic + Type Hints | Static |
| Model Format | .pth file | .tribuo file |
| Data Classes | @dataclass | POJOs with getters/setters |
| Async | Native async/await | Not used (sync) |

## Testing

```bash
./mvnw test
```

## Notes

- **No Lombok**: This implementation uses standard Java getters/setters instead of Lombok to avoid additional dependencies
- **Java 25**: Uses the latest Java features
- **DDD Architecture**: Maintains the exact same architecture as the Python version for consistency
- **Port 8087**: Configured to run on a different port than other services

## Architecture Principles

1. **Separation of Concerns**: Each layer has a specific responsibility
2. **Dependency Inversion**: High-level modules don't depend on low-level modules
3. **Single Responsibility**: Each class has one reason to change
4. **Open/Closed**: Open for extension, closed for modification
5. **Interface Segregation**: Clients depend on minimal interfaces

## Future Enhancements

- [ ] Persist trained models to disk
- [ ] Add model versioning
- [ ] Implement real training data loading
- [ ] Add model performance metrics
- [ ] Implement model retraining endpoints
- [ ] Add integration tests
- [ ] Add Docker support
- [ ] Add Prometheus metrics
- [ ] Implement caching layer

