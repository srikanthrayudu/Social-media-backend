# Frontend Configuration Guide

## 🎯 Overview

Your backend recently migrated to Kubernetes-style DNS naming **between microservices**. However, this **does NOT affect your frontend** configuration. Your frontend should continue to communicate through the **API Gateway** only.

---

## ✅ What You Need to Know

### **Frontend Should ONLY Talk to API Gateway**

Your frontend application should **never** communicate directly with individual microservices. All requests must go through the API Gateway.

**✅ Correct Frontend Configuration:**
```javascript
// Frontend should ONLY use the API Gateway URL
const API_BASE_URL = 'http://localhost:8080';  // API Gateway
```

**❌ Wrong (Never do this in frontend):**
```javascript
// NEVER access microservices directly from frontend
const USER_SERVICE = 'http://localhost:8081';     // ❌ Wrong
const MEDIA_SERVICE = 'http://localhost:8082';    // ❌ Wrong
const AUTH_SERVICE = 'http://localhost:8084';     // ❌ Wrong
```

---

## 🔌 API Gateway Endpoints

### API Gateway Configuration
- **Local Development:** `http://localhost:8080`
- **Production:** `https://your-domain.com` (or your production URL)
- **Port:** `8080` (API Gateway port)

### API Versioning
All APIs now use **v1** prefix:
```
/api/v1/{service}/{endpoint}
```

---

## 📋 Complete API Endpoint Reference

### 1. Authentication (`/api/v1/auth/**)
```javascript
// Base URL
const AUTH_BASE = `${API_GATEWAY}/api/v1/auth`;

// Endpoints
POST   /api/v1/auth/register          // Register new user
POST   /api/v1/auth/login             // Login
POST   /api/v1/auth/logout            // Logout
POST   /api/v1/auth/refresh-token     // Refresh JWT token
GET    /api/v1/auth/validate          // Validate token
```

### 2. WebAuthn (`/api/v1/webauthn/**)
```javascript
// Base URL
const WEBAUTHN_BASE = `${API_GATEWAY}/api/v1/webauthn`;

// Endpoints
POST   /api/v1/webauthn/register/start         // Start WebAuthn registration
POST   /api/v1/webauthn/register/finish        // Complete registration
POST   /api/v1/webauthn/authenticate/start     // Start authentication
POST   /api/v1/webauthn/authenticate/finish    // Complete authentication
```

### 3. User Service (`/api/v1/users/**`)
```javascript
// Base URL
const USER_BASE = `${API_GATEWAY}/api/v1/users`;

// Endpoints
GET    /api/v1/users                           // Get all users
GET    /api/v1/users/{userId}                  // Get user by ID
PUT    /api/v1/users/{userId}                  // Update user
DELETE /api/v1/users/{userId}                  // Delete user
GET    /api/v1/users/{userId}/settings/**      // User settings
GET    /api/v1/users/{userId}/preferences/**   // User preferences
GET    /api/v1/users/{userId}/priority/**      // Priority settings
```

### 4. Profiles (`/api/v1/profiles/**`)
```javascript
// Base URL
const PROFILE_BASE = `${API_GATEWAY}/api/v1/profiles`;

// Endpoints
GET    /api/v1/profiles/{username}             // Get profile
PUT    /api/v1/profiles/{username}             // Update profile
GET    /api/v1/profiles/{username}/posts       // Get user posts
```

### 5. Accounts (`/api/v1/accounts/**`)
```javascript
// Base URL
const ACCOUNT_BASE = `${API_GATEWAY}/api/v1/accounts`;

// Endpoints
POST   /api/v1/accounts                        // Create account
GET    /api/v1/accounts/{accountId}            // Get account
PUT    /api/v1/accounts/{accountId}            // Update account
DELETE /api/v1/accounts/{accountId}            // Delete account
```

### 6. Media Service (`/api/v1/media/**`)
```javascript
// Base URL
const MEDIA_BASE = `${API_GATEWAY}/api/v1/media`;

// Endpoints
POST   /api/v1/media/upload                    // Upload media
POST   /api/v1/media/reels                     // Upload reel
GET    /api/v1/media/reels/{reelId}            // Get reel
GET    /api/v1/media/images/{imageId}          // Get image
DELETE /api/v1/media/{mediaId}                 // Delete media
```

