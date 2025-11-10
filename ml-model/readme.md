# ML Model Service - Feed Ranking

A machine learning service for ranking reels/content in a social media feed, built with **Domain-Driven Design (DDD)** architecture.

## 🏗️ Architecture

This service follows **DDD principles** with a layered architecture:

- **Domain Layer**: Core business logic and rules
- **Application Layer**: Use cases and orchestration
- **Infrastructure Layer**: ML models, persistence
- **Presentation Layer**: API endpoints and DTOs

## 📚 Documentation

- **[DDD_ARCHITECTURE.md](DDD_ARCHITECTURE.md)** - Comprehensive architecture guide
- **[DDD_IMPLEMENTATION_SUMMARY.md](DDD_IMPLEMENTATION_SUMMARY.md)** - Implementation details
- **[DDD_VISUAL_GUIDE.md](DDD_VISUAL_GUIDE.md)** - Visual diagrams and flow charts

## 🚀 Quick Start

### Prerequisites
- Python 3.10+
- pip

### Installation
```bash
cd ml-model
pip install -r requirements.txt
```

### Run the service
```bash
python main.py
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

## 📁 Project Structure

```
ml-model/
├── domain/              # Core business logic
├── application/         # Use cases
├── infrastructure/      # ML models, persistence
├── presentation/        # API layer
├── main.py             # Entry point
└── docs/               # Documentation
```

## 🔧 Configuration

Environment variables:
- `PORT`: Server port (default: 5000)
- `SKIP_DUMMY_TRAIN`: Skip training on startup (default: 0)
- `MODEL_PATH`: Path to saved model
- `CORS_ALLOW_ORIGINS`: Allowed CORS origins

## 🧪 Testing

```bash
# Run tests
pytest

# With coverage
pytest --cov=. --cov-report=html
```

## 🐳 Docker

```bash
# Build
docker build -t ml-model .

# Run
docker run -p 5000:5000 ml-model
```

## 📝 Key Features

- ✅ Domain-Driven Design architecture
- ✅ Clean separation of concerns
- ✅ Testable and maintainable
- ✅ PyTorch-based ML model
- ✅ FastAPI REST API
- ✅ Comprehensive documentation

## 🤝 Contributing

1. Follow the DDD structure
2. Add tests for new features
3. Update documentation
4. Follow Python best practices

## 📖 Learn More

Read the comprehensive documentation files to understand:
- DDD principles applied
- Architecture decisions
- Design patterns used
- Testing strategies
- Future enhancements
