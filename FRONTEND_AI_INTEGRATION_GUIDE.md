# Frontend AI Integration Guide
## React + TypeScript + AI/ML Features

> **Complete guide for integrating AI/ML features into your React frontend**

---

## 📋 Overview

This guide shows you how to integrate the ML Model service and AI-powered features into your React frontend. The backend includes a sophisticated ML ranking system that can personalize content for users.

---

## 🤖 Available AI Features

1. **Content Ranking** - ML-based reel ranking using engagement metrics
2. **Personalized Feed** - User-specific content recommendations
3. **Category Weighting** - Automatic preference learning
4. **Engagement Prediction** - Score-based content sorting
5. **Behavioral Learning** - Continuous improvement from user interactions

---

## 🚀 Quick Setup

### 1. Install Dependencies

```bash
npm install axios
npm install @tanstack/react-query  # Optional but recommended
```

### 2. Create AI Service

```typescript
// src/services/aiService.ts
import axios from 'axios';

const ML_API_BASE_URL = 'http://localhost:5000';

export interface ReelForRanking {
  id: string;
  title?: string;
  views: number;
  likes: number;
  watchTime: number;
  shares: number;
  category?: string;
  uploadTimestamp?: string;
}

export interface RankingParameters {
  wViews: number;      // Weight for views (0.0-1.0)
  wLikes: number;      // Weight for likes (0.0-1.0)
  wWatchTime: number;  // Weight for watch time (0.0-1.0)
  wShares: number;     // Weight for shares (0.0-1.0)
}

export interface RankedReel extends ReelForRanking {
  score: number;       // Predicted engagement score
  rank: number;        // Ranking position (1-based)
}

export interface RankResponse {
  ranked_reels: RankedReel[];
}

// Rank reels using ML model
export async function rankReels(
  reels: ReelForRanking[],
  params?: RankingParameters
): Promise<RankedReel[]> {
  const defaultParams: RankingParameters = {
    wViews: 0.3,
    wLikes: 0.3,
    wWatchTime: 0.3,
    wShares: 0.1,
  };

  try {
    const response = await axios.post<RankResponse>(
      `${ML_API_BASE_URL}/rank`,
      {
        reels,
        boxParams: params || defaultParams,
      }
    );
    return response.data.ranked_reels;
  } catch (error) {
    console.error('AI ranking failed:', error);
    // Fallback: return reels with basic sorting
    return reels.map((reel, index) => ({
      ...reel,
      score: 0,
      rank: index + 1,
    }));
  }
}

// Health check for ML service
export async function checkMLServiceHealth(): Promise<boolean> {
  try {
    const response = await axios.get(`${ML_API_BASE_URL}/health`);
    return response.data.status === 'ok';
  } catch (error) {
    return false;
  }
}
```

---

## 🎯 Integration Patterns

### Pattern 1: AI-Enhanced Feed

Combine the feed service with AI ranking for personalized content:

