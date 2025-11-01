# 🚀 Quick Start - React Frontend with Feature-Sliced Design

## Instant Setup (5 Minutes) - FSD Architecture

This guide sets up a React frontend using **Feature-Sliced Design (FSD)**, a modern DDD-inspired architecture for frontend applications.

### Step 1: Create React App
```bash
# Using Vite (Recommended - Faster)
npm create vite@latest social-media-frontend -- --template react-ts
cd social-media-frontend

# OR using Create React App
npx create-react-app social-media-frontend --template typescript
cd social-media-frontend
```

### Step 2: Install Dependencies
```bash
npm install axios react-router-dom zustand
npm install -D @types/node
```

### Step 3: Create FSD File Structure
```bash
# Windows Command Prompt
mkdir src\app src\app\providers src\app\routes src\app\styles
mkdir src\pages src\pages\feed src\pages\feed\ui
mkdir src\widgets src\widgets\feed-list src\widgets\feed-list\ui src\widgets\feed-list\model
mkdir src\features src\features\auth src\features\auth\login src\features\auth\login\ui src\features\auth\login\model
mkdir src\entities src\entities\user src\entities\user\model src\entities\user\api src\entities\user\ui
mkdir src\entities\reel src\entities\reel\model src\entities\reel\api src\entities\reel\ui
mkdir src\shared src\shared\api src\shared\api\base
mkdir src\shared\ui src\shared\ui\button src\shared\ui\input
mkdir src\shared\lib src\shared\lib\storage
mkdir src\shared\config src\shared\hooks

# PowerShell (alternative)
# New-Item -ItemType Directory -Path src/app, src/pages, src/widgets, src/features, src/entities, src/shared -Force
```

### Step 4: Configure Path Aliases

#### 📄 `vite.config.ts` (for Vite)
```typescript
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import path from 'path';

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
      '@app': path.resolve(__dirname, './src/app'),
      '@pages': path.resolve(__dirname, './src/pages'),
      '@widgets': path.resolve(__dirname, './src/widgets'),
      '@features': path.resolve(__dirname, './src/features'),
      '@entities': path.resolve(__dirname, './src/entities'),
      '@shared': path.resolve(__dirname, './src/shared'),
    },
  },
});
```

#### 📄 `tsconfig.json`
```json
{
  "compilerOptions": {
    "target": "ES2020",
    "useDefineForClassFields": true,
    "lib": ["ES2020", "DOM", "DOM.Iterable"],
    "module": "ESNext",
    "skipLibCheck": true,
    "moduleResolution": "bundler",
    "allowImportingTsExtensions": true,
    "resolveJsonModule": true,
    "isolatedModules": true,
    "noEmit": true,
    "jsx": "react-jsx",
    "strict": true,
    "noUnusedLocals": true,
    "noUnusedParameters": true,
    "noFallthroughCasesInSwitch": true,
    "baseUrl": ".",
    "paths": {
      "@/*": ["./src/*"],
      "@app/*": ["./src/app/*"],
      "@pages/*": ["./src/pages/*"],
      "@widgets/*": ["./src/widgets/*"],
      "@features/*": ["./src/features/*"],
      "@entities/*": ["./src/entities/*"],
      "@shared/*": ["./src/shared/*"]
    }
  },
  "include": ["src"],
  "references": [{ "path": "./tsconfig.node.json" }]
}
```

---

## 📁 FSD Layer-by-Layer Implementation

### 🟣 Layer 6: Shared (Build from bottom-up)

#### 📄 `src/shared/config/index.ts`
```typescript
export const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

export const ROUTES = {
  HOME: '/',
  LOGIN: '/login',
  REGISTER: '/register',
  FEED: '/feed',
  PROFILE: '/profile/:id',
  UPLOAD: '/upload',
} as const;
```

#### 📄 `src/shared/api/base/api-client.ts`
```typescript
import axios from 'axios';
import { API_BASE_URL } from '@shared/config';

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' },
});

// Request interceptor
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);
```

