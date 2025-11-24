"""
Enhanced Domain Entities with Extended Features
Includes additional features for better ranking: temporal, content, and social features.
"""
from dataclasses import dataclass, field
from datetime import datetime
from typing import Optional, List
import math


@dataclass
class EnhancedReel:
    """
    Enhanced Reel entity with extended features for better ranking.

    Features are grouped into categories:
    - Basic Metrics: views, likes, watch_time, shares
    - Temporal Features: created_at, recency, trending_velocity
    - Content Features: duration, category, has_audio, creator_id
    - Social Features: creator_followers, comments_count
    - Computed Features: engagement_rate, like_rate, share_rate
    """

    # Required fields
    id: str

    # Basic metrics
    views: int
    likes: int
    watch_time: float  # Average watch time in seconds
    shares: int

    # Temporal features
    created_at: datetime
    duration: float = 60.0  # Video duration in seconds

    # Content features
    category: str = "general"
    has_audio: bool = True
    creator_id: str = ""

    # Social features
    creator_followers: int = 0
    comments_count: int = 0

    # Optional engagement metrics
    saves: int = 0
    dislikes: int = 0

    # Computed/derived fields (not directly set)
    score: float = field(default=0.0, init=False)
    title: Optional[str] = None
    description: Optional[str] = None
    tags: List[str] = field(default_factory=list)
    media_url: Optional[str] = None
    thumbnail_url: Optional[str] = None

    def __post_init__(self):
        """Validate domain invariants."""
        if self.views < 0:
            raise ValueError(f"Views cannot be negative: {self.views}")
        if self.likes < 0:
            raise ValueError(f"Likes cannot be negative: {self.likes}")
        if self.watch_time < 0:
            raise ValueError(f"Watch time cannot be negative: {self.watch_time}")
        if self.shares < 0:
            raise ValueError(f"Shares cannot be negative: {self.shares}")
        if self.duration <= 0:
            raise ValueError(f"Duration must be positive: {self.duration}")
        if self.creator_followers < 0:
            raise ValueError(f"Creator followers cannot be negative: {self.creator_followers}")

    def assign_score(self, score: float) -> None:
        """Assign a ranking score to this reel."""
        self.score = score

    # Computed properties
    @property
    def engagement_rate(self) -> float:
        """
        Calculate engagement rate: (likes + shares + comments) / views
        Returns value between 0 and 1 (capped at 1).
        """
        if self.views == 0:
            return 0.0
        engagement = (self.likes + self.shares + self.comments_count) / self.views
        return min(engagement, 1.0)  # Cap at 100%

    @property
    def like_rate(self) -> float:
        """Calculate like rate: likes / views"""
        if self.views == 0:
            return 0.0
        return min(self.likes / self.views, 1.0)

    @property
    def share_rate(self) -> float:
        """Calculate share rate: shares / views"""
        if self.views == 0:
            return 0.0
        return min(self.shares / self.views, 1.0)

    @property
    def watch_completion_rate(self) -> float:
        """
        Calculate watch completion rate: watch_time / duration
        Indicates how much of the video users watch on average.
        """
        if self.duration == 0:
            return 0.0
        return min(self.watch_time / self.duration, 1.0)

    @property
    def recency_hours(self) -> float:
        """
        Calculate how many hours ago the reel was created.
        More recent content gets higher score.
        """
        age = datetime.now() - self.created_at
        return age.total_seconds() / 3600  # Convert to hours

    @property
    def recency_score(self) -> float:
        """
        Calculate recency score with exponential decay.
        Score = exp(-age_hours / 24)
        - Recent content (< 24h): score close to 1.0
        - Old content (> 48h): score drops significantly
        """
        return math.exp(-self.recency_hours / 24)

    @property
    def trending_velocity(self) -> float:
        """
        Calculate trending velocity: engagement per hour.
        Higher velocity indicates viral/trending content.
        """
        if self.recency_hours == 0:
            return 0.0
        total_engagement = self.likes + self.shares + self.comments_count
        return total_engagement / max(self.recency_hours, 1.0)

    @property
    def creator_popularity_score(self) -> float:
        """
        Normalize creator popularity (followers).
        Uses log scale to handle wide range of follower counts.
        """
        if self.creator_followers == 0:
            return 0.0
        # Log scale normalization (assuming max ~10M followers)
        return min(math.log10(self.creator_followers + 1) / 7.0, 1.0)

    @property
    def virality_score(self) -> float:
        """
        Calculate virality score based on share rate and velocity.
        High shares + high velocity = viral content
        """
        return (self.share_rate * 0.6 +
                min(self.trending_velocity / 100, 1.0) * 0.4)

    def get_all_features(self) -> dict:
        """
        Get all features as a dictionary for feature engineering.

        Returns:
            Dictionary with all raw and computed features
        """
        return {
            # Basic metrics
            'views': self.views,
            'likes': self.likes,
            'watch_time': self.watch_time,
            'shares': self.shares,
            'comments_count': self.comments_count,
            'saves': self.saves,

            # Content features
            'duration': self.duration,
            'has_audio': float(self.has_audio),
            'creator_followers': self.creator_followers,

            # Computed features
            'engagement_rate': self.engagement_rate,
            'like_rate': self.like_rate,
            'share_rate': self.share_rate,
            'watch_completion_rate': self.watch_completion_rate,
            'recency_score': self.recency_score,
            'recency_hours': self.recency_hours,
            'trending_velocity': self.trending_velocity,
            'creator_popularity_score': self.creator_popularity_score,
            'virality_score': self.virality_score,
        }

    def get_normalized_features(self) -> dict:
        """
        Get normalized features ready for model input.
        Most features are already in [0, 1] range or normalized.
        """
        features = self.get_all_features()

        # Normalize raw counts (using log scale for some)
        normalized = {
            # Log-normalized counts
            'views_norm': min(math.log10(features['views'] + 1) / 6.0, 1.0),  # Assume max ~1M views
            'likes_norm': min(math.log10(features['likes'] + 1) / 5.0, 1.0),  # Assume max ~100K likes
            'shares_norm': min(math.log10(features['shares'] + 1) / 4.0, 1.0),  # Assume max ~10K shares
            'comments_norm': min(math.log10(features['comments_count'] + 1) / 4.0, 1.0),

            # Duration normalization (assume most videos 15s - 180s)
            'duration_norm': min(features['duration'] / 180.0, 1.0),

            # Already normalized features (0-1 range)
            'engagement_rate': features['engagement_rate'],
            'like_rate': features['like_rate'],
            'share_rate': features['share_rate'],
            'watch_completion_rate': features['watch_completion_rate'],
            'recency_score': features['recency_score'],
            'creator_popularity_score': features['creator_popularity_score'],
            'virality_score': features['virality_score'],
            'has_audio': features['has_audio'],

            # Velocity (capped at reasonable value)
            'trending_velocity_norm': min(features['trending_velocity'] / 100.0, 1.0),
        }

        return normalized

    def get_feature_vector(self, feature_names: Optional[List[str]] = None) -> List[float]:
        """
        Get feature vector for model input.

        Args:
            feature_names: List of feature names to include. If None, uses default set.

        Returns:
            List of feature values
        """
        normalized = self.get_normalized_features()

        if feature_names is None:
            # Default feature set (10 features)
            feature_names = [
                'views_norm',
                'likes_norm',
                'shares_norm',
                'engagement_rate',
                'watch_completion_rate',
                'recency_score',
                'creator_popularity_score',
                'virality_score',
                'duration_norm',
                'has_audio'
            ]

        return [normalized[name] for name in feature_names]

    def __repr__(self) -> str:
        return (
            f"EnhancedReel(id={self.id}, views={self.views}, likes={self.likes}, "
            f"engagement_rate={self.engagement_rate:.3f}, score={self.score:.3f})"
        )


