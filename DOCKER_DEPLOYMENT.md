# Docker Deployment Guide

This guide explains how to run all services using Docker Compose.

## Prerequisites

- Docker Desktop installed and running
- At least 8GB RAM available for Docker
- Ports 5000, 5432-5434, 8080-8084, and 8761 available

## Services Included

The docker-compose.yml orchestrates the following services:

### Infrastructure Services
- **eureka-server** (Port 8761) - Service Discovery
- **postgres-auth** (Port 5432) - Auth Service Database
- **postgres-media** (Port 5433) - Media Service Database  
- **postgres-user** (Port 5434) - User Service Database

### Application Services
- **api-gateway** (Port 8080) - API Gateway
- **auth-service** (Port 8084) - Authentication Service
- **user-service** (Port 8081) - User Management Service
- **media-service** (Port 8082) - Media Management Service
- **feed-service** (Port 8083) - Feed Service
- **ml-model** (Port 5000) - ML Ranking Service (Python)

## Quick Start

### 1. Start All Services

```cmd
docker-start.bat
```

This will:
- Build all Docker images
- Start all services in detached mode
- Create necessary networks and volumes

### 2. Check Status

```cmd
docker-status.bat
```

This shows the running containers and health status of all services.

### 3. View Logs

```cmd
docker-compose logs -f
```

Or for a specific service:
```cmd
docker-compose logs -f api-gateway
docker-compose logs -f auth-service
```

### 4. Stop All Services

```cmd
docker-stop.bat
```

### 5. Clean Everything

```cmd
docker-clean.bat
```

This will remove containers, volumes, and unused images.

## Manual Docker Compose Commands

### Start services
```cmd
docker-compose up -d
```

### Start with rebuild
```cmd
docker-compose up --build -d
```

### Stop services
```cmd
docker-compose down
```

### Stop and remove volumes
```cmd
docker-compose down -v
```

### View running services
```cmd
docker-compose ps
```

### Restart a specific service
```cmd
docker-compose restart auth-service
```

### View logs for all services
```cmd
docker-compose logs -f
```

### Scale a service (if needed)
```cmd
docker-compose up -d --scale user-service=2
```

## Service URLs

Once all services are running:

- **Eureka Dashboard**: http://localhost:8761
- **API Gateway**: http://localhost:8080
- **Auth Service**: http://localhost:8084
- **User Service**: http://localhost:8081
- **Media Service**: http://localhost:8082
- **Feed Service**: http://localhost:8083
- **ML Model**: http://localhost:5000

## API Gateway Routes

All services are accessible through the API Gateway:

- Auth API: http://localhost:8080/api/auth/*
- User API: http://localhost:8080/api/users/*
- Media API: http://localhost:8080/api/media/*
- Feed API: http://localhost:8080/api/feed/*

## Database Connections

### Auth Database (PostgreSQL)
- Host: localhost
- Port: 5432
- Database: authdb
- Username: postgres
- Password: postgres

### Media Database (PostgreSQL)
- Host: localhost
- Port: 5433
- Database: mediadb
- Username: postgres
- Password: postgres

### User Database (PostgreSQL)
- Host: localhost
- Port: 5434
- Database: userdb
- Username: postgres
- Password: postgres

## Health Checks

All services have health check endpoints:

- Eureka: http://localhost:8761/actuator/health
- API Gateway: http://localhost:8080/actuator/health
- Auth Service: http://localhost:8084/actuator/health
- User Service: http://localhost:8081/actuator/health
- Media Service: http://localhost:8082/actuator/health
- Feed Service: http://localhost:8083/actuator/health
- ML Model: http://localhost:5000/health

## Troubleshooting

### Services fail to start

1. Check if all required ports are available:
```cmd
netstat -ano | findstr "8080 8081 8082 8083 8084 8761 5000 5432"
```

2. Check Docker logs:
```cmd
docker-compose logs [service-name]
```

3. Restart a specific service:
```cmd
docker-compose restart [service-name]
```

### Database connection issues

1. Ensure PostgreSQL containers are healthy:
```cmd
docker-compose ps
```

2. Check database logs:
```cmd
docker-compose logs postgres-auth
docker-compose logs postgres-media
docker-compose logs postgres-user
```

3. Reset databases:
```cmd
docker-compose down -v
docker-compose up -d
```

### Services not registering with Eureka

1. Check Eureka dashboard: http://localhost:8761
2. Wait 30-60 seconds for services to register
3. Check service logs for Eureka connection errors
4. Verify EUREKA_CLIENT_SERVICEURL_DEFAULTZONE environment variable

### Out of memory errors

Increase Docker memory allocation:
1. Open Docker Desktop
2. Go to Settings > Resources
3. Increase Memory to at least 8GB
4. Apply & Restart

### Build failures

1. Clear Docker build cache:
```cmd
docker builder prune -a
```

2. Rebuild with no cache:
```cmd
docker-compose build --no-cache
docker-compose up -d
```

## Development Notes

### Configuration Profiles

All services use the `docker` Spring profile when running in containers. This profile is configured in the docker-compose.yml via:
```yaml
environment:
  - SPRING_PROFILES_ACTIVE=docker
```

### Hot Reload

For development with hot reload, consider running services locally instead of in Docker, or use Docker volumes to mount source code.

### Debugging

To debug a service:

1. Stop the service:
```cmd
docker-compose stop [service-name]
```

2. Run it with debug port exposed:
```cmd
docker-compose run -p 5005:5005 [service-name]
```

## Network Architecture

All services run in the `social-network` bridge network, allowing them to communicate using container names as hostnames.

Service communication example:
- api-gateway → http://auth-service:8084
- feed-service → http://ml-model:5000
- feed-service → http://user-service:8081

## Data Persistence

Database data is persisted in named Docker volumes:
- `postgres-auth-data`
- `postgres-media-data`
- `postgres-user-data`

To remove all data:
```cmd
docker-compose down -v
```

## Production Considerations

For production deployment:

1. Use proper secrets management (not hardcoded passwords)
2. Configure external databases instead of containerized PostgreSQL
3. Set up proper logging and monitoring
4. Configure resource limits in docker-compose.yml
5. Use production-ready image tags
6. Enable HTTPS/TLS
7. Configure proper health checks and restart policies
8. Use Docker Swarm or Kubernetes for orchestration

## Additional Commands

### Access container shell
```cmd
docker-compose exec [service-name] /bin/sh
```

### Access PostgreSQL shell
```cmd
docker-compose exec postgres-auth psql -U postgres -d authdb
```

### Export database
```cmd
docker-compose exec postgres-auth pg_dump -U postgres authdb > backup.sql
```

### Import database
```cmd
docker-compose exec -T postgres-auth psql -U postgres authdb < backup.sql
```

## Support

For issues or questions, check the logs first:
```cmd
docker-compose logs -f [service-name]
```

Common service names:
- eureka-server
- api-gateway
- auth-service
- user-service
- media-service
- feed-service
- ml-model
- postgres-auth
- postgres-media
- postgres-user