#### 📄 `src/shared/lib/storage/token-storage.ts`
```typescript
const TOKEN_KEY = 'token';
const USER_ID_KEY = 'userId';

export const tokenStorage = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (token: string) => localStorage.setItem(TOKEN_KEY, token),
  remove: () => localStorage.removeItem(TOKEN_KEY),
  exists: () => !!localStorage.getItem(TOKEN_KEY),
};

export const userIdStorage = {
  get: () => localStorage.getItem(USER_ID_KEY),
  set: (userId: string) => localStorage.setItem(USER_ID_KEY, userId),
  remove: () => localStorage.removeItem(USER_ID_KEY),
};
```

#### 📄 `src/shared/ui/button/Button.tsx`
```typescript
import { ReactNode, ButtonHTMLAttributes } from 'react';
import './Button.css';

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'primary' | 'secondary' | 'ghost';
  children: ReactNode;
}

export const Button = ({ 
  variant = 'primary', 
  children, 
  className = '',
  ...props 
}: ButtonProps) => {
  return (
    <button 
      className={`btn btn--${variant} ${className}`}
      {...props}
    >
      {children}
    </button>
  );
};
```

#### 📄 `src/shared/ui/button/Button.css`
```css
.btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: 0.5rem;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn--primary {
  background: #3b82f6;
  color: white;
}

.btn--primary:hover {
  background: #2563eb;
}

.btn--secondary {
  background: #6b7280;
  color: white;
}

.btn--ghost {
  background: transparent;
  border: 1px solid #d1d5db;
}
```

#### 📄 `src/shared/hooks/use-debounce.ts`
```typescript
import { useState, useEffect } from 'react';

export const useDebounce = <T>(value: T, delay: number = 500): T => {
  const [debouncedValue, setDebouncedValue] = useState<T>(value);

  useEffect(() => {
    const handler = setTimeout(() => setDebouncedValue(value), delay);
    return () => clearTimeout(handler);
  }, [value, delay]);

  return debouncedValue;
};
```

---

### 🔵 Layer 5: Entities

#### 📄 `src/entities/user/model/types.ts`
```typescript
export interface User {
  id: string;
  username: string;
  email: string;
  avatar?: string;
  bio?: string;
}
```

#### 📄 `src/entities/user/api/user-api.ts`
```typescript
import { apiClient } from '@shared/api/base/api-client';
import type { User } from '../model/types';

export const userApi = {
  getProfile: async (userId: string): Promise<User> => {
    const response = await apiClient.get(`/users/${userId}`);
    return response.data;
  },

  updateProfile: async (userId: string, data: Partial<User>): Promise<User> => {
    const response = await apiClient.put(`/users/${userId}`, data);
    return response.data;
  },
};
```

#### 📄 `src/entities/user/index.ts`
```typescript
export { userApi } from './api/user-api';
export type { User } from './model/types';
```

#### 📄 `src/entities/reel/model/types.ts`
```typescript
export interface Reel {
  id: string;
  userId: string;
  videoUrl: string;
  thumbnailUrl?: string;
  caption?: string;
  category?: string;
  duration?: number;
  views: number;
  likes: number;
  createdAt: string;
}
```

#### 📄 `src/entities/reel/api/reel-api.ts`
```typescript
import { apiClient } from '@shared/api/base/api-client';
import type { Reel } from '../model/types';

export const reelApi = {
  upload: async (formData: FormData): Promise<Reel> => {
    const response = await apiClient.post('/media/reels', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return response.data;
  },

  getFeed: async (userId: string, count: number = 20): Promise<Reel[]> => {
    const response = await apiClient.get('/feed', {
      params: { userId, count },
    });
    return response.data;
  },

  postInteraction: async (reelId: string, type: string) => {
    const response = await apiClient.post('/feed/interactions', {
      reelId,
      interactionType: type,
    });
    return response.data;
  },
};
```

