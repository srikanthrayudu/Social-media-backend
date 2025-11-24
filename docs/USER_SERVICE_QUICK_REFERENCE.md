# 🚀 User Service - Quick Reference Card

**For AI Agents & Developers**  
**Date:** November 24, 2025

---

## ⚡ Quick Setup (Copy & Paste)

### 1. Configuration
```typescript
const API_BASE = 'http://localhost:8080';
const token = localStorage.getItem('token');
const userId = localStorage.getItem('userId');
```

### 2. Headers
```typescript
const headers = {
  'Authorization': `Bearer ${token}`,
  'Content-Type': 'application/json'
};
```

---

## 📍 All Endpoints at a Glance

### 👤 User Management (`/api/users`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/users` | Create user |
| GET | `/api/users/{id}` | Get user by ID |
| PUT | `/api/users/{id}` | Update user |
| GET | `/api/users/{id}/preferences` | Get preferences |
| PUT | `/api/users/{id}/preferences` | Update preferences |
| GET | `/api/users/{id}/priority` | Get priority list |
| PUT | `/api/users/{id}/priority` | Update priority list |
| GET | `/api/users/{id}/categories` | Get category weights |
| POST | `/api/users/{id}/categories` | Update category weights |

### 👥 Profile Management (`/api/profiles`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/profiles/{userId}` | Get profile by ID |
| GET | `/api/profiles/username/{username}` | Get profile by username |
| PUT | `/api/profiles/{userId}` | Update profile |

### 🔑 Account Management (`/api/accounts`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/accounts` | Create account |
| GET | `/api/accounts/{userId}` | Get account by ID |
| GET | `/api/accounts/email/{email}` | Get account by email |
| PUT | `/api/accounts/{userId}` | Update account |

### ⚙️ Settings Management (`/api/users/{userId}/settings`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/settings` | Get all settings |
| PUT | `/settings/account` | Update account settings |
| PUT | `/settings/privacy` | Update privacy settings |
| PUT | `/settings/security` | Update security settings |
| PUT | `/settings/notifications` | Update notification settings |
| PUT | `/settings/theme` | Update theme settings |
| POST | `/settings/privacy/block` | Block user |
| DELETE | `/settings/privacy/block/{id}` | Unblock user |
| POST | `/settings/privacy/restrict` | Restrict user |
| DELETE | `/settings/privacy/restrict/{id}` | Unrestrict user |

---

## 🎯 Common Use Cases

### Get Current User Profile
```typescript
const userId = localStorage.getItem('userId');
const response = await axios.get(
  `http://localhost:8080/api/users/${userId}`,
  { headers: { 'Authorization': `Bearer ${token}` } }
);
const user = response.data;
```

### Update User Bio
```typescript
const response = await axios.put(
  `http://localhost:8080/api/users/${userId}`,
  { bio: 'New bio text' },
  { headers: { 'Authorization': `Bearer ${token}` } }
);
```

### Get User Settings
```typescript
const response = await axios.get(
  `http://localhost:8080/api/users/${userId}/settings`,
  { headers: { 'Authorization': `Bearer ${token}` } }
);
const settings = response.data;
```

### Toggle Private Account
```typescript
const response = await axios.put(
  `http://localhost:8080/api/users/${userId}/settings/privacy`,
  { privateAccount: true },
  { headers: { 'Authorization': `Bearer ${token}` } }
);
```

### Block Another User
```typescript
const response = await axios.post(
  `http://localhost:8080/api/users/${userId}/settings/privacy/block`,
  { userIdToBlock: 456 },
  { headers: { 'Authorization': `Bearer ${token}` } }
);
```

### Update Category Weights
```typescript
const response = await axios.post(
  `http://localhost:8080/api/users/${userId}/categories`,
  { 
    categoryWeights: { technology: 0.9, sports: 0.7 },
    replace: false 
  },
  { headers: { 'Authorization': `Bearer ${token}` } }
);
```

### Search User by Username
```typescript
const response = await axios.get(
  `http://localhost:8080/api/profiles/username/demo`,
  { headers: { 'Authorization': `Bearer ${token}` } }
);
const profile = response.data;
```

---

## 📦 Essential TypeScript Types

```typescript
interface User {
  id: number;
  name: string;
  email: string;
  username: string;
  avatarUrl: string | null;
  bio: string | null;
  followersCount: number;
  followingCount: number;
  postsCount: number;
  // ... see full docs for complete interface
}

interface Settings {
  userId: number;
  accountSettings: { passwordChangeRequired: boolean };
  privacySettings: {
    privateAccount: boolean;
    blockedUserIds: number[];
    restrictedUserIds: number[];
    // ... see full docs for complete interface
  };
  // ... see full docs for complete interface
}

interface Preferences {
  userId: number;
  language: string;
  theme: string;
  notificationsEnabled: boolean;
  categoryWeights?: Record<string, number>;
}
```

---

## ⚠️ Error Codes

| Code | Meaning | Action |
|------|---------|--------|
| 400 | Bad Request | Check request body/validation |
| 401 | Unauthorized | Redirect to login |
| 404 | Not Found | User/resource doesn't exist |
| 409 | Conflict | Email/username already exists |
| 500 | Server Error | Retry or show error message |

---

## 🔥 React Hook Example

```typescript
function useUser(userId: number) {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchUser = async () => {
      try {
        const token = localStorage.getItem('token');
        const response = await axios.get(
          `http://localhost:8080/api/users/${userId}`,
          { headers: { 'Authorization': `Bearer ${token}` } }
        );
        setUser(response.data);
      } catch (error) {
        console.error('Failed to fetch user:', error);
      } finally {
        setLoading(false);
      }
    };
    fetchUser();
  }, [userId]);

  return { user, loading };
}
```

---

## 📝 Testing Commands

```bash
# Get user
curl -X GET http://localhost:8080/api/users/1 \
  -H "Authorization: Bearer YOUR_TOKEN"

# Update user
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"bio":"Updated bio"}'

# Get settings
curl -X GET http://localhost:8080/api/users/1/settings \
  -H "Authorization: Bearer YOUR_TOKEN"
```

---

## 📚 Full Documentation

For complete details, see:
- **Full Guide:** `/docs/USER_SERVICE_FRONTEND_INTEGRATION.md`
- **Auth Guide:** `/docs/AI_AGENT_QUICK_REFERENCE.md`
- **Postman Collection:** `/api-gateway/postman/README.md`

---

## ✅ Checklist for AI Implementation

- [ ] Install axios
- [ ] Create TypeScript interfaces
- [ ] Create UserService class
- [ ] Add JWT interceptor
- [ ] Create useUser hook
- [ ] Create useSettings hook
- [ ] Create UserProfile component
- [ ] Create SettingsPage component
- [ ] Add error handling
- [ ] Test all endpoints

**Estimated Time: 45-60 minutes**

---

**Last Updated:** November 24, 2025  
**Status:** Production Ready  
**Total Endpoints:** 35

