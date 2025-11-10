# Feed Service

This service assembles a ranked feed of reels. It integrates:
- Media Service for reel candidates
- User Service for per-user category weights (JSONB)
- Python ML service for ranking within category boxes (with local fallback)

Key behaviors:
- Candidates are fetched from Media Service by category (Tech, Music, Comedy, Sports, News). If unavailable, the service generates synthetic candidates (MVP fallback).
- Candidates are grouped into category boxes, ranked via the ML service (or locally), then merged.
- Merge is weighted by the user's category weights fetched from user-service at `/users/{id}/categories`.
- If no weights are available, a uniform merge across categories is used.

Configuration
- feed.ml.base-url: Base URL for the ML ranking service (default: http://localhost:5000). In Docker, set via FEED_ML_BASE_URL (compose sets to http://ml-model:5000).
- feed.user.base-url: Base URL for the user-service (default: http://localhost:8081). In Docker, set via FEED_USER_BASE_URL (compose sets to http://user-service:8081).
- feed.media.base-url: Base URL for the media-service (default: http://localhost:8082). In Docker, set via FEED_MEDIA_BASE_URL (compose sets to http://media-service:8082).

Local run
- Ensure media-service (8082) and user-service (8081) are running; optionally start ml-model (5000).
- Start feed-service with JVM properties if needed:
  -Dfeed.user.base-url=http://localhost:8081 
  -Dfeed.media.base-url=http://localhost:8082 
  -Dfeed.ml.base-url=http://localhost:5000

Endpoints
- GET /feed?userId={id}&count={n}: Fetch a ranked feed.
- GET /recommend?userId={id}&count={n}: Alias to /feed for now.
- POST /interaction: Record a user interaction (MVP: logs only).
- POST /users/{userId}/categories: Upsert category weights inside Feed Service cache (used to reflect latest pushes from User Service).

Testing the integration (example)
1) Create a user in user-service -> get its numeric id.
2) POST /users/{id}/categories in user-service with:
   { "categoryWeights": { "Tech": 0.8, "Music": 0.2 }, "replace": true }
3) Call feed-service: GET /feed?userId={id}&count=20. The response should favor Tech reels roughly in proportion to the weights.

Notes
- Only present categories are considered when merging. Extra keys in user weights are ignored.
- ML calls failing will trigger local fallback scoring; merging logic still applies.
- When Media Service has few items for a category, the feed is topped up round-robin from remaining categories.
