# Local Infrastructure Configuration Summary

This document describes the infrastructure configuration for running all services locally.

## Infrastructure Services

### PostgreSQL (Single Server)
- **Host**: localhost
- **Port**: 5432
- **User**: postgres
- **Password**: postgres
- **Databases**:
  - `authdb` - Auth Service
  - `userdb` - User Service  
  - `mediadb` - Media Service

**Connection Strings**:
```
jdbc:postgresql://localhost:5432/authdb
jdbc:postgresql://localhost:5432/userdb
jdbc:postgresql://localhost:5432/mediadb
```

### MongoDB (Single Server)
- **Host**: localhost
- **Port**: 27017
- **User**: admin
- **Password**: admin123
- **Authentication Database**: admin
- **Databases** (auto-created by services):
  - `commentdb` - Comment Service
  - `socialgraphdb` - Social Graph Service
  - `messagingdb` - Messaging Service

**Connection String**:
```
mongodb://admin:admin123@localhost:27017/{database}?authSource=admin
```

### Redis
- **Host**: localhost
- **Port**: 6379
- **Password**: none (no auth by default)

**Connection**: `localhost:6379`

### RabbitMQ
- **Host**: localhost
- **AMQP Port**: 5672
- **Management UI Port**: 15672
- **User**: guest
- **Password**: guest

**Connection**: `amqp://guest:guest@localhost:5672`
**Management UI**: http://localhost:15672

### MinIO (Optional)
- **Host**: localhost
- **API Port**: 9000
- **Console Port**: 9001
- **Access Key**: minioadmin
- **Secret Key**: minioadmin
- **Data Directory**: `./data/minio`

**S3 Endpoint**: http://localhost:9000
**Console**: http://localhost:9001

## Application Services

All services connect to infrastructure on localhost:

| Service | Port | Database |
|---------|------|----------|
| Auth Service | 8084 | PostgreSQL: authdb |
| User Service | 8081 | PostgreSQL: userdb |
| Media Service | 8082 | PostgreSQL: mediadb |
| Feed Service | 8083 | Redis only |
| Comment Service | 8085 | MongoDB: commentdb |
| Social Graph | 8086 | MongoDB: socialgraphdb |
| Messaging | 8087 | MongoDB: messagingdb |
| ML Model | 5000 | None |
| API Gateway | 8080 | Redis only |

## Quick Checks

### Verify PostgreSQL
```bash
# Check server is running
pg_isready -h localhost -p 5432

# List databases
psql -U postgres -h localhost -p 5432 -l | grep -E 'authdb|userdb|mediadb'

# Connect to a database
psql -U postgres -h localhost -p 5432 -d authdb
```

### Verify MongoDB
```bash
# Check server is running
mongosh --eval "db.adminCommand('ping')"

# Connect with authentication
mongosh "mongodb://admin:admin123@localhost:27017/?authSource=admin"

# List databases
mongosh --quiet "mongodb://admin:admin123@localhost:27017/?authSource=admin" --eval "db.adminCommand('listDatabases')"
```

### Verify Redis
```bash
# Check server is running
redis-cli -h localhost -p 6379 ping

# Get server info
redis-cli -h localhost -p 6379 info server
```

### Verify RabbitMQ
```bash
# Check server status
sudo rabbitmqctl status

# List queues
sudo rabbitmqctl list_queues

# Check management plugin
curl -u guest:guest http://localhost:15672/api/overview
```

### Verify MinIO
```bash
# Check if running
curl http://localhost:9000/minio/health/live

# List with mc client (if installed)
mc alias set local http://localhost:9000 minioadmin minioadmin
mc ls local
```

## Service Environment Variables

Each service reads these environment variables (with defaults for local):

### Auth Service
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/authdb
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
AUTH_JWT_SECRET=MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345
REDIS_HOST=localhost
REDIS_PORT=6379
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
```

### User Service
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/userdb
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
AUTH_JWT_SECRET=MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345
REDIS_HOST=localhost
REDIS_PORT=6379
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
AUTH_SERVICE_URL=http://localhost:8084
```

### Media Service
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/mediadb
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
AUTH_JWT_SECRET=MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345
REDIS_HOST=localhost
REDIS_PORT=6379
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
MEDIA_S3_ENDPOINT=http://localhost:9000
MEDIA_S3_ACCESS_KEY=minioadmin
MEDIA_S3_SECRET_KEY=minioadmin
USER_SERVICE_URL=http://localhost:8081
```

### Comment Service
```bash
SPRING_DATA_MONGODB_URI=mongodb://admin:admin123@localhost:27017/commentdb?authSource=admin
AUTH_JWT_SECRET=MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345
REDIS_HOST=localhost
REDIS_PORT=6379
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
USER_SERVICE_URL=http://localhost:8081
```

### Social Graph Service
```bash
SPRING_DATA_MONGODB_URI=mongodb://admin:admin123@localhost:27017/socialgraphdb?authSource=admin
AUTH_JWT_SECRET=MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345
REDIS_HOST=localhost
REDIS_PORT=6379
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
USER_SERVICE_URL=http://localhost:8081
```

### Messaging Service
```bash
SPRING_DATA_MONGODB_URI=mongodb://admin:admin123@localhost:27017/messagingdb?authSource=admin
AUTH_JWT_SECRET=MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345
REDIS_HOST=localhost
REDIS_PORT=6379
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
USER_SERVICE_URL=http://localhost:8081
```

### Feed Service
```bash
AUTH_JWT_SECRET=MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345
REDIS_HOST=localhost
REDIS_PORT=6379
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
USER_SERVICE_URL=http://localhost:8081
MEDIA_SERVICE_URL=http://localhost:8082
ML_MODEL_URL=http://localhost:5000
```

### API Gateway
```bash
AUTH_JWT_SECRET=MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345
REDIS_HOST=localhost
REDIS_PORT=6379
AUTH_SERVICE_URL=http://localhost:8084
USER_SERVICE_URL=http://localhost:8081
MEDIA_SERVICE_URL=http://localhost:8082
FEED_SERVICE_URL=http://localhost:8083
COMMENT_SERVICE_URL=http://localhost:8085
SOCIAL_GRAPH_SERVICE_URL=http://localhost:8086
MESSAGING_SERVICE_URL=http://localhost:8087
```

## Notes

- All PostgreSQL databases run on the **same PostgreSQL server instance** (port 5432)
- MongoDB databases are created automatically by each service
- Redis runs without authentication by default (use `redis-server --requirepass yourpassword` for auth)
- RabbitMQ management UI is accessible at http://localhost:15672
- All services have default configurations for localhost in their application.properties files
- Environment variables override the defaults when set

