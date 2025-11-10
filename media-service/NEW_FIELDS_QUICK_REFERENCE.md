# Media Service - New Fields Quick Reference

## 🆕 Newly Added Fields

### 1. Language (`language`)
- **Type**: String
- **Required**: No (optional)
- **Default**: null
- **Example Values**: `"en"`, `"es"`, `"fr"`, `"de"`, `"hi"`, `"ja"`
- **Use Case**: Multi-language content support, language-based filtering
- **Database Column**: `metadata_language`

```bash
# Upload with language
curl -X POST http://localhost:8082/media/reels \
  -F "file=@video.mp4" \
  -F "creatorId=user123" \
  -F "title=Spanish Tutorial" \
  -F "language=es"
```

---

### 2. Visibility (`visibility`)
- **Type**: String
- **Required**: No (optional)
- **Default**: `"PUBLIC"`
- **Allowed Values**: `"PUBLIC"`, `"PRIVATE"`, `"UNLISTED"`
- **Use Case**: Access control, privacy settings
- **Database Column**: `metadata_visibility`

```bash
# Upload private video
curl -X POST http://localhost:8082/media/reels \
  -F "file=@video.mp4" \
  -F "creatorId=user123" \
  -F "title=Private Video" \
  -F "visibility=PRIVATE"
```

**Visibility Modes**:
- **PUBLIC**: Everyone can see it
- **PRIVATE**: Only creator can see it
- **UNLISTED**: Accessible via direct link only

---

### 3. Location (`location`)
- **Type**: String
- **Required**: No (optional)
- **Default**: null
- **Example Values**: `"New York"`, `"Tokyo, Japan"`, `"Eiffel Tower, Paris"`
- **Use Case**: Location-based discovery, geo-tagging
- **Database Column**: `metadata_location`

```bash
# Upload with location
curl -X POST http://localhost:8082/media/reels \
  -F "file=@video.mp4" \
  -F "creatorId=user123" \
  -F "title=Travel Vlog" \
  -F "location=Paris, France"
```

---

## 📋 Complete Field List

| Field | Type | Required | Default | New? |
|-------|------|----------|---------|------|
| creatorId | String | ✅ Yes | - | Existing |
| title | String | ✅ Yes | - | Existing |
| description | String | ❌ No | null | Existing |
| hashtags | List<String> | ❌ No | [] | Existing |
| tags | List<String> | ❌ No | [] | Existing |
| categoryBoxes | List<String> | ❌ No | [] | Existing |
| duration | long | ❌ No | 0 | Existing |
| uploadTimestamp | Instant | Auto | now() | Existing |
| **language** | String | ❌ No | null | ✅ **NEW** |
| **visibility** | String | ❌ No | "PUBLIC" | ✅ **NEW** |
| **location** | String | ❌ No | null | ✅ **NEW** |

---

## 🧪 Testing Examples

### Example 1: Upload with All New Fields
```bash
curl -X POST http://localhost:8082/media/reels \
  -F "file=@video.mp4" \
  -F "creatorId=user123" \
  -F "title=Complete Example" \
  -F "description=Video with all fields" \
  -F "language=en" \
  -F "visibility=PUBLIC" \
  -F "location=New York" \
  -F "hashtags=demo" \
  -F "tags=test"
```

### Example 2: Private Video in Spanish
```bash
curl -X POST http://localhost:8082/media/reels \
  -F "file=@video.mp4" \
  -F "creatorId=user456" \
  -F "title=Video Privado" \
  -F "language=es" \
  -F "visibility=PRIVATE"
```

### Example 3: Travel Video
```bash
curl -X POST http://localhost:8082/media/reels \
  -F "file=@travel.mp4" \
  -F "creatorId=traveler99" \
  -F "title=Tokyo Adventure" \
  -F "language=ja" \
  -F "location=Tokyo, Japan" \
  -F "hashtags=travel" \
  -F "hashtags=japan"
```

---

## 📊 Response Structure

When you retrieve a reel, you'll get all fields including the new ones:

```json
{
  "id": 1,
  "creatorId": "user123",
  "title": "My Video",
  "description": "Description",
  "type": "reel",
  "mediaUrl": "https://cdn.example.com/videos/1.mp4",
  "thumbnailUrl": "https://cdn.example.com/thumbnails/1.jpg",
  "hashtags": ["tech"],
  "tags": ["java"],
  "categoryBoxes": ["Education"],
  "uploadTimestamp": "2025-11-08T10:30:00Z",
  "duration": 45,
  "durationUnit": "seconds",
  "language": "en",          ← NEW
  "visibility": "PUBLIC",    ← NEW
  "location": "New York",    ← NEW
  "views": 0,
  "likes": 0,
  "shares": 0,
  "score": 0.0,
  "status": "READY"
}
```

---

## 🗄️ Database Columns

New columns in `reels` table:

```sql
metadata_language VARCHAR(255)     -- Language code
metadata_visibility VARCHAR(255)   -- PUBLIC/PRIVATE/UNLISTED
metadata_location VARCHAR(255)     -- Free-form location text
```

---

## 🔍 Future Query Capabilities

These new fields enable:

1. **Language Filtering** (future):
   ```
   GET /media/reels?language=en
   ```

2. **Visibility Filtering** (future):
   ```
   GET /media/reels?visibility=PUBLIC
   ```

3. **Location Search** (future):
   ```
   GET /media/reels?location=New York
   ```

---

## ✅ Backward Compatibility

✅ All new fields are **optional**  
✅ Existing API calls work without changes  
✅ Default values ensure smooth operation  
✅ No breaking changes for existing clients

---

**Quick Reference Version**: 1.0  
**Last Updated**: November 8, 2025  
**Status**: ✅ All fields implemented and tested

