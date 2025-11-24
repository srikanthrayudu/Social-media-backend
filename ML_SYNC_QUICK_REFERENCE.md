# ML Model Feed Service Synchronization - Quick Reference

## What Changed?

### New Fields Added to Reel Model

| Field | Type | Description | Required |
|-------|------|-------------|----------|
| `description` | string | Content description | Optional |
| `creatorId` | string | Creator's user ID | Optional |
| `mediaUrl` | string | Video file URL | Optional |
| `thumbnailUrl` | string | Thumbnail image URL | Optional |

## Testing

### 1. Quick Integration Test
```bash
cd /home/srikanth/startup/social-backend/ml-model
python3 integration_test.py
```
**Expected:** All tests pass, shows ranking results

### 2. Validation Test (requires dependencies)
```bash
cd /home/srikanth/startup/social-backend/ml-model
python3 validate_changes.py
```
**Expected:** All validations pass

### 3. Client Test (requires server running)
```bash
cd /home/srikanth/startup/social-backend/ml-model
python3 client-test.py
```
**Expected:** Health check OK, ranking returns results

## Docker Rebuild

### Rebuild ML Model Service
```bash
cd /home/srikanth/startup/social-backend
docker-compose build ml-model
```

### Start Services
```bash
docker-compose up -d
```

### Check Logs
```bash
docker-compose logs -f ml-model
```

## Files Modified

1. `ml-model/presentation/dtos/api_dtos.py` - Added 4 fields to ReelDTO
2. `ml-model/domain/entities/reel.py` - Added 4 fields to Reel entity
3. `ml-model/domain/entities/enhanced_reel.py` - Added 2 fields to EnhancedReel
4. `ml-model/presentation/mappers/dto_mappers.py` - Updated both mappers
5. `ml-model/client-test.py` - Updated test data

## Verification Checklist

- [x] Integration test passes ✅
- [x] All fields properly mapped ✅
- [x] Backward compatible ✅
- [x] Documentation created ✅
- [ ] Docker build succeeds
- [ ] End-to-end test with Feed Service

## API Example

### Request to ML Model
```json
{
  "reels": [
    {
      "id": "123",
      "title": "Sample Video",
      "description": "Video description",
      "creatorId": "user456",
      "views": 1000,
      "likes": 100,
      "watchTime": 45.5,
      "shares": 10,
      "category": "Tech",
      "mediaUrl": "https://example.com/video.mp4",
      "thumbnailUrl": "https://example.com/thumb.jpg"
    }
  ],
  "boxParams": {
    "wViews": 1.0,
    "wLikes": 2.0,
    "wWatchTime": 1.5,
    "wShares": 2.5
  }
}
```

### Response from ML Model
```json
{
  "ranked_reels": [
    {
      "id": "123",
      "title": "Sample Video",
      "description": "Video description",
      "creatorId": "user456",
      "views": 1000,
      "likes": 100,
      "watchTime": 45.5,
      "shares": 10,
      "category": "Tech",
      "score": 5.25,
      "mediaUrl": "https://example.com/video.mp4",
      "thumbnailUrl": "https://example.com/thumb.jpg"
    }
  ]
}
```

## Key Points

✅ **All new fields are OPTIONAL** - Backward compatible
✅ **Metadata preserved** - All fields pass through ranking unchanged
✅ **Only score changes** - ML model updates the score field
✅ **Java ↔ Python mapping** - Mappers handle camelCase ↔ snake_case conversion

## Next Steps

1. **Rebuild Docker:** `docker-compose build ml-model`
2. **Test integration:** Verify Feed Service can communicate with ML Model
3. **Monitor logs:** Check for any serialization errors
4. **Deploy:** Deploy updated ML Model service

## Troubleshooting

### Fields Not Showing Up
- Check mapper is converting field names correctly
- Verify DTOs include all fields
- Check JSON serialization

### Deserialization Errors
- Ensure Pydantic models match Java POJOs
- Check field types match (string, int, float)
- Verify optional fields use `| None` or `Optional[T]`

### Docker Build Fails
- Check requirements.txt includes pydantic
- Verify Python version (3.11)
- Review Dockerfile syntax

## Support

For detailed documentation, see:
- `ML_MODEL_FEED_SERVICE_SYNC.md` - Complete synchronization guide
- `integration_test.py` - Integration test examples
- `validate_changes.py` - Validation examples

