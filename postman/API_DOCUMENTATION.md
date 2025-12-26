# Social Media Platform - Complete API Documentation

Generated on: 2025-12-25 11:35:56

**Total Endpoints**: 450

## Services Overview

### Media Service

Media/Reel management - upload, retrieve, interactions, chunked uploads

**Total Endpoints**: 13

#### Endpoints

- **GET** `media/reels/{{reelId}}` - Get Reel by ID
- **GET** `media/reels` - List All Reels
- **GET** `media/reels` - List Reels by Category
- **GET** `media/reels` - List Reels by Creator
- **POST** `media/reels/autogen` - Auto-Generate Demo Reels
- **POST** `media/reels/upload/{{uploadId}}/complete` - Chunked Upload - Complete
- **POST** `media/reels/upload/init` - Chunked Upload - Init
- **POST** `media/reels/upload/{{uploadId}}/chunk` - Chunked Upload - Upload Chunk
- **POST** `media/reels/metadata` - Create Reel (Metadata Only - Reuse URLs)
- **POST** `media/reels/{{reelId}}/interaction` - Record Interaction - LIKE
- **POST** `media/reels/{{reelId}}/interaction` - Record Interaction - SHARE
- **POST** `media/reels/{{reelId}}/interaction` - Record Interaction - VIEW
- **POST** `media/reels` - Upload Reel (Multipart)

### Feed Service

Personalized feed, recommendations, interactions, and category weights management

**Total Endpoints**: 8

#### Endpoints

- **GET** `feed` - Get Ranked Feed
- **GET** `recommend` - Get Recommendations
- **POST** `interaction` - Record Interaction - COMMENT
- **POST** `interaction` - Record Interaction - LIKE
- **POST** `interaction` - Record Interaction - SHARE
- **POST** `interaction` - Record Interaction - SKIP
- **POST** `interaction` - Record Interaction - VIEW
- **POST** `users/{{userId}}/categories` - Webhook - Update User Categories

### Comment Service (via Gateway)

Comment Service API - Create, update, delete comments and replies. Access via API Gateway on port 8080.

**Total Endpoints**: 8

#### Endpoints

- **DELETE** `comments/{{commentId}}` - Delete Comment
- **GET** `comments/{{commentId}}` - Get Comment
- **GET** `comments/{{commentId}}/replies` - Get Comment Replies
- **GET** `comments/{{commentId}}/thread` - Get Comment Thread
- **GET** `posts/{{postId}}/comments` - Get Post Comments
- **POST** `comments` - Create Comment
- **POST** `comments/replies` - Create Reply
- **PUT** `comments/{{commentId}}` - Update Comment

### Social Media Platform - Complete API

Unified API collection for all microservices. Generated on 2025-12-25 11:33:44. Includes: Auth Service, User Service, Media Service, Feed Service, Messaging Service, Comment Service, Social Graph Service. All routes go through API Gateway on port 8080.

**Total Endpoints**: 154

#### Endpoints

