# Frontend Authentication Integration Guide
## Complete Reference for AI Agent Integration

> **Last Updated:** November 24, 2025  
> **Status:** Auth-Service ✅ Connected to API Gateway  
> **Base URL:** `http://localhost:8080` (API Gateway)

---

## 📌 Connection Status Verification

### ✅ Auth-Service to API-Gateway Connection

The auth-service is properly configured to work with the API Gateway:

**Configuration Details:**
- **Auth Service Port:** 8084 (internal service)
- **API Gateway Port:** 8080 (frontend access point)
- **Gateway Route:** `/api/auth/**` → `lb://auth-service` (load-balanced)
- **WebAuthn Route:** `/api/webauthn/**` → `lb://auth-service`
- **Service Discovery:** Eureka Server at port 8761
- **JWT Secret:** Shared between auth-service and API gateway (synchronized)

**How It Works:**
1. Frontend sends request to: `http://localhost:8080/api/auth/*`
2. API Gateway receives request at port 8080
3. Gateway routes to auth-service via Eureka discovery using `lb://auth-service`
4. Auth-service processes request on port 8084
5. Response flows back through gateway to frontend

---

## 🔐 Authentication Endpoints

### Base URL for All Requests
```typescript
const API_BASE_URL = 'http://localhost:8080'; // API Gateway
```

---

## 📋 Complete API Reference

### 1. User Registration

**Endpoint:** `POST /api/auth/register`

**Request Headers:**
```typescript
{
  'Content-Type': 'application/json'
}
```

**Request Body:**
```typescript
interface RegisterRequest {
  username: string;    // Required, 3-50 chars
  email: string;       // Required, valid email format
  password: string;    // Required, min 8 chars, complexity requirements
}
```

**Password Requirements:**
- Minimum 8 characters, maximum 128 characters
- Must contain at least one uppercase letter
- Must contain at least one lowercase letter
- Must contain at least one digit
- Must contain at least one special character from: `!@#$%^&*()_+-=[]{}|;:,.<>?`

**Success Response (201 Created):**
```typescript
{
  "id": "string",
  "username": "string",
  "email": "string"
}
```

**Error Responses:**

**409 Conflict** - User already exists:
```json
{
  "timestamp": "2025-11-24T10:30:00.000Z",
  "status": 409,
  "error": "User already exists",
  "path": "/api/auth/register"
}
```

**400 Bad Request** - Validation failed:
```json
{
  "timestamp": "2025-11-24T10:30:00.000Z",
  "status": 400,
  "error": "validation_failed",
  "path": "/api/auth/register",
  "details": {
    "fields": {
      "password": ["must meet complexity requirements"],
      "email": ["must be a well-formed email address"]
    }
  }
}
```

**Frontend Form Fields:**
- **Username** (text input)
  - Validation: Required, 3-50 characters, alphanumeric + underscore
  - Placeholder: "Enter username"
  
- **Email** (email input)
  - Validation: Required, valid email format
  - Placeholder: "user@example.com"
  
- **Password** (password input)
  - Validation: Required, min 8 chars, complexity rules
  - Show password strength indicator
  - Placeholder: "Create a strong password"
  
- **Confirm Password** (password input)
  - Validation: Must match password field
  - Placeholder: "Re-enter your password"

**Example Implementation:**
```typescript
async function register(data: RegisterRequest): Promise<RegisterResponse> {
  const response = await fetch(`${API_BASE_URL}/api/auth/register`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data)
  });
  
  if (!response.ok) {
    const error = await response.json();
    throw new Error(error.error || 'Registration failed');
  }
  
  return response.json();
}
```

---

### 2. User Login

**Endpoint:** `POST /api/auth/login`

**Request Headers:**
```typescript
{
  'Content-Type': 'application/json',
  'User-Agent'?: string  // Optional, for audit logging
}
```

**Request Body:**
```typescript
interface LoginRequest {
  identifier: string;   // Username OR email (accepts both)
  password: string;     // User's password
}
```

**Success Response (200 OK):**
```typescript
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",  // JWT token
  "userId"?: number  // Optional, only if auth user exists
}
```

