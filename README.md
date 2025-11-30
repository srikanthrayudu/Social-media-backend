# Social Media Backend - Microservices Architecture

A scalable social media platform backend built with Spring Boot microservices, featuring AI-powered content recommendations, real-time messaging, and media management.

## 🏗️ Architecture

- **API Gateway** (Port 8080) - Routes all client requests
- **Eureka Server** (Port 8761) - Service discovery
- **Auth Service** (Port 8084) - Authentication & JWT
- **User Service** (Port 8081) - User management
- **Media Service** (Port 8082) - Media uploads & storage
- **Feed Service** (Port 8083) - Content feed & recommendations
- **Messaging Service** (Port 8087) - Real-time chat
- **ML Model** (Port 5000) - AI recommendations (Python/Flask)

## 🚀 Quick Start

### Prerequisites
- Docker & Docker Compose
- Java 25 (for local development)
- Maven 3.9+ (for local development)

### Build and Run

```bash
# Clone the repository
git clone <repository-url>
cd social-media-backend

# Build all services locally and run in Docker
docker compose build
docker compose up -d

# Check service status
docker compose ps

# View logs
docker compose logs -f
```

### Access Points

- **API Gateway**: http://localhost:8080
- **Eureka Dashboard**: http://localhost:8761
- **MinIO Console**: http://localhost:9001 (admin/password)
- **RabbitMQ Management**: http://localhost:15672 (guest/guest)

## 📚 Documentation

All documentation is organized in the `docs/` directory by category. See [docs/README.md](docs/README.md) for the complete index.

### Quick Links

**Getting Started**
- [Getting Started Guide](docs/deployment/GETTING_STARTED.md) - Setup and installation
- [Docker Deployment](docs/deployment/DOCKER_DEPLOYMENT.md) - Docker configuration
- [Quick Start](docs/deployment/QUICK_START.md) - Fast setup guide

**Architecture & Design**
- [Architecture Overview](docs/architecture/ARCHITECTURE.md) - System design
- [Service Communication](docs/architecture/SERVICE_COMMUNICATION_ARCHITECTURE.md) - Inter-service patterns
- [DDD Architecture](docs/architecture/DDD_ARCHITECTURE_INDEX.md) - Domain-driven design

**Services**
- [API Reference](docs/services/API_REFERENCE.md) - REST API endpoints
- [User Service](docs/services/USER_SERVICE_DOCUMENTATION_INDEX.md) - User management
- [Microservices Guide](docs/services/MICROSERVICES_QUICKSTART.md) - Service overview

**Security**
- [JWT Implementation](docs/security/JWT_IMPLEMENTATION_SUMMARY.md) - Authentication
- [Security Audit](docs/security/SECURITY_AUDIT_SUMMARY.md) - Security review

**Frontend**
- [Frontend Integration](docs/frontend/FRONTEND_INTEGRATION_SUMMARY.md) - Frontend setup
- [Frontend API Guide](docs/frontend/FRONTEND_API_GUIDE.md) - API usage

**Implementation Details**
- [15 Categories](docs/implementation/15_CATEGORIES_IMPLEMENTATION.md) - Content categories
- [AI/ML Documentation](docs/implementation/AIML_DOCUMENTATION_QUICK_REFERENCE.md) - ML integration
- [RabbitMQ Setup](docs/implementation/RABBITMQ_IMPLEMENTATION_SUMMARY.md) - Message queue
- [Webhook Implementation](docs/implementation/WEBHOOK_IMPLEMENTATION_SUMMARY.md) - Webhooks

**Future Plans**
- [Future Architecture](docs/future/FUTURE_ARCHITECTURE_INDEX.md) - Planned features
- [Roadmap](docs/future/FUTURE_ARCHITECTURE_COMPLETION.md) - Development roadmap

### Documentation Categories

Browse documentation by category in the `docs/` directory:

