# Media Service

> A Domain-Driven Design (DDD) microservice for managing video content (reels) in a social media platform.

## 📋 Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Getting Started](#getting-started)
- [API Endpoints](#api-endpoints)
- [Documentation](#documentation)

## 🎯 Overview

The Media Service is a core microservice responsible for:

- **Video Upload & Storage**: Handle multipart file uploads and store videos (Local/S3)
- **Thumbnail Generation**: Automatically generate video thumbnails using FFmpeg
- **Metadata Management**: Store and query video metadata (title, description, tags, categories)
- **Interaction Tracking**: Record and aggregate views, likes, and shares
- **Content Discovery**: Search and filter reels by category, creator, or popularity

### Service Details

- **Port**: `8082`
- **Service Name**: `media-service`
- **Registers with**: Eureka Server (`:8761`)
- **Accessed via**: API Gateway (`:8080/media/**`)

## 🏗️ Architecture

The service follows **Clean Architecture** and **Domain-Driven Design** principles with four distinct layers:

```
┌─────────────────┐
│  Presentation   │  ← REST Controllers, DTOs
├─────────────────┤
│  Application    │  ← Use Cases, Orchestration
├─────────────────┤
│    Domain       │  ← Business Logic, Entities
├─────────────────┤
│ Infrastructure  │  ← Persistence, Storage, External Services
└─────────────────┘
```

### Key Components

- **ReelAggregate**: Core domain entity (aggregate root)
- **Value Objects**: CreatorInfo, MediaMetadata, MediaUrls, InteractionStats
- **Domain Services**: ReelDomainService (engagement scoring)
- **Application Services**: ReelApplicationService (workflow orchestration)
- **Infrastructure Services**: Storage (Local/S3), Thumbnails (FFmpeg), JPA Repository

### Visual Diagrams

- [Architecture Diagram](./architecture-diagram.mmd) - Complete service architecture
- [Upload Flow](./upload-flow.mmd) - Detailed upload sequence
- [Database ER Diagram](./database-er-diagram.mmd) - Database schema
- [System Context](./system-context.mmd) - System-level view

## ✨ Features

### Core Features

- ✅ **Multipart Video Upload**: Handle large video files with multipart/form-data
- ✅ **Automatic Thumbnail Generation**: Extract frame at 1 second using FFmpeg
- ✅ **Dual Storage Support**: Local filesystem or AWS S3
- ✅ **Rich Metadata**: Title, description, hashtags, tags, category boxes
- ✅ **Interaction Tracking**: Views, likes, shares with engagement scoring
- ✅ **Pagination**: Efficient listing with page/size parameters
- ✅ **Filtering**: By creator, category, or hashtag
- ✅ **Health Monitoring**: Health checks for storage and database
- ✅ **Service Discovery**: Auto-registration with Eureka

### Advanced Features

- ✅ **Video Duration Extraction**: Using FFmpeg probe
- ✅ **Engagement Scoring**: Weighted algorithm (views×1 + likes×5 + shares×10)
- ✅ **Status Lifecycle**: UPLOADING → READY/FAILED
- ✅ **Demo Data Generation**: Auto-generate test reels for development
- ✅ **OpenAPI Documentation**: Swagger UI for API exploration

## 🛠️ Technology Stack

### Core Framework
- **Spring Boot 3.5.6** - Application framework
- **Spring Data JPA** - Data persistence
- **Spring Web** - REST API
- **Spring Cloud** - Service discovery (Eureka Client)

### Database
- **H2** - In-memory database (development)
- **PostgreSQL** - Production database
- **Hibernate** - ORM framework

### Storage & Processing
- **AWS SDK 2.25.67** - S3 integration
- **FFmpeg** - Video processing and thumbnail generation

### Documentation & API
- **SpringDoc OpenAPI 2.6.0** - API documentation
- **Swagger UI** - Interactive API explorer

### Build & Runtime
- **Maven** - Dependency management
- **Java 25** - Programming language
- **Docker** - Containerization

## 🚀 Getting Started

### Prerequisites

1. **Java 25** installed
2. **Maven** installed
3. **FFmpeg** installed (for thumbnail generation)
   - Windows: Download from [ffmpeg.org](https://ffmpeg.org/download.html)
   - Linux: `sudo apt-get install ffmpeg`
   - Mac: `brew install ffmpeg`
4. **Eureka Server** running on `:8761` (optional but recommended)

### Installation

1. **Navigate to media-service**
   ```bash
   cd social-backend/media-service
   ```

2. **Build the project**
   ```bash
   mvnw clean install
   ```

3. **Run the service**
   ```bash
   mvnw spring-boot:run
   ```

4. **Verify service is running**
   ```bash
   curl http://localhost:8082/actuator/health
   ```

### Quick Start with Docker

```bash
docker build -t media-service .
docker run -p 8082:8082 media-service
```

## 📡 API Endpoints

### Upload Reel
```http
POST /media/reels
Content-Type: multipart/form-data

Parameters:
- file: MultipartFile (required)
- creatorId: string (required)
- title: string (required)
- description: string (optional)
- hashtags: string[] (optional)
- tags: string[] (optional)
- categoryBoxes: string[] (optional)
```

### Get Reel by ID
```http
GET /media/reels/{id}
```

### List Reels
```http
GET /media/reels?page=0&size=20&category=tech&creatorId=user123
```

### Record Interaction
```http
POST /media/reels/{id}/interaction?type=VIEW
Types: VIEW, LIKE, SHARE
```

### Generate Demo Data
```http
POST /media/reels/autogen?count=20
```

### OpenAPI Documentation
- Swagger UI: `http://localhost:8082/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8082/v3/api-docs`

## 📚 Documentation

Comprehensive documentation is available:

1. **[DOCUMENTATION_INDEX.md](./DOCUMENTATION_INDEX.md)** ⭐ START HERE
   - How to navigate all documentation
   - Quick reference by role
   - Architecture summary

2. **[ARCHITECTURE.md](./ARCHITECTURE.md)** - Complete architecture documentation
   - Clean Architecture layers
   - Domain model
   - Design patterns
   - Data flows

3. **[DATABASE_SCHEMA.md](./DATABASE_SCHEMA.md)** - Database schema documentation
   - Table structures
   - Relationships
   - Indexes
   - Query patterns

4. **Mermaid Diagrams**
   - [architecture-diagram.mmd](./architecture-diagram.mmd) - Service architecture
   - [upload-flow.mmd](./upload-flow.mmd) - Upload sequence
   - [database-er-diagram.mmd](./database-er-diagram.mmd) - ER diagram
   - [system-context.mmd](./system-context.mmd) - System context

## 🧪 Testing

### Unit Tests
```bash
mvnw test
```

### Manual Testing

**Health Check:**
```bash
curl http://localhost:8082/actuator/health
```

**Generate Demo Data:**
```bash
curl -X POST http://localhost:8082/media/reels/autogen?count=10
```

**List Reels:**
```bash
curl http://localhost:8082/media/reels
```

## 🐳 Deployment

### Docker Build
```bash
docker build -t media-service:latest .
```

### Docker Compose
```bash
docker-compose up -d
```

## 🔍 Monitoring

- Health: `http://localhost:8082/actuator/health`
- Metrics: `http://localhost:8082/actuator/metrics`
- H2 Console: `http://localhost:8082/h2-console` (dev only)

## 🤝 Integration with Other Services

**Depends On:**
- **Eureka Server** (`:8761`) - Service discovery
- **API Gateway** (`:8080`) - Request routing

**Used By:**
- **Feed Service** (`:8083`) - Consumes reels for feed generation
- **Frontend** - Direct consumption via API Gateway

## 📧 Support

For detailed information, please check:
- [Documentation Index](./DOCUMENTATION_INDEX.md) - Complete guide
- [Architecture Documentation](./ARCHITECTURE.md) - System design
- [Database Schema](./DATABASE_SCHEMA.md) - Data model
- Swagger UI: `http://localhost:8082/swagger-ui.html`

---

**Status**: ✅ Production Ready  
**Version**: 0.0.1-SNAPSHOT  
**Last Updated**: November 8, 2025

