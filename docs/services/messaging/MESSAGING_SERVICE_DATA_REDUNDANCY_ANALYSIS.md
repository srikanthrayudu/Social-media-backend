# 🔍 Messaging Service Data Storage Analysis

**Date:** December 25, 2025  
**Status:** ⚠️ **REDUNDANCY DETECTED**

---

## 🎯 Your Question

**"Hey message service store the user id and user name I think so and how is it related to the auth and user services"**

---

## ✅ Answer: You're Right - There IS Redundancy!

The messaging-service **DOES store** user data locally, which creates data duplication.

---

## 📊 Current Implementation (Redundant)

### **Messaging-Service User Entity** ⚠️

**File:** `messaging-service/domain/user/User.java`

```java
@Document(collection = "users")
public class User {
    @Id
    private String id;              // MongoDB ObjectId
    
    @Indexed(unique = true)
    private Long userId;            // ⚠️ From user-service (DUPLICATE)
    
    @Indexed
    private String username;        // ⚠️ From user-service (DUPLICATE)
    
    private String name;            // ⚠️ From user-service (DUPLICATE)
    
    private String email;           // ⚠️ From user-service (DUPLICATE)
    
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}
```

**Problem:** This duplicates user data from user-service!

---

### **How It Syncs** 🔄

**1. User Creation Flow:**
```
1. User registers in auth-service
   ↓
2. Auth-service → User-Service (creates profile)
   ↓
3. User-Service → Webhook → Messaging-Service
   Event: USER_CREATED
   Data: {userId, username, name, email}
   ↓
4. Messaging-Service saves to local MongoDB:
   ⚠️ DUPLICATE data stored!
```

**2. Webhook Receiver:**

**File:** `messaging-service/infrastructure/webhook/UserSyncReceiverController.java`

```java
@PostMapping
public ResponseEntity<?> handleUserSyncEvent(...) {
    // Receives user data from user-service
    // Stores in local cache AND database ⚠️
    userCache.put(userId, event.getUserData());
}
```

**3. User Sync Service:**

**File:** `messaging-service/application/user/UserSyncService.java`

```java
@Transactional
public void syncUser(Long userId, String username, String email, String name) {
    // Creates/updates local user copy ⚠️
    User newUser = User.create(userId, username, email, name);
    userRepository.save(newUser);
}
```

---

## ❌ Problems with Current Approach

### **1. Data Duplication** ❌

```
User-Service (PostgreSQL):
  users table:
    id=123, username="john", name="John Doe", email="john@example.com"

Messaging-Service (MongoDB):
  users collection:
    userId=123, username="john", name="John Doe", email="john@example.com"
                    ↑
            EXACT DUPLICATE! ❌
```

### **2. Synchronization Issues** ⚠️

**What if:**
- User changes username in user-service?
- Webhook fails to deliver?
- Messaging-service is down during update?

**Result:** Data inconsistency!

---

### **3. Violates Single Source of Truth** ❌

```
❌ TWO places store the same data:
  - User-Service (source of truth)
  - Messaging-Service (duplicate copy)

Problems:
  - Which is correct if they differ?
  - Must keep both in sync
  - Complexity increases
```

---

## ✅ Correct Architecture (What It Should Be)

### **Option 1: Store Only Reference (RECOMMENDED)** ✅

**Messaging-Service should store:**

```java
@Document(collection = "messages")
public class Message {
    private String id;
    private String conversationId;
    
    // ✅ ONLY store reference
    private Long senderId;          // Reference to user-service
    
    private MessageContent content;
    private Instant timestamp;
    
    // ❌ NO username
    // ❌ NO name  
    // ❌ NO email
}
```

**When displaying messages:**
```java
// Fetch user details on demand
UserDTO sender = userServiceClient.getUserProfile(message.getSenderId());

MessageResponse response = new MessageResponse(
    message.getId(),
    message.getContent(),
    sender.getUsername(),    // Fetched from user-service
    sender.getName(),        // Fetched from user-service
    message.getTimestamp()
);
```

**Benefits:**
- ✅ Single source of truth
- ✅ Always up-to-date data
- ✅ No synchronization needed
- ✅ No data duplication

---

### **Option 2: Cache for Performance (MIDDLE GROUND)** ⚠️

**If performance is critical:**

```java
// Cache user data in memory (Redis)
// TTL: 5-10 minutes
@Cacheable(value = "users", key = "#userId")
public UserDTO getUserProfile(Long userId) {
    return userServiceClient.fetchUser(userId);
}
```

