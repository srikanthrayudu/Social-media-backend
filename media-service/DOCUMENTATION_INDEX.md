# Media Service - Complete Documentation Index

This document provides a comprehensive index of all media-service documentation and diagrams.

## 📋 Documentation Files

### 1. README.md
**Purpose**: Quick start guide and service overview

**Contents**:
- Service overview and features
- Technology stack
- Getting started guide
- API endpoint reference
- Configuration examples
- Development setup
- Testing instructions
- Deployment guide

**When to use**: First-time setup, quick reference, operational guide

---

### 2. ARCHITECTURE.md
**Purpose**: Detailed architectural documentation

**Contents**:
- Clean Architecture layers explained
- Domain-Driven Design (DDD) patterns
- Component responsibilities
- Design patterns used
- Data flow diagrams (textual)
- Scalability considerations
- Future enhancements
- Security considerations

**When to use**: Understanding system design, making architectural decisions, onboarding developers

**Key Sections**:
- Domain Model (ReelAggregate, Value Objects)
- Layer Responsibilities (Presentation, Application, Domain, Infrastructure)
- Key Design Patterns (Aggregate, Repository, Factory, Strategy)
- Upload Reel Flow (detailed step-by-step)
- Technology Stack details

---

### 3. DATABASE_SCHEMA.md
**Purpose**: Complete database design documentation

**Contents**:
- Table structures with column details
- Entity relationships
- Embedded objects mapping
- Indexing strategy
- Query patterns and examples
- Sample data
- Migration strategy
- Performance tips

**When to use**: Database operations, query optimization, schema changes, data modeling

**Key Tables**:
- `REELS` - Main aggregate table
- `REEL_HASHTAGS` - Hashtag collection
- `REEL_TAGS` - Tag collection
- `REEL_CATEGORY_BOXES` - Category collection

---

## 🎨 Visual Diagrams (Mermaid)

### 1. architecture-diagram.mmd
**Type**: Component Diagram

**Shows**:
- All service layers (Presentation, Application, Domain, Infrastructure)
- Component relationships and dependencies
- External service integrations
- Data storage connections
- Service discovery

**Visual Elements**:
- Color-coded layers
- Dependency arrows
- Interface implementations
- Data flow paths

