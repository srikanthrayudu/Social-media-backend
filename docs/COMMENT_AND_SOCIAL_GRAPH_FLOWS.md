# Comment & Social Graph Services - Visual Flow Diagrams

## Complete System Architecture

```mermaid
graph TB
    Client[Client/User]
    Gateway[API Gateway :8080]
    Auth[Auth Service :8084]
    User[User Service :8081]
    Media[Media Service :8082]
    Feed[Feed Service :8083]
    Comment[Comment Service :8085]
    SocialGraph[Social Graph Service :8086]
    Messaging[Messaging Service :8087]
    ML[ML Model :5000]
    
    Client --> Gateway
    Gateway --> Auth
    Gateway --> User
    Gateway --> Media
    Gateway --> Feed
    Gateway --> Comment
    Gateway --> SocialGraph
    Gateway --> Messaging
    
    Comment -.PostId.-> Media
    Comment -.UserId.-> User
    SocialGraph --> User
    SocialGraph --> Feed
    SocialGraph -.Privacy.-> Messaging
    Feed --> SocialGraph
    Feed --> ML
    Feed --> Media
    
    style Comment fill:#e1f5ff
    style SocialGraph fill:#fff3cd
```

## Comment Service - Internal Architecture

```mermaid
graph TB
    subgraph "Presentation Layer"
        Controller[CommentController]
        PostController[PostCommentController]
    end
    
    subgraph "Application Layer"
        AppService[CommentApplicationService]
        Mapper[CommentMapper]
        DTOs[DTOs]
    end
    
    subgraph "Domain Layer (Framework-Agnostic)"
        Comment[Comment Aggregate]
        ValueObjects[Value Objects<br/>CommentId, PostId, UserId, Content]
        KMP[KeywordDetectionService<br/>KMP Algorithm]
        RepoInterface[CommentRepository Interface]
    end
    
    subgraph "Infrastructure Layer"
        InMemoryRepo[InMemoryCommentRepository]
        Config[Configuration]
    end
    
    Controller --> AppService
    PostController --> AppService
    AppService --> Mapper
    AppService --> Comment
    AppService --> KMP
    AppService --> RepoInterface
    Comment --> ValueObjects
    KMP --> ValueObjects
    RepoInterface --> InMemoryRepo
    
    style Comment fill:#90EE90
    style KMP fill:#FFB6C1
```

## Social Graph Service - Internal Architecture

```mermaid
graph TB
    subgraph "Presentation Layer"
        SGController[SocialGraphController]
    end
    
    subgraph "Application Layer"
        FollowUC[FollowUserUseCase]
        UnfollowUC[UnfollowUserUseCase]
        BlockUC[BlockUserUseCase]
        ConnectionsUC[GetUserConnectionsUseCase]
        MutualUC[GetMutualConnectionsUseCase]
    end
    
    subgraph "Domain Layer (Framework-Agnostic)"
        User[User Aggregate]
        VOs[Value Objects<br/>UserId, Relationship, RelationshipType]
        MutualService[MutualConnectionsService<br/>Graph Algorithms]
        UserRepo[UserRepository Interface]
        GraphRepo[SocialGraphRepository Interface]
    end
    
    subgraph "Infrastructure Layer"
        InMemoryUser[InMemoryUserRepository]
        InMemoryGraph[InMemorySocialGraphRepository<br/>Adjacency Lists]
        FeedClient[FeedServiceClient]
    end
    
    SGController --> FollowUC
    SGController --> UnfollowUC
    SGController --> BlockUC
    SGController --> ConnectionsUC
    SGController --> MutualUC
    
    FollowUC --> User
    FollowUC --> UserRepo
    FollowUC --> GraphRepo
    FollowUC --> FeedClient
    
    MutualUC --> MutualService
    MutualService --> GraphRepo
    
    User --> VOs
    UserRepo --> InMemoryUser
    GraphRepo --> InMemoryGraph
    
    style User fill:#90EE90
    style MutualService fill:#FFB6C1
```

## Flow 1: User Creates Comment on Post

```mermaid
sequenceDiagram
    participant User
    participant Gateway as API Gateway
    participant Auth as Auth Service
    participant Media as Media Service
    participant Comment as Comment Service
    
    User->>Gateway: POST /comments<br/>{postId, content}
    Gateway->>Auth: Validate JWT
    Auth-->>Gateway: userId extracted
    Gateway->>Comment: POST /api/v1/comments<br/>{postId, userId, content}
    
    Note over Comment: 1. Create Value Objects<br/>(PostId, UserId, Content)
    
    Comment->>Comment: KeywordDetectionService<br/>scan for prohibited words (KMP)
    
    alt Keywords Found
        Comment-->>Gateway: 400 Bad Request<br/>"Prohibited keywords"
        Gateway-->>User: Error
    else No Keywords
        Comment->>Comment: Comment.createTopLevelComment()<br/>(Domain logic)
        Comment->>Comment: Repository.save()
        Comment-->>Gateway: 201 Created<br/>CommentResponse
        Gateway-->>User: Success
    end
```

