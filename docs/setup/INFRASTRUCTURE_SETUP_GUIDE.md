# Infrastructure Setup Guide

## Overview

The `setup-local-infra.sh` script provides a simple, comprehensive way to manage all infrastructure components required for local development of the social media backend.

## Quick Start

```bash
# Start all infrastructure
./setup-local-infra.sh

# Or explicitly
./setup-local-infra.sh start
```

That's it! The script will:
- ✅ Detect your container runtime (Docker or Podman)
- ✅ Pull the latest images
- ✅ Start all infrastructure services
- ✅ Wait for services to be healthy
- ✅ Display connection details

## Infrastructure Components

The script manages the following services:

| Component | Purpose | Port(s) |
|-----------|---------|---------|
| **PostgreSQL Auth** | Authentication database | 5432 |
| **PostgreSQL User** | User profile database | 5433 |
| **PostgreSQL Media** | Media metadata database | 5434 |
| **Redis** | Caching layer | 6379 |
| **MongoDB** | Comment & Social Graph data | 27017 |
| **RabbitMQ** | Message queue | 5672, 15672 |
| **MinIO** | S3-compatible object storage | 9000, 9001 |

## Available Commands

### Start Infrastructure
```bash
./setup-local-infra.sh start
```
Starts all infrastructure services in Docker/Podman containers.

### Stop Infrastructure
```bash
./setup-local-infra.sh stop
```
Stops all running containers (data is preserved in volumes).

### Restart Infrastructure
```bash
./setup-local-infra.sh restart
```
Restarts all containers.

### Check Status
```bash
./setup-local-infra.sh status
```
Shows the status and health of all services.

### View Logs
```bash
# All services
./setup-local-infra.sh logs

# Specific service
./setup-local-infra.sh logs redis
./setup-local-infra.sh logs postgres-auth
./setup-local-infra.sh logs rabbitmq
```

### Clean Everything
```bash
./setup-local-infra.sh clean
```
⚠️ **WARNING**: This stops all containers and **deletes all data** (volumes).

### Help
```bash
./setup-local-infra.sh help
```
Displays usage information.

## Connection Details

### Databases

**PostgreSQL - Auth Service**
- Host: `localhost:5432`
- Database: `authdb`
- Username: `postgres`
- Password: `postgres`

**PostgreSQL - User Service**
- Host: `localhost:5433`
- Database: `userdb`
- Username: `postgres`
- Password: `postgres`

**PostgreSQL - Media Service**
- Host: `localhost:5434`
- Database: `mediadb`
- Username: `postgres`
- Password: `postgres`

**MongoDB**
- Host: `localhost:27017`
- Username: `admin`
- Password: `admin123`

### Caching & Messaging

**Redis**
- Host: `localhost:6379`
- No authentication required

**RabbitMQ**
- AMQP: `localhost:5672`
- Management UI: `http://localhost:15672`
- Username: `guest`
- Password: `guest`

### Object Storage

**MinIO**
- API: `http://localhost:9000`
- Console: `http://localhost:9001`
- Access Key: `minioadmin`
- Secret Key: `minioadmin`

## Service Configuration

All services use the configuration defined in `docker-compose-infra.yml`:

```yaml
- Named network: social-backend-network
- Persistent volumes for data
- Health checks enabled
- Auto-restart policy
```

## Running Application Services

After starting infrastructure, run your application services:

### Option 1: Using Maven
```bash
cd auth-service
mvn spring-boot:run
```

### Option 2: Using the local dev script
```bash
./run-local-dev.sh run-service auth-service
```

### Option 3: Using your IDE
Simply run the main application class from your IDE (IntelliJ IDEA, VS Code, etc.)

## Service Ports

| Service | Port |
|---------|------|
| api-gateway | 8080 |
| user-service | 8081 |
| media-service | 8082 |
| feed-service | 8083 |
| auth-service | 8084 |
| comment-service | 8085 |
| social-graph-service | 8086 |
| messaging-service | 8087 |
| ml-model | 5000 |

## Troubleshooting

### Services Not Starting

Check if ports are already in use:
```bash
# Check PostgreSQL ports
sudo lsof -i :5432
sudo lsof -i :5433
sudo lsof -i :5434

# Check other services
sudo lsof -i :6379  # Redis
sudo lsof -i :27017 # MongoDB
sudo lsof -i :5672  # RabbitMQ
```

### Container Runtime Issues

The script automatically detects Docker or Podman. If neither is found:

**Install Docker:**
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install docker.io docker-compose
sudo systemctl start docker
sudo usermod -aG docker $USER
```

**Install Podman:**
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install podman podman-compose
```

### Services Not Healthy

Wait a bit longer (services may take 30-60s to fully start):
```bash
./setup-local-infra.sh status
```

View logs to diagnose issues:
```bash
./setup-local-infra.sh logs <service-name>
```

### Clean Start

If you encounter persistent issues, do a clean restart:
```bash
./setup-local-infra.sh clean
./setup-local-infra.sh start
```

## Data Persistence

All data is stored in Docker/Podman volumes:

- `postgres-auth-data` - Auth database
- `postgres-user-data` - User database
- `postgres-media-data` - Media database
- `redis-data` - Redis cache
- `mongodb-data` - MongoDB data
- `rabbitmq-data` - RabbitMQ data
- `minio-data` - MinIO object storage

Data persists across container restarts unless you run `clean`.

## Benefits of This Setup

✅ **Fast Development** - Infrastructure in containers, services on host
✅ **Easy Debugging** - Debug services directly in your IDE
✅ **Quick Iterations** - No need to rebuild containers for code changes
✅ **Isolated Data** - Each service has its own database
✅ **Production-like** - Uses the same infrastructure stack as production
✅ **Simple Management** - Single script to manage everything

## Next Steps

1. Start infrastructure: `./setup-local-infra.sh`
2. Run services locally using Maven or your IDE
3. Test using Postman collections in `postman/` directory
4. View service-specific README files for API documentation

## Related Scripts

- `run-local-dev.sh` - Helper for running individual services
- `start-all-local.sh` - Start all services locally
- `stop-all.sh` - Stop all services
- `docker-compose.yml` - Full stack in containers
- `docker-compose-infra.yml` - Infrastructure only (used by this script)

## Support

For issues or questions:
1. Check the logs: `./setup-local-infra.sh logs`
2. View status: `./setup-local-infra.sh status`
3. Refer to `TROUBLESHOOTING.md`
4. Check service-specific documentation

---

**Happy coding! 🚀**

