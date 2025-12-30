# Feed Analysis Dashboard 📊

A comprehensive dashboard for analyzing and demonstrating the social media feed generation system. Perfect for presentations and testing.

## Features

- **🎬 Dashboard**: Main view with feed fetching, category distribution charts, and reel preview
- **🔄 Flow Demo**: Step-by-step visualization of the feed generation process
- **📈 Analytics**: Deep dive into feed metrics, interleaving analysis, and engagement stats
- **🎯 Accuracy**: Measure how well feed matches viewer preferences (NEW!)
- **🏗️ Architecture**: Visual overview of the system architecture

## Quick Start

### 1. Start the Backend Services

Make sure all backend services are running:
```bash
# Start docker containers (databases, etc.)
podman-compose up -d

# Start services (in separate terminals)
cd auth-service && mvn spring-boot:run
cd user-service && mvn spring-boot:run
cd media-service && mvn spring-boot:run
cd feed-service && mvn spring-boot:run
cd ml-model-v1 && mvn spring-boot:run
```

### 2. Start the Dashboard

```bash
cd content-viewer-testing
mvn spring-boot:run
```

### 3. Open the Dashboard

Navigate to: **http://localhost:8092/dashboard**

## Pages

### Dashboard (`/dashboard`)
- Fetch personalized feed for any user
- View category distribution (pie/doughnut chart)
- See interleaving pattern (bar chart)
- Preview individual reels with scores
- Analyze engagement metrics

### Flow Demo (`/flow`)
- Step-by-step simulation of feed generation
- Visual progress through all 6 steps:
  1. Client Request
  2. Fetch User Metadata
  3. Fetch Reels by Category (waits for all)
  4. ML Model Ranking
  5. Weight-based Selection
  6. Interleave & Build Feed
- Shows timing and results

### Analytics (`/analytics`)
- Deep analysis with multiple charts
- Category distribution (pie + bar)
- Score distribution over feed positions
- Engagement metrics comparison
- Interleaving quality analysis
- Detailed category breakdown table

### Accuracy (`/accuracy`) ⭐ NEW!
- **Viewer Profiles**: Select from predefined viewer profiles (Tech Enthusiast, Entertainment Lover, etc.)
- **Expected vs Actual**: Compare expected category distribution with actual feed
- **Accuracy Metrics**:
  - Overall Accuracy: How close the distribution matches
  - Weighted Accuracy: Accuracy weighted by category importance
  - Per-Category Accuracy: Detailed breakdown per category
- **Profile Comparison**: Compare accuracy across all profiles
- **Demo Credentials**: Login with demo credentials (demotest/Demo@test1)

### Architecture (`/architecture`)
- System architecture diagram
- Service overview cards
- Feed generation flow visualization
- Key features explanation

## Demo Credentials

The dashboard uses the same demo credentials as `content-generator-testing`:

| Field | Value |
|-------|-------|
| Username | `demotest` |
| Password | `Demo@test1` |

These credentials are pre-configured and can be used by clicking "Login with Demo Credentials" on the Accuracy page.

## Viewer Profiles for Accuracy Testing

| Profile | Description | Top Categories |
|---------|-------------|----------------|
| Tech Enthusiast | Loves technology and gaming | Technology (30%), Gaming (20%), Science (15%) |
| Entertainment Lover | Music and lifestyle content | Music (25%), Gaming (20%), Fashion (15%) |
| Fitness & Wellness | Health-focused viewer | Health (30%), Sports (25%), Food (15%) |
| Creative Professional | Artists and designers | ArtAndDesign (25%), Photography (20%), Fashion (15%) |
| News & Current Affairs | Business and politics | Politics (25%), Business (20%), Science (15%) |
| Equal Distribution | Baseline with equal weights | All categories equal (~6.7% each) |

## API Endpoints

The dashboard provides REST APIs for programmatic access:

| Endpoint | Description |
|----------|-------------|
| `GET /api/dashboard/feed?userId=X&count=N` | Fetch feed with analysis |
| `GET /api/dashboard/category-analysis?userId=X&count=N` | Category distribution |
| `GET /api/dashboard/simulate-flow?userId=X&count=N` | Flow simulation data |
| `GET /api/dashboard/profiles` | Get all viewer profiles |
| `GET /api/dashboard/accuracy?userId=X&count=N&profile=tech` | Accuracy analysis |
| `GET /api/dashboard/accuracy/compare?userId=X&count=N` | Compare all profiles |
| `POST /api/dashboard/auth/login` | Login with demo credentials |
| `GET /api/dashboard/health` | Health check |

## Configuration

Edit `application.properties`:

```properties
# Dashboard port
server.port=8092

# API Gateway URL
viewer.gateway-base-url=http://localhost:8080

# Demo credentials (same as content-generator-testing)
viewer.auth-username=demotest
viewer.auth-password=Demo@test1
```

## For Presentations

### Recommended Flow:

1. **Start with Architecture** (`/architecture`)
   - Explain the microservices
   - Show the data flow

2. **Demo the Flow** (`/flow`)
   - Run the simulation
   - Explain each step as it animates

3. **Show Real Results** (`/dashboard`)
   - Fetch actual feed
   - Point out the interleaving
   - Discuss ML scores

4. **Deep Dive Analytics** (`/analytics`)
   - Show category distribution
   - Explain the interleaving score
   - Discuss engagement metrics

5. **Accuracy Analysis** (`/accuracy`) ⭐
   - Login with demo credentials
   - Select a viewer profile (e.g., "Tech Enthusiast")
   - Run accuracy analysis
   - Show how feed matches user preferences
   - Compare across different profiles
   - **Key talking point**: "The system delivers content that matches user preferences with X% accuracy"

## Tech Stack

- **Backend**: Spring Boot 3.5
- **Templates**: Thymeleaf
- **Charts**: Chart.js
- **Styling**: Custom CSS (Dark theme)

