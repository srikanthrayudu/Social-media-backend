# FRONTEND_INTEGRATION_GUIDE_COMMENTS_SOCIAL_GRAPH.md

> **Purpose**  
> This document explains how to connect the **Comment Service** and **Social Graph Service** to your frontend via the **API Gateway** in the `social-media-backend` project.
> 
> It covers:
> - Gateway base URL and environment variables
> - Comment service endpoints the frontend should use
> - Social graph service endpoints the frontend should use
> - JWT auth and identity handling
> - CORS considerations
> - Suggested frontend API helper structure

---

## 1. High-Level Architecture

- The **frontend** should talk **only** to the **API Gateway**, not directly to individual microservices.
- The gateway routes requests to:
  - **Comment Service**
  - **Social Graph Service**
  - Other services (auth, posts, media, etc.)

**Gateway base URL (local development):**

```text
http://localhost:8080/api/v1
```

All paths below are **relative to this base URL**.

---

## 2. Environment and Configuration

### 2.1 Frontend environment variable

Configure a single API base URL pointing to the gateway, for example:

- **Vite:**

  ```bash
  VITE_API_BASE_URL=http://localhost:8080/api/v1
  ```

- **Create React App:**

  ```bash
  REACT_APP_API_BASE_URL=http://localhost:8080/api/v1
  ```

- **Next.js:**

  ```bash
  NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api/v1
  ```

Use this variable in your frontend to build all API URLs.

---

## 3. Authentication and Identity

### 3.1 JWT-based auth via gateway

- Users authenticate through the **Auth Service** via the **gateway**, e.g.:
  - `POST /api/v1/auth/login`
- The backend returns:
  - A **JWT access token**.
  - Typically a **user ID** (or you can call `/api/v1/auth/me`).

The **API Gateway**:

- Validates JWTs for protected endpoints (including comments and social graph).
- Extracts the user id from the token.
- For downstream services, may add an `X-User-Id` header.

### 3.2 Frontend responsibilities

1. **Store** the JWT and current user information (e.g. `userId`) after login.

2. For **all protected endpoints** (comments and social graph included), send:

   ```http
   Authorization: Bearer <jwt-token>
   ```

3. **Short-term body IDs:**
   - Many current service contracts still expect fields such as:
     - `authorId` for comment endpoints.
     - `followerId` for social-graph endpoints.
   - Use the logged-in user’s id for these fields.

4. **Future improvement:**
   - When services fully rely on `X-User-Id` from the gateway, `authorId` / `followerId` may no longer be required in request bodies.

---

## 4. CORS (Cross-Origin Resource Sharing)

### 4.1 Backend CORS (summary)

From CORS-related docs (e.g. `403_LOGIN_FIX.md`, gateway config):

- CORS is handled primarily at the **gateway** level.
- Allowed origins include common dev frontend hosts, for example:
  - `http://localhost:3000`
  - `http://localhost:5173`

The gateway sets headers such as:

- `Access-Control-Allow-Origin`
- `Access-Control-Allow-Methods`
- `Access-Control-Allow-Headers` (including `Authorization`, `Content-Type`, etc.)

### 4.2 Frontend expectations

- Ensure your frontend dev origin (e.g. `http://localhost:3000`) is included in `CORS_ALLOWED_ORIGINS` on the gateway.
- When making requests:
  - Include the `Authorization` header for protected endpoints.
  - Usually **do not** use `withCredentials: true` unless cookie-based auth is configured.
- If you see CORS errors:
  - Confirm the origin is allowed by the gateway.
  - Confirm requests are going to `http://localhost:8080` (gateway), not directly to individual services.

---

## 5. Frontend HTTP client pattern

Define a small HTTP client wrapper in your frontend (e.g. `apiClient.ts`) that:

- Uses your `API_BASE_URL` env variable.
- Automatically adds `Authorization: Bearer <token>` when a token is present.

### 5.1 Example generic wrapper (pseudo-code)

```ts
// apiClient.ts (TypeScript-like pseudo-code)

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL ||
  process.env.REACT_APP_API_BASE_URL ||
  process.env.NEXT_PUBLIC_API_BASE_URL;

function getToken(): string | null {
  // Implement based on your auth store (context, Redux, localStorage, etc.)
  return localStorage.getItem('accessToken'); // example only
}

export async function apiFetch<T = any>(
  path: string,
  options: RequestInit = {}
): Promise<T> {
  const token = getToken();

  const headers: HeadersInit = {
    'Content-Type': 'application/json',
    ...(options.headers || {}),
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };

  const res = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers,
  });

  if (!res.ok) {
    // Optional: global 401/403 handling (logout, redirect to login, etc.)
    throw new Error(`API error ${res.status}`);
  }

  if (res.status === 204) {
    return null as T; // No Content
  }

  return (await res.json()) as T;
}
```