**Error Responses:**

**401 Unauthorized** - Invalid credentials or account locked:
```json
{
  "timestamp": "2025-11-24T10:30:00.000Z",
  "status": 401,
  "error": "Invalid credentials",
  "path": "/api/auth/login"
}
```

**403 Forbidden** - Email not verified (if enforcement enabled):
```json
{
  "timestamp": "2025-11-24T10:30:00.000Z",
  "status": 403,
  "error": "email_not_verified",
  "path": "/api/auth/login"
}
```

**Account Lockout Policy:**
- Maximum failed attempts: 5
- Lockout duration: 30 minutes
- Counter resets on successful login

**Frontend Form Fields:**
- **Username/Email** (text input)
  - Validation: Required
  - Placeholder: "Username or email"
  - Accepts both username and email format
  
- **Password** (password input)
  - Validation: Required
  - Placeholder: "Enter your password"
  
- **Remember Me** (checkbox, optional)
  - Stores token in localStorage vs sessionStorage

**Example Implementation:**
```typescript
async function login(data: LoginRequest): Promise<LoginResponse> {
  const response = await fetch(`${API_BASE_URL}/api/auth/login`, {
    method: 'POST',
    headers: { 
      'Content-Type': 'application/json',
      'User-Agent': navigator.userAgent
    },
    body: JSON.stringify(data)
  });
  
  if (!response.ok) {
    const error = await response.json();
    if (error.status === 403 && error.error === 'email_not_verified') {
      throw new Error('Please verify your email before logging in');
    }
    throw new Error('Invalid credentials');
  }
  
  const result = await response.json();
  
  // Store token for future requests
  localStorage.setItem('authToken', result.token);
  if (result.userId) {
    localStorage.setItem('userId', result.userId.toString());
  }
  
  return result;
}
```

---

### 3. Get Current User

**Endpoint:** `GET /api/auth/me`

**Request Headers:**
```typescript
{
  'Authorization': 'Bearer <token>'  // JWT token from login
}
```

**Success Response (200 OK):**
```typescript
{
  "id": "string",
  "username": "string",
  "email": "string"
}
```

**Error Responses:**

**401 Unauthorized** - Missing or invalid token:
```json
{
  "timestamp": "2025-11-24T10:30:00.000Z",
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/auth/me"
}
```

**404 Not Found** - User not found:
```json
{
  "timestamp": "2025-11-24T10:30:00.000Z",
  "status": 404,
  "error": "Not Found",
  "path": "/api/auth/me"
}
```

**Example Implementation:**
```typescript
async function getCurrentUser(): Promise<CurrentUser> {
  const token = localStorage.getItem('authToken');
  if (!token) {
    throw new Error('Not authenticated');
  }
  
  const response = await fetch(`${API_BASE_URL}/api/auth/me`, {
    headers: { 'Authorization': `Bearer ${token}` }
  });
  
  if (!response.ok) {
    if (response.status === 401) {
      localStorage.removeItem('authToken');
      throw new Error('Session expired');
    }
    throw new Error('Failed to fetch user');
  }
  
  return response.json();
}
```

---

### 4. Forgot Password

**Endpoint:** `POST /api/auth/forgot-password`

**Request Headers:**
```typescript
{
  'Content-Type': 'application/json'
}
```

**Request Body:**
```typescript
interface ForgotPasswordRequest {
  email: string;  // User's registered email
}
```

**Success Response (200 OK):**
```json
{
  "status": "ok"
}
```

**Note:** Always returns success to prevent email enumeration attacks, even if email doesn't exist.

**Frontend Form Fields:**
- **Email** (email input)
  - Validation: Required, valid email format
  - Placeholder: "Enter your email address"

**Example Implementation:**
```typescript
async function forgotPassword(email: string): Promise<void> {
  const response = await fetch(`${API_BASE_URL}/api/auth/forgot-password`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email })
  });
  
  // Always show success message
  if (response.ok) {
    alert('Password reset instructions sent to your email');
  }
}
```

