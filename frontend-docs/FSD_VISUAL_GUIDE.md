# Feature-Sliced Design Visual Guide

## 🎨 Layer Architecture Diagram

```
┌───────────────────────────────────────────────────────────────────┐
│                         🔴 APP LAYER                              │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐              │
│  │  Providers  │  │   Routing   │  │   Styles    │              │
│  │  (Auth,     │  │  (Router    │  │  (Global    │              │
│  │   Store)    │  │   Config)   │  │   Theme)    │              │
│  └─────────────┘  └─────────────┘  └─────────────┘              │
└───────────────────────────────────────────────────────────────────┘
                              ↓ imports from
┌───────────────────────────────────────────────────────────────────┐
│                        🟠 PAGES LAYER                             │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐              │
│  │  LoginPage  │  │  FeedPage   │  │ProfilePage  │              │
│  │  /login     │  │   /feed     │  │ /profile/:id│              │
│  └─────────────┘  └─────────────┘  └─────────────┘              │
└───────────────────────────────────────────────────────────────────┘
                              ↓ imports from
┌───────────────────────────────────────────────────────────────────┐
│                       🟡 WIDGETS LAYER                            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐              │
│  │   Header    │  │  FeedList   │  │   Sidebar   │              │
│  │ (Nav, Logo) │  │ (Infinite   │  │  (Menu,     │              │
│  │             │  │  Scroll)    │  │   Links)    │              │
│  └─────────────┘  └─────────────┘  └─────────────┘              │
└───────────────────────────────────────────────────────────────────┘
                              ↓ imports from
┌───────────────────────────────────────────────────────────────────┐
│                      🟢 FEATURES LAYER                            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐              │
│  │    Login    │  │     Like    │  │   Upload    │              │
│  │  (Form +    │  │  (Button +  │  │  (Form +    │              │
│  │   Logic)    │  │   Logic)    │  │   Logic)    │              │
│  └─────────────┘  └─────────────┘  └─────────────┘              │
└───────────────────────────────────────────────────────────────────┘
                              ↓ imports from
┌───────────────────────────────────────────────────────────────────┐
│                      🔵 ENTITIES LAYER                            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐              │
│  │    User     │  │    Reel     │  │   Comment   │              │
│  │  (Model +   │  │  (Model +   │  │  (Model +   │              │
│  │   API +     │  │   API +     │  │   API +     │              │
│  │   UI)       │  │   UI)       │  │   UI)       │              │
│  └─────────────┘  └─────────────┘  └─────────────┘              │
└───────────────────────────────────────────────────────────────────┘
                              ↓ imports from
┌───────────────────────────────────────────────────────────────────┐
│                       🟣 SHARED LAYER                             │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐              │
│  │   UI Kit    │  │ API Client  │  │   Hooks &   │              │
│  │ (Button,    │  │ (Axios,     │  │   Utils     │              │
│  │  Input,     │  │  Interceptor│  │ (debounce,  │              │
│  │  Modal)     │  │   Config)   │  │  format)    │              │
│  └─────────────┘  └─────────────┘  └─────────────┘              │
└───────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Data Flow Example: User Likes a Reel

```
┌─────────────────────────────────────────────────────────────────┐
│  USER ACTION: Clicks Like Button                                │
└─────────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────────┐
│  🟠 FeedPage (pages/feed)                                       │
│  └─> Renders the feed layout                                    │
└─────────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────────┐
│  🟡 FeedList Widget (widgets/feed-list)                         │
│  └─> Maps reels and renders each with interactions              │
└─────────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────────┐
│  🟢 LikeButton Feature (features/reel-interaction/like)         │
│  └─> Handles click event                                        │
│  └─> Calls useLike hook                                         │
│  └─> Shows loading state                                        │
└─────────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────────┐
│  🔵 Interaction Entity (entities/interaction)                   │
│  └─> interactionApi.like(reelId)                                │
│  └─> Updates local state                                        │
└─────────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────────┐
│  🟣 API Client (shared/api)                                     │
│  └─> POST /feed/interactions                                    │
│  └─> Adds auth token                                            │
│  └─> Handles errors                                             │
└─────────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────────┐
│  🌐 BACKEND (API Gateway → Feed Service)                        │
│  └─> Processes like interaction                                 │
│  └─> Updates database                                           │
│  └─> Returns success                                            │
└─────────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────────┐
│  🔙 RESPONSE FLOWS BACK UP                                      │
│  └─> Shared: Receives API response                              │
│  └─> Entity: Updates reel like count                            │
│  └─> Feature: Shows success feedback                            │
│  └─> Widget: Re-renders with new count                          │
│  └─> Page: Displays updated UI                                  │
└─────────────────────────────────────────────────────────────────┘
```

---

## 📦 Slice Structure: Feature Example

```
features/reel-interaction/like/
│
├── ui/                          # 🎨 UI Components
│   ├── LikeButton.tsx          # The button component
│   ├── LikeButton.module.css   # Scoped styles
│   └── LikeAnimation.tsx       # Animation component
│
├── model/                       # 🧠 Business Logic
│   ├── use-like.ts             # Custom hook for like logic
│   ├── like-store.ts           # State management (if needed)
│   └── like-schema.ts          # Validation schema
│
├── lib/                         # 🛠️ Helper Functions
│   └── format-like-count.ts    # Format: 1234 → "1.2K"
│
├── config/                      # ⚙️ Configuration
│   └── like-config.ts          # Feature-specific config
│
└── index.ts                     # 📤 Public API
    export { LikeButton } from './ui/LikeButton';
    export { useLike } from './model/use-like';