### 7. Feed Service (`/api/v1/feed/**`)
```javascript
// Base URL
const FEED_BASE = `${API_GATEWAY}/api/v1/feed`;

// Endpoints
GET    /api/v1/feed                            // Get personalized feed
GET    /api/v1/feed/reels                      // Get reels feed
POST   /api/v1/feed/posts                      // Create post
GET    /api/v1/feed/posts/{postId}             // Get post
PUT    /api/v1/feed/posts/{postId}             // Update post
DELETE /api/v1/feed/posts/{postId}             // Delete post
POST   /api/v1/feed/posts/{postId}/like        // Like post
POST   /api/v1/feed/posts/{postId}/share       // Share post
```

### 8. Messaging Service (`/api/v1/conversations/**`)
```javascript
// Base URL
const MESSAGING_BASE = `${API_GATEWAY}/api/v1/conversations`;

// Endpoints
GET    /api/v1/conversations                   // Get all conversations
POST   /api/v1/conversations                   // Create conversation
GET    /api/v1/conversations/{conversationId}  // Get conversation
POST   /api/v1/conversations/{conversationId}/messages  // Send message
GET    /api/v1/conversations/{conversationId}/messages  // Get messages
```

---

## 🚀 Frontend Configuration Examples

### React / Next.js Example

```javascript
// config/api.js
const API_CONFIG = {
  // Base URL - Change this for different environments
  baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080',
  
  // API version
  apiVersion: 'v1',
  
  // Timeout
  timeout: 30000,
};

// Construct full URL
const getApiUrl = (path) => {
  return `${API_CONFIG.baseURL}/api/${API_CONFIG.apiVersion}${path}`;
};

// Export endpoints
export const API_ENDPOINTS = {
  // Auth
  LOGIN: getApiUrl('/auth/login'),
  REGISTER: getApiUrl('/auth/register'),
  LOGOUT: getApiUrl('/auth/logout'),
  
  // Users
  USERS: getApiUrl('/users'),
  USER_BY_ID: (id) => getApiUrl(`/users/${id}`),
  
  // Media
  UPLOAD_MEDIA: getApiUrl('/media/upload'),
  UPLOAD_REEL: getApiUrl('/media/reels'),
  
  // Feed
  FEED: getApiUrl('/feed'),
  REELS_FEED: getApiUrl('/feed/reels'),
  CREATE_POST: getApiUrl('/feed/posts'),
  
  // Messaging
  CONVERSATIONS: getApiUrl('/conversations'),
};

export default API_CONFIG;
```

### Vue.js Example

```javascript
// src/config/api.js
export const apiConfig = {
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080',
  apiVersion: 'v1',
};

export const endpoints = {
  auth: {
    login: '/api/v1/auth/login',
    register: '/api/v1/auth/register',
    logout: '/api/v1/auth/logout',
  },
  users: {
    list: '/api/v1/users',
    byId: (id) => `/api/v1/users/${id}`,
  },
  media: {
    upload: '/api/v1/media/upload',
    reels: '/api/v1/media/reels',
  },
  feed: {
    list: '/api/v1/feed',
    reels: '/api/v1/feed/reels',
    posts: '/api/v1/feed/posts',
  },
  messaging: {
    conversations: '/api/v1/conversations',
  },
};
```

### Angular Example

```typescript
// src/app/config/api.config.ts
import { environment } from '../environments/environment';

export const API_CONFIG = {
  baseURL: environment.apiUrl || 'http://localhost:8080',
  apiVersion: 'v1',
  endpoints: {
    auth: {
      login: '/api/v1/auth/login',
      register: '/api/v1/auth/register',
      logout: '/api/v1/auth/logout',
    },
    users: {
      list: '/api/v1/users',
      byId: (id: string) => `/api/v1/users/${id}`,
    },
    media: {
      upload: '/api/v1/media/upload',
      reels: '/api/v1/media/reels',
    },
    feed: {
      list: '/api/v1/feed',
      reels: '/api/v1/feed/reels',
      posts: '/api/v1/feed/posts',
    },
    messaging: {
      conversations: '/api/v1/conversations',
    },
  },
};
```

---

## 🔐 Authentication Setup

### Using JWT Tokens

```javascript
// api/client.js
import axios from 'axios';
import { API_CONFIG } from './config/api';

// Create axios instance
const apiClient = axios.create({
  baseURL: API_CONFIG.baseURL,
  timeout: API_CONFIG.timeout,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor - Add JWT token
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('jwt_token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor - Handle token refresh
apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;
    
    // If 401 and not already retried
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;
      
      try {
        // Refresh token
        const refreshToken = localStorage.getItem('refresh_token');
        const response = await axios.post(
          `${API_CONFIG.baseURL}/api/v1/auth/refresh-token`,
          { refreshToken }
        );
        
        const { token } = response.data;
        localStorage.setItem('jwt_token', token);
        
        // Retry original request
        originalRequest.headers.Authorization = `Bearer ${token}`;
        return apiClient(originalRequest);
      } catch (refreshError) {
        // Refresh failed - redirect to login
        localStorage.removeItem('jwt_token');
        localStorage.removeItem('refresh_token');
        window.location.href = '/login';
        return Promise.reject(refreshError);
      }
    }
    
    return Promise.reject(error);
  }
);

export default apiClient;
```

