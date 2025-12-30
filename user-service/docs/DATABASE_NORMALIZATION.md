# User Service Database Normalization

## Overview

This document describes the database normalization improvements made to the User Service to reduce data redundancy, improve query performance, and ensure better data integrity.

## Database Normal Forms Applied

### First Normal Form (1NF)
- Eliminated repeating groups (JSON arrays for blocked/restricted users)
- Each column contains atomic values
- Created separate tables for multi-valued attributes

### Second Normal Form (2NF)
- All non-key columns are fully dependent on the primary key
- Removed partial dependencies

### Third Normal Form (3NF)
- Removed transitive dependencies
- Created lookup tables for reference data (genders, pronouns, themes, etc.)

## Schema Changes

### New Lookup/Reference Tables

| Table | Purpose |
|-------|---------|
| `genders` | Normalized gender options |
| `pronouns` | Normalized pronoun options |
| `themes` | UI theme options |
| `two_factor_auth_methods` | 2FA method types |
| `sensitive_content_levels` | Content filtering levels |
| `languages` | Supported languages |
| `content_categories` | Content categories for personalization |
| `notification_types` | Notification type definitions |

### Normalized Relationship Tables

| Old Storage | New Table | Benefits |
|-------------|-----------|----------|
| `user_settings.blocked_user_ids` (JSON) | `user_blocks` | Proper FK constraints, indexable, queryable |
| `user_settings.restricted_user_ids` (JSON) | `user_restrictions` | Better querying, audit trail |
| `user_settings.hidden_story_user_ids` (JSON) | `story_hidden_from` | Bi-directional queries possible |

### Category Weights Normalization

| Old Storage | New Table | Benefits |
|-------------|-----------|----------|
| `user_preferences.category_weights` (JSONB) | `user_category_weights` | Indexable by weight, interaction tracking, **guaranteed to sum to 100** |

**Important**: All category weights for a user are stored as percentages (0-100) and are guaranteed to sum to exactly 100. This normalization is:
- Enforced at application level through the `CategoryWeightService`
- Validated via the `/validation` endpoint
- Auto-normalized when using the merge update (`PATCH`) endpoint

### Additional Improvements

| Old Storage | New Table | Benefits |
|-------------|-----------|----------|
| `users.story_highlights` (ElementCollection) | `user_story_highlights_normalized` | Better metadata, ordering, active/inactive status |
| Multiple boolean notification flags | `user_notification_settings` | Flexible, normalized structure |
| `user_preferences.other_settings_json` (LOB) | `user_preference_extensions` | Typed key-value storage |
| None | `user_audit_log` | Complete audit trail |

## Entity Relationship Diagram

```
┌─────────────────┐
│     users       │
├─────────────────┤
│ id (PK)         │
│ name            │
│ email           │
│ username        │
│ gender → genders.code
│ pronouns → pronouns.code
└────────┬────────┘
         │
         │ 1:N
         ▼
┌─────────────────────────┐
│     user_blocks         │
├─────────────────────────┤
│ blocker_user_id (FK)    │
│ blocked_user_id (FK)    │
│ reason                  │
│ created_at              │
└─────────────────────────┘

┌─────────────────────────┐
│   user_restrictions     │
├─────────────────────────┤
│ restrictor_user_id (FK) │
│ restricted_user_id (FK) │
│ restriction_type        │
│ reason                  │
└─────────────────────────┘

┌─────────────────────────┐
│    story_hidden_from    │
├─────────────────────────┤
│ owner_user_id (FK)      │
│ hidden_user_id (FK)     │
│ created_at              │
└─────────────────────────┘

┌─────────────────────────────┐
│   user_category_weights     │
├─────────────────────────────┤
│ user_id (FK)                │
│ category_code               │
│ weight (decimal)            │
│ interaction_count           │
│ last_interaction_at         │
└─────────────────────────────┘

┌─────────────────────────────────┐
│ user_story_highlights_normalized│
├─────────────────────────────────┤
│ user_id (FK)                    │
│ title                           │
│ cover_image_url                 │
│ sort_order                      │
│ is_active                       │
└─────────────────────────────────┘

┌─────────────────────────────┐
│  user_notification_settings │
├─────────────────────────────┤
│ user_id (FK)                │
│ notification_type (enum)    │
│ is_enabled                  │
└─────────────────────────────┘

┌─────────────────────────────┐
│  user_preference_extensions │
├─────────────────────────────┤
│ user_id (FK)                │
│ setting_key                 │
│ setting_value               │
│ value_type                  │
└─────────────────────────────┘

┌─────────────────────────────┐
│      user_audit_log         │
├─────────────────────────────┤
│ user_id                     │
│ action                      │
│ entity_type                 │
│ entity_id                   │
│ old_values (JSONB)          │
│ new_values (JSONB)          │
│ ip_address                  │
│ user_agent                  │
│ created_at                  │
└─────────────────────────────┘
```