**Benefits:**
- ✅ Fast access (from cache)
- ✅ Single source of truth (user-service)
- ✅ Eventually consistent
- ⚠️ Requires cache management

---

### **Option 3: Event Sourcing (ADVANCED)** 💡

**For audit/history:**

```java
// Store only events, not state
MessageCreatedEvent {
    messageId: "msg_123",
    senderId: 123,           // ✅ Reference only
    content: "Hello!",
    timestamp: "2025-12-25T10:00:00Z"
}

// Fetch user details when rebuilding state
```

---

## 🔄 How Services Currently Relate

```
┌─────────────────────────────────────────────────────────────┐
│                    AUTH-SERVICE                              │
│  (Authentication & Registration)                             │
├─────────────────────────────────────────────────────────────┤
│  - Handles user registration                                 │
│  - Issues JWT tokens                                         │
│  - Calls user-service to create profile                      │
└─────────────────────────────────────────────────────────────┘
                           ↓
                    Creates profile
                           ↓
┌─────────────────────────────────────────────────────────────┐
│                    USER-SERVICE                              │
│  (User Profile Management)                                   │
├─────────────────────────────────────────────────────────────┤
│  ✅ STORES: userId, username, name, email, bio, etc.         │
│  ✅ SOURCE OF TRUTH for user data                            │
│  ✅ Sends webhooks to other services                         │
└─────────────────────────────────────────────────────────────┘
                           ↓
                  Webhook: USER_CREATED
                           ↓
┌─────────────────────────────────────────────────────────────┐
│                  MESSAGING-SERVICE                           │
│  (Messages & Conversations)                                  │
├─────────────────────────────────────────────────────────────┤
│  ⚠️ CURRENTLY STORES: userId, username, name, email          │
│  ❌ DUPLICATES data from user-service                        │
│  ⚠️ Must keep in sync via webhooks                           │
└─────────────────────────────────────────────────────────────┘
```

---

## 📋 What Messaging-Service Actually Needs

### **For Messages:**

```java
✅ NEED:
  - messageId
  - conversationId
  - senderId          ← Just reference
  - content
  - timestamp
  - readReceipts
  - reactions

❌ DON'T NEED:
  - senderUsername    ← Fetch from user-service
  - senderName        ← Fetch from user-service
  - senderEmail       ← Fetch from user-service
```

### **For Conversations:**

```java
✅ NEED:
  - conversationId
  - participantIds[]   ← Just references
  - lastMessage
  - createdAt

❌ DON'T NEED:
  - participant usernames  ← Fetch from user-service
  - participant names      ← Fetch from user-service
  - participant avatars    ← Fetch from user-service
```

---

## 🔧 Recommended Changes

### **Phase 1: Remove User Entity** ✅

**Files to Remove/Update:**

1. **Remove:** `messaging-service/domain/user/User.java`
2. **Remove:** `messaging-service/application/user/UserSyncService.java`
3. **Update:** Remove user storage from webhook receiver
4. **Keep:** UserServiceClient for fetching user data

---

### **Phase 2: Update Message Entity** ✅

**Before (Redundant):**
```java
@Document(collection = "messages")
public class Message {
    private String id;
    private String conversationId;
    
    // ❌ WRONG - stores user data
    private User sender;           
    
    private MessageContent content;
}
```

**After (Clean):**
```java
@Document(collection = "messages")
public class Message {
    private String id;
    private String conversationId;
    
    // ✅ CORRECT - just reference
    private Long senderId;         
    
    private MessageContent content;
}
```

---

### **Phase 3: Fetch User Data on Demand** ✅

**Service Layer:**
```java
public MessageResponse getMessage(String messageId) {
    Message message = messageRepository.findById(messageId);
    
    // Fetch sender details from user-service
    UserDTO sender = userServiceClient.getUserProfile(message.getSenderId());
    
    return new MessageResponse(
        message.getId(),
        message.getContent(),
        sender.getUsername(),    // From user-service
        sender.getName(),        // From user-service
        sender.getAvatarUrl(),   // From user-service
        message.getTimestamp()
    );
}
```

---

### **Phase 4: Add Caching (Optional)** ⚠️

**For performance:**
```java
@Service
public class UserProfileService {
    
    @Cacheable(value = "userProfiles", key = "#userId", ttl = 300)
    public UserDTO getUserProfile(Long userId) {
        return userServiceClient.fetchUser(userId);
    }
}
```

**Benefits:**
- Fast access (from cache)
- Reduces calls to user-service
- Still uses user-service as source of truth

