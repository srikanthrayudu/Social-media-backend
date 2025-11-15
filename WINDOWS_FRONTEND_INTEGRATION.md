# Windows Frontend Integration Guide

## Quick Start: Frontend on Windows → Backend in WSL2 Docker

This guide shows you how to connect your React/Vite/Next.js frontend running on Windows to your Spring Boot backend running in Docker inside WSL2.

---

## ✅ Backend Configuration Complete

All your Spring Boot services have been configured with `server.address=0.0.0.0` to be accessible from Windows:

- ✅ **Eureka Server**: Port 8761
- ✅ **API Gateway**: Port 8080 (main entry point)
- ✅ **Auth Service**: Port 8084
- ✅ **User Service**: Port 8081
- ✅ **Media Service**: Port 8082
- ✅ **Feed Service**: Port 8083

---

## Frontend Configuration Examples

### Option 1: React + Vite (Recommended)

#### 1. Create API Configuration File

```javascript
// src/config/api.js
import axios from 'axios';

// ✅ Use localhost - WSL2 automatically forwards ports
const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  withCredentials: true, // Enable cookies for auth
});

// Add request interceptor for JWT token
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('authToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Add response interceptor for error handling
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Handle unauthorized - redirect to login
      localStorage.removeItem('authToken');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default apiClient;
```

#### 2. Create Environment Variables

```bash
# .env.development
VITE_API_URL=http://localhost:8080
```

```bash
# .env.production
VITE_API_URL=https://api.yourproduction.com
```

#### 3. Example Service Layer

```javascript
// src/services/authService.js
import apiClient from '../config/api';

export const authService = {
  // Login
  async login(credentials) {
    const response = await apiClient.post('/api/auth/login', credentials);
    if (response.data.token) {
      localStorage.setItem('authToken', response.data.token);
    }
    return response.data;
  },

  // Register
  async register(userData) {
    const response = await apiClient.post('/api/auth/register', userData);
    return response.data;
  },

  // Logout
  logout() {
    localStorage.removeItem('authToken');
  },

  // Get current user
  async getCurrentUser() {
    const response = await apiClient.get('/api/auth/me');
    return response.data;
  },
};
```

```javascript
// src/services/userService.js
import apiClient from '../config/api';

export const userService = {
  // Get user profile
  async getUserProfile(userId) {
    const response = await apiClient.get(`/api/users/${userId}`);
    return response.data;
  },

  // Update profile
  async updateProfile(userId, profileData) {
    const response = await apiClient.put(`/api/users/${userId}`, profileData);
    return response.data;
  },

  // Follow user
  async followUser(userId) {
    const response = await apiClient.post(`/api/users/${userId}/follow`);
    return response.data;
  },
};
```

```javascript
// src/services/feedService.js
import apiClient from '../config/api';

export const feedService = {
  // Get user feed
  async getFeed(page = 0, size = 20) {
    const response = await apiClient.get('/api/feed', {
      params: { page, size },
    });
    return response.data;
  },

  // Create post
  async createPost(postData) {
    const response = await apiClient.post('/api/feed/posts', postData);
    return response.data;
  },

  // Like post
  async likePost(postId) {
    const response = await apiClient.post(`/api/feed/posts/${postId}/like`);
    return response.data;
  },
};
```

#### 4. Example React Component

```javascript
// src/components/Login.jsx
import { useState } from 'react';
import { authService } from '../services/authService';

export default function Login() {
  const [credentials, setCredentials] = useState({ username: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const result = await authService.login(credentials);
      console.log('✅ Login successful:', result);
      // Redirect to dashboard or home
      window.location.href = '/dashboard';
    } catch (err) {
      console.error('❌ Login failed:', err);
      setError(err.response?.data?.message || 'Login failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-container">
      <h2>Login</h2>
      {error && <div className="error">{error}</div>}
      <form onSubmit={handleSubmit}>
        <input
          type="text"
          placeholder="Username"
          value={credentials.username}
          onChange={(e) => setCredentials({ ...credentials, username: e.target.value })}
          required
        />
        <input
          type="password"
          placeholder="Password"
          value={credentials.password}
          onChange={(e) => setCredentials({ ...credentials, password: e.target.value })}
          required
        />
        <button type="submit" disabled={loading}>
          {loading ? 'Logging in...' : 'Login'}
        </button>
      </form>
    </div>
  );
}
```