## Flow 2: User Follows Another User

```mermaid
sequenceDiagram
    participant UserA as User A (Follower)
    participant Gateway as API Gateway
    participant SocialGraph as Social Graph Service
    participant Feed as Feed Service
    
    UserA->>Gateway: POST /social-graph/follow<br/>{followeeId: B}
    Gateway->>SocialGraph: POST /api/v1/social-graph/follow<br/>{followerId: A, followeeId: B}
    
    Note over SocialGraph: FollowUserUseCase.execute()
    
    SocialGraph->>SocialGraph: 1. Load User A aggregate
    SocialGraph->>SocialGraph: 2. user.addRelationship(B, FOLLOWS)<br/>(Domain logic validates rules)
    
    alt Can Follow
        SocialGraph->>SocialGraph: 3. Save User A
        SocialGraph->>SocialGraph: 4. Update adjacency lists<br/>(outgoing & incoming edges)
        
        SocialGraph->>Feed: POST /internal/graph/follow-event<br/>{followerId: A, followeeId: B}
        Note over Feed: Update feed cache<br/>A now sees B's posts
        Feed-->>SocialGraph: OK (async, non-blocking)
        
        SocialGraph-->>Gateway: 200 OK<br/>"User followed successfully"
        Gateway-->>UserA: Success
    else Cannot Follow (e.g., blocked)
        SocialGraph-->>Gateway: 409 Conflict<br/>"Cannot follow blocked user"
        Gateway-->>UserA: Error
    end
```

## Flow 3: Get Comment Thread (Nested Structure)

```mermaid
sequenceDiagram
    participant User
    participant Gateway as API Gateway
    participant Comment as Comment Service
    
    User->>Gateway: GET /comments/{id}/thread
    Gateway->>Comment: GET /api/v1/comments/{id}/thread
    
    Comment->>Comment: 1. Fetch root comment
    Comment->>Comment: 2. Get childCommentIds
    
    loop For each child
        Comment->>Comment: Fetch child comment
        Comment->>Comment: Recursively get its children
    end
    
    Comment->>Comment: 3. Build nested CommentThreadResponse
    Comment-->>Gateway: 200 OK<br/>Nested thread structure
    Gateway-->>User: Thread with replies
```

## Flow 4: Block User (Complex Domain Logic)

```mermaid
sequenceDiagram
    participant UserA as User A (Blocker)
    participant Gateway as API Gateway
    participant SocialGraph as Social Graph Service
    
    UserA->>Gateway: POST /social-graph/block<br/>{blockedId: B}
    Gateway->>SocialGraph: POST /api/v1/social-graph/block<br/>{blockerId: A, blockedId: B}
    
    Note over SocialGraph: BlockUserUseCase.execute()
    
    SocialGraph->>SocialGraph: 1. Load User A aggregate
    SocialGraph->>SocialGraph: 2. user.blockUser(B)
    
    Note over SocialGraph: Domain Logic:<br/>1. Add BLOCK relationship<br/>2. Remove FOLLOW (if exists)<br/>3. Remove TRUST (if exists)
    
    SocialGraph->>SocialGraph: 3. Save User A
    SocialGraph->>SocialGraph: 4. Update graph<br/>- Add BLOCK edge<br/>- Remove FOLLOW edge<br/>- Remove TRUST edge
    
    SocialGraph-->>Gateway: 200 OK<br/>"User blocked successfully"
    Gateway-->>UserA: Success
```

## Flow 5: Complete User Journey (Post → Follow → Comment)

