# 🎨 Frontend Integration Guide - React Application

## 📋 Overview

This guide explains how to connect a React frontend application to the social media backend microservices using **Feature-Sliced Design (FSD)** architecture. The backend exposes REST APIs through an API Gateway on `http://localhost:8080`.

**🏗️ Architecture Philosophy**: This guide follows Feature-Sliced Design principles - a DDD-inspired frontend architecture that organizes code into layers (app, pages, widgets, features, entities, shared) for better scalability and maintainability.

> **Quick Start?** See [REACT_QUICK_START.md](REACT_QUICK_START.md) for a 5-minute FSD setup.  
> **Architecture Deep Dive?** See [FRONTEND_ARCHITECTURE_GUIDE.md](FRONTEND_ARCHITECTURE_GUIDE.md) for complete FSD documentation.

---

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────────┐
│                   React Frontend                         │
│              (localhost:3000 / 5173)                     │
└────────────────────┬────────────────────────────────────┘
                     │
                     │ HTTP/REST API
                     │ WebSocket (future)
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│              API Gateway (Port 8080)                     │
│         Single Entry Point for All Services             │
└────────────────────┬────────────────────────────────────┘
                     │
        ┌────────────┼────────────┐
        │            │            │
        ▼            ▼            ▼
   ┌────────┐  ┌─────────┐  ┌─────────┐
   │  Auth  │  │  User   │  │  Media  │
   │Service │  │ Service │  │ Service │
   └────────┘  └─────────┘  └─────────┘
        │            │            │
        └────────────┼────────────┘
                     │
                     ▼
                ┌─────────┐
                │  Feed   │
                │ Service │
                └─────────┘
```

---

## 🚀 Quick Start

### Prerequisites

**Backend Requirements:**
- All microservices running (use `start-docker.bat`)
- API Gateway accessible at `http://localhost:8080`
- PostgreSQL database running
- MinIO/S3 storage running

**Frontend Requirements:**
- Node.js 18+ and npm/yarn
- React 18+
- Axios or Fetch API for HTTP requests

### Step 1: Start Backend Services

```cmd
cd C:\Users\srika\Desktop\sp\social-full\social-backend
start-docker.bat
```

Wait for all services to start (30-60 seconds), then verify:
```cmd
test-e2e-gateway.bat
```

### Step 2: Create React Frontend

```bash
# Create new React app (if you don't have one)
npx create-react-app social-media-frontend
cd social-media-frontend

# OR using Vite (faster)
npm create vite@latest social-media-frontend -- --template react
cd social-media-frontend
npm install
```

### Step 3: Install Required Packages

```bash
# For API calls
npm install axios

# For routing
npm install react-router-dom

# For state management (optional)
npm install zustand
# OR
npm install @reduxjs/toolkit react-redux

# For forms (optional)
npm install react-hook-form

# For UI components (optional)
npm install @mui/material @emotion/react @emotion/styled
# OR
npm install antd
```

---

## 🔌 API Integration

### Base Configuration

Create `src/config/api.js`:

```javascript
// src/config/api.js
import axios from 'axios';

// Base URL for API Gateway
export const API_BASE_URL = 'http://localhost:8080';

// Create axios instance
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor - Add JWT token to requests
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor - Handle errors globally
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Unauthorized - redirect to login
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default apiClient;
```

---

## 🔐 Authentication Service API

### Auth API Functions

Create `src/services/authService.js`:

```javascript
// src/services/authService.js
import apiClient from '../config/api';

const authService = {
  // Register new user
  register: async (userData) => {
    const response = await apiClient.post('/auth/register', {
      username: userData.username,
      email: userData.email,
      password: userData.password,
      firstName: userData.firstName,
      lastName: userData.lastName,
    });
    return response.data;
  },

  // Login user
  login: async (credentials) => {
    const response = await apiClient.post('/auth/login', {
      username: credentials.username,
      password: credentials.password,
    });
    
    // Store JWT token
    if (response.data.token) {
      localStorage.setItem('token', response.data.token);
      localStorage.setItem('userId', response.data.userId);
    }
    
    return response.data;
  },

  // Logout user
  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
  },

  // Get current user info
  getCurrentUser: async () => {
    const response = await apiClient.get('/auth/me');
    return response.data;
  },

  // Check if user is authenticated
  isAuthenticated: () => {
    return !!localStorage.getItem('token');
  },

  // Get stored user ID
  getUserId: () => {
    return localStorage.getItem('userId');
  },
};

export default authService;
```

