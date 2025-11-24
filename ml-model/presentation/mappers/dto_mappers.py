"""
Mappers for converting between DTOs and Domain entities.
Implements the Anti-Corruption Layer pattern.
"""
from typing import List
from domain.entities import Reel
from domain.value_objects import RankingParameters
from presentation.dtos import ReelDTO, RankingParametersDTO


class ReelMapper:
    """Maps between ReelDTO and Reel domain entity."""

    @staticmethod
    def to_domain(dto: ReelDTO) -> Reel:
        """Convert DTO to domain entity."""
        return Reel(
            id=str(dto.id),
            title=dto.title,
            views=dto.views,
            likes=dto.likes,
            watch_time=dto.watchTime,
            shares=dto.shares,
            category=dto.category,
            score=dto.score if dto.score != 0.0 else None,
            description=dto.description,
            creator_id=dto.creatorId,
            media_url=dto.mediaUrl,
            thumbnail_url=dto.thumbnailUrl
        )

    @staticmethod
    def to_dto(domain: Reel) -> ReelDTO:
        """Convert domain entity to DTO."""
        return ReelDTO(
            id=domain.id,
            title=domain.title,
            views=domain.views,
            likes=domain.likes,
            watchTime=domain.watch_time,
            shares=domain.shares,
            category=domain.category,
            score=domain.score if domain.score is not None else 0.0,
            description=domain.description,
            creatorId=domain.creator_id,
            mediaUrl=domain.media_url,
            thumbnailUrl=domain.thumbnail_url
        )

    @staticmethod
    def to_domain_list(dtos: List[ReelDTO]) -> List[Reel]:
        """Convert list of DTOs to list of domain entities."""
        return [ReelMapper.to_domain(dto) for dto in dtos]

    @staticmethod
    def to_dto_list(domains: List[Reel]) -> List[ReelDTO]:
        """Convert list of domain entities to list of DTOs."""
        return [ReelMapper.to_dto(domain) for domain in domains]


class RankingParametersMapper:
    """Maps between RankingParametersDTO and RankingParameters value object."""

    @staticmethod
    def to_domain(dto: RankingParametersDTO) -> RankingParameters:
        """Convert DTO to value object."""
        return RankingParameters(
            views_weight=dto.wViews,
            likes_weight=dto.wLikes,
            watch_time_weight=dto.wWatchTime,
            shares_weight=dto.wShares
        )

