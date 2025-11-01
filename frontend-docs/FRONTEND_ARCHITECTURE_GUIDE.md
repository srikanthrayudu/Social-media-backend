│   │   │   │   ├── truncate.ts
│   │   │   │   ├── capitalize.ts
│   │   │   │   └── index.ts
│   │   │   ├── validation/
│   │   │   │   ├── validators.ts
│   │   │   │   └── schemas.ts
│   │   │   ├── storage/
│   │   │   │   ├── local-storage.ts
│   │   │   │   ├── session-storage.ts
│   │   │   │   └── token-storage.ts
│   │   │   └── index.ts
# 🏗️ Industry-Level Frontend Architecture Guide
│   │   ├── hooks/                         # Common hooks
│   │   │   ├── use-debounce.ts
│   │   │   ├── use-throttle.ts
│   │   │   ├── use-local-storage.ts
│   │   │   ├── use-media-query.ts
│   │   │   ├── use-intersection-observer.ts
│   │   │   ├── use-click-outside.ts
---

│   │   ├── config/                        # Configuration
│   │   │   ├── constants.ts
│   │   │   ├── env.ts
│   │   │   ├── routes.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── types/                         # Common types
│   │   │   ├── common.ts
│   │   │   ├── api.ts
│   │   │   └── index.ts
│   │   │
│   │   └── index.ts
│   │
│   ├── index.tsx                          # React entry point
│   └── vite-env.d.ts                      # Vite types
│
├── .env                                    # Environment variables
├── .env.example
├── .gitignore
├── package.json
├── tsconfig.json
├── vite.config.ts                          # or webpack.config.js
└── README.md
```

### FSD Layer Import Rules

```
app        → pages, widgets, features, entities, shared ✅
pages      → widgets, features, entities, shared ✅
widgets    → features, entities, shared ✅
features   → entities, shared ✅
entities   → shared ✅
shared     → nothing (self-contained) ✅

❌ Same-layer imports prohibited
❌ Lower-to-higher layer imports prohibited
```

---

## 🔷 FSD Layer Responsibilities

### 🔴 Layer 1: App Layer (`src/app/`)

**Purpose:** Application initialization, global configurations, and providers.

**Responsibilities:**
- App entry point and root component
- Global providers (Router, State, Theme, Auth)
- Route configuration
- Global styles and theme
- App-level error boundaries

**Rules:**
- ✅ Can import from ALL layers
- ✅ Only one instance per application
- ❌ NO business logic
- ❌ NO feature-specific code

**Example:**

```typescript
// src/app/index.tsx
import { StrictMode } from 'react';
import { RouterProvider } from 'react-router-dom';
import { router } from './routes';
import { StoreProvider } from './providers/with-store';
import { AuthProvider } from './providers/with-auth';
import './styles/index.css';

export const App = () => {
  return (
    <StrictMode>
      <StoreProvider>
        <AuthProvider>
          <RouterProvider router={router} />
        </AuthProvider>
      </StoreProvider>
    </StrictMode>
  );
};
```

---

### 🟠 Layer 2: Pages Layer (`src/pages/`)

**Purpose:** Full-page components that represent routes in your application.

**Responsibilities:**
- Route pages/screens
- Compose widgets and features
- Handle page-level state
- SEO and metadata
- Page-level data fetching

**Rules:**
- ✅ Can import: widgets, features, entities, shared
- ❌ Cannot import: other pages, app
- ✅ One page = One route
- ❌ NO reusable UI components

**Example:**

```typescript
// src/pages/feed/ui/FeedPage.tsx
import { FeedList } from '@/widgets/feed-list';
import { Header } from '@/widgets/header';
import { Sidebar } from '@/widgets/sidebar';
import { useFeedPage } from '../model/use-feed-page';

export const FeedPage = () => {
  const { userId, isLoading } = useFeedPage();

  if (isLoading) return <div>Loading...</div>;

  return (
    <div className="feed-page">
      <Header />
      <div className="feed-page__content">
        <Sidebar />
        <main>
          <FeedList userId={userId} />
        </main>
      </div>
    </div>
  );
};
```

---

### 🟡 Layer 3: Widgets Layer (`src/widgets/`)

**Purpose:** Complex composite UI blocks that combine multiple features.

**Responsibilities:**
- Composite blocks (header, sidebar, feed list)
- Combine multiple features
- Complex UI patterns
- Widget-level state management

**Rules:**
- ✅ Can import: features, entities, shared
- ❌ Cannot import: pages, app, other widgets
- ✅ Self-contained and reusable
- ✅ Can have own state/hooks

**Example:**

```typescript
// src/widgets/feed-list/ui/FeedList.tsx
import { ReelCard } from '@/entities/reel';
import { LikeButton } from '@/features/reel-interaction/like';
import { CommentButton } from '@/features/reel-interaction/comment';
import { useInfiniteFeed } from '../model/use-infinite-feed';

interface FeedListProps {
  userId: string;
}

