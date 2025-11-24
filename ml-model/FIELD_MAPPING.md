# Field Mapping: Feed Service (Java) ↔ ML Model (Python)

## Overview
This document shows the exact field mapping between the Feed Service's Java Reel class and the ML Model's Python DTOs/Entities.

---

## Complete Field Mapping

### Feed Service (Java) → ML Model (Python)

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         FEED SERVICE (Java)                                 │
│                   com.pm.feedservice.domain.content.Reel                    │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  String   id              ──────────────────┐                              │
│  String   title           ──────────────┐   │                              │
│  String   description     ──────────┐   │   │                              │
│  String   creatorId       ──────┐   │   │   │                              │
│  long     views           ───┐  │   │   │   │                              │
│  long     likes           ─┐ │  │   │   │   │                              │
│  long     watchTime       ─│─│──│───│───│───│──┐                           │
│  long     shares          ─│─│──│───│───│───│──│──┐                        │
│  String   category        ─│─│──│───│───│───│──│──│──┐                     │
│  double   score           ─│─│──│───│───│───│──│──│──│──┐                  │
│  String   mediaUrl        ─│─│──│───│───│───│──│──│──│──│──┐               │
│  String   thumbnailUrl    ─│─│──│───│───│───│──│──│──│──│──│──┐            │
│                            │ │  │   │   │   │  │  │  │  │  │  │            │
└────────────────────────────│─│──│───│───│───│──│──│──│──│──│──│────────────┘
                             │ │  │   │   │   │  │  │  │  │  │  │
                             │ │  │   │   │   │  │  │  │  │  │  │
┌────────────────────────────│─│──│───│───│───│──│──│──│──│──│──│────────────┐
│                            │ │  │   │   │   │  │  │  │  │  │  │            │
│                       ML MODEL (Python)                                     │
│                   presentation.dtos.api_dtos.ReelDTO                        │
├─────────────────────────────────────────────────────────────────────────────┤
│                            │ │  │   │   │   │  │  │  │  │  │  │            │
│  id: str | int         <───┘ │  │   │   │   │  │  │  │  │  │  │            │
│  title: str            <─────┘  │   │   │   │  │  │  │  │  │  │            │
│  description: str|None <─────────┘   │   │   │  │  │  │  │  │  │            │
│  creatorId: str|None   <─────────────┘   │   │  │  │  │  │  │  │            │
│  views: int            <─────────────────┘   │  │  │  │  │  │  │            │
│  likes: int            <─────────────────────┘  │  │  │  │  │  │            │
│  watchTime: float      <────────────────────────┘  │  │  │  │  │            │
│  shares: int           <───────────────────────────┘  │  │  │  │            │
│  category: str         <──────────────────────────────┘  │  │  │            │
│  score: float = 0.0    <─────────────────────────────────┘  │  │            │
│  mediaUrl: str|None    <────────────────────────────────────┘  │            │
│  thumbnailUrl: str|None<───────────────────────────────────────┘            │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
                                       │
                                       │ MAPPER CONVERTS
                                       │ camelCase → snake_case
                                       ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                   domain.entities.reel.Reel                                 │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  id: str                                                                    │
│  title: str                                                                 │
│  description: Optional[str] = None          ◄── NEW                        │
│  creator_id: Optional[str] = None           ◄── NEW (snake_case)           │
│  views: int                                                                 │
│  likes: int                                                                 │
│  watch_time: float                          ◄── (snake_case)               │
│  shares: int                                                                │
│  category: str                                                              │
│  score: Optional[float] = None                                              │
│  media_url: Optional[str] = None            ◄── NEW (snake_case)           │
│  thumbnail_url: Optional[str] = None        ◄── NEW (snake_case)           │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## Field Type Conversions

| Java Type | Python DTO Type | Python Domain Type | Notes |
|-----------|----------------|-------------------|-------|
| `String` | `str` | `str` | Direct mapping |
| `String` (nullable) | `str \| None` | `Optional[str]` | Optional field |
| `long` | `int` | `int` | Java long → Python int |
| `double` | `float` | `float` | Direct mapping |
| N/A | `str \| int` | `str` | ID can be string or int |

---

## Naming Convention Conversions

### Java (camelCase) → Python (snake_case)