- **GET** `api/auth/me` - Get Current User (Me)
- **GET** `feed` - Get Ranked Feed
- **GET** `recommend` - Get Recommendations
- **GET** `media/reels/{{reelId}}` - Get Reel by ID
- **GET** `media/reels` - List All Reels
- **GET** `media/reels` - List Reels by Category
- **GET** `media/reels` - List Reels by Creator
- **GET** `api/auth/verify-email` - Verify Email
- **POST** `media/reels/autogen` - Auto-Generate Demo Reels
- **POST** `media/reels/upload/{{uploadId}}/complete` - Chunked Upload - Complete
- **POST** `media/reels/upload/init` - Chunked Upload - Init
- **POST** `media/reels/upload/{{uploadId}}/chunk` - Chunked Upload - Upload Chunk
- **POST** `media/reels/metadata` - Create Reel (Metadata Only - Reuse URLs)
- **POST** `api/auth/forgot-password` - Forgot Password
- **POST** `api/auth/login` - Login
- **POST** `interaction` - Record Interaction - COMMENT
- **POST** `media/reels/{{reelId}}/interaction` - Record Interaction - LIKE
- **POST** `interaction` - Record Interaction - LIKE
- **POST** `media/reels/{{reelId}}/interaction` - Record Interaction - SHARE
- **POST** `interaction` - Record Interaction - SHARE
- **POST** `interaction` - Record Interaction - SKIP
- **POST** `media/reels/{{reelId}}/interaction` - Record Interaction - VIEW
- **POST** `interaction` - Record Interaction - VIEW
- **POST** `api/auth/register` - Register
- **POST** `api/auth/resend-verification` - Resend Verification Email
- **POST** `api/auth/reset-password` - Reset Password
- **POST** `media/reels` - Upload Reel (Multipart)
- **POST** `users/{{userId}}/categories` - Webhook - Update User Categories
- **GET** `api/v1/accounts/email/test@example.com` - Get Account by Email
- **GET** `api/v1/accounts/{{userId}}` - Get Account by ID
- **POST** `api/v1/accounts` - Create Account
- **PUT** `api/v1/accounts/{{userId}}` - Update Account
- **GET** `api/v1/auth/me` - Me
- **GET** `{{api_v1}}/auth/verify-email?token={{emailVerifyToken}}` - Verify Email
- **POST** `{{api_v1}}/auth/forgot-password` - Forgot Password
- **POST** `{{api_v1}}/auth/login` - Login
- **POST** `api/v1/auth/register` - Register
- **POST** `{{api_v1}}/auth/resend-verification` - Resend Verification Email
- **POST** `{{api_v1}}/auth/reset-password` - Reset Password
- **DELETE** `api/v1/conversations/:conversationId` - Delete Conversation
- **DELETE** `api/v1/conversations/{{conversationId}}` - Delete Conversation
- **DELETE** `api/v1/conversations/{{conversationId}}/participants/{{participantId}}` - Remove Participant
- **DELETE** `api/v1/conversations/:conversationId/participants/:participantId` - Remove Participant from Group
- **GET** `api/v1/conversations/:conversationId` - Get Conversation Details
- **GET** `api/v1/conversations/{{conversationId}}` - Get Single Conversation
- **GET** `api/v1/conversations` - Get User Conversations
- **GET** `api/v1/conversations` - Get User Conversations
- **POST** `api/v1/conversations/{{conversationId}}/participants/{{participantId}}` - Add Participant
- **POST** `api/v1/conversations/:conversationId/participants/:participantId` - Add Participant to Group
- **POST** `api/v1/conversations` - Create Conversation
- **POST** `api/v1/conversations` - Create Group Conversation
- **POST** `api/v1/conversations` - Create One-to-One Conversation
- **GET** `api/v1/feed` - Get Feed
- **GET** `api/v1/feed/recommend` - Get Recommendations
- **POST** `{{api_v1}}/feed/users/{{userId}}/categories` - Update User Categories (Feed Webhook)
- **GET** `{{api_v1}}/auth/me` - Test Auth Service Route
- **GET** `api/v1/feed` - Test Feed Service Route
- **GET** `api/v1/media/reels` - Test Media Service Route
- **GET** `api/v1/conversations` - Test Messaging Service Route
- **GET** `{{api_v1}}/users/{{userId}}` - Test User Service Route
- **GET** `actuator/health` - Actuator Health
- **GET** `api/health` - Health Check
- **GET** `{{gateway_base}}/actuator/health` - Gateway Health Check
- **GET** `{{gateway_base}}/actuator/info` - Gateway Info
- **GET** `{{gateway_base}}/actuator/gateway/routes` - Gateway Routes
- **POST** `{{gateway_base}}/actuator/gateway/refresh` - Refresh Gateway Routes
- **POST** `{{api_v1}}/feed/interaction` - Record Comment
- **POST** `{{api_v1}}/feed/interaction` - Record Like
- **POST** `{{api_v1}}/feed/interaction` - Record Share
- **POST** `{{api_v1}}/feed/interaction` - Record View
- **DELETE** `{{api_v1}}/media/reels/{{reelId}}` - Delete Reel
- **GET** `{{api_v1}}/media/reels/{{reelId}}` - Get Reel by ID
- **GET** `api/v1/media/reels` - List Reels
- **GET** `api/v1/media/reels` - List Reels by Category
- **GET** `api/v1/media/reels` - List Reels by Creator
- **POST** `api/v1/media/reels/autogen` - Auto-Generate Demo Reels
- **POST** `api/v1/media/reels/{{reelId}}/interaction` - Record Interaction
- **POST** `api/v1/media/reels/{{reelId}}/interaction` - Record Interaction on Reel
- **POST** `{{api_v1}}/media/reels` - Upload Reel
- **POST** `api/v1/media/reels/metadata` - Upload Reel (Metadata Only)
- **DELETE** `api/v1/conversations/:conversationId/messages/:messageId` - Delete Message
- **DELETE** `api/v1/conversations/{{conversationId}}/messages/{{messageId}}` - Delete Message
- **DELETE** `api/v1/conversations/:conversationId/messages/:messageId/react` - Remove Reaction
- **DELETE** `api/v1/conversations/{{conversationId}}/messages/{{messageId}}/react` - Remove Reaction
- **GET** `api/v1/conversations/{{conversationId}}/messages` - Get Messages
- **GET** `api/v1/conversations/:conversationId/messages` - Get Messages (Paginated)
- **POST** `api/v1/conversations/:conversationId/messages/:messageId/react` - Add Reaction
- **POST** `api/v1/conversations/{{conversationId}}/messages/{{messageId}}/react` - Add Reaction
- **POST** `api/v1/conversations/{{conversationId}}/messages` - Send Message
- **POST** `api/v1/conversations/:conversationId/messages` - Send Reply Message
- **POST** `api/v1/conversations/:conversationId/messages` - Send Text Message
- **PUT** `api/v1/conversations/:conversationId/messages/:messageId/read` - Mark Message as Read
- **PUT** `api/v1/conversations/{{conversationId}}/messages/{{messageId}}/read` - Mark Message as Read
- **DELETE** `api/v1/conversations/{{conversationId}}/messages/{{messageId}}` - Delete Message
- **GET** `api/v1/conversations/{{conversationId}}/messages` - Get Messages
- **GET** `api/v1/conversations/{{conversationId}}` - Get Single Conversation
- **GET** `{{api_v1}}/conversations` - Get User Conversations
- **POST** `api/v1/conversations/{{conversationId}}/messages/{{messageId}}/react` - Add Reaction to Message
- **POST** `{{api_v1}}/conversations` - Create Conversation
- **POST** `api/v1/conversations/{{conversationId}}/messages` - Send Message
- **POST** `{{api_v1}}/auth/register` - Setup: Create Participant User
- **PUT** `api/v1/conversations/{{conversationId}}/messages/{{messageId}}/read` - Mark Message as Read
- **GET** `api/v1/profiles/{{userId}}` - Get Profile by ID
- **GET** `api/v1/profiles/username/{{username}}` - Get Profile by Username
- **PUT** `api/v1/profiles/{{userId}}` - Update Profile
- **GET** `{{api_v1}}/profiles/me` - Get My Profile (Private)
- **GET** `{{api_v1}}/profiles/{{userId}}` - Get Public Profile by ID
- **GET** `{{api_v1}}/profiles/username/{{profileUsername}}` - Get Public Profile by Username
- **PUT** `{{api_v1}}/profiles/me` - Update My Profile (Private)
- **DELETE** `api/v1/users/{{userId}}/settings/privacy/block/2` - Unblock User
- **DELETE** `api/v1/users/{{userId}}/settings/privacy/restrict/3` - Unrestrict User
- **GET** `api/v1/users/{{userId}}/settings` - Get User Settings
- **POST** `api/v1/users/{{userId}}/settings/privacy/block` - Block User
- **POST** `api/v1/users/{{userId}}/settings/privacy/restrict` - Restrict User
- **PUT** `api/v1/users/{{userId}}/settings/account` - Update Account Settings
- **PUT** `api/v1/users/{{userId}}/settings/notifications` - Update Notification Settings
- **PUT** `api/v1/users/{{userId}}/settings/privacy` - Update Privacy Settings
- **PUT** `api/v1/users/{{userId}}/settings/security` - Update Security Settings
- **PUT** `api/v1/users/{{userId}}/settings/theme` - Update Theme Settings
- **GET** `api/v1/users` - Get All Users (Admin)
- **GET** `api/v1/users/{{userId}}/categories` - Get Category Weights
- **GET** `api/v1/users/{{userId}}/priority` - Get Priority List
- **GET** `api/v1/users/{{userId}}/preferences` - Get User Preferences
- **GET** `api/v1/users/email/test@example.com` - Get User by Email (Internal)
- **GET** `api/v1/users/username/{{username}}` - Get User by Username (Internal)
- **POST** `api/v1/users/{{userId}}/categories` - Update Category Weights
- **PUT** `api/v1/users/{{userId}}/priority` - Update Priority List
- **PUT** `api/v1/users/{{userId}}/preferences` - Update User Preferences
- **DELETE** `{{api_v1}}/users/{{userId}}/settings/privacy/block/42` - Unblock User
- **DELETE** `{{api_v1}}/users/{{userId}}/settings/privacy/restrict/99` - Unrestrict User
- **GET** `api/v1/accounts/email/{{email}}` - Get Account by Email
- **GET** `api/v1/accounts/{{accountId}}` - Get Account by ID
- **GET** `api/v1/profiles/{{userId}}` - Get Profile by ID
- **GET** `api/v1/profiles/username/{{profileUsername}}` - Get Profile by Username
- **GET** `{{api_v1}}/users/{{userId}}/preferences` - Get User Preferences
- **GET** `{{api_v1}}/users/{{userId}}/priority` - Get User Priority
- **GET** `{{api_v1}}/users/{{userId}}/settings` - Get User Settings
- **GET** `{{api_v1}}/users/{{userId}}` - Get User by ID
- **POST** `{{api_v1}}/users/{{userId}}/settings/privacy/block` - Block User
- **POST** `{{api_v1}}/users` - Create User
- **POST** `{{api_v1}}/users/{{userId}}/settings/privacy/restrict` - Restrict User
- **PUT** `{{api_v1}}/users/{{userId}}/settings/account` - Update Account Settings
- **PUT** `{{api_v1}}/users/{{userId}}/settings/notifications` - Update Notification Settings
- **PUT** `{{api_v1}}/users/{{userId}}/settings/privacy` - Update Privacy Settings
- **PUT** `api/v1/profiles/{{userId}}` - Update Profile
- **PUT** `{{api_v1}}/users/{{userId}}/settings/security` - Update Security Settings
- **PUT** `{{api_v1}}/users/{{userId}}/settings/theme` - Update Theme Settings
- **PUT** `{{api_v1}}/users/{{userId}}/preferences` - Update User Preferences
- **PUT** `{{api_v1}}/users/{{userId}}/priority` - Update User Priority
- **PUT** `{{api_v1}}/users/{{userId}}` - Update User by ID
- **POST** `{{gateway_base}}/api/webauthn/authenticate/complete` - Authenticate - Complete (stub)
- **POST** `{{gateway_base}}/api/webauthn/authenticate/options` - Authenticate - Options
- **POST** `{{gateway_base}}/api/webauthn/register/complete` - Register - Complete (stub)
- **POST** `{{gateway_base}}/api/webauthn/register/options` - Register - Options

