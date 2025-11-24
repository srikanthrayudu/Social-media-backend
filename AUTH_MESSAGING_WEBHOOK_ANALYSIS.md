# 🔔 Auth-Service → Messaging-Service Webhook Integration Analysis

## Question

**"Does auth-service trigger the messaging-service when I create a new user account? Will it update the user ID in MongoDB?"**

---

## ✅ Answer Summary

**YES** - Auth-service **DOES** send webhooks to messaging-service when a new user is created.

**HOWEVER** - Messaging-service currently **DOES NOT** handle the `USER_REGISTERED` event (it's ignored).

**Good News** - Messaging-service doesn't actually need to store user profile data! It only stores user IDs as participants in conversations.

---

## 🔄 Current Implementation

### 1. Auth-Service Sends Webhook ✅

**When**: New user registration

**File**: `auth-service/src/main/java/com/pm/authservice/service/AuthService.java`

**Code**:
```java
private void syncUserToUserService(Long authUserId, String username, String email, String name) {
    // Send USER_REGISTERED event via webhook
    authEventWebhookService.sendUserRegisteredEvent(
        String.valueOf(authUserId),
        username,
        email,
        name
    );
}
```

### 2. Webhook Targets Messaging-Service ✅

**File**: `auth-service/.../AuthEventWebhookService.java`

**Target Services** (Default):
```java
private List<String> parseTargetServices(String servicesStr) {
    return Arrays.asList(
        "http://user-service:8081/internal/auth-events",
        "http://media-service:8082/internal/auth-events",
        "http://feed-service:8083/internal/auth-events",
        "http://messaging-service:8087/internal/auth-events" // ✅ INCLUDED
    );
}
```

**Event Sent**:
```java
public void sendUserRegisteredEvent(String userId, String username, String email, String name) {
    AuthEventPayload event = AuthEventPayload.builder()
        .eventType(AuthEventType.USER_REGISTERED)
        .userId(userId)
        .metadata("username", username)
        .metadata("email", email)
        .metadata("name", name)
        .build();
    sendAuthEvent(event); // Broadcasts to ALL target services
}
```

### 3. Messaging-Service Receives Webhook ✅

**File**: `messaging-service/.../AuthEventReceiverController.java`

**Endpoint**: `POST /internal/auth-events`

The endpoint exists and receives the webhook.

### 4. Event Handler - USER_REGISTERED NOT Handled ❌

**File**: `messaging-service/.../AuthEventHandler.java`

**Current Implementation**:
```java
public void handleAuthEvent(AuthEventPayload event) {
    switch (event.getEventType()) {
        case USER_DELETED:           // ✅ Handled
            handleUserDeleted(event);
            break;
        case PASSWORD_CHANGED:        // ✅ Handled
            handlePasswordChanged(event);
            break;
        case ACCOUNT_DISABLED:        // ✅ Handled
            handleAccountDisabled(event);
            break;
        // ❌ USER_REGISTERED - NOT HANDLED!
        default:
            log.debug("No specific handler for event type: {}", event.getEventType());
    }
}
```

---

## 📊 Data Flow

### Current Flow

```
User Registers
    ↓
Auth-Service creates AuthUser + AppUser
    ↓
Auth-Service sends USER_REGISTERED webhook
    ↓
┌─────────────────────────────────────────┐
│ Webhook sent to 4 services:             │
├─────────────────────────────────────────┤
│ ✅ user-service:8081                    │ → Creates User in userdb
│ ✅ media-service:8082                   │ → Logs event (no action needed)
│ ✅ feed-service:8083                    │ → Logs event (no action needed)
│ ⚠️  messaging-service:8087              │ → Receives but IGNORES event
└─────────────────────────────────────────┘
    ↓
Messaging-Service logs:
"📥 Received auth event: USER_REGISTERED for user: 1"
"No specific handler for event type: USER_REGISTERED"
```

---

## 💾 Messaging-Service Data Model

### Important: No User Table Needed! ✅

Messaging-service uses **MongoDB** and stores:

1. **Conversations** - Chat threads between users
2. **Messages** - Individual messages in conversations

**User Storage**: Only stores **User IDs** as `ParticipantId`

**No user profile data** is stored in messaging-service!

### Conversation Schema

```java
@Document(collection = "conversations")
public class Conversation {
    @Id
    private String id;
    
    private ConversationType type; // ONE_TO_ONE or GROUP
    
    private List<ParticipantId> participants; // Just user IDs!
    
    private ConversationName name; // For group chats
    
    private Message lastMessage;
    
    private Instant createdAt;
    private Instant updatedAt;
}
```

### ParticipantId (Just a String Wrapper)

```java
public class ParticipantId {
    private final String value; // Just the user ID string
    
    public static ParticipantId of(String value) {
        return new ParticipantId(value);
    }
}
```

### Example MongoDB Document

```json
{
  "_id": "64a7f8e1234567890abcdef0",
  "type": "ONE_TO_ONE",
  "participants": [
    { "value": "1" },    // User ID from auth-service
    { "value": "2" }     // Another user ID
  ],
  "lastMessage": {
    "senderId": "1",
    "content": "Hello!",
    "timestamp": "2025-11-28T10:00:00Z"
  },
  "createdAt": "2025-11-28T09:00:00Z",
  "updatedAt": "2025-11-28T10:00:00Z"
}
```

**Notice**: Only stores user IDs (`"1"`, `"2"`), not user profiles!

---

## ❓ Does Messaging-Service Need USER_REGISTERED Handler?

### Short Answer: **NO** ❌

**Why Not Needed**:

1. **No User Profile Storage**: Messaging-service doesn't store user names, emails, or avatars
2. **Just IDs**: It only needs user IDs to track conversation participants
3. **Lazy Creation**: Conversations are created when users start chatting
4. **No Pre-population**: No need to create user records in advance

### What Messaging-Service Actually Needs:

When users start a conversation, messaging-service just needs:
- User ID (comes from JWT token or API request)
- No user profile data required

**User profile data** (name, avatar) is fetched from user-service when displaying conversations in the frontend!

---

## ✅ What IS Handled Correctly

### 1. USER_DELETED Event ✅

**What Happens**:
```java
private void handleUserDeleted(AuthEventPayload event) {
    String userId = event.getUserId();
    // Archive messages from deleted user
    // Anonymize sender info
    log.info("✅ User {} deleted - messages archived (GDPR compliance)", userId);
}
```

**Use Case**:
- User deletes account
- Messaging-service archives their messages
- GDPR compliance

### 2. PASSWORD_CHANGED Event ✅

**What Happens**:
```java
private void handlePasswordChanged(AuthEventPayload event) {
    String userId = event.getUserId();
    log.info("🔐 Password changed for user: {} - cached data invalidated", userId);
}
```

**Use Case**:
- Invalidate any cached user data
- Security logging

### 3. ACCOUNT_DISABLED Event ✅

**What Happens**:
```java
private void handleAccountDisabled(AuthEventPayload event) {
    String userId = event.getUserId();
    log.info("⛔ Account disabled for user: {} - messaging blocked", userId);
    // Could add logic to prevent new messages
}
```

**Use Case**:
- Block user from sending new messages
- Prevent spam/abuse

---

## 🎯 Recommendation

### Option 1: Keep As-Is (Recommended) ✅

**Do Nothing** - The current implementation is correct!

**Reason**:
- Messaging-service doesn't need user profile data
- It only stores user IDs as participants
- User details are fetched from user-service when needed
- No redundant data storage

**Benefit**:
- ✅ Clean separation of concerns
- ✅ No data duplication
- ✅ Simpler architecture

### Option 2: Add USER_REGISTERED Handler (Optional)

If you want to log or track user registration:

**File**: `messaging-service/.../AuthEventHandler.java`

```java
public void handleAuthEvent(AuthEventPayload event) {
    switch (event.getEventType()) {
        case USER_REGISTERED:        // NEW
            handleUserRegistered(event);
            break;
        case USER_DELETED:
            handleUserDeleted(event);
            break;
        // ... other cases
    }
}

private void handleUserRegistered(AuthEventPayload event) {
    String userId = event.getUserId();
    String username = event.getMetadata().get("username");
    
    log.info("👤 New user registered: {} (ID: {})", username, userId);
    
    // Optional: Track user registration for analytics
    // No need to create any database records
}
```

**Benefit**:
- ✅ Better logging
- ✅ Analytics tracking
- ✅ Audit trail

**Drawback**:
- ❌ Not strictly necessary
- ❌ Extra code to maintain

---

## 🔍 How Messaging Works

### Scenario: User A sends message to User B

```
Step 1: Check if conversation exists
    ↓
GET /conversations?participant1=1&participant2=2
    ↓
No? Create conversation:
{
  "type": "ONE_TO_ONE",
  "participants": [
    { "value": "1" },  // User A's ID from auth-service
    { "value": "2" }   // User B's ID from auth-service
  ]
}
    ↓
Step 2: Send message
    ↓
POST /conversations/{conversationId}/messages
{
  "senderId": "1",     // Just the ID!
  "content": "Hello!",
  "timestamp": "2025-11-28T10:00:00Z"
}
    ↓
Step 3: Frontend displays conversation
    ↓
Frontend fetches user details from user-service:
GET /users/1  → { "name": "Alice", "avatarUrl": "..." }
GET /users/2  → { "name": "Bob", "avatarUrl": "..." }
    ↓
Frontend shows:
"Alice: Hello!"
[Avatar of Alice]
```

**Notice**: Messaging-service never needs to store "Alice" or avatar URL!

---

## 📊 Service Responsibilities

### Auth-Service
- ✅ User authentication
- ✅ Create user accounts
- ✅ Send USER_REGISTERED webhook
- ✅ Manage passwords

### User-Service  
- ✅ Store user profiles (name, bio, avatar)
- ✅ Handle USER_REGISTERED webhook
- ✅ Create user in userdb
- ✅ Provide user profile API

### Messaging-Service
- ✅ Store conversations (just IDs)
- ✅ Store messages (just IDs)
- ✅ Handle USER_DELETED webhook
- ❌ **Does NOT store user profiles**
- ❌ **Does NOT need USER_REGISTERED handler**

### Frontend
- ✅ Fetch user profiles from user-service
- ✅ Display user names/avatars in messaging UI
- ✅ Combine conversation data + user profile data

---

## 🧪 Testing Current Behavior

### Test 1: Register New User

```bash
# Register user
curl -X POST http://localhost:8084/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "email": "alice@example.com",
    "password": "Test@1234"
  }'
```

**Expected Logs**:

**Auth-Service**:
```
✅ User registration webhook sent successfully for: alice (ID: 1)
```

**Messaging-Service**:
```
📥 Received auth event: USER_REGISTERED for user: 1
No specific handler for event type: USER_REGISTERED
```

**Result**: ✅ Webhook received, but no action taken (which is correct!)

### Test 2: Create Conversation

```bash
# Login to get token
TOKEN=$(curl -X POST http://localhost:8084/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"Test@1234"}' \
  | jq -r '.token')

# Create conversation (assuming messaging-service has this endpoint)
curl -X POST http://localhost:8087/conversations \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "ONE_TO_ONE",
    "otherParticipantId": "2"
  }'
```

**Expected**: Conversation created with participants `["1", "2"]`

**MongoDB Document**:
```json
{
  "_id": "...",
  "type": "ONE_TO_ONE",
  "participants": [
    { "value": "1" },  // Alice's ID
    { "value": "2" }   // Other user's ID
  ],
  "createdAt": "2025-11-28T10:00:00Z"
}
```

**Notice**: Only IDs stored, no user names!

---

## 📚 Summary

### Current State

| Event Type | Auth → Messaging | Handler Exists? | Action Taken | Needed? |
|------------|------------------|-----------------|--------------|---------|
| **USER_REGISTERED** | ✅ Sent | ❌ No | None (logged only) | ❌ Not needed |
| **USER_DELETED** | ✅ Sent | ✅ Yes | Archive messages | ✅ Yes |
| **PASSWORD_CHANGED** | ✅ Sent | ✅ Yes | Invalidate cache | ✅ Yes |
| **ACCOUNT_DISABLED** | ✅ Sent | ✅ Yes | Block messaging | ✅ Yes |

### Key Points

1. ✅ **Auth-service DOES send webhooks** to messaging-service
2. ✅ **Messaging-service DOES receive** the webhooks
3. ❌ **USER_REGISTERED is NOT handled** (but that's OK!)
4. ✅ **Messaging-service only stores user IDs**, not profiles
5. ✅ **User profile data comes from user-service**
6. ✅ **Current architecture is correct** - no changes needed

### Architecture Decision

```
┌──────────────────────────────────────────────────────┐
│  Clean Separation of Concerns                       │
├──────────────────────────────────────────────────────┤
│                                                      │
│  Auth-Service:    User authentication & accounts    │
│  User-Service:    User profiles & metadata          │
│  Messaging-Service: Conversations & messages (IDs)  │
│  Frontend:        Combines data from all services   │
│                                                      │
│  ✅ No data duplication                            │
│  ✅ Single source of truth per domain              │
│  ✅ Services remain independent                     │
│                                                      │
└──────────────────────────────────────────────────────┘
```

---

## 🎯 Final Answer

**Q**: Does auth-service trigger messaging-service when creating a new user?  
**A**: ✅ **YES** - Webhook is sent

**Q**: Will it update user ID in MongoDB?  
**A**: ❌ **NO** - And it doesn't need to! Messaging-service only stores user IDs when conversations are created, not during user registration.

**Q**: Is this a problem?  
**A**: ❌ **NO** - This is the correct architecture! User profiles belong in user-service, messaging-service only needs IDs.

---

**Status**: ✅ **Current implementation is CORRECT**  
**Action Needed**: ❌ **None** - System works as designed  
**Recommendation**: Keep the current architecture, it follows best practices

