#!/usr/bin/env python3
"""
Test Script: Fetch Reels through API Gateway to Feed Service
Tests the complete flow with demo credentials
"""

import requests
import json
import sys
from datetime import datetime

# Colors for terminal output
class Colors:
    GREEN = '\033[0;32m'
    YELLOW = '\033[1;33m'
    RED = '\033[0;31m'
    BLUE = '\033[0;34m'
    CYAN = '\033[0;36m'
    NC = '\033[0m'

def print_header(text):
    print(f"\n{Colors.BLUE}{'='*60}{Colors.NC}")
    print(f"{Colors.BLUE}{text:^60}{Colors.NC}")
    print(f"{Colors.BLUE}{'='*60}{Colors.NC}\n")

def print_step(step, text):
    print(f"\n{Colors.CYAN}Step {step}: {text}{Colors.NC}")
    print("━" * 60)

def print_success(text):
    print(f"{Colors.GREEN}✓ {text}{Colors.NC}")

def print_error(text):
    print(f"{Colors.RED}✗ {text}{Colors.NC}")

def print_warning(text):
    print(f"{Colors.YELLOW}⚠ {text}{Colors.NC}")

# Configuration
API_GATEWAY_URL = "http://localhost:8080"
AUTH_SERVICE_URL = "http://localhost:8084"
FEED_SERVICE_URL = "http://localhost:8083"
DEMO_USERNAME = "demotest"
DEMO_PASSWORD = "Demo@test1"

print_header("Test: Fetch Reels via API Gateway → Feed Service")

# Step 1: Check service health
print_step(1, "Checking Service Health")

def check_service(name, url):
    try:
        response = requests.get(f"{url}/actuator/health", timeout=5)
        if response.status_code == 200:
            print_success(f"{name} is UP")
            return True
        else:
            print_error(f"{name} is DOWN (Status: {response.status_code})")
            return False
    except requests.exceptions.RequestException as e:
        print_error(f"{name} is DOWN (Error: {str(e)})")
        return False

services_ok = True
services_ok &= check_service("API Gateway", API_GATEWAY_URL)
services_ok &= check_service("Auth Service", AUTH_SERVICE_URL)
services_ok &= check_service("Feed Service", FEED_SERVICE_URL)

if not services_ok:
    print_error("\nSome services are not running!")
    print("\nPlease start the services first using:")
    print("  docker-compose up -d")
    print("  or")
    print("  podman-compose up -d")
    sys.exit(1)

# Step 2: Login with demo credentials
print_step(2, "Authenticating with Demo Credentials")
print(f"  Username: {DEMO_USERNAME}")
print(f"  Password: {DEMO_PASSWORD}")

try:
    login_response = requests.post(
        f"{API_GATEWAY_URL}/api/v1/auth/login",
        json={"username": DEMO_USERNAME, "password": DEMO_PASSWORD},
        headers={"Content-Type": "application/json"},
        timeout=10
    )

    if login_response.status_code == 200:
        print_success("Login successful!")
        login_data = login_response.json()
        token = login_data.get("token")
        user_id = login_data.get("userId")

        print(f"  Token: {token[:20]}...")
        print(f"  User ID: {user_id}")
    else:
        print_error(f"Login failed! HTTP {login_response.status_code}")
        print(f"\nResponse: {login_response.text}")
        sys.exit(1)

except requests.exceptions.RequestException as e:
    print_error(f"Login request failed: {str(e)}")
    sys.exit(1)

# Step 3: Fetch reels through API Gateway
print_step(3, "Fetching Reels through API Gateway")
print(f"  Endpoint: GET {API_GATEWAY_URL}/api/v1/feed")
print(f"  User ID: {user_id}")
print(f"  Count: 10")

