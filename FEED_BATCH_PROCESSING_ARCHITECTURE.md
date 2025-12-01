# Feed Service - Batch Processing Architecture

## Overview

The Feed Service has been enhanced with a batch processing architecture that fetches user metadata and reel metadata, processes reels in category-wise batches through the ML model, and generates a personalized feed based on user's category weights.

## Diagrams

- **Architecture Flow**: `docs/shot-flow.mmd` - High-level service architecture
- **Sequence Diagram**: `docs/feed-batch-sequence.mmd` - Detailed request flow

## Architecture Flow

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                           FEED GENERATION FLOW                                   │
├─────────────────────────────────────────────────────────────────────────────────┤
│                                                                                  │
│  1. FETCH USER METADATA (from user-service)                                     │
│     ├── GET /users/{id}/categories                                              │
│     └── Returns: User ID + Category Weights (Map<String, Double>)               │
│                                                                                  │
│  2. FETCH REEL METADATA (from media-service) ⏳ WAITS FOR ALL                   │
│     ├── GET /media/reels?category=X&size=100 (for each of 15 categories)        │
│     ├── Fetches SEQUENTIALLY, one category at a time                            │
│     ├── ⚠️ DOES NOT PROCEED until ALL categories are fetched                    │
│     └── Returns per reel:                                                        │
│         ├── Static Metadata: id, title, description, creator, URLs              │
│         └── Interaction Metadata: views, likes, shares, watchTime               │
│                                                                                  │
│  3. BATCH BY CATEGORY (only after step 2 completes)                             │
│     ├── Split reels per category                                                │
│     └── Create batches of 50 reels each                                         │
│                                                                                  │
│  4. ML RANKING (Sequential, Category-by-Category)                               │
│     ├── POST /rank/batch (send one category batch at a time)                    │
│     ├── ML model ranks reels within each batch                                  │
│     └── Returns ranked reels with scores per category                           │
│                                                                                  │
│  5. WEIGHT-BASED SELECTION                                                       │
│     ├── Apply user's category weights                                           │
│     ├── Calculate proportional allocation per category                          │
│     └── Select top N reels from each category based on allocation               │
│                                                                                  │
│  6. BUILD MIXED GLOBAL FEED                                                      │
│     ├── INTERLEAVE reels from all categories (not grouped)                      │
│     └── Return final personalized feed                                          │
│                                                                                  │
└─────────────────────────────────────────────────────────────────────────────────┘
```

## Key Components

### 1. DTOs (Data Transfer Objects)

| DTO | Purpose |
|-----|---------|
| `UserMetadataDto` | User ID and category weights from user-service |
| `ReelStaticMetadata` | Static reel data (title, description, URLs) |
| `ReelInteractionMetadata` | Dynamic interaction data (views, likes, shares) |
| `ReelMetadataDto` | Combined static + interaction metadata |
| `CategoryBatchRequest` | Request to ML model with category batch |
| `CategoryBatchResponse` | Response from ML model with ranked reels |

### 2. Services

#### FeedService
Main orchestrator that coordinates the entire feed generation process:
```java
public List<Reel> getFeed(String userId, int count) {
    // 1. Fetch user metadata
    UserMetadataDto userMetadata = userServiceClient.fetchUserMetadata(userId);
    
    // 2. Fetch reels by category
    Map<String, List<Reel>> reelsByCategory = fetchReelsByCategory();
    
    // 3 & 4. Process batches through ML model
    Map<String, List<Reel>> rankedByCategory = batchProcessingService.processInBatches(
        reelsByCategory, userMetadata, count
    );
    
    // 5. Select based on weights
    List<Reel> selectedReels = batchProcessingService.selectByWeights(
        rankedByCategory, userMetadata, count
    );
    
    return selectedReels;
}
```

#### BatchProcessingService
Handles batch creation and ML model communication:
- Splits reels into batches of 50 per category
- Sends batches sequentially to ML model
- Collects and merges ranked results
- Applies weight-based selection
- **INTERLEAVES reels from different categories** (not grouped)

#### BatchMLModelClient
Communicates with the ML model:
- POST `/rank/batch` endpoint
- Fallback scoring if ML unavailable
- Handles response mapping

### 3. Feed Mixing Algorithm

The final feed is **MIXED/INTERLEAVED**, not grouped by category.

#### Before (Grouped - NOT what we want):
```
[Tech1, Tech2, Tech3, Music1, Music2, Sports1, Sports2, ...]
```

#### After (Interleaved - What we implemented):
```
[Tech1, Music1, Sports1, Tech2, Gaming1, Music2, Tech3, ...]
```

#### Algorithm: Weighted Round-Robin Interleaving
1. Sort categories by weight (highest priority first)
2. Cycle through categories in a round-robin fashion
3. Pick one reel from each category per cycle
4. Higher-weight categories appear more frequently due to allocation
5. Result: Varied, engaging feed with natural content mixing

### 4. ML Model Endpoints

#### `/rank` (existing)
Standard ranking endpoint for a list of reels.

#### `/rank/batch` (new)
Category-wise batch ranking endpoint:
```json
// Request
{
  "category": "Technology",
  "reels": [...],
  "boxParams": {
    "wViews": 1.0,
    "wLikes": 2.0,
    "wWatchTime": 3.0,
    "wShares": 1.5
  },
  "batchNumber": 1,
  "totalBatches": 2
}