## Benefits

### Performance Improvements

1. **Indexed Queries**: Relationship tables have proper indexes for fast lookups
2. **Reduced I/O**: No need to parse large JSON blobs
3. **Efficient Joins**: Proper FK relationships enable optimized query plans
4. **Caching**: Smaller, normalized data is more cache-friendly

### Data Integrity

1. **FK Constraints**: Prevent orphaned records
2. **CHECK Constraints**: Validate data at database level
3. **Unique Constraints**: Prevent duplicate relationships
4. **Cascade Deletes**: Automatic cleanup of related data

### Query Capabilities

Before (JSON):
```sql
-- Find all users who blocked user 123 (SLOW, cannot use index)
SELECT * FROM user_settings 
WHERE blocked_user_ids::jsonb ? '123';
```

After (Normalized):
```sql
-- Find all users who blocked user 123 (FAST, uses index)
SELECT blocker_user_id FROM user_blocks 
WHERE blocked_user_id = 123;
```

### Audit Trail

The new `user_audit_log` table provides:
- Complete history of all user-related changes
- Before/after values for debugging
- IP address and user agent tracking
- Compliance with data protection regulations

## Migration Path

1. Run `V3__normalize_database_schema.sql` migration
2. Run `V4__migrate_json_to_normalized_tables.sql` to migrate existing data
3. Deploy new entity classes and repositories
4. Update services to use normalized repositories
5. Deprecate old JSON-based columns (can keep for backward compatibility)

## New REST API Endpoints

### User Relationships API (`/api/v1/users/{userId}/relationships`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/blocks/{targetUserId}` | Block a user |
| DELETE | `/blocks/{targetUserId}` | Unblock a user |
| GET | `/blocks` | Get blocked users (paginated) |
| GET | `/blocks/ids` | Get blocked user IDs |
| GET | `/blocks/{targetUserId}/status` | Check block status |
| POST | `/restrictions/{targetUserId}` | Restrict a user |
| DELETE | `/restrictions/{targetUserId}` | Unrestrict a user |
| GET | `/restrictions` | Get restricted users (paginated) |
| GET | `/restrictions/ids` | Get restricted user IDs |
| POST | `/story-hidden/{targetUserId}` | Hide stories from user |
| DELETE | `/story-hidden/{targetUserId}` | Unhide stories from user |
| GET | `/story-hidden` | Get hidden story users |
| GET | `/story-hidden/{viewerId}/can-view` | Check story visibility |

### Category Weights API (`/api/v1/users/{userId}/category-weights`)

**Note**: All weights are percentages (0-100) and must sum to 100 per user.

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/` | Get category weights (includes total sum) |
| GET | `/detailed` | Get weights with interaction data |
| GET | `/top?limit=5` | Get top N categories |
| GET | `/validation` | Check if weights sum to 100 |
| PUT | `/{categoryCode}` | Update single weight |
| PATCH | `/` | Update multiple weights (merge, auto-normalizes to 100) |
| PUT | `/` | Replace all weights (must sum to 100) |
| POST | `/{categoryCode}/interaction` | Record interaction (boosts weight, auto-normalizes) |
| POST | `/initialize` | Initialize default weights (equal distribution = 6.67% each) |
| POST | `/normalize` | Normalize weights to sum to exactly 100 |
| DELETE | `/{categoryCode}` | Delete single weight |
| DELETE | `/` | Delete all weights |

### User Audit API (`/api/v1/users/{userId}/audit`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/` | Get audit logs (paginated) |
| GET | `/recent?limit=10` | Get recent logs |
| GET | `/login-history?limit=10` | Get login history |
| GET | `/by-date-range?startDate=...&endDate=...` | Get logs by date range |
| GET | `/stats` | Get action statistics |

## New Java Components