#### 📄 `src/entities/reel/index.ts`
```typescript
export { reelApi } from './api/reel-api';
export type { Reel } from './model/types';
```

---

### 🟢 Layer 4: Features

#### 📄 `src/features/auth/login/model/use-login.ts`
```typescript
import { useState } from 'react';
import { apiClient } from '@shared/api/base/api-client';
import { tokenStorage, userIdStorage } from '@shared/lib/storage/token-storage';

export const useLogin = () => {
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const login = async (username: string, password: string) => {
    setIsLoading(true);
    setError(null);
    
    try {
      const response = await apiClient.post('/auth/login', { 
        username, 
        password 
      });
      
      const { token, userId } = response.data;
      tokenStorage.set(token);
      userIdStorage.set(userId);
      
      return true;
    } catch (err: any) {
      setError(err.response?.data?.message || 'Login failed');
      return false;
    } finally {
      setIsLoading(false);
    }
  };

  return { login, isLoading, error };
};
```

#### 📄 `src/features/auth/login/ui/LoginForm.tsx`
```typescript
import { useState, FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { Button } from '@shared/ui/button/Button';
import { useLogin } from '../model/use-login';
import './LoginForm.css';

export const LoginForm = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const { login, isLoading, error } = useLogin();
  const navigate = useNavigate();

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    const success = await login(username, password);
    if (success) {
      navigate('/feed');
    }
  };

  return (
    <form className="login-form" onSubmit={handleSubmit}>
      <h2>Login</h2>
      
      {error && <div className="login-form__error">{error}</div>}
      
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
      
      <Button type="submit" disabled={isLoading}>
        {isLoading ? 'Logging in...' : 'Login'}
      </Button>
    </form>
  );
};
```

#### 📄 `src/features/auth/login/index.ts`
```typescript
export { LoginForm } from './ui/LoginForm';
export { useLogin } from './model/use-login';
```

---

### 🟡 Layer 3: Widgets

#### 📄 `src/widgets/feed-list/model/use-infinite-feed.ts`
```typescript
import { useState, useEffect } from 'react';
import { reelApi } from '@entities/reel';
import type { Reel } from '@entities/reel';

export const useInfiniteFeed = (userId: string) => {
  const [reels, setReels] = useState<Reel[]>([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    loadFeed();
  }, [userId]);

  const loadFeed = async () => {
    setIsLoading(true);
    try {
      const data = await reelApi.getFeed(userId, 20);
      setReels(data);
    } catch (err: any) {
      setError(err.message || 'Failed to load feed');
    } finally {
      setIsLoading(false);
    }
  };

  return { reels, isLoading, error, reload: loadFeed };
};
```

#### 📄 `src/widgets/feed-list/ui/FeedList.tsx`
```typescript
import { useInfiniteFeed } from '../model/use-infinite-feed';
import './FeedList.css';

interface FeedListProps {
  userId: string;
}

export const FeedList = ({ userId }: FeedListProps) => {
  const { reels, isLoading, error } = useInfiniteFeed(userId);

  if (isLoading) return <div>Loading feed...</div>;
  if (error) return <div>Error: {error}</div>;

  return (
    <div className="feed-list">
      {reels.map((reel) => (
        <div key={reel.id} className="feed-list__item">
          <video 
            src={reel.videoUrl} 
            controls 
            poster={reel.thumbnailUrl}
          />
          <div className="feed-list__info">
            <h3>{reel.caption}</h3>
            <p>{reel.views} views • {reel.likes} likes</p>
          </div>
        </div>
      ))}
    </div>
  );
};
```

#### 📄 `src/widgets/feed-list/index.ts`
```typescript
export { FeedList } from './ui/FeedList';
```

---

### 🟠 Layer 2: Pages