### React Components - Login

Create `src/components/Login.jsx`:

```jsx
// src/components/Login.jsx
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import authService from '../services/authService';

const Login = () => {
  const [credentials, setCredentials] = useState({ username: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      await authService.login(credentials);
      navigate('/feed'); // Redirect to feed after successful login
    } catch (err) {
      setError(err.response?.data?.message || 'Login failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-container">
      <h2>Login</h2>
      <form onSubmit={handleSubmit}>
        <div>
          <input
            type="text"
            placeholder="Username"
            value={credentials.username}
            onChange={(e) => setCredentials({ ...credentials, username: e.target.value })}
            required
          />
        </div>
        <div>
          <input
            type="password"
            placeholder="Password"
            value={credentials.password}
            onChange={(e) => setCredentials({ ...credentials, password: e.target.value })}
            required
          />
        </div>
        {error && <div className="error">{error}</div>}
        <button type="submit" disabled={loading}>
          {loading ? 'Logging in...' : 'Login'}
        </button>
      </form>
    </div>
  );
};

export default Login;
```

### React Components - Register

Create `src/components/Register.jsx`:

```jsx
// src/components/Register.jsx
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import authService from '../services/authService';

const Register = () => {
  const [formData, setFormData] = useState({
    username: '',
    email: '',
    password: '',
    firstName: '',
    lastName: '',
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      await authService.register(formData);
      navigate('/login'); // Redirect to login after registration
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="register-container">
      <h2>Register</h2>
      <form onSubmit={handleSubmit}>
        <input
          type="text"
          placeholder="Username"
          value={formData.username}
          onChange={(e) => setFormData({ ...formData, username: e.target.value })}
          required
        />
        <input
          type="email"
          placeholder="Email"
          value={formData.email}
          onChange={(e) => setFormData({ ...formData, email: e.target.value })}
          required
        />
        <input
          type="password"
          placeholder="Password"
          value={formData.password}
          onChange={(e) => setFormData({ ...formData, password: e.target.value })}
          required
        />
        <input
          type="text"
          placeholder="First Name"
          value={formData.firstName}
          onChange={(e) => setFormData({ ...formData, firstName: e.target.value })}
        />
        <input
          type="text"
          placeholder="Last Name"
          value={formData.lastName}
          onChange={(e) => setFormData({ ...formData, lastName: e.target.value })}
        />
        {error && <div className="error">{error}</div>}
        <button type="submit" disabled={loading}>
          {loading ? 'Registering...' : 'Register'}
        </button>
      </form>
    </div>
  );
};

export default Register;
```

---

## 👤 User Service API

Create `src/services/userService.js`:

```javascript
// src/services/userService.js
import apiClient from '../config/api';

const userService = {
  // Get user by ID
  getUserById: async (userId) => {
    const response = await apiClient.get(`/user/${userId}`);
    return response.data;
  },

  // Get user profile
  getUserProfile: async (userId) => {
    const response = await apiClient.get(`/profile/${userId}`);
    return response.data;
  },

  // Get user by username
  getUserByUsername: async (username) => {
    const response = await apiClient.get(`/profile/username/${username}`);
    return response.data;
  },

  // Get user preferences
  getUserPreferences: async (userId) => {
    const response = await apiClient.get(`/preferences?userId=${userId}`);
    return response.data;
  },

  // Update user categories
  updateUserCategories: async (userId, categories) => {
    const response = await apiClient.post(`/user/${userId}/categories`, categories);
    return response.data;
  },

  // Get user categories
  getUserCategories: async (userId) => {
    const response = await apiClient.get(`/user/${userId}/categories`);
    return response.data;
  },
};

export default userService;
```

---

## 📹 Media Service API

Create `src/services/mediaService.js`:

```javascript
// src/services/mediaService.js
import apiClient from '../config/api';

const mediaService = {
  // Upload video reel
  uploadReel: async (file, metadata) => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('userId', metadata.userId);
    formData.append('title', metadata.title);
    formData.append('description', metadata.description || '');
    formData.append('category', metadata.category);

    const response = await apiClient.post('/media/reels', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
      // Track upload progress
      onUploadProgress: (progressEvent) => {
        const percentCompleted = Math.round(
          (progressEvent.loaded * 100) / progressEvent.total
        );
        if (metadata.onProgress) {
          metadata.onProgress(percentCompleted);
        }
      },
    });
    
    return response.data;
  },

  // Get video URL
  getVideoUrl: (videoKey) => {
    return `http://localhost:9000/my-media-bucket/${videoKey}`;
  },

  // Get thumbnail URL
  getThumbnailUrl: (thumbnailKey) => {
    return `http://localhost:9000/my-media-bucket/${thumbnailKey}`;
  },
};