@dataclass
class UserContext:
    """
    User context information for personalized ranking.
    Contains user preferences and session information.
    """

    user_id: str

    # User preferences
    favorite_categories: List[str] = field(default_factory=list)
    avg_watch_time: float = 30.0  # User's average watch time
    preferred_duration: float = 60.0  # User's preferred video duration

    # Session context
    current_session_duration: float = 0.0  # Minutes in current session
    videos_watched_today: int = 0
    time_of_day: str = "day"  # morning, afternoon, evening, night

    # Interaction history
    recently_watched_categories: List[str] = field(default_factory=list)
    liked_creators: List[str] = field(default_factory=list)

    def get_category_affinity(self, category: str) -> float:
        """
        Calculate affinity for a specific category.
        Returns value between 0 and 1.
        """
        if not self.favorite_categories:
            return 0.5  # Neutral if no preferences

        if category in self.favorite_categories:
            return 1.0
        elif category in self.recently_watched_categories:
            return 0.7
        else:
            return 0.3

    def get_creator_affinity(self, creator_id: str) -> float:
        """Calculate affinity for a specific creator."""
        if creator_id in self.liked_creators:
            return 1.0
        return 0.5

    def is_fatigued(self) -> bool:
        """Check if user might be fatigued (watched too much)."""
        return (self.current_session_duration > 60 or  # More than 1 hour
                self.videos_watched_today > 50)  # More than 50 videos

    def __repr__(self) -> str:
        return f"UserContext(user_id={self.user_id}, favorite_categories={self.favorite_categories})"

