# JWT Security Architecture Diagram

## JWT Authentication Flow

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         JWT AUTHENTICATION FLOW                          │
└─────────────────────────────────────────────────────────────────────────┘

Step 1: User Login
═════════════════
┌──────────┐                    ┌──────────────┐                ┌──────────────┐
│          │  POST /auth/login  │              │                │              │
│  Client  │ ──────────────────>│ API Gateway  │───────────────>│ Auth Service │
│          │   username+password│   :8080      │                │    :8084     │
└──────────┘                    └──────────────┘                └──────────────┘
                                                                        │
                                                                        │ Generate JWT
                                                                        │ - Sign with SECRET
                                                                        │ - Add user claims
                                                                        │ - Set expiry: 2h
                                                                        ▼
                                                                  ┌─────────────┐
                                                                  │   JWT Token │
                                                                  │ eyJhbGci... │
                                                                  └─────────────┘
                                                                        │
                                                                        │
                                                                        ▼
┌──────────┐                    ┌──────────────┐                ┌──────────────┐
│          │ <───────────────── │              │ <──────────────│              │
│  Client  │     JWT Token      │ API Gateway  │  Return token  │ Auth Service │
│          │    + User Info     │              │                │              │
└──────────┘                    └──────────────┘                └──────────────┘
     │
     │ Store Token
     ▼


Step 2: Making Authenticated Requests
═══════════════════════════════════════

┌──────────┐                    ┌──────────────┐                ┌──────────────┐
│          │  GET /api/feed/1   │              │                │              │
│  Client  │  ─────────────────>│ API Gateway  │                │              │
│          │  Header:           │   :8080      │                │              │
└──────────┘  Authorization:    └──────────────┘                │              │
              Bearer <token>           │                         │              │
                                       │                         │              │
                                       │ Validate JWT            │              │
                                       │ ✓ Signature valid?      │              │
                                       │ ✓ Not expired?          │              │
                                       │ ✓ Has required claims?  │              │
                                       │                         │              │
                                       ├────────────────────────>│              │
                                       │ Forward with JWT        │ Feed Service │
                                       │                         │    :8083     │
                                       │                         │              │
                                       │                         │ Validate JWT │
                                       │                         │ (Again!)     │
                                       │                         │ ✓ Signature  │
                                       │                         │ ✓ Expiry     │
                                       │                         │              │
                                       │                         │ Process      │
                                       │                         │ Request      │
                                       │                         │              │
                                       │ <───────────────────────│              │
                                       │    Response             │              │
┌──────────┐                    ┌──────────────┘                └──────────────┘
│          │ <──────────────────│
│  Client  │    Response        │
│          │                    │
└──────────┘                    └


Step 3: Invalid/Missing Token
═══════════════════════════════

┌──────────┐                    ┌──────────────┐
│          │  GET /api/feed/1   │              │
│  Client  │  ─────────────────>│ API Gateway  │
│          │  (NO TOKEN)        │   :8080      │
└──────────┘                    └──────────────┘
                                       │
                                       │ No Authorization header
                                       │ OR Invalid token
                                       │ OR Expired token
                                       ▼
                                  ┌─────────┐
                                  │  REJECT │
                                  │   401   │
                                  └─────────┘
                                       │
┌──────────┐                           │
│          │ <─────────────────────────┘
│  Client  │   401 Unauthorized
│          │
└──────────┘
```

## Service Security Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                         SECURITY LAYERS                              │
└─────────────────────────────────────────────────────────────────────┘

Layer 1: API Gateway (Primary Security Layer)
═══════════════════════════════════════════════
┌──────────────────────────────────────────────────────────────┐
│                      API GATEWAY :8080                        │
│  ┌────────────────────────────────────────────────────────┐  │
│  │              JWT Authentication Filter                  │  │
│  │  • Validates JWT signature with SECRET                 │  │
│  │  • Checks token expiry                                 │  │
│  │  • Extracts user claims (username, userId)             │  │
│  │  • Rejects invalid/missing tokens                      │  │
│  └────────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────┘
                            │
                            │ Forward authenticated requests
                            ▼

Layer 2: Microservices (Defense in Depth)
═══════════════════════════════════════════

┌────────────────┐  ┌────────────────┐  ┌────────────────┐  ┌────────────────┐
│  User Service  │  │  Feed Service  │  │ Media Service  │  │   Messaging    │
│     :8081      │  │     :8083      │  │     :8082      │  │     :8087      │
│                │  │                │  │                │  │                │
│ ┌────────────┐ │  │ ┌────────────┐ │  │ ┌────────────┐ │  │ ┌────────────┐ │
│ │ JWT Filter │ │  │ │ JWT Filter │ │  │ │ JWT Filter │ │  │ │ JWT Filter │ │
│ │ ✓ Validate │ │  │ │ ✓ Validate │ │  │ │ ✓ Validate │ │  │ │ ✓ Validate │ │
│ │ ✓ Expiry   │ │  │ │ ✓ Expiry   │ │  │ │ ✓ Expiry   │ │  │ │ ✓ Expiry   │ │
│ └────────────┘ │  │ └────────────┘ │  │ └────────────┘ │  │ └────────────┘ │
│                │  │                │  │                │  │                │
│ ┌────────────┐ │  │ ┌────────────┐ │  │ ┌────────────┐ │  │ ┌────────────┐ │
│ │  Security  │ │  │ │  Security  │ │  │ │  Security  │ │  │ │  Security  │ │
│ │   Config   │ │  │ │   Config   │ │  │ │   Config   │ │  │ │   Config   │ │
│ └────────────┘ │  │ └────────────┘ │  │ └────────────┘ │  │ └────────────┘ │
└────────────────┘  └────────────────┘  └────────────────┘  └────────────────┘

Each service independently validates JWT tokens
✓ Defense in Depth - Multiple validation layers
✓ No single point of failure
✓ Services work even if gateway bypassed (e.g., internal calls)
```

