from fastapi.testclient import TestClient
from main import app

client = TestClient(app)

# Health check
r1 = client.get('/health')
print('GET /health =>', r1.status_code, r1.json())

# Rank request
req = {
    "reels": [
        {"id": 1, "title": "A", "views": 1000, "likes": 120, "watchTime": 85.5, "shares": 10, "category": "Tech"},
        {"id": 2, "title": "B", "views": 500, "likes": 80, "watchTime": 120.0, "shares": 20, "category": "Music"}
    ],
    "boxParams": {"wViews": 1.0, "wLikes": 1.0, "wWatchTime": 1.0, "wShares": 1.0}
}

r2 = client.post('/rank', json=req)
print('POST /rank =>', r2.status_code)
print(r2.json())
