# Frontend Media Upload Integration Guide

Complete guide for integrating media uploads (Posts & Reels) with the Media Service through API Gateway.

---

## 📋 Upload Types

### 1. **Post Upload** (Images/Videos)
- Multiple media items per post
- Supports images and videos
- Photo carousels/galleries
- Square, landscape, or portrait formats

### 2. **Reel Upload** (Short Videos Only)
- Single vertical video
- Portrait orientation (9:16)
- Max 90 seconds duration
- Music/audio overlay support

---

## 🎯 Frontend Upload Page Requirements

### Post Upload Page (`/create-post`)

#### Required Fields
- **`files[]`** - Multiple files (images/videos)
- **`mediaType`** - `IMAGE` or `VIDEO`
- **`caption`** - Post description
- **`postType`** - `POST`

#### Optional Fields
- **`altText`** - Accessibility text for each media
- **`tags[]`** - Hashtags/mentions
- **`location`** - Geographic location
- **`aspectRatio`** - `SQUARE`, `PORTRAIT`, `LANDSCAPE`
- **`allowComments`** - Boolean
- **`visibility`** - `PUBLIC`, `PRIVATE`, `FOLLOWERS_ONLY`

---

### Reel Upload Page (`/create-reel`)

#### Required Fields
- **`file`** - Single video file
- **`mediaType`** - `VIDEO`
- **`caption`** - Reel description
- **`postType`** - `REEL`
- **`aspectRatio`** - `PORTRAIT` (9:16)

#### Optional Fields
- **`coverImage`** - Custom thumbnail
- **`audioTrackId`** - Background music ID
- **`tags[]`** - Hashtags/mentions
- **`allowComments`** - Boolean
- **`allowDuet`** - Boolean
- **`allowStitch`** - Boolean

---

## 🔌 API Gateway Endpoints

### Base URL
```
Production: https://your-domain.com/api/v1
Development: http://localhost:8080/api/v1
```

### Endpoints

#### Post Upload
**POST** `/media/upload/post`

#### Reel Upload
**POST** `/media/upload/reel`

#### Multiple Media (Post Gallery)
**POST** `/media/upload/multiple`

---

## 💻 Frontend Implementation

### TypeScript Types

```typescript
// types/media.types.ts

export type MediaType = 'IMAGE' | 'VIDEO';
export type PostType = 'POST' | 'REEL';
export type AspectRatio = 'SQUARE' | 'PORTRAIT' | 'LANDSCAPE';
export type Visibility = 'PUBLIC' | 'PRIVATE' | 'FOLLOWERS_ONLY';

export interface BaseUploadRequest {
  file: File;
  mediaType: MediaType;
  caption?: string;
  tags?: string[];
  allowComments?: boolean;
}

export interface PostUploadRequest extends BaseUploadRequest {
  postType: 'POST';
  altText?: string;
  location?: string;
  aspectRatio?: AspectRatio;
  visibility?: Visibility;
}

export interface ReelUploadRequest extends BaseUploadRequest {
  postType: 'REEL';
  coverImage?: File;
  audioTrackId?: string;
  allowDuet?: boolean;
  allowStitch?: boolean;
}

export interface MultipleMediaUploadRequest {
  files: File[];
  caption: string;
  postType: 'POST';
  tags?: string[];
  location?: string;
  visibility?: Visibility;
}

export interface MediaUploadResponse {
  mediaId: string;
  url: string;
  thumbnailUrl?: string;
  mediaType: MediaType;
  postType: PostType;
  status: 'PROCESSING' | 'COMPLETED' | 'FAILED';
  metadata: {
    width: number;
    height: number;
    size: number;
    duration?: number;
    format: string;
  };
}
```

---

### Media Service API

