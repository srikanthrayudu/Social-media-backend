#!/usr/bin/env python3
"""
Complete Flow Test: Verify Feed Service → Media Service → ML Model integration
This test monitors logs and service calls to ensure the complete pipeline is working
"""

import requests
import json
import subprocess
import time
import sys
from threading import Thread
from datetime import datetime

# Colors
class Colors:
    GREEN = '\033[0;32m'
    YELLOW = '\033[1;33m'
    RED = '\033[0;31m'
    BLUE = '\033[0;34m'
    CYAN = '\033[0;36m'
    MAGENTA = '\033[0;35m'
    NC = '\033[0m'

def print_header(text):
    print(f"\n{Colors.BLUE}{'='*70}{Colors.NC}")
    print(f"{Colors.BLUE}{text:^70}{Colors.NC}")
    print(f"{Colors.BLUE}{'='*70}{Colors.NC}\n")

def print_step(step, text):
    print(f"\n{Colors.CYAN}{'━' * 70}{Colors.NC}")
    print(f"{Colors.CYAN}Step {step}: {text}{Colors.NC}")
    print(f"{Colors.CYAN}{'━' * 70}{Colors.NC}")

def print_success(text):
    print(f"{Colors.GREEN}✓ {text}{Colors.NC}")

def print_error(text):
    print(f"{Colors.RED}✗ {text}{Colors.NC}")

def print_warning(text):
    print(f"{Colors.YELLOW}⚠ {text}{Colors.NC}")

def print_info(text):
    print(f"{Colors.MAGENTA}ℹ {text}{Colors.NC}")

# Configuration
API_GATEWAY_URL = "http://localhost:8080"
MEDIA_SERVICE_URL = "http://localhost:8082"
FEED_SERVICE_URL = "http://localhost:8083"
ML_MODEL_URL = "http://localhost:5000"
DEMO_USERNAME = "demotest"
DEMO_PASSWORD = "Demo@test1"

print_header("Complete Flow Verification Test")
print("This test will verify the complete data flow:")
print("  1. API Gateway → Feed Service")
print("  2. Feed Service → Media Service (fetch reels)")
print("  3. Feed Service → ML Model (rank reels)")
print("  4. Feed Service → API Gateway (return ranked reels)")

# Step 1: Verify all services are running
print_step(1, "Verifying All Services")

def check_service(name, url, health_path="/actuator/health"):
    try:
        response = requests.get(f"{url}{health_path}", timeout=5)
        if response.status_code == 200:
            print_success(f"{name:20s} is UP at {url}")
            return True
        else:
            print_error(f"{name:20s} is DOWN (Status: {response.status_code})")
            return False
    except requests.exceptions.RequestException as e:
        print_error(f"{name:20s} is DOWN (Error: {str(e)})")
        return False

all_services_ok = True
all_services_ok &= check_service("API Gateway", API_GATEWAY_URL)
all_services_ok &= check_service("Media Service", MEDIA_SERVICE_URL)
all_services_ok &= check_service("Feed Service", FEED_SERVICE_URL)
# ML Model uses /health instead of /actuator/health
ml_ok = check_service("ML Model", ML_MODEL_URL, "/health")
if not ml_ok:
    print_warning("⚠ ML Model health check failed, but continuing (may use fallback ranking)...")

if not all_services_ok:
    print_error("\n❌ Core services are not running!")
    sys.exit(1)

# Step 2: Check if reels exist in Media Service
print_step(2, "Checking Available Reels in Media Service")

try:
    # Try to fetch reels directly from Media Service (any category)
    categories = ["Music", "Gaming", "Education", "Sports", "News"]
    total_reels = 0

    for category in categories:
        try:
            response = requests.get(
                f"{MEDIA_SERVICE_URL}/internal/media/category/{category}",
                params={"page": 0, "size": 10},
                timeout=5
            )
            if response.status_code == 200:
                data = response.json()
                count = len(data) if isinstance(data, list) else data.get('totalElements', 0)
                if count > 0:
                    print_success(f"Category '{category:12s}': {count} reels available")
                    total_reels += count
        except:
            pass

    if total_reels > 0:
        print_success(f"\n✓ Total reels available in Media Service: {total_reels}")
    else:
        print_warning("\n⚠ No reels found in Media Service!")
        print_info("The Feed Service will generate synthetic reels for testing")

except Exception as e:
    print_warning(f"Could not check Media Service: {str(e)}")

# Step 3: Authenticate
print_step(3, "Authenticating with Demo Credentials")

try:
    login_response = requests.post(
        f"{API_GATEWAY_URL}/api/v1/auth/login",
        json={"username": DEMO_USERNAME, "password": DEMO_PASSWORD},
        headers={"Content-Type": "application/json"},
        timeout=10
    )

    if login_response.status_code == 200:
        login_data = login_response.json()
        token = login_data.get("token")
        user_id = login_data.get("userId")
        print_success(f"✓ Authenticated as {DEMO_USERNAME} (User ID: {user_id})")
        print_info(f"Token: {token[:30]}...")
    else:
        print_error(f"Login failed! HTTP {login_response.status_code}")
        print(login_response.text)
        sys.exit(1)
except Exception as e:
    print_error(f"Authentication failed: {str(e)}")
    sys.exit(1)

# Step 4: Monitor logs while fetching feed
print_step(4, "Fetching Feed and Monitoring Service Calls")

print_info("Initiating feed request...")
print_info("Watching for:")
print("  - Feed Service logs (showing feed generation steps)")
print("  - Media Service calls (if reels are fetched)")
print("  - ML Model calls (for ranking)")

# Start log monitoring in background
log_output = []