```typescript
// src/services/smartFeedService.ts
import { getFeed } from './feedService';
import { rankReels, ReelForRanking } from './aiService';
import { getUserCategoryWeights } from './userService';

export interface SmartFeedOptions {
  userId: string;
  count?: number;
  useAI?: boolean;
  customWeights?: RankingParameters;
}

export async function getSmartFeed(options: SmartFeedOptions) {
  const { userId, count = 20, useAI = true, customWeights } = options;

  // 1. Get initial feed from feed service
  const feedResponse = await getFeed(userId, count * 2); // Get more for filtering
  
  if (!useAI || feedResponse.reels.length === 0) {
    return feedResponse.reels.slice(0, count);
  }

  // 2. Convert to ranking format
  const reelsForRanking: ReelForRanking[] = feedResponse.reels.map(reel => ({
    id: reel.id,
    title: reel.title,
    views: reel.viewCount,
    likes: reel.likeCount,
    watchTime: reel.duration || 0,
    shares: 0, // Fetch from interactions if available
    category: extractCategory(reel), // Helper function
  }));

  // 3. Get user's personalized weights (optional)
  let weights = customWeights;
  if (!weights) {
    try {
      const categoryWeights = await getUserCategoryWeights(userId);
      weights = convertToRankingParameters(categoryWeights);
    } catch (error) {
      // Use defaults if user weights not available
      weights = undefined;
    }
  }

  // 4. Rank using ML model
  const rankedReels = await rankReels(reelsForRanking, weights);

  // 5. Merge rankings back with original feed data
  const enhancedFeed = rankedReels
    .sort((a, b) => b.score - a.score) // Sort by score
    .slice(0, count) // Take top N
    .map(ranked => {
      const original = feedResponse.reels.find(r => r.id === ranked.id);
      return {
        ...original,
        aiScore: ranked.score,
        aiRank: ranked.rank,
      };
    });

  return enhancedFeed;
}

// Helper: Extract category from reel (implement based on your data structure)
function extractCategory(reel: any): string {
  return reel.categoryBoxes?.[0] || reel.category || 'general';
}

// Helper: Convert category weights to ranking parameters
function convertToRankingParameters(categoryWeights: Record<string, number>) {
  // This is a simplified conversion - you may want more sophisticated logic
  return {
    wViews: 0.3,
    wLikes: 0.3,
    wWatchTime: 0.3,
    wShares: 0.1,
  };
}
```

---

### Pattern 2: Real-time Interaction Tracking with Learning

Track user interactions and automatically update preferences:

```typescript
// src/services/intelligentInteractionService.ts
import { recordInteraction as recordFeedInteraction } from './feedService';
import { getUserCategoryWeights, updateCategoryWeights } from './userService';

interface InteractionData {
  userId: string;
  reelId: string;
  category: string;
  type: 'VIEW' | 'LIKE' | 'SHARE' | 'SKIP' | 'WATCH_TIME';
  value?: number;
}

// Store interactions locally for batch processing
const interactionBuffer: InteractionData[] = [];
const BATCH_SIZE = 10;
const BATCH_INTERVAL = 30000; // 30 seconds

// Record interaction with AI learning
export async function recordSmartInteraction(data: InteractionData) {
  // 1. Record in feed service immediately
  await recordFeedInteraction({
    userId: data.userId,
    reelId: data.reelId,
    type: data.type,
    value: data.value,
    timestamp: new Date().toISOString(),
  });

  // 2. Buffer for batch learning
  interactionBuffer.push(data);

  // 3. Process batch if threshold reached
  if (interactionBuffer.length >= BATCH_SIZE) {
    await processBatch();
  }
}

// Process buffered interactions to update user preferences
async function processBatch() {
  if (interactionBuffer.length === 0) return;

  const batch = [...interactionBuffer];
  interactionBuffer.length = 0; // Clear buffer

  try {
    // Group by user
    const userInteractions = new Map<string, InteractionData[]>();
    batch.forEach(interaction => {
      const existing = userInteractions.get(interaction.userId) || [];
      userInteractions.set(interaction.userId, [...existing, interaction]);
    });

    // Update preferences for each user
    for (const [userId, interactions] of userInteractions) {
      await updateUserPreferencesFromInteractions(userId, interactions);
    }
  } catch (error) {
    console.error('Failed to process interaction batch:', error);
    // Re-add to buffer for retry
    interactionBuffer.push(...batch);
  }
}

// Update user preferences based on interaction patterns
async function updateUserPreferencesFromInteractions(
  userId: string,
  interactions: InteractionData[]
) {
  // Calculate category engagement scores
  const categoryScores: Record<string, number> = {};
  
  interactions.forEach(({ category, type, value }) => {
    if (!category) return;

    let score = 0;
    switch (type) {
      case 'LIKE':
        score = 10;
        break;
      case 'SHARE':
        score = 15;
        break;
      case 'WATCH_TIME':
        score = (value || 0) / 10; // 1 point per 10 seconds
        break;
      case 'SKIP':
        score = -5;
        break;
      case 'VIEW':
        score = 1;
        break;
    }

    categoryScores[category] = (categoryScores[category] || 0) + score;
  });

  // Normalize scores to 0-1 range
  const maxScore = Math.max(...Object.values(categoryScores), 1);
  const normalizedWeights: Record<string, number> = {};
  
  Object.keys(categoryScores).forEach(category => {
    normalizedWeights[category] = Math.max(0, categoryScores[category] / maxScore);
  });

  // Merge with existing weights
  try {
    await updateCategoryWeights(userId, {
      categoryWeights: normalizedWeights,
      replace: false, // Merge, don't replace
    });
  } catch (error) {
    console.error('Failed to update category weights:', error);
  }
}

// Start periodic batch processing
export function startInteractionLearning() {
  setInterval(processBatch, BATCH_INTERVAL);
}

// Stop and flush remaining interactions
export async function stopInteractionLearning() {
  await processBatch();
}
```

