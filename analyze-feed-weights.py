#!/usr/bin/env python3
"""
Feed Category Weight Analysis Tool
Analyzes how well the fetched reels match user's category preferences
"""

import json
import sys
import requests
from collections import defaultdict
from datetime import datetime

# Configuration
API_GATEWAY = "http://localhost:8080"
USERNAME = "demotest"
PASSWORD = "Demo@test1"

# ANSI Colors
GREEN = '\033[0;32m'
YELLOW = '\033[1;33m'
RED = '\033[0;31m'
BLUE = '\033[0;34m'
CYAN = '\033[0;36m'
MAGENTA = '\033[0;35m'
NC = '\033[0m'

def print_header(text):
    print(f"\n{BLUE}{'='*80}{NC}")
    print(f"{BLUE}{text.center(80)}{NC}")
    print(f"{BLUE}{'='*80}{NC}\n")

def print_section(text):
    print(f"\n{CYAN}{'─'*80}{NC}")
    print(f"{CYAN}{text}{NC}")
    print(f"{CYAN}{'─'*80}{NC}")

def login():
    """Login and get JWT token"""
    print_section("🔐 Authenticating...")
    url = f"{API_GATEWAY}/api/v1/auth/login"
    payload = {"username": USERNAME, "password": PASSWORD}

    try:
        response = requests.post(url, json=payload, timeout=10)
        response.raise_for_status()
        data = response.json()
        token = data.get('token')
        user_id = data.get('userId')

        print(f"{GREEN}✓ Logged in successfully{NC}")
        print(f"  User ID: {user_id}")
        print(f"  Token: {token[:30]}...")
        return token, user_id
    except Exception as e:
        print(f"{RED}✗ Login failed: {e}{NC}")
        sys.exit(1)

def fetch_user_preferences(token, user_id):
    """Fetch user's category preferences/weights"""
    print_section("📊 Fetching User Preferences...")

    # Try to get from user service
    url = f"{API_GATEWAY}/api/v1/users/{user_id}/preferences"
    headers = {"Authorization": f"Bearer {token}"}

    try:
        response = requests.get(url, headers=headers, timeout=10)
        if response.status_code == 200:
            prefs = response.json()
            print(f"{GREEN}✓ User preferences fetched{NC}")
            return prefs.get('categoryWeights', {})
        else:
            print(f"{YELLOW}! No preferences found, using defaults{NC}")
            return get_default_weights()
    except Exception as e:
        print(f"{YELLOW}! Could not fetch preferences: {e}{NC}")
        return get_default_weights()

def get_default_weights():
    """Default category weights for demo user"""
    return {
        "Music": 2.0,
        "Gaming": 1.5,
        "Education": 1.8,
        "Sports": 1.2,
        "Comedy": 1.3,
        "News": 1.0,
        "Food": 1.1,
        "Travel": 1.4,
        "Fitness": 1.2,
        "Fashion": 1.0,
        "Art": 1.1,
        "Business": 1.0,
        "Lifestyle": 1.0,
        "Entertainment": 1.3,
        "Tech": 1.5
    }

def fetch_feed(token, user_id, count=20):
    """Fetch personalized feed"""
    print_section(f"🎬 Fetching Feed (count={count})...")
    url = f"{API_GATEWAY}/api/v1/feed"
    headers = {"Authorization": f"Bearer {token}"}
    params = {"userId": user_id, "count": count}

    try:
        start_time = datetime.now()
        response = requests.get(url, headers=headers, params=params, timeout=30)
        end_time = datetime.now()
        response.raise_for_status()

        reels = response.json()
        duration = (end_time - start_time).total_seconds()

        print(f"{GREEN}✓ Feed fetched successfully{NC}")
        print(f"  Reels: {len(reels)}")
        print(f"  Response time: {duration:.2f}s")
        return reels
    except Exception as e:
        print(f"{RED}✗ Failed to fetch feed: {e}{NC}")
        sys.exit(1)

