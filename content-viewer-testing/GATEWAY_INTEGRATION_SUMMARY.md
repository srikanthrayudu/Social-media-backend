# Content Viewer Testing - API Gateway Integration Summary

## Changes Made

This document summarizes the modifications made to enable content-viewer-testing to work through the API Gateway with JWT authentication.

## Modified Files

### 1. FeedClient.java
**Location:** `content-viewer-testing/src/main/java/com/pm/contentviewertesting/client/FeedClient.java`

**Changes:**
- Added JWT token support with `@Value` annotation for `viewer.jwt-token`
- Created `createHeaders()` method to add Authorization header when using gateway
- Updated `getFeed()` to use `RestTemplate.exchange()` with HttpEntity for header support
- Updated `postInteraction()` to use `RestTemplate.exchange()` with HttpEntity for header support
- Changed HTTP method calls from `getForEntity/postForEntity` to `exchange` for better control

**Purpose:** Enable authenticated requests to API Gateway with JWT Bearer tokens

### 2. ViewerProperties.java
**Location:** `content-viewer-testing/src/main/java/com/pm/contentviewertesting/config/ViewerProperties.java`

**Changes:**
- Added `jwtToken` field with getter/setter
- Fixed baseUrl default from port 8081 to 8083 (correct feed-service port)

**Purpose:** Support JWT token configuration through properties

### 3. AuthClient.java (NEW)
**Location:** `content-viewer-testing/src/main/java/com/pm/contentviewertesting/client/AuthClient.java`

**Changes:**
- New client class for authentication
- `login()` method to authenticate and retrieve JWT token
- Configurable auth base URL and login path
- Error handling with logging

**Purpose:** Automatically authenticate users and obtain JWT tokens

### 4. ContentViewerTestingApplication.java
**Location:** `content-viewer-testing/src/main/java/com/pm/contentviewertesting/ContentViewerTestingApplication.java`

**Changes:**
- Added `@EnableConfigurationProperties(ViewerProperties.class)` annotation
- Added authentication-related `@Value` properties:
  - `viewer.use-gateway`
  - `viewer.auth-enabled`
  - `viewer.auth-username`
  - `viewer.auth-password`
  - `viewer.jwt-token`
- Enhanced CommandLineRunner with:
  - Conditional authentication logic
  - Auto-login when using gateway and auth is enabled
  - Better error handling and logging
  - Comprehensive success/failure messages
  - Troubleshooting hints in error messages
- Injected AuthClient into the runner

**Purpose:** Orchestrate authentication flow and provide user-friendly testing experience

### 5. application.properties
**Location:** `content-viewer-testing/src/main/resources/application.properties`

**Changes:**
- Added authentication configuration section:
  - `viewer.auth-enabled=false`
  - `viewer.auth-base-url=http://localhost:8080`
  - `viewer.auth-login-path=/api/auth/login`
  - `viewer.auth-username=testuser`
  - `viewer.auth-password=Test123!`
- Added optional JWT token property with documentation
- Fixed default base-url to port 8083

**Purpose:** Provide default configuration for authentication

### 6. application-gateway.properties
**Location:** `content-viewer-testing/src/main/resources/application-gateway.properties`

**Changes:**
- Enabled authentication: `viewer.auth-enabled=true`
- Added authentication configuration (same as above)
- Added comments explaining JWT token option
- Enhanced logging for RestTemplate debugging

**Purpose:** Pre-configured profile for gateway testing with authentication

### 7. README.md (NEW)
**Location:** `content-viewer-testing/README.md`

**Changes:**
- Comprehensive documentation covering:
  - Features overview
  - Configuration modes (Direct, Gateway with auto-login, Gateway with token)
  - Running instructions with multiple options
  - Configuration properties table
  - Output examples
  - Troubleshooting guide
  - Architecture diagram
  - Complete testing flow

**Purpose:** Provide complete documentation for using the service

### 8. TESTING_SERVICES_GATEWAY_GUIDE.md
**Location:** `docs/TESTING_SERVICES_GATEWAY_GUIDE.md`