```mermaid
sequenceDiagram
    participant Alice
    participant Bob
    participant Gateway as API Gateway
    participant Media as Media Service
    participant SocialGraph as Social Graph
    participant Feed as Feed Service
    participant Comment as Comment Service
    
    Note over Bob: Bob creates a post
    Bob->>Gateway: POST /media/reels<br/>(video upload)
    Gateway->>Media: Create post
    Media-->>Bob: postId: "post-123"
    
    Note over Alice: Alice follows Bob
    Alice->>Gateway: POST /social-graph/follow<br/>{followeeId: Bob}
    Gateway->>SocialGraph: Follow relationship
    SocialGraph->>Feed: Notify follow event
    SocialGraph-->>Alice: Success
    
    Note over Alice: Alice checks her feed
    Alice->>Gateway: GET /feed
    Gateway->>Feed: Get personalized feed
    Feed->>SocialGraph: Who does Alice follow?
    SocialGraph-->>Feed: [Bob, ...]
    Feed->>Media: Get posts from Bob
    Media-->>Feed: [post-123, ...]
    Feed-->>Alice: Personalized feed<br/>(includes Bob's post)
    
    Note over Alice: Alice comments on Bob's post
    Alice->>Gateway: POST /comments<br/>{postId: post-123, content}
    Gateway->>Comment: Create comment
    Comment-->>Alice: commentId: "comment-456"
    
    Note over Bob: Bob sees comment
    Bob->>Gateway: GET /posts/post-123/comments
    Gateway->>Comment: Get post comments
    Comment-->>Bob: [comment-456, ...]
```

## Data Flow: Comment Service

```mermaid
flowchart TD
    Start[Client Request] --> Controller[CommentController]
    Controller --> AppService[CommentApplicationService]
    
    AppService --> CreateVOs[Create Value Objects<br/>PostId, UserId, Content]
    CreateVOs --> KMP[KeywordDetectionService<br/>KMP Algorithm]
    
    KMP --> CheckKeywords{Prohibited<br/>Keywords?}
    CheckKeywords -->|Yes| Reject[Throw Exception<br/>400 Bad Request]
    CheckKeywords -->|No| CreateAggregate[Comment.createTopLevelComment<br/>Domain Logic]
    
    CreateAggregate --> Validate{Domain Rules<br/>Valid?}
    Validate -->|No| DomainError[Throw Domain Exception]
    Validate -->|Yes| Persist[Repository.save]
    
    Persist --> MapDTO[CommentMapper<br/>to DTO]
    MapDTO --> Response[201 Created<br/>CommentResponse]
    
    style KMP fill:#FFB6C1
    style CreateAggregate fill:#90EE90
    style Validate fill:#FFA500
```

## Data Flow: Social Graph Service

```mermaid
flowchart TD
    Start[Client Request:<br/>Follow User] --> Controller[SocialGraphController]
    Controller --> UseCase[FollowUserUseCase]
    
    UseCase --> LoadUser[Load User Aggregate<br/>from Repository]
    LoadUser --> Execute[user.addRelationship<br/>Domain Method]
    
    Execute --> CheckSelf{Cannot follow<br/>yourself?}
    CheckSelf -->|Yes| Error1[Throw Exception]
    CheckSelf -->|No| CheckBlock{Cannot follow<br/>blocked user?}
    
    CheckBlock -->|Yes| Error2[Throw Exception<br/>409 Conflict]
    CheckBlock -->|No| CheckDupe{Already<br/>following?}
    
    CheckDupe -->|Yes| Idempotent[Idempotent:<br/>Return Success]
    CheckDupe -->|No| AddRelation[Add Relationship<br/>to User aggregate]
    
    AddRelation --> SaveUser[UserRepository.save]
    SaveUser --> UpdateGraph[SocialGraphRepository<br/>Update adjacency lists]
    UpdateGraph --> NotifyFeed[FeedServiceClient<br/>Async notification]
    
    NotifyFeed --> Success[200 OK]
    Idempotent --> Success
    
    style Execute fill:#90EE90
    style CheckSelf fill:#FFA500
    style CheckBlock fill:#FFA500
```

## KMP Algorithm Visualization

```mermaid
flowchart TD
    Start[Input: Text + Pattern] --> BuildFF[Build Failure Function<br/>O m ]
    
    BuildFF --> Init[Initialize:<br/>textIdx = 0<br/>patternIdx = 0]
    
    Init --> Compare{text[textIdx] ==<br/>pattern[patternIdx]?}
    
    Compare -->|Yes| Match[Increment both indices]
    Compare -->|No| Mismatch[Use failure function<br/>to skip comparisons]
    
    Match --> FullMatch{patternIdx ==<br/>pattern.length?}
    FullMatch -->|Yes| Found[Pattern Found!<br/>Record position]
    FullMatch -->|No| Continue1[Continue scanning]
    
    Mismatch --> CheckPatternIdx{patternIdx > 0?}
    CheckPatternIdx -->|Yes| UseFF[patternIdx = failureFunction[patternIdx - 1]]
    CheckPatternIdx -->|No| MoveText[textIdx++]
    
    Found --> Reset[Reset pattern index<br/>using failure function]
    Reset --> Continue2[Continue scanning]
    
    Continue1 --> MoreText{More text<br/>to scan?}
    Continue2 --> MoreText
    MoveText --> MoreText
    UseFF --> Compare
    
    MoreText -->|Yes| Compare
    MoreText -->|No| Return[Return all<br/>found positions]
    
    style BuildFF fill:#FFB6C1
    style Found fill:#90EE90
```