def analyze_feed(reels, user_weights):
    """Analyze feed against user preferences"""
    print_header("📈 FEED ANALYSIS")

    # Count reels by category
    category_counts = defaultdict(int)
    category_scores = defaultdict(list)

    for reel in reels:
        cat = reel.get('category', 'Unknown')
        score = reel.get('score', 0)
        category_counts[cat] += 1
        category_scores[cat].append(score)

    total_reels = len(reels)

    # Calculate percentages
    category_percentages = {
        cat: (count / total_reels) * 100
        for cat, count in category_counts.items()
    }

    # Normalize user weights to percentages (expected distribution)
    total_weight = sum(user_weights.values())
    expected_percentages = {
        cat: (weight / total_weight) * 100
        for cat, weight in user_weights.items()
    }

    print_section("🎯 Category Distribution Comparison")
    print(f"\n{'Category':<15} {'Weight':<8} {'Expected %':<12} {'Actual %':<12} {'Actual Count':<14} {'Avg Score':<12} {'Match'}")
    print("─" * 100)

    all_categories = set(list(user_weights.keys()) + list(category_counts.keys()))

    total_error = 0
    perfect_matches = 0
    good_matches = 0
    poor_matches = 0

    for cat in sorted(all_categories):
        weight = user_weights.get(cat, 0)
        expected = expected_percentages.get(cat, 0)
        actual = category_percentages.get(cat, 0)
        count = category_counts.get(cat, 0)
        avg_score = sum(category_scores.get(cat, [0])) / len(category_scores.get(cat, [1])) if cat in category_scores else 0

        error = abs(expected - actual)
        total_error += error

        # Determine match quality
        if error < 5:
            match = f"{GREEN}✓ Perfect{NC}"
            perfect_matches += 1
        elif error < 15:
            match = f"{YELLOW}~ Good{NC}"
            good_matches += 1
        else:
            match = f"{RED}✗ Poor{NC}"
            poor_matches += 1

        color = GREEN if weight > 1.5 else YELLOW if weight > 1.0 else NC

        print(f"{color}{cat:<15}{NC} {weight:<8.1f} {expected:<12.1f} {actual:<12.1f} {count:<14} {avg_score:<12.2f} {match}")

    print("\n" + "─" * 100)

    # Summary statistics
    print_section("📊 Match Quality Summary")
    print(f"  {GREEN}Perfect Matches (<5% error):{NC}  {perfect_matches} categories")
    print(f"  {YELLOW}Good Matches (5-15% error):{NC}   {good_matches} categories")
    print(f"  {RED}Poor Matches (>15% error):{NC}   {poor_matches} categories")

    accuracy = max(0, 100 - (total_error / len(all_categories)))
    print(f"\n  {CYAN}Overall Accuracy Score:{NC} {accuracy:.2f}%")

    # Top categories analysis
    print_section("🏆 Top Categories Analysis")

    # Expected top 5
    top_expected = sorted(expected_percentages.items(), key=lambda x: x[1], reverse=True)[:5]
    print(f"\n{CYAN}Expected Top 5 (by user weights):{NC}")
    for i, (cat, pct) in enumerate(top_expected, 1):
        weight = user_weights.get(cat, 0)
        print(f"  {i}. {cat:<15} (weight: {weight:.1f}, expected: {pct:.1f}%)")

    # Actual top 5
    top_actual = sorted(category_percentages.items(), key=lambda x: x[1], reverse=True)[:5]
    print(f"\n{CYAN}Actual Top 5 (in feed):{NC}")
    for i, (cat, pct) in enumerate(top_actual, 1):
        count = category_counts.get(cat, 0)
        avg_score = sum(category_scores.get(cat, [0])) / len(category_scores.get(cat, [1])) if cat in category_scores else 0
        print(f"  {i}. {cat:<15} ({count} reels, {pct:.1f}%, avg score: {avg_score:.2f})")

    # Scoring analysis
    print_section("🎲 ML Scoring Analysis")

    all_scores = [reel.get('score', 0) for reel in reels]
    avg_score = sum(all_scores) / len(all_scores) if all_scores else 0
    max_score = max(all_scores) if all_scores else 0
    min_score = min(all_scores) if all_scores else 0

    print(f"\n  Average Score: {avg_score:.2f}")
    print(f"  Max Score:     {max_score:.2f}")
    print(f"  Min Score:     {min_score:.2f}")
    print(f"  Score Range:   {max_score - min_score:.2f}")

    # Score distribution by position
    print(f"\n{CYAN}Score Distribution Across Feed Positions:{NC}")
    positions = [0, 5, 10, 15] if len(reels) >= 16 else [0]
    for pos in positions:
        if pos < len(reels):
            score = reels[pos].get('score', 0)
            cat = reels[pos].get('category', 'Unknown')
            print(f"  Position {pos+1:2d}: Score {score:.2f} ({cat})")

    # Recommendations
    print_section("💡 Recommendations")

    if accuracy >= 80:
        print(f"{GREEN}✓ Excellent personalization! Feed matches user preferences very well.{NC}")
    elif accuracy >= 60:
        print(f"{YELLOW}~ Good personalization, but some categories are over/under-represented.{NC}")
    else:
        print(f"{RED}✗ Poor personalization. Consider adjusting ML model or category weights.{NC}")

    # Categories that need attention
    over_represented = [(cat, actual - expected_percentages.get(cat, 0))
                        for cat, actual in category_percentages.items()
                        if actual - expected_percentages.get(cat, 0) > 15]

    under_represented = [(cat, expected_percentages.get(cat, 0) - actual)
                         for cat, actual in category_percentages.items()
                         if expected_percentages.get(cat, 0) - actual > 15]

    if over_represented:
        print(f"\n{YELLOW}Over-represented categories:{NC}")
        for cat, diff in sorted(over_represented, key=lambda x: x[1], reverse=True):
            print(f"  • {cat}: +{diff:.1f}%")

    if under_represented:
        print(f"\n{RED}Under-represented categories:{NC}")
        for cat, diff in sorted(under_represented, key=lambda x: x[1], reverse=True):
            print(f"  • {cat}: -{diff:.1f}%")

    return {
        'accuracy': accuracy,
        'category_counts': dict(category_counts),
        'category_percentages': dict(category_percentages),
        'expected_percentages': dict(expected_percentages),
        'perfect_matches': perfect_matches,
        'good_matches': good_matches,
        'poor_matches': poor_matches,
        'avg_score': avg_score,
        'max_score': max_score,
        'min_score': min_score
    }

