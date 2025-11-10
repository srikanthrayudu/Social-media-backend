# Feed Service - Restructuring Action Plan

## Current Status
The restructuring has been **partially completed** with the new clean architecture files created, but there are file concatenation issues that need manual cleanup.

## Issues to Fix

### Files with Mixed Content (Need to be split)
1. **MediaType.java** - Contains both MediaType enum and Reel class
2. **BoxParams.java** - Contains both BoxParams class and InteractionType enum  
3. **WebClientConfig.java** - Contains both WebClientConfig and CategoryWeightsStore
4. **MediaServiceClient.java** - Contains both MediaServiceClient and UserServiceClient  
5. Several other files have duplicate content appended

### Old Files to Delete
After verification, delete these old structure files:
- `src/main/java/com/pm/feedservice/model/` (entire directory)
- `src/main/java/com/pm/feedservice/service/` (entire directory except those still needed temporarily)
- `src/main/java/com/pm/feedservice/dto/` (old DTOs - keep application/dto)
- `src/main/java/com/pm/feedservice/config/` (old config)
- `src/main/java/com/pm/feedservice/controller/` (old controller - keep application/controller)

## Action Steps

### Step 1: Fix File Concatenation Issues

Each of these files needs to contain ONLY its intended class:

**domain/content/MediaType.java** - Should ONLY contain:
```java
package com.pm.feedservice.domain.content;

public enum MediaType {
    REEL, POST, VIDEO, IMAGE
}
```

**domain/content/Reel.java** - Already correct

**domain/interaction/InteractionType.java** - Should ONLY contain:
```java
package com.pm.feedservice.domain.interaction;

public enum InteractionType {
    VIEW, LIKE, SHARE, COMMENT, WATCH_TIME
}
```

**domain/feed/BoxParams.java** - Should ONLY contain BoxParams class (no InteractionType)

**infrastructure/cache/CategoryWeightsStore.java** - Should ONLY contain CategoryWeightsStore (no other classes)

**infrastructure/config/WebClientConfig.java** - Should ONLY contain WebClientConfig (no CategoryWeightsStore)

**infrastructure/external/MediaServiceClient.java** - Should ONLY contain MediaServiceClient (no UserServiceClient)

**infrastructure/external/UserServiceClient.java** - Should ONLY contain UserServiceClient

**application/dto/ReelDto.java** - Should ONLY contain ReelDto record

**application/dto/InteractionRequest.java** - Should ONLY contain InteractionRequest class

**application/interaction/InteractionService.java** - Should ONLY contain InteractionService class

**application/feed/FeedAssembler.java** - Should ONLY contain FeedAssembler class

**application/feed/FeedRankingService.java** - Should ONLY contain FeedRankingService class (no CategoryBox or FeedAssembler code)

### Step 2: Verify All Files Are Clean

Run this command to check each file:
```powershell
Get-ChildItem -Path "src\main\java\com\pm\feedservice\application" -Recurse -Filter *.java | ForEach-Object { 
    Write-Host "--- $($_.Name) ---"; 
    Get-Content $_.FullName  | Select-Object -Last 5 
}
```

Look for:
- Multiple package declarations
- Multiple class/interface/enum declarations in one file
- Unmatched braces

### Step 3: Clean Compile

Once files are clean:
```bash
mvn clean compile -DskipTests
```

### Step 4: Remove Old Files

After successful compilation, delete old structure:
```bash
rm -r src/main/java/com/pm/feedservice/model
rm -r src/main/java/com/pm/feedservice/service  
rm -r src/main/java/com/pm/feedservice/dto
rm -r src/main/java/com/pm/feedservice/config
rm -r src/main/java/com/pm/feedservice/controller
```

### Step 5: Run Tests

```bash
mvn test
```

## New Architecture Benefits

✅ **Clear Separation**: Domain, Application, Infrastructure layers
✅ **Testability**: Each layer can be tested independently
✅ **Maintainability**: Easy to locate and modify functionality
✅ **Scalability**: Clear guidelines for adding new features
✅ **Framework Independence**: Domain layer has no Spring dependencies

## Files Created (New Structure)

### Domain Layer
- ✅ domain/content/Reel.java
- ✅ domain/content/MediaType.java  
- ✅ domain/interaction/InteractionType.java
- ✅ domain/feed/BoxParams.java

### Application Layer
- ✅ application/dto/ReelDto.java
- ✅ application/dto/ReelMapper.java
- ✅ application/dto/InteractionRequest.java
- ✅ application/dto/CategoryWeightsUpdateRequest.java
- ✅ application/feed/FeedService.java
- ✅ application/feed/FeedAssembler.java
- ✅ application/feed/FeedRankingService.java
- ✅ application/interaction/InteractionService.java
- ✅ application/recommendation/RecommendationService.java
- ✅ application/recommendation/MLModelClient.java
- ✅ application/controller/FeedController.java

### Infrastructure Layer
- ✅ infrastructure/external/UserServiceClient.java
- ✅ infrastructure/external/MediaServiceClient.java
- ✅ infrastructure/cache/CategoryWeightsStore.java
- ✅ infrastructure/config/WebClientConfig.java
- ✅ infrastructure/exception/GlobalExceptionHandler.java

## Quick Fix Script

You can manually fix each file or use an IDE's "Find in Files" feature to:
1. Search for "package com.pm.feedservice" and verify each file has only ONE package declaration
2. Search for "public class" / "public enum" / "public record" and verify each file has only ONE public type
3. Check that file names match their public type names

## Testing After Fix

The service should:
1. ✅ Compile without errors
2. ✅ All existing tests pass
3. ✅ Spring Boot starts successfully
4. ✅ API endpoints respond correctly
5. ✅ Integration with ML service works
6. ✅ Integration with User/Media services works

## Documentation Created
- ✅ RESTRUCTURING_SUMMARY.md - Complete restructuring documentation
- ✅ flow-clean-architecture.mmd - Updated architecture diagram
- ✅ RESTRUCTURING_ACTION_PLAN.md - This file

## Next Steps After Cleanup
1. Add JPA repositories in `infrastructure/persistence/`
2. Implement event publishing in `infrastructure/event/`
3. Add analytics services in `application/analytics/`
4. Implement Redis caching in `infrastructure/cache/`

