# Quick Reference: Frontend Interaction API

## 🎯 Endpoint

```
POST /api/media/reels/{id}/interaction?type={TYPE}
```

---

## 📋 Interaction Types

| Type | Description | Database Update |
|------|-------------|-----------------|
| `VIEW` | User watched the video | `views++` |
| `LIKE` | User clicked like | `likes++` |
| `SHARE` | User shared the reel | `shares++` |

---

## 💻 Frontend Examples

### Like Button

```typescript
const likeReel = async (reelId: number) => {
  const response = await fetch(
    `http://localhost:8080/api/media/reels/${reelId}/interaction?type=LIKE`,
    {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${getJwtToken()}`,
        'Content-Type': 'application/json'
      }
    }
  );
  
  if (response.ok) {
    setLikes(prev => prev + 1);
  }
};
```

### Auto-Record View

```typescript
<video 
  src={reel.mediaUrl}
  onPlay={() => {
    fetch(
      `http://localhost:8080/api/media/reels/${reel.id}/interaction?type=VIEW`,
      {
        method: 'POST',
        headers: { 'Authorization': `Bearer ${getJwtToken()}` }
      }
    );
  }}
/>
```

### Share Button

```typescript
const shareReel = async (reel: Reel) => {
  // 1. Record share
  await fetch(
    `http://localhost:8080/api/media/reels/${reel.id}/interaction?type=SHARE`,
    {
      method: 'POST',
      headers: { 'Authorization': `Bearer ${getJwtToken()}` }
    }
  );
  
  // 2. Native share
  navigator.share({
    title: reel.title,
    url: `${window.location.origin}/reels/${reel.id}`
  });
};
```

---

## 🔒 Authentication

**Required:** JWT token in `Authorization` header

```
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
```

Get token from login:
```typescript
const login = async (username: string, password: string) => {
  const response = await fetch('http://localhost:8080/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ identifier: username, password })
  });
  
  const data = await response.json();
  return data.token; // Store this token
};
```

---

## 📊 Response

**Success:** `202 Accepted`
```http
HTTP/1.1 202 Accepted
Content-Length: 0
```

**Error:** `404 Not Found` (reel doesn't exist)
```json
{
  "error": "Reel not found: 999"
}
```

**Error:** `401 Unauthorized` (invalid/missing token)
```json
{
  "error": "Unauthorized"
}
```

---

## 🧪 Test Commands

```bash
# Get JWT token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  | jq -r '.token')

# Like a reel
curl -X POST "http://localhost:8080/api/media/reels/1/interaction?type=LIKE" \
  -H "Authorization: Bearer $TOKEN"

# View a reel
curl -X POST "http://localhost:8080/api/media/reels/1/interaction?type=VIEW" \
  -H "Authorization: Bearer $TOKEN"

# Share a reel
curl -X POST "http://localhost:8080/api/media/reels/1/interaction?type=SHARE" \
  -H "Authorization: Bearer $TOKEN"

# Get updated stats
curl -s "http://localhost:8080/api/media/reels/1" \
  -H "Authorization: Bearer $TOKEN" | jq '{id, title, views, likes, shares, score}'
```

---

## 📈 Engagement Score

**Formula:**
```
likeRate = likes / views
shareRate = shares / views
score = (likeRate × 0.3 + shareRate × 0.7) × 100
```

**Range:** 0 - 100

**Example:**
- 1000 views, 200 likes, 100 shares
- Like rate: 20%, Share rate: 10%
- Score: (0.20 × 0.3 + 0.10 × 0.7) × 100 = **13.0**

---

## ⚡ Performance Tips

1. **Optimistic Updates:** Update UI immediately, don't wait for response
2. **Debounce:** Prevent multiple rapid clicks
3. **Error Handling:** Rollback UI if request fails
4. **Retry Logic:** Retry failed requests (network issues)

---

## 🎯 Complete React Component Example

```typescript
import { useState } from 'react';

interface Reel {
  id: number;
  title: string;
  mediaUrl: string;
  thumbnailUrl: string;
  views: number;
  likes: number;
  shares: number;
}

const ReelPlayer = ({ reel }: { reel: Reel }) => {
  const [stats, setStats] = useState({
    views: reel.views,
    likes: reel.likes,
    shares: reel.shares
  });
  const [isLiked, setIsLiked] = useState(false);
  
  const getToken = () => localStorage.getItem('jwt_token');
  
  const recordInteraction = async (type: 'VIEW' | 'LIKE' | 'SHARE') => {
    try {
      const response = await fetch(
        `http://localhost:8080/api/media/reels/${reel.id}/interaction?type=${type}`,
        {
          method: 'POST',
          headers: {
            'Authorization': `Bearer ${getToken()}`,
            'Content-Type': 'application/json'
          }
        }
      );
      
      return response.ok;
    } catch (error) {
      console.error(`Failed to record ${type}:`, error);
      return false;
    }
  };
  
  const handleLike = async () => {
    if (isLiked) return; // Prevent double-like
    
    // Optimistic update
    setStats(prev => ({ ...prev, likes: prev.likes + 1 }));
    setIsLiked(true);
    
    const success = await recordInteraction('LIKE');
    
    if (!success) {
      // Rollback on failure
      setStats(prev => ({ ...prev, likes: prev.likes - 1 }));
      setIsLiked(false);
    }
  };
  
  const handleShare = async () => {
    const success = await recordInteraction('SHARE');
    
    if (success) {
      setStats(prev => ({ ...prev, shares: prev.shares + 1 }));
      
      // Show native share dialog
      if (navigator.share) {
        await navigator.share({
          title: reel.title,
          url: `${window.location.origin}/reels/${reel.id}`
        });
      }
    }
  };
  
  return (
    <div className="reel-player">
      <video
        src={reel.mediaUrl}
        poster={reel.thumbnailUrl}
        controls
        onPlay={() => recordInteraction('VIEW')}
      />
      
      <div className="interactions">
        <button 
          onClick={handleLike}
          className={isLiked ? 'liked' : ''}
          disabled={isLiked}
        >
          {isLiked ? '❤️' : '🤍'} {stats.likes}
        </button>
        
        <button onClick={handleShare}>
          🔗 Share ({stats.shares})
        </button>
        
        <div className="views">
          👁️ {stats.views} views
        </div>
      </div>
    </div>
  );
};

export default ReelPlayer;
```

---

**Status:** ✅ Ready to use  
**Documentation:** See FRONTEND_INTERACTION_FLOW.md for details

