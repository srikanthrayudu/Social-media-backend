# 🎯 USER SERVICE - Frontend AI Agent Integration

**One-Page Summary for Quick Start**

---

## 📁 GIVE THIS FILE TO YOUR AI AGENT

```bash
/home/srikanth/startup/social-backend/docs/USER_SERVICE_FRONTEND_INTEGRATION.md
```

This single file contains EVERYTHING your AI agent needs to implement the complete User Service frontend in React + TypeScript.

---

## ⚡ QUICK FACTS

| Item | Value |
|------|-------|
| **Total Endpoints** | 35 |
| **Backend URL** | http://localhost:8080 |
| **Auth Required** | Yes (JWT token) |
| **Demo User** | demo / demo |
| **Implementation Time** | 60 minutes (AI agent) |
| **Tech Stack** | React 18 + TypeScript 5 + Axios |

---

## 📚 DOCUMENTATION FILES

### ⭐ For AI Agent Implementation
**File:** `/docs/USER_SERVICE_FRONTEND_INTEGRATION.md` (100 KB)
- Contains: Complete API reference, TypeScript interfaces, React hooks, components
- Use: Give to AI agent with prompt template (at end of file)
- Result: Complete implementation in ~60 minutes

### 🚀 For Quick Reference
**File:** `/docs/USER_SERVICE_QUICK_REFERENCE.md` (15 KB)
- Contains: All endpoints table, common use cases, code snippets
- Use: Daily development reference
- Result: Fast lookups while coding

### 📖 For Navigation
**File:** `/docs/USER_SERVICE_DOCUMENTATION_INDEX.md` (30 KB)
- Contains: Overview, learning paths, use cases, checklists
- Use: Guide for developers and teams
- Result: Structured learning path

---

## 🎯 WHAT YOUR AI WILL BUILD

### 1. TypeScript Interfaces (25+)
```typescript
interface User {
  id: number;
  name: string;
  email: string;
  username: string;
  bio: string | null;
  followersCount: number;
  // ... and 15 more fields
}
// ... plus 24 more interfaces
```

### 2. Service Layer (35+ methods)
```typescript
class UserService {
  async getUser(userId: number): Promise<User>
  async updateUser(userId: number, data: UpdateUserRequest): Promise<User>
  async getSettings(userId: number): Promise<Settings>
  // ... plus 32 more methods
}
```

### 3. React Hooks (4 hooks)
```typescript
function useUser(userId: number)
function useProfile(userId: number)
function useSettings(userId: number)
function usePreferences(userId: number)
// All with loading states and error handling
```

### 4. Components (3+ components)
```typescript
<UserProfile userId={123} />
<SettingsPage userId={123} />
<ProfileEditForm userId={123} />
```

---

## 🔥 API ENDPOINTS COVERED

### 👤 User Management (9 endpoints)
```
POST   /api/users                    - Create user
GET    /api/users/{id}               - Get user
PUT    /api/users/{id}               - Update user
GET    /api/users/{id}/preferences   - Get preferences
PUT    /api/users/{id}/preferences   - Update preferences
GET    /api/users/{id}/priority      - Get priority list
PUT    /api/users/{id}/priority      - Update priority
GET    /api/users/{id}/categories    - Get category weights
POST   /api/users/{id}/categories    - Update categories
```

### 👥 Profile Management (3 endpoints)
```
GET    /api/profiles/{userId}              - Get profile by ID
GET    /api/profiles/username/{username}   - Get by username
PUT    /api/profiles/{userId}              - Update profile
```

### 🔑 Account Management (4 endpoints)
```
POST   /api/accounts                  - Create account
GET    /api/accounts/{userId}         - Get account
GET    /api/accounts/email/{email}    - Get by email
PUT    /api/accounts/{userId}         - Update account
```

### ⚙️ Settings Management (10 endpoints)
```
GET    /api/users/{id}/settings                      - Get all settings
PUT    /api/users/{id}/settings/account              - Update account
PUT    /api/users/{id}/settings/privacy              - Update privacy
PUT    /api/users/{id}/settings/security             - Update security
PUT    /api/users/{id}/settings/notifications        - Update notifications
PUT    /api/users/{id}/settings/theme                - Update theme
POST   /api/users/{id}/settings/privacy/block        - Block user
DELETE /api/users/{id}/settings/privacy/block/{id}   - Unblock user
POST   /api/users/{id}/settings/privacy/restrict     - Restrict user
DELETE /api/users/{id}/settings/privacy/restrict/{id}- Unrestrict user
```

### 🎨 Advanced Preferences (9 endpoints)
```
GET    /api/users/{id}/preferences                - Get with categories
PUT    /api/users/{id}/preferences                - Update with categories
GET    /api/users/{id}/preferences/categories     - Get only categories
POST   /api/users/{id}/preferences/categories     - Update categories
```

---

## 🚀 AI AGENT PROMPT (Copy & Paste)

```
I need you to implement a complete React + TypeScript frontend for the User Service.

Documentation File:
/home/srikanth/startup/social-backend/docs/USER_SERVICE_FRONTEND_INTEGRATION.md

Requirements:
1. Create all TypeScript interfaces from the documentation
2. Create a UserService class with axios for all 35 API endpoints
3. Add request/response interceptors for JWT token handling
4. Create React hooks: useUser, useProfile, useSettings, usePreferences
5. Create components: UserProfile, SettingsPage, ProfileEditForm
6. Implement proper error handling for all HTTP status codes
7. Add loading and error states to all hooks

Tech Stack:
- React 18+
- TypeScript 5+
- Axios for HTTP requests
- Functional components with hooks

Backend Configuration:
- Base URL: http://localhost:8080
- Auth: JWT token (from localStorage)
- Demo credentials: demo / demo

Follow the exact API endpoints, request/response formats, and TypeScript interfaces 
from the documentation. Include all CRUD operations, settings management, and 
block/unblock functionality.
```