---

### Pattern 3: Custom Ranking Widget

Allow users to customize AI ranking parameters:

```tsx
// src/components/ai/RankingControlPanel.tsx
import React, { useState } from 'react';
import { RankingParameters } from '../../services/aiService';

interface RankingControlPanelProps {
  onParametersChange: (params: RankingParameters) => void;
  initialParams?: RankingParameters;
}

export const RankingControlPanel: React.FC<RankingControlPanelProps> = ({
  onParametersChange,
  initialParams,
}) => {
  const [params, setParams] = useState<RankingParameters>(
    initialParams || {
      wViews: 0.3,
      wLikes: 0.3,
      wWatchTime: 0.3,
      wShares: 0.1,
    }
  );

  const [autoNormalize, setAutoNormalize] = useState(true);

  const handleChange = (key: keyof RankingParameters, value: number) => {
    let newParams = { ...params, [key]: value };

    // Auto-normalize to ensure sum = 1.0
    if (autoNormalize) {
      const sum = Object.values(newParams).reduce((a, b) => a + b, 0);
      if (sum > 0) {
        Object.keys(newParams).forEach(k => {
          newParams[k as keyof RankingParameters] /= sum;
        });
      }
    }

    setParams(newParams);
    onParametersChange(newParams);
  };

  const resetToDefaults = () => {
    const defaults = {
      wViews: 0.3,
      wLikes: 0.3,
      wWatchTime: 0.3,
      wShares: 0.1,
    };
    setParams(defaults);
    onParametersChange(defaults);
  };

  const totalWeight = Object.values(params).reduce((a, b) => a + b, 0);

  return (
    <div className="ranking-control-panel">
      <h3>🤖 AI Ranking Settings</h3>
      <p className="description">
        Customize how the AI ranks content based on different metrics
      </p>

      <div className="controls">
        {/* Views Weight */}
        <div className="control-group">
          <label htmlFor="wViews">
            👁️ Views Weight: {params.wViews.toFixed(2)}
          </label>
          <input
            id="wViews"
            type="range"
            min="0"
            max="1"
            step="0.05"
            value={params.wViews}
            onChange={(e) => handleChange('wViews', parseFloat(e.target.value))}
          />
        </div>

        {/* Likes Weight */}
        <div className="control-group">
          <label htmlFor="wLikes">
            ❤️ Likes Weight: {params.wLikes.toFixed(2)}
          </label>
          <input
            id="wLikes"
            type="range"
            min="0"
            max="1"
            step="0.05"
            value={params.wLikes}
            onChange={(e) => handleChange('wLikes', parseFloat(e.target.value))}
          />
        </div>

        {/* Watch Time Weight */}
        <div className="control-group">
          <label htmlFor="wWatchTime">
            ⏱️ Watch Time Weight: {params.wWatchTime.toFixed(2)}
          </label>
          <input
            id="wWatchTime"
            type="range"
            min="0"
            max="1"
            step="0.05"
            value={params.wWatchTime}
            onChange={(e) => handleChange('wWatchTime', parseFloat(e.target.value))}
          />
        </div>

        {/* Shares Weight */}
        <div className="control-group">
          <label htmlFor="wShares">
            🔗 Shares Weight: {params.wShares.toFixed(2)}
          </label>
          <input
            id="wShares"
            type="range"
            min="0"
            max="1"
            step="0.05"
            value={params.wShares}
            onChange={(e) => handleChange('wShares', parseFloat(e.target.value))}
          />
        </div>
      </div>

      {/* Settings */}
      <div className="settings">
        <label className="checkbox-label">
          <input
            type="checkbox"
            checked={autoNormalize}
            onChange={(e) => setAutoNormalize(e.target.checked)}
          />
          Auto-normalize weights (ensure sum = 1.0)
        </label>

        <div className="total-weight">
          Total Weight: {totalWeight.toFixed(2)}
          {totalWeight !== 1.0 && !autoNormalize && (
            <span className="warning"> ⚠️ Should equal 1.0</span>
          )}
        </div>
      </div>

      {/* Actions */}
      <div className="actions">
        <button onClick={resetToDefaults} className="btn-secondary">
          Reset to Defaults
        </button>
      </div>
    </div>
  );
};
```

