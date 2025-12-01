# Postman Collection Duplicate Endpoints Analysis

**Date**: December 18, 2025  
**Status**: ⚠️ Issues Found

---

## Critical Issues Found

### 1. ❌ Duplicate Preferences Endpoints

The collection has **DUPLICATE** endpoints for user preferences:

#### "Users" Section:
- `GET /api/v1/users/{userId}/preferences` - "Get User Preferences"
- `PUT /api/v1/users/{userId}/preferences` - "Update User Preferences"

#### "Preferences (Alternate API)" Section:
- `GET /api/v1/users/{userId}/preferences` - "Get Preferences" ⚠️ **DUPLICATE**
- `PUT /api/v1/users/{userId}/preferences` - "Update Preferences" ⚠️ **DUPLICATE**

**Impact**: These are the **exact same endpoints** serving the same purpose. The "Alternate API" section should be removed.

---

### 2. ❌ Incomplete v1 Migration in Accounts Section

Some endpoints still use old paths:

- ✅ `POST /api/v1/accounts` - Create Account (Correct)
- ❌ `GET /accounts/{userId}` - Get Account by ID (MISSING /api/v1/)
- ❌ `GET /accounts/email/{email}` - Get Account by Email (MISSING /api/v1/)
- ✅ `PUT /api/v1/accounts/{userId}` - Update Account (Correct)

---

### 3. ❌ Incomplete v1 Migration in Settings Section

Some endpoints still use old paths:

- ❌ `GET /api/users/{userId}/settings` - Get User Settings (MISSING v1)
- ❌ `PUT /api/users/{userId}/settings/account` - Update Account Settings (MISSING v1)
- ✅ `PUT /api/v1/users/{userId}/settings/privacy` - Update Privacy Settings (Correct)
- ❌ `PUT /api/users/{userId}/settings/security` - Update Security Settings (MISSING v1)
- ❌ `PUT /api/users/{userId}/settings/notifications` - Update Notification Settings (MISSING v1)
- ✅ `PUT /api/v1/users/{userId}/settings/theme` - Update Theme Settings (Correct)
- ❌ `POST /api/users/{userId}/settings/privacy/block` - Block User (MISSING v1)
- ❌ `DELETE /api/users/{userId}/settings/privacy/block/{id}` - Unblock User (MISSING v1)
- ❌ `POST /api/users/{userId}/settings/privacy/restrict` - Restrict User (MISSING v1)
- ❌ `DELETE /api/users/{userId}/settings/privacy/restrict/{id}` - Unrestrict User (MISSING v1)

---

### 4. ❌ Inconsistent Preferences (Alternate API) Section

- ❌ `GET /users/{userId}/preferences` - Get Preferences (MISSING /api/v1/)
- ❌ `PUT /users/{userId}/preferences` - Update Preferences (MISSING /api/v1/)
- ✅ `GET /api/v1/users/{userId}/preferences/categories` - Get Category Weights Only (Correct)
- ✅ `POST /api/v1/users/{userId}/preferences/categories` - Update Category Weights Only (Correct)

---

## Recommended Actions

### 1. ✅ Remove Duplicate "Preferences (Alternate API)" Section
Since the "Users" section already has preferences endpoints at the correct paths, the entire "Preferences (Alternate API)" section should be **DELETED**.

### 2. ✅ Fix Incomplete Accounts Endpoints
Update the two GET endpoints to use `/api/v1/accounts/...`

### 3. ✅ Fix Incomplete Settings Endpoints
Update all 8 endpoints in Settings section to use `/api/v1/users/...`

---

## Summary

| Issue | Count | Severity |
|-------|-------|----------|
| Duplicate Preferences | 2 | 🔴 Critical |
| Missing /api/v1/ prefix | 12 | 🔴 Critical |
| Inconsistent routing | 14 total | 🔴 Critical |

**Total Endpoints**: 31  
**Correct Endpoints**: 17 (55%)  
**Incorrect Endpoints**: 14 (45%)  

---

## Next Steps

1. Remove "Preferences (Alternate API)" section entirely
2. Fix all endpoints missing `/api/v1/` prefix
3. Re-validate collection
4. Update version to 3.1.0