| Java Field | Python DTO | Python Domain | Conversion Rule |
|------------|------------|---------------|-----------------|
| `creatorId` | `creatorId` | `creator_id` | DTO keeps camelCase, Domain uses snake_case |
| `watchTime` | `watchTime` | `watch_time` | DTO keeps camelCase, Domain uses snake_case |
| `mediaUrl` | `mediaUrl` | `media_url` | DTO keeps camelCase, Domain uses snake_case |
| `thumbnailUrl` | `thumbnailUrl` | `thumbnail_url` | DTO keeps camelCase, Domain uses snake_case |

**Why Two Conventions?**
- **DTOs use camelCase**: Match Java API exactly (API contract)
- **Domain uses snake_case**: Follow Python PEP 8 conventions
- **Mappers handle conversion**: Anti-corruption layer between layers

---

## Data Flow Example

### Request Flow: Feed Service → ML Model

```
1. Feed Service (Java)
   ↓
   {
     "id": "reel_123",
     "title": "My Video",
     "creatorId": "user_456",      ◄── camelCase
     "watchTime": 125,              ◄── camelCase
     "mediaUrl": "https://...",     ◄── camelCase
     ...
   }
   ↓
2. ML Model API Layer (Python DTO)
   ↓
   ReelDTO(
     id="reel_123",
     title="My Video",
     creatorId="user_456",          ◄── camelCase preserved
     watchTime=125,                 ◄── camelCase preserved
     mediaUrl="https://...",        ◄── camelCase preserved
     ...
   )
   ↓
3. Mapper (Anti-Corruption Layer)
   ↓
   ReelMapper.to_domain(dto)
   ↓
4. Domain Entity (Python)
   ↓
   Reel(
     id="reel_123",
     title="My Video",
     creator_id="user_456",         ◄── snake_case (Python style)
     watch_time=125,                ◄── snake_case (Python style)
     media_url="https://...",       ◄── snake_case (Python style)
     ...
   )
   ↓
5. ML Model processes (uses domain entity)
   ↓
6. Mapper converts back
   ↓
   ReelMapper.to_dto(domain)
   ↓
7. ML Model API Layer (Python DTO)
   ↓
   {
     "id": "reel_123",
     "title": "My Video",
     "creatorId": "user_456",      ◄── camelCase restored
     "watchTime": 125,              ◄── camelCase restored
     "mediaUrl": "https://...",     ◄── camelCase restored
     "score": 8.75,                 ◄── Updated by ML
     ...
   }
   ↓
8. Feed Service receives (Java)
```

---

## Key Points

✅ **API Layer (DTOs)**: Use camelCase to match Java exactly  
✅ **Domain Layer**: Use snake_case for Python conventions  
✅ **Mappers**: Handle conversion between conventions  
✅ **Type Safety**: Pydantic validates all fields  
✅ **Optional Fields**: New fields default to None (backward compatible)

---

## Testing the Mapping

### Test 1: Java → Python DTO
```python
# Feed Service sends
{"creatorId": "user123", "watchTime": 45.5, "mediaUrl": "https://..."}

# ML Model receives (DTO)
ReelDTO(creatorId="user123", watchTime=45.5, mediaUrl="https://...")
```

### Test 2: DTO → Domain
```python
# Python DTO
ReelDTO(creatorId="user123", watchTime=45.5, mediaUrl="https://...")

# Mapped to Domain
Reel(creator_id="user123", watch_time=45.5, media_url="https://...")
```

### Test 3: Domain → DTO
```python
# Python Domain
Reel(creator_id="user123", watch_time=45.5, media_url="https://...")

# Mapped back to DTO
ReelDTO(creatorId="user123", watchTime=45.5, mediaUrl="https://...")
```

### Test 4: Python → Java
```python
# ML Model sends
{"creatorId": "user123", "watchTime": 45.5, "mediaUrl": "https://..."}

# Feed Service receives
Reel.creatorId = "user123"
Reel.watchTime = 45.5
Reel.mediaUrl = "https://..."
```

---

## Validation

All field mappings have been validated in:
- ✅ `integration_test.py` - End-to-end flow test
- ✅ `validate_changes.py` - Unit validation tests
- ✅ `client-test.py` - API integration test

**Result:** All tests PASSED ✅

---

This mapping ensures seamless communication between Java (Feed Service) and Python (ML Model) while maintaining proper conventions in each language.