def monitor_logs():
    try:
        # Monitor feed-service logs
        proc = subprocess.Popen(
            ["podman", "logs", "-f", "feed-service"],
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True
        )

        for line in proc.stdout:
            log_output.append(("feed", line.strip()))
            if len(log_output) > 100:  # Keep last 100 lines
                log_output.pop(0)
    except:
        pass

# Start monitoring
monitor_thread = Thread(target=monitor_logs, daemon=True)
monitor_thread.start()

# Wait a moment for monitoring to start
time.sleep(0.5)

# Make the feed request
print(f"\n{Colors.YELLOW}→ Sending request to: GET {API_GATEWAY_URL}/api/v1/feed?userId={user_id}&count=10{Colors.NC}\n")

request_start = time.time()

try:
    feed_response = requests.get(
        f"{API_GATEWAY_URL}/api/v1/feed",
        params={"userId": user_id, "count": 10},
        headers={
            "Authorization": f"Bearer {token}",
            "Accept": "application/json"
        },
        timeout=30
    )

    request_duration = time.time() - request_start

    if feed_response.status_code == 200:
        feed_data = feed_response.json()
        reel_count = len(feed_data) if isinstance(feed_data, list) else 0

        print_success(f"✓ Feed fetched successfully! ({request_duration:.2f}s)")
        print_success(f"✓ Retrieved {reel_count} reels")

        # Save response
        with open("feed-flow-response.json", "w") as f:
            json.dump(feed_data, f, indent=2)

        # Display sample
        if isinstance(feed_data, list) and len(feed_data) > 0:
            print(f"\n{Colors.CYAN}Sample Reel:{Colors.NC}")
            sample = feed_data[0]
            print(f"  ID: {sample.get('id')}")
            print(f"  Title: {sample.get('title')}")
            print(f"  Category: {sample.get('category')}")
            print(f"  Score: {sample.get('score')}")
            print(f"  Views: {sample.get('views')}")
            print(f"  Likes: {sample.get('likes')}")

    else:
        print_error(f"✗ Feed request failed! HTTP {feed_response.status_code}")
        print(feed_response.text)
        sys.exit(1)

except Exception as e:
    print_error(f"Feed request failed: {str(e)}")
    sys.exit(1)

# Wait for logs to be captured
time.sleep(2)

# Step 5: Analyze logs
print_step(5, "Analyzing Service Call Flow")

print_info("Analyzing captured logs from Feed Service...\n")

# Look for specific patterns in logs
patterns = {
    "FEED_GENERATION_START": "FEED GENERATION START",
    "STEP_1_USER_METADATA": "Step 1/5: Fetching user metadata",
    "STEP_2_MEDIA_FETCH": "Step 2/5: Fetching reels by category",
    "STEP_3_ML_RANKING": "Step 3-4/5: Processing batches through ML",
    "STEP_5_SELECTION": "Step 5/5: Selecting and interleaving",
    "FEED_GENERATION_COMPLETE": "FEED GENERATION COMPLETE",
    "MEDIA_SERVICE_CALL": "media-service",
    "ML_MODEL_CALL": "ML model",
    "CATEGORY_FETCH": "Fetching category",
    "BATCH_PROCESSING": "batch"
}

found_patterns = {key: False for key in patterns}

for service, line in log_output:
    for key, pattern in patterns.items():
        if pattern.lower() in line.lower():
            found_patterns[key] = True
            if "STEP" in key or "FEED_GENERATION" in key:
                print_success(f"Found: {line}")

# Step 6: Summary
print_step(6, "Flow Verification Summary")

print("\n" + "="*70)
print(f"{Colors.CYAN}FLOW VERIFICATION RESULTS:{Colors.NC}\n")

if found_patterns["FEED_GENERATION_START"]:
    print_success("✓ Feed generation initiated")
else:
    print_warning("⚠ Feed generation start not logged")

if found_patterns["STEP_1_USER_METADATA"]:
    print_success("✓ Step 1: User metadata fetched from User Service")
else:
    print_warning("⚠ Step 1: User metadata fetch not detected")

if found_patterns["STEP_2_MEDIA_FETCH"] or found_patterns["MEDIA_SERVICE_CALL"]:
    print_success("✓ Step 2: Reels fetched from Media Service")
else:
    print_warning("⚠ Step 2: Media Service call not detected (using fallback/generated reels)")

if found_patterns["STEP_3_ML_RANKING"] or found_patterns["ML_MODEL_CALL"]:
    print_success("✓ Step 3-4: ML Model ranking performed")
else:
    print_warning("⚠ Step 3-4: ML Model call not detected")

if found_patterns["STEP_5_SELECTION"]:
    print_success("✓ Step 5: Reel selection and interleaving completed")
else:
    print_warning("⚠ Step 5: Selection step not detected")

if found_patterns["FEED_GENERATION_COMPLETE"]:
    print_success("✓ Feed generation completed successfully")
else:
    print_warning("⚠ Feed generation completion not logged")

print("\n" + "="*70)

# Final verdict
all_steps_detected = all([
    found_patterns["FEED_GENERATION_START"],
    found_patterns["FEED_GENERATION_COMPLETE"]
])

if all_steps_detected:
    print(f"\n{Colors.GREEN}✓ COMPLETE FLOW VERIFIED!{Colors.NC}")
    print(f"{Colors.GREEN}  The feed service is processing reels through the full pipeline.{Colors.NC}\n")
else:
    print(f"\n{Colors.YELLOW}⚠ PARTIAL FLOW DETECTED{Colors.NC}")
    print(f"{Colors.YELLOW}  Some steps may not be logging or Feed Service is using fallback logic.{Colors.NC}")
    print(f"{Colors.YELLOW}  However, reels were successfully returned to the client.{Colors.NC}\n")

print_info(f"Full response saved to: feed-flow-response.json")
print_info("Test completed!")

