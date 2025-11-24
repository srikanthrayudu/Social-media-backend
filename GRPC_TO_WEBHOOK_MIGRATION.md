# gRPC to Webhook Migration - Complete

## Summary
Successfully removed gRPC communication between auth-service and user-service, replacing it with webhook-based communication for user registration synchronization.

## Changes Made

### 1. Auth Service Changes

#### Code Changes
- **Removed**: `UserSyncGrpcClient.java` - gRPC client for user synchronization
- **Modified**: `AuthService.java`
  - Removed `UserSyncGrpcClient` dependency
  - Added `AuthEventWebhookService` dependency
  - Updated `syncUserToUserService()` method to use webhooks instead of gRPC
  - Now calls `authEventWebhookService.sendUserRegisteredEvent()` for user sync

- **Modified**: `AuthEventWebhookService.java`
  - Added `sendUserRegisteredEvent()` method to send USER_REGISTERED events with user details

#### Configuration Changes
- **Modified**: `application.properties`
  - Removed all gRPC client configuration:
    - `grpc.client.user-service.address`
    - `grpc.client.user-service.negotiationType`
    - `grpc.client.user-service.enableKeepAlive`
    - `grpc.client.user-service.keepAliveTime`
    - `grpc.client.user-service.keepAliveTimeout`

#### Dependency Changes
- **Modified**: `pom.xml`
  - Removed `grpc-client-spring-boot-starter` dependency
  - Removed `javax.annotation-api` dependency (protobuf-related)
  - Removed `os-maven-plugin` build extension
  - Removed `protobuf-maven-plugin` from build plugins

#### Deleted Files
- Deleted: `src/main/proto/user_sync.proto`
- Deleted: `src/main/java/com/pm/authservice/grpc/` directory

### 2. User Service Changes

#### Code Changes
- **Removed**: `UserSyncGrpcService.java` - gRPC server for user synchronization
- **Modified**: `AuthEventHandler.java`
  - Added `UserService` dependency for creating users
  - Added `handleUserRegistered()` method to process USER_REGISTERED webhook events
  - Creates users in user-service database when receiving registration events from auth-service
  - Includes duplicate check and error handling

#### Configuration Changes
- **Modified**: `application.properties`
  - Removed gRPC server configuration:
    - `grpc.server.port`

#### Dependency Changes
- **Modified**: `pom.xml`
  - Removed `grpc-server-spring-boot-starter` dependency
  - Removed `javax.annotation-api` dependency (protobuf-related)
  - Removed `os-maven-plugin` build extension
  - Removed `protobuf-maven-plugin` from build plugins

#### Deleted Files
- Deleted: `src/main/proto/user_sync.proto`
- Deleted: `src/main/java/com/pm/userservice/grpc/` directory

### 3. Build Cleanup
- Ran `mvn clean` on both services to remove all generated gRPC classes
- Both services compile successfully without errors

## How It Works Now

### User Registration Flow (Webhook-based)

1. **User Registers** → Auth Service receives registration request
2. **Auth Service**:
   - Creates user in auth database
   - Calls `syncUserToUserService()` method
   - Sends USER_REGISTERED webhook event via `AuthEventWebhookService`
   - Event payload includes: userId, username, email, name

3. **Webhook Delivery**:
   - POST request to `http://user-service:8081/internal/auth-events`
   - Includes HMAC-SHA256 signature for security
   - Headers: X-Webhook-Signature, X-Event-Type, X-Event-Id

4. **User Service**:
   - Receives webhook at `AuthEventReceiverController`
   - Verifies signature
   - Routes to `AuthEventHandler.handleAuthEvent()`
   - Processes USER_REGISTERED event
   - Creates user record in user-service database
   - Initializes default preferences, settings, and priorities

### Benefits of Webhook Approach

✅ **Asynchronous**: Registration doesn't block on user-service response
✅ **Event-driven**: Consistent with other auth events (PASSWORD_CHANGED, ACCOUNT_LOCKED, etc.)
✅ **Simpler**: No need for gRPC infrastructure, proto files, or code generation
✅ **HTTP-based**: Uses standard REST/HTTP that's easier to debug and monitor
✅ **Retry mechanism**: Built-in exponential backoff retry (3 attempts)
✅ **Secure**: HMAC signature verification prevents unauthorized events
✅ **Unified**: All auth events now use the same webhook mechanism

## Configuration

### Auth Service
```properties
# User Service Integration
services.user-service.sync-enabled=true

# Auth Event Webhooks
auth.webhook.secret=default-webhook-secret-change-me-in-production
auth.webhook.target-services=http://user-service:8081/internal/auth-events,...
```

### User Service
```properties
# Auth webhook secret (must match auth-service)
auth.webhook.secret=default-webhook-secret-change-me-in-production
```

## Testing

Both services compile successfully:
```bash
cd auth-service && mvn compile -DskipTests
cd user-service && mvn compile -DskipTests
```

## Migration Checklist

- [x] Remove gRPC client from auth-service
- [x] Remove gRPC server from user-service
- [x] Replace gRPC sync with webhook event
- [x] Add USER_REGISTERED event handler
- [x] Remove gRPC dependencies from pom.xml
- [x] Remove proto files
- [x] Remove gRPC configuration
- [x] Clean build artifacts
- [x] Verify compilation
- [x] Update documentation

## Next Steps

1. **Test the webhook flow**: Register a new user and verify it's created in user-service
2. **Monitor logs**: Check both services log the webhook send/receive events
3. **Production deployment**: Ensure webhook secrets are properly configured
4. **Update docker-compose**: Remove any gRPC port mappings if present

## Important Notes

⚠️ **Secret Configuration**: Make sure `auth.webhook.secret` matches in both auth-service and user-service
⚠️ **Service URLs**: Webhook target URLs must be accessible (use service names in Docker/K8s)
⚠️ **Error Handling**: Failed webhooks are logged but don't fail user registration
⚠️ **Idempotency**: User-service checks for existing users before creating duplicates

---

**Migration completed successfully on**: November 28, 2025
**Services affected**: auth-service, user-service
**Communication method**: gRPC → Webhooks (HTTP/REST)

