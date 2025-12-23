# Comment Service - DDD Implementation

## Overview

The Comment Service is a microservice responsible for managing user comments and threaded discussions on posts within a social media platform. This service is built using **strict Domain-Driven Design (DDD)** principles with Spring Boot.

## Architecture

### DDD Layering

The service follows a clean layered architecture:

```
┌─────────────────────────────────────────┐
│     Presentation Layer                   │
│  (REST Controllers, Exception Handlers)  │
└─────────────────────────────────────────┘
                  ↓
┌─────────────────────────────────────────┐
│     Application Layer                    │
│  (Use Cases, DTOs, Mappers)             │
└─────────────────────────────────────────┘
                  ↓
┌─────────────────────────────────────────┐
│     Domain Layer                         │
│  (Entities, Value Objects, Domain        │
│   Services, Repository Interfaces)       │
│  *** FRAMEWORK-AGNOSTIC ***              │
└─────────────────────────────────────────┘
                  ↓
┌─────────────────────────────────────────┐
│     Infrastructure Layer                 │
│  (Repository Implementations,            │
│   Configuration, Technical Concerns)     │
└─────────────────────────────────────────┘
```

## Domain Model

### Aggregate Root
- **Comment**: The main aggregate managing comment lifecycle and business rules

### Value Objects
- **CommentId**: Unique identifier for comments
- **PostId**: Reference to post from another bounded context
- **UserId**: Reference to user from another bounded context
- **Content**: Comment text with validation rules
- **Timestamp**: Temporal information with comparison logic

### Domain Rules Enforced
1. A comment must belong to exactly one post
2. Replies must reference a parent comment
3. Content length must be between 1 and 5000 characters
4. Deleted comments are soft-deleted (remain as placeholders)
5. Cannot reply to a deleted comment
6. Cannot modify a deleted comment

### Domain Services

#### KeywordDetectionService
Implements the **Knuth-Morris-Pratt (KMP)** algorithm for efficient keyword detection.

**Algorithm Complexity:**
- Time: O(n + m) where n = text length, m = pattern length
- Space: O(m) for the failure function

**Use Cases:**
- Content moderation
- Prohibited word detection
- Spam filtering

## Package Structure

```
com.example.commentservice/
│
├── domain/                          # DOMAIN LAYER (Framework-agnostic)
│   ├── aggregate/
│   │   └── Comment.java            # Aggregate Root
│   ├── valueobject/
│   │   ├── CommentId.java
│   │   ├── PostId.java
│   │   ├── UserId.java
│   │   ├── Content.java
│   │   └── Timestamp.java
│   ├── service/
│   │   └── KeywordDetectionService.java  # Domain algorithm
│   └── repository/
│       └── CommentRepository.java   # Repository interface
│
├── application/                     # APPLICATION LAYER
│   ├── service/
│   │   └── CommentApplicationService.java  # Use case orchestration
│   ├── dto/
│   │   ├── CreateCommentRequest.java
│   │   ├── CreateReplyRequest.java
│   │   ├── UpdateCommentRequest.java
│   │   ├── CommentResponse.java
│   │   └── CommentThreadResponse.java
│   └── mapper/
│       └── CommentMapper.java
│
├── infrastructure/                  # INFRASTRUCTURE LAYER
│   ├── persistence/
│   │   └── InMemoryCommentRepository.java  # In-memory implementation
│   └── config/
│       └── DomainServiceConfiguration.java
│
└── presentation/                    # PRESENTATION LAYER
    ├── controller/
    │   ├── CommentController.java
    │   └── PostCommentController.java
    └── exception/
        └── GlobalExceptionHandler.java
```

## API Endpoints

### Comment Operations

#### Create Comment
```http
POST /api/v1/comments
Content-Type: application/json

{
  "postId": "post-123",
  "authorId": "user-456",
  "content": "This is a great post!"
}
```

#### Create Reply
```http
POST /api/v1/comments/replies
Content-Type: application/json

{
  "postId": "post-123",
  "parentCommentId": "comment-789",
  "authorId": "user-456",
  "content": "I agree with your point!"
}
```

#### Get Comment
```http
GET /api/v1/comments/{commentId}
```

#### Update Comment
```http
PUT /api/v1/comments/{commentId}
Content-Type: application/json

{
  "content": "Updated content"
}
```

#### Delete Comment
```http
DELETE /api/v1/comments/{commentId}
```

#### Get Comment Replies
```http
GET /api/v1/comments/{commentId}/replies
```

