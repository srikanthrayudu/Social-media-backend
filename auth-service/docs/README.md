# Auth Service

This service handles user authentication and authorization for the social media platform.

## Endpoints
- POST `/api/auth/register` - Register a new user account
- POST `/api/auth/login` - Login with username/email and password, returns JWT token
- GET `/api/auth/me` - Get current authenticated user info
- POST `/api/auth/forgot-password` - Request password reset
- POST `/api/auth/reset-password` - Reset password with token
- GET `/api/auth/verify-email` - Verify email address with token
- POST `/api/auth/resend-verification` - Resend verification email

## Demo Credentials

For testing and demonstration purposes, you can create a demo user account:
- Username: `demo`
- Email: `demo@example.com`
- Password: `demo`

Use the `/api/auth/register` endpoint to create this account, then login normally with these credentials.

## Configuration
Properties:
- `auth.jwt.secret` - HMAC secret used to sign JWT tokens
- `auth.email-verification.enforce-login` - Whether to require email verification before login
- `auth.email-verification.token-ttl-hours` - Email verification token expiry time
- `app.base-url` - Base URL for generating verification links

## Security
- All tokens are signed with HMAC using the configured JWT secret
- Passwords are hashed using BCrypt
- Email verification can be enforced for additional security