## JWT Token Structure

```
┌────────────────────────���────────────────────────────────────┐
│                       JWT TOKEN                              │
└─────────────────────────────────────────────────────────────┘

Full Token:
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huX2RvZSIsInVpZCI6MTIzNDUsImlhdCI6MTczMjU5ODQwMCwiZXhwIjoxNzMyNjA1NjAwfQ.signature

Decoded Structure:
┌─────────────────────────────────────────────────────────────┐
│                         HEADER                               │
├─────────────────────────────────────────────────────────────┤
│  {                                                           │
│    "alg": "HS256",    ← Algorithm: HMAC-SHA256              │
│    "typ": "JWT"       ← Type: JSON Web Token                │
│  }                                                           │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                        PAYLOAD                               │
├─────────────────────────────────────────────────────────────┤
│  {                                                           │
│    "sub": "john_doe",        ← Subject: Username            │
│    "uid": 12345,             ← Custom: User ID              │
│    "iat": 1732598400,        ← Issued At: Timestamp         │
│    "exp": 1732605600         ← Expiry: Timestamp (2h later) │
│  }                                                           │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                       SIGNATURE                              │
├─────────────────────────────────────────────────────────────┤
│  HMACSHA256(                                                 │
│    base64UrlEncode(header) + "." +                          │
│    base64UrlEncode(payload),                                │
│    SECRET_KEY                                                │
│  )                                                           │
│                                                               │
│  Secret: a-very-long-secret-key-change-me-please...         │
│  ⚠️  MUST be same across ALL services                       │
└─────────────────────────────────────────────────────────────┘
```

## Configuration Flow

```
┌─────────────────────────────────────────────────────────────┐
│                  CONFIGURATION HIERARCHY                     │
└─────────────────────────────────────────────────────────────┘

1. Environment Variables (.env)
   ┌─────────────────────────────────────────┐
   │ JWT_SECRET=secret-key-here              │
   │ AUTH_JWT_SECRET=secret-key-here         │
   │ APP_SECURITY_ENABLED=true               │
   └─────────────────────────────────────────┘
                  │
                  ▼
2. Docker Compose (docker-compose.yml)
   ┌─────────────────────────────────────────┐
   │ environment:                             │
   │   - AUTH_JWT_SECRET=${JWT_SECRET}       │
   │   - APP_SECURITY_ENABLED=true           │
   └─────────────────────────────────────────┘
                  │
                  ▼
3. Application Properties
   ┌─────────────────────────────────────────┐
   │ auth.jwt.secret=${AUTH_JWT_SECRET:...}  │
   │ app.security.enabled=${...}             │
   └─────────────────────────────────────────┘
                  │
                  ▼
4. Java Classes
   ┌─────────────────────────────────────────┐
   │ @Value("${auth.jwt.secret}")            │
   │ private String secret;                   │
   └─────────────────────────────────────────┘
```

## Security Decision Tree

```
                    Incoming Request
                          │
                          ▼
              ┌───────────────────────┐
              │ Has Authorization     │
              │ Header?               │
              └───────────────────────┘
                     │           │
                  YES│           │NO
                     │           │
                     ▼           ▼
          ┌──────────────┐  ┌────────────┐
          │ Starts with  │  │   REJECT   │
          │ "Bearer "?   │  │ 401/403    │
          └──────────────┘  └────────────┘
                │       │
             YES│       │NO
                │       │
                ▼       ▼
         ┌──────────┐ ┌────────────┐
         │ Extract  │ │   REJECT   │
         │ Token    │ │ 401/403    │
         └──────────┘ └────────────┘
                │
                ▼
         ┌──────────────┐
         │ Parse JWT    │
         │ Structure    │
         └──────────────┘
                │
                ▼
         ┌──────────────┐
         │ Verify       │
         │ Signature    │
         └──────────────┘
         │              │
      VALID│         │INVALID
         │              │
         ▼              ▼
  ┌──────────────┐  ┌────────────┐
  │ Check        │  │   REJECT   │
  │ Expiry       │  │ 401/403    │
  └──────────────┘  └────────────┘
         │          │
    NOT EXPIRED│ │EXPIRED
         │          │
         ▼          ▼
  ┌──────────────┐ ┌────────────┐
  │ Extract      │ │   REJECT   │
  │ User Info    │ │ 401/403    │
  └──────────────┘ └────────────┘
         │
         ▼
  ┌──────────────┐
  │ Set Security │
  │ Context      │
  └──────────────┘
         │
         ▼
  ┌──────────────┐
  │ ALLOW        │
  │ Process      │
  │ Request      │
  └──────────────┘
```

## Service Dependencies

```
┌─────────────────────────────────────────────────────────────┐
│                   SERVICE DEPENDENCIES                       │
└─────────────────────────────────────────────────────────────┘

Required Dependencies (all services):

1. Spring Security
   ┌────────────────────────────────────┐
   │ spring-boot-starter-security       │
   └────────────────────────────────────┘

2. JJWT Library
   ┌────────────────────────────────────┐
   │ io.jsonwebtoken:jjwt-api:0.12.3    │
   │ io.jsonwebtoken:jjwt-impl:0.12.3   │
   │ io.jsonwebtoken:jjwt-jackson:0.12.3│
   └────────────────────────────────────┘

All services already have these dependencies ✓
```

---

**Legend:**
- ═══ : Section separator
- ──> : Data flow direction
- ✓   : Validated/Completed
- ⚠️  : Warning/Important note
- │   : Connection/Flow
- ▼   : Direction down
- ▶   : Direction right