```typescript
// services/mediaService.ts

import axios, { AxiosProgressEvent } from 'axios';

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api/v1';

const getAuthToken = () => localStorage.getItem('token');

const createAxiosConfig = (onProgress?: (percent: number) => void) => ({
  headers: {
    'Content-Type': 'multipart/form-data',
    'Authorization': `Bearer ${getAuthToken()}`
  },
  onUploadProgress: (progressEvent: AxiosProgressEvent) => {
    if (onProgress && progressEvent.total) {
      const percent = Math.round((progressEvent.loaded * 100) / progressEvent.total);
      onProgress(percent);
    }
  }
});

// Upload Post (Single or Multiple)
export const uploadPost = async (
  uploadData: PostUploadRequest,
  onProgress?: (percent: number) => void
): Promise<MediaUploadResponse> => {
  const formData = new FormData();

  formData.append('file', uploadData.file);
  formData.append('mediaType', uploadData.mediaType);
  formData.append('postType', 'POST');

  if (uploadData.caption) formData.append('caption', uploadData.caption);
  if (uploadData.altText) formData.append('altText', uploadData.altText);
  if (uploadData.tags) formData.append('tags', JSON.stringify(uploadData.tags));
  if (uploadData.location) formData.append('location', uploadData.location);
  if (uploadData.aspectRatio) formData.append('aspectRatio', uploadData.aspectRatio);
  if (uploadData.visibility) formData.append('visibility', uploadData.visibility);
  if (uploadData.allowComments !== undefined) {
    formData.append('allowComments', String(uploadData.allowComments));
  }

  const response = await axios.post(
    `${API_BASE_URL}/media/upload/post`,
    formData,
    createAxiosConfig(onProgress)
  );

  return response.data;
};

// Upload Reel
export const uploadReel = async (
  uploadData: ReelUploadRequest,
  onProgress?: (percent: number) => void
): Promise<MediaUploadResponse> => {
  const formData = new FormData();

  formData.append('file', uploadData.file);
  formData.append('mediaType', 'VIDEO');
  formData.append('postType', 'REEL');
  formData.append('aspectRatio', 'PORTRAIT');

  if (uploadData.caption) formData.append('caption', uploadData.caption);
  if (uploadData.coverImage) formData.append('coverImage', uploadData.coverImage);
  if (uploadData.audioTrackId) formData.append('audioTrackId', uploadData.audioTrackId);
  if (uploadData.tags) formData.append('tags', JSON.stringify(uploadData.tags));
  if (uploadData.allowDuet !== undefined) {
    formData.append('allowDuet', String(uploadData.allowDuet));
  }
  if (uploadData.allowStitch !== undefined) {
    formData.append('allowStitch', String(uploadData.allowStitch));
  }
  if (uploadData.allowComments !== undefined) {
    formData.append('allowComments', String(uploadData.allowComments));
  }

  const response = await axios.post(
    `${API_BASE_URL}/media/upload/reel`,
    formData,
    createAxiosConfig(onProgress)
  );

  return response.data;
};

// Upload Multiple Media (Post Gallery)
export const uploadMultipleMedia = async (
  uploadData: MultipleMediaUploadRequest,
  onProgress?: (percent: number) => void
): Promise<MediaUploadResponse[]> => {
  const formData = new FormData();

  uploadData.files.forEach((file) => {
    formData.append('files', file);
  });

  formData.append('caption', uploadData.caption);
  formData.append('postType', 'POST');

  if (uploadData.tags) formData.append('tags', JSON.stringify(uploadData.tags));
  if (uploadData.location) formData.append('location', uploadData.location);
  if (uploadData.visibility) formData.append('visibility', uploadData.visibility);

  const response = await axios.post(
    `${API_BASE_URL}/media/upload/multiple`,
    formData,
    createAxiosConfig(onProgress)
  );

  return response.data;
};
```

---

### File Validation

