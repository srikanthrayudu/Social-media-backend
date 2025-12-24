# DBMS Project Report – Social Media Backend with Personalized Category-Based Feed

> Note for student: This template is designed so you can directly edit in place and submit for your DBMS subject. Replace the placeholder text (like `TODO:`) with your actual content. You can also paste/export your ER diagrams as images and reference them.

---

## 1. Project Overview

### 1.1 Project Title
- **Title:** Social Media Backend with Personalized Category-Based Feed

### 1.2 Objective of the Project
- Design and implement a relational database schema for a social media application.
- Ensure data consistency, integrity, and security across multiple microservices.
- Support core social media features: user management, posts, comments, likes, followers, messaging, and media storage.
- **Key objective:** Implement a **customized feed** mechanism where each user’s feed is personalized based on the **content categories** they choose and their preferences.

### 1.3 Scope
- User registration, login, and profile management.
- Creating, updating, deleting, and viewing posts.
- Commenting and reacting/liking posts.
- Following and unfollowing users.
- Direct messaging between users.
- Storing and managing media (images/videos) metadata.
- Basic analytics/aggregations (e.g., post count, follower count).
- **Category-based feed customization:**
  - Users can select their preferred categories (e.g., Tech, Sports, Music, Education).
  - Posts are tagged with one or more categories.
  - The user’s home feed is generated primarily from posts that match their chosen categories.

---

## 2. System Description

### 2.1 System Architecture (High Level)
- **Type of application:** Social media platform backend.
- **Architecture style:** Microservices-based architecture with separate services for:
  - Authentication/User Service
  - Post Service
  - Comment Service
  - Follower/Relationship Service
  - Messaging Service
  - Media/Storage Service
  - **Feed/Recommendation Service** (for category-based personalized feed)
  - API Gateway / Backend-for-Frontend
- **Database model:** Relational database (e.g., PostgreSQL/MySQL) for core data, plus object storage (e.g., MinIO/S3) for media files.

### 2.2 Key Functional Requirements
- Register and authenticate users.
- Manage user profiles.
- Create, edit, delete, and view posts.
- Add, edit, and delete comments on posts.
- Like/unlike posts.
- Follow/unfollow users.
- Send and receive direct messages.
- Upload and reference media files.
- **Personalized feed based on categories:**
  - Maintain a list of global categories.
  - Allow users to subscribe to or prioritize specific categories.
  - Tag each post with one or more categories.
  - Generate the user’s feed using their preferred categories and optionally other signals (followers, recency, etc.).

### 2.3 Non-Functional Requirements
- **Performance:** Efficient querying for feeds (posts of followed users and preferred categories), comments, and messages.
- **Scalability:** Able to support many concurrent users by splitting responsibilities across services.
- **Reliability:** Strong consistency for core data, eventual consistency across services where needed.
- **Security:** Authentication via JWT; role/permission checks; secure password storage.
- **Data integrity:** Use of foreign keys, constraints, and transactions.

---

## 3. Database Requirements Specification

### 3.1 Entities Identified
List of main entities in the system (may map to tables):
- `User`
- `UserProfile`
- `Post`
- `Comment`
- `Reaction` (Like)
- `Follow` (Relationship between users)
- `Message`
- `Conversation` or `ChatThread`
- `Media`
- `Notification` (optional)
- **Category** (content categories like Tech, Sports, etc.)
- **PostCategory** (association between Post and Category)
- **UserCategoryPreference** (user’s category choices/preferences)

You can add or remove entities as per your actual implementation.

### 3.2 Assumptions and Business Rules
- A user must have a unique username and email.
- A post is always created by a valid registered user.
- A comment must belong to a valid post and a valid user.
- A user cannot follow themselves.
- A like (reaction) is unique per user per post (no duplicate likes).
- Messages are only visible to the participants of a conversation.
- **Each post must belong to at least one category.**
- **A user can select multiple categories as their preferences.**
- **Feed generation gives higher priority to posts whose categories match the user’s preferences.**

---

## 4. Conceptual Design – ER Diagram

### 4.1 ER Diagram (High Level)

