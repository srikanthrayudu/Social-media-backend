# Content Viewer Testing - API Gateway Integration

This service is a testing client for the Feed Service that can operate in two modes:
1. **Direct Mode**: Calls Feed Service directly (default)
2. **Gateway Mode**: Routes requests through the API Gateway with JWT authentication
1. **Direct Mode**: Calls Feed Service directly (default)
2. **Gateway Mode**: Routes requests through the API Gateway with JWT authentication
1. **Direct Mode**: Calls Feed Service directly (default)
2. **Gateway Mode**: Routes requests through the API Gateway with JWT authentication
1. **Direct Mode**: Calls Feed Service directly (default)
- ✅ Support for direct service calls
- ✅ Support for API Gateway routing with authentication
- ✅ Automatic JWT token acquisition via login
- ✅ Support for direct service calls
- ✅ Support for API Gateway routing with authentication
- ✅ Automatic JWT token acquisition via login
- ✅ Support for direct service calls
- ✅ Support for API Gateway routing with authentication
- ✅ Automatic JWT token acquisition via login
- ✅ Support for direct service calls
- ✅ Support for API Gateway routing with authentication
- ✅ Automatic JWT token acquisition via login
- ✅ Manual JWT token configuration support
- ✅ Comprehensive error handling and logging

## Configuration

### Direct Mode (Default)

Calls Feed Service directly without authentication:
### Auto-Login with Demo Credentials (Default)
viewer.base-url=http://localhost:8083
Routes through API Gateway and automatically logs in using demo credentials:
viewer.gateway-base-url=http://localhost:8080
viewer.auth-enabled=true
viewer.auth-username=demo
viewer.auth-password=demo
```

The demo user is automatically created by auth-service when `auth.dev.enabled=true`.

### Gateway Mode with Pre-configured Token

If you already have a JWT token:
### Alternative: Pre-configured JWT Token
```properties
If you already have a JWT token, you can skip auto-login:
viewer.gateway-base-url=http://localhost:8080
viewer.jwt-token=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

viewer.auth-enabled=false
## Running the Service

### Prerequisites

**Direct Mode:**
- Feed Service running on port 8083

**Gateway Mode:**
- API Gateway running on port 8080
- Demo user automatically created by auth-service (username: demo, password: demo)
- Auth Service running on port 8084 (if using auto-login)
- User account created (username: testuser, password: Test123!)

### Option 1: Direct Mode (Default)

```cmd
or
- Feed Service running on port 8083
- Auth Service running on port 8084

```

### Option 1: Default (Auto-Login with Demo Credentials)

```cmd
cd content-viewer-testing
mvnw spring-boot:run -Dspring.profiles.active=gateway
set VIEWER_AUTH_ENABLED=true
set VIEWER_AUTH_USERNAME=demo
set VIEWER_AUTH_PASSWORD=demo
mvnw spring-boot:run
```

### Option 4: Gateway Mode with Manual Token

### Option 2: With Environment Variables
cd content-viewer-testing
set VIEWER_USE_GATEWAY=true
set VIEWER_JWT_TOKEN=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
mvnw spring-boot:run
```

## Configuration Properties

| Property | Default | Description |
|----------|---------|-------------|
| `viewer.use-gateway` | `false` | Whether to route through API Gateway |
| `viewer.gateway-base-url` | `http://localhost:8080` | API Gateway URL |
| `viewer.base-url` | `http://localhost:8083` | Direct Feed Service URL |
| `viewer.feed-path` | `/feed` | Feed endpoint path |
| `viewer.interaction-path` | `/interaction` | Interaction endpoint path |
| `viewer.auth-enabled` | `false` | Enable auto-login authentication |
| `viewer.auth-base-url` | `http://localhost:8080` | Auth service URL (via gateway) |
mvnw spring-boot:run -Dspring.profiles.active=gateway
| `viewer.auth-username` | `demo` | Username for auto-login (demo user) |
| `viewer.auth-password` | `demo` | Password for auto-login (demo user) |
### Option 3: With Pre-configured JWT Token
| `server.port` | `8092` | Application port |

## What the Service Does
1. **Authentication** (if enabled):
mvnw spring-boot:run -Dspring.profiles.active=gateway
   - Uses the token for all subsequent requests