Use this `apiFetch` helper in both the comment and social-graph API modules.

---

## 6. Comment Service Integration

All endpoints are called through the gateway at:

```text
{API_BASE_URL}/comments/...
```

> Note: Paths below are written as they should be used from the frontend, i.e. `"/comments/..."` appended to `API_BASE_URL`.

### 6.1 Typical features

- List comments for a post.
- Create a top-level comment.
- Reply to a comment.
- Edit/delete comments.
- Like/unlike comments.
- Optionally load full comment threads.

### 6.2 Endpoints

#### 6.2.1 List comments for a post

- **Method:** `GET`
- **URL (gateway):**

  ```http
  GET /api/v1/comments/post/{postId}
  ```

- **Frontend helper (example):**

  ```ts
  // commentApi.ts
  import { apiFetch } from './apiClient';

  export function getPostComments(postId: string) {
    return apiFetch(`/comments/post/${postId}`);
  }
  ```

#### 6.2.2 Create a top-level comment

- **Method:** `POST`
- **URL:**

  ```http
  POST /api/v1/comments
  ```

- **Request body (current design):**

  ```json
  {
    "postId": "string",
    "authorId": "string",
    "content": "string"
  }
  ```

- **Frontend helper (example):**

  ```ts
  export function createComment(
    postId: string,
    content: string,
    authorId: string
  ) {
    return apiFetch(`/comments`, {
      method: 'POST',
      body: JSON.stringify({ postId, authorId, content }),
    });
  }
  ```

#### 6.2.3 Create a reply to a comment

- **Method:** `POST`
- **URL:**

  ```http
  POST /api/v1/comments/replies
  ```

- **Request body:**

  ```json
  {
    "postId": "string",
    "parentCommentId": "string",
    "authorId": "string",
    "content": "string"
  }
  ```

- **Frontend helper (example):**

  ```ts
  export function createReply(
    postId: string,
    parentCommentId: string,
    content: string,
    authorId: string
  ) {
    return apiFetch(`/comments/replies`, {
      method: 'POST',
      body: JSON.stringify({ postId, parentCommentId, authorId, content }),
    });
  }
  ```

#### 6.2.4 Get a single comment

- **Method:** `GET`
- **URL:**

  ```http
  GET /api/v1/comments/{commentId}
  ```

- **Frontend helper:**

  ```ts
  export function getComment(commentId: string) {
    return apiFetch(`/comments/${commentId}`);
  }
  ```

#### 6.2.5 Get replies / full thread

- **Replies to a comment:**

  ```http
  GET /api/v1/comments/{commentId}/replies
  ```

- **Full thread for a comment:**

  ```http
  GET /api/v1/comments/{commentId}/thread
  ```

- **Frontend helpers:**

  ```ts
  export function getCommentReplies(commentId: string) {
    return apiFetch(`/comments/${commentId}/replies`);
  }

  export function getCommentThread(commentId: string) {
    return apiFetch(`/comments/${commentId}/thread`);
  }
  ```

#### 6.2.6 Edit a comment

- **Method:** `PUT`
- **URL:**

  ```http
  PUT /api/v1/comments/{commentId}
  ```

- **Request body:**

  ```json
  {
    "content": "new text"
  }
  ```

- **Frontend helper:**

  ```ts
  export function updateComment(commentId: string, content: string) {
    return apiFetch(`/comments/${commentId}`, {
      method: 'PUT',
      body: JSON.stringify({ content }),
    });
  }
  ```

#### 6.2.7 Delete a comment

- **Method:** `DELETE`
- **URL:**

  ```http
  DELETE /api/v1/comments/{commentId}
  ```

- **Frontend helper:**

  ```ts
  export function deleteComment(commentId: string) {
    return apiFetch(`/comments/${commentId}`, {
      method: 'DELETE',
    });
  }
  ```

#### 6.2.8 Like / unlike a comment

- **Like:**

  ```http
  POST /api/v1/comments/{commentId}/like
  ```

- **Unlike:**

  ```http
  DELETE /api/v1/comments/{commentId}/like
  ```

- **Frontend helpers:**

  ```ts
  export function likeComment(commentId: string) {
    return apiFetch(`/comments/${commentId}/like`, {
      method: 'POST',
    });
  }

  export function unlikeComment(commentId: string) {
    return apiFetch(`/comments/${commentId}/like`, {
      method: 'DELETE',
    });
  }
  ```

### 6.3 Typical UI wiring for comments

