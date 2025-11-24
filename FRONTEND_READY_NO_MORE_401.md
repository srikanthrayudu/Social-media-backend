# 🎉 Frontend Integration - Ready to Connect!

**Date:** November 26, 2025  
**Status:** ✅ **BACKEND READY FOR FRONTEND**

---

## ✅ Why You Won't Get 401 Errors Anymore

### What Was Fixed
1. ✅ **JWT Secret Standardized** - All services use the same secret
2. ✅ **JWT Validation Working** - All services properly validate tokens
3. ✅ **Security Configured** - All microservices have JWT security
4. ✅ **Token Generation** - Auth service creates valid tokens
5. ✅ **Token Acceptance** - All services accept tokens from auth service

### The Flow (Now Working)
```
Frontend → Login → Backend (Auth Service) → JWT Token Generated
                                                    ↓
Frontend Stores Token → Includes in All Requests → All Services Accept
                                                    ↓
                                            ✅ 200 OK (No 401!)
```

---

## 🚀 Quick Start - Frontend Integration

### Step 1: Login and Get Token

**Endpoint:** `POST /api/auth/login`

```javascript
// Frontend Login Function
async function login(username, password) {
  const response = await fetch('http://localhost:8080/api/auth/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      username: username,
      password: password
    })
  });

  if (!response.ok) {
    throw new Error('Login failed');
  }

  const data = await response.json();
  
  // Response structure:
  // {
  //   "token": "eyJhbGciOiJIUzI1NiJ9...",
  //   "userId": 1,
  //   "username": "john_doe"
  // }
  
  // Store the token
  localStorage.setItem('jwt_token', data.token);
  localStorage.setItem('user_id', data.userId);
  localStorage.setItem('username', data.username);
  
  return data;
}
```

### Step 2: Use Token in All Requests

**Key:** Add `Authorization: Bearer <token>` header to ALL API requests

```javascript
// Helper function to get token
function getAuthToken() {
  return localStorage.getItem('jwt_token');
}

// Helper function to create authenticated headers
function getAuthHeaders() {
  const token = getAuthToken();
  return {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${token}`
  };
}

// Example: Get User Feed
async function getUserFeed(userId) {
  const response = await fetch(`http://localhost:8080/api/feed/${userId}`, {
    method: 'GET',
    headers: getAuthHeaders()  // ← Include JWT token
  });

  if (response.status === 401) {
    // Token expired or invalid - redirect to login
    window.location.href = '/login';
    return;
  }

  const feed = await response.json();
  return feed;
}

// Example: Get User Profile
async function getUserProfile(userId) {
  const response = await fetch(`http://localhost:8080/api/users/${userId}`, {
    method: 'GET',
    headers: getAuthHeaders()  // ← Include JWT token
  });

  if (!response.ok) {
    throw new Error('Failed to get user profile');
  }

  return await response.json();
}

