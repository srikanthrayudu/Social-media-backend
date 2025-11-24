# AI Agent Quick Reference - Frontend Authentication
## Ultra-Concise Integration Guide

> **For AI Agent Use Only - November 24, 2025**

---

## ✅ CONNECTION STATUS: VERIFIED

- **API Gateway:** `http://localhost:8080` ✅ Connected
- **Auth Service:** Accessible via gateway at `/api/auth/**` ✅
- **JWT Secret:** Synchronized between gateway and auth-service ✅

---

## 🔗 BASE CONFIGURATION

```typescript
const API_BASE_URL = 'http://localhost:8080';

const headers = {
  'Content-Type': 'application/json',
  'Authorization': `Bearer ${localStorage.getItem('authToken')}` // For protected routes
};
```

---

## 📋 ALL ENDPOINTS

### Authentication (Public - No Token Required)

| Endpoint | Method | Request | Response | Notes |
|----------|--------|---------|----------|-------|
| `/api/auth/register` | POST | `{username, email, password}` | `{id, username, email}` | 201 on success |
| `/api/auth/login` | POST | `{identifier, password}` | `{token, userId?}` | identifier = username OR email |
| `/api/auth/forgot-password` | POST | `{email}` | `{status: "ok"}` | Always returns ok |
| `/api/auth/reset-password` | POST | `{token, newPassword}` | `{status: "ok"}` | Token from email |
| `/api/auth/verify-email` | GET | Query: `?token=xxx` | Redirect to `/index.html?emailVerified=1` | - |
| `/api/auth/resend-verification` | POST | `{email}` | `{status: "ok"}` | - |

### Protected Endpoints (Require Token)

| Endpoint | Method | Request | Response |
|----------|--------|---------|----------|
| `/api/auth/me` | GET | - | `{id, username, email}` |

### WebAuthn / Passkey

| Endpoint | Method | Request | Response |
|----------|--------|---------|----------|
| `/api/webauthn/register/options` | POST | `{username, email}` | WebAuthn options |
| `/api/webauthn/register/complete` | POST | `{username, email, attestationResponse}` | `{status: "ok"}` |
| `/api/webauthn/authenticate/options` | POST | `{username, email}` | WebAuthn options |
| `/api/webauthn/authenticate/complete` | POST | `{username, email, assertionResponse}` | `{token, userId}` |

---

## 🔑 PASSWORD REQUIREMENTS

- **Length:** 8-128 characters
- **Must contain:** 
  - 1+ uppercase letter
  - 1+ lowercase letter
  - 1+ digit
  - 1+ special char: `!@#$%^&*()_+-=[]{}|;:,.<>?`

---

## ⚠️ ERROR RESPONSES

All errors follow this format:
```json
{
  "timestamp": "ISO 8601",
  "status": 400,
  "error": "error_code",
  "path": "/api/auth/...",
  "details"?: {...}
}
```

**Common Errors:**

| Status | Error Code | Action |
|--------|------------|--------|
| 400 | `validation_failed` | Show field errors from `details.fields` |
| 401 | `Unauthorized` | Clear token, redirect to login |
| 403 | `email_not_verified` | Show "verify email" message |
| 409 | `User already exists` | Show "user exists" error |

---

## 📦 TYPESCRIPT INTERFACES

```typescript
// Requests
interface RegisterRequest {
  username: string;
  email: string;
  password: string;
}

interface LoginRequest {
  identifier: string; // username OR email
  password: string;
}

// Responses
interface LoginResponse {
  token: string;
  userId?: number;
}

interface CurrentUser {
  id: string;
  username: string;
  email: string;
}

interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  path: string;
  details?: any;
}
```

---

## 🚀 MINIMAL IMPLEMENTATION

### 1. Auth Service

