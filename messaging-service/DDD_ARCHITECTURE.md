# 📐 Messaging Service - DDD Architecture

## Overview
The messaging-service has been refactored to follow **Domain-Driven Design (DDD)** principles, providing a clean, maintainable, and scalable architecture.

## 🏗️ Architecture Layers

### 1. **Domain Layer** (Core Business Logic)
The heart of the application containing business rules and entities.

#### **Aggregates**
- **Conversation Aggregate Root**
  - Location: `domain.conversation.Conversation`
  - Responsibilities: Manages conversation lifecycle, participants, and business rules
  - Invariants: 
    - One-to-one conversations have exactly 2 participants
    - Group conversations limited to 100 participants
    - Only creators can modify group settings

- **Message Entity**
  - Location: `domain.message.Message`
  - Responsibilities: Manages message content, reactions, read receipts
  - Invariants:
    - Only sender can delete their messages
    - Content must not exceed 5000 characters

#### **Value Objects**
- `ParticipantId`: Represents a participant identifier with validation
- `ConversationName`: Validated conversation name (max 100 chars)
- `MessageContent`: Validated message content (max 5000 chars)
- `ReadReceipt`: Immutable read receipt with timestamp
- `Reaction`: Immutable reaction with emoji and timestamp

#### **Enums**
- `ConversationType`: ONE_TO_ONE, GROUP
- `MessageType`: TEXT, IMAGE, VIDEO, AUDIO

#### **Domain Services**
- `ConversationDomainService`: Orchestrates multi-aggregate operations
  - One-to-one conversation existence checks
  - Participant validation
  - Access control validation

#### **Repository Interfaces** (Contracts)
- `ConversationRepository`: Defines persistence contract for Conversation
- `MessageRepository`: Defines persistence contract for Message

**Key Characteristics:**
- ✅ No dependencies on outer layers
- ✅ Pure business logic
- ✅ Framework-agnostic
- ✅ Testable in isolation

---

### 2. **Application Layer** (Use Cases)
Orchestrates domain objects to fulfill use cases.

#### **Application Services**
- `ConversationApplicationService`
  - Use Cases:
    - Create conversation
    - Get user conversations
    - Add/remove participants
    - Delete conversation
  
- `MessageApplicationService`
  - Use Cases:
    - Send message
    - Get messages (paginated)
    - Mark as read
    - Add/remove reactions
    - Delete message

#### **Commands** (Input DTOs)
- `CreateConversationCommand`: Command to create conversation
- `SendMessageCommand`: Command to send message

#### **DTOs** (Output)
- `ConversationDTO`: Conversation data transfer object
- `MessageDTO`: Message data transfer object
  - Includes nested `ReadReceiptDTO` and `ReactionDTO`

**Key Characteristics:**
- ✅ Transaction boundaries
- ✅ Orchestrates domain objects
- ✅ Coordinates with infrastructure
- ✅ No business logic

---

### 3. **Infrastructure Layer** (Technical Concerns)
Implements technical capabilities and external integrations.

#### **Persistence**
- `ConversationRepositoryImpl`: MongoDB implementation of ConversationRepository
- `MessageRepositoryImpl`: MongoDB implementation of MessageRepository
- `ConversationMongoRepository`: Spring Data MongoDB repository
- `MessageMongoRepository`: Spring Data MongoDB repository

#### **Messaging**
- `WebSocketNotificationService`: WebSocket notification service
  - Broadcasts new messages
  - Broadcasts message updates
  - Sends typing indicators
  - Sends user status updates

**Key Characteristics:**
- ✅ Implements domain interfaces
- ✅ External service integrations
- ✅ Framework-specific code
- ✅ Adapter pattern

---

### 4. **Presentation Layer** (API/UI)
Exposes application functionality to external clients.

#### **REST Controllers**
- `ConversationController`: REST API for conversation operations
- `MessageController`: REST API for message operations

#### **WebSocket Controllers**
- `WebSocketController`: Real-time messaging WebSocket endpoints

**Key Characteristics:**
- ✅ Request/response handling
- ✅ Input validation
- ✅ HTTP concerns
- ✅ Thin layer

---

## 📦 Package Structure

```
com.pm.messagingservice
│
├── domain                          # Domain Layer
│   ├── conversation                # Conversation Aggregate
│   │   ├── Conversation.java      # Aggregate Root
│   │   ├── ConversationType.java  # Enum
│   │   ├── ParticipantId.java     # Value Object
│   │   ├── ConversationName.java  # Value Object
│   │   ├── ConversationRepository.java        # Repository Interface
│   │   └── ConversationDomainService.java     # Domain Service
│   │
│   ├── message                     # Message Aggregate
│   │   ├── Message.java           # Entity
│   │   ├── MessageType.java       # Enum
│   │   ├── MessageContent.java    # Value Object
│   │   ├── ReadReceipt.java       # Value Object
│   │   ├── Reaction.java          # Value Object
│   │   └── MessageRepository.java # Repository Interface
│   │
│   └── shared                      # Shared Domain
│       ├── AggregateRoot.java     # Base Aggregate Root
│       └── Entity.java            # Base Entity
│
├── application                     # Application Layer
│   ├── conversation                # Conversation Use Cases
│   │   ├── ConversationApplicationService.java
│   │   ├── CreateConversationCommand.java
│   │   └── ConversationDTO.java
│   │
│   └── message                     # Message Use Cases
│       ├── MessageApplicationService.java
│       ├── SendMessageCommand.java
│       └── MessageDTO.java
│
├── infrastructure                  # Infrastructure Layer
│   ├── persistence                 # Database Implementations
│   │   ├── ConversationRepositoryImpl.java
│   │   ├── ConversationMongoRepository.java
│   │   ├── MessageRepositoryImpl.java
│   │   └── MessageMongoRepository.java
│   │
│   └── messaging                   # WebSocket Infrastructure
│       └── WebSocketNotificationService.java
│
├── presentation                    # Presentation Layer
│   ├── api                         # REST API
│   │   ├── ConversationController.java
│   │   └── MessageController.java
│   │
│   └── websocket                   # WebSocket API
│       └── WebSocketController.java
│
├── config                          # Configuration
│   └── WebSocketConfig.java
│
└── exception                       # Exception Handling
    └── GlobalExceptionHandler.java
```