export default mediaService;
```

### React Component - Video Upload

Create `src/components/VideoUpload.jsx`:

```jsx
// src/components/VideoUpload.jsx
import React, { useState } from 'react';
import mediaService from '../services/mediaService';
import authService from '../services/authService';

const VideoUpload = () => {
  const [file, setFile] = useState(null);
  const [metadata, setMetadata] = useState({
    title: '',
    description: '',
    category: 'TECH',
  });
  const [uploadProgress, setUploadProgress] = useState(0);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(false);

  const categories = ['TECH', 'MUSIC', 'COMEDY', 'SPORTS', 'NEWS'];

  const handleFileChange = (e) => {
    const selectedFile = e.target.files[0];
    if (selectedFile && selectedFile.type.startsWith('video/')) {
      setFile(selectedFile);
      setError('');
    } else {
      setError('Please select a valid video file');
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!file) {
      setError('Please select a video file');
      return;
    }

    setUploading(true);
    setError('');
    setSuccess(false);

    try {
      const userId = authService.getUserId();
      await mediaService.uploadReel(file, {
        ...metadata,
        userId,
        onProgress: setUploadProgress,
      });
      
      setSuccess(true);
      setFile(null);
      setMetadata({ title: '', description: '', category: 'TECH' });
      setUploadProgress(0);
    } catch (err) {
      setError(err.response?.data?.message || 'Upload failed. Please try again.');
    } finally {
      setUploading(false);
    }
  };

  return (
    <div className="video-upload-container">
      <h2>Upload Video</h2>
      <form onSubmit={handleSubmit}>
        <div>
          <input
            type="file"
            accept="video/*"
            onChange={handleFileChange}
            disabled={uploading}
          />
        </div>
        
        <div>
          <input
            type="text"
            placeholder="Title"
            value={metadata.title}
            onChange={(e) => setMetadata({ ...metadata, title: e.target.value })}
            required
            disabled={uploading}
          />
        </div>
        
        <div>
          <textarea
            placeholder="Description (optional)"
            value={metadata.description}
            onChange={(e) => setMetadata({ ...metadata, description: e.target.value })}
            disabled={uploading}
          />
        </div>
        
        <div>
          <select
            value={metadata.category}
            onChange={(e) => setMetadata({ ...metadata, category: e.target.value })}
            disabled={uploading}
          >
            {categories.map((cat) => (
              <option key={cat} value={cat}>
                {cat}
              </option>
            ))}
          </select>
        </div>

        {uploading && (
          <div className="progress-bar">
            <div style={{ width: `${uploadProgress}%` }}>
              {uploadProgress}%
            </div>
          </div>
        )}

        {error && <div className="error">{error}</div>}
        {success && <div className="success">Video uploaded successfully!</div>}

        <button type="submit" disabled={uploading || !file}>
          {uploading ? 'Uploading...' : 'Upload Video'}
        </button>
      </form>
    </div>
  );
};

export default VideoUpload;
```

---

## 📱 Feed Service API

Create `src/services/feedService.js`:

```javascript
// src/services/feedService.js
import apiClient from '../config/api';

const feedService = {
  // Get personalized feed
  getFeed: async (userId, count = 20) => {
    const response = await apiClient.get(`/feed`, {
      params: { userId, count },
    });
    return response.data;
  },

  // Post interaction (view, like, share, comment)
  postInteraction: async (userId, reelId, interactionType) => {
    const response = await apiClient.post('/feed/interaction', {
      userId,
      reelId,
      interactionType, // 'VIEW', 'LIKE', 'SHARE', 'COMMENT'
    });
    return response.data;
  },

  // Get feed health check
  getFeedHealth: async () => {
    const response = await apiClient.get('/feed/actuator/health');
    return response.data;
  },
};

export default feedService;
```

### React Component - Feed

Create `src/components/Feed.jsx`:

```jsx
// src/components/Feed.jsx
import React, { useState, useEffect } from 'react';
import feedService from '../services/feedService';
import mediaService from '../services/mediaService';
import authService from '../services/authService';