```typescript
// authService.ts
const API = 'http://localhost:8080';

export const authService = {
  async register(data: RegisterRequest) {
    const res = await fetch(`${API}/api/auth/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });
    if (!res.ok) throw new Error((await res.json()).error);
    return res.json();
  },

  async login(data: LoginRequest) {
    const res = await fetch(`${API}/api/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });
    if (!res.ok) throw new Error((await res.json()).error);
    const { token, userId } = await res.json();
    localStorage.setItem('authToken', token);
    if (userId) localStorage.setItem('userId', String(userId));
    return { token, userId };
  },

  async getCurrentUser() {
    const token = localStorage.getItem('authToken');
    const res = await fetch(`${API}/api/auth/me`, {
      headers: { 'Authorization': `Bearer ${token}` }
    });
    if (!res.ok) {
      localStorage.removeItem('authToken');
      throw new Error('Unauthorized');
    }
    return res.json();
  },

  logout() {
    localStorage.removeItem('authToken');
    localStorage.removeItem('userId');
  }
};
```

### 2. Auth Context

```typescript
// AuthContext.tsx
import { createContext, useContext, useState, useEffect } from 'react';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('authToken');
    if (token) {
      authService.getCurrentUser()
        .then(setUser)
        .catch(() => authService.logout())
        .finally(() => setLoading(false));
    } else {
      setLoading(false);
    }
  }, []);

  const login = async (data: LoginRequest) => {
    await authService.login(data);
    const user = await authService.getCurrentUser();
    setUser(user);
  };

  const logout = () => {
    authService.logout();
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, logout, loading }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
```

### 3. Protected Route

```typescript
// ProtectedRoute.tsx
import { Navigate } from 'react-router-dom';
import { useAuth } from './AuthContext';

export function ProtectedRoute({ children }) {
  const { user, loading } = useAuth();
  
  if (loading) return <div>Loading...</div>;
  if (!user) return <Navigate to="/login" replace />;
  
  return children;
}
```

### 4. Login Component

```typescript
// LoginPage.tsx
import { useState } from 'react';
import { useAuth } from './AuthContext';
import { useNavigate } from 'react-router-dom';

export function LoginPage() {
  const [identifier, setIdentifier] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await login({ identifier, password });
      navigate('/dashboard');
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      {error && <div className="error">{error}</div>}
      <input
        type="text"
        value={identifier}
        onChange={(e) => setIdentifier(e.target.value)}
        placeholder="Username or email"
        required
      />
      <input
        type="password"
        value={password}
        onChange={(e) => setPassword(e.target.value)}
        placeholder="Password"
        required
      />
      <button type="submit">Login</button>
    </form>
  );
}
```

---

## 🎯 FORM FIELDS SPECIFICATION

### Registration Form
- **Username:** `<input type="text" required minlength="3" maxlength="50" />`
- **Email:** `<input type="email" required />`
- **Password:** `<input type="password" required minlength="8" />`
- **Confirm Password:** `<input type="password" required />`

### Login Form
- **Username/Email:** `<input type="text" required />`
- **Password:** `<input type="password" required />`

### Forgot Password Form
- **Email:** `<input type="email" required />`

### Reset Password Form
- **New Password:** `<input type="password" required minlength="8" />`
- **Confirm Password:** `<input type="password" required />`

---

## 🔧 AXIOS SETUP (Alternative)

```typescript
import axios from 'axios';

export const api = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 30000,
});

// Add token to requests
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('authToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Handle 401 errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('authToken');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Usage
const { data } = await api.post('/api/auth/login', { identifier, password });
```

---

## ✅ TESTING COMMANDS

```bash
# Test registration
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","email":"test@ex.com","password":"Test@123"}'

# Test login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"test","password":"Test@123"}'

# Test /me endpoint
curl http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer YOUR_TOKEN"
```

---

## 📊 VALIDATION RULES

```typescript
// Client-side validation
const validation = {
  username: (v) => /^[a-zA-Z0-9_]{3,50}$/.test(v),
  email: (v) => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v),
  password: (v) => {
    return v.length >= 8 &&
           /[A-Z]/.test(v) &&
           /[a-z]/.test(v) &&
           /[0-9]/.test(v) &&
           /[!@#$%^&*()_+\-=\[\]{}|;:,.<>?]/.test(v);
  }
};
```

---

## 🚨 IMPORTANT NOTES

1. **Always use API Gateway port 8080**, never directly access auth-service port 8084
2. **Store JWT token** in localStorage after login
3. **Include Authorization header** for protected routes: `Bearer <token>`
4. **Handle 401 errors** by clearing token and redirecting to login
5. **Email verification** is optional (config: `auth.email-verification.enforce-login`)
6. **Account lockout** after 5 failed login attempts (30 min lockout)
7. **Token expiration** is 24 hours by default
8. **CORS is enabled** for all origins (configure for production)

---

## 📁 FILES TO CREATE

1. `src/services/authService.ts` - API calls
2. `src/contexts/AuthContext.tsx` - Auth state management
3. `src/components/ProtectedRoute.tsx` - Route protection
4. `src/pages/LoginPage.tsx` - Login UI
5. `src/pages/RegisterPage.tsx` - Registration UI
6. `src/pages/ForgotPasswordPage.tsx` - Forgot password UI
7. `src/pages/ResetPasswordPage.tsx` - Reset password UI

---

## 🎨 RECOMMENDED LIBRARIES

- **Router:** react-router-dom
- **HTTP:** axios or native fetch
- **Forms:** react-hook-form
- **Validation:** zod or yup
- **UI:** Material-UI, Ant Design, or Tailwind CSS

---

## ✨ BONUS: Password Strength Indicator

```typescript
function getPasswordStrength(password: string): number {
  let strength = 0;
  if (password.length >= 8) strength++;
  if (password.length >= 12) strength++;
  if (/[A-Z]/.test(password)) strength++;
  if (/[a-z]/.test(password)) strength++;
  if (/[0-9]/.test(password)) strength++;
  if (/[!@#$%^&*]/.test(password)) strength++;
  return Math.min(strength, 5); // 0-5 scale
}

// Usage in component
const strength = getPasswordStrength(password);
const labels = ['Very Weak', 'Weak', 'Fair', 'Good', 'Strong', 'Very Strong'];
<div className={`strength-${strength}`}>{labels[strength]}</div>
```

---

**END OF QUICK REFERENCE**

For complete details, see: `/docs/FRONTEND_AUTH_INTEGRATION_COMPLETE.md`