---

### 5. Reset Password

**Endpoint:** `POST /api/auth/reset-password`

**Request Headers:**
```typescript
{
  'Content-Type': 'application/json'
}
```

**Request Body:**
```typescript
interface ResetPasswordRequest {
  token: string;        // Reset token from email link
  newPassword: string;  // New password (must meet complexity requirements)
}
```

**Success Response (200 OK):**
```json
{
  "status": "ok"
}
```

**Error Responses:**

**400 Bad Request** - Invalid or expired token:
```json
{
  "error": "invalid_or_expired_token"
}
```

**Frontend Implementation:**
```typescript
// Extract token from URL query params
const urlParams = new URLSearchParams(window.location.search);
const resetToken = urlParams.get('token');

async function resetPassword(newPassword: string): Promise<void> {
  if (!resetToken) {
    throw new Error('Invalid reset link');
  }
  
  const response = await fetch(`${API_BASE_URL}/api/auth/reset-password`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ token: resetToken, newPassword })
  });
  
  if (!response.ok) {
    const error = await response.json();
    throw new Error(error.error === 'invalid_or_expired_token' 
      ? 'Reset link is invalid or expired' 
      : 'Failed to reset password');
  }
}
```

---

### 6. Email Verification

**Endpoint:** `GET /api/auth/verify-email?token={token}`

**Request Headers:** None required

**Query Parameters:**
- `token` (string, required) - Verification token from email

**Success Response (302 Found):**
- Redirects to: `/index.html?emailVerified=1`

**Error Response (400 Bad Request):**
```json
{
  "error": "invalid_or_expired_token"
}
```

**Frontend Implementation:**
```typescript
// Handle redirect after email verification
const urlParams = new URLSearchParams(window.location.search);
if (urlParams.get('emailVerified') === '1') {
  showNotification('Email verified successfully! You can now log in.');
}
```

---

### 7. Resend Verification Email

**Endpoint:** `POST /api/auth/resend-verification`

**Request Headers:**
```typescript
{
  'Content-Type': 'application/json'
}
```

**Request Body:**
```typescript
{
  "email": "user@example.com"
}
```

**Success Response (200 OK):**
```json
{
  "status": "ok"
}
```

**Example Implementation:**
```typescript
async function resendVerification(email: string): Promise<void> {
  const response = await fetch(`${API_BASE_URL}/api/auth/resend-verification`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email })
  });
  
  if (response.ok) {
    alert('Verification email sent! Please check your inbox.');
  }
}
```

---

## 🔑 WebAuthn / Passkey Authentication

### 8. Start WebAuthn Registration

**Endpoint:** `POST /api/webauthn/register/options`

**Request Body:**
```typescript
{
  "username": "string",
  "email": "string"
}
```

**Response:** WebAuthn credential creation options (for navigator.credentials.create)

---

### 9. Complete WebAuthn Registration

**Endpoint:** `POST /api/webauthn/register/complete`

**Request Body:**
```typescript
{
  "username": "string",
  "email": "string",
  "attestationResponse": { /* WebAuthn response */ }
}
```

**Success Response:**
```json
{
  "status": "ok"
}
```

---

### 10. Start WebAuthn Authentication

**Endpoint:** `POST /api/webauthn/authenticate/options`

**Request Body:**
```typescript
{
  "username": "string",
  "email": "string"
}
```

**Response:** WebAuthn assertion options (for navigator.credentials.get)

---

### 11. Complete WebAuthn Authentication

**Endpoint:** `POST /api/webauthn/authenticate/complete`

**Request Body:**
```typescript
{
  "username": "string",
  "email": "string",
  "assertionResponse": { /* WebAuthn response */ }
}
```

**Success Response:**
```typescript
{
  "token": "string",
  "userId": number
}
```

---

## 🛡️ Security Configuration

### JWT Token Details

**Token Format:**
```
Authorization: Bearer <token>
```

**Token Properties:**
- **Algorithm:** HS256 (HMAC-SHA256)
- **Expiration:** 24 hours (configurable)
- **Refresh Token Expiration:** 30 days (configurable)
- **Subject:** Username
- **Custom Claim:** `userId` (if available)

