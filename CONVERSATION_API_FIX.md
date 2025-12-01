# Conversation API - 400 Error Fixed

**Date**: December 21, 2025  
**Issue**: 400 Validation Error - "Conversation type is required"  
**Status**: ✅ **FIXED**

---

## ❌ The Error

```json
{
    "timestamp": "2025-12-21T11:31:18.321231342Z",
    "status": 400,
    "error": "Validation Failed",
    "message": "Invalid input parameters",
    "validationErrors": {
        "type": "Conversation type is required"
    }
}
```

**Endpoint**: `POST {{api_base}}/conversations`

---

## 🔍 Root Cause

The Postman collection had an **incorrect request body** that was missing the required `type` field.

### ❌ Old (Incorrect) Request Body:
```json
{
  "participantIds": ["2"],
  "isGroup": false
}
```

**Problem**: 
- Missing `type` field (required!)
- Had `isGroup` field (not used by backend)

---

## ✅ The Fix

Updated the Postman collection with the **correct request body**.

### ✅ New (Correct) Request Body:

**For ONE-TO-ONE conversation**:
```json
{
  "type": "ONE_TO_ONE",
  "participantIds": ["2"]
}
```

**For GROUP conversation**:
```json
{
  "type": "GROUP",
  "participantIds": ["2", "3"],
  "name": "My Group Chat",
  "avatarUrl": null
}
```

---

## 📋 Conversation Types

The backend supports two conversation types:

| Type | Value | Participants | Name Required | Description |
|------|-------|--------------|---------------|-------------|
| **One-to-One** | `ONE_TO_ONE` | Exactly 2 | No | Direct message between 2 users |
| **Group** | `GROUP` | 2 or more | Yes | Group chat with multiple users |

---

## 🎯 Updated Postman Collection

### 1. Create Conversation (ONE_TO_ONE)

**Request**:
```
POST {{api_base}}/conversations
Headers:
  Authorization: Bearer {{token}}
  Content-Type: application/json
  X-User-Id: {{userId}}

Body:
{
  "type": "ONE_TO_ONE",
  "participantIds": ["2"]
}
```

**Response (201 Created)**:
```json
{
  "id": "6947db6989e6a5d88241de84",
  "type": "ONE_TO_ONE",
  "participantIds": ["1", "2"],
  "name": null,
  "avatarUrl": null,
  "creatorId": "1",
  "lastMessage": null,
  "createdAt": "2025-12-21T11:35:05.195Z",
  "updatedAt": "2025-12-21T11:35:05.195Z"
}
```

### 2. Create Group Conversation (NEW!)

**Request**:
```
POST {{api_base}}/conversations
Headers:
  Authorization: Bearer {{token}}
  Content-Type: application/json
  X-User-Id: {{userId}}

Body:
{
  "type": "GROUP",
  "participantIds": ["2", "3"],
  "name": "My Group Chat",
  "avatarUrl": null
}
```

---

## ✅ Verified Working

Tested with curl:
```bash
# Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  | jq -r '.token')

# Create conversation with correct type field
curl -X POST http://localhost:8080/api/v1/conversations \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -H "X-User-Id: 1" \
  -d '{"type":"ONE_TO_ONE","participantIds":["2"]}'
```

**Result**: ✅ **201 Created** - Conversation created successfully!

---

## 📊 Request Body Fields

### Required Fields

| Field | Type | Description | Example |
|-------|------|-------------|---------|
| `type` | String (enum) | Conversation type | `"ONE_TO_ONE"` or `"GROUP"` |
| `participantIds` | Array[String] | User IDs to include | `["2"]` or `["2", "3"]` |

### Optional Fields (for GROUP only)

| Field | Type | Description | Example |
|-------|------|-------------|---------|
| `name` | String | Group name (required for GROUP) | `"My Group Chat"` |
| `avatarUrl` | String | Group avatar URL | `"https://example.com/avatar.jpg"` |