**Best viewed in**:
- GitHub (automatic rendering)
- VS Code with Mermaid extension
- [Mermaid Live Editor](https://mermaid.live)

---

### 2. upload-flow.mmd
**Type**: Sequence Diagram

**Shows**:
- Complete upload workflow from client to database
- Interaction between all components
- Media processing steps (FFmpeg)
- Storage operations (Local/S3)
- Error handling paths

**Phases Covered**:
1. Request Validation
2. Request Mapping
3. Domain Object Creation
4. Media Processing
5. Mark as Ready
6. Response
7. Error Handling

**Best for**: Understanding the end-to-end upload process

---

### 3. database-er-diagram.mmd
**Type**: Entity Relationship Diagram

**Shows**:
- Database tables and columns
- Primary keys and foreign keys
- One-to-many relationships
- Column data types and constraints

**Tables Visualized**:
- REELS (main table)
- REEL_HASHTAGS (1:N)
- REEL_TAGS (1:N)
- REEL_CATEGORY_BOXES (1:N)

**Best for**: Database design review, schema understanding

---

### 4. flow.mmd (existing)
**Type**: Flow Diagram

**Purpose**: Original flow diagram (if exists in your workspace)

---

## 🗂️ Quick Reference Guide

### For New Developers
**Read in this order**:
1. README.md (Overview & Setup)
2. ARCHITECTURE.md (System Design)
3. architecture-diagram.mmd (Visual Overview)
4. DATABASE_SCHEMA.md (Data Model)

### For Operations/DevOps
**Focus on**:
- README.md → Deployment section
- README.md → Configuration section
- README.md → Monitoring section

### For Database Administrators
**Focus on**:
- DATABASE_SCHEMA.md → Complete reference
- database-er-diagram.mmd → Visual schema

### For Frontend Developers
**Focus on**:
- README.md → API Endpoints
- Swagger UI at `http://localhost:8082/swagger-ui.html`

### For Architects/Tech Leads
**Focus on**:
- ARCHITECTURE.md → Complete architectural patterns
- architecture-diagram.mmd → Component relationships
- DATABASE_SCHEMA.md → Scalability considerations

---

## 📊 Architecture Summary

### Layers and Responsibilities

```
┌─────────────────────────────────────────────────────────┐
│  PRESENTATION LAYER                                     │
│  - MediaController (REST API)                           │
│  - Input validation                                     │
│  - Response formatting                                  │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│  APPLICATION LAYER                                      │
│  - ReelApplicationService (Use case orchestration)      │
│  - DTOs (Commands, Responses)                           │
│  - Mappers (Domain ↔ DTO)                              │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│  DOMAIN LAYER                                           │
│  - ReelAggregate (Aggregate Root)                       │
│  - Value Objects (CreatorInfo, MediaMetadata, etc.)     │
│  - ReelDomainService (Business logic)                   │
│  - IReelRepository (Interface)                          │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│  INFRASTRUCTURE LAYER                                   │
│  - ReelRepositoryImpl (JPA implementation)              │
│  - Storage Services (Local/S3)                          │
│  - ThumbnailService (FFmpeg)                            │
│  - Exception handlers                                   │
│  - Health indicators                                    │
└─────────────────────────────────────────────────────────┘
```

---

## 🔄 Data Flow Examples

### 1. Upload Flow
```
Client → Gateway → Controller → AppService → Aggregate → Repository → DB
                                     ↓
                              Storage Service → S3/Local
                                     ↓
                              Thumbnail Service → FFmpeg
```

### 2. Get Reel Flow
```
Client → Gateway → Controller → AppService → Repository → DB
                                     ↓
                                   Mapper
                                     ↓
                                 Response DTO
```

### 3. Record Interaction Flow
```
Client → Gateway → Controller → AppService → Aggregate
                                     ↓
                              Domain Service (calculate score)
                                     ↓
                              Repository → DB
```

---

## 🎯 Key Concepts

### Domain-Driven Design (DDD)

1. **Aggregate Root**: `ReelAggregate`
   - Entry point for all operations
   - Maintains invariants
   - Transaction boundary

2. **Value Objects**:
   - `CreatorInfo` - Immutable creator data
   - `MediaMetadata` - Content information
   - `MediaUrls` - Media locations
   - `InteractionStats` - Engagement metrics

3. **Domain Services**: `ReelDomainService`
   - Cross-aggregate operations
   - Engagement score calculation

4. **Repository Pattern**: `IReelRepository`
   - Abstraction over persistence
   - Implementation in infrastructure layer

### Clean Architecture Principles

1. **Dependency Rule**: Dependencies point inward
   - Presentation → Application → Domain ← Infrastructure
   
2. **Abstractions**: Domain defines interfaces
   - `IReelRepository` - defined in domain
   - `ReelRepositoryImpl` - implemented in infrastructure

3. **Separation of Concerns**: Each layer has clear responsibility

---

## 📦 Technology Mapping

| Layer | Technologies |
|-------|-------------|
| **Presentation** | Spring Web, Jackson, Swagger/OpenAPI |
| **Application** | Spring (Service, Transactional) |
| **Domain** | Pure Java (POJOs), JPA annotations |
| **Infrastructure** | Spring Data JPA, AWS SDK, FFmpeg |

---

## 🔍 How to Navigate the Documentation

### Scenario 1: "I want to understand the upload process"
1. Read: ARCHITECTURE.md → "Upload Reel Flow" section
2. View: upload-flow.mmd (visual sequence)
3. Code: Follow MediaController.upload() → ReelApplicationService.uploadReel()

### Scenario 2: "I need to add a new field to Reel"
1. Read: DATABASE_SCHEMA.md → Table structure
2. Update: ReelAggregate.java (domain model)
3. Update: Database schema (add column)
4. Update: ReelResponse DTO and mapper

### Scenario 3: "I want to add S3 storage"
1. Read: ARCHITECTURE.md → Storage Strategy section
2. Configure: application.yml → storage.type = s3
3. Set environment variables: AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY

### Scenario 4: "I need to optimize database queries"
1. Read: DATABASE_SCHEMA.md → Query Patterns section
2. Check: DATABASE_SCHEMA.md → Indexing Strategy
3. Use: EXPLAIN ANALYZE for query profiling

---

## 🚀 Quick Links

### Documentation
- [README.md](./README.md) - Quick start and API reference
- [ARCHITECTURE.md](./ARCHITECTURE.md) - System architecture
- [DATABASE_SCHEMA.md](./DATABASE_SCHEMA.md) - Database design

### Diagrams
- [architecture-diagram.mmd](./architecture-diagram.mmd) - Component diagram
- [upload-flow.mmd](./upload-flow.mmd) - Upload sequence
- [database-er-diagram.mmd](./database-er-diagram.mmd) - ER diagram

### API
- Swagger UI: http://localhost:8082/swagger-ui.html
- OpenAPI Spec: http://localhost:8082/v3/api-docs
- Postman Collection: [postman/Media Service.postman_collection.json](./postman/Media%20Service.postman_collection.json)

### Monitoring
- Health: http://localhost:8082/actuator/health
- Metrics: http://localhost:8082/actuator/metrics
- H2 Console: http://localhost:8082/h2-console (dev only)

---

## 📝 Documentation Standards

All documentation follows these principles:

1. **Completeness**: Cover all aspects of the service
2. **Clarity**: Use simple language and examples
3. **Visual Aids**: Diagrams for complex concepts
4. **Maintainability**: Keep docs in sync with code
5. **Accessibility**: Multiple formats (text, diagrams, code)

---

## 🔄 Keeping Documentation Updated

When making changes:

1. **Code Changes** → Update ARCHITECTURE.md if patterns change
2. **Schema Changes** → Update DATABASE_SCHEMA.md and database-er-diagram.mmd
3. **API Changes** → Update README.md API section and Swagger annotations
4. **New Features** → Update all relevant sections
5. **Diagrams** → Regenerate if structure changes

---

**Last Updated**: November 8, 2025  
**Documentation Version**: 1.0  
**Service Version**: 0.0.1-SNAPSHOT

