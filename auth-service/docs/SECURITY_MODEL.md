# Auth Service Security Model

## Overview

The auth-service implements a secure authentication system with **NO BYPASS MECHANISMS**. All authentication must go through the standard login flow.

## Authentication Flow

### Normal Authentication
1. User registers via `POST /api/auth/register`
2. User logs in via `POST /api/auth/login` with username/email and password
3. System validates credentials against database (using bcrypt password hashing)
4. On success, returns a JWT token
5. JWT token must be included in subsequent requests as `Authorization: Bearer <token>`

### Development Mode

Development mode (`auth.dev.enabled=true`) provides **convenience only, not bypasses**:

#### What It Does:
- Automatically creates a demo user account on startup
- Demo credentials: `demo` / `demo` (or configured via properties)
- The demo user is a real database record with a real password hash

#### What It Does NOT Do:
- ❌ No static tokens that bypass authentication
- ❌ No special JWT tokens that skip validation
- ❌ No backdoor endpoints
- ❌ No credential checking bypasses
- ❌ No authentication filter bypasses

The demo user **must authenticate through the normal login endpoint** just like any other user.

## Configuration

### Development Mode Properties

```properties
# Enable/disable demo user creation
auth.dev.enabled=true

# Demo user credentials (for registration only)
auth.dev.username=demo
auth.dev.email=demo@example.com
auth.dev.password=demo
```

### Removed Properties (Security Risk)

The following properties have been **removed** as they represented potential security bypasses:

- ~~`auth.dev.static-token`~~ - Static tokens bypass authentication
- ~~`auth.dev.user-id`~~ - Fixed user IDs bypass user lookup

## Security Guarantees

### JWT Token Security
- Tokens are signed with HMAC-SHA256
- Tokens expire after 2 hours
- Tokens include username and user ID claims
- Token validation is mandatory for all protected endpoints

### Password Security
- Passwords are hashed using BCrypt
- Raw passwords are never stored
- Password comparison uses constant-time algorithm (BCrypt)

### Protected Endpoints
All endpoints except the following require valid JWT authentication:
- `POST /api/auth/register` - Public registration
- `POST /api/auth/login` - Public login
- `POST /api/auth/forgot-password` - Public password reset request
- `POST /api/auth/reset-password` - Public password reset completion
- `GET /api/auth/verify-email` - Public email verification
- Static assets (/, /index.html, /css/**, /js/**, etc.)
- H2 console (development only)

### No Bypass Mechanisms

The codebase has been audited to ensure:
1. No static token validation in `JwtAuthenticationFilter`
2. No conditional authentication logic based on profiles
3. No special dev-mode authentication paths
4. No credential validation shortcuts
5. DevAuthConfig only contains demo user credentials, not bypass tokens

## Testing & Development

### Creating Demo User
When `auth.dev.enabled=true`, the system automatically creates a demo user on startup.

### Manual Testing
```bash
# Register a new user
curl -X POST http://localhost:8084/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"test123","email":"test@example.com"}'

# Login with demo user
curl -X POST http://localhost:8084/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demo","password":"demo"}'

# Use the returned token
curl -X GET http://localhost:8084/api/auth/me \
  -H "Authorization: Bearer <token>"
```

## Production Deployment

For production environments:

```properties
# Disable demo user creation
auth.dev.enabled=false

# Use strong JWT secret (256+ bits)
auth.jwt.secret=${JWT_SECRET}

# Disable H2 console
spring.h2.console.enabled=false

# Use production database
spring.datasource.url=${DATABASE_URL}
```

## Code Review Checklist

When reviewing authentication-related changes, verify:

- [ ] No new static token validation logic
- [ ] No conditional authentication based on environment
- [ ] No password validation shortcuts
- [ ] No JWT token generation without proper validation
- [ ] No new `permitAll()` rules without justification
- [ ] DevAuthConfig only contains user credential defaults
- [ ] All authentication goes through `AuthService.login()`
- [ ] All tokens are validated through `JwtUtil.validateAndGetUsername()`

## Related Files

- `AuthService.java` - Main authentication logic
- `JwtAuthenticationFilter.java` - JWT token validation
- `SecurityConfig.java` - Spring Security configuration
- `DevAuthConfig.java` - Demo user credentials only
- `DevDataInitializer.java` - Creates demo user on startup
- `application.properties` - Configuration