#### 5. Example Feed Component

```javascript
// src/components/Feed.jsx
import { useState, useEffect } from 'react';
import { feedService } from '../services/feedService';

export default function Feed() {
  const [posts, setPosts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadFeed();
  }, []);

  const loadFeed = async () => {
    try {
      const data = await feedService.getFeed(0, 20);
      setPosts(data.content || []);
      console.log('✅ Feed loaded:', data);
    } catch (err) {
      console.error('❌ Failed to load feed:', err);
      setError('Failed to load feed');
    } finally {
      setLoading(false);
    }
  };

  const handleLike = async (postId) => {
    try {
      await feedService.likePost(postId);
      console.log('✅ Post liked');
      loadFeed(); // Reload feed
    } catch (err) {
      console.error('❌ Failed to like post:', err);
    }
  };

  if (loading) return <div>Loading...</div>;
  if (error) return <div className="error">{error}</div>;

  return (
    <div className="feed">
      <h2>Your Feed</h2>
      {posts.map((post) => (
        <div key={post.id} className="post">
          <h3>{post.title}</h3>
          <p>{post.content}</p>
          <button onClick={() => handleLike(post.id)}>
            ❤️ {post.likesCount}
          </button>
        </div>
      ))}
    </div>
  );
}
```

---

### Option 2: Next.js (App Router)

#### 1. Create API Configuration

```typescript
// src/lib/api.ts
import axios from 'axios';

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080';

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  withCredentials: true,
});

// Request interceptor
apiClient.interceptors.request.use(
  (config) => {
    if (typeof window !== 'undefined') {
      const token = localStorage.getItem('authToken');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    }
    return config;
  },
  (error) => Promise.reject(error)
);

export default apiClient;
```

#### 2. Environment Variables

```bash
# .env.local
NEXT_PUBLIC_API_URL=http://localhost:8080
```

#### 3. Example API Route (Optional - for SSR)

```typescript
// app/api/feed/route.ts
import { NextResponse } from 'next/server';

export async function GET(request: Request) {
  try {
    // Call backend from Next.js server
    const response = await fetch('http://localhost:8080/api/feed', {
      headers: {
        'Content-Type': 'application/json',
        // Forward authorization header from client
        Authorization: request.headers.get('Authorization') || '',
      },
    });

    const data = await response.json();
    return NextResponse.json(data);
  } catch (error) {
    return NextResponse.json({ error: 'Failed to fetch feed' }, { status: 500 });
  }
}
```

#### 4. Example Client Component

```typescript
// app/components/FeedClient.tsx
'use client';

import { useState, useEffect } from 'react';
import apiClient from '@/lib/api';

interface Post {
  id: string;
  title: string;
  content: string;
  likesCount: number;
}

export default function FeedClient() {
  const [posts, setPosts] = useState<Post[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadFeed();
  }, []);

  const loadFeed = async () => {
    try {
      const response = await apiClient.get('/api/feed');
      setPosts(response.data.content || []);
    } catch (error) {
      console.error('Failed to load feed:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <div>Loading...</div>;

  return (
    <div className="space-y-4">
      {posts.map((post) => (
        <div key={post.id} className="border p-4 rounded">
          <h3 className="font-bold">{post.title}</h3>
          <p>{post.content}</p>
          <button className="mt-2">❤️ {post.likesCount}</button>
        </div>
      ))}
    </div>
  );
}
```

---

### Option 3: Plain JavaScript / HTML