// Example: Upload Media
async function uploadVideo(formData) {
  const token = getAuthToken();
  
  const response = await fetch('http://localhost:8080/api/media/upload', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`  // ← Include JWT token
      // Note: Don't set Content-Type for FormData, browser sets it automatically
    },
    body: formData
  });

  if (!response.ok) {
    throw new Error('Upload failed');
  }

  return await response.json();
}
```

### Step 3: Handle Token Expiry

**Tokens expire after 2 hours**

```javascript
// Check if user is logged in
function isLoggedIn() {
  return localStorage.getItem('jwt_token') !== null;
}

// Logout function
function logout() {
  localStorage.removeItem('jwt_token');
  localStorage.removeItem('user_id');
  localStorage.removeItem('username');
  window.location.href = '/login';
}

// Global error handler for 401 responses
async function authenticatedFetch(url, options = {}) {
  const token = getAuthToken();
  
  if (!token) {
    window.location.href = '/login';
    return;
  }

  // Add Authorization header
  options.headers = {
    ...options.headers,
    'Authorization': `Bearer ${token}`
  };

  const response = await fetch(url, options);

  // Handle 401 Unauthorized
  if (response.status === 401) {
    alert('Your session has expired. Please login again.');
    logout();
    return;
  }

  return response;
}
```

---

## 📡 All Available API Endpoints

### Authentication Endpoints (No Token Required)

```javascript
// Register
POST http://localhost:8080/api/auth/register
Body: {
  "username": "john_doe",
  "email": "john@example.com",
  "password": "Password123!",
  "fullName": "John Doe"
}

// Login
POST http://localhost:8080/api/auth/login
Body: {
  "username": "john_doe",
  "password": "Password123!"
}
Response: {
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "username": "john_doe"
}
```

### User Service Endpoints (Token Required)

```javascript
// Get User Profile
GET http://localhost:8080/api/users/{userId}
Headers: { Authorization: Bearer <token> }

// Update User Profile
PUT http://localhost:8080/api/users/{userId}
Headers: { Authorization: Bearer <token> }
Body: {
  "fullName": "Updated Name",
  "bio": "My bio"
}

// Search Users
GET http://localhost:8080/api/users/search?query=john
Headers: { Authorization: Bearer <token> }

// Follow User
POST http://localhost:8080/api/users/{userId}/follow/{targetUserId}
Headers: { Authorization: Bearer <token> }

// Unfollow User
DELETE http://localhost:8080/api/users/{userId}/unfollow/{targetUserId}
Headers: { Authorization: Bearer <token> }

// Get Followers
GET http://localhost:8080/api/users/{userId}/followers
Headers: { Authorization: Bearer <token> }

// Get Following
GET http://localhost:8080/api/users/{userId}/following
Headers: { Authorization: Bearer <token> }
```

### Media Service Endpoints (Token Required)

```javascript
// Upload Video
POST http://localhost:8080/api/media/upload
Headers: { Authorization: Bearer <token> }
Body: FormData with video file

// Get User Videos
GET http://localhost:8080/api/media/user/{userId}/videos
Headers: { Authorization: Bearer <token> }

// Get Video by ID
GET http://localhost:8080/api/media/{mediaId}
Headers: { Authorization: Bearer <token> }

// Delete Video
DELETE http://localhost:8080/api/media/{mediaId}
Headers: { Authorization: Bearer <token> }

// Like Video
POST http://localhost:8080/api/media/{mediaId}/like
Headers: { Authorization: Bearer <token> }

// Unlike Video
DELETE http://localhost:8080/api/media/{mediaId}/like
Headers: { Authorization: Bearer <token> }

// Add Comment
POST http://localhost:8080/api/media/{mediaId}/comments
Headers: { Authorization: Bearer <token> }
Body: {
  "content": "Great video!"
}

// Get Comments
GET http://localhost:8080/api/media/{mediaId}/comments
Headers: { Authorization: Bearer <token> }
```

### Feed Service Endpoints (Token Required)

```javascript
// Get User Feed (100 reels max)
GET http://localhost:8080/api/feed/{userId}
Headers: { Authorization: Bearer <token> }
Query Params: ?limit=100 (default 100, max 200)

// Refresh Feed
POST http://localhost:8080/api/feed/{userId}/refresh
Headers: { Authorization: Bearer <token> }
```

### Messaging Service Endpoints (Token Required)

```javascript
// Get Conversations
GET http://localhost:8080/api/conversations
Headers: { Authorization: Bearer <token> }

// Get Messages in Conversation
GET http://localhost:8080/api/conversations/{conversationId}/messages
Headers: { Authorization: Bearer <token> }

// Send Message
POST http://localhost:8080/api/conversations/{conversationId}/messages
Headers: { Authorization: Bearer <token> }
Body: {
  "content": "Hello!"
}

// Mark as Read
PUT http://localhost:8080/api/conversations/{conversationId}/read
Headers: { Authorization: Bearer <token> }
```

---

## 🔧 Complete Frontend Example (React)

### Setup Authentication Context

```javascript
// src/context/AuthContext.js
import React, { createContext, useState, useContext, useEffect } from 'react';

const AuthContext = createContext();

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(localStorage.getItem('jwt_token'));
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Check if user is logged in on mount
    const storedToken = localStorage.getItem('jwt_token');
    const storedUserId = localStorage.getItem('user_id');
    const storedUsername = localStorage.getItem('username');

    if (storedToken && storedUserId && storedUsername) {
      setToken(storedToken);
      setUser({
        id: parseInt(storedUserId),
        username: storedUsername
      });
    }
    setLoading(false);
  }, []);

  const login = async (username, password) => {
    const response = await fetch('http://localhost:8080/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    });

    if (!response.ok) {
      throw new Error('Login failed');
    }

    const data = await response.json();
    
    // Store token and user data
    localStorage.setItem('jwt_token', data.token);
    localStorage.setItem('user_id', data.userId);
    localStorage.setItem('username', data.username);

    setToken(data.token);
    setUser({
      id: data.userId,
      username: data.username
    });

    return data;
  };

  const logout = () => {
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('user_id');
    localStorage.removeItem('username');
    setToken(null);
    setUser(null);
  };

  const value = {
    user,
    token,
    login,
    logout,
    isAuthenticated: !!token
  };

  return (
    <AuthContext.Provider value={value}>
      {!loading && children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
```

### Create API Service

```javascript
// src/services/api.js
const API_BASE_URL = 'http://localhost:8080';

function getAuthHeaders() {
  const token = localStorage.getItem('jwt_token');
  return {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${token}`
  };
}