- 📁 **architecture/** - System architecture and design patterns
- 📁 **deployment/** - Setup, deployment, and Docker guides
- 📁 **services/** - Service-specific documentation and APIs
- 📁 **security/** - Security, authentication, and JWT
- 📁 **frontend/** - Frontend integration and APIs
- 📁 **implementation/** - Technical implementation details
- 📁 **testing/** - Testing guides and results
- 📁 **quick-reference/** - Quick reference cards and cheat sheets
- 📁 **future/** - Future architecture and roadmap
- 📁 **status/** - Project status and completion reports

See [Complete Documentation Index →](docs/README.md)

## 🛠️ Technology Stack

### Backend Services (Java)
- Spring Boot 3.x
- Spring Cloud Gateway
- Spring Cloud Netflix Eureka
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL
- MongoDB

### ML Service (Python)
- Flask
- PyTorch
- Transformers

### Infrastructure
- Docker & Docker Compose
- RabbitMQ (Message Queue)
- Redis (Caching)
- MinIO (Object Storage - S3 compatible)

## 🏃 Development

### Building Individual Services

```bash
# Build a specific service
docker compose build <service-name>

# Example: Build auth-service
docker compose build auth-service

# Restart a service
docker compose restart <service-name>
```

### Local Development

Each service can be run locally for development:

```bash
cd <service-directory>
mvn spring-boot:run
```

Make sure required infrastructure (databases, Redis, RabbitMQ) is running.

## 🗄️ Database Setup

The system uses multiple databases:

- **PostgreSQL** (3 instances)
  - `authdb` (Port 5432) - Auth Service
  - `userdb` (Port 5434) - User Service  
  - `mediadb` (Port 5433) - Media Service

- **MongoDB** (Port 27017) - Messaging Service

All databases are automatically created and initialized via Docker Compose.

## 🔐 Security

- JWT-based authentication
- API Gateway enforces authentication
- Service-to-service communication via Eureka
- Secure password hashing with BCrypt

## 📊 Monitoring

- **Eureka Dashboard** - Service health and registration
- **Spring Actuator** - Health checks on all services
- **Docker Health Checks** - Container health monitoring

Access health endpoints:
```bash
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8084/actuator/health  # Auth Service
curl http://localhost:8081/actuator/health  # User Service
```

## 🧪 Testing

```bash
# Run tests for all services
./mvnw test

# Run tests for specific service
cd <service-directory>
mvn test
```

## 📝 API Usage

### Authentication

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
  }'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user@example.com",
    "password": "password123"
  }'
```

### Using the API

```bash
# Get user profile (with JWT token)
curl http://localhost:8080/api/users/profile \
  -H "Authorization: Bearer <your-jwt-token>"
```

## 🐛 Troubleshooting

### Services not starting
```bash
# Check logs
docker compose logs <service-name>

# Check all containers
docker compose ps

# Restart all services
docker compose restart
```

### Database connection issues
```bash
# Restart databases
docker compose restart postgres-auth postgres-user postgres-media mongodb

# Wait for databases to be ready, then restart services
docker compose restart auth-service user-service media-service messaging-service
```

### Health check failures
```bash
# Check individual service health
docker inspect <container-name> --format='{{.State.Health.Status}}'

# View health check logs
docker logs <container-name> 2>&1 | grep health
```

## 📦 Project Structure

```
social-media-backend/
├── api-gateway/           # API Gateway service
├── auth-service/          # Authentication service
├── eureka-server/         # Service discovery
├── feed-service/          # Content feed service
├── media-service/         # Media management
├── messaging-service/     # Real-time messaging
├── user-service/          # User management
├── ml-model/              # ML recommendation service
├── docs/                  # Technical documentation
├── docker-compose.yml     # Docker orchestration
└── README.md             # This file
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## 📄 License

[Add your license information here]

## 🔗 Links

- [Full Architecture Documentation](ARCHITECTURE.md)
- [API Documentation](API_REFERENCE.md)
- [Docker Guide](DOCKER_DEPLOYMENT.md)
- [Technical Docs](docs/)

## 💡 Support

For issues and questions:
1. Check the documentation in `/docs`
2. Review [GETTING_STARTED.md](GETTING_STARTED.md)
3. Check Docker logs for errors
4. Open an issue on the repository

---

**Version:** 1.0.0  
**Last Updated:** December 2025

