# API Gateway Service Map - Visual Guide

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                         API GATEWAY                              │
│                     http://localhost:8080                        │
│                                                                   │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  JWT Authentication Filter                                │  │
│  │  Rate Limiting Filter                                     │  │
│  │  Testing API Key Filter (Optional)                        │  │
│  └──────────────────────────────────────────────────────────┘  │
└───────────┬──────────────────────────────────────┬──────────────┘
            │                                      │
            ▼                                      ▼
┌───────────────────────┐            ┌────────────────────────────┐
│   Eureka Server       │            │   Load Balancer (lb://)    │
│   localhost:8761      │◄───────────┤   Service Discovery        │
└───────────────────────┘            └────────────────────────────┘
                                                   │
        ┌──────────────────────┬──────────────────┼───────────────────┐
        │                      │                  │                   │
        ▼                      ▼                  ▼                   ▼
┌───────────────┐    ┌────────────────┐  ┌────────────────┐  ┌────────────────┐
│ Auth Service  │    │ User Service   │  │ Media Service  │  │ Feed Service   │
│ Port: 8084    │    │ Port: 8081     │  │ Port: 8082     │  │ Port: 8083     │
│               │    │                │  │                │  │                │
│ • Auth        │    │ • Users        │  │ • Reels        │  │ • Feed         │
│ • WebAuthn    │    │ • Profiles     │  │ • Upload       │  │ • Recommend    │
│ • Passwords   │    │ • Accounts     │  │ • Autogen      │  │ • Interactions │
│               │    │ • Preferences  │  │ • Categories   │  │ • Analytics    │
└───────────────┘    └────────────────┘  └────────────────┘  └────────────────┘
```

## 🔀 Request Flow

### Authentication Flow
```
Client → Gateway → Auth Service
   ↓        ↓
   ←────────←───── JWT Token
   
Subsequent Requests:
Client + JWT → Gateway (validates) → Service
```

### Service-to-Service Communication
```
User Service ─────┐
                  ▼
Feed Service ←────→ Media Service
                  ▲
Interaction ──────┘
```

## 📍 Service Endpoints Map

### 🔐 Auth Service Routes
```
/api/auth/**
├── POST /register              # Create account
├── POST /login                 # Authenticate
├── GET  /me                    # Current user info
├── POST /forgot-password       # Request reset
├── POST /reset-password        # Reset password
├── GET  /verify-email          # Verify email
└── POST /resend-verification   # Resend verification

/api/webauthn/**
├── POST /register/options      # Start WebAuthn registration
├── POST /register/complete     # Complete registration
├── POST /authenticate/options  # Start authentication
└── POST /authenticate/complete # Complete authentication
```

### 👥 User Service Routes
```
/api/users/**
├── Core Users
│   ├── POST /                  # Create user
│   ├── GET  /{id}              # Get user
│   └── PUT  /{id}              # Update user
│
├── Preferences
│   ├── GET  /{id}/preferences  # Get preferences
│   ├── PUT  /{id}/preferences  # Update preferences
│   ├── GET  /{id}/preferences/categories  # Get category weights
│   └── POST /{id}/preferences/categories  # Update categories
│
├── Priority
│   ├── GET  /{id}/priority     # Get priority
│   └── PUT  /{id}/priority     # Update priority
│
├── Categories
│   ├── GET  /{id}/categories   # Get categories
│   └── POST /{id}/categories   # Update categories
│
├── Profiles
│   ├── GET  /profiles/{id}                # Get profile by ID
│   ├── GET  /profiles/username/{username} # Get by username
│   └── PUT  /profiles/{id}                # Update profile
│
└── Accounts
    ├── POST /accounts              # Create account
    ├── GET  /accounts/{id}         # Get account
    ├── GET  /accounts/email/{email}# Get by email
    └── PUT  /accounts/{id}         # Update account
```

### 📹 Media Service Routes
```
/api/media/media/reels
├── GET  /                      # List all reels
│   ├── ?category=tech         # Filter by category
│   ├── ?creatorId=42          # Filter by creator
│   ├── ?page=0&size=20        # Pagination
│
├── GET  /{id}                  # Get reel by ID
├── POST /                      # Upload reel (multipart)
├── POST /{id}/interaction      # Record interaction
│   └── ?type=VIEW|LIKE|SHARE
└── POST /autogen               # Auto-generate demo reels
    └── ?count=20
```

### 📊 Feed Service Routes
```
/api/feed/**
├── GET  /feed                  # Get personalized feed
│   ├── ?userId=1
│   └── ?count=20
│
├── GET  /recommend             # Get recommendations
│   ├── ?userId=1
│   └── ?count=10
│
├── POST /interaction           # Record interaction
│   └── Body: {userId, contentId, interactionType, ...}
│
└── POST /users/{id}/categories # Webhook: Update categories
    └── Body: {categoryWeights, replace}
```

### 🏥 Monitoring Routes
```
/actuator/**
├── GET  /health                # Gateway health
├── GET  /info                  # Gateway info
├── GET  /gateway/routes        # List routes
└── POST /gateway/refresh       # Refresh routes
```

## 🔄 Data Flow Diagrams

### User Registration & Login
```
┌──────────┐    Register    ┌─────────┐   Create    ┌──────────┐
│  Client  │───────────────>│   Auth  │────────────>│ Database │
└──────────┘                 │ Service │             └──────────┘
     │                       └─────────┘
     │        Login (credentials)
     │─────────────────────────>│
     │                           │ Validate
     │                           ├─────────────>│
     │        JWT Token          │              │
     │<──────────────────────────┤              │
     │                           │              │
     │  Subsequent Requests      │              │
     │  (JWT in header)          │              │
     │─────────────────────────>Gateway         │
                                 │ Validate JWT │
                                 ├─────────────>│
                                 │              │
                                 └─────────────>Service
```

### Content Feed Generation
```
┌──────────┐  Get Feed   ┌─────────────┐  Get Reels  ┌─────────────┐
│  Client  │────────────>│    Feed     │────────────>│    Media    │
└──────────┘             │   Service   │             │   Service   │
                         └─────────────┘             └─────────────┘
                                │                            │
                                │ Get User Preferences       │
                                ├───────────────────────────>│
                                │          User Service      │
                                │                            │
                                │ Apply ML Ranking           │
                                ├────────────────────────────┘
                                │                         
                                │ Get Interactions        
                                ├────────────────────────────>
                                │        Database          
                                │                         
                                ▼                         
                         Ranked Feed Items              
```

### Interaction Recording
```
┌──────────┐   Record      ┌─────────────┐   Update    ┌─────────────┐
│  Client  │──Interaction─>│    Feed     │──Counters──>│    Media    │
└──────────┘               │   Service   │             │   Service   │
                           └─────────────┘             └─────────────┘
                                  │
                                  │ Store for Analytics
                                  ▼
                           ┌─────────────┐
                           │  Database   │
                           │ (Async)     │
                           └─────────────┘
```

## 🎯 Request Authentication Flow

### Public Endpoints (No Auth Required)
```
✓ POST /api/auth/register
✓ POST /api/auth/login
✓ POST /api/auth/forgot-password
✓ POST /api/auth/reset-password
✓ GET  /api/auth/verify-email
✓ POST /api/auth/resend-verification
✓ POST /api/webauthn/** (all)
✓ GET  /actuator/health
✓ GET  /actuator/info
```

### Protected Endpoints (JWT Required)
```
🔒 All /api/users/** endpoints
🔒 All /api/feed/** endpoints
🔒 All /api/media/** endpoints
🔒 GET /api/auth/me
🔒 POST /actuator/gateway/refresh
```

## 📦 Service Dependencies

```
┌─────────────────┐
│   Auth Service  │ ─── No dependencies
└─────────────────┘

┌─────────────────┐
│   User Service  │ ─── No dependencies
└─────────────────┘

┌─────────────────┐     ┌─────────────────┐
│  Media Service  │────>│   User Service  │ (Optional: user validation)
└─────────────────┘     └─────────────────┘

┌─────────────────┐     ┌─────────────────┐
│   Feed Service  │────>│  Media Service  │ (Get reels)
└─────────────────┘     └─────────────────┘
         │              ┌─────────────────┐
         └─────────────>│   User Service  │ (Get preferences)
                        └─────────────────┘
```

## 🔌 API Gateway Configuration

### Route Configuration (application.yml)
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: auth-service
          uri: lb://auth-service
          predicates:
            - Path=/api/auth/**
            
        - id: user-service
          uri: lb://user-service
          predicates:
            - Path=/api/users/**
            
        - id: media-service
          uri: lb://media-service
          predicates:
            - Path=/api/media/**
            
        - id: feed-service
          uri: lb://feed-service
          predicates:
            - Path=/api/feed/**
```

## 🎨 Color Legend for Documentation

- 🔐 Authentication Required
- 👥 User Management
- 📹 Media Content
- 📊 Feed & Recommendations
- 🏥 Health & Monitoring
- ✓ Public Access
- 🔒 Protected Access

---

**Last Updated**: November 15, 2025  
**Collection Version**: 3.0  
**Total Services**: 5 (Gateway + 4 microservices)

