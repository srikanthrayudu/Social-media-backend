# Port Allocation Summary
## Infrastructure Services
| Service | Host Port | Container Port | Status |
|---------|-----------|----------------|--------|
| postgres-auth | 5432 | 5432 | ✅ OK |
| postgres-user | 5433 | 5432 | ✅ OK |
| postgres-media | 5434 | 5432 | ✅ OK |
| redis | 6379 | 6379 | ✅ OK |
| minio | 9000, 9001 | 9000, 9001 | ✅ OK |
| mongodb | 27017 | 27017 | ✅ OK |
| rabbitmq | 5672, 15672 | 5672, 15672 | ✅ OK |
## Application Services
| Service | Host Port | Container Port | Status |
|---------|-----------|----------------|--------|
| api-gateway | 8080 | 8080 | ✅ FIXED |
| user-service | 8081 | 8081 | ✅ OK |
| media-service | 8082 | 8082 | ✅ OK |
| feed-service | 8083 | 8083 | ✅ OK |
| auth-service | 8084 | 8084 | ✅ OK |
| comment-service | 8085 | 8085 | ✅ OK |
| social-graph-service | 8086 | 8086 | ✅ FIXED |
| messaging-service | 8087 | 8087 | ✅ OK |
| ml-model | 5000 | 5000 | ✅ OK |
## Port Conflicts
**No port conflicts detected!** ✅
All services use unique ports and are properly configured.
## Issues Fixed
1. ✅ Added `server.port=8080` to api-gateway/src/main/resources/application.properties
2. ✅ Added `server.port=8086` to social-graph-service/src/main/resources/application.properties
## Network Configuration
- Network Name: `social-backend-network`
- Driver: bridge
- All services are on the same network ✅
## Notes
- All PostgreSQL instances use different host ports (5432, 5433, 5434) to avoid conflicts
- Services communicate internally using service names (e.g., postgres-auth:5432)
- External access uses host ports as mapped in the compose file
