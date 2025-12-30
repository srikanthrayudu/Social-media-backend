# Inter-Service Communication Guide

This document describes how the user-service communicates with other microservices in the Social Media Backend system, particularly after the database normalization improvements.

## Overview

The user-service is the source of truth for:
- User profiles and settings
- Category weights for feed personalization
- User relationships (blocked, restricted, story hidden)

When these change, other services are notified via webhooks to maintain data consistency.

## Architecture Diagram

```
                            ┌─────────────────────┐
                            │                     │
                            │    user-service     │
                            │                     │
                            │  • User Profiles    │
                            │  • Category Weights │
                            │  • Blocks/Restricts │
                            │                     │
                            └──────────┬──────────┘
                                       │
            ┌──────────────────────────┼──────────────────────────┐
            │                          │                          │
            ▼                          ▼                          ▼
┌───────────────────┐    ┌───────────────────┐    ┌───────────────────┐
│                   │    │                   │    │                   │
│   feed-service    │    │ social-graph-svc  │    │ messaging-service │
│                   │    │                   │    │                   │
│ Receives:         │    │ Receives:         │    │ Receives:         │
│ • Category weights│    │ • Block events    │    │ • User sync       │
│ • User deletions  │    │ • Unblock events  │    │                   │
│                   │    │ • Restrict events │    │                   │
└───────────────────┘    └───────────────────┘    └───────────────────┘
```

## Webhook Events

### From user-service

| Event Type | Target Service | Endpoint | Description |
|------------|----------------|----------|-------------|
| `user.category_weights.updated` | feed-service | `/webhooks/users/{id}/categories` | Category weights changed |
| `user.profile.updated` | feed-service | `/webhooks/users/{id}/profile` | User profile changed |
| `user.deleted` | feed-service | `/webhooks/users/{id}/deleted` | User deleted |
| `user.blocked` | social-graph-service | `/internal/user-relationships` | User blocked another |
| `user.unblocked` | social-graph-service | `/internal/user-relationships` | User unblocked another |
| `user.restricted` | social-graph-service | `/internal/user-relationships` | User restricted another |
| `user.unrestricted` | social-graph-service | `/internal/user-relationships` | User unrestricted another |
| `user.created` | messaging-service | `/api/v1/internal/users/sync` | New user created |

## Category Weights Synchronization

### Flow
1. User updates category weights via `PATCH /api/v1/users/{id}/category-weights`
2. `CategoryWeightService` updates normalized `user_category_weights` table
3. Weights are auto-normalized to sum to exactly 100
4. Webhook sent to feed-service with payload:

```json
{
  "eventId": "uuid",
  "eventType": "user.category_weights.updated",
  "timestamp": "2025-12-30T10:00:00Z",
  "categoryWeights": {
    "TECHNOLOGY": 15.5,
    "GAMING": 12.3,
    "MUSIC": 10.0,
    "PHOTOGRAPHY": 8.5,
    ...
  },
  "replace": false,
  "totalWeight": 100.0,
  "isNormalized": true
}
```

### Feed Service Handling
- `CategoryWeightsStore` receives webhook at `/webhooks/users/{userId}/categories`
- Stores weights in memory (or Redis in production)
- `FeedRankingService.weightedMerge()` uses weights for personalized feed

## Block/Restrict Synchronization

### Flow
1. User blocks another via `POST /api/v1/users/{id}/relationships/blocks/{targetId}`
2. `UserRelationshipService.blockUser()` saves to `user_blocks` table
3. Webhook sent to social-graph-service with payload:

```json
{
  "eventId": "uuid",
  "eventType": "user.blocked",
  "blockerId": 123,
  "blockedId": 456,
  "reason": "spam"
}
```

### Social Graph Service Handling
- `WebhookController` receives at `/internal/user-relationships`
- Creates `BLOCKS` relationship in graph database
- Removes any existing `FOLLOWS` relationships between users

## Checking Blocked Status (Other Services → User Service)

Services can check if users are blocked by calling user-service:

### API Endpoints
```
GET /api/v1/users/{userId}/relationships/blocks/{targetUserId}/status
Response: { "isBlocked": true, "isBidirectional": false }

GET /api/v1/users/{userId}/relationships/restrictions/{targetUserId}/status
Response: { "isRestricted": true }
```

### Client Implementations

**media-service** (`UserServiceClient`):
```java
public boolean isUserBlocked(String blockerId, String blockedId);
public boolean isBlockedBidirectional(String userId1, String userId2);
```

