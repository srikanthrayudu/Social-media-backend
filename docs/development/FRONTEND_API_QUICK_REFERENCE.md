# Frontend API Quick Reference

## 🚀 Quick Start

```javascript
const API_GATEWAY = 'http://localhost:8080';
const API_VERSION = 'v1';
```

---

## 🔐 Authentication

### 1. Register User
```javascript
// POST /api/v1/auth/register
const registerUser = async (userData) => {
  const response = await fetch(`${API_GATEWAY}/api/v1/auth/register`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      username: userData.username,
      email: userData.email,
      password: userData.password,
    }),
  });
  return response.json();
};
```

### 2. Login
```javascript
// POST /api/v1/auth/login
const login = async (username, password) => {
  const response = await fetch(`${API_GATEWAY}/api/v1/auth/login`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ username, password }),
  });
  
  const data = await response.json();
  
  // Save tokens
  localStorage.setItem('jwt_token', data.token);
  localStorage.setItem('refresh_token', data.refreshToken);
  
  return data;
};

// Example usage
const loginResponse = await login('demotest', 'Demo@test1');
```

### 3. Logout
```javascript
// POST /api/v1/auth/logout
const logout = async () => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(`${API_GATEWAY}/api/v1/auth/logout`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`,
    },
  });
  
  // Clear tokens
  localStorage.removeItem('jwt_token');
  localStorage.removeItem('refresh_token');
  
  return response.json();
};
```

### 4. Refresh Token
```javascript
// POST /api/v1/auth/refresh-token
const refreshToken = async () => {
  const refreshToken = localStorage.getItem('refresh_token');
  
  const response = await fetch(`${API_GATEWAY}/api/v1/auth/refresh-token`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ refreshToken }),
  });
  
  const data = await response.json();
  localStorage.setItem('jwt_token', data.token);
  
  return data;
};
```

---

## 👤 User Management

### 1. Get Current User
```javascript
// GET /api/v1/users/me
const getCurrentUser = async () => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(`${API_GATEWAY}/api/v1/users/me`, {
    headers: {
      'Authorization': `Bearer ${token}`,
    },
  });
  
  return response.json();
};
```

### 2. Get User by ID
```javascript
// GET /api/v1/users/{userId}
const getUserById = async (userId) => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(`${API_GATEWAY}/api/v1/users/${userId}`, {
    headers: {
      'Authorization': `Bearer ${token}`,
    },
  });
  
  return response.json();
};
```

### 3. Update User Profile
```javascript
// PUT /api/v1/users/{userId}
const updateUserProfile = async (userId, updates) => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(`${API_GATEWAY}/api/v1/users/${userId}`, {
    method: 'PUT',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(updates),
  });
  
  return response.json();
};
```

### 4. Get User Settings
```javascript
// GET /api/v1/users/{userId}/settings
const getUserSettings = async (userId) => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(`${API_GATEWAY}/api/v1/users/${userId}/settings`, {
    headers: {
      'Authorization': `Bearer ${token}`,
    },
  });
  
  return response.json();
};
```

---

## 📸 Media Management

### 1. Upload Image
```javascript
// POST /api/v1/media/upload
const uploadImage = async (file) => {
  const token = localStorage.getItem('jwt_token');
  const formData = new FormData();
  formData.append('file', file);
  
  const response = await fetch(`${API_GATEWAY}/api/v1/media/upload`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`,
    },
    body: formData,
  });
  
  return response.json();
};
```

### 2. Upload Reel (Video)
```javascript
// POST /api/v1/media/reels
const uploadReel = async (videoFile, thumbnailFile, metadata) => {
  const token = localStorage.getItem('jwt_token');
  const formData = new FormData();
  
  formData.append('video', videoFile);
  formData.append('thumbnail', thumbnailFile);
  formData.append('title', metadata.title);
  formData.append('description', metadata.description);
  formData.append('tags', JSON.stringify(metadata.tags));
  
  const response = await fetch(`${API_GATEWAY}/api/v1/media/reels`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`,
    },
    body: formData,
  });
  
  return response.json();
};
```

### 3. Get Reel
```javascript
// GET /api/v1/media/reels/{reelId}
const getReel = async (reelId) => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(`${API_GATEWAY}/api/v1/media/reels/${reelId}`, {
    headers: {
      'Authorization': `Bearer ${token}`,
    },
  });
  
  return response.json();
};
```

---

## 📰 Feed Management

### 1. Get Personalized Feed
```javascript
// GET /api/v1/feed?page=0&size=20
const getFeed = async (page = 0, size = 20) => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(
    `${API_GATEWAY}/api/v1/feed?page=${page}&size=${size}`,
    {
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    }
  );
  
  return response.json();
};
```

### 2. Get Reels Feed
```javascript
// GET /api/v1/feed/reels?page=0&size=10
const getReelsFeed = async (page = 0, size = 10) => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(
    `${API_GATEWAY}/api/v1/feed/reels?page=${page}&size=${size}`,
    {
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    }
  );
  
  return response.json();
};
```

### 3. Create Post
```javascript
// POST /api/v1/feed/posts
const createPost = async (postData) => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(`${API_GATEWAY}/api/v1/feed/posts`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      content: postData.content,
      mediaIds: postData.mediaIds, // Array of uploaded media IDs
      tags: postData.tags,
    }),
  });
  
  return response.json();
};
```

### 4. Like Post
```javascript
// POST /api/v1/feed/posts/{postId}/like
const likePost = async (postId) => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(`${API_GATEWAY}/api/v1/feed/posts/${postId}/like`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`,
    },
  });
  
  return response.json();
};
```

### 5. Get Post Comments
```javascript
// GET /api/v1/feed/posts/{postId}/comments
const getPostComments = async (postId, page = 0, size = 20) => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(
    `${API_GATEWAY}/api/v1/feed/posts/${postId}/comments?page=${page}&size=${size}`,
    {
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    }
  );
  
  return response.json();
};
```

### 6. Add Comment
```javascript
// POST /api/v1/feed/posts/{postId}/comments
const addComment = async (postId, commentText) => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(`${API_GATEWAY}/api/v1/feed/posts/${postId}/comments`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      content: commentText,
    }),
  });
  
  return response.json();
};
```

---

## 💬 Messaging

### 1. Get Conversations
```javascript
// GET /api/v1/conversations
const getConversations = async () => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(`${API_GATEWAY}/api/v1/conversations`, {
    headers: {
      'Authorization': `Bearer ${token}`,
    },
  });
  
  return response.json();
};
```

### 2. Create Conversation
```javascript
// POST /api/v1/conversations
const createConversation = async (participantIds) => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(`${API_GATEWAY}/api/v1/conversations`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      participants: participantIds,
    }),
  });
  
  return response.json();
};
```

### 3. Get Messages
```javascript
// GET /api/v1/conversations/{conversationId}/messages
const getMessages = async (conversationId, page = 0, size = 50) => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(
    `${API_GATEWAY}/api/v1/conversations/${conversationId}/messages?page=${page}&size=${size}`,
    {
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    }
  );
  
  return response.json();
};
```

### 4. Send Message
```javascript
// POST /api/v1/conversations/{conversationId}/messages
const sendMessage = async (conversationId, messageText) => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(
    `${API_GATEWAY}/api/v1/conversations/${conversationId}/messages`,
    {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        content: messageText,
      }),
    }
  );
  
  return response.json();
};
```

---

## 👥 User Profiles

### 1. Get Profile by Username
```javascript
// GET /api/v1/profiles/{username}
const getProfile = async (username) => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(`${API_GATEWAY}/api/v1/profiles/${username}`, {
    headers: {
      'Authorization': `Bearer ${token}`,
    },
  });
  
  return response.json();
};
```

### 2. Update Profile
```javascript
// PUT /api/v1/profiles/{username}
const updateProfile = async (username, profileData) => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(`${API_GATEWAY}/api/v1/profiles/${username}`, {
    method: 'PUT',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(profileData),
  });
  
  return response.json();
};
```

### 3. Get User Posts
```javascript
// GET /api/v1/profiles/{username}/posts
const getUserPosts = async (username, page = 0, size = 20) => {
  const token = localStorage.getItem('jwt_token');
  
  const response = await fetch(
    `${API_GATEWAY}/api/v1/profiles/${username}/posts?page=${page}&size=${size}`,
    {
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    }
  );
  
  return response.json();
};
```

---

## 🔧 Axios Example (Recommended)

### Setup
```javascript
// api/client.js
import axios from 'axios';

const apiClient = axios.create({
  baseURL: 'http://localhost:8080/api/v1',
  timeout: 30000,
});

// Add token to all requests
apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('jwt_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Handle token refresh on 401
apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;
    
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;
      
      try {
        const refreshToken = localStorage.getItem('refresh_token');
        const { data } = await axios.post(
          'http://localhost:8080/api/v1/auth/refresh-token',
          { refreshToken }
        );
        
        localStorage.setItem('jwt_token', data.token);
        originalRequest.headers.Authorization = `Bearer ${data.token}`;
        
        return apiClient(originalRequest);
      } catch (refreshError) {
        localStorage.clear();
        window.location.href = '/login';
        return Promise.reject(refreshError);
      }
    }
    
    return Promise.reject(error);
  }
);

export default apiClient;
```

### Usage
```javascript
import apiClient from './api/client';

// Login
const login = async (username, password) => {
  const { data } = await apiClient.post('/auth/login', { username, password });
  localStorage.setItem('jwt_token', data.token);
  localStorage.setItem('refresh_token', data.refreshToken);
  return data;
};

// Get feed
const getFeed = async (page = 0, size = 20) => {
  const { data } = await apiClient.get('/feed', {
    params: { page, size },
  });
  return data;
};

// Create post
const createPost = async (postData) => {
  const { data } = await apiClient.post('/feed/posts', postData);
  return data;
};

// Upload reel
const uploadReel = async (formData) => {
  const { data } = await apiClient.post('/media/reels', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  });
  return data;
};
```

---

## 🧪 Testing

### Quick Test with cURL
```bash
# 1. Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demotest","password":"Demo@test1"}' \
  | jq -r '.token')

# 2. Get feed
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/feed

# 3. Get reels
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/feed/reels
```

---

## 📋 Common Error Handling

```javascript
const handleApiError = (error) => {
  if (error.response) {
    // Server responded with error status
    switch (error.response.status) {
      case 400:
        console.error('Bad Request:', error.response.data);
        break;
      case 401:
        console.error('Unauthorized - Please login');
        // Redirect to login
        window.location.href = '/login';
        break;
      case 403:
        console.error('Forbidden - Access denied');
        break;
      case 404:
        console.error('Not Found:', error.response.data);
        break;
      case 500:
        console.error('Server Error:', error.response.data);
        break;
      default:
        console.error('Error:', error.response.data);
    }
  } else if (error.request) {
    // Request made but no response
    console.error('No response from server');
  } else {
    // Something else happened
    console.error('Error:', error.message);
  }
};
```

---

## ✅ Checklist

- [ ] API Gateway URL configured: `http://localhost:8080`
- [ ] All endpoints use `/api/v1` prefix
- [ ] JWT token stored in localStorage
- [ ] Authorization header added to requests
- [ ] Token refresh logic implemented
- [ ] Error handling for 401/403/404/500
- [ ] CORS configured properly
- [ ] Environment variables set for different environments

---

**Last Updated:** December 23, 2025  
**API Gateway:** http://localhost:8080  
**API Version:** v1