export const FeedList = ({ userId }: FeedListProps) => {
  const { reels, fetchMore, hasMore, isLoading } = useInfiniteFeed(userId);

  return (
    <div className="feed-list">
      {reels.map((reel) => (
        <div key={reel.id} className="feed-list__item">
          <ReelCard reel={reel} />
          <div className="feed-list__actions">
            <LikeButton reelId={reel.id} />
            <CommentButton reelId={reel.id} />
          </div>
        </div>
      ))}
      {hasMore && (
        <button onClick={fetchMore} disabled={isLoading}>
          Load More
        </button>
      )}
    </div>
  );
};
```

---

### 🟢 Layer 4: Features Layer (`src/features/`)

**Purpose:** User interactions and business operations.

**Responsibilities:**
- User actions (login, like, upload, comment)
- Feature-specific business logic
- Feature UI components
- Feature state management

**Rules:**
- ✅ Can import: entities, shared
- ❌ Cannot import: pages, widgets, app, other features
- ✅ Complete user interaction
- ✅ Self-contained feature slice

**Example:**

```typescript
// src/features/reel-interaction/like/ui/LikeButton.tsx
import { Button } from '@/shared/ui/button';
import { HeartIcon } from '@/shared/ui/icons';
import { useLike } from '../model/use-like';

interface LikeButtonProps {
  reelId: string;
}

export const LikeButton = ({ reelId }: LikeButtonProps) => {
  const { isLiked, likeCount, toggleLike, isLoading } = useLike(reelId);

  return (
    <Button
      onClick={toggleLike}
      disabled={isLoading}
      variant={isLiked ? 'primary' : 'ghost'}
      aria-label={isLiked ? 'Unlike' : 'Like'}
    >
      <HeartIcon filled={isLiked} />
      <span>{likeCount}</span>
    </Button>
  );
};

// src/features/reel-interaction/like/model/use-like.ts
import { useState } from 'react';
import { useInteractionStore } from '@/entities/interaction';
import { interactionApi } from '@/entities/interaction/api';

export const useLike = (reelId: string) => {
  const [isLoading, setIsLoading] = useState(false);
  const { isLiked, likeCount, addLike, removeLike } = useInteractionStore(reelId);

  const toggleLike = async () => {
    setIsLoading(true);
    try {
      if (isLiked) {
        await interactionApi.unlike(reelId);
        removeLike(reelId);
      } else {
        await interactionApi.like(reelId);
        addLike(reelId);
      }
    } catch (error) {
      console.error('Failed to toggle like:', error);
    } finally {
      setIsLoading(false);
    }
  };

  return { isLiked, likeCount, toggleLike, isLoading };
};
```

---

### 🔵 Layer 5: Entities Layer (`src/entities/`)

**Purpose:** Business entities and their representation.

**Responsibilities:**
- Domain models/types
- Entity state management
- Entity API methods
- Entity UI components (cards, avatars, etc.)
- Entity-specific utilities

**Rules:**
- ✅ Can import: shared only
- ❌ Cannot import: pages, widgets, features, app, other entities
- ✅ Represents business domain concepts
- ✅ Reusable across features

**Example:**

```typescript
// src/entities/user/model/types.ts
export interface User {
  id: string;
  username: string;
  email: string;
  avatar?: string;
  bio?: string;
  createdAt: string;
}

// src/entities/user/api/user-api.ts
import { apiClient } from '@/shared/api';
import type { User } from '../model/types';

export const userApi = {
  getProfile: (userId: string) => 
    apiClient.get<User>(`/users/${userId}`),
  
  updateProfile: (userId: string, data: Partial<User>) => 
    apiClient.put<User>(`/users/${userId}`, data),
};

// src/entities/user/ui/UserCard.tsx
import { Avatar } from '@/shared/ui/avatar';
import { Card } from '@/shared/ui/card';
import type { User } from '../model/types';

interface UserCardProps {
  user: User;
  onClick?: () => void;
}

export const UserCard = ({ user, onClick }: UserCardProps) => {
  return (
    <Card onClick={onClick} className="user-card">
      <Avatar src={user.avatar} alt={user.username} />
      <div className="user-card__info">
        <h3>{user.username}</h3>
        <p>{user.bio}</p>
      </div>
    </Card>
  );
};

// src/entities/user/index.ts (Public API)
export { UserCard, UserAvatar } from './ui';
export { userApi } from './api';
export type { User } from './model/types';
```

---

### 🟣 Layer 6: Shared Layer (`src/shared/`)

**Purpose:** Reusable utilities, UI components, and configurations.

**Responsibilities:**
- UI Kit (buttons, inputs, modals)
- Utility functions
- Common hooks
- API client configuration
- Constants and types

**Rules:**
- ❌ Cannot import from ANY other layer
- ✅ 100% reusable and generic
- ✅ No business logic
- ✅ Framework-agnostic when possible

**Example:**

```typescript
// src/shared/ui/button/Button.tsx
import { ReactNode, ButtonHTMLAttributes } from 'react';
import styles from './Button.module.css';

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'primary' | 'secondary' | 'ghost';
  size?: 'sm' | 'md' | 'lg';
  children: ReactNode;
}

export const Button = ({
  variant = 'primary',
  size = 'md',
  children,
  className = '',
  ...props
}: ButtonProps) => {
  return (
    <button
      className={`${styles.button} ${styles[variant]} ${styles[size]} ${className}`}
      {...props}
    >
      {children}
    </button>
  );
};

// src/shared/api/base/api-client.ts
import axios from 'axios';
import { tokenStorage } from '@/shared/lib/storage';

export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080',
  timeout: 10000,
});

