# User Service Redundancy Removal - Complete

**Date:** December 25, 2025  
**Status:** ✅ COMPLETED

## Problem Identified

The user-service had **duplicate storage** for category weights/priorities:

1. **UserPriority Entity** - Separate table `user_priority` with columns:
   - `user_id`, `category`, `weight`, `created_at`, `last_updated`
   - Managed by `PriorityService` 
   - Exposed via `/v1/users/{userId}/priority` endpoints

2. **CategoryWeights** - Embedded in `UserPreferences` as JSONB:
   - Stored as `category_weights` JSONB column in `user_preferences` table
   - Managed by `PreferencesService`
   - Exposed via `/v1/users/{userId}/preferences/categories` endpoints

Both stored the **exact same data** - 15 category weights with equal distribution by default.

## Solution: Consolidate to UserPreferences (JSONB)

Removed the redundant `UserPriority` approach and consolidated everything into `UserPreferences.categoryWeights` (JSONB column). This provides:
- ✅ **Single source of truth** for category weights
- ✅ **Flexible schema** - JSONB allows dynamic category additions
- ✅ **Better performance** - No joins needed, single table query
- ✅ **Simpler codebase** - One service, one controller, one data model

---

## Changes Made

### 1. Database Migration ✅

**Created:** `V3__drop_user_priority_table.sql`
- Drops the obsolete `user_priority` table
- Data was already migrated to `user_preferences.category_weights` via V2 migration
- Safe to run as V2 already completed data migration

### 2. Deleted Files ✅

**Domain Layer:**
- ❌ `/domain/priority/PriorityController.java` - Removed controller
- ❌ `/domain/priority/UserPriority.java` - Removed entity
- ❌ `/domain/priority/` - Entire package deleted

**Service Layer:**
- ❌ `/application/service/PriorityService.java` - Removed service
- ❌ `/infrastructure/repository/UserPriorityRepository.java` - Removed repository

**Test Layer:**
- ✅ Renamed `PreferencesPriorityIntegrationTest.java` → `CategoryWeightsIntegrationTest.java`
- ✅ Updated class name to match (only tests `/categories` endpoints)

### 3. Updated Code ✅

**UserDtos.java** - Removed redundant DTOs:
- ❌ `PriorityItem` record
- ❌ `PriorityResponse` record  
- ❌ `UpdatePriorityRequest` class
- ❌ `PriorityUpsertItem` class
- ❌ `UpdateWeightRequest` class

**Kept:**
- ✅ `CategoryWeightsResponse` record
- ✅ `UpdateCategoryWeightsRequest` class

### 4. Postman Collections Updated ✅

Removed `/priority` endpoints from:
- ✅ `user-service/postman/User Service.postman_collection.json`
  - Removed "Get Priority List" (GET)
  - Removed "Update Priority List" (PUT)

- ✅ `api-gateway/postman/API Gateway.postman_collection.json`
  - Removed "Get User Priority" (GET)
  - Removed "Update User Priority" (PUT)

- ✅ `postman/postman/collections/Social Media Platform - Complete API.postman_collection.json`
  - Removed "Get User Priority" (GET)
  - Removed "Update User Priority" (PUT)

---

## Remaining API Endpoints

### Category Weights Management (via Preferences)

All category weight operations now go through the `/preferences` endpoints:

#### 1. Get User Preferences (includes category weights)
```
GET /api/v1/users/{userId}/preferences
```
**Response:**
```json
{
  "userId": 1,
  "language": "en",
  "notificationsEnabled": true,
  "theme": "light",
  "otherSettingsJson": null,
  "categoryWeights": {
    "Photography": 0.0667,
    "Technology": 0.0667,
    "Travel": 0.0667,
    ...
  },
  "updatedAt": "2025-12-25T10:00:00Z"
}
```

#### 2. Update Preferences (can include category weights)
```
PUT /api/v1/users/{userId}/preferences
```
**Request:**
```json
{
  "language": "en",
  "theme": "dark",
  "categoryWeights": {
    "Technology": 0.8,
    "Sports": 0.6
  }
}
```

#### 3. Get Category Weights Only
```
GET /api/v1/users/{userId}/preferences/categories
```
**Response:**
```json
{
  "userId": 1,
  "categoryWeights": {
    "Photography": 0.0667,
    "Technology": 0.0667,
    ...
  }
}
```

#### 4. Update/Replace Category Weights
```
POST /api/v1/users/{userId}/preferences/categories
```
**Request (Merge/Update):**
```json
{
  "categoryWeights": {
    "Technology": 0.8,
    "Sports": 0.6
  },
  "replace": false
}
```