```

---

## 🎯 Import Rules Visualization

```
┌─────────────────────────────────────────────────────────────────┐
│                     ALLOWED IMPORTS                              │
└─────────────────────────────────────────────────────────────────┘

app ────────────┐
                │
pages ──────────┼────┐
                │    │
widgets ────────┼────┼────┐
                │    │    │
features ───────┼────┼────┼────┐
                │    │    │    │
entities ───────┼────┼────┼────┼────┐
                │    │    │    │    │
shared ◄────────┴────┴────┴────┴────┘
  ↑
  └── Can be imported by all layers


┌─────────────────────────────────────────────────────────────────┐
│                    FORBIDDEN IMPORTS                             │
└─────────────────────────────────────────────────────────────────┘

❌ features/auth/login  ──X──>  features/profile/edit
   (Same-level imports prohibited)

❌ entities/user  ──X──>  features/auth/login
   (Lower layers cannot import higher layers)

❌ widgets/feed-list  ──X──>  pages/feed
   (Lower layers cannot import higher layers)

❌ shared/ui/button  ──X──>  entities/user
   (Shared imports nothing)
```

---

## 🗂️ Complete Project Tree

```
src/
│
├── 🔴 app/
│   ├── providers/
│   │   ├── with-router.tsx        # Router provider
│   │   ├── with-store.tsx         # State provider
│   │   └── with-auth.tsx          # Auth provider
│   ├── routes/
│   │   ├── index.tsx              # Route config
│   │   └── protected-route.tsx    # Auth guard
│   ├── styles/
│   │   ├── index.css              # Global styles
│   │   └── variables.css          # CSS variables
│   └── index.tsx                  # App root
│
├── 🟠 pages/
│   ├── feed/
│   │   ├── ui/FeedPage.tsx
│   │   ├── model/use-feed-page.ts
│   │   └── index.ts
│   ├── profile/
│   │   └── ui/ProfilePage.tsx
│   └── login/
│       └── ui/LoginPage.tsx
│
├── 🟡 widgets/
│   ├── header/
│   │   ├── ui/Header.tsx
│   │   └── index.ts
│   ├── sidebar/
│   │   └── ui/Sidebar.tsx
│   └── feed-list/
│       ├── ui/FeedList.tsx
│       ├── model/use-infinite-feed.ts
│       └── index.ts
│
├── 🟢 features/
│   ├── auth/
│   │   ├── login/
│   │   │   ├── ui/LoginForm.tsx
│   │   │   ├── model/use-login.ts
│   │   │   └── index.ts
│   │   └── register/
│   │       ├── ui/RegisterForm.tsx
│   │       └── index.ts
│   ├── reel-interaction/
│   │   ├── like/
│   │   │   ├── ui/LikeButton.tsx
│   │   │   ├── model/use-like.ts
│   │   │   └── index.ts
│   │   ├── comment/
│   │   │   ├── ui/CommentButton.tsx
│   │   │   └── index.ts
│   │   └── share/
│   └── video-upload/
│       ├── ui/VideoUploadForm.tsx
│       ├── model/use-video-upload.ts
│       └── index.ts
│
├── 🔵 entities/
│   ├── user/
│   │   ├── model/
│   │   │   ├── types.ts
│   │   │   └── user-store.ts
│   │   ├── api/user-api.ts
│   │   ├── ui/
│   │   │   ├── UserCard.tsx
│   │   │   └── UserAvatar.tsx
│   │   └── index.ts
│   ├── reel/
│   │   ├── model/types.ts
│   │   ├── api/reel-api.ts
│   │   ├── ui/ReelCard.tsx
│   │   └── index.ts
│   └── comment/
│       ├── model/types.ts
│       ├── api/comment-api.ts
│       └── index.ts
│
└── 🟣 shared/
    ├── ui/                       # UI Kit
    │   ├── button/
    │   │   ├── Button.tsx
    │   │   ├── Button.module.css
    │   │   └── index.ts
    │   ├── input/
    │   ├── modal/
    │   ├── spinner/
    │   └── index.ts
    ├── api/                      # API Layer
    │   ├── base/
    │   │   ├── api-client.ts
    │   │   └── interceptors.ts
    │   └── index.ts
    ├── lib/                      # Utilities
    │   ├── date/format-date.ts
    │   ├── string/truncate.ts
    │   └── storage/token-storage.ts
    ├── hooks/                    # Common Hooks
    │   ├── use-debounce.ts
    │   ├── use-local-storage.ts
    │   └── index.ts
    ├── config/                   # Configuration
    │   ├── constants.ts
    │   └── routes.ts
    └── types/                    # Common Types
        └── common.ts