```html
<!-- index.html -->
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Social App</title>
</head>
<body>
    <div id="app">
        <h1>Social Feed</h1>
        <div id="feed"></div>
    </div>

    <script>
        const API_BASE_URL = 'http://localhost:8080';

        // Fetch feed
        async function loadFeed() {
            try {
                const response = await fetch(`${API_BASE_URL}/api/feed`, {
                    headers: {
                        'Content-Type': 'application/json',
                        'Authorization': `Bearer ${localStorage.getItem('authToken')}`,
                    },
                });

                if (!response.ok) throw new Error('Failed to load feed');

                const data = await response.json();
                displayFeed(data.content);
                console.log('✅ Feed loaded successfully');
            } catch (error) {
                console.error('❌ Error:', error);
                document.getElementById('feed').innerHTML = 
                    '<p style="color: red;">Failed to load feed</p>';
            }
        }

        function displayFeed(posts) {
            const feedDiv = document.getElementById('feed');
            feedDiv.innerHTML = posts.map(post => `
                <div style="border: 1px solid #ccc; padding: 10px; margin: 10px 0;">
                    <h3>${post.title}</h3>
                    <p>${post.content}</p>
                    <button onclick="likePost('${post.id}')">❤️ ${post.likesCount}</button>
                </div>
            `).join('');
        }

        async function likePost(postId) {
            try {
                await fetch(`${API_BASE_URL}/api/feed/posts/${postId}/like`, {
                    method: 'POST',
                    headers: {
                        'Authorization': `Bearer ${localStorage.getItem('authToken')}`,
                    },
                });
                console.log('✅ Post liked');
                loadFeed(); // Reload
            } catch (error) {
                console.error('❌ Failed to like post:', error);
            }
        }

        // Load feed on page load
        loadFeed();
    </script>
</body>
</html>
```

---

## Testing Your Connection

### 1. Start Backend (in WSL2)

```bash
cd /home/srikanth/startup/social-backend
docker-compose up -d
```

### 2. Verify Services are Running

```bash
# Check all containers
docker-compose ps

# Check API Gateway health (from WSL)
curl http://localhost:8080/actuator/health

# Check Eureka dashboard (from WSL)
curl http://localhost:8761
```

### 3. Test from Windows

```powershell
# From Windows PowerShell
curl http://localhost:8080/actuator/health
curl http://localhost:8761
```

### 4. Test from Browser (Windows)

Open browser and navigate to:
- Eureka Dashboard: http://localhost:8761
- API Gateway Health: http://localhost:8080/actuator/health

### 5. Test from Frontend

```javascript
// In browser console (F12)
fetch('http://localhost:8080/actuator/health')
  .then(r => r.json())
  .then(data => console.log('✅ Backend connected:', data))
  .catch(e => console.error('❌ Connection failed:', e));
```

---

## Common API Endpoints

Based on your Spring Boot microservices architecture:

### Authentication (via API Gateway)

```javascript
// Login
POST http://localhost:8080/api/auth/login
Body: { "username": "user", "password": "pass" }

// Register
POST http://localhost:8080/api/auth/register
Body: { "username": "user", "email": "user@example.com", "password": "pass" }

// Get current user
GET http://localhost:8080/api/auth/me
Headers: Authorization: Bearer {token}
```

### User Service

```javascript
// Get user profile
GET http://localhost:8080/api/users/{userId}

// Update profile
PUT http://localhost:8080/api/users/{userId}
Body: { "bio": "...", "avatar": "..." }

// Follow user
POST http://localhost:8080/api/users/{userId}/follow

// Get followers
GET http://localhost:8080/api/users/{userId}/followers
```

### Feed Service

```javascript
// Get feed
GET http://localhost:8080/api/feed?page=0&size=20

// Create post
POST http://localhost:8080/api/feed/posts
Body: { "content": "...", "mediaUrls": [...] }

// Like post
POST http://localhost:8080/api/feed/posts/{postId}/like

// Comment on post
POST http://localhost:8080/api/feed/posts/{postId}/comments
Body: { "content": "..." }
```

### Media Service

```javascript
// Upload media
POST http://localhost:8080/api/media/upload
Body: FormData with file

// Get media
GET http://localhost:8080/api/media/{mediaId}
```

---

## CORS Configuration (Already Handled)

Your API Gateway should have CORS configured. If you encounter CORS issues, verify:

```yaml
# api-gateway/src/main/resources/application-docker.yml
spring:
  cloud:
    gateway:
      globalcors:
        corsConfigurations:
          '[/**]':
            allowedOrigins:
              - "http://localhost:3000"
              - "http://localhost:5173"
              - "http://localhost:3001"
            allowedMethods:
              - GET
              - POST
              - PUT
              - DELETE
              - OPTIONS
            allowedHeaders: "*"
            allowCredentials: true
```

Or add CORS configuration in your Gateway application:

