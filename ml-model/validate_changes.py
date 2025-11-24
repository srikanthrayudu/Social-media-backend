#!/usr/bin/env python3
"""
Validation script to verify ML Model changes are correct.
Tests the data structures without starting the server.
"""

import sys
from typing import Dict, Any


def validate_reel_dto():
    """Validate ReelDTO has all required fields."""
    print("✓ Validating ReelDTO...")
    try:
        from presentation.dtos.api_dtos import ReelDTO

        # Test with all fields
        test_data = {
            "id": "123",
            "title": "Test Reel",
            "description": "Test description",
            "creatorId": "user456",
            "views": 1000,
            "likes": 100,
            "watchTime": 45.5,
            "shares": 10,
            "category": "Tech",
            "score": 0.95,
            "mediaUrl": "https://example.com/video.mp4",
            "thumbnailUrl": "https://example.com/thumb.jpg"
        }

        reel_dto = ReelDTO(**test_data)

        # Validate all fields
        assert reel_dto.id == "123"
        assert reel_dto.title == "Test Reel"
        assert reel_dto.description == "Test description"
        assert reel_dto.creatorId == "user456"
        assert reel_dto.views == 1000
        assert reel_dto.likes == 100
        assert reel_dto.watchTime == 45.5
        assert reel_dto.shares == 10
        assert reel_dto.category == "Tech"
        assert reel_dto.score == 0.95
        assert reel_dto.mediaUrl == "https://example.com/video.mp4"
        assert reel_dto.thumbnailUrl == "https://example.com/thumb.jpg"

        print("  ✓ All fields present and validated")

        # Test with minimal fields (new fields are optional)
        minimal_data = {
            "id": "456",
            "title": "Minimal Reel",
            "views": 500,
            "likes": 50,
            "watchTime": 30.0,
            "shares": 5,
            "category": "Music"
        }

        minimal_reel = ReelDTO(**minimal_data)
        assert minimal_reel.description is None
        assert minimal_reel.creatorId is None
        assert minimal_reel.mediaUrl is None
        assert minimal_reel.thumbnailUrl is None

        print("  ✓ Optional fields work correctly (backward compatible)")

        return True
    except Exception as e:
        print(f"  ✗ Error: {e}")
        return False


def validate_reel_domain():
    """Validate Reel domain entity."""
    print("\n✓ Validating Reel domain entity...")
    try:
        from domain.entities.reel import Reel

        # Test with all fields
        reel = Reel(
            id="123",
            title="Test Reel",
            views=1000,
            likes=100,
            watch_time=45.5,
            shares=10,
            category="Tech",
            score=0.95,
            description="Test description",
            creator_id="user456",
            media_url="https://example.com/video.mp4",
            thumbnail_url="https://example.com/thumb.jpg"
        )

        assert reel.id == "123"
        assert reel.title == "Test Reel"
        assert reel.description == "Test description"
        assert reel.creator_id == "user456"
        assert reel.media_url == "https://example.com/video.mp4"
        assert reel.thumbnail_url == "https://example.com/thumb.jpg"

        print("  ✓ All fields present and validated")

        # Test domain invariants
        assert reel.views >= 0
        assert reel.likes >= 0
        assert reel.watch_time >= 0
        assert reel.shares >= 0

        print("  ✓ Domain invariants validated")

        return True
    except Exception as e:
        print(f"  ✗ Error: {e}")
        return False


def validate_mappers():
    """Validate DTO to Domain mappers."""
    print("\n✓ Validating Mappers...")
    try:
        from presentation.dtos.api_dtos import ReelDTO
        from presentation.mappers.dto_mappers import ReelMapper

        # Create a DTO with all fields
        dto = ReelDTO(
            id="123",
            title="Test Reel",
            description="Test description",
            creatorId="user456",
            views=1000,
            likes=100,
            watchTime=45.5,
            shares=10,
            category="Tech",
            score=0.95,
            mediaUrl="https://example.com/video.mp4",
            thumbnailUrl="https://example.com/thumb.jpg"
        )

        # Convert to domain
        domain = ReelMapper.to_domain(dto)

        assert domain.id == "123"
        assert domain.title == "Test Reel"
        assert domain.description == "Test description"
        assert domain.creator_id == "user456"
        assert domain.media_url == "https://example.com/video.mp4"
        assert domain.thumbnail_url == "https://example.com/thumb.jpg"

        print("  ✓ DTO → Domain mapping works")

        # Convert back to DTO
        dto_back = ReelMapper.to_dto(domain)

        assert dto_back.id == dto.id
        assert dto_back.title == dto.title
        assert dto_back.description == dto.description
        assert dto_back.creatorId == dto.creatorId
        assert dto_back.mediaUrl == dto.mediaUrl
        assert dto_back.thumbnailUrl == dto.thumbnailUrl

        print("  ✓ Domain → DTO mapping works")

        # Test round-trip conversion
        assert dto_back.dict() == dto.dict()

        print("  ✓ Round-trip conversion preserves all data")

        return True
    except Exception as e:
        print(f"  ✗ Error: {e}")
        import traceback
        traceback.print_exc()
        return False


def validate_enhanced_reel():
    """Validate EnhancedReel domain entity."""
    print("\n✓ Validating EnhancedReel domain entity...")
    try:
        from domain.entities.enhanced_reel import EnhancedReel
        from datetime import datetime

        # Test with new fields
        reel = EnhancedReel(
            id="123",
            views=1000,
            likes=100,
            watch_time=45.5,
            shares=10,
            created_at=datetime.now(),
            duration=60.0,
            category="Tech",
            creator_id="user456",
            media_url="https://example.com/video.mp4",
            thumbnail_url="https://example.com/thumb.jpg",
            title="Test Reel",
            description="Test description"
        )

        assert reel.media_url == "https://example.com/video.mp4"
        assert reel.thumbnail_url == "https://example.com/thumb.jpg"

        print("  ✓ New fields present in EnhancedReel")

        return True
    except Exception as e:
        print(f"  ✗ Error: {e}")
        return False


def main():
    """Run all validations."""
    print("=" * 60)
    print("ML Model Synchronization Validation")
    print("=" * 60)

    results = []

    results.append(("ReelDTO", validate_reel_dto()))
    results.append(("Reel Domain", validate_reel_domain()))
    results.append(("Mappers", validate_mappers()))
    results.append(("EnhancedReel", validate_enhanced_reel()))

    print("\n" + "=" * 60)
    print("VALIDATION SUMMARY")
    print("=" * 60)

    all_passed = True
    for name, passed in results:
        status = "✓ PASS" if passed else "✗ FAIL"
        print(f"{status}: {name}")
        if not passed:
            all_passed = False

    print("=" * 60)

    if all_passed:
        print("\n🎉 All validations passed!")
        print("✓ ML Model is synchronized with Feed Service")
        print("✓ All fields are properly mapped")
        print("✓ Backward compatibility maintained")
        return 0
    else:
        print("\n❌ Some validations failed!")
        print("Please check the errors above and fix them.")
        return 1


if __name__ == "__main__":
    sys.exit(main())

