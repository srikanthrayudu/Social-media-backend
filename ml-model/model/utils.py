from __future__ import annotations
from typing import List
import numpy as np

# Define minimal typed protocols for the request objects
class BoxParamsLike:
    wViews: float
    wLikes: float
    wWatchTime: float
    wShares: float

class ReelLike:
    views: int
    likes: int
    watchTime: float
    shares: int


def build_feature_matrix(reels: List[ReelLike], params: BoxParamsLike) -> np.ndarray:
    """
    Convert incoming reels and box params to a N x 4 NumPy array suitable for the model.
    Columns: [views*wViews, likes*wLikes, watchTime*wWatchTime, shares*wShares]
    Returns empty array if no reels.
    """
    if not reels:
        return np.empty((0, 4), dtype=np.float32)

    features = []
    for r in reels:
        features.append([
            float(r.views) * float(params.wViews),
            float(r.likes) * float(params.wLikes),
            float(r.watchTime) * float(params.wWatchTime),
            float(r.shares) * float(params.wShares),
        ])

    return np.asarray(features, dtype=np.float32)

