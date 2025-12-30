# ML Model Service v1 - Feed Ranking (Java/Spring Boot)

A machine learning service for ranking reels/content in a social media feed, built with **Domain-Driven Design (DDD)** architecture using **Java** and **Spring Boot**.

This is the Java port of the original Python FastAPI service.

## 🎯 Features

- ✅ **DDD Architecture** - Domain, Application, Infrastructure, and Presentation layers
- ✅ **Neural Network** - 3-layer deep network using Deep Java Library (DJL)
- ✅ **REST API** - Compatible with the Python version API
- ✅ **Batch Processing** - Category-wise batch ranking support
- ✅ **Health Checks** - Spring Boot Actuator integration

## 📚 Documentation

### Architecture & Implementation
- **[docs/DDD_ARCHITECTURE.md](docs/DDD_ARCHITECTURE.md)** - Comprehensive DDD architecture guide
- **[docs/FUTURE_IMPLEMENTATION.md](docs/FUTURE_IMPLEMENTATION.md)** - Future roadmap and planned features
- **[docs/flow.mmd](docs/flow.mmd)** - Service flow diagram (Mermaid)

## 🏗️ Architecture

This service follows **DDD principles** with a layered architecture:

```
ml-model-v1/
├── src/main/java/com/example/mlmodelv1/
│   ├── domain/                    # Core business logic
│   │   ├── entity/               # Domain entities (Reel)
│   │   ├── valueobject/          # Value objects (RankingParameters)
│   │   ├── service/              # Domain services (RankingService)
│   │   └── repository/           # Repository interfaces
│   ├── application/               # Use cases and orchestration
│   │   ├── usecase/              # Use cases (RankReelsUseCase)
│   │   └── service/              # Application services (ModelTrainingService)
│   ├── infrastructure/            # ML models, persistence
│   │   ├── ml/                   # Neural network implementation
│   │   └── repository/           # Repository implementations
│   ├── presentation/              # API layer
│   │   ├── controller/           # REST controllers
│   │   ├── dto/                  # Data Transfer Objects
│   │   ├── mapper/               # DTO <-> Domain mappers
│   │   └── exception/            # Exception handlers
│   └── config/                    # Configuration classes
└── src/main/resources/
    └── application.properties     # Application configuration
```

## 🚀 Quick Start

### Prerequisites
- Java 21+
- Maven 3.8+

### Installation & Run
```bash
cd ml-model-v1
./mvnw spring-boot:run
```

The service will start on `http://localhost:5000`

### Test the API
```bash
# Health check
curl http://localhost:5000/health

# Rank reels
curl -X POST http://localhost:5000/rank \
  -H "Content-Type: application/json" \
  -d '{
    "reels": [
      {
        "id": "1",
        "title": "Amazing Reel",
        "views": 1000,
        "likes": 150,
        "watchTime": 45.5,
        "shares": 25,
        "category": "entertainment"
      }
    ],
    "boxParams": {
      "wViews": 0.3,
      "wLikes": 0.3,
      "wWatchTime": 0.3,
      "wShares": 0.1
    }
  }'
```

## 🔧 Configuration

Environment variables:
| Variable | Default | Description |
|----------|---------|-------------|
| `PORT` | 5000 | Server port |
| `SKIP_DUMMY_TRAIN` | false | Skip training on startup |
| `MODEL_PATH` | model/checkpoint | Path for model persistence |
| `DUMMY_TRAIN_SEED` | 1337 | Random seed for training |
| `DUMMY_TRAIN_SAMPLES` | 100 | Number of training samples |
| `DUMMY_TRAIN_EPOCHS` | 100 | Training epochs |

## 📡 API Endpoints

### Health Check
```
GET /health
```
Response:
```json
{"status": "ok"}
```

### Rank Reels
```
POST /rank
```
Request body:
```json
{
  "reels": [
    {
      "id": "1",
      "title": "Reel Title",
      "views": 1000,
      "likes": 150,
      "watchTime": 45.5,
      "shares": 25,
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
```

### Batch Rank
```
POST /rank/batch
```
Request body:
```json
{
  "category": "entertainment",
  "reels": [...],
  "boxParams": {...},
  "batchNumber": 1,
  "totalBatches": 5
}
```

## 🔄 Comparison with Python Version

| Feature | Python (FastAPI) | Java (Spring Boot) |
|---------|------------------|-------------------|
| Framework | FastAPI | Spring Boot 3.4 |
| ML Library | PyTorch | DJL (PyTorch backend) |
| API Compatibility | ✅ | ✅ |
| Port | 5000 | 5000 |
| DDD Architecture | ✅ | ✅ |

## 📝 License

MIT License

