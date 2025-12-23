# Social Graph Service - DDD Implementation

## Overview

This is a **Domain-Driven Design (DDD)** implementation of a Social Graph Service using Spring Boot with a **pure in-memory** graph structure for local development.

**🔗 NOW INTEGRATED WITH MICROSERVICES ECOSYSTEM**
- ✅ Syncs with User Service via webhooks
- ✅ Notifies Feed Service for personalized feeds
- ✅ Supports Messaging Service privacy controls
- ✅ Integrated with Auth Service lifecycle events

> **See [MICROSERVICES_INTEGRATION.md](MICROSERVICES_INTEGRATION.md) for complete integration guide**

## Architecture

### DDD Layering

```
┌─────────────────────────────────────────┐
│   PRESENTATION LAYER (Controllers)      │
│   - REST API endpoints                  │
│   - DTOs for serialization              │
│   - HTTP concerns only                  │
└─────────────────────────────────────────┘
              ↓ depends on
┌─────────────────────────────────────────┐
│   APPLICATION LAYER (Use Cases)         │
│   - FollowUserUseCase                   │
│   - UnfollowUserUseCase                 │
│   - BlockUserUseCase                    │
│   - GetMutualConnectionsUseCase         │
│   - Orchestration, no business rules    │
└─────────────────────────────────────────┘
              ↓ depends on
┌─────────────────────────────────────────┐
│   DOMAIN LAYER (Core Business Logic)    │
│   - Entities: User (Aggregate Root)     │
│   - Value Objects: UserId, Relationship │
│   - Domain Services: MutualConnections  │
│   - Repository Interfaces (abstractions)│
│   - 100% FRAMEWORK INDEPENDENT          │
└─────────────────────────────────────────┘
              ↑ implemented by
┌─────────────────────────────────────────┐
│   INFRASTRUCTURE LAYER                   │
│   - InMemoryUserRepository              │
│   - InMemorySocialGraphRepository       │
│   - Spring Configuration                │
│   - Persistence implementation          │
└─────────────────────────────────────────┘
```

## Domain Model

### Aggregate Root: User

- **Identity**: `UserId` (Value Object)
- **Responsibilities**:
  - Manage outgoing relationships
  - Enforce business rules
  - Maintain consistency

### Value Objects

1. **UserId**: Immutable user identifier
2. **RelationshipType**: Enum (FOLLOWS, BLOCKS, TRUSTS)
3. **Relationship**: Directed connection between users

### Domain Rules (Enforced in Domain Layer)

1. ✅ A user cannot follow a blocked user
2. ✅ A user cannot trust a blocked user
3. ✅ Duplicate relationships are not allowed (idempotent)
4. ✅ A user cannot have a relationship with themselves
5. ✅ Blocking removes follow/trust relationships automatically

## Domain Service: MutualConnectionsService

Implements graph algorithms operating on domain abstractions:

- **Mutual Follows**: Set intersection of follower sets
- **Common Followers**: Users who follow both
- **Degree of Separation**: BFS traversal (6 degrees max)
- **Connection Suggestions**: Friends of friends algorithm

## Repository Pattern

### Domain Abstractions (Interfaces)

```java
// Domain layer - technology agnostic
interface UserRepository {
    User save(User user);
    Optional<User> findById(UserId userId);
    // ...
}

interface SocialGraphRepository {
    void addEdge(UserId source, UserId target, RelationshipType type);
    Set<UserId> getOutgoingNeighbors(UserId userId, RelationshipType type);
    // ...
}
```

### Current Implementation (Infrastructure Layer)

```java
// In-memory implementation using HashMap
class InMemorySocialGraphRepository implements SocialGraphRepository {
    // Adjacency lists: Map<UserId, Map<RelationshipType, Set<UserId>>>
    private final Map<UserId, Map<RelationshipType, Set<UserId>>> outgoingEdges;
    private final Map<UserId, Map<RelationshipType, Set<UserId>>> incomingEdges;
}
```

## API Endpoints

### Base URL: `/api/v1/social-graph`

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/follow` | Follow a user |
| POST | `/unfollow` | Unfollow a user |
| POST | `/block` | Block a user (removes follow/trust) |
| GET | `/users/{userId}/connections` | Get all connections for a user |
| GET | `/users/{userId}/followers` | Get followers |
| GET | `/users/{userId}/following` | Get following |
| GET | `/mutual-connections?userAId=X&userBId=Y` | Get mutual connections |
| GET | `/degree-of-separation?sourceUserId=X&targetUserId=Y` | Calculate degrees |

### Example Requests

#### Follow a User

```bash
curl -X POST http://localhost:8086/api/v1/social-graph/follow \
  -H "Content-Type: application/json" \
  -d '{
    "followerId": "user-123",
    "followeeId": "user-456"
  }'