## Graph Algorithms: BFS for Degree of Separation

```mermaid
flowchart TD
    Start[Input: Source User, Target User] --> Init[Initialize:<br/>Queue = [source]<br/>Distances = source: 0]
    
    Init --> QueueEmpty{Queue<br/>Empty?}
    
    QueueEmpty -->|Yes| NotFound[Return -1<br/>Not connected]
    QueueEmpty -->|No| Dequeue[current = queue.pop]
    
    Dequeue --> CheckMax{distance >=<br/>6 degrees?}
    CheckMax -->|Yes| MaxReached[Stop:<br/>Max degrees reached]
    CheckMax -->|No| GetNeighbors[Get neighbors via<br/>FOLLOWS relationship]
    
    GetNeighbors --> LoopNeighbors[For each neighbor]
    LoopNeighbors --> Visited{Already<br/>visited?}
    
    Visited -->|Yes| NextNeighbor[Next neighbor]
    Visited -->|No| SetDistance[distances[neighbor] =<br/>currentDistance + 1]
    
    SetDistance --> AddQueue[Add neighbor to queue]
    AddQueue --> IsTarget{neighbor ==<br/>target?}
    
    IsTarget -->|Yes| Found[Return distance]
    IsTarget -->|No| NextNeighbor
    
    NextNeighbor --> MoreNeighbors{More<br/>neighbors?}
    MoreNeighbors -->|Yes| LoopNeighbors
    MoreNeighbors -->|No| QueueEmpty
    
    style GetNeighbors fill:#FFB6C1
    style Found fill:#90EE90
    style SetDistance fill:#FFA500
```

## Adjacency List Structure (Social Graph)

```mermaid
graph LR
    subgraph "Outgoing Edges: User → Relationship → Targets"
        UserA[User A]
        UserA --> FollowsA[FOLLOWS]
        UserA --> BlocksA[BLOCKS]
        
        FollowsA --> B[User B]
        FollowsA --> C[User C]
        BlocksA --> D[User D]
    end
    
    subgraph "Incoming Edges: User ← Relationship ← Sources"
        UserB[User B]
        FollowsB[FOLLOWS] --> UserB
        
        A[User A] --> FollowsB
        E[User E] --> FollowsB
    end
    
    style UserA fill:#90EE90
    style UserB fill:#90EE90
```

## Deployment Architecture (Kubernetes)

```mermaid
graph TB
    subgraph "Kubernetes Cluster"
        subgraph "Istio Service Mesh"
            Gateway[Istio Gateway<br/>TLS Termination]
            
            subgraph "Comment Service"
                CommentPod1[Pod 1]
                CommentPod2[Pod 2]
                CommentPod3[Pod 3]
                CommentSvc[Service :8085]
                CommentSvc --> CommentPod1
                CommentSvc --> CommentPod2
                CommentSvc --> CommentPod3
            end
            
            subgraph "Social Graph Service"
                GraphPod1[Pod 1]
                GraphPod2[Pod 2]
                GraphPod3[Pod 3]
                GraphSvc[Service :8086]
                GraphSvc --> GraphPod1
                GraphSvc --> GraphPod2
                GraphSvc --> GraphPod3
            end
            
            Gateway --> CommentSvc
            Gateway --> GraphSvc
        end
        
        subgraph "Persistence"
            PostgreSQL[(PostgreSQL<br/>Cluster)]
            JanusGraph[(JanusGraph<br/>Cluster)]
            Redis[(Redis<br/>Cluster)]
        end
        
        CommentPod1 -.-> PostgreSQL
        GraphPod1 -.-> JanusGraph
        GraphPod1 -.-> Redis
    end
    
    Internet[Internet] --> Gateway
    
    style CommentSvc fill:#e1f5ff
    style GraphSvc fill:#fff3cd
```

---

**Note:** These diagrams provide visual representation of the system architecture, data flows, and algorithms. Use them for presentations and explaining the system to stakeholders.

**Legend:**
- Blue: Comment Service related
- Yellow: Social Graph Service related
- Green: Domain entities/aggregates
- Pink: Algorithms/Domain services
- Orange: Validation/Decision points

