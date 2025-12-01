#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

COMPOSE_FILES=(-f docker-compose.yml)
if [[ -f compose.podman.override.yml ]]; then
  COMPOSE_FILES+=(-f compose.podman.override.yml)
fi

if ! command -v podman >/dev/null 2>&1; then
  echo "podman is not installed or not on PATH" >&2
  exit 1
fi

if ! command -v podman-compose >/dev/null 2>&1; then
  echo "podman-compose is not installed. On Fedora/RHEL: sudo dnf install podman-compose" >&2
  echo "On Ubuntu/Debian: sudo apt-get install podman-compose (or pipx install podman-compose)" >&2
  exit 1
fi

# Recommended for rootless networking DNS reliability
# (safe if already configured)
podman network exists social-network >/dev/null 2>&1 || true

podman-compose "${COMPOSE_FILES[@]}" up -d --build

echo
podman-compose "${COMPOSE_FILES[@]}" ps