---

## 🌍 Environment Configuration

### Development Environment
```bash
# .env.development
REACT_APP_API_URL=http://localhost:8080
NEXT_PUBLIC_API_URL=http://localhost:8080
VITE_API_URL=http://localhost:8080
```

### Production Environment
```bash
# .env.production
REACT_APP_API_URL=https://api.yourdomain.com
NEXT_PUBLIC_API_URL=https://api.yourdomain.com
VITE_API_URL=https://api.yourdomain.com
```

### Staging Environment
```bash
# .env.staging
REACT_APP_API_URL=https://staging-api.yourdomain.com
NEXT_PUBLIC_API_URL=https://staging-api.yourdomain.com
VITE_API_URL=https://staging-api.yourdomain.com
```

---

## 🔍 Troubleshooting

### Common Issues

#### 1. **CORS Errors**
```
Access to fetch at 'http://localhost:8080/api/v1/auth/login' from origin 
'http://localhost:3000' has been blocked by CORS policy
```

**Solution:** The API Gateway should already have CORS configured. If you see this error, check that your frontend is making requests to `http://localhost:8080` (API Gateway), not individual services.

#### 2. **404 Not Found**
```
GET http://localhost:8080/auth/login 404 (Not Found)
```

**Solution:** Ensure you're using the correct API path with `/api/v1` prefix:
- ❌ Wrong: `/auth/login`
- ✅ Correct: `/api/v1/auth/login`

#### 3. **401 Unauthorized**
```
POST http://localhost:8080/api/v1/users 401 (Unauthorized)
```

**Solution:** Ensure you're sending the JWT token in the Authorization header:
```javascript
headers: {
  'Authorization': `Bearer ${token}`
}
```

#### 4. **Connection Refused**
```
Failed to fetch: net::ERR_CONNECTION_REFUSED
```

**Solution:** Ensure the API Gateway is running:
```bash
# Check if API Gateway is running
curl http://localhost:8080/actuator/health

# If not running, start the services
cd /home/srikanth-r/Desktop/social-media-backend
./deploy-compose2.sh
```

---

## ✅ Quick Verification

### Test API Gateway Connection

```bash
# 1. Check API Gateway health
curl http://localhost:8080/actuator/health

# 2. Test login endpoint (replace with actual credentials)
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "demotest",
    "password": "Demo@test1"
  }'

# 3. Test with JWT token (replace TOKEN with actual token)
curl http://localhost:8080/api/v1/users \
  -H "Authorization: Bearer TOKEN"
```

---

## 📝 Summary

### ✅ What Frontend Needs to Know

1. **Single Entry Point:** Frontend only talks to API Gateway at `http://localhost:8080`
2. **API Version:** All endpoints use `/api/v1` prefix
3. **Authentication:** Include JWT token in `Authorization: Bearer <token>` header
4. **No Direct Access:** Never access microservices directly (ports 8081-8087)

### ❌ What Changed in Backend (Not Frontend)

The Kubernetes DNS migration **only affects internal microservice communication**:
- ✅ `user-service.social-media.svc.cluster.local` (internal)
- ✅ `media-service.social-media.svc.cluster.local` (internal)
- ❌ Frontend **does not** need to know about these DNS names

### 🎯 Action Items

1. **Update your frontend configuration** to use `http://localhost:8080` (API Gateway)
2. **Ensure all API paths** use `/api/v1` prefix
3. **Add JWT token** to Authorization header for authenticated requests
4. **Test the endpoints** using the examples above

---

## 📚 Related Documentation

- [API Gateway Configuration](api-gateway/src/main/resources/application.yml)
- [Postman Collection](postman/Social%20Media%20-%20Complete%20API%20Gateway.postman_collection.json)
- [Login Test Script](test-login-via-gateway.sh)
- [Kubernetes DNS Migration](KUBERNETES_DNS_MIGRATION.md) - Internal microservice changes

---

**Last Updated:** December 23, 2025  
**API Gateway Port:** 8080  
**API Version:** v1

