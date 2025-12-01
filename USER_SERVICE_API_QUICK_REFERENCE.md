# 🚀 User Service API Quick Reference

**Updated**: December 18, 2025  
**Version**: v1 (All endpoints use `/api/v1`)

---

## 🎯 When to Use Which Endpoint?

### Viewing Profiles

| Task | Endpoint | Auth Required | Response |
|------|----------|---------------|----------|
| View someone's profile | `GET /api/v1/profiles/{userId}` | No | Public data only |
| View profile by username | `GET /api/v1/profiles/username/{username}` | No | Public data only |
| View your own profile | `GET /api/v1/profiles/me` | Yes | Full data (including email, phone) |
| Update your profile | `PUT /api/v1/profiles/me` | Yes | Full data |

### Admin/Internal Operations

| Task | Endpoint | Use Case |
|------|----------|----------|
| List all users | `GET /api/v1/users` | Admin dashboard |
| Find by email | `GET /api/v1/users/email/{email}` | Auth service lookup |
| Find by username | `GET /api/v1/users/username/{username}` | Internal services |

---

## 📋 Complete Endpoint List

### 👤 Profiles (Public-Facing)
```
GET    /api/v1/profiles/{userId}              # Public profile
GET    /api/v1/profiles/username/{username}   # Public profile by username
GET    /api/v1/profiles/me                    # Your profile (auth required)
PUT    /api/v1/profiles/me                    # Update your profile
```

### 👥 Users (Admin/Internal)
```
GET    /api/v1/users                          # List all (Admin)
GET    /api/v1/users/email/{email}            # Find by email (Internal)
GET    /api/v1/users/username/{username}      # Find by username (Internal)
```

### 🔐 Accounts
```
POST   /api/v1/accounts                       # Create account
GET    /api/v1/accounts/{userId}              # Get by ID
GET    /api/v1/accounts/email/{email}         # Get by email
PUT    /api/v1/accounts/{userId}              # Update account
```

### ⚙️ Settings
```
GET    /api/v1/users/{userId}/settings                      # Get all settings
PUT    /api/v1/users/{userId}/settings/account              # Account settings
PUT    /api/v1/users/{userId}/settings/privacy              # Privacy settings
PUT    /api/v1/users/{userId}/settings/security             # Security settings
PUT    /api/v1/users/{userId}/settings/notifications        # Notifications
PUT    /api/v1/users/{userId}/settings/theme                # Theme
POST   /api/v1/users/{userId}/settings/privacy/block        # Block user
DELETE /api/v1/users/{userId}/settings/privacy/block/{id}   # Unblock user
POST   /api/v1/users/{userId}/settings/privacy/restrict     # Restrict user
DELETE /api/v1/users/{userId}/settings/privacy/restrict/{id}# Unrestrict user
```

### 📋 Preferences
```
GET    /api/v1/users/{userId}/preferences             # Get preferences
PUT    /api/v1/users/{userId}/preferences             # Update preferences
GET    /api/v1/users/{userId}/preferences/categories  # Get category weights
POST   /api/v1/users/{userId}/preferences/categories  # Update category weights
```

### 🎯 Priority
```
GET    /api/v1/users/{userId}/priority                # Get priority list
PUT    /api/v1/users/{userId}/priority                # Update priority list
```

---

## 🔒 Privacy Differences

### Public Profile Response (`/api/v1/profiles/{userId}`)
```json
{
  "id": 1,
  "username": "johndoe",
  "name": "John Doe",
  "displayName": "John Doe",
  "avatarUrl": "https://...",
  "bio": "Software Developer",
  "pronouns": "he/him",
  "websiteLink": "https://...",
  "gender": "Male",
  "storyHighlights": [],
  "postsCount": 42,
  "reelsCount": 10,
  "followersCount": 500,
  "followingCount": 300,
  "createdAt": "2025-01-01T00:00:00Z",
  "updatedAt": "2025-12-18T00:00:00Z"
}
```
❌ **Excludes**: email, phoneNumber, dateOfBirth

### Private Profile Response (`/api/v1/profiles/me`)
```json
{
  "id": 1,
  "username": "johndoe",
  "name": "John Doe",
  "email": "john@example.com",          // ✅ Included
  "displayName": "John Doe",
  "avatarUrl": "https://...",
  "bio": "Software Developer",
  "pronouns": "he/him",
  "websiteLink": "https://...",
  "gender": "Male",
  "phoneNumber": "+1234567890",         // ✅ Included
  "dateOfBirth": "1990-01-01",          // ✅ Included
  "storyHighlights": [],
  "postsCount": 42,
  "reelsCount": 10,
  "followersCount": 500,
  "followingCount": 300,
  "createdAt": "2025-01-01T00:00:00Z",
  "updatedAt": "2025-12-18T00:00:00Z"
}
```
✅ **Includes**: email, phoneNumber, dateOfBirth