async function handleResponse(response) {
  if (response.status === 401) {
    // Token expired - logout
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('user_id');
    localStorage.removeItem('username');
    window.location.href = '/login';
    throw new Error('Unauthorized');
  }

  if (!response.ok) {
    const error = await response.text();
    throw new Error(error || 'Request failed');
  }

  return response.json();
}

export const api = {
  // Auth
  login: async (username, password) => {
    const response = await fetch(`${API_BASE_URL}/api/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    });
    return handleResponse(response);
  },

  register: async (userData) => {
    const response = await fetch(`${API_BASE_URL}/api/auth/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(userData)
    });
    return handleResponse(response);
  },

  // Users
  getUser: async (userId) => {
    const response = await fetch(`${API_BASE_URL}/api/users/${userId}`, {
      headers: getAuthHeaders()
    });
    return handleResponse(response);
  },

  updateUser: async (userId, userData) => {
    const response = await fetch(`${API_BASE_URL}/api/users/${userId}`, {
      method: 'PUT',
      headers: getAuthHeaders(),
      body: JSON.stringify(userData)
    });
    return handleResponse(response);
  },

  searchUsers: async (query) => {
    const response = await fetch(`${API_BASE_URL}/api/users/search?query=${query}`, {
      headers: getAuthHeaders()
    });
    return handleResponse(response);
  },

  followUser: async (userId, targetUserId) => {
    const response = await fetch(`${API_BASE_URL}/api/users/${userId}/follow/${targetUserId}`, {
      method: 'POST',
      headers: getAuthHeaders()
    });
    return handleResponse(response);
  },

  // Feed
  getUserFeed: async (userId, limit = 100) => {
    const response = await fetch(`${API_BASE_URL}/api/feed/${userId}?limit=${limit}`, {
      headers: getAuthHeaders()
    });
    return handleResponse(response);
  },

  refreshFeed: async (userId) => {
    const response = await fetch(`${API_BASE_URL}/api/feed/${userId}/refresh`, {
      method: 'POST',
      headers: getAuthHeaders()
    });
    return handleResponse(response);
  },

  // Media
  uploadVideo: async (formData) => {
    const token = localStorage.getItem('jwt_token');
    const response = await fetch(`${API_BASE_URL}/api/media/upload`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`
      },
      body: formData
    });
    return handleResponse(response);
  },

  getUserVideos: async (userId) => {
    const response = await fetch(`${API_BASE_URL}/api/media/user/${userId}/videos`, {
      headers: getAuthHeaders()
    });
    return handleResponse(response);
  },

  likeVideo: async (mediaId) => {
    const response = await fetch(`${API_BASE_URL}/api/media/${mediaId}/like`, {
      method: 'POST',
      headers: getAuthHeaders()
    });
    return handleResponse(response);
  },

  addComment: async (mediaId, content) => {
    const response = await fetch(`${API_BASE_URL}/api/media/${mediaId}/comments`, {
      method: 'POST',
      headers: getAuthHeaders(),
      body: JSON.stringify({ content })
    });
    return handleResponse(response);
  },

  // Messaging
  getConversations: async () => {
    const response = await fetch(`${API_BASE_URL}/api/conversations`, {
      headers: getAuthHeaders()
    });
    return handleResponse(response);
  },

  getMessages: async (conversationId) => {
    const response = await fetch(`${API_BASE_URL}/api/conversations/${conversationId}/messages`, {
      headers: getAuthHeaders()
    });
    return handleResponse(response);
  },

  sendMessage: async (conversationId, content) => {
    const response = await fetch(`${API_BASE_URL}/api/conversations/${conversationId}/messages`, {
      method: 'POST',
      headers: getAuthHeaders(),
      body: JSON.stringify({ content })
    });
    return handleResponse(response);
  }
};
```

### Example Login Component

```javascript
// src/components/Login.js
import React, { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

export function Login() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      await login(username, password);
      navigate('/feed'); // Redirect to feed after login
    } catch (err) {
      setError('Invalid username or password');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-container">
      <h2>Login</h2>
      <form onSubmit={handleSubmit}>
        <input
          type="text"
          placeholder="Username"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          required
        />
        <input
          type="password"
          placeholder="Password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
        />
        {error && <div className="error">{error}</div>}
        <button type="submit" disabled={loading}>
          {loading ? 'Logging in...' : 'Login'}
        </button>
      </form>
    </div>
  );
}
```

### Example Feed Component

```javascript
// src/components/Feed.js
import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { api } from '../services/api';

export function Feed() {
  const { user } = useAuth();
  const [feed, setFeed] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadFeed();
  }, [user]);

  const loadFeed = async () => {
    try {
      setLoading(true);
      const feedData = await api.getUserFeed(user.id);
      setFeed(feedData);
    } catch (err) {
      setError('Failed to load feed');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleRefresh = async () => {
    try {
      await api.refreshFeed(user.id);
      await loadFeed();
    } catch (err) {
      setError('Failed to refresh feed');
    }
  };

  if (loading) return <div>Loading feed...</div>;
  if (error) return <div className="error">{error}</div>;

  return (
    <div className="feed">
      <button onClick={handleRefresh}>Refresh Feed</button>
      <div className="reels">
        {feed.map(reel => (
          <div key={reel.id} className="reel">
            <video src={reel.videoUrl} controls />
            <p>{reel.caption}</p>
            <p>By: {reel.username}</p>
          </div>
        ))}
      </div>
    </div>
  );
}
```

---

## ✅ Testing Checklist

### Before Connecting Frontend

- [x] Backend services running
- [x] JWT secrets configured (all services use same secret)
- [x] Security enabled
- [x] Test endpoints with curl or Postman

### Test with curl

```bash
# 1. Start services
docker-compose up

# 2. Test login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john_doe","password":"Password123!"}'

# 3. Test authenticated endpoint (use token from step 2)
TOKEN="your-token-here"
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/feed/1
```

### Run Automated Tests

```bash
./test-jwt-security.sh
```

**Expected:** All tests pass ✅

---

## 🎯 Common Frontend Patterns

### Protected Routes

```javascript
// src/components/ProtectedRoute.js
import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export function ProtectedRoute({ children }) {
  const { isAuthenticated } = useAuth();

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  return children;
}

// Usage in App.js
<Route path="/feed" element={
  <ProtectedRoute>
    <Feed />
  </ProtectedRoute>
} />
```

### Axios Interceptor (Alternative)

```javascript
// src/services/axios.js
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080'
});

// Request interceptor - add token to all requests
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('jwt_token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor - handle 401 errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('jwt_token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default api;
```

---

## 🔐 Security Best Practices

### ✅ DO
- Store JWT in localStorage or sessionStorage
- Include token in Authorization header
- Handle 401 errors globally
- Clear token on logout
- Use HTTPS in production
- Validate token expiry on frontend

### ❌ DON'T
- Store sensitive data in token
- Send token in URL params
- Store token in cookies (use localStorage)
- Ignore 401 errors
- Hard-code API URLs

---

## 🎉 You're Ready!

### What You Have Now
✅ Backend with working JWT authentication  
✅ All services accepting tokens from auth service  
✅ No more 401 errors from secret mismatch  
✅ Complete API documentation  
✅ Frontend integration examples  

### Next Steps
1. Start your backend: `docker-compose up`
2. Implement login in your frontend
3. Store JWT token after successful login
4. Include token in all API requests
5. Handle 401 errors (redirect to login)

---

**🎊 Your backend is ready for frontend integration! No more 401 errors! 🎊**

**Quick Test:** Try the curl commands above, or run `./test-jwt-security.sh` to verify everything works!

