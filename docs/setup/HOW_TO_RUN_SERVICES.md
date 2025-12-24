# 🎯 How to Run Different Service Types

This project contains different types of services. Here's a quick guide on how to run each type.

## 📋 Service Types Overview

| Service | Type | How to Run |
|---------|------|------------|
| auth-service | Java (Spring Boot) | `mvn spring-boot:run` or JAR file |
| user-service | Java (Spring Boot) | `mvn spring-boot:run` or JAR file |
| feed-service | Java (Spring Boot) | `mvn spring-boot:run` or JAR file |
| comment-service | Java (Spring Boot) | `mvn spring-boot:run` or JAR file |
| media-service | Java (Spring Boot) | `mvn spring-boot:run` or JAR file |
| social-graph-service | Java (Spring Boot) | `mvn spring-boot:run` or JAR file |
| messaging-service | Java (Spring Boot) | `mvn spring-boot:run` or JAR file |
| api-gateway | Java (Spring Cloud Gateway) | `mvn spring-boot:run` or JAR file |
| **ml-model** | **Python (FastAPI)** | **`./start-ml-service.sh`** or `python main.py` |

## 🔧 Java Services (Spring Boot)

All Java services compile to JAR files and run on the JVM.

### Running Individually

```bash
# Navigate to service directory
cd auth-service  # or user-service, feed-service, etc.

# Option 1: Using Maven (Development)
mvn clean install
mvn spring-boot:run

# Option 2: Using JAR file (Production)
mvn clean package
java -jar target/service-name.jar
```

### Running All Java Services

```bash
# From project root
./build-and-run.sh
```

## 🐍 Python Service (ML Model)

The ML model is a **FastAPI Python service** - it's NOT a JAR or pickle file!

### Running the ML Model Service

```bash
cd ml-model

# Option 1: Easy way (Recommended)
./start-ml-service.sh

# Option 2: Using Make
make install
make run

# Option 3: Manual way
python3 -m venv venv
source venv/bin/activate
pip install --extra-index-url https://download.pytorch.org/whl/cpu -r requirements.txt
python main.py
```

**📖 Complete guide**: See [ml-model/QUICKSTART.md](ml-model/QUICKSTART.md)

### Why is ML Model Different?

| Aspect | Java Services | ML Model Service |
|--------|--------------|------------------|
| Language | Java | Python |
| Framework | Spring Boot | FastAPI |
| Runtime | JVM | Python Interpreter |
| Compiled to | JAR file | No compilation (runs directly) |
| Dependencies | Maven (pom.xml) | pip (requirements.txt) |
| Start command | `java -jar` | `python main.py` |

## 🐳 Running with Docker

All services (including ML model) can run in Docker containers.

### Run All Services

```bash
# Using Docker Compose
docker-compose up

# Or specific service
docker-compose up ml-model
docker-compose up auth-service
```

### Run ML Model in Docker

```bash
cd ml-model
docker build -t ml-model:latest .
docker run -p 5000:5000 ml-model:latest
```

## 🧪 Testing Each Service Type

### Java Services
```bash
# Health check (example for auth-service)
curl http://localhost:8081/actuator/health

# API endpoints
curl http://localhost:8081/api/auth/...
```

### Python ML Model Service
```bash
# Health check
curl http://localhost:5000/health

# API documentation
open http://localhost:5000/docs

# Rank reels
curl -X POST http://localhost:5000/rank \
  -H "Content-Type: application/json" \
  -d '{"reels": [...], "boxParams": {...}}'
```

## 🎯 Quick Start Commands by Service

### Auth Service (Java)
```bash
cd auth-service
mvn clean install
mvn spring-boot:run
# Access: http://localhost:8081
```

### User Service (Java)
```bash
cd user-service
mvn clean install
mvn spring-boot:run
# Access: http://localhost:8082
```

### ML Model Service (Python)
```bash
cd ml-model
./start-ml-service.sh
# Access: http://localhost:5000
# Docs: http://localhost:5000/docs
```

### Feed Service (Java)
```bash
cd feed-service
mvn clean install
mvn spring-boot:run
# Access: http://localhost:8085
```

## 📦 What Gets "Executed"?

### Java Services (JAR files)
```
Source Code (.java) → Compile → JAR file → Execute with JVM
                       (mvn)     (.jar)      (java -jar)
```

### Python ML Model (Direct execution)
```
Source Code (.py) → Execute with Python
                     (python main.py)
```

**Note**: The ML model CAN be containerized (Dockerfile), but it's not a JAR or pickle file. It's a web service that runs continuously.

## 🔍 Understanding File Types

### JAR File (Java)
- **What**: Java Archive containing compiled bytecode
- **Created by**: `mvn package` or `mvn clean install`
- **Location**: `target/service-name.jar`
- **Execute**: `java -jar target/service-name.jar`

### Pickle File (Python - for ML models)
- **What**: Serialized Python objects (model weights)
- **Location**: `ml-model/model/` directory
- **Used by**: The FastAPI service loads these at startup
- **NOT executable**: Pickle files are data, not programs

### Python Service (FastAPI)
- **What**: Web service that loads ML models and serves predictions
- **Execute**: `python main.py`
- **Runs**: Uvicorn ASGI server with FastAPI application
- **Loads**: Pickle files (model weights) at startup

## 🚀 Complete Startup Sequence

### Development (All services)
```bash
# 1. Start infrastructure
docker-compose up -d postgres redis minio kafka

# 2. Start Java services
./build-and-run.sh

# 3. Start ML model service
cd ml-model && ./start-ml-service.sh
```

### Production (Docker)
```bash
# Everything together
docker-compose up -d
```

## ❓ Common Questions

### Q: Why can't I run the ML model like a JAR file?
**A**: Because it's a Python service, not a Java service. Python doesn't compile to JAR files.

### Q: Can I compile the ML model to an executable?
**A**: You could use PyInstaller, but it's not recommended. FastAPI services are meant to run as web servers.

### Q: What are the pickle files in ml-model/model/?
**A**: Those are saved PyTorch model weights. The FastAPI service loads them to make predictions.

### Q: How do I make the ML model start automatically?
**A**: Use the provided script: `./ml-model/start-ml-service.sh` or run it in Docker.

## 📚 Additional Resources

- **Java Services**: See individual service README files
- **ML Model**: See [ml-model/QUICKSTART.md](ml-model/QUICKSTART.md)
- **Docker Setup**: See [LOCAL_SETUP_GUIDE.md](LOCAL_SETUP_GUIDE.md)
- **Architecture**: See [docs/](docs/) directory

---

**Need help?** 
- Java services: Check `mvn --version` and ensure JDK 17+ is installed
- ML model: Run `cd ml-model && ./check-service.py` to diagnose issues