#### Get Comment Thread (with nested replies)
```http
GET /api/v1/comments/{commentId}/thread
```

### Post Operations

#### Get Post Comments
```http
GET /api/v1/posts/{postId}/comments
```

Returns all top-level comments for a post.

## Running the Service

### Prerequisites
- Java 25
- Maven 3.8+

### Build
```bash
cd comment-service
mvn clean package
```

### Run
```bash
mvn spring-boot:run
```

The service will start on port **8085**.

### Test
```bash
# Run all tests
mvn test

# Run with coverage
mvn clean test jacoco:report
```

## Testing Examples

### Create a Comment
```bash
curl -X POST http://localhost:8085/api/v1/comments \
  -H "Content-Type: application/json" \
  -d '{
    "postId": "post-001",
    "authorId": "user-001",
    "content": "Great article! Very informative."
  }'
```

### Reply to Comment
```bash
curl -X POST http://localhost:8085/api/v1/comments/replies \
  -H "Content-Type: application/json" \
  -d '{
    "postId": "post-001",
    "parentCommentId": "comment-001",
    "authorId": "user-002",
    "content": "Thanks for sharing your thoughts!"
  }'
```

### Get Post Comments
```bash
curl http://localhost:8085/api/v1/posts/post-001/comments
```

### Get Comment Thread
```bash
curl http://localhost:8085/api/v1/comments/comment-001/thread
```

## Future Migration Paths

### PostgreSQL Migration
To migrate from in-memory storage to PostgreSQL:

1. Add Spring Data JPA dependency
2. Create JPA entity mappings
3. Implement `CommentRepository` using JpaRepository
4. Update configuration with database connection
5. **No domain layer changes required**

### Event Sourcing Migration
To migrate to event sourcing:

1. Define domain events (CommentCreated, CommentUpdated, etc.)
2. Implement event store
3. Rebuild aggregates from events
4. **No domain layer changes required**

### NoSQL Migration
To migrate to MongoDB/Cassandra:

1. Add appropriate driver dependencies
2. Create document/column mappings
3. Implement repository with NoSQL queries
4. **No domain layer changes required**

## Design Principles Applied

### DDD Principles
1. **Ubiquitous Language**: Domain concepts match business terminology
2. **Bounded Context**: Comment service is isolated from other contexts
3. **Aggregate Pattern**: Comment is the consistency boundary
4. **Value Objects**: Immutable objects for domain concepts
5. **Domain Services**: Algorithms that don't belong to entities
6. **Repository Pattern**: Abstract persistence concerns

### SOLID Principles
1. **Single Responsibility**: Each class has one reason to change
2. **Open/Closed**: Open for extension, closed for modification
3. **Liskov Substitution**: Repository implementations are substitutable
4. **Interface Segregation**: Focused interfaces
5. **Dependency Inversion**: Domain depends on abstractions

### Other Patterns
- **Factory Pattern**: Aggregate creation methods
- **Strategy Pattern**: KeywordDetectionService is swappable
- **Mapper Pattern**: Domain/DTO translation
- **Exception Translation**: Domain exceptions → HTTP responses

## Content Moderation

The service includes built-in keyword detection using the KMP algorithm. Prohibited keywords are configured in `DomainServiceConfiguration`:

```java
Set<String> prohibitedKeywords = new HashSet<>(Arrays.asList(
    "spam", "scam", "phishing", "hate", "abuse", "violence"
));
```

Comments containing prohibited keywords are rejected automatically.

## Performance Considerations

### Current Implementation (In-Memory)
- **Reads**: O(n) for filtering operations
- **Writes**: O(1) for insertions
- **Thread-Safe**: Uses ConcurrentHashMap

### Recommended for Production
- Use indexed database (PostgreSQL with btree indexes)
- Implement caching (Redis) for frequently accessed threads
- Consider read replicas for high-traffic scenarios
- Implement pagination for large comment threads

## Academic Notes

This implementation is suitable for:
- **Academic evaluation**: Demonstrates DDD, algorithms, and software engineering principles
- **Real-world scaling**: Can be migrated to production-ready persistence
- **Code reviews**: Clean separation of concerns
- **Teaching**: Shows proper layering and design patterns

## Key Takeaways

1. **Domain Layer is Pure**: No framework dependencies
2. **Algorithms in Domain**: KMP algorithm operates on domain abstractions
3. **Repository Abstraction**: Implementation can be swapped without domain changes
4. **Thin Controllers**: All logic delegated to application services
5. **Business Rules in Domain**: Enforced by aggregate and value objects

## License

This is an educational implementation for academic purposes.

