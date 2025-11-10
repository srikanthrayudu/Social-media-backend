# Auth Service - Developer Quick Start

## Using Demo Credentials for Development

The auth-service automatically creates a demo user when running in development mode.

### Default Demo Credentials
- **Username:** `demo`
- **Email:** `demo@example.com`
- **Password:** `demo`

### How to Login

**1. Start the auth-service**
```bash
cd auth-service
mvnw spring-boot:run
```

The demo user is automatically created on startup (look for log message).

**2. Login via API**
```bash
curl -X POST http://localhost:8084/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demo","password":"demo"}'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1
}
```

**3. Use the Token**
```bash
curl -X GET http://localhost:8084/api/auth/me \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

### Important Notes

⚠️ **No Bypass Mechanisms**
- Demo credentials are NOT a backdoor
- You MUST login through `/api/auth/login` to get a token
- There are NO static tokens that skip authentication
- The demo user is a real database record

✅ **What Dev Mode Does**
- Creates a demo user account on startup
- Useful for testing without manual registration
- Demo user has a real password hash in the database

❌ **What Dev Mode Does NOT Do**
- Does not bypass authentication
- Does not provide pre-generated tokens
- Does not skip password validation

### Customizing Demo Credentials

Edit `application.properties`:
```properties
auth.dev.enabled=true
auth.dev.username=myuser
auth.dev.email=myuser@example.com
auth.dev.password=mypassword
```

Or use environment variables:
```bash
export AUTH_DEV_USERNAME=myuser
export AUTH_DEV_PASSWORD=mypassword
mvnw spring-boot:run
```

### Disabling Dev Mode

For production or to disable demo user creation:
```properties
auth.dev.enabled=false
```

### Creating Additional Test Users

You can register more users via the API:
```bash
curl -X POST http://localhost:8084/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "test123"
  }'
```

## Common Issues

### "Invalid credentials" error
- Ensure you're using the correct username/password
- Check that the demo user was created (look for log message on startup)
- Try registering a new user manually

### Token expired
- JWT tokens expire after 2 hours
- Login again to get a new token

### Email verification required
- By default, email verification is NOT enforced for login
- If enabled, you need to verify email first
- Check logs for verification link

## Testing Workflow

```bash
# 1. Start the service
cd auth-service
mvnw spring-boot:run

# 2. Login to get token
TOKEN=$(curl -s -X POST http://localhost:8084/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demo","password":"demo"}' | jq -r '.token')

# 3. Use token for authenticated requests
curl -H "Authorization: Bearer $TOKEN" http://localhost:8084/api/auth/me

# 4. Test with other services
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/media/uploads
```

## Security

See [SECURITY_MODEL.md](SECURITY_MODEL.md) for complete security documentation.

**Key Points:**
- All authentication goes through the standard login flow
- No backdoors or bypass mechanisms
- JWT tokens are required for protected endpoints
- Passwords are bcrypt hashed

