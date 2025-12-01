# Quick Start Guide (Post-Eureka Removal)
## Starting the Services
### Using Docker Compose
```bash
# Start all services
docker-compose up -d --build
# View logs
docker-compose logs -f
# Stop all services
docker-compose down
```
### Using Podman Compose
```bash
# Start all services
podman-compose up -d --build
# View logs
podman-compose logs -f
# Stop all services
podman-compose down
```
## Service Endpoints
All services are accessible through the API Gateway at `http://localhost:8080`
### External Access
- API Gateway: http://localhost:8080
- MinIO Console: http://localhost:9001
- RabbitMQ Management: http://localhost:15672
### Direct Service Access (for debugging)
- Auth Service: http://localhost:8084
- User Service: http://localhost:8081
- Media Service: http://localhost:8082
- Feed Service: http://localhost:8083
- Messaging Service: http://localhost:8087
- ML Model: http://localhost:5000
## Service Communication
Services communicate using **direct HTTP URLs** via Docker/Podman DNS:
- `http://auth-service:8084`
- `http://user-service:8081`
- `http://media-service:8082`
- `http://feed-service:8083`
- `http://messaging-service:8087`
- `http://ml-model:5000`
**No Eureka service discovery needed!**
## Health Checks
Check if services are running:
```bash
# API Gateway
curl http://localhost:8080/actuator/health
# Auth Service
curl http://localhost:8084/actuator/health
# User Service
curl http://localhost:8081/actuator/health
# Media Service
curl http://localhost:8082/actuator/health
# Feed Service
curl http://localhost:8083/actuator/health
# Messaging Service
curl http://localhost:8087/actuator/health
```
## Common Issues
### Service cannot connect to another service
- **Check:** Docker/Podman network connectivity
- **Solution:** Ensure all services are on the same network (`social-network`)
### Port already in use
- **Check:** Another instance is running
- **Solution:** `docker-compose down` or `podman-compose down` first
### Build failures
- **Check:** Maven dependencies
- **Solution:** Run `mvn clean install` to rebuild
## What Changed?
✅ **Removed:** Eureka Server (no longer needed)  
✅ **Updated:** All services use direct HTTP URLs  
✅ **Simplified:** Fewer dependencies, faster startup  
See `EUREKA_REMOVAL_COMPLETE.md` for full details.
