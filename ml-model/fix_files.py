import os

# Create domain/entities/reel.py
reel_content = '''"""
Domain Entity: Reel
Represents a reel in the feed ranking domain.
"""
from dataclasses import dataclass
from typing import Optional


@dataclass
class Reel:
    """
    Core domain entity representing a reel/content item.
    Contains intrinsic properties and business rules.
    """
    id: str
    title: str
    views: int
    likes: int
    watch_time: float
    shares: int
    category: str
    score: Optional[float] = None
    
    def __post_init__(self):
        """Validate domain invariants."""
        if self.views < 0:
            raise ValueError("Views cannot be negative")
        if self.likes < 0:
            raise ValueError("Likes cannot be negative")
        if self.watch_time < 0:
            raise ValueError("Watch time cannot be negative")
        if self.shares < 0:
            raise ValueError("Shares cannot be negative")
    
    def assign_score(self, score: float) -> None:
        """Business rule: Assign ranking score to the reel."""
        self.score = score
    
    def get_engagement_metrics(self) -> dict:
        """Return key engagement metrics as a dictionary."""
        return {
            'views': self.views,
            'likes': self.likes,
            'watch_time': self.watch_time,
            'shares': self.shares
        }
'''

with open('domain/entities/reel.py', 'w', encoding='utf-8') as f:
    f.write(reel_content)

print("Created domain/entities/reel.py")

