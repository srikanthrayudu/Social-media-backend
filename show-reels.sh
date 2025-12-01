#!/bin/bash

# ============================================================================
# Display Fetched Reels
# ============================================================================
# This script displays reels from the saved JSON file in a readable format
# Usage: ./show-reels.sh [json-file]
# ============================================================================

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m'

# Get JSON file
JSON_FILE="${1:-$(ls -t test-results/feed_response_*.json 2>/dev/null | head -1)}"

if [ -z "$JSON_FILE" ] || [ ! -f "$JSON_FILE" ]; then
    echo -e "${RED}Error: No JSON file found${NC}"
    echo ""
    echo "Usage: $0 [json-file]"
    echo ""
    echo "Or run the test first:"
    echo "  ./test-feed-reels-comprehensive.sh"
    exit 1
fi

echo ""
echo -e "${BLUE}╔══════════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║                    FETCHED REELS DISPLAY                         ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════════════════════════════╝${NC}"
echo ""
echo -e "${CYAN}Reading from: $JSON_FILE${NC}"
echo ""

python3 << 'EOF' "$JSON_FILE"
import json
import sys
from datetime import datetime

def format_number(num):
    """Format number with K/M suffix"""
    if num >= 1000000:
        return f"{num/1000000:.1f}M"
    elif num >= 1000:
        return f"{num/1000:.1f}K"
    return str(num)

def format_date(date_str):
    """Format ISO date to readable format"""
    try:
        dt = datetime.fromisoformat(date_str.replace('Z', '+00:00'))
        return dt.strftime('%Y-%m-%d %H:%M:%S')
    except:
        return date_str

