# ML Model Service - Feed Ranking

A machine learning service for ranking reels/content in a social media feed, built with **Domain-Driven Design (DDD)** architecture.

## 🎯 Recent Improvements ⭐ NEW

The ML model has been significantly enhanced with:
- ✅ **Enhanced Neural Network** - 5-layer deep network with 23K+ parameters (vs 225 previously)
- ✅ **Rich Feature Set** - 10+ features including temporal, content, and social signals
- ✅ **Advanced Algorithms** - MMR diversity, personalization, exploration strategies
- ✅ **Multiple Architectures** - Enhanced DNN, Multi-Task, Wide & Deep, Attention models
- ✅ **Comprehensive Evaluation** - Model comparison and benchmarking tools

📖 **See [ENHANCED_MODEL_QUICKSTART.md](ENHANCED_MODEL_QUICKSTART.md)** for quick start guide  
📖 **See [FUTURE_IMPLEMENTATION.md](FUTURE_IMPLEMENTATION.md)** for roadmap and future plans

## 🏗️ Architecture

This service follows **DDD principles** with a layered architecture:

- **Domain Layer**: Core business logic and rules
- **Application Layer**: Use cases and orchestration
- **Infrastructure Layer**: ML models, persistence
- **Presentation Layer**: API endpoints and DTOs

## 📚 Documentation

### 🚀 Getting Started (START HERE!)
- **[QUICKSTART.md](QUICKSTART.md)** - ⭐ **NEW!** Complete guide to run the service (JAR/Pickle explanation included)

### Architecture & Implementation
- **[DDD_ARCHITECTURE.md](DDD_ARCHITECTURE.md)** - Comprehensive architecture guide
- **[DDD_IMPLEMENTATION_SUMMARY.md](DDD_IMPLEMENTATION_SUMMARY.md)** - Implementation details
- **[DDD_VISUAL_GUIDE.md](DDD_VISUAL_GUIDE.md)** - Visual diagrams and flow charts

### Enhanced Features
- **[ENHANCED_MODEL_QUICKSTART.md](ENHANCED_MODEL_QUICKSTART.md)** - Quick start guide for enhanced models
- **[FUTURE_IMPLEMENTATION.md](FUTURE_IMPLEMENTATION.md)** - Future roadmap and planned features

## 🚀 Quick Start

**👉 For complete setup instructions, see [QUICKSTART.md](QUICKSTART.md)**

### Easy Way (Recommended)
```bash
cd ml-model
./start-ml-service.sh
```

### Manual Way
```bash
cd ml-model
python3 -m venv venv
source venv/bin/activate
pip install --extra-index-url https://download.pytorch.org/whl/cpu -r requirements.txt
python main.py
```

### Using Make
```bash
cd ml-model
make install  # Install dependencies
make run      # Start the service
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
podman build -t ml-model .

# Run
podman run -p 5000:5000 ml-model
```

## 📝 Key Features

### Core Features
- ✅ Domain-Driven Design architecture
- ✅ Clean separation of concerns
- ✅ Testable and maintainable
- ✅ PyTorch-based ML model
- ✅ FastAPI REST API
- ✅ Comprehensive documentation

### Enhanced Features (⭐ NEW)
- ✅ **Deep Neural Networks** - 5-layer architecture with batch normalization and dropout
- ✅ **Rich Features** - 10+ features (temporal, content, social, engagement metrics)
- ✅ **Multiple Models** - Enhanced DNN, Multi-Task, Wide & Deep, Attention
- ✅ **Advanced Ranking** - MMR diversity, personalization, exploration
- ✅ **Model Evaluation** - Automated comparison and benchmarking
- ✅ **Performance Metrics** - R², RMSE, MAE, throughput analysis

## 🧪 Testing & Evaluation

### Run Model Comparison
```bash
# Compare all model architectures
python evaluate_models.py
```

This will:
- Train 5 different model architectures
- Compare performance (accuracy, speed, parameters)
- Identify the best model
- Test with synthetic data

**Sample Output:**
```
MODEL COMPARISON SUMMARY
Model                      Params   Train Time       RMSE       R²   Throughput
Enhanced (5-layer)        23,297      12.34s   0.045678   0.9234    5432.1/s
Enhanced (large)          92,609      18.67s   0.044321   0.9267    4123.5/s
Basic (3-layer)              225       3.45s   0.062345   0.8567    9876.5/s
```

### Run Unit Tests
```bash
# Run tests
pytest

# With coverage
pytest --cov=. --cov-report=html
```

## 🤝 Contributing

1. Follow the DDD structure
2. Add tests for new features
3. Update documentation
4. Follow Python best practices
5. Run evaluation script for model changes

## 📖 Learn More

### Documentation to Read
- **[ENHANCED_MODEL_QUICKSTART.md](ENHANCED_MODEL_QUICKSTART.md)** - Start here for enhanced features
- **[FUTURE_IMPLEMENTATION.md](FUTURE_IMPLEMENTATION.md)** - Roadmap and future plans
- **[DDD_ARCHITECTURE.md](DDD_ARCHITECTURE.md)** - Architecture deep dive

### Topics Covered
- DDD principles applied
- Architecture decisions
- Design patterns used
- Testing strategies
- Model architectures (Basic, Enhanced, Multi-Task, Wide & Deep, Attention)
- Advanced ranking algorithms (MMR, personalization, exploration)
- Future enhancements (Collaborative Filtering, Transformers, RL, Multi-modal)

---

**Version**: 2.0 (Enhanced)  
**Last Updated**: November 14, 2025  
**Status**: Production Ready ✅
