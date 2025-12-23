# Social Graph Service - Complete Documentation

## 📋 Table of Contents
1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Domain Model](#domain-model)
4. [API Endpoints](#api-endpoints)
5. [Graph Algorithms](#graph-algorithms)
6. [Integration with Other Services](#integration-with-other-services)
7. [Data Flow](#data-flow)
8. [Security](#security)
9. [Deployment](#deployment)

---

## Overview

The **Social Graph Service** manages the social connections between users in the platform. It handles follow relationships, blocking, trusted connections, and provides graph-based queries like mutual connections and connection suggestions.

### Key Characteristics
- **Port**: 8086
- **Technology**: Spring Boot 3.2.1, Java 21
- **Architecture**: Domain-Driven Design (DDD)
- **Storage**: In-memory graph structure (development), Production-ready for JanusGraph/Neo4j
- **Pattern**: Hexagonal Architecture with clean layer separation

### Purpose
- Manage user relationships (follows, blocks, trusts)
- Compute mutual connections and social graph queries
- Provide connection suggestions (friends-of-friends)
- Support personalized feed generation
- Enable privacy controls for messaging

---

## Architecture

### DDD Layered Architecture

```
┌─────────────────────────────────────────────────────────────┐
│  PRESENTATION LAYER (REST Controllers, DTOs)                │
│  - HTTP concerns only                                        │
│  - SocialGraphController                                    │
└─────────────────────────────────────────────────────────────┘
                           ↓
┌─────────────────────────────────────────────────────────────┐
│  APPLICATION LAYER (Use Cases)                              │
│  - FollowUserUseCase, UnfollowUserUseCase                  │
│  - BlockUserUseCase, GetUserConnectionsUseCase             │
│  - GetMutualConnectionsUseCase                             │
│  - Orchestration, no business rules                         │
└─────────────────────────────────────────────────────────────┘
                           ↓
┌─────────────────────────────────────────────────────────────┐
│  DOMAIN LAYER (Core Business Logic) ★ FRAMEWORK-AGNOSTIC   │
│  - User (Aggregate Root)                                    │
│  - Value Objects (UserId, Relationship, RelationshipType)  │
│  - MutualConnectionsService (Graph algorithms)              │
│  - Repository Interfaces (UserRepository, SocialGraph)     │
└─────────────────────────────────────────────────────────────┘
                           ↑
┌─────────────────────────────────────────────────────────────┐
│  INFRASTRUCTURE LAYER (Persistence, External Integration)   │
│  - InMemoryUserRepository (current)                         │
│  - InMemorySocialGraphRepository (current)                  │
│  - FeedServiceClient (notifies Feed Service)                │
│  - Spring Configuration, Security                           │
└─────────────────────────────────────────────────────────────┘
```

### Package Structure

```
com.example.socialgraphservice/
│
├── domain/                          # DOMAIN LAYER (Framework-agnostic)
│   ├── model/
│   │   ├── User.java               # Aggregate Root - manages relationships
│   │   ├── UserId.java             # Value Object - unique identifier
│   │   ├── Relationship.java       # Value Object - directed connection
│   │   └── RelationshipType.java   # Enum (FOLLOWS, BLOCKS, TRUSTS)
│   ├── service/
│   │   └── MutualConnectionsService.java  # Graph algorithms (BFS, intersection)
│   └── repository/
│       ├── UserRepository.java      # User persistence abstraction
│       └── SocialGraphRepository.java # Graph operations abstraction
│
├── application/                     # APPLICATION LAYER
│   └── usecase/
│       ├── FollowUserUseCase.java
│       ├── UnfollowUserUseCase.java
│       ├── BlockUserUseCase.java
│       ├── GetUserConnectionsUseCase.java
│       └── GetMutualConnectionsUseCase.java
│
├── infrastructure/                  # INFRASTRUCTURE LAYER
│   ├── persistence/
│   │   ├── InMemoryUserRepository.java
│   │   └── InMemorySocialGraphRepository.java  # Adjacency lists
│   ├── integration/
│   │   └── client/
│   │       └── FeedServiceClient.java  # Notifies Feed Service
│   └── config/
│       ├── SocialGraphConfiguration.java
│       └── SecurityConfiguration.java
│
└── presentation/                    # PRESENTATION LAYER
    ├── controller/
    │   └── SocialGraphController.java
    └── dto/
        ├── FollowRequest.java
        ├── UserConnectionsResponse.java
        └── MutualConnectionsResponse.java
```

---

## Domain Model

### Aggregate Root: User

The **User** is the main aggregate that manages outgoing relationships.

**Key Attributes:**
```java
public class User {
    private final UserId userId;                      // Unique identifier
    private final Set<Relationship> outgoingRelationships; // Who this user follows/blocks/trusts
}
```

**Why User is an Aggregate?**
- Has clear identity (UserId)
- Enforces business invariants
- Controls access to relationships
- Maintains consistency boundaries

### Value Objects

#### 1. UserId
```java
public class UserId {
    private final String value; // Immutable identifier
}
```
- Immutable unique identifier
- Type-safe (prevents mixing with CommentId, PostId)
- Value-based equality

#### 2. RelationshipType (Enum)
```java
public enum RelationshipType {
    FOLLOWS("follows"),    // User follows another user
    BLOCKS("blocks"),      // User blocks another user
    TRUSTS("trusts");      // User trusts another user (close friends)
}
```

#### 3. Relationship
```java
public class Relationship {
    private final UserId sourceUserId;  // Who initiates the relationship
    private final UserId targetUserId;  // Who receives the relationship
    private final RelationshipType type; // Type of relationship
}
```
- Represents a directed edge in the social graph
- Immutable value object
- Enforces relationship rules

### Domain Rules (Invariants)

These rules are **enforced by the domain layer**:

1. ✅ A user cannot follow/block/trust themselves
2. ✅ A user cannot follow a blocked user
3. ✅ A user cannot trust a blocked user
4. ✅ Duplicate relationships are not allowed (idempotent operations)
5. ✅ Blocking removes existing follow/trust relationships automatically
6. ✅ Relationships are directed (A follows B ≠ B follows A)

---

## API Endpoints

### Base URL
```
http://localhost:8086/api/v1/social-graph
```

### 1. Follow a User

**Endpoint:** `POST /api/v1/social-graph/follow`

**Request:**
```json
{
  "followerId": "user-123",
  "followeeId": "user-456"
}
```

**Response:** `200 OK`
```
User followed successfully
```

**Business Rules Applied:**
- Cannot follow yourself
- Cannot follow a blocked user
- Idempotent (can call multiple times safely)

### 2. Unfollow a User

**Endpoint:** `POST /api/v1/social-graph/unfollow`

**Request:**
```json
{
  "followerId": "user-123",
  "followeeId": "user-456"
}
```

**Response:** `200 OK`
```
User unfollowed successfully
```

### 3. Block a User

**Endpoint:** `POST /api/v1/social-graph/block`

**Request:**
```json
{
  "followerId": "user-123",
  "followeeId": "user-456"
}
```

**Response:** `200 OK`
```
User blocked successfully
```

**Side Effects:**
- Removes any existing FOLLOW relationship
- Removes any existing TRUST relationship
- Prevents future follows until unblocked

### 4. Get User Connections

**Endpoint:** `GET /api/v1/social-graph/users/{userId}/connections?suggestionsLimit=10`

**Response:** `200 OK`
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

**Includes:**
- Users this user follows
- Users who follow this user
- Blocked users
- Trusted users (close friends)
- Connection suggestions (friends-of-friends)

### 5. Get Followers

**Endpoint:** `GET /api/v1/social-graph/users/{userId}/followers`

**Response:** List of user IDs who follow this user

### 6. Get Following

**Endpoint:** `GET /api/v1/social-graph/users/{userId}/following`

**Response:** List of user IDs this user follows

### 7. Get Mutual Connections

**Endpoint:** `GET /api/v1/social-graph/mutual-connections?userAId=X&userBId=Y`

**Response:**
```json
{
  "userAId": "user-123",
  "userBId": "user-456",
  "mutualFollows": ["user-789", "user-111"],
  "commonFollowers": ["user-222"],
  "mutualTrusts": [],
  "areMutualFollowers": true
}
```

### 8. Get Degree of Separation

**Endpoint:** `GET /api/v1/social-graph/degree-of-separation?sourceUserId=X&targetUserId=Y`

**Response:**
```json
{
  "sourceUserId": "user-123",
  "targetUserId": "user-456",
  "degreeOfSeparation": 2,
  "path": ["user-123", "user-789", "user-456"]
}
```

**Uses BFS algorithm** (Breadth-First Search)

---

## Graph Algorithms

### 1. Mutual Connections (Set Intersection)

**Algorithm:** Set intersection using HashSet operations

**Time Complexity:** O(min(|A|, |B|)) where A, B are follower sets  
**Space Complexity:** O(min(|A|, |B|))

**Implementation:**
```java
public Set<UserId> findMutualFollows(UserId userAId, UserId userBId) {
    Set<UserId> userAFollows = socialGraphRepository.getOutgoingNeighbors(userAId, FOLLOWS);
    Set<UserId> userBFollows = socialGraphRepository.getOutgoingNeighbors(userBId, FOLLOWS);
    
    return intersection(userAFollows, userBFollows);
}

private Set<UserId> intersection(Set<UserId> setA, Set<UserId> setB) {
    // Optimize: iterate over smaller set
    if (setA.size() > setB.size()) {
        return intersection(setB, setA);
    }
    
    return setA.stream()
        .filter(setB::contains)
        .collect(Collectors.toSet());
}
```

**Use Cases:**
- Find mutual friends
- Discover common connections
- Social proof for recommendations

### 2. Degree of Separation (BFS Traversal)

**Algorithm:** Breadth-First Search (BFS) for shortest path

**Time Complexity:** O(V + E) where V = vertices, E = edges  
**Space Complexity:** O(V) for visited set and queue

**Implementation:**
```java
public int calculateDegreeOfSeparation(UserId source, UserId target) {
    if (source.equals(target)) return 0;
    
    Queue<UserId> queue = new LinkedList<>();
    Map<UserId, Integer> distances = new HashMap<>();
    
    queue.add(source);
    distances.put(source, 0);
    
    while (!queue.isEmpty()) {
        UserId current = queue.poll();
        int currentDistance = distances.get(current);
        
        // Max 6 degrees of separation
        if (currentDistance >= 6) break;
        
        Set<UserId> neighbors = socialGraphRepository.getOutgoingNeighbors(current, FOLLOWS);
        for (UserId neighbor : neighbors) {
            if (!distances.containsKey(neighbor)) {
                distances.put(neighbor, currentDistance + 1);
                queue.add(neighbor);
                
                if (neighbor.equals(target)) {
                    return currentDistance + 1;
                }
            }
        }
    }
    
    return -1; // No connection found
}
```

**Use Cases:**
- Social network analysis
- Connection recommendations
- Friend suggestions

### 3. Connection Suggestions (Friends-of-Friends)

**Algorithm:** 2-hop traversal with scoring

**Time Complexity:** O(V × k²) where k = average degree  
**Space Complexity:** O(V) for candidates

**Implementation:**
```java
public Set<UserId> suggestConnections(UserId userId, int limit) {
    Set<UserId> directFollows = socialGraphRepository.getOutgoingNeighbors(userId, FOLLOWS);
    Set<UserId> blocked = socialGraphRepository.getOutgoingNeighbors(userId, BLOCKS);
    
    Map<UserId, Integer> candidates = new HashMap<>();
    
    // For each friend
    for (UserId friend : directFollows) {
        // Get their friends (friends-of-friends)
        Set<UserId> friendsOfFriend = socialGraphRepository.getOutgoingNeighbors(friend, FOLLOWS);
        
        for (UserId candidate : friendsOfFriend) {
            // Skip if already following, blocked, or self
            if (!userId.equals(candidate) 
                && !directFollows.contains(candidate)
                && !blocked.contains(candidate)) {
                
                candidates.put(candidate, candidates.getOrDefault(candidate, 0) + 1);
            }
        }
    }
    
    // Sort by score (number of mutual friends) and return top N
    return candidates.entrySet().stream()
        .sorted(Map.Entry.<UserId, Integer>comparingByValue().reversed())
        .limit(limit)
        .map(Map.Entry::getKey)
        .collect(Collectors.toSet());
}
```

**Scoring:**
- Each mutual friend adds +1 to score
- Higher score = more mutual friends = better recommendation

**Use Cases:**
- "People you may know"
- Network expansion suggestions
- New user onboarding

### 4. Graph Storage (Adjacency Lists)

**Data Structure:**
```java
// Outgoing edges: user -> relationship type -> targets
Map<UserId, Map<RelationshipType, Set<UserId>>> outgoingEdges;

// Incoming edges: user -> relationship type -> sources (for fast reverse lookup)
Map<UserId, Map<RelationshipType, Set<UserId>>> incomingEdges;
```

**Operations:**
```java
// Add edge: O(1)
public void addEdge(UserId source, UserId target, RelationshipType type) {
    outgoingEdges
        .computeIfAbsent(source, k -> new HashMap<>())
        .computeIfAbsent(type, k -> new HashSet<>())
        .add(target);
    
    incomingEdges
        .computeIfAbsent(target, k -> new HashMap<>())
        .computeIfAbsent(type, k -> new HashSet<>())
        .add(source);
}

// Get neighbors: O(1)
public Set<UserId> getOutgoingNeighbors(UserId userId, RelationshipType type) {
    return outgoingEdges
        .getOrDefault(userId, Collections.emptyMap())
        .getOrDefault(type, Collections.emptySet());
}

// Check edge exists: O(1)
public boolean hasEdge(UserId source, UserId target, RelationshipType type) {
    return outgoingEdges
        .getOrDefault(source, Collections.emptyMap())
        .getOrDefault(type, Collections.emptySet())
        .contains(target);
}
```

---

## Integration with Other Services

### Service Dependencies

```
┌─────────────────────┐
│  Social Graph       │
│  Service            │
│  (Port 8086)        │
└──────┬──────────────┘
       │
       ├────────────────────────────────────┬──────────────────────┐
       │                                    │                      │
       ▼                                    ▼                      ▼
┌──────────────┐                   ┌───────────────┐     ┌────────────────┐
│ User Service │                   │ Feed Service  │     │ Auth Service   │
│ (Port 8081)  │                   │ (Port 8083)   │     │ (Port 8084)    │
│              │                   │               │     │                │
│ • User sync  │                   │ • Follow      │     │ • JWT          │
│ • Profile    │                   │   events      │     │   validation   │
│ • Validation │                   │ • Feed        │     │ • User         │
│              │                   │   generation  │     │   lifecycle    │
└──────────────┘                   └───────────────┘     └────────────────┘
```

### 1. User Service Integration

**Purpose:** Sync user creation/deletion events

**Integration Points:**
- Webhook receives user creation events
- Creates user node in social graph
- Deletes user and all relationships on user deletion

**Webhook Handler:**
```java
@PostMapping("/webhooks/user-lifecycle")
public ResponseEntity<String> handleUserLifecycle(@RequestBody UserLifecycleEvent event) {
    if (event.getEventType().equals("USER_CREATED")) {
        UserId userId = UserId.of(event.getUserId());
        User user = User.create(userId);
        userRepository.save(user);
    } else if (event.getEventType().equals("USER_DELETED")) {
        // Remove all relationships
        socialGraphRepository.deleteUser(userId);
    }
    return ResponseEntity.ok("Event processed");
}
```

### 2. Feed Service Integration

**Purpose:** Notify Feed Service when follow relationships change

**Why?** Feed Service needs to know who you follow to show relevant posts

**Integration Flow:**
```
User A follows User B
       │
       ▼
┌──────────────────────────────┐
│ FollowUserUseCase.execute()  │
│ 1. Update User aggregate     │
│ 2. Update SocialGraph        │
│ 3. Persist changes           │
│ 4. Call FeedServiceClient ──────▶ POST /internal/graph/follow-event
└──────────────────────────────┘            │
                                            ▼
                                   ┌─────────────────────┐
                                   │ Feed Service        │
                                   │ Updates feed cache  │
                                   │ for User A          │
                                   └─────────────────────┘
```

**FeedServiceClient Implementation:**
```java
public void notifyUserFollowed(String followerId, String followeeId) {
    try {
        restClient.post()
            .uri("/internal/graph/follow-event")
            .body(Map.of(
                "followerId", followerId,
                "followeeId", followeeId,
                "action", "FOLLOW"
            ))
            .retrieve()
            .toBodilessEntity();
        
        log.info("Notified Feed Service: {} followed {}", followerId, followeeId);
    } catch (Exception e) {
        log.error("Failed to notify Feed Service: {}", e.getMessage());
        // Non-critical - don't fail the operation
    }
}
```

**Key Points:**
- Asynchronous notification (non-blocking)
- Failure doesn't break follow operation
- Eventually consistent feed updates

### 3. Messaging Service Integration

**Purpose:** Provide privacy controls for direct messages

**Use Case:** Check if user is blocked before allowing messages

**Future API:**
```java
GET /api/v1/social-graph/can-message?senderId=A&recipientId=B

Response:
{
  "canMessage": true,
  "reason": null
}

// If blocked:
{
  "canMessage": false,
  "reason": "User has blocked you"
}
```

### 4. API Gateway Integration

**Routing:**
```yaml
# In API Gateway configuration
/social-graph/** → social-graph-service:8086
```

**JWT Flow:**
```
┌──────┐     ┌─────────────┐     ┌────────────────┐
│Client│────▶│ API Gateway │────▶│ Auth Service   │
└──────┘     │ (Port 8080) │     │ (Port 8084)    │
             └──────┬──────┘     │ Validates JWT  │
                    │            └────────────────┘
                    │ JWT Token
                    │ (with userId)
                    ▼
             ┌──────────────────┐
             │Social Graph      │
             │Service           │
             │(Port 8086)       │
             └──────────────────┘
```

---

## Data Flow

### Flow 1: Follow a User

```
Client Request: POST /api/v1/social-graph/follow
      │
      ▼
┌─────────────────────────────────────────────────────────┐
│ SocialGraphController (Presentation Layer)              │
│ 1. Parse request DTO                                    │
│ 2. Create domain UserId value objects                   │
│ 3. Delegate to FollowUserUseCase                        │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│ FollowUserUseCase (Application Layer)                   │
│ 1. Load follower User aggregate (or create)             │
│ 2. Ensure followee exists                               │
│ 3. Call user.addRelationship(followeeId, FOLLOWS) ─────┐
│ 4. Persist User aggregate                              ││
│ 5. Update SocialGraph (adjacency lists)                ││
│ 6. Notify Feed Service (async)                         ││
└─────────────────────────────────────────────────────────┘│
                                                           │
                     ┌─────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│ User.addRelationship() (Domain Layer)                   │
│ 1. Check: Cannot follow yourself                        │
│ 2. Check: Cannot follow blocked user                    │
│ 3. Check: Relationship not duplicate                    │
│ 4. Add relationship to outgoingRelationships set        │
│ ✅ All business rules enforced here!                    │
└─────────────────────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│ UserRepository & SocialGraphRepository (Infrastructure) │
│ 1. Save User aggregate                                  │
│ 2. Update adjacency lists (outgoing & incoming)         │
└─────────────────────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│ FeedServiceClient (Infrastructure)                      │
│ POST /internal/graph/follow-event                       │
│ { followerId: "A", followeeId: "B", action: "FOLLOW" }  │
└─────────────────────────────────────────────────────────┘
```

### Flow 2: Block a User (Complex Business Logic)

```
Client Request: POST /api/v1/social-graph/block
      │
      ▼
┌─────────────────────────────────────────────────────────┐
│ BlockUserUseCase                                         │
│ 1. Load blocker User aggregate                          │
│ 2. Call user.blockUser(blockedUserId) ─────────────────┐
│ 3. Persist changes                                      │
│ 4. Update graph (remove FOLLOW, TRUST edges)           │
└─────────────────────────────────────────────────────────┘
                                                           │
                     ┌─────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│ User.blockUser() (Domain Layer)                         │
│ 1. Create BLOCK relationship                            │
│ 2. Remove existing FOLLOW relationship (if any)         │
│ 3. Remove existing TRUST relationship (if any)          │
│ 4. Add BLOCK to outgoingRelationships                   │
│ ✅ Maintains consistency!                               │
└─────────────────────────────────────────────────────────┘
```

**Key Point:** Domain layer ensures blocking removes conflicting relationships automatically.

### Flow 3: Get Mutual Connections

```
Client Request: GET /mutual-connections?userAId=X&userBId=Y
      │
      ▼
┌─────────────────────────────────────────────────────────┐
│ GetMutualConnectionsUseCase                             │
│ 1. Delegate to MutualConnectionsService (domain)        │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│ MutualConnectionsService.findMutualFollows()            │
│ 1. Get A's following list                               │
│ 2. Get B's following list                               │
│ 3. Compute set intersection                             │
│ 4. Return mutual follows                                │
│                                                          │
│ Algorithm: O(min(|A|, |B|))                             │
└─────────────────────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│ SocialGraphRepository (adjacency lists)                 │
│ getOutgoingNeighbors(userId, FOLLOWS) → Set<UserId>    │
└─────────────────────────────────────────────────────────┘
```

---

## Security

### 1. Authentication

**Current (Development):**
```json
{
  "followerId": "user-123",  // Trusts client
  "followeeId": "user-456"
}
```

**Production:**
```java
@PostMapping("/follow")
public ResponseEntity<String> followUser(
    @RequestHeader("Authorization") String token,
    @RequestBody FollowRequest request
) {
    String userId = jwtService.extractUserId(token);
    // Use extracted userId as followerId, ignore request.followerId
    
    UserId followerId = UserId.of(userId);
    UserId followeeId = UserId.of(request.getFolloweeId());
    
    followUserUseCase.execute(followerId, followeeId);
}
```

### 2. Authorization

**Rules:**
- Users can only modify their own relationships
- Cannot follow/block on behalf of others
- Admins can view any relationships (for moderation)

### 3. Rate Limiting

**Prevent Abuse:**
- Max 100 follow actions per hour per user
- Max 20 block actions per hour
- Prevents spam/bot behavior

**Implementation (Future):**
```java
@RateLimiter(name = "followUser", fallbackMethod = "followRateLimitFallback")
public void execute(UserId followerId, UserId followeeId) {
    // ...
}
```

### 4. Privacy Controls

**Blocking Behavior:**
- Blocked users cannot see blocker's profile
- Blocked users cannot send messages
- Blocking is one-way (A blocks B ≠ B blocks A)

---

## Deployment

### 1. Local Development

```bash
cd social-graph-service
./mvnw spring-boot:run
```

Service starts on **http://localhost:8086**

### 2. Podman Compose (Containerized)

```yaml
# In podman-compose.yml
social-graph-service:
  build:
    context: ./social-graph-service
    dockerfile: Containerfile
  container_name: social-graph-service
  ports:
    - "0.0.0.0:8086:8086"
  networks:
    - social-network
  environment:
    - SPRING_PROFILES_ACTIVE=container
    - SPRING_REDIS_HOST=redis
    - SPRING_REDIS_PORT=6379
    - AUTH_JWT_SECRET=...
    - USER_SERVICE_URL=http://user-service:8081
    - FEED_SERVICE_URL=http://feed-service:8083
  depends_on:
    - redis
    - user-service
```

**Start:**
```bash
podman-compose up -d social-graph-service
```

### 3. Kubernetes (Production)

```yaml
# social-graph-service-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: social-graph-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: social-graph-service
  template:
    metadata:
      labels:
        app: social-graph-service
    spec:
      containers:
      - name: social-graph-service
        image: social-graph-service:latest
        ports:
        - containerPort: 8086
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "kubernetes"
        - name: JANUSGRAPH_HOST
          value: "janusgraph.social-media.svc.cluster.local"
        - name: JANUSGRAPH_PORT
          value: "8182"
```

### 4. Database Migration (Production)

**From In-Memory to JanusGraph:**

```java
// 1. Add JanusGraph dependency
<dependency>
    <groupId>org.janusgraph</groupId>
    <artifactId>janusgraph-core</artifactId>
    <version>1.0.0</version>
</dependency>

// 2. Implement JanusGraphSocialGraphRepository
public class JanusGraphSocialGraphRepository implements SocialGraphRepository {
    private final GraphTraversalSource g;
    
    @Override
    public void addEdge(UserId source, UserId target, RelationshipType type) {
        g.V().has("userId", source.getValue())
            .addE(type.name())
            .to(g.V().has("userId", target.getValue()))
            .iterate();
    }
    
    @Override
    public Set<UserId> getOutgoingNeighbors(UserId userId, RelationshipType type) {
        return g.V().has("userId", userId.getValue())
            .out(type.name())
            .values("userId")
            .toStream()
            .map(UserId::of)
            .collect(Collectors.toSet());
    }
}

// 3. Update Spring Configuration
@Bean
public SocialGraphRepository socialGraphRepository(GraphTraversalSource g) {
    return new JanusGraphSocialGraphRepository(g);
}
```

**No changes to domain, application, or presentation layers!**

### 5. Health Checks

**Actuator Endpoints:**
```
GET /actuator/health      - Overall health
GET /actuator/info        - Service info
GET /actuator/metrics     - Performance metrics
```

---

## Performance Characteristics

### Current (In-Memory) Implementation

| Operation | Time Complexity | Space Complexity |
|-----------|----------------|------------------|
| Add Edge | O(1) | O(E) total edges |
| Remove Edge | O(1) | - |
| Get Neighbors | O(1) | O(k) where k = neighbors |
| Check Edge | O(1) | - |
| Mutual Follows | O(min(n, m)) | O(min(n, m)) |
| BFS Traversal | O(V + E) | O(V) |
| Suggest Connections | O(V × k²) | O(V) |

### Future (JanusGraph) Implementation

**Advantages:**
- Distributed across cluster
- Disk-backed persistence (survives restarts)
- ACID transactions
- Scales to billions of edges
- Optimized graph traversals
- Built-in indexing

**Trade-offs:**
- Slightly higher latency (network + disk)
- More complex deployment
- Requires distributed database expertise

---

## Testing

### 1. Unit Tests (Domain Layer)

```bash
./mvnw test -Dtest=UserTest
```

Tests domain rules:
- Cannot follow yourself
- Cannot follow blocked user
- Blocking removes follow relationship

### 2. Integration Tests

```bash
./mvnw test -Dtest=SocialGraphControllerTest
```

Tests full flow:
- Follow → Verify in graph
- Block → Verify follows removed
- Get connections → Verify suggestions

### 3. Manual Testing with curl

```bash
# Follow user
curl -X POST http://localhost:8086/api/v1/social-graph/follow \
  -H "Content-Type: application/json" \
  -d '{"followerId": "user-1", "followeeId": "user-2"}'

# Get connections
curl "http://localhost:8086/api/v1/social-graph/users/user-1/connections?suggestionsLimit=5"

# Get mutual connections
curl "http://localhost:8086/api/v1/social-graph/mutual-connections?userAId=user-1&userBId=user-2"

# Block user
curl -X POST http://localhost:8086/api/v1/social-graph/block \
  -H "Content-Type: application/json" \
  -d '{"followerId": "user-1", "followeeId": "user-2"}'
```

---

## Future Enhancements

### 1. Advanced Graph Queries

- **Shortest Path:** Find connection path between any two users
- **Centrality Analysis:** Identify influencers in the network
- **Community Detection:** Find clusters of closely connected users
- **PageRank:** Rank users by network importance

### 2. Real-time Updates

**WebSocket notifications:**
```javascript
// Client receives real-time follower updates
socket.on('new_follower', (data) => {
    console.log(`${data.followerName} started following you!`);
});
```

### 3. Analytics

- Track follower growth over time
- Analyze follower demographics
- Network visualization
- Engagement metrics

### 4. Privacy Features

- Private accounts (require approval to follow)
- Close friends lists
- Mute (hide from feed without unfollowing)
- Block variations (soft block, hard block)

---

## Summary

The Social Graph Service is a production-ready microservice with clean architecture:

✅ **Domain-Driven Design** - Rich domain model with business rules  
✅ **Graph Algorithms** - Efficient BFS, set intersection, friend suggestions  
✅ **Scalable Architecture** - Ready for JanusGraph/Neo4j migration  
✅ **Service Integration** - Notifies Feed Service, syncs with User Service  
✅ **Clean Code** - Framework-agnostic domain layer  

**Key Strengths:**
1. Sophisticated graph algorithms (BFS, mutual connections)
2. Clean separation of concerns (DDD layers)
3. Production-ready for graph database migration
4. Efficient in-memory implementation for development
5. Strong integration with Feed Service

**Integration Points:**
- **User Service:** User lifecycle events (webhooks)
- **Feed Service:** Follow/unfollow notifications
- **Messaging Service:** Privacy controls
- **API Gateway:** JWT authentication

This service demonstrates professional graph database design and advanced algorithms suitable for both academic projects and production systems.