```

#### Get User Connections

```bash
curl http://localhost:8086/api/v1/social-graph/users/user-123/connections?suggestionsLimit=10
```

Response:
```json
{
  "userId": "user-123",
  "following": ["user-456", "user-789"],
  "followers": ["user-111", "user-222"],
  "blockedUsers": [],
  "trustedUsers": ["user-456"],
  "suggestedConnections": ["user-333", "user-444"]
}
```

## Testing

### Run All Tests

```bash
cd social-graph-service
./mvnw test
```

### Test Coverage

- **Domain Layer**: 100% business rule coverage
- **Infrastructure Layer**: Repository implementation tests
- **Domain Service**: Graph algorithm correctness tests

## Running the Service

### Local Development

```bash
./mvnw spring-boot:run
```

Service starts on port **8086**.

### Build Docker Image

```bash
./mvnw clean package
podman build -t social-graph-service:latest .
```

## Future Migration Path

### From In-Memory to Distributed Graph Database

The architecture is designed for easy migration to production-grade backends:

#### Option 1: JanusGraph (Recommended)

1. Add JanusGraph dependencies
2. Create `JanusGraphSocialGraphRepository` implementing `SocialGraphRepository`
3. Update Spring configuration to return new implementation
4. **No changes to domain, application, or presentation layers**

Example mapping:
```java
// Current (In-Memory)
outgoingEdges.get(userId).get(RelationshipType.FOLLOWS);

// JanusGraph (Gremlin)
g.V().has("userId", userId).out("FOLLOWS").toList();
```

#### Option 2: ArangoDB (Multi-Model)

- Vertices: User documents
- Edges: Relationship documents
- Supports graph traversal + document queries

#### Option 3: Neo4j (Cypher)

- Uses Cypher query language
- Excellent for complex traversals
- Requires Cypher translation layer

### Migration Checklist

- [ ] Choose graph database backend
- [ ] Implement new repository classes
- [ ] Update `SocialGraphConfiguration.java` beans
- [ ] Add database connection properties
- [ ] Migrate data (if needed)
- [ ] Run integration tests
- [ ] Deploy

**Key Point**: Domain and application layers remain **100% unchanged** during migration.

## Design Decisions

### Why In-Memory?

- ✅ Zero infrastructure dependencies for development
- ✅ Fast feedback loop for testing
- ✅ Easy to understand implementation
- ✅ Proves domain model correctness
- ✅ Can run on any machine without Docker/DB

### Why DDD?

- ✅ Business logic isolated from framework
- ✅ Testable without Spring
- ✅ Clear boundaries between layers
- ✅ Easy to reason about domain rules
- ✅ Supports multiple implementations (in-memory, JanusGraph, etc.)

### Why Repository Pattern?

- ✅ Domain layer doesn't know about persistence
- ✅ Swappable implementations
- ✅ Supports multiple backends
- ✅ Clear abstraction for graph operations

## Performance Characteristics

### Current (In-Memory) Implementation

| Operation | Time Complexity | Space Complexity |
|-----------|----------------|------------------|
| Add Edge | O(1) | O(E) total edges |
| Remove Edge | O(1) | - |
| Get Neighbors | O(1) | O(k) where k = neighbors |
| Mutual Follows | O(min(n, m)) | O(min(n, m)) |
| BFS Traversal | O(V + E) | O(V) |
| Suggest Connections | O(V * k²) | O(V) |

### Future (JanusGraph) Implementation

- Distributed across cluster
- Disk-backed persistence
- ACID transactions
- Optimized for graph traversals
- Scales to billions of edges

## Project Structure

```
social-graph-service/
├── src/main/java/.../
│   ├── domain/
│   │   ├── model/
│   │   │   ├── User.java              (Aggregate Root)
│   │   │   ├── UserId.java            (Value Object)
│   │   │   ├── Relationship.java      (Value Object)
│   │   │   └── RelationshipType.java  (Enum)
│   │   ├── service/
│   │   │   └── MutualConnectionsService.java
│   │   └── repository/
│   │       ├── UserRepository.java
│   │       └── SocialGraphRepository.java
│   ├── application/
│   │   └── usecase/
│   │       ├── FollowUserUseCase.java
│   │       ├── UnfollowUserUseCase.java
│   │       ├── BlockUserUseCase.java
│   │       ├── GetUserConnectionsUseCase.java
│   │       └── GetMutualConnectionsUseCase.java
│   ├── infrastructure/
│   │   ├── persistence/
│   │   │   ├── InMemoryUserRepository.java
│   │   │   └── InMemorySocialGraphRepository.java
│   │   └── config/
│   │       ├── SocialGraphConfiguration.java
│   │       └── SecurityConfiguration.java
│   └── presentation/
│       ├── controller/
│       │   └── SocialGraphController.java
│       └── dto/
│           ├── FollowRequest.java
│           ├── UserConnectionsResponse.java
│           └── MutualConnectionsResponse.java
└── src/test/java/.../
    ├── domain/model/UserTest.java
    ├── domain/service/MutualConnectionsServiceTest.java
    └── infrastructure/persistence/InMemorySocialGraphRepositoryTest.java
```

## Academic Value

This implementation demonstrates:

1. **Clean Architecture**: Clear separation of concerns
2. **Domain-Driven Design**: Rich domain model with behavior
3. **SOLID Principles**: Single responsibility, dependency inversion
4. **Graph Algorithms**: BFS, set operations, traversal
5. **Repository Pattern**: Abstraction over persistence
6. **Value Objects**: Immutability and equality semantics
7. **Aggregate Pattern**: Consistency boundaries
8. **Domain Services**: Cross-aggregate logic
9. **Use Case Pattern**: Application orchestration
10. **Hexagonal Architecture**: Ports (interfaces) and adapters (implementations)

## License

This is educational/demonstration code for DDD principles.