def main():
    print_header("🎯 FEED CATEGORY WEIGHT ANALYSIS")
    print(f"{CYAN}Analyzing feed personalization accuracy{NC}")
    print(f"{CYAN}Comparing user preferences vs actual feed distribution{NC}")

    # Step 1: Login
    token, user_id = login()

    # Step 2: Get user preferences
    user_weights = fetch_user_preferences(token, user_id)
    print_section("📋 User Category Weights")
    for cat, weight in sorted(user_weights.items(), key=lambda x: x[1], reverse=True):
        color = GREEN if weight > 1.5 else YELLOW if weight > 1.0 else NC
        print(f"  {color}{cat:<15}{NC} {weight:.2f}")

    # Step 3: Fetch feed
    reels = fetch_feed(token, user_id, count=20)

    # Step 4: Analyze
    analysis = analyze_feed(reels, user_weights)

    # Save analysis
    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    output_file = f"test-results/feed_analysis_{timestamp}.json"

    with open(output_file, 'w') as f:
        json.dump({
            'timestamp': timestamp,
            'user_id': user_id,
            'user_weights': user_weights,
            'reels_count': len(reels),
            'analysis': analysis,
            'reels': reels
        }, f, indent=2)

    print_section("💾 Results Saved")
    print(f"  Analysis saved to: {output_file}")

    print(f"\n{GREEN}{'='*80}{NC}")
    print(f"{GREEN}Analysis complete!{NC}")
    print(f"{GREEN}{'='*80}{NC}\n")

if __name__ == "__main__":
    main()