**Token Storage:**
```typescript
// Store token after login
localStorage.setItem('authToken', token);

// Retrieve token for requests
const token = localStorage.getItem('authToken');

// Clear token on logout
localStorage.removeItem('authToken');
localStorage.removeItem('userId');
```

---

### CORS Configuration

**Allowed Origins:** `*` (configure for production)

**Allowed Methods:**
- GET
- POST
- PUT
- DELETE
- OPTIONS

**Allowed Headers:**
- Authorization
- Content-Type
- Accept
- X-API-Key

**Credentials:** Not allowed with wildcard origin

---

### Rate Limiting

**Configuration:**
- Rate limit filter is active on API Gateway
- Apply to all authenticated endpoints
- Bypass for auth endpoints

---

## 🔄 Authentication Flow

### Complete Login Flow
```typescript
// 1. User submits login form
const loginData = {
  identifier: 'user@example.com',
  password: 'SecurePass123!'
};

// 2. Send login request
const response = await fetch(`${API_BASE_URL}/api/auth/login`, {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify(loginData)
});

// 3. Handle response
if (response.ok) {
  const { token, userId } = await response.json();
  
  // 4. Store credentials
  localStorage.setItem('authToken', token);
  if (userId) {
    localStorage.setItem('userId', userId.toString());
  }
  
  // 5. Fetch user profile
  const userResponse = await fetch(`${API_BASE_URL}/api/auth/me`, {
    headers: { 'Authorization': `Bearer ${token}` }
  });
  
  const user = await userResponse.json();
  
  // 6. Redirect to dashboard
  window.location.href = '/dashboard';
} else {
  // Handle error
  const error = await response.json();
  alert(error.error || 'Login failed');
}
```

---

## 🧪 Testing & Verification

### Test Script Available
Location: `/test-authentication.sh`

**Usage:**
```bash
./test-authentication.sh
```

**What it tests:**
1. Service health checks (Eureka, Auth-Service, API Gateway)
2. Direct registration to auth-service (port 8084)
3. Direct login to auth-service
4. Registration through API Gateway (port 8080)
5. Login through API Gateway
6. Token validation

---

## 📦 TypeScript Types & Interfaces

```typescript
// Request Types
interface RegisterRequest {
  username: string;
  email: string;
  password: string;
}

interface LoginRequest {
  identifier: string;
  password: string;
}

interface ForgotPasswordRequest {
  email: string;
}

interface ResetPasswordRequest {
  token: string;
  newPassword: string;
}

// Response Types
interface RegisterResponse {
  id: string;
  username: string;
  email: string;
}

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
  details?: {
    fields?: Record<string, string[]>;
    exception?: string;
    message?: string;
  };
}

// Auth Context
interface AuthContextType {
  user: CurrentUser | null;
  token: string | null;
  login: (data: LoginRequest) => Promise<void>;
  register: (data: RegisterRequest) => Promise<void>;
  logout: () => void;
  isAuthenticated: boolean;
  isLoading: boolean;
}
```

---

## 🎯 Complete React Authentication Hook

