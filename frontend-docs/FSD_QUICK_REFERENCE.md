# Feature-Sliced Design (FSD) Quick Reference

## 🎯 What is Feature-Sliced Design?

Feature-Sliced Design is a modern architectural methodology for frontend applications, inspired by Domain-Driven Design (DDD). It provides a standardized way to organize code into **layers** and **slices**.

### Core Concepts

- **Layers**: Horizontal levels of abstraction (app → pages → widgets → features → entities → shared)
- **Slices**: Vertical business domains (auth, user, feed, media, etc.)
- **Segments**: Standard folders within slices (ui, model, api, lib, config)

---

## 📚 The 6 Layers (Top to Bottom)

```
┌──────────────────────────────────────┐
│  🔴 app       - App initialization   │ ← Highest abstraction
├──────────────────────────────────────┤
│  🟠 pages     - Full-page screens    │
├──────────────────────────────────────┤
│  🟡 widgets   - Complex UI blocks    │
├──────────────────────────────────────┤
│  🟢 features  - User interactions    │
├──────────────────────────────────────┤
│  🔵 entities  - Business entities    │
├──────────────────────────────────────┤
│  🟣 shared    - Reusable utilities   │ ← Lowest abstraction
└──────────────────────────────────────┘
```

---

## 🔴 Layer 1: App

**Purpose**: Application initialization and global setup

**Contains**:
- Router configuration
- Global providers (auth, theme, store)
- App entry point
- Global styles

**Can import from**: All layers ✅

**Example**:
```typescript
// src/app/index.tsx
import { RouterProvider } from 'react-router-dom';
import { router } from './routes';

export const App = () => <RouterProvider router={router} />;
```

---

## 🟠 Layer 2: Pages

**Purpose**: Full-page components representing routes

**Contains**:
- Page components
- Page-level state
- SEO/meta data

**Can import from**: widgets, features, entities, shared ✅

**Cannot import**: other pages, app ❌

**Example**:
```typescript
// src/pages/feed/ui/FeedPage.tsx
import { FeedList } from '@widgets/feed-list';

export const FeedPage = () => (
  <div>
    <h1>Your Feed</h1>
    <FeedList userId="123" />
  </div>
);
```

---

## 🟡 Layer 3: Widgets

**Purpose**: Complex composite UI blocks

**Contains**:
- Composite components (header, sidebar, feed)
- Widget-level state
- Combines multiple features

**Can import from**: features, entities, shared ✅

**Cannot import**: pages, app, other widgets ❌

**Example**:
```typescript
// src/widgets/feed-list/ui/FeedList.tsx
import { ReelCard } from '@entities/reel';
import { LikeButton } from '@features/reel-interaction/like';

export const FeedList = ({ userId }: Props) => {
  const { reels } = useInfiniteFeed(userId);
  return (
    <div>
      {reels.map(reel => (
        <div key={reel.id}>
          <ReelCard reel={reel} />
          <LikeButton reelId={reel.id} />
        </div>
      ))}
    </div>
  );
};
```

---

## 🟢 Layer 4: Features

**Purpose**: User interactions and business operations

**Contains**:
- Feature UI (forms, buttons, modals)
- Feature logic (hooks, state)
- User actions (login, like, upload)

**Can import from**: entities, shared ✅

**Cannot import**: pages, widgets, app, other features ❌

**Example**:
```typescript
// src/features/auth/login/ui/LoginForm.tsx
import { Button } from '@shared/ui/button';
import { useLogin } from '../model/use-login';

export const LoginForm = () => {
  const { login, isLoading } = useLogin();
  // ... form implementation
};
```

**Structure**:
```
features/
  auth/
    login/
      ui/         - LoginForm.tsx
      model/      - use-login.ts, login-schema.ts
      index.ts    - Public API
```

---

## 🔵 Layer 5: Entities

**Purpose**: Business entities and domain models

**Contains**:
- Entity types/interfaces
- Entity API methods
- Entity state management
- Entity UI components (cards, avatars)

**Can import from**: shared only ✅

**Cannot import**: pages, widgets, features, app, other entities ❌

**Example**:
```typescript
// src/entities/user/model/types.ts
export interface User {
  id: string;
  username: string;
  email: string;
}

// src/entities/user/api/user-api.ts
export const userApi = {
  getProfile: (userId: string) => apiClient.get(`/users/${userId}`),
  updateProfile: (userId: string, data: Partial<User>) => 
    apiClient.put(`/users/${userId}`, data),
};

// src/entities/user/ui/UserCard.tsx
export const UserCard = ({ user }: { user: User }) => (
  <div>{user.username}</div>
);
```