---

## 📊 Comparison

| Aspect | Current (Duplicate) | Recommended (Reference) |
|--------|-------------------|------------------------|
| **Data Storage** | Users in both services | Users only in user-service |
| **Consistency** | ⚠️ Sync issues possible | ✅ Always consistent |
| **Complexity** | ❌ High (webhooks needed) | ✅ Low (simple fetch) |
| **Performance** | ✅ Fast (local data) | ⚠️ Network call needed |
| **Maintenance** | ❌ Hard (two copies) | ✅ Easy (one copy) |
| **Single Source of Truth** | ❌ No | ✅ Yes |

---

## 🎯 Why Current Approach Exists

**Possible Reasons:**

1. **Performance Optimization**
   - Avoid calling user-service for every message
   - Local data access is faster

2. **Availability**
   - Can show messages even if user-service is down
   - Messaging works independently

3. **Legacy Design**
   - May have been implemented before architecture was finalized

---

## ✅ Recommended Approach

### **Best Practice for Microservices:**

```
✅ DO:
  - Store only references (IDs)
  - Fetch details from source service
  - Cache if needed for performance

❌ DON'T:
  - Duplicate entity data across services
  - Sync data via webhooks (unless absolutely necessary)
  - Violate single source of truth principle
```

---

## 🔄 Correct Integration Flow

### **Sending a Message:**

```
1. User sends message via messaging-service
   POST /api/v1/messages
   {
     "conversationId": "conv_123",
     "senderId": 456,              ← Just ID
     "content": "Hello!"
   }
   ↓
2. Messaging-Service validates sender:
   userServiceClient.userExists(456)
   → true ✅
   ↓
3. Messaging-Service saves message:
   {
     id: "msg_789",
     conversationId: "conv_123",
     senderId: 456,                 ← Just ID stored
     content: "Hello!",
     timestamp: "2025-12-25T10:00:00Z"
   }
   ↓
4. Success!
```

---

### **Displaying Messages:**

```
1. User requests conversation messages
   GET /api/v1/conversations/conv_123/messages
   ↓
2. Messaging-Service fetches messages:
   [
     {id: "msg_789", senderId: 456, content: "Hello!"},
     {id: "msg_790", senderId: 789, content: "Hi!"}
   ]
   ↓
3. Messaging-Service enriches with user data:
   userServiceClient.getUserProfile(456)
   → {username: "john", name: "John Doe", avatarUrl: "..."}
   
   userServiceClient.getUserProfile(789)
   → {username: "alice", name: "Alice", avatarUrl: "..."}
   ↓
4. Returns enriched response:
   [
     {
       id: "msg_789",
       sender: {
         userId: 456,
         username: "john",        ← From user-service
         name: "John Doe",        ← From user-service
         avatarUrl: "..."         ← From user-service
       },
       content: "Hello!",
       timestamp: "..."
     },
     ...
   ]
```

---

## 📝 Summary

### **Current State:**

```
✅ Good:
  - Services are integrated
  - Webhooks working
  - Messages being stored

⚠️ Issue:
  - Messaging-service duplicates user data
  - Must sync via webhooks
  - Single source of truth violated
```

### **Recommendation:**

```
1. Remove User entity from messaging-service
2. Store only senderId (reference)
3. Fetch user details from user-service when needed
4. Cache user profiles if performance is critical
5. Keep user-service as single source of truth
```

---

## 🎯 Action Items

### **High Priority (Fix Redundancy):**

- [ ] Remove `User.java` entity from messaging-service
- [ ] Update `Message` to store only `senderId`
- [ ] Update service layer to fetch user data from user-service
- [ ] Remove user sync webhook (no longer needed)
- [ ] Test message creation/display with new approach

### **Medium Priority (Optimize):**

- [ ] Add caching for user profiles (Redis)
- [ ] Implement batch fetching for multiple users
- [ ] Monitor performance

### **Low Priority (Future):**

- [ ] Consider event sourcing if needed
- [ ] Implement read replicas if scale requires

---

## ✅ Conclusion

**Your Observation:** "Message service stores userId and username"

**Status:** ✅ **CORRECT - And it's redundant!**

**Relationship:**
- Auth-Service → Creates users
- User-Service → Stores user data (source of truth)
- Messaging-Service → ⚠️ Currently duplicates user data (should only reference)

**Recommendation:** Store only userId references, fetch details from user-service

---

**Great catch! This redundancy should be removed to follow proper microservices architecture.** 👍