---

### Pattern 4: AI-Powered Feed Component

Complete feed component with AI ranking:

```tsx
// src/components/feed/AIFeed.tsx
import React, { useEffect, useState } from 'react';
import { getSmartFeed } from '../../services/smartFeedService';
import { recordSmartInteraction } from '../../services/intelligentInteractionService';
import { RankingControlPanel } from '../ai/RankingControlPanel';
import { RankingParameters } from '../../services/aiService';

export const AIFeed: React.FC = () => {
  const [reels, setReels] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [showSettings, setShowSettings] = useState(false);
  const [rankingParams, setRankingParams] = useState<RankingParameters>();
  const [useAI, setUseAI] = useState(true);

  const userId = localStorage.getItem('userId') || '';

  useEffect(() => {
    loadFeed();
  }, [rankingParams, useAI]);

  const loadFeed = async () => {
    setLoading(true);
    try {
      const feed = await getSmartFeed({
        userId,
        count: 20,
        useAI,
        customWeights: rankingParams,
      });
      setReels(feed);
    } catch (error) {
      console.error('Failed to load feed:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleInteraction = async (
    type: 'VIEW' | 'LIKE' | 'SHARE' | 'SKIP',
    value?: number
  ) => {
    const reel = reels[currentIndex];
    if (!reel) return;

    await recordSmartInteraction({
      userId,
      reelId: reel.id,
      category: reel.categoryBoxes?.[0] || 'general',
      type,
      value,
    });

    // Update UI
    if (type === 'LIKE') {
      const updated = [...reels];
      updated[currentIndex] = {
        ...reel,
        likeCount: reel.likeCount + 1,
      };
      setReels(updated);
    } else if (type === 'SKIP') {
      nextReel();
    }
  };

  const nextReel = () => {
    if (currentIndex < reels.length - 1) {
      setCurrentIndex(currentIndex + 1);
    } else {
      // Load more reels
      loadFeed();
    }
  };

  const prevReel = () => {
    if (currentIndex > 0) {
      setCurrentIndex(currentIndex - 1);
    }
  };

  if (loading) {
    return (
      <div className="ai-feed loading">
        <div className="spinner">Loading AI-powered feed...</div>
      </div>
    );
  }

  if (reels.length === 0) {
    return (
      <div className="ai-feed empty">
        <p>No reels available</p>
        <button onClick={loadFeed}>Refresh</button>
      </div>
    );
  }

  const currentReel = reels[currentIndex];

  return (
    <div className="ai-feed">
      {/* Header */}
      <div className="feed-header">
        <h2>🤖 AI-Powered Feed</h2>
        <div className="controls">
          <label className="toggle">
            <input
              type="checkbox"
              checked={useAI}
              onChange={(e) => setUseAI(e.target.checked)}
            />
            <span>Use AI Ranking</span>
          </label>
          <button
            onClick={() => setShowSettings(!showSettings)}
            className="btn-icon"
            title="AI Settings"
          >
            ⚙️
          </button>
        </div>
      </div>

      {/* Settings Panel */}
      {showSettings && (
        <RankingControlPanel
          onParametersChange={setRankingParams}
          initialParams={rankingParams}
        />
      )}

      {/* Video Player */}
      <div className="reel-container">
        <video
          key={currentReel.id}
          src={currentReel.videoUrl}
          poster={currentReel.thumbnailUrl}
          controls
          autoPlay
          onTimeUpdate={(e) => {
            const video = e.currentTarget;
            const secondsWatched = Math.floor(video.currentTime);
            if (secondsWatched % 5 === 0) {
              // Track every 5 seconds
              handleInteraction('WATCH_TIME', secondsWatched);
            }
          }}
          onEnded={nextReel}
        />

        {/* AI Score Badge */}
        {useAI && currentReel.aiScore && (
          <div className="ai-badge">
            AI Score: {(currentReel.aiScore * 100).toFixed(0)}%
            <br />
            Rank: #{currentReel.aiRank}
          </div>
        )}

        {/* Reel Info */}
        <div className="reel-info">
          <h3>{currentReel.title}</h3>
          <p className="creator">@{currentReel.creatorUsername}</p>
          <div className="stats">
            <span>👁️ {currentReel.viewCount.toLocaleString()}</span>
            <span>❤️ {currentReel.likeCount.toLocaleString()}</span>
            <span>⏱️ {currentReel.duration}s</span>
          </div>
        </div>

        {/* Navigation */}
        <div className="navigation">
          <button
            onClick={prevReel}
            disabled={currentIndex === 0}
            className="btn-nav"
          >
            ⬅️ Previous
          </button>
          <span className="position">
            {currentIndex + 1} / {reels.length}
          </span>
          <button onClick={nextReel} className="btn-nav">
            Next ➡️
          </button>
        </div>

        {/* Interaction Buttons */}
        <div className="interaction-buttons">
          <button
            onClick={() => handleInteraction('LIKE')}
            className="btn-interaction like"
          >
            ❤️ Like
          </button>
          <button
            onClick={() => handleInteraction('SHARE')}
            className="btn-interaction share"
          >
            🔗 Share
          </button>
          <button
            onClick={() => handleInteraction('SKIP')}
            className="btn-interaction skip"
          >
            ⏭️ Skip
          </button>
        </div>
      </div>
    </div>
  );
};
```