**Structure**:
```
entities/
  user/
    model/      - types.ts, user-store.ts
    api/        - user-api.ts
    ui/         - UserCard.tsx, UserAvatar.tsx
    lib/        - user-helpers.ts
    index.ts    - Public API
```

---

## 🟣 Layer 6: Shared

**Purpose**: Reusable code with no business logic

**Contains**:
- UI Kit (buttons, inputs, modals)
- Utility functions
- Common hooks
- API client configuration
- Constants

**Can import from**: Nothing (self-contained) ⛔

**Example**:
```typescript
// src/shared/ui/button/Button.tsx
export const Button = ({ children, variant, ...props }: Props) => (
  <button className={`btn btn--${variant}`} {...props}>
    {children}
  </button>
);

// src/shared/api/base/api-client.ts
export const apiClient = axios.create({
  baseURL: 'http://localhost:8080',
});

// src/shared/hooks/use-debounce.ts
export const useDebounce = <T>(value: T, delay: number) => {
  // ... implementation
};
```

---

## 📦 Segment Types (Folders within Slices)

Each slice can have these standard segments:

- **`ui/`** - React components
- **`model/`** - Business logic, hooks, state
- **`api/`** - API methods
- **`lib/`** - Helper functions
- **`config/`** - Configuration
- **`index.ts`** - Public API (barrel export)

**Example**:
```
features/video-upload/
  ui/
    VideoUploadForm.tsx
    UploadProgress.tsx
  model/
    use-video-upload.ts
    upload-schema.ts
  lib/
    validate-video.ts
  index.ts  ← exports { VideoUploadForm, useVideoUpload }
```

---

## 🎯 Import Rules (The Golden Rule)

**Vertical imports only** - Higher layers can import from lower layers:

```
✅ ALLOWED
app       → pages, widgets, features, entities, shared
pages     → widgets, features, entities, shared
widgets   → features, entities, shared
features  → entities, shared
entities  → shared
shared    → nothing

❌ FORBIDDEN
- Same-level imports (features ↔ features)
- Upward imports (entities → features)
- Direct imports from internal folders (use index.ts)
```

---

## 📝 Public API Pattern

Each slice exports a public API through `index.ts`:

```typescript
// ❌ BAD - Direct import
import { LoginForm } from '@features/auth/login/ui/LoginForm';

// ✅ GOOD - Public API
import { LoginForm } from '@features/auth/login';

// The index.ts should export:
// src/features/auth/login/index.ts
export { LoginForm } from './ui/LoginForm';
export { useLogin } from './model/use-login';
```

---

## 🗂️ Complete Project Structure

```
src/
├── app/                    # 🔴 App initialization
│   ├── providers/
│   ├── routes/
│   ├── styles/
│   └── index.tsx
│
├── pages/                  # 🟠 Page components
│   ├── feed/
│   │   ├── ui/
│   │   │   └── FeedPage.tsx
│   │   └── index.ts
│   └── profile/
│
├── widgets/                # 🟡 Composite blocks
│   ├── feed-list/
│   │   ├── ui/
│   │   ├── model/
│   │   └── index.ts
│   └── header/
│
├── features/               # 🟢 User interactions
│   ├── auth/
│   │   ├── login/
│   │   │   ├── ui/
│   │   │   ├── model/
│   │   │   └── index.ts
│   │   └── register/
│   └── video-upload/
│
├── entities/               # 🔵 Business entities
│   ├── user/
│   │   ├── model/
│   │   ├── api/
│   │   ├── ui/
│   │   └── index.ts
│   ├── reel/
│   └── comment/
│
└── shared/                 # 🟣 Reusable code
    ├── ui/               # UI Kit
    │   ├── button/
    │   ├── input/
    │   └── modal/
    ├── api/              # API client
    ├── lib/              # Utils
    ├── hooks/            # Common hooks
    └── config/           # Constants
```

---

## 🔄 Mapping Backend Services to FSD

| Backend Service | FSD Layer(s) | Location |
|----------------|--------------|----------|
| auth-service | Entity + Feature | `entities/user` + `features/auth` |
| user-service | Entity | `entities/user` |
| media-service | Entity + Feature | `entities/reel` + `features/video-upload` |
| feed-service | Widget | `widgets/feed-list` |
| api-gateway | Shared | `shared/api/base/api-client.ts` |

---

## 🛠️ Creating New Features (Step-by-Step)

### Example: Adding Comments Feature