#### 📄 `src/pages/feed/ui/FeedPage.tsx`
```typescript
import { FeedList } from '@widgets/feed-list';
import { userIdStorage } from '@shared/lib/storage/token-storage';
import './FeedPage.css';

export const FeedPage = () => {
  const userId = userIdStorage.get() || '';

  return (
    <div className="feed-page">
      <header className="feed-page__header">
        <h1>Your Feed</h1>
      </header>
      <main className="feed-page__content">
        <FeedList userId={userId} />
      </main>
    </div>
  );
};
```

#### 📄 `src/pages/feed/index.ts`
```typescript
export { FeedPage } from './ui/FeedPage';
```

---

### 🔴 Layer 1: App

#### 📄 `src/app/routes/index.tsx`
```typescript
import { createBrowserRouter } from 'react-router-dom';
import { FeedPage } from '@pages/feed';
import { LoginForm } from '@features/auth/login';

export const router = createBrowserRouter([
  {
    path: '/',
    element: <div>Home</div>,
  },
  {
    path: '/login',
    element: <LoginForm />,
  },
  {
    path: '/feed',
    element: <FeedPage />,
  },
]);
```

#### 📄 `src/app/index.tsx`
```typescript
import { RouterProvider } from 'react-router-dom';
import { router } from './routes';
import './styles/index.css';

export const App = () => {
  return <RouterProvider router={router} />;
};
```

#### 📄 `src/main.tsx`
```typescript
import React from 'react';
import ReactDOM from 'react-dom/client';
import { App } from './app';

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>
);
```

---

## 🚀 Running the Application
  },
  
  postInteraction: async (userId, reelId, interactionType) => {
    const response = await apiClient.post('/feed/interaction', {
      userId, reelId, interactionType
    });
    return response.data;
  },
};

export default feedService;
```

#### 📄 `src/components/Login.jsx`
```jsx
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import authService from '../services/authService';

const Login = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await authService.login(username, password);
      navigate('/feed');
    } catch (err) {
      setError('Login failed. Please check your credentials.');
    }
  };

  return (
    <div style={{ padding: '20px', maxWidth: '400px', margin: '50px auto' }}>
      <h2>Login</h2>
      <form onSubmit={handleSubmit}>
        <input
          type="text"
          placeholder="Username"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          style={{ width: '100%', padding: '10px', margin: '10px 0' }}
          required
        />
        <input
          type="password"
          placeholder="Password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          style={{ width: '100%', padding: '10px', margin: '10px 0' }}
          required
        />
        {error && <div style={{ color: 'red' }}>{error}</div>}
        <button type="submit" style={{ width: '100%', padding: '10px', margin: '10px 0' }}>
          Login
        </button>
      </form>
    </div>
  );
};

export default Login;
```

#### 📄 `src/components/Feed.jsx`
```jsx
import React, { useState, useEffect } from 'react';
import feedService from '../services/feedService';
import authService from '../services/authService';

const Feed = () => {
  const [reels, setReels] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadFeed();
  }, []);

  const loadFeed = async () => {
    try {
      const userId = authService.getUserId();
      const data = await feedService.getFeed(userId, 20);
      setReels(data);
    } catch (err) {
      setError('Failed to load feed');
    } finally {
      setLoading(false);
    }
  };

  const handleLike = async (reelId) => {
    try {
      const userId = authService.getUserId();
      await feedService.postInteraction(userId, reelId, 'LIKE');
      setReels(reels.map(r => r.id === reelId ? { ...r, likes: r.likes + 1 } : r));
    } catch (err) {
      console.error('Failed to like');
    }
  };

  if (loading) return <div style={{ padding: '20px' }}>Loading...</div>;
  if (error) return <div style={{ padding: '20px', color: 'red' }}>{error}</div>;

  return (
    <div style={{ padding: '20px' }}>
      <h2>Your Feed</h2>
      {reels.map(reel => (
        <div key={reel.id} style={{ border: '1px solid #ccc', padding: '15px', margin: '10px 0' }}>
          <h3>{reel.title}</h3>
          <p>{reel.description}</p>
          <video
            src={`http://localhost:9000/my-media-bucket/${reel.videoUrl}`}
            poster={`http://localhost:9000/my-media-bucket/${reel.thumbnailUrl}`}
            controls
            style={{ width: '100%', maxWidth: '500px' }}
          />
          <div style={{ marginTop: '10px' }}>
            <span>👁️ {reel.views} </span>
            <span>❤️ {reel.likes} </span>
            <span>🔄 {reel.shares} </span>
            <span>📊 {reel.score?.toFixed(2)}</span>
          </div>
          <button onClick={() => handleLike(reel.id)} style={{ marginTop: '10px' }}>
            Like
          </button>
        </div>
      ))}
    </div>
  );
};