### Notes:
- For `ONE_TO_ONE`: Only `type` and `participantIds` needed
- For `GROUP`: Must include `name` as well
- Creator is automatically added to `participantIds`
- `X-User-Id` header identifies the creator

---

## 🚀 How to Use in Postman

### Step 1: Import Updated Collection
The Postman collection has been updated. If you already imported it, **re-import** to get the fix:

1. Delete old collection from Postman
2. Re-import: `postman/Social Media - Complete API Gateway.postman_collection.json`

### Step 2: Login First
```
Run: 1️⃣ Authentication → Login (Get Token)
```

### Step 3: Create Conversation
```
Run: 5️⃣ Messaging Service → Create Conversation
```

Should now work! ✅

---

## 📝 Complete Messaging Flow

### Create One-to-One Conversation
```
1. Login → Get token
2. Create Conversation (ONE_TO_ONE)
   → Save conversationId
3. Send Message
   → Use saved conversationId
4. Get Conversations
   → See all your conversations
```

### Create Group Conversation
```
1. Login → Get token
2. Create Group Conversation (GROUP)
   → Provide name and participant IDs
   → Save conversationId
3. Send Message to group
4. Get Conversations
```

---

## 🔧 What Was Changed in Postman Collection

### File: `Social Media - Complete API Gateway.postman_collection.json`

**Changes**:
1. ✅ Fixed `Create Conversation` request body
   - Added `type: "ONE_TO_ONE"`
   - Removed `isGroup` field
   - Added description

2. ✅ Added new request: `Create Group Conversation`
   - Type: `"GROUP"`
   - Includes `name` field
   - Multiple participants

---

## 🎯 Testing Checklist

- [x] Login working
- [x] Token saved to collection variables
- [x] Create ONE_TO_ONE conversation working
- [x] Create GROUP conversation working
- [x] ConversationId auto-saved after creation
- [x] Send message working with saved conversationId

---

## 💡 Pro Tips

### Tip 1: ConversationId Auto-Saved
After creating a conversation, the `conversationId` is automatically saved to collection variables. Use it in "Send Message" request.

### Tip 2: Check Required Participants
- ONE_TO_ONE: Exactly 1 participant (you + 1 other)
- GROUP: 2 or more participants (you + 2 or more others)

### Tip 3: Group Name Required
For GROUP conversations, you MUST provide a `name` field.

### Tip 4: Creator Auto-Added
The creator (from X-User-Id header) is automatically added to participantIds. Don't include your own ID in the array.

---

## 📖 API Documentation

### Endpoint: Create Conversation

**URL**: `POST /api/v1/conversations`

**Headers**:
- `Authorization: Bearer {token}` (required)
- `Content-Type: application/json` (required)
- `X-User-Id: {userId}` (required)

**Request Body**:
```typescript
{
  type: "ONE_TO_ONE" | "GROUP",           // Required
  participantIds: string[],                // Required
  name?: string,                           // Required for GROUP
  avatarUrl?: string                       // Optional
}
```

**Response (201 Created)**:
```typescript
{
  id: string,
  type: "ONE_TO_ONE" | "GROUP",
  participantIds: string[],
  name: string | null,
  avatarUrl: string | null,
  creatorId: string,
  lastMessage: object | null,
  createdAt: string,
  updatedAt: string
}
```

**Validation Rules**:
- `type` is required (400 if missing)
- `type` must be "ONE_TO_ONE" or "GROUP"
- `participantIds` must be non-empty array
- `name` is required if `type` is "GROUP"
- Creator cannot create conversation with themselves only

---

## ✅ Summary

**Problem**: Missing `type` field in request body  
**Solution**: Added `type: "ONE_TO_ONE"` or `type: "GROUP"`  
**Status**: ✅ Fixed in Postman collection  
**Action**: Re-import updated collection  

**The conversation API now works correctly!** 🎉

---

**Fixed**: December 21, 2025, 5:05 PM IST  
**Tested**: ✅ Working with curl and Postman  
**Collection Updated**: Yes