> Insert or describe your ER diagram here.
>
> Make sure to include the key idea of category-based customization:
> - `Category` entity connected to `Post` via `PostCategory` (many-to-many).
> - `User` entity connected to `Category` via `UserCategoryPreference` (many-to-many, with optional weight/priority).
> - The Feed/Recommendation logic uses these relationships to select posts.
>
> Example description (replace with your own):
> - `User` entity with relationships to `Post`, `Comment`, `Reaction`, `Follow`, `Message`, and `UserCategoryPreference`.
> - `Post` entity with one-to-many relationship to `Comment` and `Reaction`, and many-to-many with `Category` via `PostCategory`.
> - `Category` entity representing different content topics.
> - `UserCategoryPreference` entity representing which categories a user has chosen and how important they are.
> - `Follow` as a self-referential relationship on `User` (follower → following).
> - `Message` and `Conversation` entities representing 1-to-many or many-to-many messaging.
> - `Media` entity linked to `Post` and/or `UserProfile`.

If your college requires diagrams as images:
- Export your ER diagram as an image and attach it in your final document/printed report.
- You can mention: “Refer Figure 1: ER Diagram of Social Media DB Schema with Category-Based Feed”.

**Figure 1: ER Diagram of the Social Media Database with Category-Based Personalized Feed**

(Place ER diagram image here when exporting to a document.)

### 4.2 Entity Descriptions
For each entity, briefly describe its purpose. Example:

- **User**: Stores login and identity information of every registered user.
- **UserProfile**: Stores additional profile details (bio, avatar, location, etc.).
- **Post**: Represents a post created by a user (text, media, timestamps).
- **Comment**: Represents a comment by a user on a post.
- **Reaction**: Represents a user’s like or reaction to a post.
- **Follow**: Represents a follower-following relationship between two users.
- **Message**: Represents private messages between users.
- **Conversation**: Groups messages into threads/chats.
- **Media**: Stores metadata for uploaded media (URL/path, type, size).
- **Category**: Represents a content topic/interest (e.g., Tech, Sports, News, Entertainment) used to classify posts and user interests.
- **PostCategory**: Junction entity to link posts with one or more categories (many-to-many relationship).
- **UserCategoryPreference**: Junction entity to store which categories a user is interested in and optionally their preference level/weight.

---

## 5. Logical Design – Relational Schema

### 5.1 Relation Schemas

> Note: Primary keys are underlined, foreign keys are indicated afterward.

You can adapt the following sample schemas.

1. **User**(`user_id`, username, email, password_hash, created_at, updated_at)
   - **Constraints:**
     - `username` UNIQUE
     - `email` UNIQUE

2. **UserProfile**(`profile_id`, user_id, full_name, bio, avatar_url, location, date_of_birth)
   - **Foreign keys:**
     - `user_id` → User(`user_id`) (1:1)

3. **Post**(`post_id`, user_id, content_text, media_id, visibility, created_at, updated_at)
   - **Foreign keys:**
     - `user_id` → User(`user_id`)
     - `media_id` → Media(`media_id`) (optional)

4. **Comment**(`comment_id`, post_id, user_id, content_text, created_at, updated_at)
   - **Foreign keys:**
     - `post_id` → Post(`post_id`)
     - `user_id` → User(`user_id`)

5. **Reaction**(`reaction_id`, post_id, user_id, type, created_at)
   - **Constraints:**
     - UNIQUE(user_id, post_id, type)
   - **Foreign keys:**
     - `post_id` → Post(`post_id`)
     - `user_id` → User(`user_id`)

6. **Follow**(`follower_id`, `following_id`, created_at)
   - **Primary key:** (follower_id, following_id)
   - **Foreign keys:**
     - `follower_id` → User(`user_id`)
     - `following_id` → User(`user_id`)
   - **Constraint:**
     - `follower_id` ≠ `following_id`

7. **Conversation**(`conversation_id`, created_at)

8. **ConversationParticipant**(`conversation_id`, `user_id`, joined_at)
   - **Primary key:** (conversation_id, user_id)
   - **Foreign keys:**
     - `conversation_id` → Conversation(`conversation_id`)
     - `user_id` → User(`user_id`)

9. **Message**(`message_id`, conversation_id, sender_id, content_text, sent_at, read_at)
   - **Foreign keys:**
     - `conversation_id` → Conversation(`conversation_id`)
     - `sender_id` → User(`user_id`)

10. **Media**(`media_id`, owner_user_id, url, media_type, size_bytes, created_at)
    - **Foreign keys:**
      - `owner_user_id` → User(`user_id`)

11. **Notification** (optional) (`notification_id`, user_id, type, reference_id, is_read, created_at)
    - **Foreign keys:**
      - `user_id` → User(`user_id`)

12. **Category**(`category_id`, name, description)
    - **Constraints:**
      - `name` UNIQUE NOT NULL

