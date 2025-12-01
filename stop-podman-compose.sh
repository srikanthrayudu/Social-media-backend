#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

COMPOSE_FILES=(-f docker-compose.yml)
if [[ -f compose.podman.override.yml ]]; then
  COMPOSE_FILES+=(-f compose.podman.override.yml)
fi

podman-compose "${COMPOSE_FILES[@]}" down

