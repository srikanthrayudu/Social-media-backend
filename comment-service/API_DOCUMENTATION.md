# Comment Service API Documentation

## Overview

The Comment Service provides REST APIs for managing comments and threaded discussions on posts. The service follows Domain-Driven Design principles and implements sophisticated content moderation algorithms.

**Base URL**: `http://localhost:8085/api/v1`

**Version**: 1.0.0

---

## Table of Contents

1. [Authentication](#authentication)
2. [Endpoints](#endpoints)
   - [Create Comment](#create-comment)
   - [Create Reply](#create-reply)
   - [Get Comment](#get-comment)
   - [Update Comment](#update-comment)
   - [Delete Comment](#delete-comment)
   - [Get Comment Replies](#get-comment-replies)
   - [Get Comment Thread](#get-comment-thread)
   - [Get Post Comments](#get-post-comments)
3. [Data Models](#data-models)
4. [Error Responses](#error-responses)
5. [Business Rules](#business-rules)

---

## Authentication

Currently, the service accepts `authorId` in request bodies. In production, this should be replaced with JWT token-based authentication where the user ID is extracted from the token.

**Future Implementation**:
```
Authorization: Bearer <JWT_TOKEN>
```

---

## Endpoints

### Create Comment

Create a new top-level comment on a post.

**Endpoint**: `POST /api/v1/comments`

**Request Body**:
```json
{
  "postId": "post-123",
  "authorId": "user-456",
  "content": "This is a great post! Thank you for sharing."
}
```

**Response**: `201 Created`
```json
{
  "id": "comment-789",
  "postId": "post-123",
  "authorId": "user-456",
  "content": "This is a great post! Thank you for sharing.",
  "parentCommentId": null,
  "createdAt": "2025-12-22T10:30:00Z",
  "updatedAt": "2025-12-22T10:30:00Z",
  "deleted": false,
  "replyCount": 0
}
```

**Business Rules Applied**:
- Content must be between 1 and 5000 characters
- Content is checked for prohibited keywords (KMP algorithm)
- Content may be checked for similarity to detect spam (Rabin-Karp algorithm)

**Error Responses**:
- `400 Bad Request`: Invalid input or prohibited keywords detected
- `500 Internal Server Error`: Unexpected error

---

### Create Reply

Create a reply to an existing comment.

**Endpoint**: `POST /api/v1/comments/replies`

**Request Body**:
```json
{
  "postId": "post-123",
  "parentCommentId": "comment-789",
  "authorId": "user-999",
  "content": "I totally agree with your point!"
}
```

**Response**: `201 Created`
```json
{
  "id": "comment-890",
  "postId": "post-123",
  "authorId": "user-999",
  "content": "I totally agree with your point!",
  "parentCommentId": "comment-789",
  "createdAt": "2025-12-22T10:35:00Z",
  "updatedAt": "2025-12-22T10:35:00Z",
  "deleted": false,
  "replyCount": 0
}
```

**Business Rules Applied**:
- Parent comment must exist
- Cannot reply to a deleted comment
- Same content validation as top-level comments

**Error Responses**:
- `400 Bad Request`: Parent comment not found or prohibited keywords
- `409 Conflict`: Cannot reply to deleted comment

---

### Get Comment

Retrieve a specific comment by ID.

**Endpoint**: `GET /api/v1/comments/{commentId}`

**Path Parameters**:
- `commentId` (required): The unique identifier of the comment

**Response**: `200 OK`
```json
{
  "id": "comment-789",
  "postId": "post-123",
  "authorId": "user-456",
  "content": "This is a great post! Thank you for sharing.",
  "parentCommentId": null,
  "createdAt": "2025-12-22T10:30:00Z",
  "updatedAt": "2025-12-22T10:30:00Z",
  "deleted": false,
  "replyCount": 3
}
```

**Error Responses**:
- `400 Bad Request`: Invalid comment ID
- `404 Not Found`: Comment does not exist

---

### Update Comment

Update the content of an existing comment.

**Endpoint**: `PUT /api/v1/comments/{commentId}`

**Path Parameters**:
- `commentId` (required): The unique identifier of the comment

**Request Body**:
```json
{
  "content": "This is my updated comment with new information."
}
```

**Response**: `200 OK`
```json
{
  "id": "comment-789",
  "postId": "post-123",
  "authorId": "user-456",
  "content": "This is my updated comment with new information.",
  "parentCommentId": null,
  "createdAt": "2025-12-22T10:30:00Z",
  "updatedAt": "2025-12-22T10:45:00Z",
  "deleted": false,
  "replyCount": 3
}
```

**Business Rules Applied**:
- Cannot update a deleted comment
- Content validation applies
- Keyword detection applies
- UpdatedAt timestamp is automatically updated

**Error Responses**:
- `400 Bad Request`: Invalid input or prohibited keywords
- `409 Conflict`: Cannot update deleted comment

---

### Delete Comment

Soft delete a comment (converts content to placeholder).

**Endpoint**: `DELETE /api/v1/comments/{commentId}`

**Path Parameters**:
- `commentId` (required): The unique identifier of the comment

**Response**: `204 No Content`

**Business Rules Applied**:
- Soft delete: Comment remains in database
- Content is replaced with "[This comment has been deleted]"
- Replies remain attached to maintain thread structure
- Cannot delete an already deleted comment

**Error Responses**:
- `400 Bad Request`: Invalid comment ID
- `409 Conflict`: Comment already deleted

---

### Get Comment Replies

Retrieve all direct replies to a specific comment (flat list).

**Endpoint**: `GET /api/v1/comments/{commentId}/replies`

**Path Parameters**:
- `commentId` (required): The unique identifier of the parent comment

**Response**: `200 OK`
```json
[
  {
    "id": "comment-890",
    "postId": "post-123",
    "authorId": "user-999",
    "content": "I totally agree with your point!",
    "parentCommentId": "comment-789",
    "createdAt": "2025-12-22T10:35:00Z",
    "updatedAt": "2025-12-22T10:35:00Z",
    "deleted": false,
    "replyCount": 2
  },
  {
    "id": "comment-891",
    "postId": "post-123",
    "authorId": "user-111",
    "content": "Great insight!",
    "parentCommentId": "comment-789",
    "createdAt": "2025-12-22T10:40:00Z",
    "updatedAt": "2025-12-22T10:40:00Z",
    "deleted": false,
    "replyCount": 0
  }
]
```

**Sorting**: Replies are sorted by creation time (oldest first) to maintain conversation flow.

---

### Get Comment Thread

Retrieve a complete comment thread with nested replies (recursive structure).

**Endpoint**: `GET /api/v1/comments/{commentId}/thread`

**Path Parameters**:
- `commentId` (required): The unique identifier of the comment

**Response**: `200 OK`
```json
{
  "comment": {
    "id": "comment-789",
    "postId": "post-123",
    "authorId": "user-456",
    "content": "This is a great post!",
    "parentCommentId": null,
    "createdAt": "2025-12-22T10:30:00Z",
    "updatedAt": "2025-12-22T10:30:00Z",
    "deleted": false,
    "replyCount": 2
  },
  "replies": [
    {
      "comment": {
        "id": "comment-890",
        "postId": "post-123",
        "authorId": "user-999",
        "content": "I agree!",
        "parentCommentId": "comment-789",
        "createdAt": "2025-12-22T10:35:00Z",
        "updatedAt": "2025-12-22T10:35:00Z",
        "deleted": false,
        "replyCount": 1
      },
      "replies": [
        {
          "comment": {
            "id": "comment-892",
            "postId": "post-123",
            "authorId": "user-222",
            "content": "Me too!",
            "parentCommentId": "comment-890",
            "createdAt": "2025-12-22T10:50:00Z",
            "updatedAt": "2025-12-22T10:50:00Z",
            "deleted": false,
            "replyCount": 0
          },
          "replies": []
        }
      ]
    }
  ]
}
```

**Use Case**: Display full conversation threads with nested replies.

---

### Get Post Comments

Retrieve all top-level comments for a specific post.

**Endpoint**: `GET /api/v1/posts/{postId}/comments`

**Path Parameters**:
- `postId` (required): The unique identifier of the post

**Response**: `200 OK`
```json
[
  {
    "id": "comment-789",
    "postId": "post-123",
    "authorId": "user-456",
    "content": "This is a great post!",
    "parentCommentId": null,
    "createdAt": "2025-12-22T10:30:00Z",
    "updatedAt": "2025-12-22T10:30:00Z",
    "deleted": false,
    "replyCount": 3
  },
  {
    "id": "comment-800",
    "postId": "post-123",
    "authorId": "user-555",
    "content": "Very informative!",
    "parentCommentId": null,
    "createdAt": "2025-12-22T11:00:00Z",
    "updatedAt": "2025-12-22T11:00:00Z",
    "deleted": false,
    "replyCount": 1
  }
]
```

**Sorting**: Comments are sorted by creation time (newest first).

**Note**: This returns only top-level comments. Use `/comments/{commentId}/thread` to get full threads.

---

## Data Models

### CommentResponse

```typescript
{
  id: string,              // Unique identifier
  postId: string,          // Post this comment belongs to
  authorId: string,        // User who created the comment
  content: string,         // Comment text (1-5000 characters)
  parentCommentId: string | null,  // Parent comment ID (null for top-level)
  createdAt: string,       // ISO 8601 timestamp
  updatedAt: string,       // ISO 8601 timestamp
  deleted: boolean,        // Soft delete flag
  replyCount: number       // Number of direct replies
}
```

### CommentThreadResponse

```typescript
{
  comment: CommentResponse,
  replies: CommentThreadResponse[]  // Recursive structure
}
```

---

## Error Responses

All errors follow a consistent format:

```json
{
  "timestamp": "2025-12-22T10:30:00Z",
  "status": 400,
  "error": "Validation Error",
  "message": "Content contains prohibited keywords: [spam, scam]"
}
```

### HTTP Status Codes

- `200 OK`: Successful GET request
- `201 Created`: Successful POST request
- `204 No Content`: Successful DELETE request
- `400 Bad Request`: Invalid input or validation failure
- `409 Conflict`: Business rule violation (e.g., cannot modify deleted comment)
- `500 Internal Server Error`: Unexpected server error

---

## Business Rules

### Content Validation
1. **Length**: 1-5000 characters (enforced by `Content` value object)
2. **Keyword Detection**: Uses KMP algorithm to detect prohibited keywords
3. **Similarity Detection**: Uses Rabin-Karp algorithm to detect duplicate/spam content

### Comment Lifecycle
1. **Creation**: Comment starts in active state
2. **Editing**: Can be edited multiple times (unless deleted)
3. **Deletion**: Soft delete - content becomes placeholder
4. **Replies**: Can have unlimited nested replies

### Threading Rules
1. Top-level comments have `parentCommentId = null`
2. Replies have `parentCommentId` pointing to parent
3. Cannot reply to deleted comments
4. Deleting a parent comment doesn't delete replies

### Domain Algorithms

#### KMP (Knuth-Morris-Pratt) Algorithm
- **Purpose**: Keyword detection for content moderation
- **Complexity**: O(n + m) time, O(m) space
- **Use Case**: Fast detection of prohibited words/phrases

#### Rabin-Karp Algorithm
- **Purpose**: Content similarity detection
- **Complexity**: O(n + m) average, O(n*m) worst case
- **Use Case**: Detect spam, duplicate comments, bot activity

---

## Example Workflows

### Workflow 1: Create a Comment Thread

1. **Create top-level comment**
   ```
   POST /api/v1/comments
   → Returns comment-789
   ```

2. **Create first reply**
   ```
   POST /api/v1/comments/replies
   (parentCommentId: comment-789)
   → Returns comment-890
   ```

3. **Create nested reply**
   ```
   POST /api/v1/comments/replies
   (parentCommentId: comment-890)
   → Returns comment-891
   ```

4. **Fetch complete thread**
   ```
   GET /api/v1/comments/comment-789/thread
   → Returns nested structure
   ```

### Workflow 2: Display Post Comments

1. **Fetch top-level comments**
   ```
   GET /api/v1/posts/post-123/comments
   → Returns array of top-level comments
   ```

2. **For each comment, fetch replies**
   ```
   GET /api/v1/comments/{commentId}/replies
   → Returns flat list of direct replies
   ```

3. **Or fetch complete threads**
   ```
   GET /api/v1/comments/{commentId}/thread
   → Returns recursive structure
   ```

---

## Testing with cURL

### Create a comment
```bash
curl -X POST http://localhost:8085/api/v1/comments \
  -H "Content-Type: application/json" \
  -d '{
    "postId": "post-123",
    "authorId": "user-456",
    "content": "This is a test comment"
  }'
```

### Create a reply
```bash
curl -X POST http://localhost:8085/api/v1/comments/replies \
  -H "Content-Type: application/json" \
  -d '{
    "postId": "post-123",
    "parentCommentId": "comment-789",
    "authorId": "user-999",
    "content": "This is a reply"
  }'
```

### Get post comments
```bash
curl http://localhost:8085/api/v1/posts/post-123/comments
```

### Delete a comment
```bash
curl -X DELETE http://localhost:8085/api/v1/comments/comment-789
```

---

## Rate Limiting (Future)

To prevent spam and abuse, consider implementing:
- Rate limiting per user (e.g., 10 comments per minute)
- Cooldown periods between comments
- Captcha for suspicious patterns

---

## Monitoring & Observability

Key metrics to monitor:
- Comment creation rate
- Keyword detection hits
- Similarity detection hits
- Average comment thread depth
- API response times
- Error rates

---

## Future Enhancements

1. **Real-time Updates**: WebSocket support for live comment updates
2. **Reactions**: Like, upvote, downvote functionality
3. **Mentions**: @username mention support
4. **Rich Content**: Markdown, links, images in comments
5. **Moderation Tools**: Admin APIs for bulk operations
6. **Search**: Full-text search across comments
7. **Analytics**: Comment engagement metrics

---

## Contact & Support

For API support or bug reports, please contact the development team.

**Service Maintainer**: Comment Service Team
**Version**: 1.0.0
**Last Updated**: December 22, 2025

