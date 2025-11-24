# 📚 User Service Documentation Index

**Complete Frontend Integration Resources**  
**Date:** November 24, 2025  
**Service:** User Service via API Gateway

---

## 🎯 Start Here

### For Frontend AI Agents
**Give this file to your AI agent:**
```
/home/srikanth/startup/social-backend/docs/USER_SERVICE_FRONTEND_INTEGRATION.md
```

**Quick Reference:**
```
/home/srikanth/startup/social-backend/docs/USER_SERVICE_QUICK_REFERENCE.md
```

---

## 📖 Documentation Files

### 1. Complete Integration Guide
**File:** `USER_SERVICE_FRONTEND_INTEGRATION.md` (100+ KB)

**Contains:**
- ✅ All 35 API endpoints with examples
- ✅ TypeScript interfaces for all types
- ✅ Complete React service layer
- ✅ Custom React hooks
- ✅ Example components
- ✅ Error handling patterns
- ✅ Testing guide
- ✅ AI agent prompt template

**Best For:** Complete implementation reference

### 2. Quick Reference Card
**File:** `USER_SERVICE_QUICK_REFERENCE.md` (15 KB)

**Contains:**
- ✅ All endpoints in table format
- ✅ Common use cases with code
- ✅ Essential TypeScript types
- ✅ Quick testing commands
- ✅ React hook examples
- ✅ Implementation checklist

**Best For:** Quick lookups during development

### 3. Postman Collection
**File:** `/api-gateway/postman/API Gateway.postman_collection.json`

**Contains:**
- ✅ Pre-configured requests for all endpoints
- ✅ Environment variables
- ✅ Test scripts
- ✅ Request examples

**Best For:** Manual testing and exploration

---

## 🚀 Quick Start Paths

### Path 1: AI Agent Implementation (Recommended)
1. **Read:** `USER_SERVICE_FRONTEND_INTEGRATION.md`
2. **Use Prompt Template** (at end of file)
3. **Let AI implement** everything in 60 minutes
4. **Test** with Postman collection

### Path 2: Manual Development
1. **Scan:** `USER_SERVICE_QUICK_REFERENCE.md`
2. **Copy:** TypeScript interfaces from integration guide
3. **Implement:** Service layer and hooks
4. **Reference:** Full guide for details
5. **Test:** Using Postman or curl commands

### Path 3: Quick Prototype
1. **Copy:** React hook example from quick reference
2. **Test:** With curl commands
3. **Expand:** As needed using full guide

---

## 📋 API Endpoints Overview

### User Management (9 endpoints)
- Create, read, update users
- Manage preferences
- Manage priority lists
- Manage category weights

### Profile Management (3 endpoints)
- Get profile by ID or username
- Update profile information

### Account Management (4 endpoints)
- Create, read, update accounts
- Search by email

### Settings Management (10 endpoints)
- Privacy, security, notifications, theme
- Block/unblock users
- Restrict/unrestrict users

### Advanced Preferences (9 endpoints)
- Category weights (JSONB)
- Combined preferences + categories
- Merge or replace operations

**Total: 35 endpoints**

---

## 🔧 Technical Stack

### Backend
- **Gateway:** Spring Cloud Gateway (Port 8080)
- **Service:** User Service (Port 8081)
- **Auth:** JWT tokens
- **Discovery:** Eureka
- **Database:** PostgreSQL

### Frontend (Recommended)
- **Framework:** React 18+
- **Language:** TypeScript 5+
- **HTTP Client:** Axios
- **State:** React Hooks
- **Styling:** Your choice (Tailwind, MUI, etc.)

---

## 🎓 Learning Path

### Beginner
1. Start with Quick Reference Card
2. Test one endpoint with Postman
3. Implement one React hook
4. Build one component

### Intermediate
1. Read Integration Guide sections
2. Implement complete service layer
3. Create all custom hooks
4. Build settings page

### Advanced
1. Understand full integration guide
2. Implement all features
3. Add advanced error handling
4. Create comprehensive tests

---

## 📦 What You Get