export default Feed;
```

#### 📄 `src/App.jsx`
```jsx
import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Login from './components/Login';
import Feed from './components/Feed';
import authService from './services/authService';

const ProtectedRoute = ({ children }) => {
  return authService.isAuthenticated() ? children : <Navigate to="/login" />;
};

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/feed" element={<ProtectedRoute><Feed /></ProtectedRoute>} />
        <Route path="/" element={<Navigate to="/feed" />} />
      </Routes>
    </Router>
  );
}

export default App;
```

### Step 5: Start Backend
```bash
# In backend directory
cd C:\Users\srika\Desktop\sp\social-full\social-backend
start-docker.bat
```

### Step 6: Start Frontend
```bash
# In frontend directory
npm run dev  # for Vite
# OR
npm start    # for Create React App
```

### Step 7: Test
1. Open http://localhost:3000 (or http://localhost:5173 for Vite)
2. Login with existing user or register new one
3. View personalized feed

---

## 🎯 Test Data (Create via Postman)

### Register Test User
```bash
POST http://localhost:8080/auth/register
Content-Type: application/json

{
  "username": "testuser",
  "email": "test@example.com",
  "password": "Test123!",
  "firstName": "Test",
  "lastName": "User"
}
```

### Set User Preferences
```bash
POST http://localhost:8080/user/1/categories
Content-Type: application/json

["TECH", "MUSIC", "COMEDY"]
```

---

## ✅ Quick Verification

Test if backend is ready:
```javascript
// In browser console
fetch('http://localhost:8080/actuator/health')
  .then(r => r.json())
  .then(d => console.log('✅ Backend ready:', d))
  .catch(e => console.error('❌ Backend not ready:', e));
```

---

## 📦 Package.json (Reference)

```json
{
  "name": "social-media-frontend",
  "version": "0.1.0",
  "private": true,
  "dependencies": {
    "react": "^18.2.0",
    "react-dom": "^18.2.0",
    "react-router-dom": "^6.20.0",
    "axios": "^1.6.2"
  },
  "scripts": {
    "dev": "vite",
    "build": "vite build",
    "preview": "vite preview"
  }
}
```

---

## 🐛 Common Issues

**1. CORS Error**
- Backend needs CORS configured for `http://localhost:3000` or `http://localhost:5173`
- Check `api-gateway/src/main/resources/application.yml`

**2. "Network Error"**
- Ensure backend is running: `start-docker.bat`
- Check API Gateway: `http://localhost:8080/actuator/health`

**3. "401 Unauthorized"**
- Clear localStorage and login again
- Check token is being sent in headers

---

## 🎨 Next Steps

1. **Add Video Upload**: See [FRONTEND_INTEGRATION_GUIDE.md](FRONTEND_INTEGRATION_GUIDE.md) - VideoUpload component
2. **Add Styling**: Install Material-UI or TailwindCSS
3. **Add User Profile**: Implement profile page
4. **Add Navigation**: Create header with navigation links
5. **Add Registration**: Create Register component

---

## 📚 Full Documentation

For complete implementation details, see:
- [FRONTEND_INTEGRATION_GUIDE.md](FRONTEND_INTEGRATION_GUIDE.md) - Complete guide with all components

---

**Ready to build! 🚀**