**Changes:**
- Updated content-viewer-testing configuration table with auth properties
- Added "Authentication" section explaining:
  - Auto-login configuration
  - Manual token configuration
  - Test user creation
- Updated Scenario 2 with authentication steps
- Updated Scenario 3 with complete end-to-end flow
- Added authentication troubleshooting section

**Purpose:** Update main testing guide with authentication information

### 9. test-viewer-gateway.bat
**Location:** `test-viewer-gateway.bat`

**Changes:**
- Added Auth Service health check
- Added automatic test user registration
- Enhanced status messages
- Added authentication configuration display

**Purpose:** Automated testing script with user registration

## Key Features Added

### 1. JWT Authentication Support
- Automatic token acquisition via login
- Manual token configuration option
- Token passed in Authorization header as Bearer token

### 2. Auto-Login Capability
- Service can authenticate itself before making requests
- Configurable username/password
- Error handling for authentication failures

### 3. Multiple Configuration Modes
- **Direct Mode**: No auth, direct service calls
- **Gateway Mode with Auto-Login**: Automatic authentication
- **Gateway Mode with Token**: Use pre-configured token

### 4. Enhanced Error Handling
- Clear error messages
- Troubleshooting hints
- Service availability checks

### 5. Comprehensive Documentation
- README with all usage scenarios
- Configuration tables
- Architecture diagrams
- Troubleshooting guides

## Configuration Examples

### Example 1: Direct Mode (No Gateway)
```properties
viewer.use-gateway=false
viewer.base-url=http://localhost:8083
```

### Example 2: Gateway with Auto-Login
```properties
viewer.use-gateway=true
viewer.gateway-base-url=http://localhost:8080
viewer.auth-enabled=true
viewer.auth-username=testuser
viewer.auth-password=Test123!
```

### Example 3: Gateway with Pre-configured Token
```properties
viewer.use-gateway=true
viewer.gateway-base-url=http://localhost:8080
viewer.jwt-token=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

## Testing Instructions

### Quick Test (Gateway Mode)
```cmd
# 1. Ensure services are running
docker-compose up -d

# 2. Register test user
curl -X POST "http://localhost:8080/api/auth/register" ^
  -H "Content-Type: application/json" ^
  -d "{\"username\": \"testuser\", \"password\": \"Test123!\", \"email\": \"test@example.com\"}"

# 3. Run the test
cd content-viewer-testing
mvnw spring-boot:run -Dspring-boot.run.profiles=gateway
```

Or simply:
```cmd
test-viewer-gateway.bat
```

## Architecture

```
Content Viewer Testing
        │
        ├─ Direct Mode → Feed Service (8083)
        │
        └─ Gateway Mode → API Gateway (8080) → Feed Service (8083)
                    │
                    └─ Auth via → Auth Service (8084)
```

## Dependencies

### Direct Mode
- Feed Service (port 8083)

### Gateway Mode
- API Gateway (port 8080)
- Feed Service (port 8083)
- Auth Service (port 8084) - for auto-login
- PostgreSQL - for user data
- Media Service (port 8082) - for reel data

## Benefits

1. **Flexibility**: Can test both direct and gateway modes
2. **Security**: Supports JWT authentication
3. **Automation**: Auto-login eliminates manual token management
4. **Debugging**: Enhanced logging for troubleshooting
5. **Documentation**: Comprehensive guides for all scenarios
6. **Error Handling**: Clear messages and recovery suggestions

## Future Enhancements

Possible future improvements:
1. Token refresh support for long-running tests
2. Multiple user authentication testing
3. Token expiration handling
4. Integration with test frameworks (JUnit)
5. Performance metrics collection
6. Automated end-to-end test suite

## Related Documentation

- [README.md](../content-viewer-testing/README.md) - Service-specific documentation
- [TESTING_SERVICES_GATEWAY_GUIDE.md](TESTING_SERVICES_GATEWAY_GUIDE.md) - Main testing guide
- [API Gateway README](../api-gateway/README.md) - Gateway documentation
- [Auth Service README](../auth-service/docs/README.md) - Authentication documentation

