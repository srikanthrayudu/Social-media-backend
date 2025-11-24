# LOCAL BUILD SOLUTION - Using System JDK and Python

## Problem
Docker Hub timeout when pulling base images:
- `python:3.11-slim` - timeout
- `eclipse-temurin:25-jdk` - timeout

## Solution
Use local system installations instead of Docker Hub images.

---

## Option 1: Build Services Locally (Recommended)

### Prerequisites
- JDK 25 installed at `/opt/jdk-25`
- Python 3.12 installed at `/usr/bin/python3`
- Maven installed (will be downloaded if needed)

### Steps

**1. Build all services locally:**
```bash
cd /home/srikanth/startup/social-backend
./build-local.sh
```

This script will:
- Build all Java services using local JDK 25
- Install Python dependencies
- Create JAR files ready for deployment

**2. Run services without Docker (if needed):**
```bash
# Java services
java -jar eureka-server/target/*.jar &
java -jar api-gateway/target/*.jar &
java -jar auth-service/target/*.jar &
# ... etc

# Python ML Model
cd ml-model
python3 main.py &
```

**3. Or use Docker Compose with pre-built JARs:**
After building locally, the JARs are ready. You can:
- Run them directly (no Docker needed)
- Use a simple Docker setup that just copies the JARs

---

## Option 2: Use Offline Docker Images

If you have slow/unreliable internet, you can:

**1. Save images when connection is good:**
```bash
docker pull python:3.11-slim
docker pull eclipse-temurin:25-jdk
docker save python:3.11-slim -o python-3.11-slim.tar
docker save eclipse-temurin:25-jdk -o temurin-25.tar
```

**2. Load images when needed:**
```bash
docker load -i python-3.11-slim.tar
docker load -i temurin-25.tar
```

**3. Then build normally:**
```bash
docker compose build
```

---

## Option 3: Use Local Network Mirror

Set up a local Docker registry mirror:

**1. Edit `/etc/docker/daemon.json`:**
```json
{
  "registry-mirrors": ["https://mirror.gcr.io"],
  "max-concurrent-downloads": 3,
  "max-download-attempts": 5
}
```

**2. Restart Docker:**
```bash
sudo systemctl restart docker
```

**3. Build with retries:**
```bash
docker compose build --no-cache
```

---

## Option 4: Build with System Tools (No Docker for build)

**Java Services:**
```bash
cd /home/srikanth/startup/social-backend

# Set Java home
export JAVA_HOME=/opt/jdk-25
export PATH=$JAVA_HOME/bin:$PATH

# Build each service
for service in eureka-server api-gateway auth-service user-service media-service feed-service messaging-service; do
    echo "Building $service..."
    cd $service
    mvn clean package -DskipTests
    cd ..
done
```

**Python Service:**
```bash
cd ml-model
pip3 install -r requirements.txt --user
```

---

## Quick Start (Fastest Solution)

**Just build locally and run:**

```bash
# 1. Build everything with local tools
cd /home/srikanth/startup/social-backend
./build-local.sh

# 2. Run services (choose one):

# Option A: Run without Docker
./run-local-services.sh  # (to be created)

# Option B: Run with Docker using docker-compose.localbuild.yml
docker compose -f docker-compose.yml -f docker-compose.localbuild.yml up -d
```

---

## Current Status

✅ **build-local.sh** created - builds all services with local JDK/Python  
✅ **Local JDK** detected: /opt/jdk-25 (Java 25.0.1)  
✅ **Local Python** detected: /usr/bin/python3 (Python 3.12.3)  

---

## Next Steps

**Recommended approach:**

1. Run the local build script:
   ```bash
   ./build-local.sh
   ```

2. This will create all JAR files and install Python deps

3. Then either:
   - Run services directly (no Docker needed)
   - Use Docker just for databases/redis/etc

This completely avoids Docker Hub timeout issues!

---

## Troubleshooting

**If build-local.sh fails:**
- Check Maven is installed: `mvn --version`
- If not: `sudo apt install maven`

**If you want to retry Docker build with timeout fix:**
```bash
# Increase timeout
export COMPOSE_HTTP_TIMEOUT=300
export DOCKER_CLIENT_TIMEOUT=300

# Build with retry
for i in {1..3}; do
    docker compose build && break
    echo "Retry $i/3..."
    sleep 10
done
```

---

**Conclusion:** Use `./build-local.sh` to avoid Docker Hub entirely! 🚀

