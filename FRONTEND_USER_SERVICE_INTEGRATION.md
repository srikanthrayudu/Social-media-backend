# Frontend User Service Integration Guide

## Overview
The frontend has been successfully configured to call the user-service backend to display profile data. This guide explains how the integration works and how to troubleshoot any issues.

## What Was Implemented

### 1. DTOs (Data Transfer Objects)
Created two DTOs to match the user-service API:

**ProfileResponse.java** - Contains all user profile data:
- Basic info: id, name, username, email
- Profile details: bio, avatarUrl, pronouns, websiteLink, displayName
- Personal info: gender, phoneNumber, dateOfBirth
- Stats: postsCount, reelsCount, followersCount, followingCount
- Timestamps: createdAt, updatedAt
- Story highlights list

**ProfileUpdateRequest.java** - For updating profile data (ready for future use)

### 2. UserService.java
Created a service to communicate with the user-service backend via WebClient:

**Methods:**
- `getProfileByUsername(String username)` - Fetches profile by username
- `getProfileById(Long userId)` - Fetches profile by user ID
- `updateProfile(Long userId, ProfileUpdateRequest request)` - Updates profile data

**Features:**
- Automatically extracts JWT token from cookies
- Adds Authorization header to requests
- Uses service discovery (Eureka) via LoadBalanced WebClient
- Comprehensive error logging
- Exception handling with meaningful error messages

### 3. ProfileView.java (Enhanced)
Updated the profile page to display complete user information:

**Display Sections:**
- **Header**: User's name and username
- **Stats Cards**: Posts, Reels, Followers, Following counts
- **Profile Details**: All personal information in a clean layout
- **Edit Button**: Placeholder for future edit functionality

**Features:**
- Clean, card-based UI using Vaadin components
- Error handling with notifications
- Graceful fallback if profile loading fails
- Responsive layout with proper spacing

## How It Works

### Request Flow:
1. User navigates to `/profile` page
2. ProfileView gets authenticated username from SecurityService
3. UserService calls `http://user-service/profiles/username/{username}` via API Gateway
4. JWT token is automatically extracted from cookies and sent in Authorization header
5. User-service returns ProfileResponse with complete user data
6. ProfileView displays the data in a formatted layout

### Network Architecture:
```
Browser (Cookie: jwt=token)
    ↓
Frontend (Vaadin Java App - Port 8090)
    ↓
WebClient (with JWT in Authorization header)
    ↓
Service Discovery (Eureka - Port 8761)
    ↓
API Gateway (Port 8080) - validates JWT
    ↓
User Service (Port 8081)
    ↓
PostgreSQL Database (Port 5434)
```

## Configuration

### Frontend application.yml
The following configuration enables the integration:

```yaml
backend:
  services:
    auth-service: http://auth-service
    user-service: http://user-service
    feed-service: http://feed-service
    media-service: http://media-service
    messaging-service: http://messaging-service

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
    fetch-registry: true
    register-with-eureka: true
```

### WebClientConfig
The `WebClient.Builder` is configured with `@LoadBalanced` to use Eureka for service discovery.

## How to Test

### 1. Start All Services
Make sure all services are running:
```bash
# Start with docker-compose
docker-compose up -d

# Or start services individually
# Ensure these are running:
# - Eureka Server (8761)
# - API Gateway (8080)
# - Auth Service (8084)
# - User Service (8081)
# - Frontend (8090)
```

### 2. Login to Frontend
1. Navigate to `http://localhost:8090`
2. Login with credentials (e.g., `demotest` / `Demo@test1`)
3. JWT token will be stored in cookies

### 3. View Profile
1. Click on "Profile" in the navigation menu
2. Profile page should display:
   - Your name and username
   - Stats (posts, reels, followers, following)
   - All profile details from the database

## Troubleshooting

### Issue 1: "Failed to load profile" Error

**Possible Causes:**
1. User-service is not running
2. Eureka service discovery not working
3. JWT token is invalid or expired
4. User doesn't exist in user-service database

**Solutions:**
```bash
# Check if user-service is registered with Eureka
curl http://localhost:8761/eureka/apps/USER-SERVICE

# Check user-service health
curl http://localhost:8081/actuator/health

# Check if user exists in database
# Connect to PostgreSQL and query:
docker exec -it postgres-user psql -U postgres -d userdb
SELECT * FROM users WHERE username = 'demotest';
```

