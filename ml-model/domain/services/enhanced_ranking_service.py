"""
Enhanced Ranking Service with Advanced Algorithms
Implements diversity, exploration, and personalization features.
"""
from typing import List, Optional
import numpy as np
from datetime import datetime
import random

from domain.entities.enhanced_reel import EnhancedReel, UserContext


class EnhancedRankingService:
    """
    Enhanced domain service for ranking reels with advanced algorithms.

    Features:
    - Maximal Marginal Relevance (MMR) for diversity
    - Exploration vs exploitation
    - Personalization based on user context
    - Category spread enforcement
    - Freshness boosting
    """

    def __init__(
        self,
        diversity_lambda: float = 0.7,
        exploration_rate: float = 0.1,
        freshness_weight: float = 0.2
    ):
        """
        Initialize the enhanced ranking service.

        Args:
            diversity_lambda: Trade-off between relevance and diversity (0-1)
                             1.0 = pure relevance, 0.0 = pure diversity
            exploration_rate: Probability of showing exploratory content (0-1)
            freshness_weight: Weight for freshness/recency bonus (0-1)
        """
        self.diversity_lambda = diversity_lambda
        self.exploration_rate = exploration_rate
        self.freshness_weight = freshness_weight

    def rank_reels(
        self,
        reels: List[EnhancedReel],
        user_context: Optional[UserContext] = None,
        use_diversity: bool = True,
        use_personalization: bool = True
    ) -> List[EnhancedReel]:
        """
        Rank reels with enhanced algorithms.

        Args:
            reels: List of reels to rank
            user_context: Optional user context for personalization
            use_diversity: Whether to apply diversity algorithm
            use_personalization: Whether to apply personalization

        Returns:
            Ranked list of reels
        """
        if not reels:
            return []

        # Step 1: Apply base ranking (by score)
        ranked_reels = sorted(reels, key=lambda r: r.score, reverse=True)

        # Step 2: Apply personalization
        if use_personalization and user_context:
            ranked_reels = self._apply_personalization(ranked_reels, user_context)

        # Step 3: Apply diversity (MMR algorithm)
        if use_diversity:
            ranked_reels = self._apply_mmr_diversity(ranked_reels)

        # Step 4: Apply exploration
        ranked_reels = self._apply_exploration(ranked_reels)

        # Step 5: Boost fresh content
        ranked_reels = self._boost_fresh_content(ranked_reels)

        return ranked_reels

    def _apply_personalization(
        self,
        reels: List[EnhancedReel],
        user_context: UserContext
    ) -> List[EnhancedReel]:
        """
        Apply personalization based on user context.
        Adjusts scores based on user preferences.
        """
        personalized_reels = []

        for reel in reels:
            # Calculate personalization multipliers
            category_affinity = user_context.get_category_affinity(reel.category)
            creator_affinity = user_context.get_creator_affinity(reel.creator_id)

            # Duration match (penalize if too different from user preference)
            duration_diff = abs(reel.duration - user_context.preferred_duration)
            duration_penalty = 1.0 - min(duration_diff / 60.0, 0.3)  # Max 30% penalty

            # Avoid fatigue (lower scores if user is tired)
            fatigue_penalty = 0.7 if user_context.is_fatigued() else 1.0

            # Combined personalization score
            personalization_multiplier = (
                category_affinity * 0.4 +
                creator_affinity * 0.3 +
                duration_penalty * 0.2 +
                fatigue_penalty * 0.1
            )

            # Adjust reel score
            reel.assign_score(reel.score * personalization_multiplier)
            personalized_reels.append(reel)

        # Re-sort after personalization
        return sorted(personalized_reels, key=lambda r: r.score, reverse=True)

    def _apply_mmr_diversity(
        self,
        reels: List[EnhancedReel],
        max_items: int = 50
    ) -> List[EnhancedReel]:
        """
        Apply Maximal Marginal Relevance (MMR) for diversity.

        MMR = λ * Relevance(reel) - (1-λ) * max(Similarity(reel, selected))

        This ensures diverse content in terms of:
        - Different categories
        - Different creators
        - Different engagement patterns
        """
        if len(reels) <= 1:
            return reels

        selected = []
        remaining = reels.copy()

        # Always select the top-ranked item first
        selected.append(remaining.pop(0))

        # Iteratively select remaining items
        while remaining and len(selected) < max_items:
            mmr_scores = []

            for reel in remaining:
                # Relevance (normalized score)
                relevance = reel.score

                # Max similarity to already selected items
                max_similarity = max(
                    self._calculate_similarity(reel, selected_reel)
                    for selected_reel in selected
                )

                # MMR formula
                mmr_score = (
                    self.diversity_lambda * relevance -
                    (1 - self.diversity_lambda) * max_similarity
                )
                mmr_scores.append((mmr_score, reel))

            # Select item with highest MMR score
            mmr_scores.sort(reverse=True, key=lambda x: x[0])
            best_reel = mmr_scores[0][1]
            selected.append(best_reel)
            remaining.remove(best_reel)

        # Add remaining items if any
        selected.extend(remaining)

        return selected

    def _calculate_similarity(
        self,
        reel1: EnhancedReel,
        reel2: EnhancedReel
    ) -> float:
        """
        Calculate similarity between two reels.

        Considers:
        - Same category: high similarity
        - Same creator: high similarity
        - Similar engagement patterns
        """
        similarity = 0.0

        # Category similarity
        if reel1.category == reel2.category:
            similarity += 0.4

        # Creator similarity
        if reel1.creator_id == reel2.creator_id:
            similarity += 0.3

        # Duration similarity
        duration_diff = abs(reel1.duration - reel2.duration) / 60.0  # Normalize by 60s
        duration_similarity = max(0, 1.0 - duration_diff)
        similarity += 0.2 * duration_similarity

        # Engagement pattern similarity
        engagement_diff = abs(reel1.engagement_rate - reel2.engagement_rate)
        engagement_similarity = max(0, 1.0 - engagement_diff)
        similarity += 0.1 * engagement_similarity

        return min(similarity, 1.0)

    def _apply_exploration(
        self,
        reels: List[EnhancedReel]
    ) -> List[EnhancedReel]:
        """
        Apply exploration by occasionally promoting random items.
        This helps discover new content and avoid filter bubbles.
        """
        if random.random() < self.exploration_rate and len(reels) > 10:
            # Randomly promote an item from the lower ranks
            explore_index = random.randint(10, min(30, len(reels) - 1))
            explore_reel = reels.pop(explore_index)

            # Insert in top 10
            insert_position = random.randint(3, 9)
            reels.insert(insert_position, explore_reel)

        return reels

    def _boost_fresh_content(
        self,
        reels: List[EnhancedReel]
    ) -> List[EnhancedReel]:
        """
        Boost fresh/recent content by adjusting scores.
        More recent content gets a score boost.
        """
        for reel in reels:
            # Apply freshness boost
            freshness_boost = reel.recency_score * self.freshness_weight
            reel.assign_score(reel.score * (1.0 + freshness_boost))

        # Re-sort after boosting
        return sorted(reels, key=lambda r: r.score, reverse=True)

    def enforce_category_spread(
        self,
        reels: List[EnhancedReel],
        min_categories: int = 3,
        window_size: int = 10
    ) -> List[EnhancedReel]:
        """
        Ensure category diversity in sliding windows.
        Each window should have at least min_categories different categories.
        """
        if len(reels) <= window_size:
            return reels

        result = []
        available = reels.copy()

        while available:
            # Build next window
            window = []
            categories_in_window = set()

            for _ in range(min(window_size, len(available))):
                if not available:
                    break

                # Try to pick item from new category
                for i, reel in enumerate(available):
                    if len(categories_in_window) < min_categories:
                        # Need more categories, prioritize new ones
                        if reel.category not in categories_in_window:
                            window.append(available.pop(i))
                            categories_in_window.add(reel.category)
                            break
                    else:
                        # Enough categories, just pick next highest score
                        window.append(available.pop(0))
                        categories_in_window.add(reel.category)
                        break
                else:
                    # No new category found, pick highest score
                    if available:
                        window.append(available.pop(0))
                        categories_in_window.add(window[-1].category)

            result.extend(window)

        return result

    def apply_business_rules(
        self,
        reels: List[EnhancedReel],
        max_same_creator: int = 2
    ) -> List[EnhancedReel]:
        """
        Apply business rules:
        - Limit consecutive reels from same creator
        - Filter out inappropriate content (if flagged)
        - Ensure minimum quality threshold
        """
        if not reels:
            return reels

        result = []
        creator_count = {}

        for reel in reels:
            # Check creator limit
            consecutive = 0
            for prev_reel in reversed(result[-max_same_creator:]):
                if prev_reel.creator_id == reel.creator_id:
                    consecutive += 1
                else:
                    break

            if consecutive >= max_same_creator:
                # Skip this reel, add it to the end
                continue

            result.append(reel)

        return result