```

---

## 🔗 Backend Microservices ↔ Frontend FSD Mapping

```
┌──────────────────────────────────────────────────────────────────┐
│                         BACKEND                                   │
└──────────────────────────────────────────────────────────────────┘
                              ↓
┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐
│  auth-service    │  │  user-service    │  │  media-service   │
│  Port: 8081      │  │  Port: 8082      │  │  Port: 8083      │
└────────┬─────────┘  └────────┬─────────┘  └────────┬─────────┘
         │                     │                      │
         └──────────┬──────────┴──────────┬──────────┘
                    │                     │
┌───────────────────▼─────────────────────▼───────────────────────┐
│                     api-gateway                                  │
│                   Port: 8080                                     │
└──────────────────────────────┬───────────────────────────────────┘
                               │ HTTP/REST API
                               ↓
┌──────────────────────────────────────────────────────────────────┐
│                         FRONTEND (FSD)                            │
└──────────────────────────────────────────────────────────────────┘
                               ↓
┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐
│  entities/user   │  │  entities/reel   │  │entities/comment  │
│  (User model     │  │  (Reel model     │  │  (Comment model  │
│   + API)         │  │   + API)         │  │   + API)         │
└────────┬─────────┘  └────────┬─────────┘  └────────┬─────────┘
         │                     │                      │
         └──────────┬──────────┴──────────┬──────────┘
                    │                     │
                    ↓                     ↓
┌───────────────────────────────────────────────────────────────┐
│                    features/                                   │
│  ┌────────────┐  ┌────────────┐  ┌────────────┐              │
│  │auth/login  │  │reel-inter- │  │video-      │              │
│  │auth/       │  │action/like │  │upload      │              │
│  │register    │  │           │  │            │              │
│  └────────────┘  └────────────┘  └────────────┘              │
└───────────────────────────────────────────────────────────────┘
```

---

## 🎓 Learning Path

```
1. START HERE
   │
   ├─> Read: FSD_QUICK_REFERENCE.md
   │   └─> Understand layers and rules
   │
2. HANDS-ON
   │
   ├─> Follow: REACT_QUICK_START.md
   │   └─> Build basic FSD structure
   │
3. DEEP DIVE
   │
   ├─> Study: FRONTEND_ARCHITECTURE_GUIDE.md
   │   └─> Learn advanced patterns
   │
4. BUILD
   │
   └─> Create features following FSD
       └─> Start with shared → entities → features
```

---

## 🚀 Quick Decision Tree

```
Need to add new code? Ask yourself:

Is it reusable with NO business logic?
└─> YES → 🟣 shared/

Is it a business entity (user, reel, comment)?
└─> YES → 🔵 entities/

Is it a user interaction (login, like, upload)?
└─> YES → 🟢 features/

Does it combine multiple features into a block?
└─> YES → 🟡 widgets/

Is it a full-page route?
└─> YES → 🟠 pages/

Is it global config/routing/providers?
└─> YES → 🔴 app/
```

---

## ✅ FSD Best Practices

1. **Always use Public API** (`index.ts`)
2. **Follow import rules** (higher → lower only)
3. **Keep slices independent** (no cross-imports at same level)
4. **Use segments consistently** (ui/, model/, api/, lib/)
5. **Start from bottom** (shared first, then entities, etc.)
6. **One responsibility per slice**
7. **Co-locate related code** (keep UI, logic, styles together)

---

**🎨 Visual learning complete! Now you understand FSD architecture.**