### Issue 2: "JWT token not found" Error

**Causes:**
- Not logged in
- JWT cookie expired
- Cookie was cleared

**Solutions:**
1. Logout and login again
2. Check browser cookies for `jwt` cookie
3. Verify JWT expiration time in configuration

### Issue 3: Empty Profile Data

**Causes:**
- User record exists but profile fields are empty
- Auth webhook didn't create user in user-service

**Solutions:**
```bash
# Check user-service logs
docker logs user-service

# Verify webhook configuration
# Check AUTH_WEBHOOK_TARGET_SERVICES in docker-compose.yml
```

### Issue 4: Connection Refused

**Causes:**
- Service discovery not working
- Network configuration issue
- Service not registered with Eureka

**Solutions:**
1. Verify all services are on the same Docker network (`social-network`)
2. Check Eureka dashboard: `http://localhost:8761`
3. Restart frontend service:
```bash
docker-compose restart frontend
```

## Debugging

### Enable Debug Logging
Add to `frontend/src/main/resources/application.yml`:
```yaml
logging:
  level:
    com.pm.frontend.service.UserService: DEBUG
    org.springframework.web.reactive.function.client: DEBUG
```

### Check Network Calls
Monitor logs for HTTP requests:
```bash
docker logs -f frontend | grep UserService
```

### Test User Service Directly
Test the endpoint manually:
```bash
# Get JWT token from browser cookies
export JWT_TOKEN="your-jwt-token-here"

# Test profile endpoint
curl -H "Authorization: Bearer $JWT_TOKEN" \
     http://localhost:8080/profiles/username/demotest
```

## API Endpoints

### User Service Endpoints (via API Gateway)

**Get Profile by Username:**
```
GET http://localhost:8080/profiles/username/{username}
Authorization: Bearer {jwt-token}
```

**Get Profile by ID:**
```
GET http://localhost:8080/profiles/{userId}
Authorization: Bearer {jwt-token}
```

**Update Profile:**
```
PUT http://localhost:8080/profiles/{userId}
Authorization: Bearer {jwt-token}
Content-Type: application/json

{
  "name": "Updated Name",
  "bio": "New bio",
  "avatarUrl": "https://example.com/avatar.jpg"
}
```

## Future Enhancements

### 1. Profile Edit Form
Create a form to update profile data using the `updateProfile()` method.

### 2. Avatar Upload
Integrate with media-service to upload and update avatar images.

### 3. Follow/Unfollow Functionality
Add buttons to follow/unfollow users and update counts in real-time.

### 4. Stats Interaction
Make stats clickable to view posts, reels, followers, and following lists.

### 5. Other User Profiles
Add route parameter to view other users' profiles: `/profile/{username}`

## Code Examples

### Calling User Service from Another View
```java
@Service
public class MyCustomService {
    private final UserService userService;
    
    public MyCustomService(UserService userService) {
        this.userService = userService;
    }
    
    public void displayUserInfo(String username) {
        try {
            ProfileResponse profile = userService.getProfileByUsername(username);
            // Use profile data
        } catch (Exception e) {
            // Handle error
        }
    }
}
```

### Updating Profile
```java
ProfileUpdateRequest updateRequest = new ProfileUpdateRequest();
updateRequest.name = "New Name";
updateRequest.bio = "Updated bio";

ProfileResponse updated = userService.updateProfile(userId, updateRequest);
```

## Summary

✅ **What Works:**
- Frontend can call user-service through API Gateway
- JWT authentication is properly handled
- Service discovery via Eureka
- Profile data is fetched and displayed
- Error handling and logging

✅ **Key Files Created:**
- `UserService.java` - Service to call user-service API
- `ProfileResponse.java` - DTO for profile data
- `ProfileUpdateRequest.java` - DTO for profile updates
- Enhanced `ProfileView.java` - UI to display profile

✅ **Configuration:**
- WebClient with LoadBalancer
- Service URLs in application.yml
- JWT token extraction from cookies
- Proper error handling

The profile page is now fully functional and will display all user data from the user-service backend!

