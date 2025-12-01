# Scripts Guide

This directory contains simplified scripts to build and run the Social Media Backend platform.

## 📁 Location

All scripts are located in the `scripts/` directory at the root of the project.

## Available Scripts

### 🚀 Quick Start (Recommended)

```bash
./scripts/quick-start.sh
```

This is the easiest way to get started. It will:
1. Build all services locally using Maven
2. Build Docker images
3. Start all services in Docker containers

### 📦 Build All Services

```bash
./scripts/build-all-services.sh
```

Builds all microservices locally:
- eureka-server
- api-gateway
- auth-service
- user-service
- media-service
- feed-service
- messaging-service
- ml-model (Python, if exists)

**Output**: JAR files in `target/` directory of each service

### 🐳 Run in Docker

```bash
./scripts/run-docker.sh
```

Prerequisites: Services must be built first (run `./scripts/build-all-services.sh`)

This script:
1. Checks that all services are built
2. Builds Docker images from Dockerfiles
3. Starts all services using docker-compose
4. Shows service URLs and useful commands

**Services Started**:
- All microservices
- PostgreSQL databases (auth, media, user)
- MongoDB
- Redis
- MinIO (object storage)

### 🛑 Stop Docker Services

```bash
./stop-docker.sh
```

Stops all running Docker containers gracefully.

### 🗑️ Clear All Volumes

```bash
./clear-volumes.sh
```

**⚠️ WARNING**: Destructive operation! Removes all Docker volumes and data.

Use this to start fresh with clean databases.

### 🧹 Clean All Docker Resources

```bash
./clean-docker.sh
```

**🚨 EXTREME WARNING**: Removes ALL Docker containers, images, networks, and cache system-wide!

This affects ALL Docker projects on your system, not just this one. Use with extreme caution!

### 🛑 Stop Docker Services

```bash
./stop-docker.sh
```

Stops all running Docker containers gracefully.

To remove volumes as well:
```bash
docker-compose down -v
```

### 🗑️ Clear All Volumes

```bash
./clear-volumes.sh
```

**WARNING**: This is a destructive operation!

This script:
1. Stops all running containers
2. Removes all Docker volumes (databases, storage, cache)
3. Optionally removes dangling volumes
4. Requires confirmation before proceeding

**Use when**:
- Starting fresh with clean databases
- Troubleshooting persistent data issues
- Freeing up disk space

**Data that will be lost**:
- All PostgreSQL databases (auth, media, user)
- MongoDB data (messages)
- Redis cache
- MinIO object storage (uploaded media files)

---

### 🧹 Clean All Docker Resources

```bash
./clean-docker.sh
```

**🚨 EXTREME WARNING**: This is a destructive operation that affects your ENTIRE Docker system!

This script:
1. Stops ALL running containers (all projects)
2. Removes ALL containers (all projects)
3. Removes ALL images (all projects)
4. Optionally removes ALL volumes
5. Removes ALL custom networks
6. Cleans ALL build cache
7. Runs system-wide Docker prune
8. Requires "DELETE EVERYTHING" confirmation

**Use when**:
- Starting completely fresh
- Reclaiming maximum disk space
- Removing all Docker artifacts
- Troubleshooting Docker installation issues

**⚠️ WARNING**: This affects ALL Docker projects on your system, not just this project!

**What will be deleted**:
- ALL containers (running and stopped)
- ALL Docker images (from all projects)
- ALL volumes (if confirmed)
- ALL custom networks
- ALL build cache
- ALL dangling resources

## Workflow

### First Time Setup

```bash
# 1. Build all services
./build-all-services.sh

# 2. Run in Docker
./run-docker.sh
```

Or simply:
```bash
./quick-start.sh
```

### After Code Changes

```bash
# 1. Rebuild the specific service
cd <service-name>
./mvnw clean package -DskipTests
cd ..

# 2. Rebuild and restart that service in Docker
docker-compose build <service-name>
docker-compose up -d <service-name>
```

Or rebuild everything:
```bash
./build-all-services.sh
./run-docker.sh
```

### Check Status

```bash
# View all running containers
docker-compose ps

# View logs for all services
docker-compose logs -f

# View logs for a specific service
docker-compose logs -f <service-name>
```

## Service URLs

Once running, services are available at:

- **Eureka Server**: http://localhost:8761
- **API Gateway**: http://localhost:8080
- **Auth Service**: http://localhost:8084
- **User Service**: http://localhost:8081
- **Media Service**: http://localhost:8082
- **Feed Service**: http://localhost:8083
- **Messaging Service**: http://localhost:8087
- **MinIO Console**: http://localhost:9001

### Databases

- **PostgreSQL (auth)**: localhost:5432
- **PostgreSQL (media)**: localhost:5433
- **PostgreSQL (user)**: localhost:5434
- **MongoDB**: localhost:27017
- **Redis**: localhost:6379

## Troubleshooting

### Services won't start

```bash
# Check Docker is running
docker info

# Check logs
docker-compose logs -f

# Restart a specific service
docker-compose restart <service-name>
```

### Need to rebuild everything

```bash
# Stop all services
./stop-docker.sh

# Clean Docker system (optional)
docker system prune -f

# Rebuild and restart
./quick-start.sh
```

### Port conflicts

If ports are already in use, edit `docker-compose.yml` to change port mappings.

## Notes

- All scripts use colors for better readability
- Scripts will exit on error (set -e)
- Build process skips tests for faster builds
- Services may take 1-2 minutes to be fully healthy after starting


