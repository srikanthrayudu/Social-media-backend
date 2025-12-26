# Build and Run Guide

## Option 1: Using podman-compose.yml (Automatic - Recommended for Development)

**This will automatically build JARs and create containers:**

```bash
# Build and start all services
podman-compose up --build

# Or in detached mode
podman-compose up --build -d

# Stop services
podman-compose down
```

### How it works:
- Uses **Containerfile** (multi-stage build)
- Maven builds the JAR inside the container
- No manual steps needed
- Takes longer initially but fully automated

---

## Option 2: Using podman-compose2.yml (Pre-built JARs - Recommended for Production)

**You MUST build JARs first, then create containers:**

### Step 1: Build All JAR Files

```bash
# Build all services from project root
mvn clean package -DskipTests

# OR build each service individually
cd auth-service && mvn clean package -DskipTests && cd ..
cd user-service && mvn clean package -DskipTests && cd ..
cd media-service && mvn clean package -DskipTests && cd ..
cd feed-service && mvn clean package -DskipTests && cd ..
cd comment-service && mvn clean package -DskipTests && cd ..
cd social-graph-service && mvn clean package -DskipTests && cd ..
cd messaging-service && mvn clean package -DskipTests && cd ..
cd api-gateway && mvn clean package -DskipTests && cd ..
```

### Step 2: Build and Run with Podman Compose

```bash
# Build images and start containers
podman-compose -f podman-compose2.yml up --build

# Or in detached mode
podman-compose -f podman-compose2.yml up --build -d

# Stop services
podman-compose -f podman-compose2.yml down
```

### How it works:
- Uses **Containerfile2** (runtime-only build)
- Copies pre-built JARs from `target/` directories
- Faster image builds (no Maven compilation in container)
- Requires manual JAR building first

---

## Quick Build Script for podman-compose2.yml

Create a helper script:

```bash
#!/bin/bash
# build-all-jars.sh

echo "🔨 Building all JAR files..."

services=(
  "auth-service"
  "user-service"
  "media-service"
  "feed-service"
  "comment-service"
  "social-graph-service"
  "messaging-service"
  "api-gateway"
)

for service in "${services[@]}"; do
  echo "📦 Building $service..."
  cd "$service" && mvn clean package -DskipTests && cd ..
  if [ $? -ne 0 ]; then
    echo "❌ Failed to build $service"
    exit 1
  fi
done

echo "✅ All JARs built successfully!"
echo "Now you can run: podman-compose -f podman-compose2.yml up --build"
```

Make it executable:
```bash
chmod +x build-all-jars.sh
./build-all-jars.sh
```

---

## Comparison

| Feature | podman-compose.yml | podman-compose2.yml |
|---------|-------------------|---------------------|
| **JAR Building** | ✅ Automatic | ❌ Manual (required) |
| **Containerfile** | Multi-stage | Runtime-only |
| **Build Speed** | Slower (compiles code) | Faster (copies JARs) |
| **Use Case** | Development | Production/Testing |
| **Disk Space** | More (includes Maven) | Less (JRE only) |
| **Image Size** | Larger | Smaller |
| **Prerequisites** | None | Pre-built JARs |

---

## Recommended Workflow

### ⭐ Best for Most Cases (Development & Production):
```bash
# Use the automated script - builds JARs locally, creates lightweight containers
./build-and-run.sh
```

### Alternative: Full Container Build:
```bash
# Use podman-compose.yml - builds everything in containers (slower but isolated)
podman-compose up --build
```

### Advanced: Manual Control:
```bash
# Build JARs manually, then use podman-compose2.yml
mvn clean package -DskipTests
podman-compose -f podman-compose2.yml up --build -d
```

---

## 🛠️ Helper Scripts

We've created convenient scripts to make your workflow easier:

### 1. **build-and-run.sh** - Start everything
```bash
./build-and-run.sh
```
- Builds all JARs locally
- Creates container images
- Starts all services
- Shows status and useful commands

### 2. **rebuild-service.sh** - Rebuild a single service
```bash
./rebuild-service.sh <service-name>

# Example:
./rebuild-service.sh auth-service
```
- Rebuilds JAR for one service
- Recreates container image
- Restarts only that service
- Faster than rebuilding everything

### 3. **stop-all.sh** - Stop and cleanup
```bash
# Just stop services
./stop-all.sh

# Stop and clean everything (volumes, images, JARs)
./stop-all.sh --clean
```
- Stops all running containers
- Optional: Remove volumes, images, and JAR files
- Complete cleanup for fresh start

---

## Troubleshooting

### Error: "target/*.jar: no such file or directory" with podman-compose2.yml

**Problem:** JAR files don't exist in target/ directories

**Solution:** Build the JARs first:
```bash
mvn clean package -DskipTests
```

### Services fail to start

**Check logs:**
```bash
podman-compose logs <service-name>
# or
podman-compose -f podman-compose2.yml logs <service-name>
```

### Rebuild everything from scratch

```bash
# For podman-compose.yml
podman-compose down -v
podman-compose build --no-cache
podman-compose up -d

# For podman-compose2.yml
podman-compose -f podman-compose2.yml down -v
mvn clean package -DskipTests
podman-compose -f podman-compose2.yml build --no-cache
podman-compose -f podman-compose2.yml up -d
```