### TypeScript Interfaces
- ✅ User, Profile, Account
- ✅ Settings (5 sub-types)
- ✅ Preferences, CategoryWeights
- ✅ Priority, PriorityItem
- ✅ All request/response types

**Total: 20+ interfaces**

### Service Methods
- ✅ User CRUD operations
- ✅ Profile management
- ✅ Account management
- ✅ Settings management
- ✅ Preferences & categories
- ✅ Block/unblock operations

**Total: 35+ methods**

### React Hooks
- ✅ useUser
- ✅ useProfile
- ✅ useSettings
- ✅ usePreferences
- ✅ With loading & error states

**Total: 4 main hooks**

### Example Components
- ✅ UserProfile
- ✅ SettingsPage
- ✅ ProfileEdit
- ✅ With full TypeScript support

**Total: 3+ components**

---

## 🔗 Related Documentation

### Auth Service Integration
- **File:** `/docs/AI_AGENT_QUICK_REFERENCE.md`
- **Purpose:** Login, register, JWT tokens
- **Required:** Yes (get token first)

### API Gateway Configuration
- **File:** `/api-gateway/API_GATEWAY_CONFIGURATION.md`
- **Purpose:** Gateway routing, CORS, security
- **Required:** For deployment

### Postman Guide
- **File:** `/api-gateway/postman/README.md`
- **Purpose:** Collection usage, testing
- **Required:** For manual testing

### Main Quick Reference
- **File:** `/QUICK_REFERENCE_CARD.md`
- **Purpose:** All services overview
- **Required:** For navigation

---

## 🎯 Use Cases

### 1. User Profile Page
**Endpoints Needed:**
- `GET /api/users/{id}` - Get user data
- `GET /api/profiles/{id}` - Get profile data
- `PUT /api/profiles/{id}` - Update profile

**Components:**
- UserProfile component
- ProfileEdit form
- Avatar uploader

### 2. Settings Page
**Endpoints Needed:**
- `GET /api/users/{id}/settings` - Get all settings
- `PUT /api/users/{id}/settings/privacy` - Update privacy
- `PUT /api/users/{id}/settings/notifications` - Update notifications
- `POST /api/users/{id}/settings/privacy/block` - Block user

**Components:**
- SettingsPage component
- Privacy settings panel
- Notification settings panel
- Blocked users list

### 3. User Preferences
**Endpoints Needed:**
- `GET /api/users/{id}/preferences` - Get preferences
- `PUT /api/users/{id}/preferences` - Update preferences
- `GET /api/users/{id}/categories` - Get category weights

**Components:**
- PreferencesPage component
- Theme selector
- Language selector
- Category weights manager

### 4. User Discovery
**Endpoints Needed:**
- `GET /api/profiles/username/{username}` - Search by username
- `GET /api/profiles/{id}` - View profile

**Components:**
- UserSearch component
- UserCard component
- ProfileView component

---

## ⚡ Performance Tips

### 1. Caching
```typescript
// Cache user data
const userCache = new Map<number, User>();

async function getUser(userId: number) {
  if (userCache.has(userId)) {
    return userCache.get(userId)!;
  }
  const user = await userService.getUser(userId);
  userCache.set(userId, user);
  return user;
}
```

### 2. Optimistic Updates
```typescript
// Update UI immediately, rollback on error
const updateUser = async (data: UpdateUserRequest) => {
  const previous = user;
  setUser({ ...user, ...data }); // Optimistic
  try {
    await userService.updateUser(userId, data);
  } catch (err) {
    setUser(previous); // Rollback
    throw err;
  }
};
```

### 3. Batch Requests
```typescript
// Load multiple users at once
const users = await Promise.all([
  userService.getUser(1),
  userService.getUser(2),
  userService.getUser(3),
]);
```

---

## 🧪 Testing Examples

### Unit Test
```typescript
test('useUser hook fetches user data', async () => {
  const { result } = renderHook(() => useUser(1));
  await waitFor(() => expect(result.current.loading).toBe(false));
  expect(result.current.user?.id).toBe(1);
});
```

