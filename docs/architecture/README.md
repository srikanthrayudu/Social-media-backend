# Architecture Documentation

Core system architecture documentation for the Social Media Backend platform.

## 📁 Overview

This folder contains high-level architecture documentation. For detailed architecture diagrams, see the parent [docs/](../README.md) directory.

## 🏗️ Architecture Layers

### API Gateway Layer
- **Port:** 8080
- **Purpose:** Unified entry point for all client requests
- **Features:** JWT authentication, rate limiting, load balancing, circuit breaker

### Microservices Layer
- **auth-service** (8084) - Authentication & JWT management
- **user-service** (8081) - User profiles & preferences
- **media-service** (8082) - Media upload & storage (MinIO/S3)
- **feed-service** (8083) - Feed orchestration & ML ranking
- **messaging-service** (8087) - Real-time chat (WebSocket)
- **comment-service** (8085) - Threaded comments & reactions
- **social-graph-service** (8086) - Follow/unfollow relationships
- **ml-model-v1** (5000) - Java/Spring Boot AI recommendations

### Infrastructure Layer
- **PostgreSQL** - Service databases (authdb, userdb, mediadb, feeddb, messagingdb)
- **Redis** - Caching & session management
- **RabbitMQ** - Message queue
- **MinIO** - S3-compatible object storage

## 📐 Design Patterns

### Domain-Driven Design (DDD)
Services implementing DDD architecture:
- comment-service
- messaging-service
- ml-model-v1

### Communication Patterns
- **Synchronous:** REST APIs via Spring WebClient
- **Asynchronous:** RabbitMQ message queues
- **Real-time:** WebSocket for messaging

### Data Patterns
- Database per service
- Event-driven updates
- CQRS (where applicable)

---

[← Back to Documentation](../README.md)