### Enums (in `domain.reference`)
- `Gender` - Gender options
- `Pronouns` - Pronoun options
- `Theme` - UI theme options
- `TwoFactorAuthMethod` - 2FA methods
- `SensitiveContentLevel` - Content filtering levels
- `ContentCategory` - Content categories
- `NotificationType` - Notification types

### Entities (in `domain.*`)
- `UserBlock` - Block relationships
- `UserRestriction` - Restriction relationships
- `StoryHiddenFrom` - Story visibility
- `UserCategoryWeight` - Category weights
- `StoryHighlight` - Normalized story highlights
- `UserNotificationSetting` - Notification settings
- `UserPreferenceExtension` - Extensible preferences
- `UserAuditLog` - Audit trail

### Repositories (in `infrastructure.repository`)
- `UserBlockRepository`
- `UserRestrictionRepository`
- `StoryHiddenFromRepository`
- `UserCategoryWeightRepository`
- `StoryHighlightRepository`
- `UserNotificationSettingRepository`
- `UserPreferenceExtensionRepository`
- `UserAuditLogRepository`

### Services (in `application.service`)
- `UserRelationshipService` - Manage blocks, restrictions, story visibility
- `UserAuditService` - Audit logging
- `CategoryWeightService` - Category weight management

### Controllers (in `infrastructure.controller`)
- `UserRelationshipController` - REST API for relationships
- `CategoryWeightController` - REST API for category weights
- `UserAuditController` - REST API for audit logs

## Backward Compatibility

The existing `UserSettings` and `UserPreferences` entities are preserved. The new normalized tables can be used alongside the existing structure during migration. Services can gradually migrate to use the normalized repositories.

## Database Migration Files

1. `V3__normalize_database_schema.sql` - Creates new tables, indexes, views, and triggers
2. `V4__migrate_json_to_normalized_tables.sql` - Migrates existing JSON data to normalized tables

## Inter-Service Communication

### Category Weights Synchronization

The `CategoryWeightService` automatically notifies the **feed-service** whenever category weights change. This ensures feed personalization remains consistent across services.

#### Webhook Event Flow

```
┌─────────────────┐     webhook      ┌─────────────────┐
│  user-service   │ ───────────────► │  feed-service   │
│                 │                  │                 │
│ CategoryWeight  │  POST /webhooks/ │ CategoryWeights │
│   Service       │  users/{id}/     │     Store       │
│                 │  categories      │                 │
└─────────────────┘                  └─────────────────┘
```

#### Events Triggering Notifications

| Method | Action | Notification Type |
|--------|--------|-------------------|
| `updateWeights()` | Merge update weights | `replace=false` |
| `replaceWeights()` | Replace all weights | `replace=true` |
| `recordInteraction()` | Boost category weight | `replace=false` |
| `initializeDefaultWeights()` | Create default weights | `replace=true` |
| `normalizeWeights()` | Normalize to sum 100 | `replace=true` |

#### Webhook Payload Structure

```json
{
  "eventId": "uuid",
  "eventType": "user.category_weights.updated",
  "timestamp": "2025-12-30T10:00:00Z",
  "categoryWeights": {
    "Technology": 15.5,
    "Gaming": 12.3,
    "Music": 10.0,
    ...
  },
  "replace": true,
  "totalWeight": 100.0,
  "isNormalized": true
}
```

#### Feed-Service Webhook Endpoint

The feed-service receives webhooks at:
- `POST /webhooks/users/{userId}/categories`

Headers included:
- `X-Webhook-Event`: Event type
- `X-Webhook-Source`: "user-service"
- `X-Webhook-ID`: Unique event ID
- `X-Webhook-Timestamp`: Event timestamp
- `X-Webhook-Signature`: HMAC signature for security

#### Error Handling

- Webhook failures are logged but don't fail the main operation
- Retries: 3 attempts with exponential backoff (1s, 2s, 4s)
- Eventual consistency is acceptable for feed personalization

#### Configuration

In `application.properties`:
```properties
app.webhook.enabled=true
app.webhook.secret=your-secret-key
app.services.feed-service-url=http://feed-service:8083
```

## Future Improvements

1. Add database triggers for automatic audit logging
2. Implement data retention policies for audit logs
3. Add more comprehensive indexes based on query patterns
4. Consider partitioning for large audit tables
5. Add materialized views for common query patterns
6. Implement soft deletes for compliance requirements
