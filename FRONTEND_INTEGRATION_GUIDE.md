# Frontend Integration Guide - Social Media Backend API v1

**Last Updated**: December 18, 2025  
**API Version**: v1  
**Backend URL**: `http://localhost:8080`  
**Frontend Tech**: React + Vite

---

## 📋 Table of Contents

1. [Quick Start](#quick-start)
2. [API Base URLs](#api-base-urls)
3. [Authentication](#authentication)
4. [API Endpoints](#api-endpoints)
5. [Code Examples](#code-examples)
6. [Error Handling](#error-handling)
7. [Rate Limits](#rate-limits)
8. [WebSocket Integration](#websocket-integration)
9. [Environment Setup](#environment-setup)
10. [TypeScript Types](#typescript-types)

---

## 🚀 Quick Start

### Step 1: Install Dependencies

```bash
# In your React frontend project
npm install axios
# or
yarn add axios
```

### Step 2: Create API Configuration

Create a file: `src/config/api.js` or `src/config/api.ts`

```javascript
// src/config/api.js
export const API_CONFIG = {
  BASE_URL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  API_VERSION: 'v1',
  TIMEOUT: 30000, // 30 seconds
  
  // Endpoints
  ENDPOINTS: {
    // Auth (no version)
    AUTH: '/api/auth',
    WEBAUTHN: '/api/webauthn',
    
    // API v1 endpoints
    USERS: '/api/v1/users',
    PROFILES: '/api/v1/profiles',
    ACCOUNTS: '/api/v1/accounts',
    SETTINGS: '/api/v1/users',
    PREFERENCES: '/api/v1/users',
    MEDIA: '/api/v1/media',
    FEED: '/api/v1/feed',
    CONVERSATIONS: '/api/v1/conversations',
    MESSAGES: '/api/v1/messages',
    
    // WebSocket
    WEBSOCKET: '/ws'
  }
};
```

### Step 3: Create Axios Instance

```javascript
// src/services/axios.js
import axios from 'axios';
import { API_CONFIG } from '../config/api';

const axiosInstance = axios.create({
  baseURL: API_CONFIG.BASE_URL,
  timeout: API_CONFIG.TIMEOUT,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor - Add auth token
axiosInstance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('authToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor - Handle errors
axiosInstance.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Token expired or invalid
      localStorage.removeItem('authToken');
      window.location.href = '/login';
    }
    if (error.response?.status === 429) {
      // Rate limit exceeded
      console.error('Rate limit exceeded. Please slow down.');
    }
    return Promise.reject(error);
  }
);

export default axiosInstance;
```

---

## 🌐 API Base URLs

### Development
```
Backend:   http://localhost:8080
Frontend:  http://localhost:5173 (Vite default)
```

### Production
```
Backend:   https://api.yourdomain.com
Frontend:  https://yourdomain.com
```

### Environment Variables

Create `.env` file in your React project root:

```bash
# .env
VITE_API_BASE_URL=http://localhost:8080
VITE_WS_URL=ws://localhost:8080
VITE_API_VERSION=v1
```

Create `.env.production`:

```bash
# .env.production
VITE_API_BASE_URL=https://api.yourdomain.com
VITE_WS_URL=wss://api.yourdomain.com
VITE_API_VERSION=v1
```

---

## 🔐 Authentication

### 1. Register User

**Endpoint**: `POST /api/auth/register`  
**No authentication required**

```javascript
// src/services/authService.js
import axios from './axios';
import { API_CONFIG } from '../config/api';

export const authService = {
  register: async (userData) => {
    const response = await axios.post(`${API_CONFIG.ENDPOINTS.AUTH}/register`, {
      username: userData.username,
      email: userData.email,
      password: userData.password,
      fullName: userData.fullName
    });
    return response.data;
  }
};
```

**Request Body**:
```json
{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "SecurePass123!",
  "fullName": "John Doe"
}
```

**Response**:
```json
{
  "userId": 1,
  "username": "johndoe",
  "email": "john@example.com",
  "message": "Registration successful"
}
```

### 2. Login User

**Endpoint**: `POST /api/auth/login`  
**No authentication required**

```javascript
export const authService = {
  // ...register method above
  
  login: async (credentials) => {
    const response = await axios.post(`${API_CONFIG.ENDPOINTS.AUTH}/login`, {
      username: credentials.username,
      password: credentials.password
    });
    
    // Store token
    if (response.data.token) {
      localStorage.setItem('authToken', response.data.token);
      localStorage.setItem('userId', response.data.userId);
    }
    
    return response.data;
  }
};
```

**Request Body**:
```json
{
  "username": "johndoe",
  "password": "SecurePass123!"
}
```

**Response**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1,
  "username": "johndoe",
  "expiresIn": 3600
}
```

### 3. Logout

**Endpoint**: `POST /api/auth/logout`  
**Requires authentication**

```javascript
export const authService = {
  // ...other methods
  
  logout: async () => {
    try {
      await axios.post(`${API_CONFIG.ENDPOINTS.AUTH}/logout`);
    } finally {
      localStorage.removeItem('authToken');
      localStorage.removeItem('userId');
      window.location.href = '/login';
    }
  }
};
```

### 4. Refresh Token

**Endpoint**: `POST /api/auth/refresh`  
**Requires authentication**

```javascript
export const authService = {
  // ...other methods
  
  refreshToken: async () => {
    const response = await axios.post(`${API_CONFIG.ENDPOINTS.AUTH}/refresh`);
    if (response.data.token) {
      localStorage.setItem('authToken', response.data.token);
    }
    return response.data;
  }
};
```

---

## 📡 API Endpoints

### User Service (`/api/v1/users`)

#### Get All Users
```javascript
GET /api/v1/users
Headers: Authorization: Bearer {token}
```

```javascript
// src/services/userService.js
import axios from './axios';
import { API_CONFIG } from '../config/api';

export const userService = {
  getAllUsers: async () => {
    const response = await axios.get(API_CONFIG.ENDPOINTS.USERS);
    return response.data;
  }
};
```

#### Get User by ID
```javascript
GET /api/v1/users/{id}
Headers: Authorization: Bearer {token}
```

```javascript
export const userService = {
  getUserById: async (userId) => {
    const response = await axios.get(`${API_CONFIG.ENDPOINTS.USERS}/${userId}`);
    return response.data;
  }
};
```

#### Update User
```javascript
PUT /api/v1/users/{id}
Headers: Authorization: Bearer {token}
Content-Type: application/json
```

```javascript
export const userService = {
  updateUser: async (userId, userData) => {
    const response = await axios.put(
      `${API_CONFIG.ENDPOINTS.USERS}/${userId}`,
      userData
    );
    return response.data;
  }
};
```

**Request Body**:
```json
{
  "fullName": "John Doe Updated",
  "email": "newemail@example.com",
  "bio": "Updated bio"
}
```

#### Delete User
```javascript
DELETE /api/v1/users/{id}
Headers: Authorization: Bearer {token}
```

```javascript
export const userService = {
  deleteUser: async (userId) => {
    const response = await axios.delete(`${API_CONFIG.ENDPOINTS.USERS}/${userId}`);
    return response.data;
  }
};
```

---

### Profile Service (`/api/v1/profiles`)

#### Get User Profile
```javascript
GET /api/v1/profiles/{userId}
Headers: Authorization: Bearer {token}
```

```javascript
// src/services/profileService.js
import axios from './axios';
import { API_CONFIG } from '../config/api';

export const profileService = {
  getProfile: async (userId) => {
    const response = await axios.get(`${API_CONFIG.ENDPOINTS.PROFILES}/${userId}`);
    return response.data;
  }
};
```

**Response**:
```json
{
  "userId": 1,
  "username": "johndoe",
  "fullName": "John Doe",
  "bio": "Software developer and photographer",
  "avatarUrl": "http://localhost:9000/media-files/avatars/user1.jpg",
  "followersCount": 150,
  "followingCount": 200,
  "postsCount": 45,
  "createdAt": "2025-01-15T10:30:00Z"
}
```

#### Update Profile
```javascript
PUT /api/v1/profiles/{userId}
Headers: Authorization: Bearer {token}
Content-Type: application/json
```

```javascript
export const profileService = {
  updateProfile: async (userId, profileData) => {
    const response = await axios.put(
      `${API_CONFIG.ENDPOINTS.PROFILES}/${userId}`,
      profileData
    );
    return response.data;
  }
};
```

**Request Body**:
```json
{
  "fullName": "John Doe",
  "bio": "Updated bio text",
  "avatarUrl": "new-avatar-url"
}
```

---

### Account Service (`/api/v1/accounts`)

#### Get Account Details
```javascript
GET /api/v1/accounts/{userId}
Headers: Authorization: Bearer {token}
```

```javascript
// src/services/accountService.js
import axios from './axios';
import { API_CONFIG } from '../config/api';

export const accountService = {
  getAccount: async (userId) => {
    const response = await axios.get(`${API_CONFIG.ENDPOINTS.ACCOUNTS}/${userId}`);
    return response.data;
  }
};
```

#### Update Account
```javascript
PUT /api/v1/accounts/{userId}
Headers: Authorization: Bearer {token}
```

```javascript
export const accountService = {
  updateAccount: async (userId, accountData) => {
    const response = await axios.put(
      `${API_CONFIG.ENDPOINTS.ACCOUNTS}/${userId}`,
      accountData
    );
    return response.data;
  }
};
```

---

### Settings Service (`/api/v1/users/{userId}/settings`)

#### Get User Settings
```javascript
GET /api/v1/users/{userId}/settings
Headers: Authorization: Bearer {token}
```

```javascript
// src/services/settingsService.js
import axios from './axios';
import { API_CONFIG } from '../config/api';

export const settingsService = {
  getSettings: async (userId) => {
    const response = await axios.get(
      `${API_CONFIG.ENDPOINTS.SETTINGS}/${userId}/settings`
    );
    return response.data;
  }
};
```

**Response**:
```json
{
  "userId": 1,
  "privacy": {
    "profileVisibility": "public",
    "showEmail": false,
    "allowMessages": true
  },
  "notifications": {
    "email": true,
    "push": true,
    "likes": true,
    "comments": true,
    "followers": true
  },
  "theme": "dark"
}
```

#### Update Settings
```javascript
PUT /api/v1/users/{userId}/settings/privacy
PUT /api/v1/users/{userId}/settings/notifications
PUT /api/v1/users/{userId}/settings/theme
Headers: Authorization: Bearer {token}
```

```javascript
export const settingsService = {
  updatePrivacySettings: async (userId, privacyData) => {
    const response = await axios.put(
      `${API_CONFIG.ENDPOINTS.SETTINGS}/${userId}/settings/privacy`,
      privacyData
    );
    return response.data;
  },
  
  updateNotificationSettings: async (userId, notificationData) => {
    const response = await axios.put(
      `${API_CONFIG.ENDPOINTS.SETTINGS}/${userId}/settings/notifications`,
      notificationData
    );
    return response.data;
  },
  
  updateThemeSettings: async (userId, themeData) => {
    const response = await axios.put(
      `${API_CONFIG.ENDPOINTS.SETTINGS}/${userId}/settings/theme`,
      themeData
    );
    return response.data;
  }
};
```

---

### Media Service (`/api/v1/media`)

#### Upload Reel (Video)
```javascript
POST /api/v1/media/reels/upload
Headers: 
  Authorization: Bearer {token}
  Content-Type: multipart/form-data
```

```javascript
// src/services/mediaService.js
import axios from './axios';
import { API_CONFIG } from '../config/api';

export const mediaService = {
  uploadReel: async (file, metadata) => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('title', metadata.title);
    formData.append('description', metadata.description);
    formData.append('category', metadata.category);
    
    const response = await axios.post(
      `${API_CONFIG.ENDPOINTS.MEDIA}/reels/upload`,
      formData,
      {
        headers: {
          'Content-Type': 'multipart/form-data'
        },
        timeout: 300000, // 5 minutes for large uploads
        onUploadProgress: (progressEvent) => {
          const percentCompleted = Math.round(
            (progressEvent.loaded * 100) / progressEvent.total
          );
          console.log(`Upload progress: ${percentCompleted}%`);
        }
      }
    );
    return response.data;
  }
};
```

**Response**:
```json
{
  "reelId": "abc123",
  "title": "My First Reel",
  "videoUrl": "http://localhost:9000/media-files/reels/reel123.mp4",
  "thumbnailUrl": "http://localhost:9000/media-files/thumbnails/reel123.jpg",
  "creatorId": 1,
  "createdAt": "2025-12-18T10:30:00Z",
  "status": "processing"
}
```

#### Get All Reels
```javascript
GET /api/v1/media/reels
Headers: Authorization: Bearer {token}
```

```javascript
export const mediaService = {
  getAllReels: async () => {
    const response = await axios.get(`${API_CONFIG.ENDPOINTS.MEDIA}/reels`);
    return response.data;
  }
};
```

#### Get Reel by ID
```javascript
GET /api/v1/media/reels/{id}
Headers: Authorization: Bearer {token}
```

```javascript
export const mediaService = {
  getReelById: async (reelId) => {
    const response = await axios.get(`${API_CONFIG.ENDPOINTS.MEDIA}/reels/${reelId}`);
    return response.data;
  }
};
```

#### Delete Reel
```javascript
DELETE /api/v1/media/reels/{id}
Headers: Authorization: Bearer {token}
```

```javascript
export const mediaService = {
  deleteReel: async (reelId) => {
    const response = await axios.delete(`${API_CONFIG.ENDPOINTS.MEDIA}/reels/${reelId}`);
    return response.data;
  }
};
```

#### Create Post (Text/Image)
```javascript
POST /api/v1/media/posts
Headers: 
  Authorization: Bearer {token}
  Content-Type: application/json
```

```javascript
export const mediaService = {
  createTextPost: async (postData) => {
    const response = await axios.post(
      `${API_CONFIG.ENDPOINTS.MEDIA}/posts`,
      postData
    );
    return response.data;
  },
  
  createImagePost: async (file, postData) => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('caption', postData.caption);
    formData.append('category', postData.category);
    
    const response = await axios.post(
      `${API_CONFIG.ENDPOINTS.MEDIA}/posts/image`,
      formData,
      {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }
    );
    return response.data;
  }
};
```

---

### Feed Service (`/api/v1/feed`)

#### Get User Feed
```javascript
GET /api/v1/feed?userId={userId}&count={count}
Headers: Authorization: Bearer {token}
```

```javascript
// src/services/feedService.js
import axios from './axios';
import { API_CONFIG } from '../config/api';

export const feedService = {
  getFeed: async (userId, count = 20) => {
    const response = await axios.get(
      `${API_CONFIG.ENDPOINTS.FEED}?userId=${userId}&count=${count}`
    );
    return response.data;
  }
};
```

**Response**:
```json
[
  {
    "reelId": "reel123",
    "title": "Amazing Sunset",
    "videoUrl": "http://localhost:9000/media-files/reels/reel123.mp4",
    "thumbnailUrl": "http://localhost:9000/media-files/thumbnails/reel123.jpg",
    "creator": {
      "userId": 2,
      "username": "janedoe",
      "avatarUrl": "http://localhost:9000/media-files/avatars/user2.jpg"
    },
    "stats": {
      "views": 1250,
      "likes": 340,
      "comments": 25,
      "shares": 12
    },
    "category": "travel",
    "createdAt": "2025-12-17T15:30:00Z"
  }
]
```

#### Get Recommendations
```javascript
GET /api/v1/feed/recommend?userId={userId}&count={count}
Headers: Authorization: Bearer {token}
```

```javascript
export const feedService = {
  getRecommendations: async (userId, count = 20) => {
    const response = await axios.get(
      `${API_CONFIG.ENDPOINTS.FEED}/recommend?userId=${userId}&count=${count}`
    );
    return response.data;
  }
};
```

#### Record Interaction
```javascript
POST /api/v1/feed/interaction
Headers: Authorization: Bearer {token}
Content-Type: application/json
```

```javascript
export const feedService = {
  recordInteraction: async (interactionData) => {
    const response = await axios.post(
      `${API_CONFIG.ENDPOINTS.FEED}/interaction`,
      {
        userId: interactionData.userId,
        reelId: interactionData.reelId,
        interactionType: interactionData.type, // 'view', 'like', 'comment', 'share', 'skip'
        duration: interactionData.duration, // seconds watched
        timestamp: new Date().toISOString()
      }
    );
    return response.data;
  }
};
```

**Request Body**:
```json
{
  "userId": 1,
  "reelId": "reel123",
  "interactionType": "like",
  "duration": 15,
  "timestamp": "2025-12-18T10:30:00Z"
}
```

---

### Messaging Service (`/api/v1/conversations`, `/api/v1/messages`)

#### Get All Conversations
```javascript
GET /api/v1/conversations
Headers: 
  Authorization: Bearer {token}
  X-User-Id: {userId}
```

```javascript
// src/services/messagingService.js
import axios from './axios';
import { API_CONFIG } from '../config/api';

export const messagingService = {
  getConversations: async (userId) => {
    const response = await axios.get(API_CONFIG.ENDPOINTS.CONVERSATIONS, {
      headers: {
        'X-User-Id': userId
      }
    });
    return response.data;
  }
};
```

**Response**:
```json
[
  {
    "conversationId": "conv123",
    "participants": [
      {
        "userId": 1,
        "username": "johndoe",
        "avatarUrl": "http://localhost:9000/media-files/avatars/user1.jpg"
      },
      {
        "userId": 2,
        "username": "janedoe",
        "avatarUrl": "http://localhost:9000/media-files/avatars/user2.jpg"
      }
    ],
    "lastMessage": {
      "content": "Hey, how are you?",
      "timestamp": "2025-12-18T10:25:00Z",
      "senderId": 2
    },
    "unreadCount": 3,
    "createdAt": "2025-12-15T08:00:00Z"
  }
]
```

#### Create Conversation
```javascript
POST /api/v1/conversations
Headers: 
  Authorization: Bearer {token}
  X-User-Id: {userId}
Content-Type: application/json
```

```javascript
export const messagingService = {
  createConversation: async (userId, participantIds, title = null) => {
    const response = await axios.post(
      API_CONFIG.ENDPOINTS.CONVERSATIONS,
      {
        participantIds: participantIds,
        title: title,
        type: participantIds.length > 1 ? 'group' : 'direct'
      },
      {
        headers: {
          'X-User-Id': userId
        }
      }
    );
    return response.data;
  }
};
```

**Request Body**:
```json
{
  "participantIds": [2, 3],
  "title": "Project Discussion",
  "type": "group"
}
```

#### Get Messages
```javascript
GET /api/v1/conversations/{conversationId}/messages?page=0&size=50
Headers: 
  Authorization: Bearer {token}
  X-User-Id: {userId}
```

```javascript
export const messagingService = {
  getMessages: async (userId, conversationId, page = 0, size = 50) => {
    const response = await axios.get(
      `${API_CONFIG.ENDPOINTS.CONVERSATIONS}/${conversationId}/messages?page=${page}&size=${size}`,
      {
        headers: {
          'X-User-Id': userId
        }
      }
    );
    return response.data;
  }
};
```

#### Send Message
```javascript
POST /api/v1/conversations/{conversationId}/messages
Headers: 
  Authorization: Bearer {token}
  X-User-Id: {userId}
Content-Type: application/json
```

```javascript
export const messagingService = {
  sendMessage: async (userId, conversationId, content, type = 'text') => {
    const response = await axios.post(
      `${API_CONFIG.ENDPOINTS.CONVERSATIONS}/${conversationId}/messages`,
      {
        content: content,
        type: type, // 'text', 'image', 'video', 'file'
        metadata: {}
      },
      {
        headers: {
          'X-User-Id': userId
        }
      }
    );
    return response.data;
  }
};
```

**Request Body**:
```json
{
  "content": "Hello! How are you?",
  "type": "text",
  "metadata": {}
}
```

---

## 🔌 WebSocket Integration

### Connect to WebSocket

```javascript
// src/services/websocketService.js
import { API_CONFIG } from '../config/api';

class WebSocketService {
  constructor() {
    this.ws = null;
    this.reconnectAttempts = 0;
    this.maxReconnectAttempts = 5;
    this.reconnectDelay = 3000;
  }

  connect(userId, token) {
    const wsUrl = `${API_CONFIG.BASE_URL.replace('http', 'ws')}${API_CONFIG.ENDPOINTS.WEBSOCKET}/messaging`;
    const wsUrlWithAuth = `${wsUrl}?token=${token}&userId=${userId}`;

    this.ws = new WebSocket(wsUrlWithAuth);

    this.ws.onopen = () => {
      console.log('WebSocket connected');
      this.reconnectAttempts = 0;
    };

    this.ws.onmessage = (event) => {
      const message = JSON.parse(event.data);
      this.handleMessage(message);
    };

    this.ws.onerror = (error) => {
      console.error('WebSocket error:', error);
    };

    this.ws.onclose = () => {
      console.log('WebSocket closed');
      this.attemptReconnect(userId, token);
    };
  }

  handleMessage(message) {
    // Dispatch custom event for components to listen
    const event = new CustomEvent('websocket-message', { detail: message });
    window.dispatchEvent(event);
  }

  sendMessage(message) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify(message));
    }
  }

  attemptReconnect(userId, token) {
    if (this.reconnectAttempts < this.maxReconnectAttempts) {
      this.reconnectAttempts++;
      console.log(`Reconnecting... Attempt ${this.reconnectAttempts}`);
      setTimeout(() => {
        this.connect(userId, token);
      }, this.reconnectDelay);
    }
  }

  disconnect() {
    if (this.ws) {
      this.ws.close();
      this.ws = null;
    }
  }
}

export const websocketService = new WebSocketService();
```

### Usage in React Component

```jsx
// src/components/Chat.jsx
import React, { useEffect, useState } from 'react';
import { websocketService } from '../services/websocketService';

function Chat() {
  const [messages, setMessages] = useState([]);
  const userId = localStorage.getItem('userId');
  const token = localStorage.getItem('authToken');

  useEffect(() => {
    // Connect to WebSocket
    websocketService.connect(userId, token);

    // Listen for messages
    const handleWebSocketMessage = (event) => {
      const message = event.detail;
      setMessages(prev => [...prev, message]);
    };

    window.addEventListener('websocket-message', handleWebSocketMessage);

    // Cleanup
    return () => {
      window.removeEventListener('websocket-message', handleWebSocketMessage);
      websocketService.disconnect();
    };
  }, [userId, token]);

  const sendMessage = (content) => {
    websocketService.sendMessage({
      type: 'chat',
      content: content,
      senderId: userId,
      timestamp: new Date().toISOString()
    });
  };

  return (
    <div className="chat">
      {/* Your chat UI */}
    </div>
  );
}

export default Chat;
```

---

## ⚠️ Error Handling

### Error Response Format

```json
{
  "error": "error_code",
  "message": "Human readable error message",
  "timestamp": "2025-12-18T10:30:00Z",
  "path": "/api/v1/users/123"
}
```

### Common Error Codes

| Status Code | Error | Meaning |
|-------------|-------|---------|
| 400 | `bad_request` | Invalid request data |
| 401 | `unauthorized` | Missing or invalid token |
| 403 | `forbidden` | No permission |
| 404 | `not_found` | Resource not found |
| 409 | `conflict` | Resource conflict (duplicate) |
| 429 | `rate_limit_exceeded` | Too many requests |
| 500 | `internal_server_error` | Server error |
| 503 | `service_unavailable` | Service down |

### Error Handling Example

```javascript
// src/utils/errorHandler.js
export const handleApiError = (error) => {
  if (error.response) {
    // Server responded with error
    const { status, data } = error.response;
    
    switch (status) {
      case 400:
        return { message: data.message || 'Invalid request' };
      case 401:
        localStorage.removeItem('authToken');
        window.location.href = '/login';
        return { message: 'Session expired. Please login again.' };
      case 403:
        return { message: 'You do not have permission to perform this action' };
      case 404:
        return { message: 'Resource not found' };
      case 429:
        return { message: 'Too many requests. Please slow down.' };
      case 500:
        return { message: 'Server error. Please try again later.' };
      case 503:
        return { message: 'Service temporarily unavailable' };
      default:
        return { message: data.message || 'An error occurred' };
    }
  } else if (error.request) {
    // Request made but no response
    return { message: 'Network error. Please check your connection.' };
  } else {
    // Something else happened
    return { message: error.message || 'An unexpected error occurred' };
  }
};
```

### Usage in Component

```jsx
import { handleApiError } from '../utils/errorHandler';
import { userService } from '../services/userService';

async function loadUserProfile(userId) {
  try {
    const profile = await userService.getUserById(userId);
    setProfile(profile);
  } catch (error) {
    const errorInfo = handleApiError(error);
    setError(errorInfo.message);
  }
}
```

---

## 🚦 Rate Limits

### Rate Limit Headers

Check response headers for rate limit info:

```
X-Rate-Limit-Limit: 60
X-Rate-Limit-Remaining: 45
X-Rate-Limit-Reset: 1702900000
```

### Rate Limits by Endpoint

| Endpoint | Limit | Window |
|----------|-------|--------|
| `/api/v1/media/upload` | 10 | 1 minute |
| `/api/v1/media/**` | 30 | 1 minute |
| `/api/v1/feed/**` | 60 | 1 minute |
| `/api/v1/conversations/**` | 100 | 1 minute |
| `/api/v1/messages/**` | 150 | 1 minute |
| `/api/auth/**` | 30 | 1 minute |
| All others | 120 | 1 minute |

### Handle Rate Limiting

```javascript
// src/utils/rateLimitHandler.js
export const checkRateLimit = (response) => {
  const limit = response.headers['x-rate-limit-limit'];
  const remaining = response.headers['x-rate-limit-remaining'];
  const reset = response.headers['x-rate-limit-reset'];

  if (remaining !== undefined && parseInt(remaining) < 5) {
    console.warn(`Rate limit warning: Only ${remaining} requests remaining`);
  }

  return {
    limit: parseInt(limit),
    remaining: parseInt(remaining),
    reset: new Date(parseInt(reset) * 1000)
  };
};
```

---

## 📝 TypeScript Types

```typescript
// src/types/api.types.ts

export interface User {
  userId: number;
  username: string;
  email: string;
  fullName: string;
  bio?: string;
  avatarUrl?: string;
  createdAt: string;
  updatedAt: string;
}

export interface Profile {
  userId: number;
  username: string;
  fullName: string;
  bio?: string;
  avatarUrl?: string;
  followersCount: number;
  followingCount: number;
  postsCount: number;
  createdAt: string;
}

export interface Reel {
  reelId: string;
  title: string;
  description?: string;
  videoUrl: string;
  thumbnailUrl: string;
  creatorId: number;
  creator?: {
    userId: number;
    username: string;
    avatarUrl?: string;
  };
  category: string;
  stats?: {
    views: number;
    likes: number;
    comments: number;
    shares: number;
  };
  createdAt: string;
}

export interface Post {
  postId: string;
  type: 'text' | 'image' | 'video';
  content: string;
  caption?: string;
  mediaUrl?: string;
  creatorId: number;
  creator?: {
    userId: number;
    username: string;
    avatarUrl?: string;
  };
  stats?: {
    likes: number;
    comments: number;
    shares: number;
  };
  createdAt: string;
}

export interface Conversation {
  conversationId: string;
  participants: User[];
  type: 'direct' | 'group';
  title?: string;
  lastMessage?: Message;
  unreadCount: number;
  createdAt: string;
  updatedAt: string;
}

export interface Message {
  messageId: string;
  conversationId: string;
  senderId: number;
  content: string;
  type: 'text' | 'image' | 'video' | 'file';
  metadata?: Record<string, any>;
  status: 'sent' | 'delivered' | 'read';
  createdAt: string;
}

export interface AuthResponse {
  token: string;
  userId: number;
  username: string;
  expiresIn: number;
}

export interface ApiError {
  error: string;
  message: string;
  timestamp: string;
  path: string;
}
```

---

## 🎨 Complete Service Example

```typescript
// src/services/api.service.ts
import axios, { AxiosInstance } from 'axios';
import { API_CONFIG } from '../config/api';
import { handleApiError } from '../utils/errorHandler';

class ApiService {
  private axiosInstance: AxiosInstance;

  constructor() {
    this.axiosInstance = axios.create({
      baseURL: API_CONFIG.BASE_URL,
      timeout: API_CONFIG.TIMEOUT,
      headers: {
        'Content-Type': 'application/json',
      },
    });

    this.setupInterceptors();
  }

  private setupInterceptors() {
    // Request interceptor
    this.axiosInstance.interceptors.request.use(
      (config) => {
        const token = localStorage.getItem('authToken');
        if (token) {
          config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
      },
      (error) => Promise.reject(error)
    );

    // Response interceptor
    this.axiosInstance.interceptors.response.use(
      (response) => response,
      (error) => {
        const errorInfo = handleApiError(error);
        return Promise.reject(errorInfo);
      }
    );
  }

  // Auth
  async register(userData: any) {
    return this.axiosInstance.post('/api/auth/register', userData);
  }

  async login(credentials: any) {
    return this.axiosInstance.post('/api/auth/login', credentials);
  }

  async logout() {
    return this.axiosInstance.post('/api/auth/logout');
  }

  // Users
  async getUsers() {
    return this.axiosInstance.get('/api/v1/users');
  }

  async getUser(userId: number) {
    return this.axiosInstance.get(`/api/v1/users/${userId}`);
  }

  async updateUser(userId: number, data: any) {
    return this.axiosInstance.put(`/api/v1/users/${userId}`, data);
  }

  // Profiles
  async getProfile(userId: number) {
    return this.axiosInstance.get(`/api/v1/profiles/${userId}`);
  }

  async updateProfile(userId: number, data: any) {
    return this.axiosInstance.put(`/api/v1/profiles/${userId}`, data);
  }

  // Media
  async uploadReel(file: File, metadata: any) {
    const formData = new FormData();
    formData.append('file', file);
    Object.keys(metadata).forEach(key => {
      formData.append(key, metadata[key]);
    });

    return this.axiosInstance.post('/api/v1/media/reels/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
      timeout: 300000,
    });
  }

  async getReels() {
    return this.axiosInstance.get('/api/v1/media/reels');
  }

  // Feed
  async getFeed(userId: number, count: number = 20) {
    return this.axiosInstance.get(`/api/v1/feed?userId=${userId}&count=${count}`);
  }

  async getRecommendations(userId: number, count: number = 20) {
    return this.axiosInstance.get(`/api/v1/feed/recommend?userId=${userId}&count=${count}`);
  }

  async recordInteraction(data: any) {
    return this.axiosInstance.post('/api/v1/feed/interaction', data);
  }

  // Messaging
  async getConversations(userId: number) {
    return this.axiosInstance.get('/api/v1/conversations', {
      headers: { 'X-User-Id': userId.toString() }
    });
  }

  async getMessages(userId: number, conversationId: string, page: number = 0) {
    return this.axiosInstance.get(
      `/api/v1/conversations/${conversationId}/messages?page=${page}&size=50`,
      { headers: { 'X-User-Id': userId.toString() } }
    );
  }

  async sendMessage(userId: number, conversationId: string, content: string) {
    return this.axiosInstance.post(
      `/api/v1/conversations/${conversationId}/messages`,
      { content, type: 'text' },
      { headers: { 'X-User-Id': userId.toString() } }
    );
  }
}

export const apiService = new ApiService();
```

---

## 🔧 CORS Configuration

Your backend is configured to allow:
- **Origins**: `http://localhost:3000`, `http://localhost:5173`, `http://localhost:4200`
- **Methods**: `GET`, `POST`, `PUT`, `DELETE`, `PATCH`, `OPTIONS`
- **Headers**: `Authorization`, `Content-Type`, `Accept`, `X-Correlation-ID`, `X-Request-ID`, `X-API-Key`, `X-User-Id`
- **Credentials**: Enabled

If you need to add your production URL, set this environment variable on the backend:
```bash
CORS_ALLOWED_ORIGINS=https://yourdomain.com,https://app.yourdomain.com
```

---

## 📦 Complete Project Structure

```
your-react-frontend/
├── src/
│   ├── config/
│   │   └── api.js                 # API configuration
│   ├── services/
│   │   ├── axios.js               # Axios instance
│   │   ├── authService.js         # Auth endpoints
│   │   ├── userService.js         # User endpoints
│   │   ├── profileService.js      # Profile endpoints
│   │   ├── mediaService.js        # Media endpoints
│   │   ├── feedService.js         # Feed endpoints
│   │   ├── messagingService.js    # Messaging endpoints
│   │   └── websocketService.js    # WebSocket connection
│   ├── utils/
│   │   ├── errorHandler.js        # Error handling
│   │   └── rateLimitHandler.js    # Rate limit handling
│   ├── types/
│   │   └── api.types.ts           # TypeScript types
│   ├── components/
│   │   ├── Auth/
│   │   ├── Feed/
│   │   ├── Profile/
│   │   ├── Chat/
│   │   └── Media/
│   ├── App.jsx
│   └── main.jsx
├── .env                           # Environment variables
├── .env.production
├── package.json
└── vite.config.js
```

---

## 🚀 Quick Start Commands

```bash
# 1. Start Backend
cd /home/srikanth-r/Desktop/social-media-backend
./deploy-production-gateway.sh

# 2. In your React project
cd your-react-frontend
npm install
npm run dev

# 3. Open browser
# Frontend: http://localhost:5173
# Backend:  http://localhost:8080
```

---

## 📚 Additional Resources

- **API Gateway Health**: http://localhost:8080/actuator/health
- **API Metrics**: http://localhost:8080/actuator/prometheus
- **Circuit Breakers**: http://localhost:8080/actuator/circuitbreakers
- **Rate Limiters**: http://localhost:8080/actuator/ratelimiters
- **Swagger UI** (if enabled): http://localhost:8080/swagger-ui.html

---

## 🐛 Troubleshooting

### CORS Errors
```javascript
// Add to vite.config.js
export default defineConfig({
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      }
    }
  }
})
```

### 401 Unauthorized
- Check token is saved: `localStorage.getItem('authToken')`
- Check token is included in request headers
- Token might be expired - try logging in again

### 429 Rate Limit
- Check `X-Rate-Limit-*` headers
- Implement exponential backoff
- Reduce request frequency

### WebSocket Connection Failed
- Check backend is running
- Verify WebSocket endpoint: `ws://localhost:8080/ws/messaging`
- Check authentication token is valid

---

## ✅ Checklist

- [ ] Backend is running (`docker-compose up -d`)
- [ ] API Gateway is healthy (`curl http://localhost:8080/actuator/health`)
- [ ] Environment variables configured (`.env` file)
- [ ] Axios instance created with interceptors
- [ ] All service files created
- [ ] Error handling implemented
- [ ] WebSocket service configured
- [ ] CORS configured properly
- [ ] Rate limiting handled
- [ ] TypeScript types defined (if using TS)

---

**Last Updated**: December 18, 2025  
**API Version**: v1  
**Status**: ✅ Production Ready

**Happy Coding!** 🚀