### API Gateway

Complete API Gateway collection for all microservices routes. Routes to: Auth Service (8084), User Service (8081), Media Service (8082), Feed Service (8083), Messaging Service (8087). Gateway runs on port 8080. Updated November 2025.

**Total Endpoints**: 67

#### Endpoints

- **GET** `api/auth/me` - Me
- **GET** `api/auth/verify-email` - Verify Email
- **POST** `api/auth/forgot-password` - Forgot Password
- **POST** `api/auth/login` - Login
- **POST** `api/auth/register` - Register
- **POST** `api/auth/resend-verification` - Resend Verification Email
- **POST** `api/auth/reset-password` - Reset Password
- **GET** `api/feed/feed` - Get Feed
- **GET** `api/feed/recommend` - Get Recommendations
- **POST** `api/feed/users/{{userId}}/categories` - Update User Categories (Feed Webhook)
- **GET** `api/auth/me` - Test Auth Service Route
- **GET** `api/feed/feed` - Test Feed Service Route
- **GET** `api/media/reels` - Test Media Service Route
- **GET** `api/conversations` - Test Messaging Service Route
- **GET** `api/users/{{userId}}` - Test User Service Route
- **GET** `actuator/health` - Gateway Health Check
- **GET** `actuator/info` - Gateway Info
- **GET** `actuator/gateway/routes` - Gateway Routes
- **POST** `actuator/gateway/refresh` - Refresh Gateway Routes
- **POST** `api/feed/interaction` - Record Comment
- **POST** `api/feed/interaction` - Record Like
- **POST** `api/feed/interaction` - Record Share
- **POST** `api/feed/interaction` - Record View
- **DELETE** `api/media/reels/{{reelId}}` - Delete Reel
- **GET** `api/media/reels/{{reelId}}` - Get Reel by ID
- **GET** `api/media/reels` - List Reels
- **GET** `api/media/reels` - List Reels by Category
- **GET** `api/media/reels` - List Reels by Creator
- **POST** `api/media/reels/autogen` - Auto-Generate Demo Reels
- **POST** `api/media/reels/{{reelId}}/interaction` - Record Interaction
- **POST** `api/media/reels/{{reelId}}/interaction` - Record Interaction on Reel
- **POST** `api/media/reels` - Upload Reel
- **POST** `api/media/reels/metadata` - Upload Reel (Metadata Only)
- **DELETE** `api/conversations/{{conversationId}}/messages/{{messageId}}` - Delete Message
- **GET** `api/conversations/{{conversationId}}/messages` - Get Messages
- **GET** `api/conversations/{{conversationId}}` - Get Single Conversation
- **GET** `api/conversations` - Get User Conversations
- **POST** `api/conversations/{{conversationId}}/messages/{{messageId}}/react` - Add Reaction to Message
- **POST** `api/conversations` - Create Conversation
- **POST** `api/conversations/{{conversationId}}/messages` - Send Message
- **PUT** `api/conversations/{{conversationId}}/messages/{{messageId}}/read` - Mark Message as Read
- **DELETE** `api/users/{{userId}}/settings/privacy/block/42` - Unblock User
- **DELETE** `api/users/{{userId}}/settings/privacy/restrict/99` - Unrestrict User
- **GET** `api/users/accounts/email/{{email}}` - Get Account by Email
- **GET** `api/users/accounts/{{accountId}}` - Get Account by ID
- **GET** `api/users/profiles/{{userId}}` - Get Profile by ID
- **GET** `api/users/profiles/username/{{profileUsername}}` - Get Profile by Username
- **GET** `api/users/{{userId}}/preferences` - Get User Preferences
- **GET** `api/users/{{userId}}/priority` - Get User Priority
- **GET** `api/users/{{userId}}/settings` - Get User Settings
- **GET** `api/users/{{userId}}` - Get User by ID
- **POST** `api/users/{{userId}}/settings/privacy/block` - Block User
- **POST** `api/users` - Create User
- **POST** `api/users/{{userId}}/settings/privacy/restrict` - Restrict User
- **PUT** `api/users/{{userId}}/settings/account` - Update Account Settings
- **PUT** `api/users/{{userId}}/settings/notifications` - Update Notification Settings
- **PUT** `api/users/{{userId}}/settings/privacy` - Update Privacy Settings
- **PUT** `api/users/profiles/{{userId}}` - Update Profile
- **PUT** `api/users/{{userId}}/settings/security` - Update Security Settings
- **PUT** `api/users/{{userId}}/settings/theme` - Update Theme Settings
- **PUT** `api/users/{{userId}}/preferences` - Update User Preferences
- **PUT** `api/users/{{userId}}/priority` - Update User Priority
- **PUT** `api/users/{{userId}}` - Update User by ID
- **POST** `api/webauthn/authenticate/complete` - Authenticate - Complete (stub)
- **POST** `api/webauthn/authenticate/options` - Authenticate - Options
- **POST** `api/webauthn/register/complete` - Register - Complete (stub)
- **POST** `api/webauthn/register/options` - Register - Options