```typescript
// utils/mediaValidation.ts

export interface ValidationResult {
  isValid: boolean;
  error?: string;
}

export const validatePostMedia = (file: File): ValidationResult => {
  const maxSize = 100 * 1024 * 1024; // 100MB
  const allowedImageTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'];
  const allowedVideoTypes = ['video/mp4', 'video/webm', 'video/quicktime'];

  if (file.size > maxSize) {
    return { isValid: false, error: 'File size must be less than 100MB' };
  }

  const isImage = allowedImageTypes.includes(file.type);
  const isVideo = allowedVideoTypes.includes(file.type);

  if (!isImage && !isVideo) {
    return {
      isValid: false,
      error: 'Invalid file type. Allowed: JPEG, PNG, GIF, WEBP, MP4, WEBM, MOV'
    };
  }

  return { isValid: true };
};

export const validateReelVideo = (file: File): ValidationResult => {
  const maxSize = 100 * 1024 * 1024; // 100MB
  const allowedTypes = ['video/mp4', 'video/webm', 'video/quicktime'];

  if (file.size > maxSize) {
    return { isValid: false, error: 'Video size must be less than 100MB' };
  }

  if (!allowedTypes.includes(file.type)) {
    return {
      isValid: false,
      error: 'Invalid video format. Allowed: MP4, WEBM, MOV'
    };
  }

  return { isValid: true };
};

export const getVideoDuration = (file: File): Promise<number> => {
  return new Promise((resolve, reject) => {
    const video = document.createElement('video');
    video.preload = 'metadata';

    video.onloadedmetadata = () => {
      window.URL.revokeObjectURL(video.src);
      resolve(video.duration);
    };

    video.onerror = () => {
      reject(new Error('Failed to load video metadata'));
    };

    video.src = URL.createObjectURL(file);
  });
};
```

---

## 🎨 React Components

### Post Upload Component

```tsx
// components/PostUploadForm.tsx

import React, { useState } from 'react';
import { uploadPost, uploadMultipleMedia } from '../services/mediaService';
import { validatePostMedia } from '../utils/mediaValidation';
import { PostUploadRequest } from '../types/media.types';

export const PostUploadForm: React.FC = () => {
  const [files, setFiles] = useState<File[]>([]);
  const [caption, setCaption] = useState('');
  const [altText, setAltText] = useState('');
  const [tags, setTags] = useState('');
  const [location, setLocation] = useState('');
  const [uploading, setUploading] = useState(false);
  const [uploadProgress, setUploadProgress] = useState(0);
  const [previews, setPreviews] = useState<string[]>([]);

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const selectedFiles = Array.from(e.target.files || []);

    // Validate each file
    for (const file of selectedFiles) {
      const validation = validatePostMedia(file);
      if (!validation.isValid) {
        alert(validation.error);
        return;
      }
    }

    setFiles(selectedFiles);

    // Create previews
    const newPreviews = selectedFiles.map(file => URL.createObjectURL(file));
    setPreviews(newPreviews);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (files.length === 0) return;

    setUploading(true);
    setUploadProgress(0);

    try {
      if (files.length === 1) {
        // Single media upload
        const file = files[0];
        const mediaType = file.type.startsWith('video/') ? 'VIDEO' : 'IMAGE';

        const uploadData: PostUploadRequest = {
          file,
          mediaType,
          postType: 'POST',
          caption,
          altText,
          tags: tags.split(',').map(t => t.trim()).filter(Boolean),
          location,
          visibility: 'PUBLIC',
          allowComments: true
        };

        const result = await uploadPost(uploadData, setUploadProgress);
        console.log('Upload successful:', result);
        alert('Post created successfully!');
      } else {
        // Multiple media upload
        const result = await uploadMultipleMedia({
          files,
          caption,
          postType: 'POST',
          tags: tags.split(',').map(t => t.trim()).filter(Boolean),
          location,
          visibility: 'PUBLIC'
        }, setUploadProgress);

        console.log('Multiple media uploaded:', result);
        alert(`${files.length} media items uploaded successfully!`);
      }

      // Reset form
      resetForm();
    } catch (error) {
      console.error('Upload failed:', error);
      alert('Upload failed. Please try again.');
    } finally {
      setUploading(false);
      setUploadProgress(0);
    }
  };

  const resetForm = () => {
    setFiles([]);
    setCaption('');
    setAltText('');
    setTags('');
    setLocation('');
    setPreviews([]);
  };

  return (
    <div className="post-upload-form">
      <h2>Create Post</h2>

      <form onSubmit={handleSubmit}>
        {/* File Input */}
        <div className="form-group">
          <label>Choose Media *</label>
          <input
            type="file"
            accept="image/*,video/*"
            multiple
            onChange={handleFileChange}
            required
          />
          <small>Select multiple images/videos for a gallery post</small>
        </div>

        {/* Previews */}
        {previews.length > 0 && (
          <div className="previews">
            {previews.map((preview, index) => (
              <img
                key={index}
                src={preview}
                alt={`Preview ${index + 1}`}
                className="preview-image"
              />
            ))}
          </div>
        )}

        {/* Caption */}
        <div className="form-group">
          <label>Caption</label>
          <textarea
            value={caption}
            onChange={(e) => setCaption(e.target.value)}
            placeholder="Write a caption..."
            rows={4}
            maxLength={2200}
          />
          <small>{caption.length}/2200</small>
        </div>

        {/* Alt Text */}
        <div className="form-group">
          <label>Alt Text (Accessibility)</label>
          <input
            type="text"
            value={altText}
            onChange={(e) => setAltText(e.target.value)}
            placeholder="Describe the image for screen readers"
          />
        </div>

        {/* Tags */}
        <div className="form-group">
          <label>Tags</label>
          <input
            type="text"
            value={tags}
            onChange={(e) => setTags(e.target.value)}
            placeholder="#travel, #nature, @username"
          />
        </div>

        {/* Location */}
        <div className="form-group">
          <label>Location</label>
          <input
            type="text"
            value={location}
            onChange={(e) => setLocation(e.target.value)}
            placeholder="Add location..."
          />
        </div>

        {/* Upload Progress */}
        {uploading && (
          <div className="progress-bar">
            <div
              className="progress-fill"
              style={{ width: `${uploadProgress}%` }}
            />
            <span>{uploadProgress}%</span>
          </div>
        )}

        {/* Submit Button */}
        <button
          type="submit"
          disabled={files.length === 0 || uploading}
          className="btn-primary"
        >
          {uploading ? 'Uploading...' : 'Share Post'}
        </button>
      </form>
    </div>
  );
};
```

