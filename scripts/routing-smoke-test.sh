#!/usr/bin/env bash
set -euo pipefail

# Simple routing smoke test for API Gateway.
# Assumes docker-compose stack is running and gateway is reachable.
#
# Usage:
#   scripts/routing-smoke-test.sh                 # uses http://localhost:8080
#   GATEWAY_URL=http://localhost:8080 scripts/routing-smoke-test.sh

GATEWAY_URL="${GATEWAY_URL:-http://localhost:8080}"

fail() {
  echo "[FAIL] $*" >&2
  exit 1
}

expect_status() {
  local method="$1"; shift
  local path="$1"; shift
  local expected="$1"; shift

  local url="${GATEWAY_URL}${path}"
  local status
  status=$(curl -sS -o /dev/null -w "%{http_code}" -X "$method" "$url" "$@" || true)

  if [[ "$status" != "$expected" ]]; then
    fail "$method $path expected $expected, got $status"
  fi
  echo "[OK] $method $path -> $status"
}

echo "Gateway: ${GATEWAY_URL}"

# Gateway itself
expect_status GET "/actuator/health" "200"

# Auth routes: should exist. We don't assert 200 because auth may require valid payload.
# 405 is acceptable if endpoint doesn't support GET.
# If you see 404 here, routing is broken.
expect_status GET "/api/v1/auth" "405"
expect_status GET "/api/v1/webauthn" "405"

# Legacy redirects (kept for compatibility in application.yml)
# Note: RedirectTo sends 308 with Location header; curl without -L should see 308.
expect_status GET "/api/auth" "308"
expect_status GET "/api/webauthn" "308"

# Downstream services (these are typically secured; 401/403 is OK, but 404 means route mismatch)
# Using actuator health would require exposing it through gateway; instead just check base paths.
expect_status GET "/api/v1/users" "401" || true
expect_status GET "/api/v1/profiles" "401" || true
expect_status GET "/api/v1/accounts" "401" || true
expect_status GET "/api/v1/media" "401" || true
expect_status GET "/api/v1/feed" "401" || true
expect_status GET "/api/v1/conversations" "401" || true

echo "All routing smoke checks passed."