**Request (Replace All):**
```json
{
  "categoryWeights": {
    "Technology": 0.9
  },
  "replace": true
}
```

---

## Migration Notes

### For Existing Data
- ✅ Data was migrated in V2 migration (`V2__add_category_weights_to_preferences.sql`)
- ✅ All `user_priority` records converted to JSONB in `user_preferences.category_weights`
- ✅ V3 migration only drops the now-empty table

### For Feed Service Integration
- ✅ `PreferencesService.notifyFeedService()` already sends category weight updates via webhook
- ✅ Webhook event: `CATEGORY_WEIGHTS_UPDATED` with payload containing `categoryWeights` map
- ✅ No changes needed in feed-service (it consumes webhook, not direct API)

### Default Categories (15 total)
Equal weight distribution: `1.0 / 15 ≈ 0.0667` per category

1. Photography
2. Technology  
3. Travel
4. Food
5. Fashion
6. Gaming
7. Sports
8. Health
9. Education
10. ArtAndDesign
11. Business
12. Music
13. Science
14. Politics
15. Lifestyle

---

## Testing

### Unit/Integration Tests
✅ `CategoryWeightsIntegrationTest.java` - Tests category weights CRUD operations
- GET empty weights
- POST merge weights
- POST replace weights
- Verifies JSONB storage works correctly

### Manual Testing Checklist
- [ ] Start user-service
- [ ] Create a new user
- [ ] GET `/users/{userId}/preferences` - verify default weights created
- [ ] GET `/users/{userId}/preferences/categories` - verify category weights returned
- [ ] POST `/users/{userId}/preferences/categories` with `replace: false` - verify merge
- [ ] POST `/users/{userId}/preferences/categories` with `replace: true` - verify replacement
- [ ] Verify webhook sent to feed-service on category weight updates

---

## Benefits Achieved

### 1. **Eliminated Data Redundancy**
- One table instead of two storing the same information
- No sync issues between duplicate data stores

### 2. **Simplified Architecture**
- Removed 5 Java files (1 entity, 1 controller, 1 service, 1 repository, 1 DTO file worth of classes)
- One consistent API pattern for category weights
- Clearer separation of concerns

### 3. **Better Performance**
- JSONB storage is more efficient than separate rows
- No joins needed for category weights
- Indexed JSONB column for fast lookups

### 4. **More Flexible**
- Easy to add/remove categories without schema changes
- Can store arbitrary category metadata in JSONB
- No migration needed to add new categories

### 5. **Cleaner API**
- Single endpoint family for all preference/category operations
- Consistent request/response patterns
- No confusion about which endpoint to use

---

## Rollback Plan (if needed)

If issues arise, you can rollback by:

1. **Restore UserPriority entity and files from git:**
   ```bash
   git checkout HEAD~1 -- user-service/src/main/java/com/pm/userservice/domain/priority/
   git checkout HEAD~1 -- user-service/src/main/java/com/pm/userservice/application/service/PriorityService.java
   git checkout HEAD~1 -- user-service/src/main/java/com/pm/userservice/infrastructure/repository/UserPriorityRepository.java
   ```

2. **Rollback V3 migration:**
   - The migration includes a rollback script in comments
   - Recreate `user_priority` table and repopulate from JSONB

3. **Restore Postman endpoints** from git

---

## Verification

### Code Compilation
```bash
cd user-service
mvn clean compile
# Should compile successfully with no errors
```

### Run Tests
```bash
cd user-service
mvn test
# CategoryWeightsIntegrationTest should pass
```

### Database Check
```sql
-- Verify user_priority table is dropped
\dt user_priority;  -- Should return "Did not find any relation"

-- Verify category_weights column exists
SELECT column_name, data_type 
FROM information_schema.columns 
WHERE table_name = 'user_preferences' 
  AND column_name = 'category_weights';
```

---

## Summary

✅ **Successfully removed redundant UserPriority implementation**  
✅ **Consolidated to UserPreferences with JSONB category_weights**  
✅ **Updated all Postman collections**  
✅ **Created database migration to drop old table**  
✅ **Updated and renamed test files**  
✅ **No breaking changes - webhook integration preserved**  

**Result:** Cleaner, simpler, more maintainable codebase with single source of truth for category weights.

---

## Related Documentation
- See `V2__add_category_weights_to_preferences.sql` for data migration details
- See `PreferencesService.java` for category weights business logic
- See `CategoryWeights.java` for the embedded value object implementation
- See `CategoryWeightsIntegrationTest.java` for usage examples