// Response
{
  "category": "Technology",
  "ranked_reels": [...],
  "batch_number": 1,
  "total_batches": 2
}
```

## Category Weights

### Default Weights
15 categories with equal distribution (~6.67% each):
- Photography, Technology, Travel, Food, Fashion
- Gaming, Sports, Health, Education, ArtAndDesign
- Business, Music, Science, Politics, Lifestyle

### Weight-Based Selection Algorithm
```
1. Normalize weights for present categories (sum = 1.0)
2. Calculate allocation: floor(weight × targetCount) per category
3. Distribute remaining slots by largest fractional parts
4. Select top N reels from each category's ranked list
5. Fill any remaining slots via round-robin
```

## Box Parameters (per Category)

Different categories have optimized scoring weights:

| Category Type | wViews | wLikes | wWatchTime | wShares |
|--------------|--------|--------|------------|---------|
| Default | 1.0 | 2.0 | 3.0 | 1.5 |
| Music/Gaming | 1.0 | 2.5 | 4.0 | 1.5 |
| News/Politics | 2.0 | 2.0 | 2.0 | 2.5 |
| Education/Science | 1.0 | 1.5 | 4.5 | 1.5 |
| Sports/Health | 1.0 | 3.0 | 3.0 | 2.0 |

## Configuration

| Parameter | Default | Description |
|-----------|---------|-------------|
| `REELS_PER_CATEGORY` | 100 | Reels fetched per category from media-service |
| `DEFAULT_BATCH_SIZE` | 50 | Reels per batch sent to ML model |

## Error Handling

1. **User metadata fetch fails**: Returns default equal weights
2. **Media service unavailable**: Falls back to generated candidate reels
3. **ML model unavailable**: Uses fallback weighted scoring algorithm
4. **Empty category**: Skipped in processing

## Service Communication

```
Feed Service ──GET──> User Service (/users/{id}/categories)
     │
     └──GET──> Media Service (/media/reels?category=X)
     │
     └──POST──> ML Service (/rank/batch)
```

## Files Modified/Created

### New Files
- `feed-service/.../dto/UserMetadataDto.java`
- `feed-service/.../dto/ReelStaticMetadata.java`
- `feed-service/.../dto/ReelInteractionMetadata.java`
- `feed-service/.../dto/ReelMetadataDto.java`
- `feed-service/.../dto/CategoryBatchRequest.java`
- `feed-service/.../dto/CategoryBatchResponse.java`
- `feed-service/.../feed/BatchProcessingService.java`
- `feed-service/.../feed/BatchMLModelClient.java`

### Modified Files
- `feed-service/.../feed/FeedService.java` - Added batch processing flow
- `feed-service/.../external/UserServiceClient.java` - Added `fetchUserMetadata()`
- `ml-model/main.py` - Added `/rank/batch` endpoint
- `docs/shot-flow.mmd` - Updated architecture diagram

## Usage

```java
// Get personalized feed for user
List<Reel> feed = feedService.getFeed("userId", 20);

// Legacy method (backward compatible)
List<Reel> legacyFeed = feedService.getFeedLegacy("userId", 20);
```

