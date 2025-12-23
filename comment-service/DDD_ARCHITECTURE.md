# Domain-Driven Design Implementation Guide

## Comment Service - DDD Architecture Documentation

This document explains how Domain-Driven Design principles are applied in the Comment Service.

---

## Table of Contents
1. [DDD Strategic Patterns](#ddd-strategic-patterns)
2. [DDD Tactical Patterns](#ddd-tactical-patterns)
3. [Layered Architecture](#layered-architecture)
4. [Design Decisions](#design-decisions)
5. [Future Evolution](#future-evolution)

---

## DDD Strategic Patterns

### Bounded Context
The Comment Service represents a **Bounded Context** in the social media domain.

**Context Boundaries:**
- **Inside the context**: Comment, Reply, Thread, Content moderation
- **Outside the context**: User management, Post management, Social graph

**Integration Points:**
- PostId: Reference to posts from Post Service
- UserId: Reference to users from User Service
- These are modeled as Value Objects to maintain loose coupling

### Ubiquitous Language
Domain concepts use business terminology consistently across code, documentation, and communication:

| Business Term | Code Representation |
|--------------|---------------------|
| Comment | Comment (Aggregate Root) |
| Reply | Comment with parentCommentId |
| Thread | Hierarchical comment structure |
| Content | Content (Value Object) |
| Soft Delete | comment.delete() → placeholder |
| Prohibited Keywords | KeywordDetectionService |

---

## DDD Tactical Patterns

### 1. Aggregate Pattern

**Aggregate Root: Comment**

```java
public class Comment {
    // Identity
    private final CommentId id;
    
    // Invariants enforced by the aggregate
    - Must belong to exactly one post
    - Content must be valid
    - Deleted comments become placeholders
    - Cannot reply to deleted comments
}
```

**Why Comment is an Aggregate:**
- Has a clear identity (CommentId)
- Enforces business invariants
- Controls access to its internal state
- Maintains consistency boundaries

**Transaction Boundary:**
One Comment = One transaction. Changes to multiple comments require multiple transactions.

### 2. Entity vs Value Object

**Entities (Identity-based):**
- **Comment**: Has unique identity, lifecycle, and mutable state

**Value Objects (Value-based):**
- **CommentId**: Immutable identifier
- **Content**: Immutable text with validation
- **Timestamp**: Immutable temporal value
- **PostId, UserId**: Immutable references

**Key Distinction:**
```java
// Entities: Compared by ID
Comment c1 = Comment.create(...);
Comment c2 = Comment.create(...);
c1.equals(c2) // false - different identity

// Value Objects: Compared by value
Content content1 = Content.of("Hello");
Content content2 = Content.of("Hello");
content1.equals(content2) // true - same value
```

### 3. Domain Services

**KeywordDetectionService**

**Why it's a Domain Service:**
- Algorithm doesn't naturally belong to Comment or Content
- Operates on domain abstractions (Content value object)
- Encapsulates complex domain logic (KMP algorithm)
- Stateless operation

**Characteristics:**
- Framework-agnostic (no Spring annotations in domain service)
- Operates on domain types only
- Contains sophisticated business logic

### 4. Repository Pattern

**Interface (Domain Layer):**
```java
public interface CommentRepository {
    Comment save(Comment comment);
    Optional<Comment> findById(CommentId id);
    // ... domain-focused methods
}
```

**Implementation (Infrastructure Layer):**
```java
@Repository
public class InMemoryCommentRepository implements CommentRepository {
    // Technical implementation details
}
```

**Benefits:**
- Domain doesn't know about persistence technology
- Can swap implementations without changing domain
- Testable with mock implementations

### 5. Factory Pattern

**Aggregate Creation:**
```java
// Factory methods on Comment aggregate
Comment.createTopLevelComment(postId, userId, content);
Comment.createReply(postId, userId, content, parentId);
Comment.reconstitute(...); // for repository
```

**Why Factory Methods:**
- Encapsulate complex creation logic
- Ensure all invariants are satisfied
- Clear intent through naming
- Support different creation scenarios

---

## Layered Architecture

### Layer Responsibilities

```
┌─────────────────────────────────────────────────┐
│ PRESENTATION LAYER                               │
│ - REST Controllers                               │
│ - Exception Handlers                             │
│ - HTTP concerns only                             │
│ - CAN use Spring annotations                     │
└─────────────────────────────────────────────────┘
                      ↓
┌─────────────────────────────────────────────────┐
│ APPLICATION LAYER                                │
│ - Use Case orchestration                         │
│ - DTO ↔ Domain mapping                          │
│ - Transaction coordination                       │
│ - CAN use Spring annotations                     │
└─────────────────────────────────────────────────┘
                      ↓
┌─────────────────────────────────────────────────┐
│ DOMAIN LAYER                                     │
│ - Business logic and rules                       │
│ - Aggregates, Entities, Value Objects           │
│ - Domain Services                                │
│ - Repository Interfaces                          │
│ - MUST BE framework-agnostic                     │
│ - NO Spring annotations                          │
└─────────────────────────────────────────────────┘
                      ↓
┌─────────────────────────────────────────────────┐
│ INFRASTRUCTURE LAYER                             │
│ - Repository implementations                     │
│ - External service adapters                      │
│ - Configuration                                  │
│ - Technical concerns                             │
│ - CAN use Spring annotations                     │
└─────────────────────────────────────────────────┘
```

### Dependency Rule

**Key Principle:** Dependencies point INWARD

- Presentation → Application → Domain
- Infrastructure → Domain (implements interfaces)
- Domain → Nothing (completely independent)

**Example:**
```java
// ✅ Correct: Infrastructure implements domain interface
public class InMemoryCommentRepository implements CommentRepository {
    // Domain defines interface, infrastructure implements it
}

// ❌ Wrong: Domain depending on infrastructure
public interface CommentRepository extends JpaRepository {
    // Domain should NEVER depend on Spring Data JPA
}
```

---

## Design Decisions

### 1. Why In-Memory Storage?

**Academic & Educational Benefits:**
- Easy to understand and test
- No database setup required
- Demonstrates DDD principles without infrastructure complexity
- Fast feedback during development

**Production Migration Path:**
- Repository pattern makes swapping trivial
- No domain changes needed
- Just implement CommentRepository with JPA/JDBC

### 2. Why KMP Algorithm for Keywords?

**Educational Value:**
- Demonstrates algorithmic thinking in DDD
- Shows how algorithms fit into domain services
- O(n + m) complexity better than naive O(n*m)

**Practical Application:**
- Content moderation is a real domain concern
- Efficient multi-keyword detection
- Extensible to more sophisticated NLP

**Academic Justification:**
- Satisfies requirement for "algorithmic domain service"
- Operating on domain abstractions (Content)
- Not a simple CRUD operation

### 3. Why Soft Delete?

**Business Justification:**
- Maintains thread structure
- Prevents broken references
- Preserves conversation context
- Common in social media platforms

**Technical Implementation:**
```java
public void delete() {
    this.deleted = true;
    this.content = Content.of("[This comment has been deleted]");
    this.updatedAt = Timestamp.now();
}
```

### 4. Why Separate Thread Management?

**Decision:** Child comments are tracked by ID, not embedded

**Reasons:**
1. **Aggregate size**: Prevents large aggregates
2. **Performance**: Load threads on-demand
3. **Scalability**: Supports deep nesting
4. **Flexibility**: Easy to paginate replies

**Alternative (Rejected):**
```java
// ❌ Don't do this - bloated aggregate
private List<Comment> childComments; 
```

---

## Future Evolution

### Migration to PostgreSQL

**Step 1: Add Dependencies**
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
</dependency>
```

**Step 2: Create JPA Entity**
```java
@Entity
@Table(name = "comments")
public class CommentEntity {
    @Id
    private String id;
    // Map domain properties
    
    public Comment toDomain() {
        return Comment.reconstitute(...);
    }
    
    public static CommentEntity fromDomain(Comment comment) {
        // Map domain to entity
    }
}
```

**Step 3: Implement Repository**
```java
@Repository
public class JpaCommentRepository implements CommentRepository {
    
    @Autowired
    private CommentJpaRepository jpaRepository;
    
    @Override
    public Comment save(Comment comment) {
        CommentEntity entity = CommentEntity.fromDomain(comment);
        CommentEntity saved = jpaRepository.save(entity);
        return saved.toDomain();
    }
    
    // ... implement other methods
}
```

**Step 4: No Domain Changes Required!** ✅

### Migration to Event Sourcing

**Define Events:**
```java
public interface DomainEvent {
    CommentId getAggregateId();
    Instant getOccurredAt();
}

public class CommentCreated implements DomainEvent { }
public class CommentUpdated implements DomainEvent { }
public class CommentDeleted implements DomainEvent { }
```

**Event Store:**
```java
public interface EventStore {
    void append(CommentId id, List<DomainEvent> events);
    List<DomainEvent> getEvents(CommentId id);
}
```

**Rebuild Aggregate:**
```java
public class Comment {
    public static Comment fromEvents(List<DomainEvent> events) {
        // Replay events to rebuild state
    }
}
```

**Domain Changes:** Minimal - just add event generation

### Scaling Considerations

**Read/Write Separation (CQRS):**
- Write: Use current domain model
- Read: Denormalized views for threads
- Event-driven synchronization

**Caching Strategy:**
- Cache comment threads in Redis
- Invalidate on updates/deletes
- TTL-based expiration

**Sharding Strategy:**
- Shard by PostId
- Comments for same post on same shard
- Efficient thread loading

---

## SOLID Principles Applied

### Single Responsibility
- **Comment**: Manages comment lifecycle only
- **KeywordDetectionService**: Keyword detection only
- **CommentApplicationService**: Use case orchestration only

### Open/Closed
- **Repository**: Open for new implementations, closed for modification
- **KeywordDetectionService**: Can add new algorithms without changing interface

### Liskov Substitution
- Any `CommentRepository` implementation can replace another
- Behavior remains consistent

### Interface Segregation
- `CommentRepository`: Focused interface, not a generic CRUD repository
- Methods reflect domain operations, not database operations

### Dependency Inversion
- **High-level** (domain) doesn't depend on **low-level** (infrastructure)
- Both depend on abstractions (interfaces)

---

## Testing Strategy

### Domain Layer Tests
```java
@Test
void shouldEnforceBusinessRule() {
    // Test domain invariants
    // No Spring context needed
    // Pure unit tests
}
```

### Application Layer Tests
```java
@SpringBootTest
@Test
void shouldOrchestratUseCase() {
    // Integration tests
    // Real Spring context
    // Test use case flows
}
```

### API Layer Tests
```java
@WebMvcTest
@Test
void shouldHandleHttpRequest() {
    // Controller tests
    // Mock application service
    // Test HTTP concerns only
}
```

---

## Key Takeaways

1. **Domain is King**: Business logic lives in domain, nowhere else
2. **Framework Independence**: Domain has zero framework dependencies
3. **Clear Boundaries**: Each layer has distinct responsibilities
4. **Algorithm in Domain**: KMP algorithm is a domain service
5. **Future-Proof**: Can migrate persistence without domain changes
6. **Testable**: Each layer tested independently
7. **Maintainable**: Clear structure, easy to understand
8. **Scalable**: Design supports growth and evolution

---

## References

- **Domain-Driven Design** by Eric Evans
- **Implementing Domain-Driven Design** by Vaughn Vernon
- **Clean Architecture** by Robert C. Martin
- **Patterns of Enterprise Application Architecture** by Martin Fowler

---

**Document Version:** 1.0  
**Last Updated:** December 22, 2025  
**Author:** Comment Service Development Team

