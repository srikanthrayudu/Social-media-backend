# 📖 Story Highlights - Explanation

## What is Story Highlights?

**Story Highlights** is a social media feature (popularized by Instagram) that allows users to save and showcase their favorite Stories permanently on their profile. Instead of Stories disappearing after 24 hours, users can organize them into curated collections called "Highlights."

---

## 🎯 Purpose

### In Social Media Context

Story Highlights serve multiple purposes:

1. **Permanent Story Storage**: Save important Stories that would otherwise disappear after 24 hours
2. **Profile Customization**: Create a personalized first impression for profile visitors
3. **Content Organization**: Group Stories by theme, event, or topic
4. **Easy Access**: Allow followers to quickly find important content

### Common Use Cases

- **Travel**: Showcase trips and destinations ("Paris 2024", "Beach Vacation")
- **Products**: Highlight products or services for businesses
- **Events**: Feature special events, birthdays, weddings
- **Tips/Tutorials**: Save educational or how-to Stories
- **Behind-the-scenes**: Show daily life, office culture, etc.

---

## 💾 Implementation in Your System

### Database Schema

**Location**: `users` table in `userdb`

**Field Definition**:
```java
@JdbcTypeCode(SqlTypes.JSON)
private List<String> storyHighlights = new ArrayList<>();
```

**Database Column**:
```sql
-- users table
story_highlights JSONB DEFAULT '[]'::jsonb
```

**Type**: JSON array of strings

**Default Value**: Empty array `[]`

---

## 📊 Data Structure

### Storage Format

```json
{
  "storyHighlights": [
    "travel",
    "food",
    "tech",
    "fitness",
    "photography"
  ]
}
```

### What's Stored

In your current implementation, `storyHighlights` stores **category names** or **highlight names** as strings:

- Simple string identifiers
- Could be category names: "Travel", "Food", "Tech"
- Could be custom labels: "NYC Trip", "Best Moments 2024"
- Stored as a JSON array for easy querying

---

## 🔧 API Usage

### GET User Profile

**Endpoint**: `GET /users/{id}`

**Response**:
```json
{
  "id": 1,
  "username": "johndoe",
  "name": "John Doe",
  "storyHighlights": ["travel", "food", "tech"],
  "postsCount": 42,
  "followersCount": 1234
}
```

### UPDATE Story Highlights

**Endpoint**: `PUT /users/{id}`

**Request**:
```json
{
  "name": "John Doe",
  "storyHighlights": ["travel", "food", "tech", "fitness"]
}
```

**Response**:
```json
{
  "id": 1,
  "username": "johndoe",
  "name": "John Doe",
  "storyHighlights": ["travel", "food", "tech", "fitness"],
  "updatedAt": "2025-11-28T15:30:00Z"
}
```

---

## 📝 Example Use Cases

### Example 1: Add a Highlight

**Scenario**: User creates a new highlight category for "Photography"

**Request**:
```bash
curl -X PUT http://localhost:8081/users/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "storyHighlights": ["travel", "food", "tech", "photography"]
  }'
```

### Example 2: Remove a Highlight

**Scenario**: User removes "tech" from highlights

**Request**:
```bash
curl -X PUT http://localhost:8081/users/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "storyHighlights": ["travel", "food", "photography"]
  }'
```

### Example 3: Clear All Highlights

**Request**:
```bash
curl -X PUT http://localhost:8081/users/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "storyHighlights": []
  }'
```

---

## 🏗️ Potential Enhancements

### Current Implementation (Simple)

```
storyHighlights: ["travel", "food", "tech"]
```

**Pros**: 
- ✅ Simple and lightweight
- ✅ Easy to query
- ✅ No additional tables needed

**Cons**:
- ❌ No metadata (cover image, creation date)
- ❌ No story-to-highlight mapping
- ❌ Can't track which stories are in each highlight

### Enhanced Implementation (Full Feature)

If you want full Story Highlights functionality, you could create a separate table:

```sql
CREATE TABLE story_highlights (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    name VARCHAR(100) NOT NULL,
    cover_image_url VARCHAR(1024),
    display_order INTEGER DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE story_highlight_items (
    id BIGSERIAL PRIMARY KEY,
    highlight_id BIGINT NOT NULL REFERENCES story_highlights(id),
    story_id BIGINT NOT NULL,  -- Reference to stories table
    display_order INTEGER DEFAULT 0,
    added_at TIMESTAMP NOT NULL DEFAULT NOW()
);
```

**This would enable**:
- ✅ Cover images for each highlight
- ✅ Ordering of highlights and stories
- ✅ Tracking which stories belong to each highlight
- ✅ Creation dates and metadata

---

## 🎨 Frontend Display

### Instagram-Style Highlights

```
┌─────────────────────────────────────────┐
│  Profile: @johndoe                      │
├─────────────────────────────────────────┤
│                                         │
│  ⭕ Travel  ⭕ Food  ⭕ Tech  ⭕ Fitness │
│                                         │
│  Posts: 42    Followers: 1.2K           │
└─────────────────────────────────────────┘
```