---

## 🎯 DDD Patterns Used

### 1. **Aggregate Pattern**
- **Conversation** is an aggregate root
- Controls all access to its internal entities
- Enforces invariants and business rules

### 2. **Value Objects**
- `ParticipantId`, `ConversationName`, `MessageContent`
- Immutable
- Encapsulate validation logic
- Compare by value, not identity

### 3. **Repository Pattern**
- Abstract persistence concerns
- Domain defines interfaces
- Infrastructure provides implementations
- Enables testing with mock repositories

### 4. **Domain Services**
- `ConversationDomainService` for cross-aggregate operations
- Stateless
- Pure domain logic that doesn't fit in entities

### 5. **Application Services**
- Coordinate use cases
- Transaction boundaries
- Thin orchestration layer

### 6. **Factory Methods**
- `Conversation.createOneToOne()`
- `Conversation.createGroup()`
- `Message.create()`
- Encapsulate complex object creation

### 7. **Ubiquitous Language**
- Domain terms: Conversation, Participant, Message, Reaction
- Shared vocabulary between developers and domain experts

---

## 🔄 Data Flow

### Example: Sending a Message

```
1. Client Request
   ↓
2. MessageController (Presentation)
   - Validates input
   - Extracts user context
   ↓
3. MessageApplicationService (Application)
   - Orchestrates use case
   - Starts transaction
   ↓
4. Domain Layer
   - ConversationRepository.findById()
   - ConversationDomainService.validateParticipantAccess()
   - Message.create() [Factory Method]
   ↓
5. Infrastructure Layer
   - MessageRepositoryImpl.save()
   - ConversationRepositoryImpl.save()
   - WebSocketNotificationService.notifyNewMessage()
   ↓
6. Response
   - MessageDTO returned to client
```

---

## ✅ Benefits of This Architecture

### 1. **Separation of Concerns**
- Each layer has a single responsibility
- Easy to locate code
- Clear boundaries

### 2. **Testability**
- Domain logic testable without framework
- Application services testable with mocks
- Integration tests at infrastructure layer

### 3. **Maintainability**
- Business rules in one place (Domain)
- Easy to understand and modify
- Low coupling, high cohesion

### 4. **Flexibility**
- Can swap MongoDB for another database
- Can change REST to GraphQL
- Domain remains unchanged

### 5. **Scalability**
- Clear boundaries for microservice decomposition
- Each aggregate can become its own service
- Independent deployment possible

### 6. **Business Alignment**
- Code reflects business concepts
- Easier communication with domain experts
- Ubiquitous language in code

---

## 🧪 Testing Strategy

### Unit Tests (Domain Layer)
```java
@Test
void shouldCreateOneToOneConversation() {
    var creator = ParticipantId.of("user1");
    var participant = ParticipantId.of("user2");
    
    var conversation = Conversation.createOneToOne(creator, participant);
    
    assertThat(conversation.getType()).isEqualTo(ConversationType.ONE_TO_ONE);
    assertThat(conversation.getParticipants()).hasSize(2);
}
```

### Integration Tests (Application Layer)
```java
@Test
void shouldSendMessage() {
    var command = SendMessageCommand.builder()
        .conversationId("conv1")
        .senderId("user1")
        .content("Hello")
        .type(MessageType.TEXT)
        .build();
    
    var result = messageApplicationService.sendMessage(command);
    
    assertThat(result).isNotNull();
    assertThat(result.getContent()).isEqualTo("Hello");
}
```

### E2E Tests (Presentation Layer)
```java
@Test
void shouldSendMessageViaAPI() {
    mockMvc.perform(post("/api/conversations/conv1/messages")
        .header("X-User-Id", "user1")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "content": "Hello",
                "type": "TEXT"
            }
            """))
        .andExpect(status().isCreated());
}
```

---

## 🚀 Next Steps

### Future Enhancements
1. **Domain Events**
   - Implement event sourcing
   - Publish events for message sent, conversation created
   - Enable event-driven architecture

2. **CQRS**
   - Separate read and write models
   - Optimize queries with denormalized read models
   - Use MongoDB views for complex queries

3. **Specifications Pattern**
   - Complex query logic in domain
   - Composable business rules
   - Type-safe queries

4. **Anti-Corruption Layer**
   - Protect domain from external services
   - Translate external models to domain models

---

## 📚 References

- **DDD Book**: "Domain-Driven Design" by Eric Evans
- **Clean Architecture**: "Clean Architecture" by Robert C. Martin
- **Hexagonal Architecture**: Alistair Cockburn
- **Onion Architecture**: Jeffrey Palermo

---

**Version**: 1.0.0  
**Last Updated**: November 2, 2025  
**Architecture Style**: Domain-Driven Design (DDD)

