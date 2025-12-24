# 🚀 ML Model Service - Quick Start Guide

The ML Model service is a **Python FastAPI** application (not a JAR or pickle file). This guide will help you run it locally or in Docker.

## 📋 Prerequisites

- **Python 3.10+** (for local development)
- **Docker/Podman** (for containerized deployment)

## 🏃 Option 1: Run Locally (Recommended for Development)

### Step 1: Navigate to the ml-model directory
```bash
cd ml-model
```

### Step 2: Run the startup script
```bash
./start-ml-service.sh
```

That's it! The script will:
- ✅ Check Python installation
- ✅ Create/activate virtual environment
- ✅ Install all dependencies (including PyTorch CPU-only)
- ✅ Start the FastAPI server on port 5000

### Step 3: Access the service
- **API Documentation**: http://localhost:5000/docs
- **Health Check**: http://localhost:5000/health
- **Ranking Endpoint**: http://localhost:5000/rank

### Manual Setup (Alternative)

If you prefer manual setup:

```bash
# Create virtual environment
python3 -m venv venv

# Activate virtual environment
source venv/bin/activate  # On Linux/Mac
# venv\Scripts\activate   # On Windows

# Install dependencies (with CPU-only PyTorch)
pip install --extra-index-url https://download.pytorch.org/whl/cpu -r requirements.txt

# Run the service
python main.py
```

## 🐳 Option 2: Run with Docker

### Build and run the Docker container
```bash
# From the project root
docker-compose up ml-model

# Or build manually
cd ml-model
docker build -t ml-model:latest .
docker run -p 5000:5000 ml-model:latest
```

### Using Podman
```bash
podman-compose up ml-model

# Or manually
cd ml-model
podman build -t ml-model:latest .
podman run -p 5000:5000 ml-model:latest
```

## 🧪 Testing the Service

### Test the health endpoint
```bash
curl http://localhost:5000/health
```

Expected response:
```json
{"status":"ok"}
```

### Test the ranking endpoint
```bash
curl -X POST http://localhost:5000/rank \
  -H "Content-Type: application/json" \
  -d '{
    "reels": [
      {
        "id": "reel1",
        "creatorId": "user1",
        "category": "TECH",
        "views": 1000,
        "likes": 100,
        "comments": 10,
        "shares": 5,
        "createdAt": "2024-01-01T00:00:00Z",
        "duration": 30
      }
    ],
    "boxParams": {
      "min_diversity": 0.3,
      "max_diversity": 0.8,
      "recency_weight": 0.5,
      "engagement_weight": 0.5
    }
  }'
```

### Use the interactive API docs
Visit http://localhost:5000/docs for Swagger UI with interactive testing.

## 📁 Project Structure

```
ml-model/
├── main.py                    # FastAPI application entry point
├── requirements.txt           # Python dependencies
├── Dockerfile                 # Container configuration
├── start-ml-service.sh       # 🆕 Quick start script
├── application/              # Application layer (Use Cases)
├── domain/                   # Domain layer (Business Logic)
├── infrastructure/           # Infrastructure layer (ML Models)
├── presentation/             # Presentation layer (DTOs, Mappers)
└── model/                    # Saved model weights
```

## 🔧 Configuration

### Environment Variables

- `PORT`: Service port (default: 5000)
- `SKIP_DUMMY_TRAIN`: Skip dummy training on startup (default: 0)
- `CORS_ALLOW_ORIGINS`: CORS allowed origins (default: *)

### Example
```bash
export PORT=8080
export SKIP_DUMMY_TRAIN=1
./start-ml-service.sh
```

## 📊 API Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/health` | GET | Health check |
| `/rank` | POST | Rank reels based on ML model |
| `/rank/batch` | POST | Batch ranking for categories |
| `/docs` | GET | Swagger API documentation |
| `/redoc` | GET | ReDoc API documentation |

## 🐛 Troubleshooting

### Issue: "ModuleNotFoundError: No module named 'fastapi'"
**Solution**: Install dependencies
```bash
source venv/bin/activate
pip install -r requirements.txt
```

### Issue: "Port 5000 already in use"
**Solution**: Change the port
```bash
export PORT=5001
./start-ml-service.sh
```

### Issue: PyTorch download is too large
**Solution**: The startup script automatically uses CPU-only PyTorch wheels
```bash
pip install --extra-index-url https://download.pytorch.org/whl/cpu -r requirements.txt
```

### Issue: Permission denied on startup script
**Solution**: Make it executable
```bash
chmod +x start-ml-service.sh
```

## 🚀 Integration with Other Services

The ML Model service integrates with:

- **Feed Service**: Calls `/rank` and `/rank/batch` endpoints for reel ranking
- **API Gateway**: Routes requests to ml-model service

### Connection from Feed Service
The feed service connects using:
```
ML_MODEL_URL=http://ml-model:5000
```

## 📚 Additional Documentation

- [DDD_ARCHITECTURE.md](DDD_ARCHITECTURE.md) - Architecture guide
- [FUTURE_IMPLEMENTATION.md](FUTURE_IMPLEMENTATION.md) - Roadmap
- [readme.md](readme.md) - Detailed documentation

## 💡 Why FastAPI?

Unlike Java services that compile to JAR files, this is a Python service:
- ✅ **FastAPI**: Modern Python web framework
- ✅ **PyTorch**: Machine learning framework
- ✅ **Uvicorn**: ASGI server for serving the API
- ✅ **No compilation needed**: Python runs directly

The service is NOT:
- ❌ A JAR file (that's for Java)
- ❌ A pickle file (that's just for model weights)
- ❌ A standalone binary

It's a **web service** that runs continuously and responds to HTTP requests.

## 🎯 Quick Commands Reference

```bash
# Start the service
./start-ml-service.sh

# Start with custom port
PORT=8080 ./start-ml-service.sh

# Start without training
SKIP_DUMMY_TRAIN=1 ./start-ml-service.sh

# Check if service is running
curl http://localhost:5000/health

# View logs (if running in Docker)
docker-compose logs -f ml-model

# Stop the service
# Press Ctrl+C (if running locally)
# docker-compose down ml-model (if in Docker)
```

## ✅ Success Indicators

When the service starts successfully, you should see:
```
INFO:     Started server process [xxxxx]
INFO:     Waiting for application startup.
INFO:     Application startup complete.
INFO:     Uvicorn running on http://0.0.0.0:5000 (Press CTRL+C to quit)
```

---

**Need help?** Check the logs or visit http://localhost:5000/docs for API documentation.