try:
    with open(sys.argv[1], 'r') as f:
        reels = json.load(f)

    if not isinstance(reels, list):
        print("  ❌ ERROR: Invalid response format")
        sys.exit(1)

    if len(reels) == 0:
        print("  ⚠️  No reels found in the response")
        sys.exit(0)

    print(f"  📊 Total Reels Fetched: {len(reels)}")
    print("")
    print("  " + "="*80)

    # Display each reel
    for idx, reel in enumerate(reels, 1):
        print(f"\n  [{idx}] 🎬 Reel ID: {reel.get('id', 'N/A')}")
        print(f"      ├─ 📝 Title: {reel.get('title', 'N/A')}")
        print(f"      ├─ 👤 Creator: {reel.get('creatorUsername', 'N/A')} (ID: {reel.get('creatorId', 'N/A')})")

        if reel.get('description'):
            desc = reel.get('description', '')
            if len(desc) > 60:
                desc = desc[:60] + "..."
            print(f"      ├─ 📄 Description: {desc}")

        print(f"      ├─ 📁 Category: {reel.get('category', 'N/A')}")

        # Stats
        views = format_number(reel.get('viewCount', 0))
        likes = format_number(reel.get('likeCount', 0))
        comments = format_number(reel.get('commentCount', 0))
        shares = format_number(reel.get('shareCount', 0))
        print(f"      ├─ 📊 Stats: 👁 {views} views | ❤️ {likes} likes | 💬 {comments} comments | 🔄 {shares} shares")

        # Engagement rate
        if reel.get('viewCount', 0) > 0:
            engagement = ((reel.get('likeCount', 0) + reel.get('commentCount', 0)) / reel.get('viewCount', 1)) * 100
            print(f"      ├─ 📈 Engagement: {engagement:.2f}%")

        # Hashtags
        if reel.get('hashtags'):
            hashtags = reel.get('hashtags', [])
            if isinstance(hashtags, list) and hashtags:
                hashtag_str = ' '.join([f"#{tag}" for tag in hashtags[:5]])
                print(f"      ├─ 🏷️  Hashtags: {hashtag_str}")

        # Tags
        if reel.get('tags'):
            tags = reel.get('tags', [])
            if isinstance(tags, list) and tags:
                tag_str = ', '.join(tags[:3])
                print(f"      ├─ 🔖 Tags: {tag_str}")

        # Location
        if reel.get('location'):
            print(f"      ├─ 📍 Location: {reel.get('location')}")

        # Language
        if reel.get('language'):
            print(f"      ├─ 🌐 Language: {reel.get('language')}")

        # Visibility
        if reel.get('visibility'):
            visibility_icon = "🔓" if reel.get('visibility') == 'PUBLIC' else "🔒"
            print(f"      ├─ {visibility_icon} Visibility: {reel.get('visibility')}")

        # URLs
        if reel.get('videoUrl'):
            video_url = reel.get('videoUrl', '')
            if len(video_url) > 50:
                video_url = video_url[:50] + "..."
            print(f"      ├─ 🎥 Video: {video_url}")

        if reel.get('thumbnailUrl'):
            thumb_url = reel.get('thumbnailUrl', '')
            if len(thumb_url) > 50:
                thumb_url = thumb_url[:50] + "..."
            print(f"      ├─ 🖼️  Thumbnail: {thumb_url}")

        # Timestamps
        if reel.get('createdAt'):
            print(f"      ├─ 🕒 Created: {format_date(reel.get('createdAt', 'N/A'))}")

        if reel.get('updatedAt'):
            print(f"      └─ 🔄 Updated: {format_date(reel.get('updatedAt', 'N/A'))}")

        if idx < len(reels):
            print(f"      {'-'*76}")

    print("")
    print("  " + "="*80)
    print("")

    # Summary statistics
    print("  📊 SUMMARY STATISTICS")
    print("  " + "-"*80)

    total_views = sum(r.get('viewCount', 0) for r in reels)
    total_likes = sum(r.get('likeCount', 0) for r in reels)
    total_comments = sum(r.get('commentCount', 0) for r in reels)
    total_shares = sum(r.get('shareCount', 0) for r in reels)

    print(f"      Total Reels:    {len(reels)}")
    print(f"      Total Views:    {format_number(total_views)}")
    print(f"      Total Likes:    {format_number(total_likes)}")
    print(f"      Total Comments: {format_number(total_comments)}")
    print(f"      Total Shares:   {format_number(total_shares)}")
    print(f"      Avg Views/Reel: {format_number(total_views // len(reels) if reels else 0)}")

    if total_views > 0:
        overall_engagement = ((total_likes + total_comments) / total_views) * 100
        print(f"      Engagement Rate: {overall_engagement:.2f}%")
    print("")

    # Category breakdown
    categories = {}
    for reel in reels:
        cat = reel.get('category', 'Unknown')
        categories[cat] = categories.get(cat, 0) + 1

    if categories:
        print("  📁 CATEGORY BREAKDOWN")
        print("  " + "-"*80)
        for cat, count in sorted(categories.items(), key=lambda x: x[1], reverse=True):
            percentage = (count / len(reels)) * 100
            bar_length = int(percentage / 5)
            bar = "█" * bar_length
            print(f"      {cat:15s} {bar} {count:3d} reels ({percentage:5.1f}%)")
        print("")

    # Creator breakdown
    creators = {}
    for reel in reels:
        creator = reel.get('creatorUsername', 'Unknown')
        creators[creator] = creators.get(creator, 0) + 1

    if creators and len(creators) > 1:
        print("  👤 TOP CREATORS")
        print("  " + "-"*80)
        top_creators = sorted(creators.items(), key=lambda x: x[1], reverse=True)[:10]
        for rank, (creator, count) in enumerate(top_creators, 1):
            percentage = (count / len(reels)) * 100
            print(f"      #{rank:2d} {creator:20s} {count:3d} reels ({percentage:5.1f}%)")
        print("")

    # Language breakdown
    languages = {}
    for reel in reels:
        lang = reel.get('language', 'Unknown')
        if lang and lang != 'Unknown':
            languages[lang] = languages.get(lang, 0) + 1

    if languages:
        print("  🌐 LANGUAGE DISTRIBUTION")
        print("  " + "-"*80)
        for lang, count in sorted(languages.items(), key=lambda x: x[1], reverse=True):
            percentage = (count / len(reels)) * 100
            print(f"      {lang:10s} {count:3d} reels ({percentage:5.1f}%)")
        print("")

    # Most popular reels (by views)
    popular = sorted(reels, key=lambda x: x.get('viewCount', 0), reverse=True)[:5]
    if popular:
        print("  🔥 TOP 5 MOST VIEWED REELS")
        print("  " + "-"*80)
        for rank, reel in enumerate(popular, 1):
            views = format_number(reel.get('viewCount', 0))
            print(f"      #{rank} \"{reel.get('title', 'N/A')[:40]}\" - {views} views")
            print(f"         by {reel.get('creatorUsername', 'N/A')}")
        print("")

    # Most liked reels
    liked = sorted(reels, key=lambda x: x.get('likeCount', 0), reverse=True)[:5]
    if liked:
        print("  ❤️  TOP 5 MOST LIKED REELS")
        print("  " + "-"*80)
        for rank, reel in enumerate(liked, 1):
            likes = format_number(reel.get('likeCount', 0))
            print(f"      #{rank} \"{reel.get('title', 'N/A')[:40]}\" - {likes} likes")
            print(f"         by {reel.get('creatorUsername', 'N/A')}")
        print("")

except FileNotFoundError:
    print(f"  ❌ ERROR: File not found: {sys.argv[1]}")
    sys.exit(1)
except json.JSONDecodeError as e:
    print(f"  ❌ ERROR: Invalid JSON format: {str(e)}")
    sys.exit(1)
except Exception as e:
    print(f"  ❌ ERROR: {str(e)}")
    import traceback
    traceback.print_exc()
    sys.exit(1)
EOF

echo ""
echo -e "${GREEN}✅ Display complete${NC}"
echo ""

