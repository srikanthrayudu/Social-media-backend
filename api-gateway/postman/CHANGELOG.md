# API Gateway Postman Collection Changelog

## Version 3.0 - November 15, 2025

### Major Updates

This update provides comprehensive coverage of all microservices accessible through the API Gateway with improved organization, testing, and documentation.

### New Sections Added

#### 4. Profiles Service (via Gateway)
- Get Profile by ID - `/api/users/profiles/{userId}`
- Get Profile by Username - `/api/users/profiles/username/{username}`
- Update Profile - `/api/users/profiles/{userId}`

#### 5. Accounts Service (via Gateway)
- Create Account - `/api/users/accounts`
- Get Account by ID - `/api/users/accounts/{userId}`
- Get Account by Email - `/api/users/accounts/email/{email}`
- Update Account - `/api/users/accounts/{userId}`

#### 6. User Preferences (Alternative Endpoints)
- Get User Preferences - `/api/users/{userId}/preferences`
- Update User Preferences - `/api/users/{userId}/preferences`
- Get Category Weights Only - `/api/users/{userId}/preferences/categories`
- Update Category Weights Only - `/api/users/{userId}/preferences/categories`

#### 11. Gateway Testing
- Test Auth Service Route
- Test User Service Route
- Test Media Service Route
- Test Feed Service Route

### Enhanced Existing Sections

#### 3. Users Service (via Gateway)
**Added:**
- Get User Categories - `/api/users/{userId}/categories`
- Update User Categories - `/api/users/{userId}/categories`

**Fixed:**
- Updated all paths to use correct `/api/users` prefix
- Improved test scripts for better validation

#### 7. Feed Service (via Gateway)
**Added:**
- Update User Categories (Feed Webhook) - `/api/feed/users/{userId}/categories`

**Fixed:**
- Updated paths from `/feed` to `/api/feed/feed`
- Updated paths from `/recommend` to `/api/feed/recommend`

#### 8. Interactions (via Gateway)
**Added:**
- Record Comment - New interaction type

**Fixed:**
- Updated paths from `/interaction` to `/api/feed/interaction`
- Changed expected status codes to 202 (Accepted) for async processing

#### 9. Media Service (via Gateway)
**Added:**
- List Reels by Category - Filter reels by category parameter
- List Reels by Creator - Filter reels by creator parameter
- Record Reel Interaction - `/api/media/media/reels/{id}/interaction`
- Auto-generate Demo Reels - `/api/media/media/reels/autogen`

**Fixed:**
- Updated all paths to use correct `/api/media/media/reels` prefix
- Removed non-existent Delete Reel endpoint
- Added visibility parameter to Upload Reel

#### 10. Health & Monitoring
**Added:**
- Gateway Routes - `/actuator/gateway/routes`
- Refresh Gateway Routes - `/actuator/gateway/refresh`

### Environment Variables

**New Variables:**
- `accountId` - Account ID for testing
- `profileUsername` - Profile username for testing

**Existing Variables:**
- `gateway_base` - Gateway base URL
- `userId` - User ID
- `creatorId` - Creator ID
- `username` - Test username
- `password` - Test password
- `email` - Test email
- `token` - JWT token (auto-populated)
- `resetToken` - Password reset token
- `emailVerifyToken` - Email verification token
- `rawId` - WebAuthn credential ID
- `reelId` - Reel ID (auto-populated)

### Test Script Improvements

- Enhanced status code validations
- Better error handling
- Improved automatic variable extraction
- Added more comprehensive response validation

### Path Corrections

All service paths now correctly include the `/api` prefix where needed:
- Auth: `/api/auth/**`
- WebAuthn: `/api/webauthn/**`
- Users: `/api/users/**`
- Feed: `/api/feed/**`
- Media: `/api/media/**`

### Breaking Changes

⚠️ **Important:** If you were using the old collection, note these path changes:

| Old Path | New Path | Service |
|----------|----------|---------|
| `/users/**` | `/api/users/**` | User Service |
| `/feed` | `/api/feed/feed` | Feed Service |
| `/recommend` | `/api/feed/recommend` | Feed Service |
| `/interaction` | `/api/feed/interaction` | Feed Service |
| `/media/reels` | `/api/media/media/reels` | Media Service |

### Documentation Updates

- Updated README.md with comprehensive service documentation
- Added detailed usage instructions
- Added testing flow recommendations
- Documented all environment variables
- Added troubleshooting section

### Total Endpoints

- **Auth Service**: 7 endpoints
- **WebAuthn**: 4 endpoints
- **Users Service**: 8 endpoints
- **Profiles Service**: 3 endpoints
- **Accounts Service**: 4 endpoints
- **User Preferences**: 4 endpoints
- **Feed Service**: 3 endpoints
- **Interactions**: 4 endpoints
- **Media Service**: 7 endpoints
- **Health & Monitoring**: 4 endpoints
- **Gateway Testing**: 4 endpoints

**Total: 52 endpoints**

### Testing Recommendations

1. Start with Auth flow: Register → Login → Me
2. Create user profiles and preferences
3. Generate demo content with Auto-generate endpoint
4. Test feed and recommendations
5. Record interactions (view, like, share, comment)
6. Monitor gateway health and routes

### Future Enhancements

- Add more automated test scenarios
- Add collection-level pre-request scripts
- Add Newman CLI runner configuration
- Add CI/CD integration examples
- Add performance testing endpoints

---

## Previous Versions

### Version 2.0 - October 29, 2025
- Initial comprehensive collection
- Added User Service endpoints
- Added Interaction endpoints
- Added basic test scripts

### Version 1.0 - Initial Release
- Basic Auth and WebAuthn endpoints
- Basic Media Service endpoints
- Limited test coverage