### API Gateway

Complete API Gateway collection for all microservices routes. Routes to: Auth Service (8084), User Service (8081), Media Service (8082), Feed Service (8083), Messaging Service (8087). Gateway runs on port 8080. Updated November 2025.

**Total Endpoints**: 67

#### Endpoints

- **GET** `api/auth/me` - Me
- **GET** `api/auth/verify-email` - Verify Email
- **POST** `api/auth/forgot-password` - Forgot Password
- **POST** `api/auth/login` - Login
- **POST** `api/auth/register` - Register
- **POST** `api/auth/resend-verification` - Resend Verification Email
- **POST** `api/auth/reset-password` - Reset Password
- **GET** `api/feed/feed` - Get Feed
- **GET** `api/feed/recommend` - Get Recommendations
- **POST** `api/feed/users/{{userId}}/categories` - Update User Categories (Feed Webhook)
- **GET** `api/auth/me` - Test Auth Service Route
- **GET** `api/feed/feed` - Test Feed Service Route
- **GET** `api/media/reels` - Test Media Service Route
- **GET** `api/conversations` - Test Messaging Service Route
- **GET** `api/users/{{userId}}` - Test User Service Route
- **GET** `actuator/health` - Gateway Health Check
- **GET** `actuator/info` - Gateway Info
- **GET** `actuator/gateway/routes` - Gateway Routes
- **POST** `actuator/gateway/refresh` - Refresh Gateway Routes
- **POST** `api/feed/interaction` - Record Comment
- **POST** `api/feed/interaction` - Record Like
- **POST** `api/feed/interaction` - Record Share
- **POST** `api/feed/interaction` - Record View
- **DELETE** `api/media/reels/{{reelId}}` - Delete Reel
- **GET** `api/media/reels/{{reelId}}` - Get Reel by ID
- **GET** `api/media/reels` - List Reels
- **GET** `api/media/reels` - List Reels by Category
- **GET** `api/media/reels` - List Reels by Creator
- **POST** `api/media/reels/autogen` - Auto-Generate Demo Reels
- **POST** `api/media/reels/{{reelId}}/interaction` - Record Interaction
- **POST** `api/media/reels/{{reelId}}/interaction` - Record Interaction on Reel
- **POST** `api/media/reels` - Upload Reel
- **POST** `api/media/reels/metadata` - Upload Reel (Metadata Only)
- **DELETE** `api/conversations/{{conversationId}}/messages/{{messageId}}` - Delete Message
- **GET** `api/conversations/{{conversationId}}/messages` - Get Messages
- **GET** `api/conversations/{{conversationId}}` - Get Single Conversation
- **GET** `api/conversations` - Get User Conversations
- **POST** `api/conversations/{{conversationId}}/messages/{{messageId}}/react` - Add Reaction to Message
- **POST** `api/conversations` - Create Conversation
- **POST** `api/conversations/{{conversationId}}/messages` - Send Message
- **PUT** `api/conversations/{{conversationId}}/messages/{{messageId}}/read` - Mark Message as Read
- **DELETE** `api/users/{{userId}}/settings/privacy/block/42` - Unblock User
- **DELETE** `api/users/{{userId}}/settings/privacy/restrict/99` - Unrestrict User
- **GET** `api/users/accounts/email/{{email}}` - Get Account by Email
- **GET** `api/users/accounts/{{accountId}}` - Get Account by ID
- **GET** `api/users/profiles/{{userId}}` - Get Profile by ID
- **GET** `api/users/profiles/username/{{profileUsername}}` - Get Profile by Username
- **GET** `api/users/{{userId}}/preferences` - Get User Preferences
- **GET** `api/users/{{userId}}/priority` - Get User Priority
- **GET** `api/users/{{userId}}/settings` - Get User Settings
- **GET** `api/users/{{userId}}` - Get User by ID
- **POST** `api/users/{{userId}}/settings/privacy/block` - Block User
- **POST** `api/users` - Create User
- **POST** `api/users/{{userId}}/settings/privacy/restrict` - Restrict User
- **PUT** `api/users/{{userId}}/settings/account` - Update Account Settings
- **PUT** `api/users/{{userId}}/settings/notifications` - Update Notification Settings
- **PUT** `api/users/{{userId}}/settings/privacy` - Update Privacy Settings
- **PUT** `api/users/profiles/{{userId}}` - Update Profile
- **PUT** `api/users/{{userId}}/settings/security` - Update Security Settings
- **PUT** `api/users/{{userId}}/settings/theme` - Update Theme Settings
- **PUT** `api/users/{{userId}}/preferences` - Update User Preferences
- **PUT** `api/users/{{userId}}/priority` - Update User Priority
- **PUT** `api/users/{{userId}}` - Update User by ID
- **POST** `api/webauthn/authenticate/complete` - Authenticate - Complete (stub)
- **POST** `api/webauthn/authenticate/options` - Authenticate - Options
- **POST** `api/webauthn/register/complete` - Register - Complete (stub)
- **POST** `api/webauthn/register/options` - Register - Options