- **Post detail page:**
  - On mount: call `getPostComments(postId)` and render the list.
  - On comment submit: call `createComment(postId, content, currentUserId)` and then either refetch or optimistically add to the list.
- **Reply UI:**
  - For each comment: show a reply form that calls `createReply(postId, commentId, content, currentUserId)`.
- **Edit/Delete:**
  - Only show for comments where `comment.authorId === currentUserId`.
  - Use `updateComment` / `deleteComment` and update UI accordingly.
- **Likes:**
  - Toggle using `likeComment` / `unlikeComment`. Optionally update like counts optimistically.

---

## 7. Social Graph Service Integration

All endpoints are called through the gateway at:

```text
{API_BASE_URL}/social-graph/...
```

### 7.1 Typical features

- Follow/unfollow users.
- Block users.
- Show followers and following lists.
- Show follower/following counts.
- Suggested connections.
- (Optional) Mutual connections and degree-of-separation.

### 7.2 Endpoints

#### 7.2.1 Follow a user

- **Method:** `POST`
- **URL:**

  ```http
  POST /api/v1/social-graph/follow
  ```

- **Request body:**

  ```json
  {
    "followerId": "currentUserId",
    "followeeId": "targetUserId"
  }
  ```

- **Frontend helper:**

  ```ts
  // socialGraphApi.ts
  import { apiFetch } from './apiClient';

  export function followUser(currentUserId: string, targetUserId: string) {
    return apiFetch(`/social-graph/follow`, {
      method: 'POST',
      body: JSON.stringify({
        followerId: currentUserId,
        followeeId: targetUserId,
      }),
    });
  }
  ```

#### 7.2.2 Unfollow a user

- **Method:** `POST`
- **URL:**

  ```http
  POST /api/v1/social-graph/unfollow
  ```

- **Request body:**

  ```json
  {
    "followerId": "currentUserId",
    "followeeId": "targetUserId"
  }
  ```

- **Frontend helper:**

  ```ts
  export function unfollowUser(currentUserId: string, targetUserId: string) {
    return apiFetch(`/social-graph/unfollow`, {
      method: 'POST',
      body: JSON.stringify({
        followerId: currentUserId,
        followeeId: targetUserId,
      }),
    });
  }
  ```

#### 7.2.3 Block a user

- **Method:** `POST`
- **URL:**

  ```http
  POST /api/v1/social-graph/block
  ```

- **Request body:**

  ```json
  {
    "followerId": "currentUserId",
    "followeeId": "targetUserId"
  }
  ```

- **Frontend helper:**

  ```ts
  export function blockUser(currentUserId: string, targetUserId: string) {
    return apiFetch(`/social-graph/block`, {
      method: 'POST',
      body: JSON.stringify({
        followerId: currentUserId,
        followeeId: targetUserId,
      }),
    });
  }
  ```

#### 7.2.4 Get a user’s connections (followers/following/suggestions)

- **Method:** `GET`
- **URL (full connections):**

  ```http
  GET /api/v1/social-graph/users/{userId}/connections?suggestionsLimit=10
  ```

- **Typical response shape (conceptual):**

  ```json
  {
    "following": [ /* users the given user follows */ ],
    "followers": [ /* users who follow the given user */ ],
    "blockedUsers": [ /* blocked users */ ],
    "trustedUsers": [ /* optional extra relationship type */ ],
    "suggestedConnections": [ /* recommended users */ ]
  }
  ```

- **Frontend helper:**

  ```ts
  export function getConnections(userId: string, suggestionsLimit: number = 10) {
    return apiFetch(
      `/social-graph/users/${userId}/connections?suggestionsLimit=${suggestionsLimit}`
    );
  }
  ```

#### 7.2.5 Followers / following only and counts

Example gateway-level endpoints:

```http
GET /api/v1/social-graph/users/{id}/connections?type=FOLLOWERS
GET /api/v1/social-graph/users/{id}/connections?type=FOLLOWING

GET /api/v1/social-graph/users/{id}/followers/count
GET /api/v1/social-graph/users/{id}/following/count
```

- **Frontend helpers (examples):**

  ```ts
  export function getFollowers(userId: string) {
    return apiFetch(`/social-graph/users/${userId}/connections?type=FOLLOWERS`);
  }

  export function getFollowing(userId: string) {
    return apiFetch(`/social-graph/users/${userId}/connections?type=FOLLOWING`);
  }

  export function getFollowersCount(userId: string) {
    return apiFetch(`/social-graph/users/${userId}/followers/count`);
  }

  export function getFollowingCount(userId: string) {
    return apiFetch(`/social-graph/users/${userId}/following/count`);
  }
  ```

#### 7.2.6 Mutual connections and degree-of-separation (optional)