**messaging-service** (`UserServiceClient`):
```java
public boolean isUserBlocked(String blockerId, String blockedId);
public boolean isBlockedBidirectional(String userId1, String userId2);
public boolean canMessageUser(String senderId, String recipientId);
```

**comment-service** (`UserServiceClient`):
```java
public boolean isUserBlocked(Long blockerId, Long blockedId);
public boolean isBlockedBidirectional(Long userId1, Long userId2);
public boolean isUserRestricted(Long restrictorId, Long restrictedId);
```

## Configuration

### user-service `application.properties`
```properties
app.webhook.enabled=true
app.webhook.secret=your-webhook-secret
app.services.feed-service-url=http://feed-service:8083
app.services.messaging-service-url=http://messaging-service:8084
app.services.social-graph-service-url=http://social-graph-service:8086
```

### Environment Variables (Kubernetes/Docker)
```yaml
APP_WEBHOOK_ENABLED: "true"
APP_WEBHOOK_SECRET: "secure-secret"
APP_SERVICES_FEED_SERVICE_URL: "http://feed-service:8083"
APP_SERVICES_MESSAGING_SERVICE_URL: "http://messaging-service:8084"
APP_SERVICES_SOCIAL_GRAPH_SERVICE_URL: "http://social-graph-service:8086"
```

## Webhook Security

All webhooks include HMAC signatures for verification:

### Headers
| Header | Description |
|--------|-------------|
| `X-Webhook-Event` | Event type (e.g., `user.blocked`) |
| `X-Webhook-Source` | Source service (e.g., `user-service`) |
| `X-Webhook-ID` | Unique event UUID |
| `X-Webhook-Timestamp` | ISO timestamp |
| `X-Webhook-Signature` | HMAC-SHA256 signature |

### Signature Verification
```java
// Signature is computed as:
String payload = eventId + "." + timestamp + "." + eventType;
String signature = Base64(HMAC-SHA256(payload, webhookSecret));
```

## Error Handling & Retry

- **Max Retries**: 3 attempts
- **Backoff**: Exponential (1s, 2s, 4s)
- **Failure Behavior**: Log error, don't fail main operation
- **Consistency Model**: Eventual consistency acceptable

## Testing Inter-Service Communication

### 1. Block a user and verify social-graph sync
```bash
# Block user
curl -X POST http://localhost:8081/api/v1/users/1/relationships/blocks/2

# Verify in social-graph-service logs:
# "User 1 blocked user 2 in social graph"
```

### 2. Update category weights and verify feed-service sync
```bash
# Update weights
curl -X PATCH http://localhost:8081/api/v1/users/1/category-weights \
  -H "Content-Type: application/json" \
  -d '{"categoryWeights": {"TECHNOLOGY": 30, "GAMING": 20, "MUSIC": 50}}'

# Response shows normalized weights summing to 100
```

### 3. Check block status from another service
```bash
# From messaging-service perspective
curl http://localhost:8081/api/v1/users/1/relationships/blocks/2/status
# Response: {"isBlocked":true,"isBidirectional":false}
```

## Sequence Diagrams

### Category Weight Update Flow
```
User        user-service       feed-service
  │              │                   │
  │─ PATCH ─────►│                   │
  │  weights     │                   │
  │              │─── normalize ────►│
  │              │   (sum to 100)    │
  │              │                   │
  │              │─── webhook ──────►│
  │              │   (async)         │
  │◄─ response ──│                   │
  │              │                   │
```

### Block User Flow
```
User        user-service    social-graph-service
  │              │                   │
  │─ POST block─►│                   │
  │              │─── save to DB ───►│
  │              │                   │
  │              │─── webhook ──────►│
  │              │   (async)         │
  │              │                   │─── create BLOCKS edge
  │              │                   │─── remove FOLLOWS edges
  │◄─ response ──│                   │
  │              │                   │
```

## Summary

The inter-service communication ensures:
1. **Feed personalization** stays current with category weight changes
2. **Social graph** reflects block/restrict relationships
3. **Messaging** respects blocked user relationships
4. **Comments** can check restricted user status
5. **Media** can verify content access permissions

All communications use:
- Async webhooks for notifications (fire-and-forget with retries)
- Sync HTTP calls for queries (with fallbacks)
- HMAC signatures for security
- Eventual consistency model

