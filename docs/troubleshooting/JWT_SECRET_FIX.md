# JWT Secret Configuration Fix

## Problem Fixed

The `user-service` was failing to start with error:
```
Could not resolve placeholder 'auth.jwt.secret' in value "${auth.jwt.secret}"
```

## What Was Changed

### 1. Fixed user-service/src/main/resources/application.properties

Added missing JWT secret configuration:
```properties
# JWT Configuration (must match auth-service)
auth.jwt.secret=${AUTH_JWT_SECRET:MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345}
```

### 2. Fixed messaging-service/src/main/resources/application.properties

Added default value for JWT secret:
```properties
# JWT secret key (MUST match auth-service and api-gateway)
auth.jwt.secret=${AUTH_JWT_SECRET:MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345}
```

### 3. Created .env.local file

Created environment file with all necessary variables for local development:
- JWT_SECRET
- Database URLs
- Redis, MongoDB, RabbitMQ, MinIO configurations
- Service URLs

### 4. Updated Scripts

Updated `start-all-local-bg.sh` to automatically load `.env.local`

## How to Use Now

### Option 1: Source the environment file (Recommended)

```bash
# Load environment variables
source .env.local

# Run any service
cd user-service
mvn spring-boot:run
```

### Option 2: Use the updated script

```bash
# This automatically loads .env.local
./start-all-local-bg.sh
```

### Option 3: Set manually

```bash
export AUTH_JWT_SECRET="MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345"
export SPRING_PROFILES_ACTIVE="default"

cd user-service
mvn spring-boot:run
```

## All Services Now Have JWT Secret

✅ **auth-service** - Already had default value
✅ **user-service** - **FIXED** - Added default value
✅ **media-service** - Already had default value  
✅ **feed-service** - Already had default value
✅ **messaging-service** - **FIXED** - Added default value
✅ **comment-service** - Doesn't use JWT
✅ **social-graph-service** - Doesn't use JWT
✅ **api-gateway** - Doesn't use JWT in properties

## Test the Fix

```bash
# Start infrastructure
./run-local-dev.sh start-infra

# Load environment
source .env.local

# Test user-service
cd user-service
mvn spring-boot:run
```

The service should now start without errors!

## Quick Start (All Fixed)

```bash
# Method 1: Interactive menu
./run-services-local.sh

# Method 2: Background mode (automatically loads .env.local)
./start-all-local-bg.sh

# Method 3: Manual with env vars
source .env.local
cd user-service && mvn spring-boot:run
```

## Files Modified

1. `user-service/src/main/resources/application.properties` - Added JWT secret
2. `messaging-service/src/main/resources/application.properties` - Added default JWT secret
3. `.env.local` - Created with all environment variables
4. `start-all-local-bg.sh` - Updated to load .env.local

## Important Notes

- The JWT secret **MUST be the same** across all services
- Default value: `MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345`
- This is for development only - use a secure secret in production
- All services can now run locally without environment variable errors

## Verification

After starting user-service, you should see:
```
Started UserServiceApplication in X.XXX seconds
```

Instead of:
```
Could not resolve placeholder 'auth.jwt.secret'
```

✅ **Problem Solved!**