```java
// api-gateway/src/main/java/com/social/gateway/config/CorsConfig.java
@Configuration
public class CorsConfig {
    @Bean
    public CorsWebFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOrigin("http://localhost:3000");
        config.addAllowedOrigin("http://localhost:5173");
        config.addAllowedOrigin("http://localhost:3001");
        config.addAllowedMethod("*");
        config.addAllowedHeader("*");
        config.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        
        return new CorsWebFilter(source);
    }
}
```

---

## Troubleshooting Checklist

### ❌ Cannot Connect to Backend

1. **Check Docker containers are running:**
   ```bash
   docker-compose ps
   ```

2. **Check from WSL first:**
   ```bash
   curl http://localhost:8080/actuator/health
   ```

3. **Check from Windows:**
   ```powershell
   curl http://localhost:8080/actuator/health
   ```

4. **Check Windows Firewall:**
   ```powershell
   # Run as Administrator
   New-NetFirewallRule -DisplayName "WSL" -Direction Inbound -InterfaceAlias "vEthernet (WSL)" -Action Allow
   ```

### ❌ CORS Errors

1. Check browser console for exact error
2. Verify CORS configuration in API Gateway
3. Ensure you're using `http://localhost:8080`, not IP address
4. Check credentials: `withCredentials: true` in axios config

### ❌ 401 Unauthorized

1. Check if token is being sent:
   ```javascript
   console.log('Token:', localStorage.getItem('authToken'));
   ```

2. Verify Authorization header format:
   ```
   Authorization: Bearer {token}
   ```

3. Check token expiration

### ❌ Network Error / Cannot Reach Server

1. Restart WSL:
   ```powershell
   wsl --shutdown
   wsl
   ```

2. Restart Docker containers:
   ```bash
   docker-compose restart
   ```

3. Check if port is listening:
   ```powershell
   netstat -ano | findstr :8080
   ```

---

## Development Workflow

### Daily Development

1. **Start Backend (in WSL):**
   ```bash
   cd /home/srikanth/startup/social-backend
   docker-compose up -d
   ```

2. **Start Frontend (in Windows):**
   ```bash
   cd your-frontend-project
   npm run dev
   ```

3. **Access:**
   - Frontend: http://localhost:5173 (Vite) or http://localhost:3000 (Next.js)
   - Backend API: http://localhost:8080
   - Eureka Dashboard: http://localhost:8761

### Stopping Services

```bash
# In WSL - Stop backend
docker-compose down

# In Windows - Stop frontend
# Press Ctrl+C in terminal
```

---

## Production Considerations

When deploying to production:

1. **Use Environment Variables:**
   ```javascript
   const API_URL = process.env.VITE_API_URL || 'http://localhost:8080';
   ```

2. **Use HTTPS:**
   ```javascript
   const API_URL = 'https://api.yourproduction.com';
   ```

3. **Remove `server.address=0.0.0.0` or use proper firewall rules**

4. **Implement proper JWT token refresh**

5. **Add rate limiting and security headers**

---

## Quick Reference Card

```
┌─────────────────────────────────────────────────────┐
│  Frontend (Windows) → Backend (WSL2 Docker)         │
├─────────────────────────────────────────────────────┤
│  API Gateway:     http://localhost:8080             │
│  Eureka Server:   http://localhost:8761             │
│  Auth Service:    http://localhost:8084             │
│  User Service:    http://localhost:8081             │
│  Media Service:   http://localhost:8082             │
│  Feed Service:    http://localhost:8083             │
│  MinIO Console:   http://localhost:9001             │
│  PostgreSQL:      localhost:5432, 5433, 5434        │
│  Redis:           localhost:6379                     │
└─────────────────────────────────────────────────────┘

✅ Always use http://localhost:{port} from Windows
✅ Never use WSL IP address (it changes)
✅ Ensure server.address=0.0.0.0 in all services
✅ Ports must be published in docker-compose.yml
```

---

## Next Steps

1. ✅ Backend configured with `server.address=0.0.0.0`
2. ✅ Docker Compose exposes all necessary ports
3. 🔲 Choose your frontend framework (React/Vite/Next.js)
4. 🔲 Copy the appropriate API configuration from above
5. 🔲 Test connection using the verification steps
6. 🔲 Build your UI components using the service examples

**You're all set!** Your backend is now accessible from Windows at `http://localhost:8080` 🎉


