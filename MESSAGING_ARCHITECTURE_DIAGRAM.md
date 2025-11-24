# Messaging Service Architecture Diagram

## Complete System Architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              FRONTEND                                       │
│                         (React / Vue / Angular)                             │
│                                                                             │
│  ┌─────────────────────┐              ┌──────────────────────┐            │
│  │   REST API Client   │              │  WebSocket Client    │            │
│  │   (axios/fetch)     │              │  (SockJS + STOMP)    │            │
│  └──────────┬──────────┘              └──────────┬───────────┘            │
└─────────────┼──────────────────────────────────────┼──────────────────────┘
              │                                      │
              │ HTTP                                 │ WebSocket
              │                                      │
┌─────────────┼──────────────────────────────────────┼──────────────────────┐
│             │                                      │                       │
│             ▼                                      ▼                       │
│  ┌──────────────────────────────────────────────────────────┐            │
│  │               API GATEWAY (:8080)                         │            │
│  │          Spring Cloud Gateway MVC                         │            │
│  │                                                            │            │
│  │  Routes:                                                   │            │
│  │  • /api/conversations/** → messaging-service              │            │
│  │  • /api/messages/**      → messaging-service              │            │
│  │  • /ws/**               → messaging-service (WebSocket)   │            │
│  │  • /api/auth/**         → auth-service                    │            │
│  │  • /api/users/**        → user-service                    │            │
│  │  • /api/media/**        → media-service                   │            │
│  │  • /api/feed/**         → feed-service                    │            │
│  └──────────────┬────────────────────────┬────────────────────┘            │
│                 │                        │                                 │
└─────────────────┼────────────────────────┼─────────────────────────────────┘
                  │                        │
                  │ Eureka Discovery       │ Load Balance
                  │                        │
┌─────────────────▼────────────────────────▼─────────────────────────────────┐
│                      EUREKA SERVER (:8761)                                  │
│                     Service Discovery                                       │
└─────────────────────────────────────────────────────────────────────────────┘
                  │
                  │ Register/Discover Services
                  │
┌─────────────────▼───────────────────────────────────────────────────────────┐
│                   MESSAGING SERVICE (:8087)                                 │
│                   Spring Boot + WebSocket                                   │
│                                                                             │
│  ┌────────────────────┐         ┌────────────────────┐                    │
│  │  REST Controllers  │         │  WebSocket Handler │                    │
│  │  /api/...          │         │  /ws               │                    │
│  └─────────┬──────────┘         └──────────┬─────────┘                    │
│            │                               │                               │
│            ▼                               ▼                               │
│  ┌─────────────────────────────────────────────────────┐                  │
│  │           Application Services                      │                  │
│  │  • ConversationApplicationService                   │                  │
│  │  • MessageApplicationService                        │                  │
│  │  • WebSocketNotificationService                     │                  │
│  └──────────────────────┬──────────────────────────────┘                  │
│                         │                                                  │
│                         ▼                                                  │
│  ┌─────────────────────────────────────────────────────┐                  │
│  │           Domain Services                           │                  │
│  │  • ConversationDomainService                        │                  │
│  │  • Message (Entity)                                 │                  │
│  │  • Conversation (Entity)                            │                  │
│  └──────────────────────┬──────────────────────────────┘                  │
│                         │                                                  │
│                         ▼                                                  │
│  ┌─────────────────────────────────────────────────────┐                  │
│  │           Infrastructure Layer                      │                  │
│  │  • MessageRepository                                │                  │
│  │  • ConversationRepository                           │                  │
│  └──────────┬──────────────────────────┬───────────────┘                  │
│             │                          │                                   │
└─────────────┼──────────────────────────┼───────────────────────────────────┘
              │                          │
              ▼                          ▼
┌──────────────────────┐    ┌──────────────────────┐
│   MongoDB (:27017)   │    │   Redis (:6379)      │
│   • Conversations    │    │   • Sessions         │
│   • Messages         │    │   • Pub/Sub          │
│   • Read Receipts    │    │   • Cache            │
│   • Reactions        │    │   • User Status      │
└──────────────────────┘    └──────────────────────┘
```

---

## Data Flow

### 1. Send Message (REST API)

```
Frontend
   │
   │ POST /api/conversations/{id}/messages
   │ Header: X-User-Id: user123
   │ Body: { content: "Hello!", type: "TEXT" }
   │
   ▼
API Gateway (:8080)
   │
   │ Route to messaging-service
   │ StripPrefix /api
   │
   ▼
Messaging Service (:8087)
   │
   │ MessageController.sendMessage()
   │
   ▼
MessageApplicationService
   │
   │ Validate & Create Message
   │
   ▼
MessageRepository
   │
   │ Save to MongoDB
   │
   ▼
WebSocketNotificationService
   │
   │ Notify subscribers via WebSocket
   │
   ▼
All Connected Clients
   │
   │ Receive message on topic:
   │ /topic/conversations/{id}/messages
   │
   ▼
Frontend Updates UI
```

### 2. Real-time Message Receive (WebSocket)

```
Frontend
   │
   │ Connect to ws://localhost:8080/ws
   │
   ▼
API Gateway (:8080)
   │
   │ Proxy WebSocket to messaging-service
   │
   ▼
Messaging Service (:8087)
   │
   │ WebSocket Handler accepts connection
   │
   ▼
Client Subscribes
   │
   │ SUBSCRIBE /topic/conversations/{id}/messages
   │
   ▼
Server Stores Subscription
   │
   │ When new message arrives...
   │
   ▼
WebSocketNotificationService
   │
   │ Publish to topic
   │
   ▼
All Subscribers Receive
   │
   │ Message delivered to subscribed clients
   │
   ▼
Frontend Updates UI Automatically
```

### 3. Typing Indicator Flow

```
User Types in Input
   │
   ▼
Frontend Sends
   │
   │ SEND /app/conversations/{id}/typing
   │ Body: { userId: "user123", isTyping: true }
   │
   ▼
WebSocket Handler
   │
   │ Process typing indicator
   │
   ▼
WebSocketNotificationService
   │
   │ Broadcast to conversation participants
   │ Topic: /topic/conversations/{id}/typing
   │
   ▼
Other Users Receive
   │
   │ Display "User123 is typing..."
   │
   ▼
Auto-clear after timeout (5s)
```

---

## WebSocket Message Flow

```
┌─────────────┐                                    ┌─────────────┐
│  Client A   │                                    │  Client B   │
└──────┬──────┘                                    └──────┬──────┘
       │                                                  │
       │ 1. Connect to ws://localhost:8080/ws           │
       ├────────────────────────►                       │
       │                        ┌─────────────────┐     │
       │        2. CONNECTED    │ WebSocket Server│     │
       │◄───────────────────────┤  (Messaging Svc)│     │
       │                        └─────────────────┘     │
       │                                 ▲               │
       │ 3. SUBSCRIBE                    │               │
       │    /topic/conversations/123/messages            │
       ├────────────────────────►│       │               │
       │                         │       │               │
       │                         │       │ 4. SUBSCRIBE  │
       │                         │       │◄──────────────┤
       │                         │                       │
       │ 5. Client A sends msg   │                       │
       │    (via REST API)       │                       │
       ├────────────────────────►│                       │
       │                         │                       │
       │ 6. Server broadcasts    │                       │
       │◄────────────────────────┤                       │
       │         NEW MESSAGE     │     NEW MESSAGE       │
       │                         ├──────────────────────►│
       │                         │                       │
       │ 7. Both UIs update      │  Both UIs update      │
       │    automatically        │  automatically        │
       │                         │                       │
```

---

## Component Architecture

### Messaging Service Internal Structure

```
┌─────────────────────────────────────────────────────────────┐
│                    Presentation Layer                       │
│  ┌──────────────────┐    ┌─────────────────────────┐       │
│  │ REST Controllers │    │  WebSocket Controllers  │       │
│  │ • Conversation   │    │  • Message WS Handler   │       │
│  │ • Message        │    │  • Typing Indicator     │       │
│  └────────┬─────────┘    └─────────┬───────────────┘       │
└───────────┼────────────────────────┼─────────────────────────┘
            │                        │
            ▼                        ▼
┌─────────────────────────────────────────────────────────────┐
│                   Application Layer                         │
│  ┌─────────────────────────────────────────────────┐       │
│  │          Application Services                   │       │
│  │  • ConversationApplicationService               │       │
│  │    - createConversation()                       │       │
│  │    - getUserConversations()                     │       │
│  │    - addParticipant()                           │       │
│  │                                                  │       │
│  │  • MessageApplicationService                    │       │
│  │    - sendMessage()                              │       │
│  │    - getMessages() [paginated]                  │       │
│  │    - markAsRead()                               │       │
│  │    - addReaction()                              │       │
│  │                                                  │       │
│  │  • WebSocketNotificationService                 │       │
│  │    - notifyNewMessage()                         │       │
│  │    - notifyTypingIndicator()                    │       │
│  │    - notifyUserStatus()                         │       │
│  └──────────────────────┬──────────────────────────┘       │
└─────────────────────────┼──────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                      Domain Layer                           │
│  ┌─────────────────────────────────────────────────┐       │
│  │          Domain Entities                        │       │
│  │  • Conversation                                 │       │
│  │    - id, participantIds, isGroup, groupName     │       │
│  │    - addParticipant()                           │       │
│  │    - removeParticipant()                        │       │
│  │                                                  │       │
│  │  • Message                                      │       │
│  │    - id, content, type, senderId                │       │
│  │    - addReaction()                              │       │
│  │    - markAsReadBy()                             │       │
│  │                                                  │       │
│  │  • ReadReceipt                                  │       │
│  │  • Reaction                                     │       │
│  └──────────────────────┬──────────────────────────┘       │
└─────────────────────────┼──────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                  Infrastructure Layer                       │
│  ┌─────────────────────────────────────────────────┐       │
│  │     Repository Implementations                  │       │
│  │  • MessageRepositoryImpl                        │       │
│  │    → MessageMongoRepository                     │       │
│  │                                                  │       │
│  │  • ConversationRepositoryImpl                   │       │
│  │    → ConversationMongoRepository                │       │
│  └──────────────────────┬──────────────────────────┘       │
└─────────────────────────┼──────────────────────────────────┘
                          │
                          ▼
                 ┌────────────────┐
                 │    MongoDB     │
                 │  Collections:  │
                 │  • messages    │
                 │  • convos      │
                 └────────────────┘
```

---

## Network Ports

| Service | Port | Protocol | Purpose |
|---------|------|----------|---------|
| API Gateway | 8080 | HTTP/WS | Main entry point |
| Eureka Server | 8761 | HTTP | Service discovery |
| Auth Service | 8084 | HTTP | Authentication |
| User Service | 8081 | HTTP | User management |
| Media Service | 8082 | HTTP | Media uploads |
| Feed Service | 8083 | HTTP | Content feed |
| **Messaging Service** | **8087** | **HTTP/WS** | **Chat & messaging** |
| MongoDB | 27017 | TCP | Database |
| Redis | 6379 | TCP | Cache/Pub-Sub |
| PostgreSQL (Auth) | 5432 | TCP | Auth DB |
| PostgreSQL (User) | 5434 | TCP | User DB |
| PostgreSQL (Media) | 5433 | TCP | Media DB |

---

## Request Headers

### REST API
```
X-User-Id: user123
Content-Type: application/json
```

### WebSocket
Headers are set during the initial HTTP upgrade request, then STOMP frames are used for communication.

---

## Response Codes

| Code | Meaning | When |
|------|---------|------|
| 200 OK | Success | GET, PUT operations |
| 201 Created | Created | POST new conversation/message |
| 204 No Content | Deleted | DELETE operations |
| 400 Bad Request | Invalid input | Validation errors |
| 403 Forbidden | Not authorized | User not participant |
| 404 Not Found | Not found | Invalid ID |
| 500 Server Error | Server error | Unexpected errors |

---

This diagram shows the complete messaging architecture and how all components work together to provide real-time chat functionality.

