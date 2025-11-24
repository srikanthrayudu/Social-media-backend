# Media Service - Frontend Integration Guide
## Complete React/TypeScript Implementation Guide

> **Industry-level video upload and management integration for your social media platform**

---

## 📋 Table of Contents

1. [Overview](#overview)
2. [API Endpoints](#api-endpoints)
3. [TypeScript Types](#typescript-types)
4. [API Service Layer](#api-service-layer)
5. [React Components](#react-components)
6. [Chunked Upload Implementation](#chunked-upload-implementation)
7. [Video Player Component](#video-player-component)
8. [Example Usage](#example-usage)

---

## 🎯 Overview

The Media Service provides comprehensive video upload, processing, and management capabilities with:

- ✅ **Single File Upload** - For videos up to 100MB
- ✅ **Chunked Upload** - For large video files with progress tracking
- ✅ **Automatic Thumbnail Generation** - FFmpeg-based thumbnail extraction
- ✅ **Video Validation** - Format, size, and duration validation
- ✅ **Rate Limiting** - 10 uploads/minute per user
- ✅ **Search & Discovery** - Search, trending, and analytics
- ✅ **Caching** - Redis-based caching for performance
- ✅ **Real-time Progress** - Upload progress tracking

---

## 🔌 API Endpoints

### Base URL
```
http://localhost:8080/media/reels
```

### Standard Upload Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/media/reels` | Upload a video (standard) |
| GET | `/media/reels/{id}` | Get reel by ID |
| GET | `/media/reels` | List reels (paginated) |
| GET | `/media/reels/search?q={query}` | Search reels |
| GET | `/media/reels/trending?limit={n}` | Get trending reels |
| POST | `/media/reels/{id}/interaction?type={TYPE}` | Record interaction (VIEW/LIKE/SHARE) |
| GET | `/media/reels/{id}/analytics` | Get reel analytics |

### Chunked Upload Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/media/reels/upload/init` | Initialize chunked upload |
| POST | `/media/reels/upload/{uploadId}/chunk` | Upload a chunk |
| POST | `/media/reels/upload/{uploadId}/complete` | Complete upload |
| GET | `/media/reels/upload/{uploadId}/progress` | Get upload progress |
| DELETE | `/media/reels/upload/{uploadId}` | Cancel upload |

---

## 📝 TypeScript Types

Create these types in `src/types/media.ts`:

```typescript
// Reel Response Type
export interface ReelResponse {
  id: number;
  creatorId: string;
  title: string;
  description?: string;
  videoUrl: string;
  thumbnailUrl?: string;
  duration: number; // in seconds
  hashtags: string[];
  tags: string[];
  categoryBoxes: string[];
  language?: string;
  visibility: 'PUBLIC' | 'PRIVATE' | 'UNLISTED';
  location?: string;
  uploadTimestamp: string;
  viewCount: number;
  likeCount: number;
  shareCount: number;
  score: number; // engagement score
}

// Upload Command
export interface UploadReelRequest {
  file: File;
  creatorId: string;
  title: string;
  description?: string;
  hashtags?: string[];
  tags?: string[];
  categoryBoxes?: string[];
  language?: string;
  visibility?: 'PUBLIC' | 'PRIVATE' | 'UNLISTED';
  location?: string;
}

// Chunked Upload Types
export interface ChunkedUploadSession {
  uploadId: string;
  progress: number; // 0-100
  uploaded: number;
  total: number;
  chunksReceived: number;
  totalChunks: number;
  status: 'IN_PROGRESS' | 'COMPLETED' | 'FAILED' | 'CANCELLED';
}

export interface ChunkedUploadInit {
  creatorId: string;
  fileName: string;
  totalSize: number;
  totalChunks: number;
}

// Analytics Type
export interface ReelAnalytics {
  id: number;
  title: string;
  creatorId: string;
  viewCount: number;
  likeCount: number;
  shareCount: number;
  engagementScore: number;
  engagementRate: string;
  uploadTimestamp: string;
  duration: number;
  visibility: string;
}

// Interaction Type
export type InteractionType = 'VIEW' | 'LIKE' | 'SHARE';
```

---

## 🔧 API Service Layer

Create `src/services/mediaService.ts`:

```typescript
import axios, { AxiosProgressEvent } from 'axios';
import { 
  ReelResponse, 
  UploadReelRequest, 
  ChunkedUploadSession,
  ReelAnalytics,
  InteractionType 
} from '../types/media';

const API_BASE_URL = 'http://localhost:8080';
const MEDIA_API = `${API_BASE_URL}/media/reels`;

// Chunk size for large file uploads (5MB)
const CHUNK_SIZE = 5 * 1024 * 1024;

class MediaService {
  
  /**
   * Upload a video file (standard upload for files < 100MB)
   */
  async uploadReel(
    request: UploadReelRequest,
    onProgress?: (progress: number) => void
  ): Promise<ReelResponse> {
    const formData = new FormData();
    formData.append('file', request.file);
    formData.append('creatorId', request.creatorId);
    formData.append('title', request.title);
    
    if (request.description) formData.append('description', request.description);
    if (request.language) formData.append('language', request.language);
    if (request.visibility) formData.append('visibility', request.visibility);
    if (request.location) formData.append('location', request.location);
    
    // Append arrays
    request.hashtags?.forEach(tag => formData.append('hashtags', tag));
    request.tags?.forEach(tag => formData.append('tags', tag));
    request.categoryBoxes?.forEach(cat => formData.append('categoryBoxes', cat));
    
    const response = await axios.post<ReelResponse>(MEDIA_API, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
      onUploadProgress: (progressEvent: AxiosProgressEvent) => {
        if (progressEvent.total) {
          const progress = Math.round((progressEvent.loaded * 100) / progressEvent.total);
          onProgress?.(progress);
        }
      },
    });
    
    return response.data;
  }

  /**
   * Chunked upload for large files
   */
  async uploadReelChunked(
    request: UploadReelRequest,
    onProgress?: (progress: number) => void
  ): Promise<ReelResponse> {
    const file = request.file;
    const totalChunks = Math.ceil(file.size / CHUNK_SIZE);
    
    // Step 1: Initialize upload
    const initResponse = await axios.post<{ uploadId: string }>(
      `${MEDIA_API}/upload/init`,
      null,
      {
        params: {
          creatorId: request.creatorId,
          fileName: file.name,
          totalSize: file.size,
          totalChunks,
        },
      }
    );
    
    const { uploadId } = initResponse.data;
    
    // Step 2: Upload chunks
    for (let chunkNumber = 1; chunkNumber <= totalChunks; chunkNumber++) {
      const start = (chunkNumber - 1) * CHUNK_SIZE;
      const end = Math.min(start + CHUNK_SIZE, file.size);
      const chunk = file.slice(start, end);
      
      const chunkFormData = new FormData();
      chunkFormData.append('chunk', chunk);
      
      await axios.post(
        `${MEDIA_API}/upload/${uploadId}/chunk`,
        chunkFormData,
        {
          params: { chunkNumber },
          headers: { 'Content-Type': 'multipart/form-data' },
        }
      );
      
      // Update progress
      const progress = Math.round((chunkNumber / totalChunks) * 100);
      onProgress?.(progress);
    }
    
    // Step 3: Complete upload
    const completeResponse = await axios.post<ReelResponse>(
      `${MEDIA_API}/upload/${uploadId}/complete`,
      null,
      {
        params: {
          creatorId: request.creatorId,
          title: request.title,
          description: request.description,
          language: request.language,
          visibility: request.visibility,
          location: request.location,
        },
      }
    );
    
    return completeResponse.data;
  }

  /**
   * Get upload progress
   */
  async getUploadProgress(uploadId: string): Promise<ChunkedUploadSession> {
    const response = await axios.get<ChunkedUploadSession>(
      `${MEDIA_API}/upload/${uploadId}/progress`
    );
    return response.data;
  }

  /**
   * Cancel chunked upload
   */
  async cancelUpload(uploadId: string): Promise<void> {
    await axios.delete(`${MEDIA_API}/upload/${uploadId}`);
  }

  /**
   * Get reel by ID
   */
  async getReel(id: number): Promise<ReelResponse> {
    const response = await axios.get<ReelResponse>(`${MEDIA_API}/${id}`);
    return response.data;
  }

  /**
   * List reels with pagination and filters
   */
  async listReels(params?: {
    category?: string;
    creatorId?: string;
    page?: number;
    size?: number;
  }): Promise<ReelResponse[]> {
    const response = await axios.get<ReelResponse[]>(MEDIA_API, { params });
    return response.data;
  }

  /**
   * Search reels
   */
  async searchReels(query: string, page = 0, size = 20): Promise<ReelResponse[]> {
    const response = await axios.get<ReelResponse[]>(`${MEDIA_API}/search`, {
      params: { q: query, page, size },
    });
    return response.data;
  }

  /**
   * Get trending reels
   */
  async getTrending(limit = 20): Promise<ReelResponse[]> {
    const response = await axios.get<ReelResponse[]>(`${MEDIA_API}/trending`, {
      params: { limit },
    });
    return response.data;
  }

  /**
   * Record interaction
   */
  async recordInteraction(reelId: number, type: InteractionType): Promise<void> {
    await axios.post(`${MEDIA_API}/${reelId}/interaction`, null, {
      params: { type },
    });
  }

  /**
   * Get reel analytics
   */
  async getAnalytics(reelId: number): Promise<ReelAnalytics> {
    const response = await axios.get<ReelAnalytics>(
      `${MEDIA_API}/${reelId}/analytics`
    );
    return response.data;
  }
}

export const mediaService = new MediaService();
```

---

## 🎬 React Components

### 1. Video Upload Component

Create `src/components/VideoUpload.tsx`:

```typescript
import React, { useState } from 'react';
import { mediaService } from '../services/mediaService';
import { UploadReelRequest } from '../types/media';

export const VideoUpload: React.FC = () => {
  const [file, setFile] = useState<File | null>(null);
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [hashtags, setHashtags] = useState('');
  const [category, setCategory] = useState('Tech');
  const [visibility, setVisibility] = useState<'PUBLIC' | 'PRIVATE'>('PUBLIC');
  const [uploading, setUploading] = useState(false);
  const [progress, setProgress] = useState(0);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const selectedFile = e.target.files?.[0];
    if (selectedFile) {
      // Validate file type
      if (!selectedFile.type.startsWith('video/')) {
        setError('Please select a video file');
        return;
      }
      // Validate file size (100MB)
      if (selectedFile.size > 100 * 1024 * 1024) {
        setError('File size must be less than 100MB');
        return;
      }
      setFile(selectedFile);
      setError(null);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!file) {
      setError('Please select a video file');
      return;
    }
    
    if (!title) {
      setError('Please enter a title');
      return;
    }

    setUploading(true);
    setError(null);
    setSuccess(false);
    setProgress(0);

    try {
      const request: UploadReelRequest = {
        file,
        creatorId: localStorage.getItem('userId') || 'user123',
        title,
        description: description || undefined,
        hashtags: hashtags ? hashtags.split(',').map(t => t.trim()) : [],
        categoryBoxes: [category],
        visibility,
      };

      // Use chunked upload for files > 50MB
      const useChunked = file.size > 50 * 1024 * 1024;
      
      if (useChunked) {
        await mediaService.uploadReelChunked(request, setProgress);
      } else {
        await mediaService.uploadReel(request, setProgress);
      }

      setSuccess(true);
      // Reset form
      setFile(null);
      setTitle('');
      setDescription('');
      setHashtags('');
      setProgress(0);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Upload failed');
    } finally {
      setUploading(false);
    }
  };

  return (
    <div className="video-upload-container">
      <h2>Upload Video</h2>
      
      <form onSubmit={handleSubmit}>
        {/* File Input */}
        <div className="form-group">
          <label>Video File</label>
          <input
            type="file"
            accept="video/*"
            onChange={handleFileChange}
            disabled={uploading}
          />
          {file && <p>Selected: {file.name} ({(file.size / 1024 / 1024).toFixed(2)} MB)</p>}
        </div>

        {/* Title */}
        <div className="form-group">
          <label>Title *</label>
          <input
            type="text"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="Enter video title"
            maxLength={200}
            disabled={uploading}
            required
          />
        </div>

        {/* Description */}
        <div className="form-group">
          <label>Description</label>
          <textarea
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder="Enter video description"
            maxLength={2000}
            rows={4}
            disabled={uploading}
          />
        </div>

        {/* Hashtags */}
        <div className="form-group">
          <label>Hashtags (comma-separated)</label>
          <input
            type="text"
            value={hashtags}
            onChange={(e) => setHashtags(e.target.value)}
            placeholder="tech, coding, tutorial"
            disabled={uploading}
          />
        </div>

        {/* Category */}
        <div className="form-group">
          <label>Category</label>
          <select 
            value={category} 
            onChange={(e) => setCategory(e.target.value)}
            disabled={uploading}
          >
            <option value="Tech">Technology</option>
            <option value="Music">Music</option>
            <option value="Comedy">Comedy</option>
            <option value="Sports">Sports</option>
            <option value="News">News</option>
            <option value="Education">Education</option>
          </select>
        </div>

        {/* Visibility */}
        <div className="form-group">
          <label>Visibility</label>
          <div>
            <label>
              <input
                type="radio"
                value="PUBLIC"
                checked={visibility === 'PUBLIC'}
                onChange={() => setVisibility('PUBLIC')}
                disabled={uploading}
              />
              Public
            </label>
            <label>
              <input
                type="radio"
                value="PRIVATE"
                checked={visibility === 'PRIVATE'}
                onChange={() => setVisibility('PRIVATE')}
                disabled={uploading}
              />
              Private
            </label>
          </div>
        </div>

        {/* Progress Bar */}
        {uploading && (
          <div className="progress-container">
            <div className="progress-bar">
              <div 
                className="progress-fill" 
                style={{ width: `${progress}%` }}
              />
            </div>
            <p>{progress}% uploaded</p>
          </div>
        )}

        {/* Error Message */}
        {error && <div className="error-message">{error}</div>}
        
        {/* Success Message */}
        {success && <div className="success-message">Video uploaded successfully!</div>}

        {/* Submit Button */}
        <button type="submit" disabled={uploading || !file || !title}>
          {uploading ? 'Uploading...' : 'Upload Video'}
        </button>
      </form>
    </div>
  );
};
```

### 2. Video Feed Component

Create `src/components/VideoFeed.tsx`:

```typescript
import React, { useEffect, useState } from 'react';
import { mediaService } from '../services/mediaService';
import { ReelResponse } from '../types/media';
import { VideoPlayer } from './VideoPlayer';

export const VideoFeed: React.FC = () => {
  const [reels, setReels] = useState<ReelResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [hasMore, setHasMore] = useState(true);

  useEffect(() => {
    loadReels();
  }, [page]);

  const loadReels = async () => {
    try {
      setLoading(true);
      const data = await mediaService.listReels({ page, size: 20 });
      
      if (data.length < 20) {
        setHasMore(false);
      }
      
      setReels(prev => page === 0 ? data : [...prev, ...data]);
    } catch (error) {
      console.error('Failed to load reels', error);
    } finally {
      setLoading(false);
    }
  };

  const handleInteraction = async (reelId: number, type: 'LIKE' | 'SHARE') => {
    try {
      await mediaService.recordInteraction(reelId, type);
      // Update local state
      setReels(prev =>
        prev.map(reel =>
          reel.id === reelId
            ? {
                ...reel,
                likeCount: type === 'LIKE' ? reel.likeCount + 1 : reel.likeCount,
                shareCount: type === 'SHARE' ? reel.shareCount + 1 : reel.shareCount,
              }
            : reel
        )
      );
    } catch (error) {
      console.error('Failed to record interaction', error);
    }
  };

  return (
    <div className="video-feed">
      <h2>Video Feed</h2>
      
      {reels.map(reel => (
        <div key={reel.id} className="reel-card">
          <VideoPlayer reel={reel} />
          
          <div className="reel-info">
            <h3>{reel.title}</h3>
            <p>{reel.description}</p>
            
            <div className="hashtags">
              {reel.hashtags.map(tag => (
                <span key={tag} className="hashtag">#{tag}</span>
              ))}
            </div>
            
            <div className="reel-stats">
              <span>👁️ {reel.viewCount}</span>
              <button onClick={() => handleInteraction(reel.id, 'LIKE')}>
                ❤️ {reel.likeCount}
              </button>
              <button onClick={() => handleInteraction(reel.id, 'SHARE')}>
                🔗 {reel.shareCount}
              </button>
            </div>
          </div>
        </div>
      ))}
      
      {loading && <p>Loading...</p>}
      
      {hasMore && !loading && (
        <button onClick={() => setPage(p => p + 1)}>
          Load More
        </button>
      )}
    </div>
  );
};
```

### 3. Video Player Component

Create `src/components/VideoPlayer.tsx`:

```typescript
import React, { useRef, useEffect } from 'react';
import { ReelResponse } from '../types/media';
import { mediaService } from '../services/mediaService';

interface VideoPlayerProps {
  reel: ReelResponse;
}

export const VideoPlayer: React.FC<VideoPlayerProps> = ({ reel }) => {
  const videoRef = useRef<HTMLVideoElement>(null);
  const [viewRecorded, setViewRecorded] = useState(false);

  useEffect(() => {
    // Record view when video starts playing
    const video = videoRef.current;
    if (!video) return;

    const handlePlay = async () => {
      if (!viewRecorded) {
        try {
          await mediaService.recordInteraction(reel.id, 'VIEW');
          setViewRecorded(true);
        } catch (error) {
          console.error('Failed to record view', error);
        }
      }
    };

    video.addEventListener('play', handlePlay);
    return () => video.removeEventListener('play', handlePlay);
  }, [reel.id, viewRecorded]);

  return (
    <div className="video-player">
      <video
        ref={videoRef}
        src={reel.videoUrl}
        poster={reel.thumbnailUrl}
        controls
        className="video-element"
      >
        Your browser does not support the video tag.
      </video>
    </div>
  );
};
```

---

## 📊 Example: Analytics Dashboard

Create `src/components/ReelAnalytics.tsx`:

```typescript
import React, { useEffect, useState } from 'react';
import { mediaService } from '../services/mediaService';
import { ReelAnalytics } from '../types/media';

interface Props {
  reelId: number;
}

export const ReelAnalyticsDashboard: React.FC<Props> = ({ reelId }) => {
  const [analytics, setAnalytics] = useState<ReelAnalytics | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadAnalytics();
  }, [reelId]);

  const loadAnalytics = async () => {
    try {
      const data = await mediaService.getAnalytics(reelId);
      setAnalytics(data);
    } catch (error) {
      console.error('Failed to load analytics', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <p>Loading analytics...</p>;
  if (!analytics) return <p>No analytics available</p>;

  return (
    <div className="analytics-dashboard">
      <h2>Analytics for: {analytics.title}</h2>
      
      <div className="analytics-grid">
        <div className="stat-card">
          <h3>Views</h3>
          <p className="stat-value">{analytics.viewCount.toLocaleString()}</p>
        </div>
        
        <div className="stat-card">
          <h3>Likes</h3>
          <p className="stat-value">{analytics.likeCount.toLocaleString()}</p>
        </div>
        
        <div className="stat-card">
          <h3>Shares</h3>
          <p className="stat-value">{analytics.shareCount.toLocaleString()}</p>
        </div>
        
        <div className="stat-card">
          <h3>Engagement Rate</h3>
          <p className="stat-value">{analytics.engagementRate}</p>
        </div>
        
        <div className="stat-card">
          <h3>Engagement Score</h3>
          <p className="stat-value">{analytics.engagementScore.toFixed(2)}</p>
        </div>
      </div>
    </div>
  );
};
```

---

## 🎨 Example CSS

Add these styles to your stylesheet:

```css
.video-upload-container {
  max-width: 600px;
  margin: 0 auto;
  padding: 20px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-weight: bold;
}

.form-group input[type="text"],
.form-group textarea,
.form-group select {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.progress-container {
  margin: 20px 0;
}

.progress-bar {
  width: 100%;
  height: 30px;
  background-color: #f0f0f0;
  border-radius: 15px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #4CAF50, #45a049);
  transition: width 0.3s ease;
}

.error-message {
  padding: 10px;
  background-color: #f44336;
  color: white;
  border-radius: 4px;
  margin: 10px 0;
}

.success-message {
  padding: 10px;
  background-color: #4CAF50;
  color: white;
  border-radius: 4px;
  margin: 10px 0;
}

.video-feed {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.reel-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  margin-bottom: 20px;
  overflow: hidden;
}

.video-element {
  width: 100%;
  max-height: 600px;
  background: black;
}

.reel-info {
  padding: 15px;
}

.hashtags {
  margin: 10px 0;
}

.hashtag {
  display: inline-block;
  background: #e3f2fd;
  color: #1976d2;
  padding: 4px 8px;
  border-radius: 4px;
  margin-right: 5px;
  font-size: 14px;
}

.reel-stats {
  display: flex;
  gap: 15px;
  margin-top: 10px;
}

.reel-stats button {
  background: none;
  border: none;
  cursor: pointer;
  font-size: 16px;
  padding: 5px 10px;
}

.reel-stats button:hover {
  background: #f0f0f0;
  border-radius: 4px;
}

.analytics-dashboard {
  padding: 20px;
}

.analytics-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.stat-card {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  text-align: center;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #1976d2;
  margin: 10px 0;
}
```

---

## 🚀 Quick Start

1. **Install dependencies**:
```bash
npm install axios
```

2. **Create the service layer** (`src/services/mediaService.ts`)

3. **Create components** (VideoUpload, VideoFeed, VideoPlayer)

4. **Import and use**:
```typescript
import { VideoUpload } from './components/VideoUpload';
import { VideoFeed } from './components/VideoFeed';

function App() {
  return (
    <div>
      <VideoUpload />
      <VideoFeed />
    </div>
  );
}
```

---

## 📞 Support

For issues or questions:
- Check API Gateway logs at `http://localhost:8080`
- Check Media Service logs at `http://localhost:8082/actuator/health`
- View API documentation at `http://localhost:8082/swagger-ui.html`

---

**Happy Coding! 🎉**