**Step 1: Create Entity** (🔵)
```bash
mkdir -p src/entities/comment/{model,api,ui}
```

```typescript
// src/entities/comment/model/types.ts
export interface Comment {
  id: string;
  reelId: string;
  userId: string;
  text: string;
  createdAt: string;
}

// src/entities/comment/api/comment-api.ts
export const commentApi = {
  getComments: (reelId: string) => 
    apiClient.get(`/comments/${reelId}`),
  postComment: (reelId: string, text: string) => 
    apiClient.post(`/comments`, { reelId, text }),
};
```

**Step 2: Create Feature** (🟢)
```bash
mkdir -p src/features/reel-interaction/comment/{ui,model}
```

```typescript
// src/features/reel-interaction/comment/ui/CommentButton.tsx
import { commentApi } from '@entities/comment';

export const CommentButton = ({ reelId }: Props) => {
  const handleComment = async () => {
    await commentApi.postComment(reelId, 'Great!');
  };
  return <button onClick={handleComment}>Comment</button>;
};
```

**Step 3: Use in Widget** (🟡)
```typescript
// src/widgets/feed-list/ui/FeedList.tsx
import { CommentButton } from '@features/reel-interaction/comment';

// Add to reel actions
<CommentButton reelId={reel.id} />
```

Done! ✅

---

## ⚙️ Path Aliases Setup

### Vite (`vite.config.ts`)
```typescript
import { defineConfig } from 'vite';
import path from 'path';

export default defineConfig({
  resolve: {
    alias: {
      '@app': path.resolve(__dirname, './src/app'),
      '@pages': path.resolve(__dirname, './src/pages'),
      '@widgets': path.resolve(__dirname, './src/widgets'),
      '@features': path.resolve(__dirname, './src/features'),
      '@entities': path.resolve(__dirname, './src/entities'),
      '@shared': path.resolve(__dirname, './src/shared'),
    },
  },
});
```

### TypeScript (`tsconfig.json`)
```json
{
  "compilerOptions": {
    "baseUrl": ".",
    "paths": {
      "@app/*": ["./src/app/*"],
      "@pages/*": ["./src/pages/*"],
      "@widgets/*": ["./src/widgets/*"],
      "@features/*": ["./src/features/*"],
      "@entities/*": ["./src/entities/*"],
      "@shared/*": ["./src/shared/*"]
    }
  }
}
```

---

## ✅ FSD Checklist

When building a feature, ask yourself:

- [ ] Does it represent a user interaction? → **Feature**
- [ ] Does it represent a business entity? → **Entity**
- [ ] Does it combine multiple features? → **Widget**
- [ ] Is it a full page/screen? → **Page**
- [ ] Is it reusable with no business logic? → **Shared**

---

## 🚫 Common Mistakes

### ❌ Feature importing another Feature
```typescript
// ❌ WRONG
import { LoginForm } from '@features/auth/login';
// from @features/profile-edit

// ✅ CORRECT - Move shared logic to entities or shared
import { userApi } from '@entities/user';
```

### ❌ Shared importing from upper layers
```typescript
// ❌ WRONG
import { User } from '@entities/user';
// from @shared/ui/button

// ✅ CORRECT - Use generic props
interface ButtonProps {
  label: string;  // Generic, no entity dependency
}
```

### ❌ Skipping Public API
```typescript
// ❌ WRONG
import { useLogin } from '@features/auth/login/model/use-login';

// ✅ CORRECT
import { useLogin } from '@features/auth/login';
```

---

## 📚 Resources

### Official
- [Feature-Sliced Design](https://feature-sliced.design/) - Official documentation
- [FSD Examples](https://github.com/feature-sliced/examples) - Real examples

### This Project
- [REACT_QUICK_START.md](REACT_QUICK_START.md) - Quick start guide
- [FRONTEND_ARCHITECTURE_GUIDE.md](FRONTEND_ARCHITECTURE_GUIDE.md) - Detailed architecture
- [FRONTEND_INTEGRATION_GUIDE.md](FRONTEND_INTEGRATION_GUIDE.md) - API integration

---

## 🎯 Benefits Summary

✅ **Clear Structure** - Easy to navigate and find code  
✅ **Scalable** - Add features without refactoring  
✅ **Team-Friendly** - No merge conflicts, parallel work  
✅ **Testable** - Isolated, easy to test  
✅ **DDD-Aligned** - Matches backend microservices  
✅ **Maintainable** - Predictable patterns  

---

**Happy coding with FSD! 🚀**

