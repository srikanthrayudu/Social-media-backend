#!/bin/bash

# Social Graph Service API Test Script

BASE_URL="http://localhost:8086/api/v1/social-graph"

echo "=== Social Graph Service API Tests ==="
echo ""

# Test 1: Follow a user
echo "1. Testing: User A follows User B"
curl -X POST "$BASE_URL/follow" \
  -H "Content-Type: application/json" \
  -d '{
    "followerId": "alice",
    "followeeId": "bob"
  }' \
  -w "\nStatus: %{http_code}\n\n"

# Test 2: Another follow
echo "2. Testing: User A follows User C"
curl -X POST "$BASE_URL/follow" \
  -H "Content-Type: application/json" \
  -d '{
    "followerId": "alice",
    "followeeId": "charlie"
  }' \
  -w "\nStatus: %{http_code}\n\n"

# Test 3: User B follows User C (creating mutual connection)
echo "3. Testing: User B follows User C"
curl -X POST "$BASE_URL/follow" \
  -H "Content-Type: application/json" \
  -d '{
    "followerId": "bob",
    "followeeId": "charlie"
  }' \
  -w "\nStatus: %{http_code}\n\n"

# Test 4: User C follows User A (mutual followers)
echo "4. Testing: User C follows User A"
curl -X POST "$BASE_URL/follow" \
  -H "Content-Type: application/json" \
  -d '{
    "followerId": "charlie",
    "followeeId": "alice"
  }' \
  -w "\nStatus: %{http_code}\n\n"

# Test 5: Get User A's connections
echo "5. Testing: Get User A's connections"
curl "$BASE_URL/users/alice/connections?suggestionsLimit=5" \
  -w "\nStatus: %{http_code}\n\n" | jq .

# Test 6: Get User A's followers
echo "6. Testing: Get User A's followers"
curl "$BASE_URL/users/alice/followers" \
  -w "\nStatus: %{http_code}\n\n" | jq .

# Test 7: Get User A's following
echo "7. Testing: Get User A's following"
curl "$BASE_URL/users/alice/following" \
  -w "\nStatus: %{http_code}\n\n" | jq .

# Test 8: Get mutual connections between A and B
echo "8. Testing: Get mutual connections between Alice and Bob"
curl "$BASE_URL/mutual-connections?userAId=alice&userBId=bob" \
  -w "\nStatus: %{http_code}\n\n" | jq .

# Test 9: Test blocking (should remove follow if exists)
echo "9. Testing: User A blocks User B"
curl -X POST "$BASE_URL/block" \
  -H "Content-Type: application/json" \
  -d '{
    "followerId": "alice",
    "followeeId": "bob"
  }' \
  -w "\nStatus: %{http_code}\n\n"

# Test 10: Verify block removed follow relationship
echo "10. Testing: Verify User A no longer follows User B after blocking"
curl "$BASE_URL/users/alice/following" \
  -w "\nStatus: %{http_code}\n\n" | jq .

# Test 11: Try to follow a blocked user (should fail)
echo "11. Testing: Try to follow a blocked user (should fail with 409)"
curl -X POST "$BASE_URL/follow" \
  -H "Content-Type: application/json" \
  -d '{
    "followerId": "alice",
    "followeeId": "bob"
  }' \
  -w "\nStatus: %{http_code}\n\n"

# Test 12: Degree of separation
echo "12. Testing: Degree of separation between Alice and Bob"
curl "$BASE_URL/degree-of-separation?sourceUserId=alice&targetUserId=bob" \
  -w "\nStatus: %{http_code}\n\n"

# Test 13: Unfollow
echo "13. Testing: User A unfollows User C"
curl -X POST "$BASE_URL/unfollow" \
  -H "Content-Type: application/json" \
  -d '{
    "followerId": "alice",
    "followeeId": "charlie"
  }' \
  -w "\nStatus: %{http_code}\n\n"

echo "=== Tests Complete ==="