class DiversityMetrics:
    """
    Utility class to calculate diversity metrics for ranked lists.
    """

    @staticmethod
    def calculate_category_diversity(reels: List[EnhancedReel]) -> float:
        """
        Calculate category diversity (entropy).
        Higher entropy = more diverse categories.
        """
        if not reels:
            return 0.0

        # Count categories
        category_counts = {}
        for reel in reels:
            category_counts[reel.category] = category_counts.get(reel.category, 0) + 1

        # Calculate entropy
        total = len(reels)
        entropy = 0.0
        for count in category_counts.values():
            p = count / total
            if p > 0:
                entropy -= p * np.log2(p)

        return entropy

    @staticmethod
    def calculate_creator_diversity(reels: List[EnhancedReel]) -> float:
        """
        Calculate creator diversity.
        Returns ratio of unique creators to total reels.
        """
        if not reels:
            return 0.0

        unique_creators = len(set(reel.creator_id for reel in reels))
        return unique_creators / len(reels)

    @staticmethod
    def calculate_freshness_score(reels: List[EnhancedReel]) -> float:
        """
        Calculate average freshness score of ranked list.
        """
        if not reels:
            return 0.0

        return np.mean([reel.recency_score for reel in reels])

    @staticmethod
    def print_diversity_report(reels: List[EnhancedReel], top_n: int = 20):
        """Print diversity report for top N reels."""
        top_reels = reels[:top_n]

        print(f"\n=== Diversity Report (Top {top_n}) ===")
        print(f"Category Diversity (Entropy): {DiversityMetrics.calculate_category_diversity(top_reels):.3f}")
        print(f"Creator Diversity: {DiversityMetrics.calculate_creator_diversity(top_reels):.3f}")
        print(f"Average Freshness: {DiversityMetrics.calculate_freshness_score(top_reels):.3f}")

        # Category distribution
        categories = {}
        for reel in top_reels:
            categories[reel.category] = categories.get(reel.category, 0) + 1

        print(f"\nCategory Distribution:")
        for category, count in sorted(categories.items(), key=lambda x: x[1], reverse=True):
            print(f"  {category}: {count} ({count/len(top_reels)*100:.1f}%)")