try:
    reels_response = requests.get(
        f"{API_GATEWAY_URL}/api/v1/feed",
        params={"userId": user_id, "count": 10},
        headers={
            "Authorization": f"Bearer {token}",
            "Accept": "application/json"
        },
        timeout=10
    )

    if reels_response.status_code == 200:
        print_success(f"Reels fetched successfully! HTTP {reels_response.status_code}")
        reels_data = reels_response.json()
        reel_count = len(reels_data) if isinstance(reels_data, list) else 0

        print(f"\n{Colors.GREEN}{'='*60}{Colors.NC}")
        print(f"{Colors.GREEN}  Successfully retrieved {reel_count} reels{Colors.NC}")
        print(f"{Colors.GREEN}{'='*60}{Colors.NC}\n")

        # Display sample reels
        print("Sample Reels:")
        print(json.dumps(reels_data[:3] if isinstance(reels_data, list) else reels_data, indent=2)[:500])

        # Save full response
        with open("reels-response.json", "w") as f:
            json.dump(reels_data, f, indent=2)
        print_success("\nFull response saved to: reels-response.json")

    elif reels_response.status_code == 404:
        print_warning(f"No reels found or endpoint not available (HTTP 404)")
        print("\nThis could mean:")
        print("  1. No reels exist in the database yet")
        print("  2. The feed service routing is not configured")
        print(f"\nResponse: {reels_response.text}")

    elif reels_response.status_code == 403:
        print_error(f"Access denied! HTTP 403")
        print(f"\nResponse: {reels_response.text}")
        print("\nThis could mean:")
        print("  1. Token is invalid or expired")
        print("  2. User does not have permission to access this endpoint")
        print("  3. Security configuration issue")

    else:
        print_error(f"Request failed! HTTP {reels_response.status_code}")
        print(f"\nResponse: {reels_response.text}")

except requests.exceptions.RequestException as e:
    print_error(f"Request failed: {str(e)}")

# Step 4: Test direct access to Feed Service
print_step(4, "Testing Direct Feed Service Access (for comparison)")
print(f"  Endpoint: GET {FEED_SERVICE_URL}/v1/feed")

try:
    direct_response = requests.get(
        f"{FEED_SERVICE_URL}/v1/feed",
        params={"userId": user_id, "count": 10},
        headers={"Accept": "application/json"},
        timeout=10
    )

    if direct_response.status_code == 200:
        direct_data = direct_response.json()
        reel_count = len(direct_data) if isinstance(direct_data, list) else 0
        print_success(f"Direct access successful! Retrieved {reel_count} reels (HTTP {direct_response.status_code})")
    elif direct_response.status_code == 404:
        print_warning(f"No reels found (HTTP 404)")
    else:
        print_warning(f"Direct access returned HTTP {direct_response.status_code}")
        print(f"Response: {direct_response.text[:200]}")

except requests.exceptions.RequestException as e:
    print_warning(f"Direct access failed: {str(e)}")

# Step 5: Check database for reels
print_step(5, "Checking Reels in Database")

import subprocess

try:
    # Try podman first, then docker
    container_cmd = "podman"
    result = subprocess.run(["which", "podman"], capture_output=True)
    if result.returncode != 0:
        container_cmd = "docker"

    # Count videos in media database
    count_result = subprocess.run(
        [container_cmd, "exec", "postgres-media", "psql", "-U", "postgres", "-d", "mediadb", "-t", "-c",
         "SELECT COUNT(*) FROM media WHERE media_type = 'VIDEO';"],
        capture_output=True,
        text=True,
        timeout=5
    )

    if count_result.returncode == 0:
        reel_count = int(count_result.stdout.strip())
        if reel_count > 0:
            print_success(f"Found {reel_count} videos in media database")

            # Get sample reel info
            print("\nSample reels from database:")
            sample_result = subprocess.run(
                [container_cmd, "exec", "postgres-media", "psql", "-U", "postgres", "-d", "mediadb", "-c",
                 "SELECT media_id, user_id, title, media_type, created_at FROM media WHERE media_type = 'VIDEO' LIMIT 5;"],
                capture_output=True,
                text=True,
                timeout=5
            )
            print(sample_result.stdout)
        else:
            print_warning("No videos/reels found in database")
            print("\nTo populate the database with reels, you can:")
            print("  1. Use the content generator: cd content-generator-testing && ./run-200-reels.sh")
            print("  2. Upload reels via API: POST /api/v1/media/upload")
    else:
        print_warning("Could not query database")

except Exception as e:
    print_warning(f"Could not check database: {str(e)}")

# Summary
print_header("Test Summary")
print("✓ Services Health: OK")
print("✓ Authentication: Successful")
print(f"✓ API Gateway → Feed Service: Check output above")
print("\nTest completed!")