---

### Reel Upload Component

```tsx
// components/ReelUploadForm.tsx

import React, { useState, useEffect } from 'react';
import { uploadReel } from '../services/mediaService';
import { validateReelVideo, getVideoDuration } from '../utils/mediaValidation';
import { ReelUploadRequest } from '../types/media.types';

export const ReelUploadForm: React.FC = () => {
  const [file, setFile] = useState<File | null>(null);
  const [caption, setCaption] = useState('');
  const [tags, setTags] = useState('');
  const [coverImage, setCoverImage] = useState<File | null>(null);
  const [allowDuet, setAllowDuet] = useState(true);
  const [allowStitch, setAllowStitch] = useState(true);
  const [uploading, setUploading] = useState(false);
  const [uploadProgress, setUploadProgress] = useState(0);
  const [preview, setPreview] = useState<string>('');
  const [duration, setDuration] = useState<number>(0);

  const handleFileChange = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const selectedFile = e.target.files?.[0];
    if (!selectedFile) return;

    // Validate
    const validation = validateReelVideo(selectedFile);
    if (!validation.isValid) {
      alert(validation.error);
      return;
    }

    // Check duration
    try {
      const videoDuration = await getVideoDuration(selectedFile);
      if (videoDuration > 90) {
        alert('Reel duration must be 90 seconds or less');
        return;
      }
      setDuration(videoDuration);
    } catch (error) {
      console.error('Failed to get video duration:', error);
    }

    setFile(selectedFile);
    setPreview(URL.createObjectURL(selectedFile));
  };

  const handleCoverImageChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const selectedFile = e.target.files?.[0];
    if (selectedFile) {
      setCoverImage(selectedFile);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!file) return;

    setUploading(true);
    setUploadProgress(0);

    try {
      const uploadData: ReelUploadRequest = {
        file,
        mediaType: 'VIDEO',
        postType: 'REEL',
        caption,
        coverImage: coverImage || undefined,
        tags: tags.split(',').map(t => t.trim()).filter(Boolean),
        allowDuet,
        allowStitch,
        allowComments: true
      };

      const result = await uploadReel(uploadData, setUploadProgress);
      console.log('Reel uploaded:', result);
      alert('Reel created successfully!');

      // Reset form
      resetForm();
    } catch (error) {
      console.error('Upload failed:', error);
      alert('Upload failed. Please try again.');
    } finally {
      setUploading(false);
      setUploadProgress(0);
    }
  };

  const resetForm = () => {
    setFile(null);
    setCaption('');
    setTags('');
    setCoverImage(null);
    setAllowDuet(true);
    setAllowStitch(true);
    setPreview('');
    setDuration(0);
  };

  return (
    <div className="reel-upload-form">
      <h2>Create Reel</h2>

      <form onSubmit={handleSubmit}>
        {/* Video Input */}
        <div className="form-group">
          <label>Choose Video *</label>
          <input
            type="file"
            accept="video/*"
            onChange={handleFileChange}
            required
          />
          <small>Max 90 seconds, vertical format (9:16)</small>
        </div>

        {/* Video Preview */}
        {preview && (
          <div className="video-preview">
            <video src={preview} controls width="300" />
            <p>Duration: {duration.toFixed(1)}s</p>
          </div>
        )}

        {/* Caption */}
        <div className="form-group">
          <label>Caption</label>
          <textarea
            value={caption}
            onChange={(e) => setCaption(e.target.value)}
            placeholder="Describe your reel..."
            rows={3}
            maxLength={2200}
          />
          <small>{caption.length}/2200</small>
        </div>

        {/* Tags */}
        <div className="form-group">
          <label>Tags</label>
          <input
            type="text"
            value={tags}
            onChange={(e) => setTags(e.target.value)}
            placeholder="#trending, #dance, #funny"
          />
        </div>

        {/* Cover Image */}
        <div className="form-group">
          <label>Cover Image (Optional)</label>
          <input
            type="file"
            accept="image/*"
            onChange={handleCoverImageChange}
          />
          <small>Custom thumbnail for your reel</small>
        </div>

        {/* Reel Settings */}
        <div className="form-group checkbox-group">
          <label>
            <input
              type="checkbox"
              checked={allowDuet}
              onChange={(e) => setAllowDuet(e.target.checked)}
            />
            Allow Duet
          </label>

          <label>
            <input
              type="checkbox"
              checked={allowStitch}
              onChange={(e) => setAllowStitch(e.target.checked)}
            />
            Allow Stitch
          </label>
        </div>

        {/* Upload Progress */}
        {uploading && (
          <div className="progress-bar">
            <div
              className="progress-fill"
              style={{ width: `${uploadProgress}%` }}
            />
            <span>{uploadProgress}%</span>
          </div>
        )}

        {/* Submit Button */}
        <button
          type="submit"
          disabled={!file || uploading}
          className="btn-primary"
        >
          {uploading ? 'Uploading...' : 'Share Reel'}
        </button>
      </form>
    </div>
  );
};
```

