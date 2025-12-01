#!/bin/bash
# Start all services with podman-compose
cd "$(dirname "$0")"
export $(grep -v '^#' .env.podman | xargs)
podman-compose -f podman-compose.yml up -d "$@"
