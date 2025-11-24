from fastapi.testclient import TestClient
from main import app

client = TestClient(app)

# Health check
r1 = client.get('/health')
print('GET /health =>', r1.status_code, r1.json())

# Rank request
req = {
    "reels": [
        {
            "id": 1,
            "title": "A",
            "description": "Tech video about AI",
            "creatorId": "user123",
            "views": 1000,
            "likes": 120,
            "watchTime": 85.5,
            "shares": 10,
            "category": "Tech",
            "mediaUrl": "https://example.com/video1.mp4",
            "thumbnailUrl": "https://example.com/thumb1.jpg"
        },
        {
            "id": 2,
            "title": "B",
            "description": "Music video compilation",
            "creatorId": "user456",
            "views": 500,
            "likes": 80,
            "watchTime": 120.0,
            "shares": 20,
            "category": "Music",
            "mediaUrl": "https://example.com/video2.mp4",
            "thumbnailUrl": "https://example.com/thumb2.jpg"
        }
    ],
    "boxParams": {"wViews": 1.0, "wLikes": 1.0, "wWatchTime": 1.0, "wShares": 1.0}
}

r2 = client.post('/rank', json=req)
print('POST /rank =>', r2.status_code)
print(r2.json())