13. **PostCategory**(`post_id`, `category_id`)
    - **Primary key:** (post_id, category_id)
    - **Foreign keys:**
      - `post_id` → Post(`post_id`)
      - `category_id` → Category(`category_id`)

14. **UserCategoryPreference**(`user_id`, `category_id`, preference_level)
    - **Primary key:** (user_id, category_id)
    - **Foreign keys:**
      - `user_id` → User(`user_id`)
      - `category_id` → Category(`category_id`)
    - **Notes:**
      - `preference_level` can be a numeric score (e.g., 1–5) indicating how much the user likes that category.

> Adjust attributes and tables according to what you actually implemented.

### 5.2 Normalization
Explain how your tables satisfy normal forms:
- **1NF:**
  - All attributes are atomic.
  - No repeating groups.
- **2NF:**
  - Non-key attributes fully depend on the whole primary key (for composite keys like `PostCategory` and `UserCategoryPreference`).
- **3NF:**
  - No transitive dependencies (non-key attributes depend only on keys, not on other non-key attributes).

You can pick 2–3 tables and show the normalization steps explicitly if required by your syllabus, especially for the **Category**, **PostCategory**, and **UserCategoryPreference** tables that enable the customized feed.

---

## 6. Physical Design

### 6.1 DBMS Used
- **DBMS:** (e.g., PostgreSQL / MySQL / MariaDB / Oracle / SQL Server)
- **Version:** `TODO: Fill version`
- **Justification:**
  - Open-source and widely used.
  - Strong support for ACID transactions.
  - Good performance and indexing options.

### 6.2 Storage and Indexing
- Primary key indexes on all tables.
- Additional indexes:
  - Index on `Post(user_id, created_at)` for user feeds.
  - Index on `Comment(post_id, created_at)` for post comments.
  - Index on `Follow(follower_id)` and `Follow(following_id)`.
  - Index on `Message(conversation_id, sent_at)`.
  - **Index on `PostCategory(category_id, post_id)`** to quickly fetch posts for a given category.
  - **Index on `UserCategoryPreference(user_id, category_id)`** to quickly find a user’s preferred categories.

Mention any clustering or partitioning if used.

### 6.3 Constraints and Triggers (If Any)
- **Constraints:**
  - NOT NULL constraints on required attributes.
  - CHECK constraints (e.g., `visibility` in (`public`, `private`, `followers_only`)).
  - CHECK on `preference_level` (e.g., between 1 and 5) in `UserCategoryPreference`.
- **Triggers (examples, if implemented):**
  - Auto-update `updated_at` on row updates.
  - Cascade deletes or soft deletes for certain entities.

---

## 7. Implementation Details

### 7.1 Tools and Technologies Used
- **Programming language:** (e.g., Node.js with Express / Java with Spring Boot / Python with Django/Flask)
- **Frameworks:** `TODO: List frameworks`
- **Database:** (e.g., PostgreSQL)
- **ORM/Database libraries:** (e.g., Sequelize, TypeORM, Hibernate, JPA, Django ORM, Prisma)
- **Other tools:**
  - Docker & Docker Compose
  - MinIO / AWS S3 (for object storage)
  - Postman / Insomnia (for API testing)

Update this section with your exact tech stack as used in your project.

### 7.2 Sample DDL (Table Creation Scripts)
Include a few representative `CREATE TABLE` statements.

```sql
CREATE TABLE categories (
    category_id  BIGSERIAL PRIMARY KEY,
    name         VARCHAR(50) UNIQUE NOT NULL,
    description  TEXT
);

CREATE TABLE user_category_preferences (
    user_id          BIGINT NOT NULL REFERENCES users(user_id),
    category_id      BIGINT NOT NULL REFERENCES categories(category_id),
    preference_level INT NOT NULL CHECK (preference_level BETWEEN 1 AND 5),
    PRIMARY KEY (user_id, category_id)
);

CREATE TABLE post_categories (
    post_id     BIGINT NOT NULL REFERENCES posts(post_id),
    category_id BIGINT NOT NULL REFERENCES categories(category_id),
    PRIMARY KEY (post_id, category_id)
);
```

You can also keep the earlier `users` and `posts` table definitions, and add these tables to support the personalized feed.

### 7.3 Sample DML (Data Manipulation Scripts)
Provide some example inserts and queries, especially showing how the category-based feed works.