---

## 🧪 Testing Examples

### 1. View Public Profile (No Auth)
```bash
curl http://localhost:8080/api/v1/profiles/1
```

### 2. View Your Own Profile (With Auth)
```bash
curl -H "Authorization: Bearer YOUR_TOKEN" \
     -H "X-User-Id: 1" \
     http://localhost:8080/api/v1/profiles/me
```

### 3. Update Your Profile
```bash
curl -X PUT \
     -H "Authorization: Bearer YOUR_TOKEN" \
     -H "X-User-Id: 1" \
     -H "Content-Type: application/json" \
     -d '{"bio": "New bio", "displayName": "New Name"}' \
     http://localhost:8080/api/v1/profiles/me
```

### 4. Get User Settings
```bash
curl http://localhost:8080/api/v1/users/1/settings
```

### 5. Update Privacy Settings
```bash
curl -X PUT \
     -H "Content-Type: application/json" \
     -d '{"profileVisibility": "PUBLIC", "showEmail": false}' \
     http://localhost:8080/api/v1/users/1/settings/privacy
```

### 6. Get Priority List
```bash
curl http://localhost:8080/api/v1/users/1/priority
```

### 7. Update Category Weights
```bash
curl -X POST \
     -H "Content-Type: application/json" \
     -d '{"categoryWeights": {"Technology": 0.8, "Sports": 0.6}, "replace": false}' \
     http://localhost:8080/api/v1/users/1/preferences/categories
```

---

## ❌ Deprecated (Don't Use)

These endpoints are deprecated and will be removed:

```
❌ GET  /profiles/{userId}/legacy    # Use /api/v1/profiles/{userId} instead
❌ PUT  /profiles/{userId}            # Use /api/v1/profiles/me instead
```

---

## 🔑 Authentication Headers

Most endpoints require authentication. Include these headers:

```http
Authorization: Bearer YOUR_JWT_TOKEN
X-User-Id: YOUR_USER_ID
```

---

## 📱 Postman Collection

Import the updated collection:
- **File**: `user-service/postman/User Service.postman_collection.json`
- **Version**: 3.1.0
- **Base URL**: `http://localhost:8080`

---

## 🎨 Response Status Codes

| Code | Meaning |
|------|---------|
| 200 | Success |
| 201 | Created (for POST requests) |
| 204 | No Content (for DELETE requests) |
| 400 | Bad Request (invalid data) |
| 401 | Unauthorized (missing/invalid auth) |
| 403 | Forbidden (insufficient permissions) |
| 404 | Not Found (user doesn't exist) |
| 500 | Internal Server Error |

---

## 📦 Request Body Examples

### Update Profile
```json
{
  "name": "John Doe",
  "displayName": "Johnny",
  "bio": "Software Developer",
  "avatarUrl": "https://example.com/avatar.jpg",
  "pronouns": "he/him",
  "websiteLink": "https://johndoe.com",
  "gender": "Male",
  "phoneNumber": "+1234567890",
  "dateOfBirth": "1990-01-01",
  "storyHighlights": ["Tech", "Travel"]
}
```

### Update Preferences
```json
{
  "language": "en",
  "notificationsEnabled": true,
  "theme": "dark"
}
```

### Update Priority
```json
{
  "priorities": [
    {"category": "Technology", "weight": 0.8},
    {"category": "Sports", "weight": 0.6},
    {"category": "Music", "weight": 0.4}
  ]
}
```

### Block User
```json
{
  "userIdToBlock": 123
}
```

---

## 🆘 Common Issues

### Issue: 404 Not Found
**Cause**: Using old endpoint without `/api/v1`  
**Fix**: Add `/api/v1` prefix to all endpoints

### Issue: 401 Unauthorized
**Cause**: Missing or invalid JWT token  
**Fix**: Include valid `Authorization: Bearer TOKEN` header

### Issue: Getting sensitive data when you shouldn't
**Cause**: Using wrong endpoint  
**Fix**: Use `/api/v1/profiles/{userId}` for public profiles, not `/api/v1/users/{userId}`

---

## ✅ Best Practices

1. **Use profiles endpoints** for public-facing features
2. **Use users endpoints** only for admin/internal operations
3. **Always include authentication** headers when required
4. **Check response types** - Public vs Private
5. **Follow RESTful conventions** - GET for read, PUT for update, POST for create, DELETE for remove

---

**Need Help?**
- Review: `USER_SERVICE_FIX_SUMMARY.md`
- Checklist: `USER_SERVICE_VERIFICATION_CHECKLIST.md`
- Details: `USER_SERVICE_DUPLICATION_FIX_COMPLETE.md`

---

**Last Updated**: December 18, 2025  
**Service Version**: 0.0.1-SNAPSHOT  
**API Version**: v1

