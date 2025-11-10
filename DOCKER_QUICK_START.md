# Docker Services Quick Start

## Start Everything
```cmd
docker-start.bat
```

## Check Status
```cmd
docker-status.bat
```

## View Logs
```cmd
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f api-gateway
docker-compose logs -f auth-service
docker-compose logs -f user-service
docker-compose logs -f media-service
docker-compose logs -f feed-service
docker-compose logs -f ml-model
docker-compose logs -f eureka-server
```

## Service URLs

### Web Interfaces
- Eureka Dashboard: http://localhost:8761
- API Gateway: http://localhost:8080

### Service Endpoints
- Auth Service: http://localhost:8084
- User Service: http://localhost:8081
- Media Service: http://localhost:8082
- Feed Service: http://localhost:8083
- ML Model: http://localhost:5000

### Health Checks
- Eureka: http://localhost:8761/actuator/health
- Gateway: http://localhost:8080/actuator/health
- Auth: http://localhost:8084/actuator/health
- User: http://localhost:8081/actuator/health
- Media: http://localhost:8082/actuator/health
- Feed: http://localhost:8083/actuator/health
- ML: http://localhost:5000/health

## API Gateway Routes
All services accessible via gateway:
- http://localhost:8080/api/auth/* → Auth Service
- http://localhost:8080/api/users/* → User Service
- http://localhost:8080/api/media/* → Media Service
- http://localhost:8080/api/feed/* → Feed Service

## Database Access

### PostgreSQL Connections
```cmd
# Auth DB
docker-compose exec postgres-auth psql -U postgres -d authdb

# Media DB
docker-compose exec postgres-media psql -U postgres -d mediadb

# User DB
docker-compose exec postgres-user psql -U postgres -d userdb
```

### Connection Details
- Auth DB: localhost:5432 (postgres/postgres)
- Media DB: localhost:5433 (postgres/postgres)
- User DB: localhost:5434 (postgres/postgres)

## Common Commands

### Stop Services
```cmd
docker-stop.bat
```

### Restart Single Service
```cmd
docker-compose restart auth-service
```

### Rebuild Single Service
```cmd
docker-compose up -d --build auth-service
```

### Clean Everything
```cmd
docker-clean.bat
```

### View Running Containers
```cmd
docker-compose ps
```

## Startup Order
Services start in this order:
1. PostgreSQL databases (with health checks)
2. Eureka Server (with health check)
3. Application services (auth, user, media, ml-model)
4. Feed Service (depends on user, media, ml-model)
5. API Gateway (last, after eureka is ready)

## Troubleshooting

### Services Not Starting
```cmd
# Check logs
docker-compose logs [service-name]

# Restart service
docker-compose restart [service-name]

# Rebuild from scratch
docker-compose down -v
docker-compose up --build -d
```

### Port Conflicts
```cmd
# Check what's using the ports
netstat -ano | findstr "8080 8081 8082 8083 8084 8761 5000 5432"
```

### Out of Memory
Increase Docker Desktop memory to at least 8GB in Settings → Resources

## Development Tips

### Access Container Shell
```cmd
# Java services
docker-compose exec api-gateway /bin/sh

# Python service
docker-compose exec ml-model /bin/sh
```

### Database Backup
```cmd
docker-compose exec postgres-auth pg_dump -U postgres authdb > auth-backup.sql
```

### Database Restore
```cmd
docker-compose exec -T postgres-auth psql -U postgres authdb < auth-backup.sql
```

## Next Steps
1. Wait 1-2 minutes for all services to start
2. Check Eureka Dashboard to see registered services
3. Test endpoints via API Gateway
4. Check individual service health endpoints
5. Review logs if any issues

For detailed documentation, see DOCKER_DEPLOYMENT.md