```typescript
import { useState, useEffect, createContext, useContext } from 'react';

const API_BASE_URL = 'http://localhost:8080';

export const AuthContext = createContext<AuthContextType | null>(null);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<CurrentUser | null>(null);
  const [token, setToken] = useState<string | null>(
    localStorage.getItem('authToken')
  );
  const [isLoading, setIsLoading] = useState(true);

  // Load user on mount
  useEffect(() => {
    if (token) {
      fetchCurrentUser();
    } else {
      setIsLoading(false);
    }
  }, [token]);

  const fetchCurrentUser = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/api/auth/me`, {
        headers: { 'Authorization': `Bearer ${token}` }
      });
      
      if (response.ok) {
        const userData = await response.json();
        setUser(userData);
      } else {
        // Token invalid, clear it
        logout();
      }
    } catch (error) {
      console.error('Failed to fetch user:', error);
      logout();
    } finally {
      setIsLoading(false);
    }
  };

  const register = async (data: RegisterRequest) => {
    const response = await fetch(`${API_BASE_URL}/api/auth/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.error || 'Registration failed');
    }

    return response.json();
  };

  const login = async (data: LoginRequest) => {
    const response = await fetch(`${API_BASE_URL}/api/auth/login`, {
      method: 'POST',
      headers: { 
        'Content-Type': 'application/json',
        'User-Agent': navigator.userAgent
      },
      body: JSON.stringify(data)
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.error || 'Login failed');
    }

    const { token: newToken, userId } = await response.json();
    
    localStorage.setItem('authToken', newToken);
    if (userId) {
      localStorage.setItem('userId', userId.toString());
    }
    
    setToken(newToken);
  };

  const logout = () => {
    localStorage.removeItem('authToken');
    localStorage.removeItem('userId');
    setToken(null);
    setUser(null);
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        login,
        register,
        logout,
        isAuthenticated: !!token && !!user,
        isLoading
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return context;
}
```

---

## 🔧 API Client Configuration

```typescript
// src/services/apiClient.ts
import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080';

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor - add auth token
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

// Response interceptor - handle errors
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Unauthorized - clear token and redirect to login
      localStorage.removeItem('authToken');
      localStorage.removeItem('userId');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);
```

---

## 📝 Environment Variables

```env
# .env file
VITE_API_BASE_URL=http://localhost:8080
VITE_ML_MODEL_URL=http://localhost:5000
VITE_WEBAUTHN_RP_ID=localhost
VITE_WEBAUTHN_ORIGIN=http://localhost:8080
```

---

## 🚨 Error Handling

### Standard Error Response Format

All errors follow this structure:
```typescript
{
  timestamp: string;      // ISO 8601 timestamp
  status: number;         // HTTP status code
  error: string;          // Error message
  path: string;           // Request path
  details?: object;       // Additional error details
}
```

### Common Error Codes

| Status | Error | Meaning |
|--------|-------|---------|
| 400 | validation_failed | Request validation failed |
| 401 | Unauthorized | Invalid or missing token |
| 403 | email_not_verified | Email verification required |
| 409 | User already exists | Duplicate user registration |
| 500 | internal_error | Server error |

### Error Handling Example

```typescript
try {
  await login(loginData);
} catch (error) {
  if (axios.isAxiosError(error)) {
    const apiError = error.response?.data as ApiError;
    
    switch (apiError.status) {
      case 401:
        showError('Invalid username or password');
        break;
      case 403:
        if (apiError.error === 'email_not_verified') {
          showError('Please verify your email before logging in');
          // Optionally show resend verification button
        }
        break;
      case 400:
        if (apiError.details?.fields) {
          // Show field-specific errors
          Object.entries(apiError.details.fields).forEach(([field, errors]) => {
            showFieldError(field, errors[0]);
          });
        }
        break;
      default:
        showError('An unexpected error occurred');
    }
  }
}
```

---

## 🎨 UI Components Checklist

### Required Pages/Components

- [ ] **Login Page**
  - Username/Email input
  - Password input
  - Remember me checkbox
  - Login button
  - Forgot password link
  - Register link
  - WebAuthn/Passkey login button (optional)

- [ ] **Registration Page**
  - Username input
  - Email input
  - Password input with strength indicator
  - Confirm password input
  - Terms & conditions checkbox
  - Register button
  - Login link

- [ ] **Forgot Password Page**
  - Email input
  - Submit button
  - Back to login link

- [ ] **Reset Password Page**
  - New password input with strength indicator
  - Confirm password input
  - Submit button

- [ ] **Email Verification Success Page**
  - Success message
  - Login redirect button

- [ ] **Protected Route Component**
  - Redirects to login if not authenticated
  - Shows loading state while checking auth

- [ ] **User Profile Menu**
  - Display username/email
  - Logout button
  - Profile settings link

---

## 🔒 Security Best Practices

### Frontend Security Checklist

- [ ] Store JWT token in localStorage (or httpOnly cookie for better security)
- [ ] Clear token on logout
- [ ] Validate token expiration on client side
- [ ] Implement automatic token refresh
- [ ] Never log sensitive data (passwords, tokens)
- [ ] Use HTTPS in production
- [ ] Implement CSRF protection for state-changing operations
- [ ] Sanitize user inputs
- [ ] Implement rate limiting on frontend (UI feedback)
- [ ] Show password strength indicator
- [ ] Implement "show password" toggle
- [ ] Add captcha for registration (optional)
- [ ] Implement session timeout warning
- [ ] Clear sensitive form data after submission

---

## 📊 Configuration Summary

### Service Configuration

| Service | Port | Status | Purpose |
|---------|------|--------|---------|
| Eureka Server | 8761 | ✅ | Service discovery |
| API Gateway | 8080 | ✅ | Frontend entry point |
| Auth Service | 8084 | ✅ | Authentication backend |
| PostgreSQL (Auth) | 5432 | ✅ | Auth database |

### JWT Configuration

- **Secret:** Shared between auth-service and API gateway
- **Default Expiration:** 24 hours
- **Refresh Token Expiration:** 30 days
- **Algorithm:** HS256

### WebAuthn Configuration

- **RP Name:** Social Platform
- **RP ID:** localhost (change for production)
- **Origin:** http://localhost:8084
- **Challenge Timeout:** 300 seconds
- **User Verification:** preferred

---

## 🚀 Quick Start for Frontend AI Agent

### Step 1: Setup Base Configuration
```typescript
const API_BASE_URL = 'http://localhost:8080';
```

### Step 2: Implement Authentication Hook
Use the complete React hook provided above.

### Step 3: Create Login Component
```typescript
function LoginPage() {
  const { login } = useAuth();
  const [identifier, setIdentifier] = useState('');
  const [password, setPassword] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await login({ identifier, password });
      // Redirect handled by AuthProvider
    } catch (error) {
      alert(error.message);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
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

### Step 4: Protect Routes
```typescript
function ProtectedRoute({ children }: { children: React.ReactNode }) {
  const { isAuthenticated, isLoading } = useAuth();

  if (isLoading) {
    return <div>Loading...</div>;
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  return <>{children}</>;
}
```

### Step 5: Use in App
```typescript
function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route
            path="/dashboard"
            element={
              <ProtectedRoute>
                <Dashboard />
              </ProtectedRoute>
            }
          />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
```

---

## ✅ Connection Verification Commands

### Check if services are running:
```bash
# Check Eureka Server
curl http://localhost:8761/actuator/health

# Check Auth Service
curl http://localhost:8084/actuator/health

# Check API Gateway
curl http://localhost:8080/actuator/health
```

### Test registration through gateway:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"Test@1234"}'
```

### Test login through gateway:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"testuser","password":"Test@1234"}'
```

---

## 📚 Additional Resources

- **Architecture Documentation:** `/ARCHITECTURE.md`
- **API Reference:** `/API_REFERENCE.md`
- **Frontend Integration Guide:** `/FRONTEND_API_GUIDE.md`
- **Quick Reference:** `/FRONTEND_ENDPOINTS_QUICK_REFERENCE.md`
- **Docker Setup:** `/DOCKER_QUICK_START.md`
- **Test Scripts:** `/test-authentication.sh`

---

## 🎯 Summary for AI Agent

**Key Points:**
1. ✅ Auth-service is properly connected to API Gateway
2. Use `http://localhost:8080` as base URL for all frontend requests
3. All auth endpoints are available at `/api/auth/*` and `/api/webauthn/*`
4. JWT tokens are required for protected endpoints (header: `Authorization: Bearer <token>`)
5. Complete TypeScript interfaces and React hooks are provided
6. Error handling follows a standard format
7. Password complexity requirements are enforced server-side
8. Email verification is optional (configurable)
9. WebAuthn/Passkey support is available
10. CORS is configured to allow frontend requests

**Ready to integrate!** All necessary information is provided for the frontend AI agent to implement a complete authentication system.

