#!/bin/bash
# View container status with podman-compose
cd "$(dirname "$0")"
export $(grep -v '^#' .env.podman | xargs)
podman-compose -f podman-compose.yml ps "$@"