### User Service

User management - profiles, preferences, settings, accounts, categories (API v1)

**Total Endpoints**: 26

#### Endpoints

- **GET** `api/v1/accounts/email/test@example.com` - Get Account by Email
- **GET** `api/v1/accounts/{{userId}}` - Get Account by ID
- **POST** `api/v1/accounts` - Create Account
- **PUT** `api/v1/accounts/{{userId}}` - Update Account
- **GET** `api/v1/profiles/{{userId}}` - Get Profile by ID
- **GET** `api/v1/profiles/username/{{username}}` - Get Profile by Username
- **PUT** `api/v1/profiles/{{userId}}` - Update Profile
- **DELETE** `api/v1/users/{{userId}}/settings/privacy/block/2` - Unblock User
- **DELETE** `api/v1/users/{{userId}}/settings/privacy/restrict/3` - Unrestrict User
- **GET** `api/v1/users/{{userId}}/settings` - Get User Settings
- **POST** `api/v1/users/{{userId}}/settings/privacy/block` - Block User
- **POST** `api/v1/users/{{userId}}/settings/privacy/restrict` - Restrict User
- **PUT** `api/v1/users/{{userId}}/settings/account` - Update Account Settings
- **PUT** `api/v1/users/{{userId}}/settings/notifications` - Update Notification Settings
- **PUT** `api/v1/users/{{userId}}/settings/privacy` - Update Privacy Settings
- **PUT** `api/v1/users/{{userId}}/settings/security` - Update Security Settings
- **PUT** `api/v1/users/{{userId}}/settings/theme` - Update Theme Settings
- **GET** `api/v1/users` - Get All Users (Admin)
- **GET** `api/v1/users/{{userId}}/categories` - Get Category Weights
- **GET** `api/v1/users/{{userId}}/priority` - Get Priority List
- **GET** `api/v1/users/{{userId}}/preferences` - Get User Preferences
- **GET** `api/v1/users/email/test@example.com` - Get User by Email (Internal)
- **GET** `api/v1/users/username/{{username}}` - Get User by Username (Internal)
- **POST** `api/v1/users/{{userId}}/categories` - Update Category Weights
- **PUT** `api/v1/users/{{userId}}/priority` - Update Priority List
- **PUT** `api/v1/users/{{userId}}/preferences` - Update User Preferences