apiClient.interceptors.request.use((config) => {
  const token = tokenStorage.get();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// src/shared/hooks/use-debounce.ts
import { useState, useEffect } from 'react';

export const useDebounce = <T>(value: T, delay: number = 500): T => {
  const [debouncedValue, setDebouncedValue] = useState<T>(value);

  useEffect(() => {
    const handler = setTimeout(() => {
      setDebouncedValue(value);
    }, delay);

    return () => clearTimeout(handler);
  }, [value, delay]);

  return debouncedValue;
};
```
│   │   │
## 📋 Table of Contents

- [Architecture Overview](#architecture-overview)
- [Project Structure](#project-structure)
- [Layer Responsibilities](#layer-responsibilities)
- [Setup Instructions](#setup-instructions)
- [Code Organization Patterns](#code-organization-patterns)
- [State Management](#state-management)
- [API Layer](#api-layer)
- [Testing Strategy](#testing-strategy)
- [Performance Optimization](#performance-optimization)
- [Security Best Practices](#security-best-practices)

---

## 🎯 Architecture Overview

### Clean Architecture Layers (Frontend)

```
┌─────────────────────────────────────────────────────────┐
│                    UI/Presentation Layer                 │
│              (React Components, Pages, Hooks)            │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│                  Application Layer                       │
│         (Business Logic, Use Cases, Services)            │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│                   Domain Layer                           │
│           (Entities, Models, Business Rules)             │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│               Infrastructure Layer                       │
│         (API Clients, Storage, External Services)        │
└─────────────────────────────────────────────────────────┘
```

### Key Principles

1. **Separation of Concerns** - Each layer has a single responsibility
2. **Dependency Inversion** - Inner layers don't know about outer layers
3. **Testability** - Easy to unit test each layer independently
4. **Scalability** - Easy to add new features without breaking existing code
5. **Maintainability** - Clear organization makes it easy to find and modify code

---

## 📁 Feature-Sliced Design (FSD) Project Structure

### Complete FSD Structure

```
social-media-frontend/
├── public/
│   ├── index.html
│   ├── favicon.ico
│   └── assets/
│       ├── images/
│       └── icons/
│
├── src/
│   ├── app/                               # 🔴 Layer 1: Application Layer
│   │   ├── providers/                     # Global providers
│   │   │   ├── with-router.tsx
│   │   │   ├── with-store.tsx
│   │   │   ├── with-auth.tsx
│   │   │   └── index.ts
│   │   │
│   │   ├── styles/                        # Global styles
│   │   │   ├── index.css
│   │   │   ├── reset.css
│   │   │   └── variables.css
│   │   │
│   │   ├── routes/                        # Routing configuration
│   │   │   ├── index.tsx
│   │   │   ├── protected-route.tsx
│   │   │   └── public-route.tsx
│   │   │
│   │   ├── store/                         # Global state store
│   │   │   ├── index.ts
│   │   │   └── root-reducer.ts
│   │   │
│   │   └── index.tsx                      # App entry point
│   │
│   ├── pages/                             # 🟠 Layer 2: Pages Layer
│   │   ├── auth/                          # Auth-related pages
│   │   │   ├── login/
│   │   │   │   ├── ui/
│   │   │   │   │   └── LoginPage.tsx
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── register/
│   │   │   │   ├── ui/
│   │   │   │   │   └── RegisterPage.tsx
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   └── index.ts
│   │   │
│   │   ├── feed/                          # Feed page
│   │   │   ├── ui/
│   │   │   │   └── FeedPage.tsx
│   │   │   ├── model/
│   │   │   │   └── use-feed-page.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── profile/                       # Profile pages
│   │   │   ├── ui/
│   │   │   │   ├── ProfilePage.tsx
│   │   │   │   └── EditProfilePage.tsx
│   │   │   └── index.ts
│   │   │
│   │   ├── upload/                        # Upload page
│   │   │   ├── ui/
│   │   │   │   └── UploadPage.tsx
│   │   │   ├── model/
│   │   │   │   └── use-upload-page.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── explore/
│   │   │   ├── ui/
│   │   │   │   └── ExplorePage.tsx
│   │   │   └── index.ts
│   │   │
│   │   └── index.ts
│   │
│   ├── widgets/                           # 🟡 Layer 3: Widgets Layer
│   │   ├── header/                        # App header widget
│   │   │   ├── ui/
│   │   │   │   ├── Header.tsx
│   │   │   │   └── Header.module.css
│   │   │   ├── model/
│   │   │   │   └── use-header.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── sidebar/                       # Navigation sidebar
│   │   │   ├── ui/
│   │   │   │   ├── Sidebar.tsx
│   │   │   │   └── Sidebar.module.css
│   │   │   └── index.ts
│   │   │
│   │   ├── feed-list/                     # Feed widget (infinite scroll)
│   │   │   ├── ui/
│   │   │   │   ├── FeedList.tsx
│   │   │   │   ├── FeedItem.tsx
│   │   │   │   └── FeedList.module.css
│   │   │   ├── model/
│   │   │   │   ├── use-infinite-feed.ts
│   │   │   │   └── feed-store.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── reel-player/                   # Video player widget
│   │   │   ├── ui/
│   │   │   │   ├── ReelPlayer.tsx
│   │   │   │   └── ReelPlayer.module.css
│   │   │   ├── model/
│   │   │   │   └── use-video-player.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── profile-header/                # Profile info widget
│   │   │   ├── ui/
│   │   │   │   ├── ProfileHeader.tsx
│   │   │   │   └── ProfileHeader.module.css
│   │   │   └── index.ts
│   │   │
│   │   └── index.ts
│   │
│   ├── features/                          # 🟢 Layer 4: Features Layer
│   │   ├── auth/                          # Authentication feature slice
│   │   │   ├── login/
│   │   │   │   ├── ui/
│   │   │   │   │   ├── LoginForm.tsx
│   │   │   │   │   └── LoginForm.module.css
│   │   │   │   ├── model/
│   │   │   │   │   ├── use-login.ts
│   │   │   │   │   └── login-schema.ts
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── register/
│   │   │   │   ├── ui/
│   │   │   │   │   ├── RegisterForm.tsx
│   │   │   │   │   └── RegisterForm.module.css
│   │   │   │   ├── model/
│   │   │   │   │   ├── use-register.ts
│   │   │   │   │   └── register-schema.ts
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── logout/
│   │   │   │   ├── ui/
│   │   │   │   │   └── LogoutButton.tsx
│   │   │   │   ├── model/
│   │   │   │   │   └── use-logout.ts
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   └── index.ts
│   │   │
│   │   ├── reel-interaction/              # Like, comment, share features
│   │   │   ├── like/
│   │   │   │   ├── ui/
│   │   │   │   │   └── LikeButton.tsx
│   │   │   │   ├── model/
│   │   │   │   │   └── use-like.ts
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── comment/
│   │   │   │   ├── ui/
│   │   │   │   │   ├── CommentButton.tsx
│   │   │   │   │   └── CommentModal.tsx
│   │   │   │   ├── model/
│   │   │   │   │   └── use-comments.ts
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── share/
│   │   │   │   ├── ui/
│   │   │   │   │   └── ShareButton.tsx
│   │   │   │   ├── model/
│   │   │   │   │   └── use-share.ts
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   └── index.ts
│   │   │
│   │   ├── video-upload/                  # Upload video feature
│   │   │   ├── ui/
│   │   │   │   ├── VideoUploadForm.tsx
│   │   │   │   ├── UploadProgress.tsx
│   │   │   │   └── VideoUpload.module.css
│   │   │   ├── model/
│   │   │   │   ├── use-video-upload.ts
│   │   │   │   └── upload-schema.ts
│   │   │   ├── lib/
│   │   │   │   └── validate-video.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── profile-edit/                  # Edit profile feature
│   │   │   ├── ui/
│   │   │   │   └── ProfileEditForm.tsx
│   │   │   ├── model/
│   │   │   │   ├── use-profile-edit.ts
│   │   │   │   └── profile-schema.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── search/                        # Search feature
│   │   │   ├── ui/
│   │   │   │   ├── SearchBar.tsx
│   │   │   │   └── SearchResults.tsx
│   │   │   ├── model/
│   │   │   │   └── use-search.ts
│   │   │   └── index.ts
│   │   │
│   │   └── index.ts
│   │
│   ├── entities/                          # 🔵 Layer 5: Entities Layer
│   │   ├── user/                          # User entity slice
│   │   │   ├── model/
│   │   │   │   ├── types.ts               # User types
│   │   │   │   ├── user-store.ts          # User state
│   │   │   │   └── user-selectors.ts      # User selectors
│   │   │   ├── api/
│   │   │   │   ├── user-api.ts            # User API methods
│   │   │   │   └── index.ts
│   │   │   ├── ui/
│   │   │   │   ├── UserCard.tsx
│   │   │   │   ├── UserAvatar.tsx
│   │   │   │   └── UserBadge.tsx
│   │   │   ├── lib/
│   │   │   │   └── user-helpers.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── reel/                          # Reel entity slice
│   │   │   ├── model/
│   │   │   │   ├── types.ts               # Reel types
│   │   │   │   ├── reel-store.ts          # Reel state
│   │   │   │   └── reel-selectors.ts
│   │   │   ├── api/
│   │   │   │   ├── reel-api.ts            # Reel API methods
│   │   │   │   └── index.ts
│   │   │   ├── ui/
│   │   │   │   ├── ReelCard.tsx
│   │   │   │   ├── ReelThumbnail.tsx
│   │   │   │   └── ReelMetadata.tsx
│   │   │   ├── lib/
│   │   │   │   └── reel-helpers.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── comment/                       # Comment entity slice
│   │   │   ├── model/
│   │   │   │   ├── types.ts
│   │   │   │   └── comment-store.ts
│   │   │   ├── api/
│   │   │   │   └── comment-api.ts
│   │   │   ├── ui/
│   │   │   │   ├── CommentItem.tsx
│   │   │   │   └── CommentList.tsx
│   │   │   └── index.ts
│   │   │
│   │   ├── interaction/                   # Interaction entity (likes, views)
│   │   │   ├── model/
│   │   │   │   ├── types.ts
│   │   │   │   └── interaction-store.ts
│   │   │   ├── api/
│   │   │   │   └── interaction-api.ts
│   │   │   └── index.ts
│   │   │
│   │   └── index.ts
│   │
│   ├── shared/                            # 🟣 Layer 6: Shared Layer
│   │   ├── ui/                            # UI Kit - reusable components
│   │   │   ├── button/
│   │   │   │   ├── Button.tsx
│   │   │   │   ├── Button.module.css
│   │   │   │   ├── Button.stories.tsx
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── input/
│   │   │   │   ├── Input.tsx
│   │   │   │   ├── Input.module.css
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── modal/
│   │   │   │   ├── Modal.tsx
│   │   │   │   ├── Modal.module.css
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── spinner/
│   │   │   │   ├── Spinner.tsx
│   │   │   │   ├── Spinner.module.css
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── card/
│   │   │   ├── avatar/
│   │   │   ├── dropdown/
│   │   │   ├── toast/
│   │   │   └── index.ts
│   │   │
│   │   ├── api/                           # API configuration
│   │   │   ├── base/
│   │   │   │   ├── api-client.ts
│   │   │   │   ├── interceptors.ts
│   │   │   │   └── endpoints.ts
│   │   │   ├── types/
│   │   │   │   ├── request.ts
│   │   │   │   └── response.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── lib/                           # Utility functions
│   │   │   ├── date/
│   │   │   │   ├── format-date.ts
│   │   │   │   └── index.ts
│   │   │   ├── string/
│   │   │
│   │   ├── repositories/                  # Repository interfaces (contracts)
│   │   │   ├── IAuthRepository.ts
│   │   │   ├── IUserRepository.ts
│   │   │   ├── IMediaRepository.ts
│   │   │   ├── IFeedRepository.ts
│   │   │   └── index.ts
│   │   │
│   │   └── errors/                        # Domain-specific errors
│   │       ├── DomainError.ts
│   │       ├── ValidationError.ts
│   │       ├── AuthenticationError.ts
│   │       └── index.ts
│   │
│   ├── application/                       # Application Layer (Use Cases)
│   │   ├── use-cases/
│   │   │   ├── auth/
│   │   │   │   ├── LoginUseCase.ts
│   │   │   │   ├── RegisterUseCase.ts
│   │   │   │   ├── LogoutUseCase.ts
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── user/
│   │   │   │   ├── GetUserProfileUseCase.ts
│   │   │   │   ├── UpdateUserPreferencesUseCase.ts
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── media/
│   │   │   │   ├── UploadVideoUseCase.ts
│   │   │   │   ├── GetVideoUseCase.ts
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── feed/
│   │   │   │   ├── GetPersonalizedFeedUseCase.ts
│   │   │   │   ├── PostInteractionUseCase.ts
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   └── index.ts
│   │   │
│   │   ├── services/                      # Application services
│   │   │   ├── AuthService.ts
│   │   │   ├── UserService.ts
│   │   │   ├── MediaService.ts
│   │   │   ├── FeedService.ts
│   │   │   ├── NotificationService.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── dto/                           # Data Transfer Objects
│   │   │   ├── auth/
│   │   │   │   ├── LoginDTO.ts
│   │   │   │   ├── RegisterDTO.ts
│   │   │   │   └── index.ts
│   │   │   ├── user/
│   │   │   │   ├── UserDTO.ts
│   │   │   │   ├── ProfileDTO.ts
│   │   │   │   └── index.ts
│   │   │   └── index.ts
│   │   │
│   │   └── mappers/                       # DTO ↔ Entity mappers
│   │       ├── UserMapper.ts
│   │       ├── ReelMapper.ts
│   │       └── index.ts
│   │
│   ├── infrastructure/                    # Infrastructure Layer
│   │   ├── api/
│   │   │   ├── client/                    # HTTP clients
│   │   │   │   ├── axios.config.ts
│   │   │   │   ├── interceptors.ts
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── endpoints/                 # API endpoint definitions
│   │   │   │   ├── auth.endpoints.ts
│   │   │   │   ├── user.endpoints.ts
│   │   │   │   ├── media.endpoints.ts
│   │   │   │   ├── feed.endpoints.ts
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   └── repositories/              # Repository implementations
│   │   │       ├── AuthRepository.ts
│   │   │       ├── UserRepository.ts
│   │   │       ├── MediaRepository.ts
│   │   │       ├── FeedRepository.ts
│   │   │       └── index.ts
│   │   │
│   │   ├── storage/                       # Local storage, session storage
│   │   │   ├── LocalStorageService.ts
│   │   │   ├── SessionStorageService.ts
│   │   │   ├── TokenStorage.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── cache/                         # Caching strategies
│   │   │   ├── CacheService.ts
│   │   │   ├── QueryCache.ts
│   │   │   └── index.ts
│   │   │
│   │   └── external/                      # External services
│   │       ├── analytics/
│   │       │   └── GoogleAnalytics.ts
│   │       ├── monitoring/
│   │       │   └── Sentry.ts
│   │       └── index.ts
│   │
│   ├── presentation/                      # Presentation Layer (UI)
│   │   ├── pages/                         # Page components (routes)
│   │   │   ├── auth/
│   │   │   │   ├── LoginPage.tsx
│   │   │   │   ├── RegisterPage.tsx
│   │   │   │   ├── ForgotPasswordPage.tsx
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── feed/
│   │   │   │   ├── FeedPage.tsx
│   │   │   │   ├── ExplorePage.tsx
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── profile/
│   │   │   │   ├── ProfilePage.tsx
│   │   │   │   ├── EditProfilePage.tsx
│   │   │   │   ├── SettingsPage.tsx
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── upload/
│   │   │   │   ├── UploadPage.tsx
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   └── index.ts
│   │   │
│   │   ├── components/                    # Reusable components
│   │   │   ├── common/                    # Common UI components
│   │   │   │   ├── Button/
│   │   │   │   │   ├── Button.tsx
│   │   │   │   │   ├── Button.styles.ts
│   │   │   │   │   ├── Button.test.tsx
│   │   │   │   │   └── index.ts
│   │   │   │   │
│   │   │   │   ├── Input/
│   │   │   │   ├── Modal/
│   │   │   │   ├── Spinner/
│   │   │   │   ├── Avatar/
│   │   │   │   ├── Card/
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── layout/                    # Layout components
│   │   │   │   ├── Header/
│   │   │   │   │   ├── Header.tsx
│   │   │   │   │   ├── Header.styles.ts
│   │   │   │   │   └── index.ts
│   │   │   │   │
│   │   │   │   ├── Sidebar/
│   │   │   │   ├── Footer/
│   │   │   │   ├── Navigation/
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── features/                  # Feature-specific components
│   │   │   │   ├── auth/
│   │   │   │   │   ├── LoginForm/
│   │   │   │   │   ├── RegisterForm/
│   │   │   │   │   └── index.ts
│   │   │   │   │
│   │   │   │   ├── feed/
│   │   │   │   │   ├── ReelPlayer/
│   │   │   │   │   ├── ReelCard/
│   │   │   │   │   ├── FeedList/
│   │   │   │   │   ├── InteractionBar/
│   │   │   │   │   └── index.ts
│   │   │   │   │
│   │   │   │   ├── upload/
│   │   │   │   │   ├── VideoUploader/
│   │   │   │   │   ├── UploadProgress/
│   │   │   │   │   ├── ThumbnailPreview/
│   │   │   │   │   └── index.ts
│   │   │   │   │
│   │   │   │   ├── profile/
│   │   │   │   │   ├── ProfileHeader/
│   │   │   │   │   ├── ProfileStats/
│   │   │   │   │   ├── ProfileTabs/
│   │   │   │   │   └── index.ts
│   │   │   │   │
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   └── index.ts
│   │   │
│   │   ├── hooks/                         # Custom React hooks
│   │   │   ├── common/
│   │   │   │   ├── useDebounce.ts
│   │   │   │   ├── useLocalStorage.ts
│   │   │   │   ├── useMediaQuery.ts
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── auth/
│   │   │   │   ├── useAuth.ts
│   │   │   │   ├── useLogin.ts
│   │   │   │   ├── useRegister.ts
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── feed/
│   │   │   │   ├── useFeed.ts
│   │   │   │   ├── useInfiniteFeed.ts
│   │   │   │   ├── useReelInteraction.ts
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   └── index.ts
│   │   │
│   │   ├── styles/                        # Global styles
│   │   │   ├── theme/
│   │   │   │   ├── colors.ts
│   │   │   │   ├── typography.ts
│   │   │   │   ├── spacing.ts
│   │   │   │   ├── breakpoints.ts
│   │   │   │   └── index.ts
│   │   │   │
│   │   │   ├── global.css
│   │   │   ├── variables.css
│   │   │   └── index.ts
│   │   │
│   │   └── routes/                        # Route definitions
│   │       ├── AppRoutes.tsx
│   │       ├── PrivateRoute.tsx
│   │       ├── PublicRoute.tsx
│   │       └── index.ts
│   │
│   ├── shared/                            # Shared utilities across layers
│   │   ├── constants/
│   │   │   ├── api.constants.ts
│   │   │   ├── app.constants.ts
│   │   │   ├── routes.constants.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── utils/
│   │   │   ├── date.utils.ts
│   │   │   ├── string.utils.ts
│   │   │   ├── validation.utils.ts
│   │   │   ├── format.utils.ts
│   │   │   └── index.ts
│   │   │
│   │   ├── helpers/
│   │   │   ├── error.helper.ts
│   │   │   ├── storage.helper.ts
│   │   │   └── index.ts
│   │   │
│   │   └── types/
│   │       ├── api.types.ts
│   │       ├── common.types.ts
│   │       └── index.ts
│   │
│   ├── config/                            # Application configuration
│   │   ├── environment.ts
│   │   ├── api.config.ts
│   │   ├── app.config.ts
│   │   └── index.ts
│   │
│   └── store/                             # State management (Redux/Zustand)
│       ├── slices/
│       │   ├── auth.slice.ts
│       │   ├── user.slice.ts
│       │   ├── feed.slice.ts
│       │   └── index.ts
│       │
│       ├── hooks.ts
│       ├── store.ts
│       └── index.ts
│
├── tests/                                 # Test files
│   ├── unit/
│   │   ├── core/
│   │   ├── application/
│   │   └── presentation/
│   │
│   ├── integration/
│   │   └── api/
│   │
│   ├── e2e/
│   │   └── flows/
│   │
│   └── setup/
│       ├── test-utils.tsx
│       └── mocks/
│
├── .env                                   # Environment variables
├── .env.development
├── .env.production
├── .eslintrc.js                          # ESLint configuration
├── .prettierrc                           # Prettier configuration
├── tsconfig.json                         # TypeScript configuration
├── package.json
└── README.md
```

---

## 🔷 Layer Responsibilities

### 1. Core/Domain Layer (`src/core/`)

**Purpose:** Contains the business logic and rules. Independent of any framework or external library.

**Responsibilities:**
- Define domain entities (User, Reel, Comment, etc.)
- Define value objects (Email, UserId, etc.)
- Define domain enums and constants
- Define repository interfaces (contracts)
- Define domain-specific errors

**Rules:**
- ❌ NO external dependencies (React, Axios, etc.)
- ❌ NO UI logic
- ❌ NO API calls
- ✅ Pure TypeScript/JavaScript
- ✅ Immutable data structures
- ✅ Business validation logic

**Example:**

```typescript
// src/core/domain/entities/User.ts
export interface User {
  id: string;
  username: string;
  email: string;
  firstName?: string;
  lastName?: string;
  avatar?: string;
  createdAt: Date;
  updatedAt: Date;
}

export class UserEntity implements User {
  constructor(
    public readonly id: string,
    public readonly username: string,
    public readonly email: string,
    public readonly firstName?: string,
    public readonly lastName?: string,
    public readonly avatar?: string,
    public readonly createdAt: Date = new Date(),
    public readonly updatedAt: Date = new Date()
  ) {}

  get displayName(): string {
    return this.firstName && this.lastName
      ? `${this.firstName} ${this.lastName}`
      : this.username;
  }

  isComplete(): boolean {
    return !!(this.firstName && this.lastName && this.avatar);
  }
}
```

---

### 2. Application Layer (`src/application/`)

**Purpose:** Orchestrates the flow of data. Contains use cases and application services.

**Responsibilities:**
- Define use cases (business workflows)
- Coordinate between repositories and domain entities
- Handle DTOs and mapping
- Implement application-specific business logic

**Rules:**
- ✅ Can depend on Core/Domain layer
- ❌ NO direct UI dependencies
- ❌ NO direct API implementation
- ✅ Uses repository interfaces
- ✅ Returns domain entities or DTOs

**Example:**

```typescript
// src/application/use-cases/auth/LoginUseCase.ts
import { IAuthRepository } from '../../../core/repositories/IAuthRepository';
import { User } from '../../../core/domain/entities/User';
import { LoginDTO } from '../../dto/auth/LoginDTO';
import { AuthenticationError } from '../../../core/errors';

export class LoginUseCase {
  constructor(private authRepository: IAuthRepository) {}

  async execute(credentials: LoginDTO): Promise<{ user: User; token: string }> {
    // Validate credentials
    if (!credentials.username || !credentials.password) {
      throw new ValidationError('Username and password are required');
    }

    // Call repository
    const result = await this.authRepository.login(
      credentials.username,
      credentials.password
    );

    if (!result) {
      throw new AuthenticationError('Invalid credentials');
    }

    return result;
  }
}
```

---

### 3. Infrastructure Layer (`src/infrastructure/`)

**Purpose:** Implements external concerns like APIs, storage, and third-party integrations.

**Responsibilities:**
- Implement repository interfaces
- Configure HTTP clients
- Manage local storage
- Integrate with external services
- Handle caching

**Rules:**
- ✅ Implements core repository interfaces
- ✅ Contains API calls
- ✅ Manages external dependencies
- ❌ NO UI logic
- ❌ NO business logic

**Example:**

```typescript
// src/infrastructure/api/repositories/AuthRepository.ts
import { IAuthRepository } from '../../../core/repositories/IAuthRepository';
import { User } from '../../../core/domain/entities/User';
import { apiClient } from '../client/axios.config';
import { UserMapper } from '../../../application/mappers/UserMapper';

export class AuthRepository implements IAuthRepository {
  async login(username: string, password: string): Promise<{ user: User; token: string }> {
    const response = await apiClient.post('/auth/login', {
      username,
      password,
    });

    const token = response.data.token;
    const user = UserMapper.toDomain(response.data.user);

    return { user, token };
  }

  async register(userData: any): Promise<User> {
    const response = await apiClient.post('/auth/register', userData);
    return UserMapper.toDomain(response.data);
  }

  async logout(): Promise<void> {
    // Implementation
  }
}
```

---

### 4. Presentation Layer (`src/presentation/`)

**Purpose:** Everything related to UI and user interaction.

**Responsibilities:**
- React components
- Pages/Routes
- Custom hooks
- Styling
- User interactions

**Rules:**
- ✅ Uses application services and use cases
- ✅ Manages UI state
- ✅ Handles user events
- ❌ NO direct API calls
- ❌ NO business logic (delegate to application layer)

**Example:**

```typescript
// src/presentation/pages/auth/LoginPage.tsx
import React from 'react';
import { useLogin } from '../../hooks/auth/useLogin';
import { LoginForm } from '../../components/features/auth/LoginForm';

export const LoginPage: React.FC = () => {
  const { login, isLoading, error } = useLogin();

  const handleLogin = async (credentials: { username: string; password: string }) => {
    await login(credentials);
  };

  return (
    <div className="login-page">
      <h1>Login</h1>
      <LoginForm onSubmit={handleLogin} isLoading={isLoading} error={error} />
    </div>
  );
};
```

---

## 🚀 Setup Instructions

### Step 1: Create Project with TypeScript

```bash
# Using Vite (Recommended)
npm create vite@latest social-media-frontend -- --template react-ts
cd social-media-frontend

# OR using Create React App
npx create-react-app social-media-frontend --template typescript
cd social-media-frontend
```

### Step 2: Install Core Dependencies

```bash
# Core
npm install react-router-dom
npm install axios

# State Management
npm install zustand
# OR
npm install @reduxjs/toolkit react-redux

# Form Handling
npm install react-hook-form
npm install zod  # For validation

# UI Library (Choose one)
npm install @mui/material @emotion/react @emotion/styled
# OR
npm install antd
# OR
npm install @chakra-ui/react @emotion/react @emotion/styled

# Utilities
npm install date-fns  # Date utilities
npm install lodash    # Utility functions
npm install clsx      # Conditional classnames
```

### Step 3: Install Dev Dependencies

```bash
# TypeScript types
npm install -D @types/node
npm install -D @types/lodash

# Linting & Formatting
npm install -D eslint @typescript-eslint/eslint-plugin @typescript-eslint/parser
npm install -D prettier eslint-config-prettier eslint-plugin-prettier

# Testing
npm install -D vitest @testing-library/react @testing-library/jest-dom
npm install -D @testing-library/user-event
npm install -D msw  # Mock Service Worker for API mocking

# Build tools
npm install -D cross-env
```

### Step 4: Create Folder Structure

```bash
# Windows (PowerShell)
New-Item -ItemType Directory -Path src/core/domain/entities -Force
New-Item -ItemType Directory -Path src/core/domain/value-objects -Force
New-Item -ItemType Directory -Path src/core/domain/enums -Force
New-Item -ItemType Directory -Path src/core/repositories -Force
New-Item -ItemType Directory -Path src/core/errors -Force

New-Item -ItemType Directory -Path src/application/use-cases/auth -Force
New-Item -ItemType Directory -Path src/application/use-cases/user -Force
New-Item -ItemType Directory -Path src/application/use-cases/media -Force
New-Item -ItemType Directory -Path src/application/use-cases/feed -Force
New-Item -ItemType Directory -Path src/application/services -Force
New-Item -ItemType Directory -Path src/application/dto -Force
New-Item -ItemType Directory -Path src/application/mappers -Force

New-Item -ItemType Directory -Path src/infrastructure/api/client -Force
New-Item -ItemType Directory -Path src/infrastructure/api/endpoints -Force
New-Item -ItemType Directory -Path src/infrastructure/api/repositories -Force
New-Item -ItemType Directory -Path src/infrastructure/storage -Force
New-Item -ItemType Directory -Path src/infrastructure/cache -Force

New-Item -ItemType Directory -Path src/presentation/pages/auth -Force
New-Item -ItemType Directory -Path src/presentation/pages/feed -Force
New-Item -ItemType Directory -Path src/presentation/pages/profile -Force
New-Item -ItemType Directory -Path src/presentation/components/common -Force
New-Item -ItemType Directory -Path src/presentation/components/layout -Force
New-Item -ItemType Directory -Path src/presentation/components/features -Force
New-Item -ItemType Directory -Path src/presentation/hooks -Force
New-Item -ItemType Directory -Path src/presentation/styles -Force
New-Item -ItemType Directory -Path src/presentation/routes -Force

New-Item -ItemType Directory -Path src/shared/constants -Force
New-Item -ItemType Directory -Path src/shared/utils -Force
New-Item -ItemType Directory -Path src/shared/types -Force

New-Item -ItemType Directory -Path src/config -Force
New-Item -ItemType Directory -Path src/store/slices -Force
```

### Step 5: Configure TypeScript

Create `tsconfig.json`:

```json
{
  "compilerOptions": {
    "target": "ES2020",
    "useDefineForClassFields": true,
    "lib": ["ES2020", "DOM", "DOM.Iterable"],
    "module": "ESNext",
    "skipLibCheck": true,

    /* Bundler mode */
    "moduleResolution": "bundler",
    "allowImportingTsExtensions": true,
    "resolveJsonModule": true,
    "isolatedModules": true,
    "noEmit": true,
    "jsx": "react-jsx",

    /* Linting */
    "strict": true,
    "noUnusedLocals": true,
    "noUnusedParameters": true,
    "noFallthroughCasesInSwitch": true,

    /* Path aliases */
    "baseUrl": ".",
    "paths": {
      "@core/*": ["src/core/*"],
      "@application/*": ["src/application/*"],
      "@infrastructure/*": ["src/infrastructure/*"],
      "@presentation/*": ["src/presentation/*"],
      "@shared/*": ["src/shared/*"],
      "@config/*": ["src/config/*"],
      "@store/*": ["src/store/*"]
    }
  },
  "include": ["src"],
  "references": [{ "path": "./tsconfig.node.json" }]
}
```

### Step 6: Configure Path Aliases (Vite)

Update `vite.config.ts`:

```typescript
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import path from 'path';

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      '@core': path.resolve(__dirname, './src/core'),
      '@application': path.resolve(__dirname, './src/application'),
      '@infrastructure': path.resolve(__dirname, './src/infrastructure'),
      '@presentation': path.resolve(__dirname, './src/presentation'),
      '@shared': path.resolve(__dirname, './src/shared'),
      '@config': path.resolve(__dirname, './src/config'),
      '@store': path.resolve(__dirname, './src/store'),
    },
  },
});
```

---

## 💼 Complete Implementation Examples

Now I'll create the actual implementation files...