### Integration Test
```typescript
test('update user profile flow', async () => {
  const user = await userService.getUser(1);
  const updated = await userService.updateUser(1, { bio: 'New bio' });
  expect(updated.bio).toBe('New bio');
});
```

### E2E Test
```typescript
test('settings page workflow', async () => {
  render(<SettingsPage userId={1} />);
  await waitFor(() => screen.getByText('Privacy'));
  fireEvent.click(screen.getByLabelText('Private Account'));
  await waitFor(() => expect(screen.getByLabelText('Private Account')).toBeChecked());
});
```

---

## 📞 Support & Help

### Documentation Issues
- Check `/docs/USER_SERVICE_FRONTEND_INTEGRATION.md` for detailed info
- Review error handling section for common issues
- Verify JWT token is valid and not expired

### API Issues
- Test with Postman collection first
- Check API Gateway logs
- Verify service is registered with Eureka

### Implementation Issues
- Review TypeScript interfaces
- Check axios interceptor configuration
- Verify headers include Authorization token

---

## ✅ Implementation Checklist

### Phase 1: Setup (10 min)
- [ ] Install dependencies (axios, react, typescript)
- [ ] Create project structure
- [ ] Setup environment variables
- [ ] Configure base URL

### Phase 2: Types (10 min)
- [ ] Copy TypeScript interfaces
- [ ] Create index.ts for exports
- [ ] Verify type compilation

### Phase 3: Service Layer (15 min)
- [ ] Create UserService class
- [ ] Add axios instance
- [ ] Add request interceptor (JWT)
- [ ] Add response interceptor (401)
- [ ] Implement all 35 methods

### Phase 4: Hooks (15 min)
- [ ] Create useUser hook
- [ ] Create useProfile hook
- [ ] Create useSettings hook
- [ ] Create usePreferences hook
- [ ] Add loading & error states

### Phase 5: Components (20 min)
- [ ] Create UserProfile component
- [ ] Create SettingsPage component
- [ ] Create PreferencesPage component
- [ ] Add styling
- [ ] Add form validation

### Phase 6: Testing (15 min)
- [ ] Test login flow
- [ ] Test user CRUD
- [ ] Test settings updates
- [ ] Test error handling
- [ ] Test 401 redirect

**Total Time: ~85 minutes**

---

## 🎉 Success Criteria

### ✅ You're Done When:
- All TypeScript compiles without errors
- All API calls include Authorization header
- 401 errors redirect to login
- Loading states work correctly
- Error messages display properly
- User can view/edit profile
- User can update settings
- User can block/unblock others
- All tests pass

---

## 📊 Documentation Statistics

| Metric | Count |
|--------|-------|
| Total Endpoints | 35 |
| TypeScript Interfaces | 20+ |
| Service Methods | 35+ |
| React Hooks | 4 |
| Example Components | 3+ |
| Code Examples | 50+ |
| Documentation Files | 3 |
| Total Documentation Size | ~115 KB |
| Estimated Implementation Time | 60-85 min |

---

## 🔄 Updates & Versioning

**Version:** 1.0  
**Date:** November 24, 2025  
**Status:** Production Ready

**Change Log:**
- Initial release with complete User Service integration
- 35 endpoints documented
- Full TypeScript support
- React hooks and components
- Testing examples included

---

## 📝 Notes

### Important
- All endpoints require JWT authentication
- Token must be obtained from Auth Service first
- User ID comes from login response
- Settings endpoint has different prefix pattern

### Tips
- Use Quick Reference for daily work
- Use Integration Guide for implementation
- Use Postman for testing
- Cache user data when possible
- Handle 401 errors gracefully

### Gotchas
- Settings endpoints use `/api/users/{id}/settings` not `/api/settings`
- Category weights can be merged OR replaced (use `replace` flag)
- Some fields are nullable (check TypeScript interfaces)
- StripPrefix=1 removes `/api` from routes

---

**🎯 Ready to build an amazing user management system! 🎯**

**For Questions:**
- Check Integration Guide first
- Review Quick Reference examples
- Test with Postman collection
- Verify with curl commands

**Last Updated:** November 24, 2025  
**Maintained By:** Social Backend Team