- **Mutual connections:**

  ```http
  GET /api/v1/social-graph/mutual-connections?userAId=X&userBId=Y
  ```

- **Degree-of-separation:**

  ```http
  GET /api/v1/social-graph/degree-of-separation?sourceUserId=X&targetUserId=Y
  ```

- **Frontend helpers:**

  ```ts
  export function getMutualConnections(userAId: string, userBId: string) {
    return apiFetch(
      `/social-graph/mutual-connections?userAId=${userAId}&userBId=${userBId}`
    );
  }

  export function getDegreeOfSeparation(sourceUserId: string, targetUserId: string) {
    return apiFetch(
      `/social-graph/degree-of-separation?sourceUserId=${sourceUserId}&targetUserId=${targetUserId}`
    );
  }
  ```

### 7.3 Typical UI wiring for social graph

- **Profile page:**
  - Fetch current user’s connections via `getConnections(currentUserId)`.
  - Determine if the current user is following the profile user.
  - Show a Follow/Unfollow button:
    - If following: call `unfollowUser(currentUserId, profileUserId)`.
    - If not following: call `followUser(currentUserId, profileUserId)`.
  - Optionally show a Block button using `blockUser`.

- **Followers / Following tabs:**
  - Use `getFollowers(profileUserId)` and `getFollowing(profileUserId)` to render lists.

- **Counts:**
  - Use `getFollowersCount(profileUserId)` and `getFollowingCount(profileUserId)` to show numeric badges.

- **Suggestions:**
  - Use `getConnections(currentUserId, suggestionsLimit)` and display `suggestedConnections`.

---

## 8. Error handling and edge cases

### 8.1 Auth errors (401 / 403)

- On 401/403 from comment or social-graph endpoints:
  - Likely indicates missing/expired/invalid token.
  - Recommended behavior:
    - Clear any stored auth state.
    - Redirect to login or show a login prompt.
    - Optionally show a user-friendly error message.

### 8.2 Network / gateway issues

- If `fetch` fails (gateway down, network issues):
  - Show a retry option in the UI.
  - Optionally back off and reattempt.

### 8.3 Data consistency

- After modifying state (creating, updating, deleting comments; following/unfollowing):
  - Either optimistically update local UI state, or
  - Refetch the relevant resource (e.g. `getPostComments`, `getConnections`).

---

## 9. Quick integration checklist

Use this section as a quick-reference while wiring the frontend.

### 9.1 Backend / gateway

- [ ] Gateway running at `http://localhost:8080`.
- [ ] `CORS_ALLOWED_ORIGINS` includes your frontend dev URL.
- [ ] `/api/v1/comments/...` reachable via gateway.
- [ ] `/api/v1/social-graph/...` reachable via gateway.

### 9.2 Frontend config

- [ ] `API_BASE_URL` env variable set to `http://localhost:8080/api/v1`.
- [ ] Shared HTTP client (`apiClient`) uses this base URL.
- [ ] Auth flow stores JWT and `userId`.
- [ ] `apiClient` attaches `Authorization: Bearer <token>` for protected endpoints.

### 9.3 Comment features

- [ ] Post detail view loads comments with `GET /comments/post/{postId}`.
- [ ] Create comment uses `POST /comments` with `{ postId, authorId, content }`.
- [ ] Replies use `POST /comments/replies`.
- [ ] Edit and delete use `PUT /comments/{commentId}` and `DELETE /comments/{commentId}`.
- [ ] Like/unlike use `POST`/`DELETE /comments/{commentId}/like`.

### 9.4 Social graph features

- [ ] Follow/unfollow uses `POST /social-graph/follow` and `/social-graph/unfollow`.
- [ ] Block uses `POST /social-graph/block`.
- [ ] Followers/following lists use `GET /social-graph/users/{id}/connections?type=...` or `getConnections`.
- [ ] Counts use `/followers/count` and `/following/count`.
- [ ] Suggestions use `GET /social-graph/users/{id}/connections?suggestionsLimit=N`.

---

## 10. Summary

To connect the **Comment Service** and **Social Graph Service** to your frontend:

1. Point your frontend to the **API Gateway** at `http://localhost:8080/api/v1`.
2. Implement a small shared HTTP client that reads an `API_BASE_URL` env variable and attaches JWT tokens.
3. Use the documented `"/comments/..."` and `"/social-graph/..."` paths for all comment and social-graph features.
4. Include `authorId` / `followerId` in request bodies where required, using the current user’s id.
5. Ensure your frontend origin is allowed by the gateway’s CORS configuration.
6. Wire the provided helper methods into your UI pages and components (post details for comments, profile and connections views for social graph).

This single file should be all you need as a reference to hook up your frontend to the comment and social-graph services via the gateway.