2. **Fetch Feed**:
   - Requests feed for user "demo-user"
| `viewer.use-gateway` | `true` | Routes through API Gateway (always true) |

   - Posts a LIKE interaction on the first reel
   - Confirms successful interaction
| `viewer.auth-enabled` | `true` | Enable auto-login authentication |
## Output Example

### Successful Run

```
========================================
Content Viewer Testing Application
========================================
Mode: API Gateway
Auth: Enabled
Authenticating user: testuser
Authentication successful. Token acquired.
========================================
Fetching feed for user: demo-user
✓ Fetched 5 reel(s) for demo-user
  - ReelDto{id='123', title='Sample Reel', category='tech', score=0.95}
  - ReelDto{id='124', title='Another Reel', category='gaming', score=0.89}
  - ReelDto{id='125', title='Cool Video', category='music', score=0.87}
Posting interaction: LIKE on reel 123
✓ Interaction posted successfully
========================================
Content Viewer Test Completed Successfully!
========================================
```

### Error Handling

If authentication fails or services are not available, the application will:
- Log clear error messages
- Provide troubleshooting steps
- Exit gracefully

## Troubleshooting

### Authentication Errors

**Problem**: `Failed to authenticate`

**Solutions**:
1. Ensure API Gateway is running on port 8080
2. Ensure Auth Service is running on port 8084
3. Verify user credentials (username: testuser, password: Test123!)
4. Check if user exists - register first if needed:
   ```cmd
   curl -X POST "http://localhost:8080/api/auth/register" ^
     -H "Content-Type: application/json" ^
     -d "{\"username\": \"testuser\", \"password\": \"Test123!\", \"email\": \"test@example.com\"}"
   ```

### Feed Service Errors

**Problem**: `Connection refused` or `404 Not Found`

**Solutions**:
1. Verify Feed Service is running on port 8083
2. Check API Gateway routes configuration
3. Verify the service is accessible:
   ```cmd
   curl http://localhost:8083/actuator/health
   curl http://localhost:8080/actuator/health
   ```

### Empty Feed

**Problem**: `No reels found in feed`

**Solution**: Run content-generator-testing first to create some test reels

## Testing Flow

Complete end-to-end testing workflow:

1. **Start Services**:
   ```cmd
   docker-compose up -d
   ```

2. **Register Test User** (if not exists):
   ```cmd
   curl -X POST "http://localhost:8080/api/auth/register" ^
     -H "Content-Type: application/json" ^
     -d "{\"username\": \"testuser\", \"password\": \"Test123!\", \"email\": \"test@example.com\"}"
   ```

3. **Generate Test Content**:
   ```cmd
   cd content-generator-testing
   mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
   ```

4. **Test Content Viewing**:
   ```cmd
   cd content-viewer-testing
   mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
   ```

## Architecture

```
┌─────────────────────────┐
│ Content Viewer Testing  │
│   (This Service)        │
└───────────┬─────────────┘
            │
            ├─── Direct Mode ────────────────┐
            │                                │
            │                                ▼
            │                    ┌───────────────────┐
            │                    │   Feed Service    │
            │                    │   (port 8083)     │
            │                    └───────────────────┘
            │
            └─── Gateway Mode ───────────────┐
                                             │
                                             ▼
                                 ┌────────────────────┐
                                 │   API Gateway      │
                                 │   (port 8080)      │
                                 │   + JWT Auth       │
                                 └─────────┬──────────┘
                                           │
                                           ▼
                                 ┌───────────────────┐
            │ Always routes through API Gateway
            │
            ▼
┌────────────────────────┐
│   Auth Service         │
│   (port 8084)          │
│   - Demo user login    │
│   - JWT token issued   │
└────────────────────────┘
- **api-gateway**: Main API Gateway with authentication
            │ JWT Token
            │
            ▼
┌────────────────────────┐
│   API Gateway          │
│   (port 8080)          │
│   - JWT Validation     │
│   - Request Routing    │
└───────────┬────────────┘
            │
            │ Authenticated Request
            │
            ▼
┌────────────────────────┐
│   Feed Service         │
│   (port 8083)          │
│   - Personalized feed  │
│   - User interactions  │
└────────────────────────┘