---

## 🔒 Authentication

```typescript
// Include JWT token in all requests
axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;

// Or in each request
headers: {
  'Authorization': `Bearer ${localStorage.getItem('token')}`
}
```

---

## 📊 Complete Upload Flow

### Post Upload Flow
1. User selects images/videos → Validate files
2. Fill metadata → Caption, alt text, tags, location
3. Submit form → Create FormData
4. **POST to `/api/v1/media/upload/post`** (single) or `/api/v1/media/upload/multiple` (gallery)
5. API Gateway routes → `media-service:8085`
6. Media Service processes:
   - Uploads to MinIO
   - Generates thumbnails
   - Creates post record
   - Saves metadata to PostgreSQL
7. Returns media URLs and IDs
8. Frontend displays uploaded post

### Reel Upload Flow
1. User selects vertical video → Validate (90s max, portrait)
2. Optional cover image selection
3. Fill caption, tags, settings (duet/stitch)
4. Submit form → Create FormData
5. **POST to `/api/v1/media/upload/reel`**
6. API Gateway routes → `media-service:8085`
7. Media Service processes:
   - Uploads video to MinIO
   - Generates thumbnail/cover
   - Creates reel record
   - Saves metadata
8. Returns reel URL and ID
9. Frontend displays uploaded reel

---

## 📝 Key Differences: Post vs Reel

