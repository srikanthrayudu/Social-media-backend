#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

if ! command -v systemctl >/dev/null 2>&1; then
  echo "systemctl not found" >&2
  exit 1
fi

mkdir -p "$HOME/.config/containers/systemd"

# Copy quadlet units
cp -v "$ROOT_DIR"/quadlet/* "$HOME/.config/containers/systemd/"

systemctl --user daemon-reload

echo
echo "Installed Quadlet units into: $HOME/.config/containers/systemd"
echo "Next: systemctl --user start social-backend.target"

