# 🚀 AIML Quick Start Guide

## ⚡ Get Started in 15 Minutes

This guide helps you quickly understand and run the AI/ML components of the social media backend.

---

## 📦 Prerequisites

### Python ML Service (ml-model)
- Python 3.10+
- pip package manager
- 2GB RAM minimum

### Java ML Service (ml-model-v2)
- Java 25 or Java 17+
- Maven 3.9+
- 4GB RAM minimum

---

## 🏃 Quick Start - Python ML Model

### Step 1: Navigate to ML Model Directory
```bash
cd ml-model
```

### Step 2: Install Dependencies
```bash
pip install -r requirements.txt
```

### Step 3: Run the Service
```bash
python main.py
```

**Expected Output**:
```
INFO:     Started server process
INFO:     Uvicorn running on http://0.0.0.0:5000
INFO:     Application startup complete
```

### Step 4: Test the API

**Health Check**:
```bash
curl http://localhost:5000/health
```

**Response**:
```json
{
  "status": "ok",
  "message": "ML Model Service is running"
}
```

**Rank Content**:
```bash
curl -X POST http://localhost:5000/rank \
  -H "Content-Type: application/json" \
  -d '{
    "reels": [
      {
        "id": "1",
        "title": "Amazing Tech Video",
        "views": 5000,
        "likes": 500,
        "watchTime": 45.5,
        "shares": 50,
        "category": "tech"
      },
      {
        "id": "2",
        "title": "Cooking Tutorial",
        "views": 3000,
        "likes": 400,
        "watchTime": 55.0,
        "shares": 30,
        "category": "food"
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

**Response**:
```json
{
  "rankedReels": [
    {
      "id": "1",
      "title": "Amazing Tech Video",
      "views": 5000,
      "likes": 500,
      "watchTime": 45.5,
      "shares": 50,
      "category": "tech",
      "score": 0.7850
    },
    {
      "id": "2",
      "title": "Cooking Tutorial",
      "views": 3000,
      "likes": 400,
      "watchTime": 55.0,
      "shares": 30,
      "category": "food",
      "score": 0.6920
    }
  ]
}
```

---

## 🏃 Quick Start - Java ML Model

### Step 1: Navigate to ML Model V2 Directory
```bash
cd ml-model-v2
```

### Step 2: Build the Project
```bash
./mvnw clean package
```

### Step 3: Run the Service
```bash
./mvnw spring-boot:run
```

**Expected Output**:
```
Started MlModelV2Application in 3.456 seconds
Tomcat started on port 8087
```

### Step 4: Test the API

**Health Check**:
```bash
curl http://localhost:8087/health
```

**Response**:
```json
{
  "status": "ok"
}
```

**Rank Content**:
```bash
curl -X POST http://localhost:8087/rank \
  -H "Content-Type: application/json" \
  -d '{
    "reels": [
      {
        "id": "1",
        "title": "Tech Video",
        "views": 5000,
        "likes": 500,
        "watchTime": 45.5,
        "shares": 50,
        "category": "tech"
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

---

## 🐳 Quick Start - Docker

### Python ML Model
```bash
cd ml-model

# Build image
docker build -t ml-model:latest .

# Run container
docker run -p 5000:5000 ml-model:latest

# Test
curl http://localhost:5000/health
```

### Java ML Model
```bash
cd ml-model-v2

# Build image
docker build -t ml-model-v2:latest .

# Run container
docker run -p 8087:8087 ml-model-v2:latest

# Test
curl http://localhost:8087/health
```

### Full Stack with Docker Compose
```bash
# From project root
docker-compose up -d

# Verify services
docker-compose ps

# Test ML model
curl http://localhost:5000/health
```

---

## 📊 Understanding the Response

### Ranking Score Explanation

The model outputs a score for each piece of content based on:

```
score = (views × w_views) + (likes × w_likes) + 
        (watchTime × w_watch_time) + (shares × w_shares)
```

**Where**:
- All metrics are normalized to 0-1 range
- Weights (w_*) are user-configurable (default: 0.3, 0.3, 0.3, 0.1)
- Higher score = higher ranking

**Example Calculation**:
```
Video: 5000 views, 500 likes, 45s watch time, 50 shares

Normalized:
- views: 5000/10000 = 0.5
- likes: 500/1000 = 0.5
- watchTime: 45/60 = 0.75
- shares: 50/100 = 0.5

Weighted (default weights):
score = (0.5 × 0.3) + (0.5 × 0.3) + (0.75 × 0.3) + (0.5 × 0.1)
      = 0.15 + 0.15 + 0.225 + 0.05
      = 0.575
```

---

## 🔧 Configuration

### Python ML Model (ml-model)

**Environment Variables**:
```bash
# Port configuration
export PORT=5000

# Skip training on startup
export SKIP_DUMMY_TRAIN=1

# Model path
export MODEL_PATH=/path/to/saved/model.pth

# CORS origins
export CORS_ALLOW_ORIGINS="http://localhost:3000,http://localhost:8080"
```

**File**: Create `.env` file
```properties
PORT=5000
SKIP_DUMMY_TRAIN=0
MODEL_PATH=./saved_models/model.pth
CORS_ALLOW_ORIGINS=*
```

### Java ML Model (ml-model-v2)

**File**: `src/main/resources/application.properties`
```properties
# Server port
server.port=8087

# Model training
ml.skip-training=false
ml.epochs=100
ml.batch-size=10

# Model persistence
ml.model-path=./models/ranker.tribuo
```

---

## 🧪 Testing

### Test Script (Python)
```python
# test_ml_model.py
import requests
import json

BASE_URL = "http://localhost:5000"

def test_health():
    response = requests.get(f"{BASE_URL}/health")
    assert response.status_code == 200
    print("✅ Health check passed")

def test_ranking():
    payload = {
        "reels": [
            {
                "id": "1",
                "title": "Test Video",
                "views": 1000,
                "likes": 100,
                "watchTime": 30.0,
                "shares": 10,
                "category": "test"
            }
        ],
        "boxParams": {
            "wViews": 0.3,
            "wLikes": 0.3,
            "wWatchTime": 0.3,
            "wShares": 0.1
        }
    }
    
    response = requests.post(
        f"{BASE_URL}/rank",
        json=payload
    )
    
    assert response.status_code == 200
    data = response.json()
    assert "rankedReels" in data
    assert len(data["rankedReels"]) == 1
    print("✅ Ranking test passed")

if __name__ == "__main__":
    test_health()
    test_ranking()
    print("\n✅ All tests passed!")
```

**Run Tests**:
```bash
python test_ml_model.py
```

---

## 📈 Performance Testing

### Load Testing with Apache Bench
```bash
# Install Apache Bench
sudo apt-get install apache2-utils  # Ubuntu
brew install httpd                   # macOS

# Test health endpoint
ab -n 1000 -c 10 http://localhost:5000/health

# Test ranking endpoint
ab -n 100 -c 5 -p ranking_payload.json -T application/json \
   http://localhost:5000/rank
```

**Sample `ranking_payload.json`**:
```json
{
  "reels": [
    {
      "id": "1",
      "title": "Video",
      "views": 1000,
      "likes": 100,
      "watchTime": 30.0,
      "shares": 10,
      "category": "test"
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

---

## 🐛 Troubleshooting

### Python ML Model Issues

**Problem**: `ModuleNotFoundError: No module named 'torch'`
```bash
# Solution: Install PyTorch
pip install torch torchvision
```

**Problem**: `Port 5000 already in use`
```bash
# Solution: Change port
export PORT=5001
python main.py
```

**Problem**: Model training takes too long
```bash
# Solution: Skip training on startup
export SKIP_DUMMY_TRAIN=1
python main.py
```

### Java ML Model Issues

**Problem**: `java.lang.OutOfMemoryError`
```bash
# Solution: Increase heap size
export MAVEN_OPTS="-Xmx4g"
./mvnw spring-boot:run
```

**Problem**: Port 8087 already in use
```bash
# Solution: Change port in application.properties
echo "server.port=8088" >> src/main/resources/application.properties
```

**Problem**: Tribuo dependency not found
```bash
# Solution: Clean and rebuild
./mvnw clean install -U
```

---

## 📚 Next Steps

### Learn More
1. **[AIML Project Overview](./AIML_PROJECT_OVERVIEW.md)** - Full system overview
2. **[AIML Technical Deep Dive](./AIML_TECHNICAL_DEEP_DIVE.md)** - Neural network details
3. **[AIML Algorithms Explained](./AIML_ALGORITHMS_EXPLAINED.md)** - Algorithm documentation

### Experiment
1. **Try different ranking weights**:
   - Prioritize watch time: `wWatchTime=0.6`
   - Prioritize virality: `wShares=0.5`
   - Prioritize popularity: `wViews=0.5`

2. **Test with your own data**:
   - Create custom reel objects
   - Experiment with different metrics
   - Observe ranking changes

3. **Integrate with other services**:
   - Connect to feed-service
   - Use API Gateway for routing
   - Add authentication with auth-service

### Customize
1. **Modify neural network architecture**:
   - Edit `ml-model/infrastructure/ml/reelranker_model.py`
   - Change layer sizes
   - Add dropout for regularization

2. **Add new features**:
   - User demographics
   - Content categories
   - Temporal features (time of day)

3. **Implement caching**:
   - Use Redis for ranking cache
   - Reduce inference calls
   - Improve latency

---

## 📞 Quick Reference

### Endpoints

| Service | Endpoint | Method | Description |
|---------|----------|--------|-------------|
| Python ML | `http://localhost:5000/health` | GET | Health check |
| Python ML | `http://localhost:5000/rank` | POST | Rank content |
| Java ML | `http://localhost:8087/health` | GET | Health check |
| Java ML | `http://localhost:8087/rank` | POST | Rank content |

### Ports

| Service | Default Port | Configurable |
|---------|--------------|--------------|
| ml-model (Python) | 5000 | Yes (PORT env) |
| ml-model-v2 (Java) | 8087 | Yes (application.properties) |
| API Gateway | 8080 | Yes |
| Feed Service | 8083 | Yes |

### File Locations

| Component | Path |
|-----------|------|
| Python Model | `/ml-model/infrastructure/ml/reelranker_model.py` |
| Java Model | `/ml-model-v2/src/main/java/com/pm/mlmodelv2/infrastructure/ml/` |
| Training Service | `/ml-model/application/services/model_training_service.py` |
| API Endpoints | `/ml-model/main.py` and `/ml-model-v2/.../RankingController.java` |

---

## 🎯 Quick Commands Cheat Sheet

```bash
# Python ML Model
cd ml-model && pip install -r requirements.txt && python main.py

# Java ML Model
cd ml-model-v2 && ./mvnw spring-boot:run

# Docker - Python
docker run -p 5000:5000 ml-model

# Docker - Java
docker run -p 8087:8087 ml-model-v2

# Full Stack
docker-compose up -d

# Test Python
curl http://localhost:5000/health

# Test Java
curl http://localhost:8087/health

# View logs
docker-compose logs -f ml-model
```

---

**Last Updated**: November 13, 2025  
**Version**: 1.0.0  
**Estimated Reading Time**: 15 minutes