---

## 📊 Monitoring AI Performance

Track AI effectiveness:

```typescript
// src/services/aiAnalytics.ts

interface AIMetrics {
  totalRankings: number;
  averageScore: number;
  userEngagement: number;
  preferenceAccuracy: number;
}

let metrics: AIMetrics = {
  totalRankings: 0,
  averageScore: 0,
  userEngagement: 0,
  preferenceAccuracy: 0,
};

export function trackRanking(scores: number[]) {
  metrics.totalRankings++;
  const avg = scores.reduce((a, b) => a + b, 0) / scores.length;
  metrics.averageScore = (metrics.averageScore + avg) / 2;
}

export function trackEngagement(interacted: boolean) {
  // Simplified engagement tracking
  metrics.userEngagement = interacted
    ? metrics.userEngagement * 0.9 + 10
    : metrics.userEngagement * 0.95;
}

export function getAIMetrics(): AIMetrics {
  return { ...metrics };
}

export function resetMetrics() {
  metrics = {
    totalRankings: 0,
    averageScore: 0,
    userEngagement: 0,
    preferenceAccuracy: 0,
  };
}
```

---

## 🎨 UI/UX Best Practices

### 1. Show AI Status

```tsx
<div className="ai-status">
  {mlServiceOnline ? (
    <span className="status-online">🟢 AI Enabled</span>
  ) : (
    <span className="status-offline">🔴 AI Offline (Fallback Mode)</span>
  )}
</div>
```

### 2. Loading States

```tsx
{loading && (
  <div className="ai-loading">
    <div className="spinner" />
    <p>AI is analyzing content...</p>
  </div>
)}
```

### 3. Confidence Indicators

```tsx
<div className="confidence-meter">
  <div
    className="confidence-bar"
    style={{ width: `${score * 100}%` }}
  />
  <span>{(score * 100).toFixed(0)}% match</span>
</div>
```

---

## 🔧 Advanced Features

### A/B Testing AI vs Non-AI