```sql
-- Insert some categories
INSERT INTO categories (name, description) VALUES
('Technology', 'Tech news and programming related content'),
('Sports', 'Sports news and updates'),
('Music', 'Music, songs, and artists');

-- User 1 likes Technology and Music more
INSERT INTO user_category_preferences (user_id, category_id, preference_level)
VALUES
(1, 1, 5),  -- Technology
(1, 3, 4);  -- Music

-- Tag posts with categories
INSERT INTO post_categories (post_id, category_id)
VALUES
(1, 1),  -- Post 1 is Technology
(2, 2),  -- Post 2 is Sports
(3, 1),  -- Post 3 is Technology
(3, 3);  -- Post 3 is also Music

-- Example: Get a basic category-based feed for user 1
SELECT p.post_id, p.content_text, c.name AS category_name, u.username
FROM posts p
JOIN post_categories pc ON p.post_id = pc.post_id
JOIN categories c ON pc.category_id = c.category_id
JOIN user_category_preferences ucp ON c.category_id = ucp.category_id
JOIN users u ON p.user_id = u.user_id
WHERE ucp.user_id = 1
ORDER BY ucp.preference_level DESC, p.created_at DESC;
```

This query shows how posts are selected and ordered based on the user’s preferred categories and the recency of posts.

---

## 8. Example Queries and Outputs

### 8.1 Basic Queries
- List all users.
- List all posts with their authors.
- List all comments on a given post.
- **List all categories and how many posts each category has.**

### 8.2 Intermediate Queries
- Find the number of followers for each user.
- Find the most liked posts.
- Retrieve the news feed for a user (posts by people they follow).
- **Retrieve the personalized category-based feed for a user.**

### 8.3 Advanced Queries (Optional)
- Use aggregations, nested queries, or window functions for analytics.
- Example: combine category preference, follow relationships, and recency to compute a ranking score for feed posts.

You can attach screenshots of query outputs from your DBMS client (e.g., pgAdmin, MySQL Workbench, DBeaver, or CLI).

---

## 9. Security and Integrity

### 9.1 Authentication and Authorization
- Users log in with username/email and password.
- Passwords are stored as hashed values.
- Use of JWT or session tokens to secure API calls (if applicable).

### 9.2 Data Integrity
- Use foreign keys to maintain referential integrity.
- Use transactions for multi-step operations (e.g., creating post + media).
- Use constraints and validations at application and DB layer.
- Ensure that every `PostCategory` and `UserCategoryPreference` entry refers to existing `User`, `Post`, and `Category` records.

---

## 10. Testing and Validation

### 10.1 Test Data
- Describe how you generated sample users, posts, comments, etc.
- Mention any scripts or tools used for seeding data.
- Create test data for multiple categories and user preferences to verify the customized feed.

### 10.2 Test Cases
Provide a few sample test cases, for example:
- **TC1:** Register a new user and verify record in `User` table.
- **TC2:** Create a post and verify presence in `Post` table with correct `user_id`.
- **TC3:** Follow a user and verify `Follow` table entry.
- **TC4:** Send a message and verify `Message` and `Conversation` entries.
- **TC5 (Category-based feed):**
  - Step 1: Insert categories and user category preferences.
  - Step 2: Insert posts tagged with these categories.
  - Step 3: Run the feed query and verify that posts from preferred categories appear at the top.

---

## 11. Results and Observations

- Comment on performance of basic and complex queries.
- Mention any optimization steps: indexes, query tuning.
- Note any challenges faced in designing ER diagram or schema.
- Discuss how well the category-based feed matches user interests.

---

## 12. Conclusion and Future Enhancements

### 12.1 Conclusion
- Summarize what you learned from the project (ER modeling, normalization, SQL, transactions, etc.).
- State how the database design satisfies the requirements of a social media application.
- Highlight how the **category-based customization** improves the quality and relevance of the user feed.

### 12.2 Future Enhancements
- Add support for stories/reels.
- Add advanced analytics (trending posts, recommendations).
- Implement soft deletes and audit logs.
- Implement sharding/partitioning for very large datasets.
- Enhance the recommendation logic by including user behavior signals (clicks, likes, time spent) in addition to category preferences.

---

## 13. References

- DBMS textbook(s) used.
- Online tutorials or official documentation (PostgreSQL/MySQL docs, ORM docs, etc.).
- Any research papers or blogs (if applicable), especially those related to recommender systems and personalized feeds.

---

> End of Report – Customize all placeholder sections (`TODO`) with details from your actual implementation and diagrams before submission.
