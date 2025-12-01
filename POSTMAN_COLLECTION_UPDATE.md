# User Service Postman Collection Update

**Date**: December 18, 2025  
**Status**: ✅ Complete

---

## Summary

Updated the User Service Postman collection to align with the new API v1 routing architecture.

---

## Changes Made

### 1. Collection Metadata
- **Version**: Updated from `2.0.0` to `3.0.0`
- **Base URL**: Changed from `http://localhost:8081` (direct service) to `http://localhost:8080` (API Gateway)
- **Description**: Added "(API v1)" to indicate versioned API

### 2. All Endpoints Updated to `/api/v1/` Prefix

#### Users Section (9 endpoints)
- ✅ Create User: `/api/v1/users`
- ✅ Get User: `/api/v1/users/{userId}`
- ✅ Update User: `/api/v1/users/{userId}`
- ✅ Get User Preferences: `/api/v1/users/{userId}/preferences`
- ✅ Update User Preferences: `/api/v1/users/{userId}/preferences`
- ✅ Get Priority List: `/api/v1/users/{userId}/priority`
- ✅ Update Priority List: `/api/v1/users/{userId}/priority`
- ✅ Get Category Weights: `/api/v1/users/{userId}/categories`
- ✅ Update Category Weights: `/api/v1/users/{userId}/categories`

#### Profiles Section (3 endpoints)
- ✅ Get Profile by ID: `/api/v1/profiles/{userId}`
- ✅ Get Profile by Username: `/api/v1/profiles/username/{username}`
- ✅ Update Profile: `/api/v1/profiles/{userId}`

#### Accounts Section (4 endpoints)
- ✅ Create Account: `/api/v1/accounts`
- ✅ Get Account by ID: `/api/v1/accounts/{userId}`
- ✅ Get Account by Email: `/api/v1/accounts/email/{email}`
- ✅ Update Account: `/api/v1/accounts/{userId}`

#### Settings Section (11 endpoints)
- ✅ Get User Settings: `/api/v1/users/{userId}/settings`
- ✅ Update Account Settings: `/api/v1/users/{userId}/settings/account`
- ✅ Update Privacy Settings: `/api/v1/users/{userId}/settings/privacy`
- ✅ Update Security Settings: `/api/v1/users/{userId}/settings/security`
- ✅ Update Notification Settings: `/api/v1/users/{userId}/settings/notifications`
- ✅ Update Theme Settings: `/api/v1/users/{userId}/settings/theme`
- ✅ Block User: `/api/v1/users/{userId}/settings/privacy/block`
- ✅ Unblock User: `/api/v1/users/{userId}/settings/privacy/block/{blockedUserId}`
- ✅ Restrict User: `/api/v1/users/{userId}/settings/privacy/restrict`
- ✅ Unrestrict User: `/api/v1/users/{userId}/settings/privacy/restrict/{restrictedUserId}`

#### Preferences (Alternate API) Section (4 endpoints)
- ✅ Get Preferences: `/api/v1/users/{userId}/preferences`
- ✅ Update Preferences: `/api/v1/users/{userId}/preferences`
- ✅ Get Category Weights Only: `/api/v1/users/{userId}/preferences/categories`
- ✅ Update Category Weights Only: `/api/v1/users/{userId}/preferences/categories`

---

## Total Updates
- **31 endpoints** updated to use `/api/v1/` prefix
- **5 sections** updated (Users, Profiles, Accounts, Settings, Preferences)
- **1 base URL** changed to API Gateway (port 8080)

---

## Benefits

### ✅ Gateway Routing
- All requests now go through the API Gateway
- Proper load balancing and circuit breakers
- Centralized authentication and rate limiting

### ✅ API Versioning
- Clean v1 versioning for all endpoints
- Future-proof for v2, v3, etc.
- Follows industry best practices

### ✅ Consistency
- Aligned with other service collections
- Matches API_V1_ONLY_GUIDE.md documentation
- Consistent with gateway routing configuration

### ✅ Production Ready
- Uses production gateway port (8080)
- Proper service discovery through gateway
- Ready for deployment and testing

---

## How to Use

1. **Import** the updated collection into Postman
2. **Set** the `token` variable after authentication
3. **Update** `userId` and `username` variables as needed
4. **Run** requests through the API Gateway (port 8080)

---

## Related Documentation
- `API_V1_ONLY_GUIDE.md` - API versioning strategy
- `api-gateway/src/main/resources/application.yml` - Gateway routing configuration
- `FRONTEND_INTEGRATION_GUIDE.md` - Frontend integration with v1 APIs

---

## File Location
`/home/srikanth-r/Desktop/social-media-backend/user-service/postman/User Service.postman_collection.json`