```typescript
export function shouldUseAI(userId: string): boolean {
  // Simple A/B test: 50% of users get AI
  const hash = userId.split('').reduce((a, b) => a + b.charCodeAt(0), 0);
  return hash % 2 === 0;
}
```

### Hybrid Ranking (Rule-based + AI)

```typescript
export async function getHybridFeed(userId: string, count: number) {
  // 70% AI-ranked, 30% trending
  const aiCount = Math.floor(count * 0.7);
  const trendingCount = count - aiCount;

  const [aiReels, trendingReels] = await Promise.all([
    getSmartFeed({ userId, count: aiCount, useAI: true }),
    getTrendingReels(trendingCount),
  ]);

  // Interleave for diversity
  return interleaveReels(aiReels, trendingReels);
}
```

---

## 🐛 Error Handling

```typescript
export async function safeRankReels(
  reels: ReelForRanking[],
  params?: RankingParameters
): Promise<RankedReel[]> {
  try {
    // Check ML service health first
    const isHealthy = await checkMLServiceHealth();
    if (!isHealthy) {
      console.warn('ML service unhealthy, using fallback');
      return fallbackRanking(reels);
    }

    // Attempt AI ranking
    return await rankReels(reels, params);
  } catch (error) {
    console.error('AI ranking failed:', error);
    
    // Log to analytics
    logAIError(error);
    
    // Use fallback
    return fallbackRanking(reels);
  }
}

function fallbackRanking(reels: ReelForRanking[]): RankedReel[] {
  // Simple engagement score
  return reels
    .map(reel => ({
      ...reel,
      score: (reel.likes * 2 + reel.views + reel.shares * 5) / 1000,
      rank: 0,
    }))
    .sort((a, b) => b.score - a.score)
    .map((reel, index) => ({ ...reel, rank: index + 1 }));
}
```

---

## 📱 React Query Integration

```typescript
// src/hooks/useAIFeed.ts
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { getSmartFeed } from '../services/smartFeedService';
import { recordSmartInteraction } from '../services/intelligentInteractionService';

export function useAIFeed(userId: string, options?: any) {
  return useQuery({
    queryKey: ['ai-feed', userId, options],
    queryFn: () => getSmartFeed({ userId, ...options }),
    staleTime: 60000, // 1 minute
    refetchOnWindowFocus: false,
  });
}

export function useRecordInteraction() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: recordSmartInteraction,
    onSuccess: () => {
      // Invalidate feed to refetch with updated preferences
      queryClient.invalidateQueries({ queryKey: ['ai-feed'] });
    },
  });
}
```

---

## 🎯 Complete Example App

```tsx
// src/App.tsx
import React, { useEffect } from 'react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { AIFeed } from './components/feed/AIFeed';
import { startInteractionLearning } from './services/intelligentInteractionService';

const queryClient = new QueryClient();

function App() {
  useEffect(() => {
    // Start AI learning on app mount
    startInteractionLearning();
  }, []);

  return (
    <QueryClientProvider client={queryClient}>
      <div className="App">
        <header>
          <h1>🎬 AI-Powered Social Feed</h1>
        </header>
        <main>
          <AIFeed />
        </main>
      </div>
    </QueryClientProvider>
  );
}

export default App;
```

---

## 📚 Summary

### What You've Learned

1. ✅ How to connect to the ML Model service
2. ✅ Implement AI-powered content ranking
3. ✅ Track user interactions for learning
4. ✅ Build custom ranking controls
5. ✅ Handle AI service failures gracefully
6. ✅ Monitor AI performance

### Next Steps

1. Implement A/B testing
2. Add more sophisticated preference learning
3. Integrate external AI services (OpenAI, etc.)
4. Build admin dashboard for AI monitoring
5. Implement real-time ranking updates

---

## 🔗 Related Documentation

- [Frontend API Guide](./FRONTEND_API_GUIDE.md)
- [Endpoints Quick Reference](./FRONTEND_ENDPOINTS_QUICK_REFERENCE.md)
- [ML Model Service README](./ml-model/readme.md)
- [Feed Service README](./feed-service/README.md)

---

**Happy AI Integration! 🤖🚀**

