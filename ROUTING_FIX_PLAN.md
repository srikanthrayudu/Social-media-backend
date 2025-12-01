# Routing Fix Execution Plan

## Issues Found and Solutions

### 1. ❌ User Service - SettingsController
**Current**: `@RequestMapping("/api/users/{userId}/settings")`
**Gateway sends**: `/settings/**` (after StripPrefix=1)
**Fix**: Change to `@RequestMapping("/settings")`

### 2. ❌ User Service - PreferencesController  
**Current**: `@RequestMapping("/users/{userId}/preferences")`
**Gateway sends**: `/preferences/**` (after StripPrefix=1)
**Fix**: Change to `@RequestMapping("/preferences")`

### 3. ❌ User Service - AccountController
**Current**: `@RequestMapping("/accounts")` 
**Gateway expects**: `/account/**` (singular)
**Fix**: Change gateway route to `/api/accounts/**` (plural) to match controller

### 4. ❌ Messaging Service - ConversationController
**Current**: `@RequestMapping("/api/conversations")`
**Gateway sends**: `/conversations/**` (after StripPrefix=1)
**Fix**: Change to `@RequestMapping("/conversations")`

### 5. ❌ Messaging Service - MessageController
**Current**: `@RequestMapping("/api/conversations/{conversationId}/messages")`
**Gateway sends**: `/conversations/**` (after StripPrefix=1)
**Fix**: Change to `@RequestMapping("/conversations/{conversationId}/messages")`

### 6. ⚠️ Feed Service - FeedController
**Current**: `@RequestMapping` (empty) with StripPrefix=2
**Gateway sends**: `/**` (after stripping `/api/feed`)
**Fix**: Change to `@RequestMapping("/feed")` and StripPrefix=1

## Execution Order

1. Fix User Service controllers
2. Fix Messaging Service controllers  
3. Fix Feed Service controller and gateway
4. Fix Gateway route for accounts
5. Rebuild and test all services