### Auth Service

Authentication service - register, login, email verification, password reset

**Total Endpoints**: 7

#### Endpoints

- **GET** `api/auth/me` - Get Current User (Me)
- **GET** `api/auth/verify-email` - Verify Email
- **POST** `api/auth/forgot-password` - Forgot Password
- **POST** `api/auth/login` - Login
- **POST** `api/auth/register` - Register
- **POST** `api/auth/resend-verification` - Resend Verification Email
- **POST** `api/auth/reset-password` - Reset Password

### Messaging Service API

REST API and WebSocket endpoints for messaging service

**Total Endpoints**: 16

#### Endpoints

- **DELETE** `api/v1/conversations/:conversationId` - Delete Conversation
- **DELETE** `api/v1/conversations/:conversationId/participants/:participantId` - Remove Participant from Group
- **GET** `api/v1/conversations/:conversationId` - Get Conversation Details
- **GET** `api/v1/conversations` - Get User Conversations
- **POST** `api/v1/conversations/:conversationId/participants/:participantId` - Add Participant to Group
- **POST** `api/v1/conversations` - Create Group Conversation
- **POST** `api/v1/conversations` - Create One-to-One Conversation
- **GET** `actuator/health` - Actuator Health
- **GET** `api/health` - Health Check
- **DELETE** `api/v1/conversations/:conversationId/messages/:messageId` - Delete Message
- **DELETE** `api/v1/conversations/:conversationId/messages/:messageId/react` - Remove Reaction
- **GET** `api/v1/conversations/:conversationId/messages` - Get Messages (Paginated)
- **POST** `api/v1/conversations/:conversationId/messages/:messageId/react` - Add Reaction
- **POST** `api/v1/conversations/:conversationId/messages` - Send Reply Message
- **POST** `api/v1/conversations/:conversationId/messages` - Send Text Message
- **PUT** `api/v1/conversations/:conversationId/messages/:messageId/read` - Mark Message as Read