const Feed = () => {
  const [reels, setReels] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [currentIndex, setCurrentIndex] = useState(0);

  useEffect(() => {
    loadFeed();
  }, []);

  const loadFeed = async () => {
    setLoading(true);
    setError('');
    
    try {
      const userId = authService.getUserId();
      const feedData = await feedService.getFeed(userId, 20);
      setReels(feedData);
    } catch (err) {
      setError('Failed to load feed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleLike = async (reelId) => {
    try {
      const userId = authService.getUserId();
      await feedService.postInteraction(userId, reelId, 'LIKE');
      
      // Update local state
      setReels(reels.map(reel => 
        reel.id === reelId 
          ? { ...reel, likes: reel.likes + 1, isLiked: true }
          : reel
      ));
    } catch (err) {
      console.error('Failed to like reel:', err);
    }
  };

  const handleShare = async (reelId) => {
    try {
      const userId = authService.getUserId();
      await feedService.postInteraction(userId, reelId, 'SHARE');
      
      // Update local state
      setReels(reels.map(reel => 
        reel.id === reelId 
          ? { ...reel, shares: reel.shares + 1 }
          : reel
      ));
      
      alert('Shared!');
    } catch (err) {
      console.error('Failed to share reel:', err);
    }
  };

  if (loading) return <div>Loading feed...</div>;
  if (error) return <div className="error">{error}</div>;
  if (reels.length === 0) return <div>No content available</div>;

  const currentReel = reels[currentIndex];

  return (
    <div className="feed-container">
      <div className="reel-player">
        <video
          key={currentReel.id}
          src={mediaService.getVideoUrl(currentReel.videoUrl)}
          poster={mediaService.getThumbnailUrl(currentReel.thumbnailUrl)}
          controls
          autoPlay
          loop
          style={{ width: '100%', maxHeight: '80vh' }}
        />
        
        <div className="reel-info">
          <h3>{currentReel.title}</h3>
          <p>{currentReel.description}</p>
          <div className="reel-stats">
            <span>👁️ {currentReel.views}</span>
            <span>❤️ {currentReel.likes}</span>
            <span>🔄 {currentReel.shares}</span>
            <span>📊 Score: {currentReel.score?.toFixed(2)}</span>
          </div>
        </div>

        <div className="reel-actions">
          <button onClick={() => handleLike(currentReel.id)}>
            {currentReel.isLiked ? '❤️' : '🤍'} Like
          </button>
          <button onClick={() => handleShare(currentReel.id)}>
            🔄 Share
          </button>
        </div>

        <div className="reel-navigation">
          <button
            onClick={() => setCurrentIndex(Math.max(0, currentIndex - 1))}
            disabled={currentIndex === 0}
          >
            ⬆️ Previous
          </button>
          <span>{currentIndex + 1} / {reels.length}</span>
          <button
            onClick={() => setCurrentIndex(Math.min(reels.length - 1, currentIndex + 1))}
            disabled={currentIndex === reels.length - 1}
          >
            ⬇️ Next
          </button>
        </div>
      </div>
    </div>
  );
};

export default Feed;
```

---

## 🛣️ React Router Setup

Create `src/App.jsx`:

```jsx
// src/App.jsx
import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Login from './components/Login';
import Register from './components/Register';
import Feed from './components/Feed';
import VideoUpload from './components/VideoUpload';
import authService from './services/authService';

// Protected Route Component
const ProtectedRoute = ({ children }) => {
  return authService.isAuthenticated() ? children : <Navigate to="/login" />;
};

function App() {
  return (
    <Router>
      <div className="App">
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          
          <Route
            path="/feed"
            element={
              <ProtectedRoute>
                <Feed />
              </ProtectedRoute>
            }
          />
          
          <Route
            path="/upload"
            element={
              <ProtectedRoute>
                <VideoUpload />
              </ProtectedRoute>
            }
          />
          
          <Route path="/" element={<Navigate to="/feed" />} />
        </Routes>
      </div>
    </Router>
  );
}

export default App;
```

---

## 🎨 Complete API Endpoints Reference

### Authentication Service (`/auth`)

| Method | Endpoint | Description | Request Body | Response |
|--------|----------|-------------|--------------|----------|
| POST | `/auth/register` | Register new user | `{username, email, password, firstName, lastName}` | User object |
| POST | `/auth/login` | Login user | `{username, password}` | `{token, userId}` |
| GET | `/auth/me` | Get current user | - | User object |

### User Service (`/user`)

| Method | Endpoint | Description | Query Params | Response |
|--------|----------|-------------|--------------|----------|
| GET | `/user/{id}` | Get user by ID | - | User object |
| GET | `/profile/{userId}` | Get user profile | - | Profile object |
| GET | `/profile/username/{username}` | Get user by username | - | Profile object |
| GET | `/preferences` | Get user preferences | `userId` | Preferences object |
| POST | `/user/{id}/categories` | Update categories | - | Success message |
| GET | `/user/{id}/categories` | Get user categories | - | Array of categories |

### Media Service (`/media`)

| Method | Endpoint | Description | Request Body | Response |
|--------|----------|-------------|--------------|----------|
| POST | `/media/reels` | Upload video | FormData: `file, userId, title, description, category` | Reel object with video/thumbnail URLs |

### Feed Service (`/feed`)

| Method | Endpoint | Description | Query Params | Response |
|--------|----------|-------------|--------------|----------|
| GET | `/feed` | Get personalized feed | `userId, count` | Array of Reel objects |
| POST | `/feed/interaction` | Post interaction | `{userId, reelId, interactionType}` | Success message |

---

## 🔒 CORS Configuration

The backend API Gateway needs CORS configured to accept requests from your React frontend.

### Expected CORS Setup (Backend)

The backend should have CORS enabled in `api-gateway` with:

```yaml
# api-gateway/src/main/resources/application.yml
spring:
  cloud:
    gateway:
      globalcors:
        corsConfigurations:
          '[/**]':
            allowedOrigins: "http://localhost:3000,http://localhost:5173"
            allowedMethods:
              - GET
              - POST
              - PUT
              - DELETE
              - OPTIONS
            allowedHeaders: "*"
            allowCredentials: true
```

If you encounter CORS issues, contact the backend team to ensure this is configured.

---

## 🧪 Testing the Integration

### 1. Test Backend Availability

```javascript
// src/utils/testConnection.js
import apiClient from '../config/api';

export const testBackendConnection = async () => {
  try {
    // Test API Gateway health
    const response = await apiClient.get('/actuator/health');
    console.log('✅ Backend is reachable:', response.data);
    return true;
  } catch (error) {
    console.error('❌ Backend is not reachable:', error);
    return false;
  }
};
```

### 2. Test Authentication Flow

```bash
# 1. Start backend
cd C:\Users\srika\Desktop\sp\social-full\social-backend
start-docker.bat

# 2. Start frontend
cd your-react-app
npm start

# 3. Open browser to http://localhost:3000
# 4. Register a new user
# 5. Login
# 6. Upload a video
# 7. View feed
```

---

## 📦 Environment Variables

Create `.env` file in your React project root:

```env
# .env
REACT_APP_API_BASE_URL=http://localhost:8080
REACT_APP_MINIO_URL=http://localhost:9000
REACT_APP_MINIO_BUCKET=my-media-bucket
```

Update `src/config/api.js`:

```javascript
export const API_BASE_URL = process.env.REACT_APP_API_BASE_URL || 'http://localhost:8080';
export const MINIO_URL = process.env.REACT_APP_MINIO_URL || 'http://localhost:9000';
export const MINIO_BUCKET = process.env.REACT_APP_MINIO_BUCKET || 'my-media-bucket';
```

---

## 🎯 Complete Project Structure

```
your-react-app/
├── public/
├── src/
│   ├── components/
│   │   ├── Login.jsx
│   │   ├── Register.jsx
│   │   ├── Feed.jsx
│   │   ├── VideoUpload.jsx
│   │   └── UserProfile.jsx
│   │
│   ├── services/
│   │   ├── authService.js
│   │   ├── userService.js
│   │   ├── mediaService.js
│   │   └── feedService.js
│   │
│   ├── config/
│   │   └── api.js
│   │
│   ├── utils/
│   │   └── testConnection.js
│   │
│   ├── App.jsx
│   ├── main.jsx (or index.jsx)
│   └── App.css
│
├── .env
├── package.json
└── README.md
```

---

## 🐛 Troubleshooting

### Issue: "Network Error" or CORS Error

**Solution:**
1. Ensure backend is running: `start-docker.bat`
2. Check API Gateway is accessible: `http://localhost:8080/actuator/health`
3. Verify CORS configuration in `api-gateway/src/main/resources/application.yml`
4. Check browser console for specific error messages

### Issue: "401 Unauthorized"

**Solution:**
1. Ensure you're logged in
2. Check JWT token is stored: `localStorage.getItem('token')`
3. Token might be expired - logout and login again
4. Verify token is sent in Authorization header

### Issue: Video Upload Fails

**Solution:**
1. Check file size (may have limits)
2. Verify MinIO is running: `http://localhost:9001`
3. Check bucket exists: `my-media-bucket`
4. Ensure correct Content-Type: `multipart/form-data`

### Issue: Feed Returns Empty Array

**Solution:**
1. Upload some videos first
2. Check user has set preferences/categories
3. Verify ML service is running: `http://localhost:5000/health`
4. Check backend logs for errors

---

## 🚀 Deployment Notes

### Production Considerations

**1. Update API Base URL:**
```javascript
// Use environment variable for production
const API_BASE_URL = process.env.REACT_APP_API_BASE_URL || 'https://api.yourapp.com';
```

**2. Enable HTTPS:**
- Use HTTPS for production API
- Update MinIO URLs to use HTTPS

**3. Error Handling:**
- Implement proper error boundaries
- Add retry logic for failed requests
- Show user-friendly error messages

**4. Performance:**
- Implement lazy loading for videos
- Add caching for feed data
- Use React.memo for expensive components
- Implement virtual scrolling for long feeds

**5. Security:**
- Never commit `.env` file
- Use secure token storage (consider HttpOnly cookies)
- Implement token refresh mechanism
- Add rate limiting on frontend

---

## 📚 Additional Resources

### Documentation
- [Backend Documentation](README.md)
- [API Gateway Routes](api-gateway/README.md)
- [Media Service](media-service/README.md)
- [Feed Service](feed-service/README.md)

### Sample Projects
- Full React example: [Coming Soon]
- React Native example: [Coming Soon]
- Vue.js example: [Coming Soon]

### Testing
- Test API with Postman: See `api-gateway/postman/` directory
- Backend testing: `test-e2e-gateway.bat`

---

## 💡 Example: Complete Working Component

Here's a complete working example combining all services:

```jsx
// src/pages/Home.jsx
import React, { useState, useEffect } from 'react';
import authService from '../services/authService';
import feedService from '../services/feedService';
import mediaService from '../services/mediaService';
import userService from '../services/userService';

const Home = () => {
  const [user, setUser] = useState(null);
  const [feed, setFeed] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      const userId = authService.getUserId();
      
      // Load user profile and feed in parallel
      const [userProfile, feedData] = await Promise.all([
        userService.getUserById(userId),
        feedService.getFeed(userId, 20)
      ]);
      
      setUser(userProfile);
      setFeed(feedData);
    } catch (error) {
      console.error('Failed to load data:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <div>Loading...</div>;

  return (
    <div className="home">
      <header>
        <h1>Welcome, {user?.username}!</h1>
        <button onClick={() => authService.logout()}>Logout</button>
      </header>
      
      <main>
        <div className="feed">
          {feed.map(reel => (
            <div key={reel.id} className="reel-card">
              <video
                src={mediaService.getVideoUrl(reel.videoUrl)}
                poster={mediaService.getThumbnailUrl(reel.thumbnailUrl)}
                controls
              />
              <h3>{reel.title}</h3>
              <p>Score: {reel.score?.toFixed(2)}</p>
            </div>
          ))}
        </div>
      </main>
    </div>
  );
};

export default Home;
```

---

## ✅ Quick Checklist

Before connecting your frontend:

- [ ] Backend services are running (`start-docker.bat`)
- [ ] API Gateway is accessible at `http://localhost:8080`
- [ ] Test endpoint works: `http://localhost:8080/actuator/health`
- [ ] React app created with required dependencies
- [ ] API client configured with axios
- [ ] Auth service implemented
- [ ] Protected routes setup
- [ ] CORS configured on backend

---

## 🤝 Need Help?

- Check backend status: `test-e2e-gateway.bat`
- View backend logs: `docker logs sb_api_gateway`
- Test APIs with Postman: Use collections in `api-gateway/postman/`
- Review backend documentation: `README.md`

---

**Happy Coding! 🎉**

If you encounter any issues, check the troubleshooting section or review the backend logs for specific error messages.