**Expected Result:** Complete implementation in ~60 minutes

---

## ✅ WHAT'S INCLUDED IN DOCS

### API Reference
- ✅ All 35 endpoints with examples
- ✅ Request body formats
- ✅ Response body formats
- ✅ Error responses
- ✅ Authentication requirements

### TypeScript Code
- ✅ 25+ interfaces
- ✅ Complete UserService class
- ✅ Request/response interceptors
- ✅ 35+ service methods
- ✅ Proper error typing

### React Implementation
- ✅ 4 custom hooks with state management
- ✅ 3 example components
- ✅ Loading state handling
- ✅ Error state handling
- ✅ Optimistic updates pattern

### Testing
- ✅ Unit test examples
- ✅ Integration test examples
- ✅ E2E test examples
- ✅ Curl commands
- ✅ Postman collection reference

---

## 📋 IMPLEMENTATION CHECKLIST

### Phase 1: Setup (10 min)
```bash
npm install axios react@18 typescript@5
```
- [ ] Create TypeScript interfaces
- [ ] Setup axios instance
- [ ] Configure base URL

### Phase 2: Service Layer (15 min)
- [ ] Create UserService class
- [ ] Add JWT interceptor
- [ ] Implement all 35 methods
- [ ] Add error handling

### Phase 3: React Hooks (15 min)
- [ ] Create useUser hook
- [ ] Create useProfile hook
- [ ] Create useSettings hook
- [ ] Create usePreferences hook

### Phase 4: Components (20 min)
- [ ] Create UserProfile component
- [ ] Create SettingsPage component
- [ ] Create ProfileEditForm component
- [ ] Add styling

### Phase 5: Testing (10 min)
- [ ] Test with demo credentials
- [ ] Verify all endpoints
- [ ] Test error handling
- [ ] Test 401 redirect

**Total: ~70 minutes**

---

## 🔗 RELATED DOCS

| Service | Documentation File |
|---------|-------------------|
| **Auth Service** | `/docs/AI_AGENT_QUICK_REFERENCE.md` |
| **API Gateway** | `/api-gateway/API_GATEWAY_CONFIGURATION.md` |
| **Postman** | `/api-gateway/postman/README.md` |
| **Quick Ref** | `/QUICK_REFERENCE_CARD.md` |

---

## 🎓 USAGE EXAMPLES

### Get Current User
```typescript
const userId = localStorage.getItem('userId');
const token = localStorage.getItem('token');
const user = await userService.getUser(Number(userId));
```

### Update Profile
```typescript
await userService.updateProfile(userId, {
  bio: 'Software Developer',
  websiteLink: 'https://example.com'
});
```

### Toggle Private Account
```typescript
await userService.updatePrivacySettings(userId, {
  privateAccount: true
});
```

### Block User
```typescript
await userService.blockUser(userId, userIdToBlock);
```

---

## 📊 DOCUMENTATION STATS

```
Files Created:        3
Total Size:           ~145 KB
Total Lines:          ~2,850
Endpoints:            35
TypeScript Types:     25+
Service Methods:      35+
React Hooks:          4
Components:           3+
Code Examples:        50+
```

---

## 🎯 NEXT STEPS

### Option 1: AI Agent (Fastest)
1. Copy the AI prompt above
2. Give AI agent the integration guide file
3. Wait ~60 minutes
4. Review and test the code
5. Deploy!

### Option 2: Manual Development
1. Read `/docs/USER_SERVICE_QUICK_REFERENCE.md`
2. Copy TypeScript interfaces
3. Implement service layer
4. Create React hooks
5. Build components

### Option 3: Hybrid Approach
1. Let AI generate types and service layer
2. Manually create custom components
3. Add your own styling and features
4. Test and refine

---

## ⚠️ IMPORTANT NOTES

### Authentication Flow
1. **Login first** using Auth Service
2. **Save token** from login response
3. **Include token** in all User Service requests
4. **Handle 401** by redirecting to login

### Settings Endpoint Pattern
```
❌ Wrong: /api/settings/{userId}
✅ Right: /api/users/{userId}/settings
```

### Category Weights
```typescript
// Merge with existing
{ categoryWeights: {...}, replace: false }

// Replace all
{ categoryWeights: {...}, replace: true }
```

---

## 🎉 SUCCESS!

You now have complete documentation for integrating the User Service with your frontend!

### What You Can Build:
- ✅ User profile pages
- ✅ Settings management
- ✅ Preferences configuration
- ✅ Category weight management
- ✅ Block/unblock functionality
- ✅ Account management
- ✅ And much more!

---

**Ready to build? Start here:**
👉 `/docs/USER_SERVICE_FRONTEND_INTEGRATION.md`

**Questions? Check:**
👉 `/docs/USER_SERVICE_QUICK_REFERENCE.md`

**Need guidance? Read:**
👉 `/docs/USER_SERVICE_DOCUMENTATION_INDEX.md`

---

**Created:** November 24, 2025  
**Status:** ✅ Production Ready  
**Estimated Implementation:** 60-85 minutes