### Messaging Service

Real-time messaging - conversations, messages, reactions

**Total Endpoints**: 12

#### Endpoints

- **DELETE** `api/v1/conversations/{{conversationId}}` - Delete Conversation
- **DELETE** `api/v1/conversations/{{conversationId}}/participants/{{participantId}}` - Remove Participant
- **GET** `api/v1/conversations/{{conversationId}}` - Get Single Conversation
- **GET** `api/v1/conversations` - Get User Conversations
- **POST** `api/v1/conversations/{{conversationId}}/participants/{{participantId}}` - Add Participant
- **POST** `api/v1/conversations` - Create Conversation
- **DELETE** `api/v1/conversations/{{conversationId}}/messages/{{messageId}}` - Delete Message
- **DELETE** `api/v1/conversations/{{conversationId}}/messages/{{messageId}}/react` - Remove Reaction
- **GET** `api/v1/conversations/{{conversationId}}/messages` - Get Messages
- **POST** `api/v1/conversations/{{conversationId}}/messages/{{messageId}}/react` - Add Reaction
- **POST** `api/v1/conversations/{{conversationId}}/messages` - Send Message
- **PUT** `api/v1/conversations/{{conversationId}}/messages/{{messageId}}/read` - Mark Message as Read

### API Gateway

Complete API Gateway collection for all microservices routes. Routes to: Auth Service (8084), User Service (8081), Media Service (8082), Feed Service (8083), Messaging Service (8087). Gateway runs on port 8080. Updated November 2025.

**Total Endpoints**: 72

#### Endpoints

