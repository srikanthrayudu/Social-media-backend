# Running Social Media Backend Completely Locally

This guide explains how to run the entire social media backend stack on your local machine without Docker.

## Quick Start

```bash
# Start everything (infrastructure + services)
./run-local-complete.sh

# Or just start infrastructure
./run-local-complete.sh infra

# Or just start services (if infrastructure is already running)
./run-local-complete.sh services
```

## Prerequisites

The following software must be installed on your system:

### Infrastructure Components

1. **PostgreSQL 16** - For Auth, User, and Media services
2. **MongoDB 7** - For Comment, Social Graph, and Messaging services
3. **Redis 7** - For caching
4. **RabbitMQ 3** - For message queuing
5. **MinIO** (Optional) - For S3-compatible object storage

### Development Tools

1. **Java 17+** - For Spring Boot services
2. **Maven 3.6+** - For building Java services
3. **Python 3.8+** - For ML model service

## Infrastructure Setup

The script automatically manages the following infrastructure:

### PostgreSQL Databases

- **Port 5432** - Single PostgreSQL server with three databases:
  - `authdb` - Auth Service database
  - `userdb` - User Service database
  - `mediadb` - Media Service database

### MongoDB

- **Port 27017** - Comment, Social Graph, Messaging DBs
- Root user: `admin` / `admin123`

### Redis

- **Port 6379** - Cache for all services

### RabbitMQ

- **Port 5672** - AMQP
- **Port 15672** - Management UI (http://localhost:15672)
- Default credentials: `guest` / `guest`

### MinIO

- **Port 9000** - S3 API
- **Port 9001** - Console (http://localhost:9001)
- Credentials: `minioadmin` / `minioadmin`

## Application Services

The script starts services in the correct dependency order:

1. **Auth Service** (8084) - Authentication & JWT
2. **User Service** (8081) - User management
3. **Media Service** (8082) - Media uploads
4. **ML Model** (5000) - Content recommendations
5. **Feed Service** (8083) - User feeds
6. **Comment Service** (8085) - Comments
7. **Social Graph Service** (8086) - Follows/followers
8. **Messaging Service** (8087) - Direct messages
9. **API Gateway** (8080) - Main entry point

## Usage

### Start Everything

```bash
./run-local-complete.sh start
```

This will:
1. Check all required software is installed
2. Start all infrastructure services
3. Verify infrastructure health
4. Build all services
5. Start all application services
6. Display service URLs and status

### Start Infrastructure Only

```bash
./run-local-complete.sh infra
```

Useful when you want to run services manually or in IDE.

### Start Services Only

```bash
./run-local-complete.sh services
```

Assumes infrastructure is already running.

### Check Status

```bash
./run-local-complete.sh status
```

Shows which services are running and on which ports.

### Stop Everything

```bash
./run-local-complete.sh stop
```

Stops all application services. Infrastructure (PostgreSQL, MongoDB, RabbitMQ) are managed by systemd and require manual stop if needed.

### Restart Everything

```bash
./run-local-complete.sh restart
```

### Build Services

```bash
./run-local-complete.sh build
```

Rebuilds all services without starting them.

## Service URLs

### Main Entry Point
- **API Gateway**: http://localhost:8080

### Individual Services
- **Auth Service**: http://localhost:8084
- **User Service**: http://localhost:8081
- **Media Service**: http://localhost:8082
- **Feed Service**: http://localhost:8083
- **Comment Service**: http://localhost:8085
- **Social Graph**: http://localhost:8086
- **Messaging**: http://localhost:8087
- **ML Model**: http://localhost:5000

### Infrastructure Dashboards
- **RabbitMQ Management**: http://localhost:15672
- **MinIO Console**: http://localhost:9001

## Logs

All service logs are stored in `logs/local/` directory:

```bash
# View all logs
tail -f logs/local/*.log

# View specific service log
tail -f logs/local/auth-service.log
```

## Troubleshooting

### Port Already in Use

Check what's using a port:
```bash
lsof -i :8080
```

Kill process using a port:
```bash
kill -9 $(lsof -t -i:8080)
```

### Service Won't Start

Check the service log:
```bash
tail -f logs/local/auth-service.log
```

### Infrastructure Not Running

Check status:
```bash
./run-local-complete.sh status
```

Start infrastructure:
```bash
./run-local-complete.sh infra
```

Check individual services:
```bash
sudo systemctl status postgresql
sudo systemctl status mongod
sudo systemctl status rabbitmq-server
redis-cli ping
```

### Build Failures

Clean and rebuild:
```bash
mvn clean install -DskipTests
```

### Database Connection Issues

Verify PostgreSQL databases exist:
```bash
sudo -u postgres psql -l | grep -E 'authdb|userdb|mediadb'
```

Create missing databases:
```bash
sudo -u postgres psql -c "CREATE DATABASE authdb;"
sudo -u postgres psql -c "CREATE DATABASE userdb;"
sudo -u postgres psql -c "CREATE DATABASE mediadb;"
```

## Manual Service Management

If you prefer to run services manually (e.g., in your IDE):

1. Start infrastructure:
```bash
./run-local-complete.sh infra
```

2. Run each service with the `local` profile:
```bash
cd auth-service
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

3. For ML model:
```bash
cd ml-model
python3 main.py
```

## Environment Variables

The script uses these defaults (can be modified in the script):

**PostgreSQL:**
- User: `postgres`
- Password: `postgres`

**MongoDB:**
- User: `admin`
- Password: `admin123`

**RabbitMQ:**
- User: `guest`
- Password: `guest`

**MinIO:**
- Root User: `minioadmin`
- Root Password: `minioadmin`

**JWT Secret:**
- `MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345`

## Performance Tips

1. **Use tmux for better control**: Use the existing `scripts/run-all-native.sh` for tmux-based management
2. **Increase Java heap**: Add to service startup: `-Xmx2g`
3. **Use local Maven repository**: Ensure `~/.m2/repository` has artifacts cached
4. **Enable parallel GC**: Add JVM flag: `-XX:+UseParallelGC`

## Comparison with Docker Setup

| Feature | Docker Setup | Local Setup |
|---------|--------------|-------------|
| Speed | Slower startup | Faster startup |
| Resource Usage | Higher | Lower |
| Isolation | Better | Shared resources |
| Debugging | Harder | Easier (direct IDE) |
| Cleanup | Simple | Manual |
| Portability | High | Machine-specific |

## Next Steps

1. Start the complete stack:
```bash
./run-local-complete.sh
```

2. Test the API Gateway health:
```bash
curl http://localhost:8080/actuator/health
```

3. Check all services are running:
```bash
./run-local-complete.sh status
```

4. View the logs:
```bash
tail -f logs/local/*.log
```

## Support

For issues or questions:
1. Check logs in `logs/local/`
2. Verify infrastructure status
3. Check individual service health endpoints
4. Review service-specific documentation in each service's `docs/` folder