### React Component Example

```typescript
interface StoryHighlight {
  name: string;
  coverImage?: string;
}

function ProfileHighlights({ highlights }: { highlights: string[] }) {
  return (
    <div className="story-highlights">
      {highlights.map((highlight, index) => (
        <div key={index} className="highlight-circle">
          <div className="highlight-ring">
            <img src={getHighlightImage(highlight)} alt={highlight} />
          </div>
          <span className="highlight-name">{highlight}</span>
        </div>
      ))}
    </div>
  );
}
```

---

## 🔍 Current vs Full Implementation

### Your Current Implementation

**What You Have**:
- ✅ Simple array of highlight names
- ✅ Stored in `users` table
- ✅ Easy to update via PUT endpoint
- ✅ Lightweight and fast

**What It's Good For**:
- Quick prototype
- Simple categorization
- Showing user interests
- Profile customization

**Limitations**:
- No actual stories linked
- No cover images
- No story content
- Just category labels

### Full Instagram-Style Implementation

**What You'd Need**:
- Stories table (temporary posts)
- Story highlights table (permanent collections)
- Story-to-highlight mapping
- Cover images
- View tracking
- 24-hour expiry for regular stories

---

## 📊 Data Flow

### Current Simple Flow

```
User Profile Update
    ↓
PUT /users/{id}
    ↓
UserService.update()
    ↓
user.setStoryHighlights(["travel", "food", "tech"])
    ↓
Save to users.story_highlights (JSON)
    ↓
Frontend displays highlight circles
```

### Full Feature Flow (If Implemented)

```
User Creates Story
    ↓
Story saved with 24h expiry
    ↓
User clicks "Add to Highlight"
    ↓
Choose existing or create new highlight
    ↓
Story added to highlight (permanent)
    ↓
Highlight displayed on profile
```

---

## 🎯 Recommended Usage

### For Your Current Implementation

Since you have a **simple string array**, here's how you could use it:

#### Option 1: User Interest Categories
```json
{
  "storyHighlights": ["Technology", "Travel", "Photography", "Fitness"]
}
```

#### Option 2: Profile Sections
```json
{
  "storyHighlights": ["About Me", "My Work", "Portfolio", "Contact"]
}
```

#### Option 3: Featured Topics
```json
{
  "storyHighlights": ["Best Moments", "Tutorials", "Behind The Scenes"]
}
```

---

## 💡 Enhancement Roadmap

If you want to build full Story Highlights feature:

### Phase 1: Story System (Required First)
1. Create Stories table
2. Implement story creation/viewing
3. Add 24-hour expiry
4. Image/video upload

### Phase 2: Highlights Collection
1. Create story_highlights table
2. Create story_highlight_items table
3. Add/remove stories to highlights
4. Cover image selection

### Phase 3: UI Enhancement
1. Highlight circles on profile
2. Highlight viewer
3. Cover image customization
4. Reorder highlights

### Phase 4: Analytics
1. View counts
2. Engagement tracking
3. Popular highlights

---

## 🧪 Testing Current Implementation

### Test 1: Add Highlights

```bash
TOKEN="your_jwt_token"

curl -X PUT http://localhost:8081/users/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test User",
    "storyHighlights": ["travel", "food", "tech", "photography"]
  }'
```

### Test 2: Get Profile with Highlights

```bash
curl -H "Authorization: Bearer $TOKEN" \
     http://localhost:8081/users/1 | jq '.storyHighlights'

# Expected:
# ["travel", "food", "tech", "photography"]
```

### Test 3: Database Query

```sql
-- Check highlights in database
SELECT id, username, story_highlights 
FROM users 
WHERE id = 1;

-- Expected:
-- story_highlights: ["travel", "food", "tech", "photography"]
```

---

## 📚 Summary

### What Story Highlights Is

**In General Social Media**:
- Instagram feature for permanent Story collections
- Organized, themed Story albums
- Displayed as circles on profile
- Each highlight has a cover image and name

**In Your System (Current Implementation)**:
- Simple JSON array of strings
- Stored in `users.story_highlights` column
- Can be updated via PUT /users/{id}
- No actual stories linked (yet)
- Lightweight category/label system

### Current State

```java
// User entity
@JdbcTypeCode(SqlTypes.JSON)
private List<String> storyHighlights = new ArrayList<>();

// Default value: []
// Example value: ["travel", "food", "tech"]
// Storage: JSONB array in PostgreSQL
```

### How It's Used

- ✅ Stored in user profile
- ✅ Returned in GET /users/{id}
- ✅ Updated via PUT /users/{id}
- ✅ JSON array format
- ✅ Empty by default

---

**Current Status**: Basic implementation for storing highlight names/categories  
**Future Potential**: Can be extended to full Story Highlights feature  
**Recommendation**: Use for user interests or featured topics until Stories are implemented