- **GET** `api/v1/auth/me` - Me
- **GET** `{{api_v1}}/auth/verify-email?token={{emailVerifyToken}}` - Verify Email
- **POST** `{{api_v1}}/auth/forgot-password` - Forgot Password
- **POST** `{{api_v1}}/auth/login` - Login
- **POST** `api/v1/auth/register` - Register
- **POST** `{{api_v1}}/auth/resend-verification` - Resend Verification Email
- **POST** `{{api_v1}}/auth/reset-password` - Reset Password
- **GET** `api/v1/feed` - Get Feed
- **GET** `api/v1/feed/recommend` - Get Recommendations
- **POST** `{{api_v1}}/feed/users/{{userId}}/categories` - Update User Categories (Feed Webhook)
- **GET** `{{api_v1}}/auth/me` - Test Auth Service Route
- **GET** `api/v1/feed` - Test Feed Service Route
- **GET** `api/v1/media/reels` - Test Media Service Route
- **GET** `api/v1/conversations` - Test Messaging Service Route
- **GET** `{{api_v1}}/users/{{userId}}` - Test User Service Route
- **GET** `{{gateway_base}}/actuator/health` - Gateway Health Check
- **GET** `{{gateway_base}}/actuator/info` - Gateway Info
- **GET** `{{gateway_base}}/actuator/gateway/routes` - Gateway Routes
- **POST** `{{gateway_base}}/actuator/gateway/refresh` - Refresh Gateway Routes
- **POST** `{{api_v1}}/feed/interaction` - Record Comment
- **POST** `{{api_v1}}/feed/interaction` - Record Like
- **POST** `{{api_v1}}/feed/interaction` - Record Share
- **POST** `{{api_v1}}/feed/interaction` - Record View
- **DELETE** `{{api_v1}}/media/reels/{{reelId}}` - Delete Reel
- **GET** `{{api_v1}}/media/reels/{{reelId}}` - Get Reel by ID
- **GET** `api/v1/media/reels` - List Reels
- **GET** `api/v1/media/reels` - List Reels by Category
- **GET** `api/v1/media/reels` - List Reels by Creator
- **POST** `api/v1/media/reels/autogen` - Auto-Generate Demo Reels
- **POST** `api/v1/media/reels/{{reelId}}/interaction` - Record Interaction
- **POST** `api/v1/media/reels/{{reelId}}/interaction` - Record Interaction on Reel
- **POST** `{{api_v1}}/media/reels` - Upload Reel
- **POST** `api/v1/media/reels/metadata` - Upload Reel (Metadata Only)
- **DELETE** `api/v1/conversations/{{conversationId}}/messages/{{messageId}}` - Delete Message
- **GET** `api/v1/conversations/{{conversationId}}/messages` - Get Messages
- **GET** `api/v1/conversations/{{conversationId}}` - Get Single Conversation
- **GET** `{{api_v1}}/conversations` - Get User Conversations
- **POST** `api/v1/conversations/{{conversationId}}/messages/{{messageId}}/react` - Add Reaction to Message
- **POST** `{{api_v1}}/conversations` - Create Conversation
- **POST** `api/v1/conversations/{{conversationId}}/messages` - Send Message
- **POST** `{{api_v1}}/auth/register` - Setup: Create Participant User
- **PUT** `api/v1/conversations/{{conversationId}}/messages/{{messageId}}/read` - Mark Message as Read
- **GET** `{{api_v1}}/profiles/me` - Get My Profile (Private)
- **GET** `{{api_v1}}/profiles/{{userId}}` - Get Public Profile by ID
- **GET** `{{api_v1}}/profiles/username/{{profileUsername}}` - Get Public Profile by Username
- **PUT** `{{api_v1}}/profiles/me` - Update My Profile (Private)
- **DELETE** `{{api_v1}}/users/{{userId}}/settings/privacy/block/42` - Unblock User
- **DELETE** `{{api_v1}}/users/{{userId}}/settings/privacy/restrict/99` - Unrestrict User
- **GET** `api/v1/accounts/email/{{email}}` - Get Account by Email
- **GET** `api/v1/accounts/{{accountId}}` - Get Account by ID
- **GET** `api/v1/profiles/{{userId}}` - Get Profile by ID
- **GET** `api/v1/profiles/username/{{profileUsername}}` - Get Profile by Username
- **GET** `{{api_v1}}/users/{{userId}}/preferences` - Get User Preferences
- **GET** `{{api_v1}}/users/{{userId}}/priority` - Get User Priority
- **GET** `{{api_v1}}/users/{{userId}}/settings` - Get User Settings
- **GET** `{{api_v1}}/users/{{userId}}` - Get User by ID
- **POST** `{{api_v1}}/users/{{userId}}/settings/privacy/block` - Block User
- **POST** `{{api_v1}}/users` - Create User
- **POST** `{{api_v1}}/users/{{userId}}/settings/privacy/restrict` - Restrict User
- **PUT** `{{api_v1}}/users/{{userId}}/settings/account` - Update Account Settings
- **PUT** `{{api_v1}}/users/{{userId}}/settings/notifications` - Update Notification Settings
- **PUT** `{{api_v1}}/users/{{userId}}/settings/privacy` - Update Privacy Settings
- **PUT** `api/v1/profiles/{{userId}}` - Update Profile
- **PUT** `{{api_v1}}/users/{{userId}}/settings/security` - Update Security Settings
- **PUT** `{{api_v1}}/users/{{userId}}/settings/theme` - Update Theme Settings
- **PUT** `{{api_v1}}/users/{{userId}}/preferences` - Update User Preferences
- **PUT** `{{api_v1}}/users/{{userId}}/priority` - Update User Priority
- **PUT** `{{api_v1}}/users/{{userId}}` - Update User by ID
- **POST** `{{gateway_base}}/api/webauthn/authenticate/complete` - Authenticate - Complete (stub)
- **POST** `{{gateway_base}}/api/webauthn/authenticate/options` - Authenticate - Options
- **POST** `{{gateway_base}}/api/webauthn/register/complete` - Register - Complete (stub)
- **POST** `{{gateway_base}}/api/webauthn/register/options` - Register - Options


## Configuration

### Environment Variables

```
gateway_base=http://localhost:8080
ws_url=http://localhost:8087
username=demotest
password=Demo@test1
email=demo@example.com
```

### WebSocket Note

WebSocket connections for messaging service connect directly to the service:
- **HTTP APIs**: `http://localhost:8080/api/v1/...` (through gateway)
- **WebSocket**: `http://localhost:8087/ws/messages` (direct to service)

See `WEBSOCKET_QUICK_REFERENCE.md` for details.