| Feature | Post | Reel |
|---------|------|------|
| **Media Type** | Images/Videos | Videos only |
| **Count** | Single or multiple | Single only |
| **Format** | Any aspect ratio | Portrait (9:16) |
| **Duration** | Up to 5 minutes | Max 90 seconds |
| **Cover** | Auto-generated | Custom or auto |
| **Features** | Comments, likes, shares | Comments, likes, duet, stitch |
| **Endpoint** | `/media/upload/post` | `/media/upload/reel` |

---

## 🎯 Validation Rules

### Post Media
- **Images**: JPEG, PNG, GIF, WEBP
- **Videos**: MP4, WEBM, MOV
- **Max Size**: 100MB
- **Max Duration** (video): 5 minutes
- **Multiple Files**: Up to 10 per post

### Reel Media
- **Video Only**: MP4, WEBM, MOV
- **Max Size**: 100MB
- **Max Duration**: 90 seconds
- **Aspect Ratio**: Portrait (9:16) required
- **Single File**: One video per reel

---

## 🚀 Production Considerations

✅ **Implement client-side validation** before upload  
✅ **Show upload progress** for better UX  
✅ **Handle large files** with chunked uploads  
✅ **Compress media** before uploading (optional)  
✅ **Store mediaId** to link with posts/reels  
✅ **Retry failed uploads** automatically  
✅ **Clean up preview URLs** with `URL.revokeObjectURL()`

---

## 🔧 Backend Configuration

**Media Service**: `media-service:8085`  
**API Gateway Routes**:
- `/api/v1/media/upload/post` → Post uploads
- `/api/v1/media/upload/reel` → Reel uploads
- `/api/v1/media/upload/multiple` → Gallery posts

**Storage**: MinIO at `minio:9000`

---

## 📱 CSS Styles (Optional)

```css
/* styles/upload.css */

.post-upload-form,
.reel-upload-form {
  max-width: 600px;
  margin: 2rem auto;
  padding: 2rem;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 600;
  color: #333;
}

.form-group input[type="file"],
.form-group input[type="text"],
.form-group textarea {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 1rem;
}

.form-group small {
  display: block;
  margin-top: 0.25rem;
  color: #666;
  font-size: 0.875rem;
}

.previews {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 1rem;
  margin-top: 1rem;
}

.preview-image {
  width: 100%;
  height: 150px;
  object-fit: cover;
  border-radius: 8px;
}

.video-preview {
  margin-top: 1rem;
  text-align: center;
}

.video-preview video {
  border-radius: 8px;
  max-width: 100%;
}

.checkbox-group label {
  display: flex;
  align-items: center;
  margin-bottom: 0.5rem;
  font-weight: normal;
}

.checkbox-group input[type="checkbox"] {
  margin-right: 0.5rem;
  width: auto;
}

.progress-bar {
  position: relative;
  height: 40px;
  background: #f0f0f0;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 1rem;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #4CAF50, #45a049);
  transition: width 0.3s ease;
}

.progress-bar span {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-weight: 600;
  color: #333;
}

.btn-primary {
  width: 100%;
  padding: 1rem;
  background: #1877f2;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-primary:hover:not(:disabled) {
  background: #166fe5;
}

.btn-primary:disabled {
  background: #ccc;
  cursor: not-allowed;
}
```

---

## 🧪 Testing Endpoints

### Using cURL

#### Upload Post
```bash
curl -X POST http://localhost:8080/api/v1/media/upload/post \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -F "file=@/path/to/image.jpg" \
  -F "mediaType=IMAGE" \
  -F "postType=POST" \
  -F "caption=My first post!"
```

#### Upload Reel
```bash
curl -X POST http://localhost:8080/api/v1/media/upload/reel \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -F "file=@/path/to/video.mp4" \
  -F "mediaType=VIDEO" \
  -F "postType=REEL" \
  -F "caption=My first reel!" \
  -F "aspectRatio=PORTRAIT"
```

---

## 📚 Additional Resources

- [MinIO Documentation](https://min.io/docs/minio/linux/index.html)
- [Spring Boot File Upload](https://spring.io/guides/gs/uploading-files/)
- [Axios File Upload](https://axios-http.com/docs/multipart)
- [React File Upload Best Practices](https://react.dev/)

---

**Created**: December 19, 2025  
**Version**: 1.0  
**Status**: Production Ready  
**Author**: Social Media Backend Team

