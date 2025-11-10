# API Gateway Postman Collection

This directory contains the complete Postman collection and environment for testing the API Gateway and all microservices through the gateway.

## Files

- **API Gateway.postman_collection.json** - Complete collection with all endpoints
- **API Gateway.local.postman_environment.json** - Local environment configuration

## What's Included

The updated collection includes comprehensive coverage of all microservices accessible through the API Gateway:

### 1. Auth Service (via Gateway)
- ✅ Register - Create new user account
- ✅ Login - Authenticate and get JWT token (auto-saves token to environment)
- ✅ Me - Get current user info
- ✅ Forgot Password - Request password reset
- ✅ Reset Password - Reset password with token
- ✅ Resend Verification Email - Resend email verification
- ✅ Verify Email - Verify email address

### 2. WebAuthn / Passkey (via Gateway)
- ✅ Register Options - Get WebAuthn registration options
- ✅ Register Complete - Complete WebAuthn registration (stub)
- ✅ Authenticate Options - Get WebAuthn authentication options
- ✅ Authenticate Complete - Complete WebAuthn authentication (stub)

### 3. Users Service (via Gateway)
- ✅ Create User - Create new user profile
- ✅ Get User by ID - Retrieve user details
- ✅ Update User by ID - Update user information
- ✅ Get User Preferences - Get user preferences
- ✅ Update User Preferences - Update user preferences
- ✅ Get User Priority - Get content priority settings
- ✅ Update User Priority - Update content priorities

### 4. Feed Service (via Gateway)
- ✅ Get Feed - Get personalized content feed
- ✅ Get Recommendations - Get content recommendations

### 5. Interactions (via Gateway)
- ✅ Record Like - Record a like interaction
- ✅ Record View - Record a view interaction (with watch time)
- ✅ Record Share - Record a share interaction

### 6. Media Service (via Gateway)
- ✅ List Reels - Get paginated list of reels
- ✅ Get Reel by ID - Get specific reel details
- ✅ Upload Reel - Upload new video reel (multipart/form-data)
- ✅ Delete Reel - Delete a reel

### 7. Health & Monitoring
- ✅ Gateway Health Check - Check gateway health status
- ✅ Gateway Info - Get gateway information

## Features

### Automatic Variable Management
- **Token Management**: Login request automatically saves JWT token to environment
- **User ID**: Saved automatically after login and user creation
- **Reel ID**: Saved automatically after listing/creating reels
- **Dynamic Values**: Unique usernames/emails generated for testing

### Test Scripts
All requests include test scripts that:
- ✅ Verify response status codes
- ✅ Validate response structure
- ✅ Auto-save important values (tokens, IDs) to environment
- ✅ Check for expected fields in responses

### Environment Variables
The environment includes:
- `gateway_base` - Gateway URL (default: http://localhost:8080)
- `userId` - Current user ID
- `creatorId` - Creator/content creator ID
- `username` - Username for auth
- `password` - Password (marked as secret)
- `email` - User email
- `token` - JWT authentication token (auto-populated, marked as secret)
- `resetToken` - Password reset token
- `emailVerifyToken` - Email verification token
- `rawId` - WebAuthn credential ID
- `reelId` - Current reel ID (auto-populated)

## How to Use

### 1. Import into Postman
1. Open Postman
2. Click "Import" button
3. Select both files:
   - `API Gateway.postman_collection.json`
   - `API Gateway.local.postman_environment.json`

### 2. Select Environment
1. In Postman, select "API Gateway.local" from the environment dropdown (top-right)

### 3. Test Workflow

#### Basic Auth Flow
1. **Register** - Create a new account (auto-generates unique username/email)
2. **Login** - Authenticate (token auto-saved to environment)
3. **Me** - Verify authentication works

#### Complete User Flow
1. Register → Login → Me
2. Create User (in Users section)
3. Get/Update User Preferences
4. Get/Update User Priority

#### Media & Feed Flow
1. Login first to get token
2. Upload Reel (update file path in request body)
3. List Reels (reelId auto-saved)
4. Get Reel by ID
5. Record View/Like/Share interactions
6. Get Feed (personalized based on interactions)

### 4. Gateway Routes

The API Gateway routes requests to:
- **Auth Service** (port 8084): `/api/auth/**`, `/api/webauthn/**`
- **User Service** (port 8081): `/users/**`
- **Feed Service** (port 8083): `/feed/**`, `/recommend/**`, `/interaction/**`
- **Media Service** (port 8082): `/media/**`

All routes go through: `http://localhost:8080` (gateway)

## Prerequisites

Before using this collection:
1. All microservices must be running
2. API Gateway must be running on port 8080
3. Services should be on their default ports:
   - Gateway: 8080
   - User Service: 8081
   - Media Service: 8082
   - Feed Service: 8083
   - Auth Service: 8084

## Tips

- **File Upload**: For "Upload Reel" request, update the file path to point to an actual video file on your system
- **Sequential Testing**: Some requests depend on others (e.g., need to login before accessing protected endpoints)
- **Watch Variables**: Check the environment variables tab to see auto-populated values like tokens and IDs
- **Test Scripts**: Check the "Tests" tab in each request to see what validations are performed

## Updates (Oct 29, 2025)

- ✅ Added comprehensive coverage of all microservices
- ✅ Added User Service endpoints (users, preferences, priorities)
- ✅ Added Interaction endpoints (like, view, share)
- ✅ Added Recommendation endpoint
- ✅ Added Health & Monitoring endpoints
- ✅ Enhanced test scripts with proper assertions
- ✅ Added automatic variable management (userId, reelId, token)
- ✅ Added prerequest scripts for dynamic data generation
- ✅ Improved environment file with all necessary variables
- ✅ Added better descriptions and documentation
- ✅ Marked sensitive data (passwords, tokens) as secret type

## Troubleshooting

- **401 Unauthorized**: Make sure to login first and check that token is saved in environment
- **Connection Error**: Verify all services are running
- **404 Not Found**: Check that gateway is properly routing to services
- **File Upload Fails**: Update file path in request to valid video file location

