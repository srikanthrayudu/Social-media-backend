#!/usr/bin/env bash
set -euo pipefail

KEY_PATH="${SSH_KEY_PATH:-$HOME/.ssh/id_ed25519}"
GITHUB_USER="${GITHUB_USER:-}"

# ...existing code...
# Start ssh-agent if not running
if [[ -z "${SSH_AUTH_SOCK:-}" ]]; then
  eval "$(ssh-agent -s)"
fi

# Add key if not already loaded
if ! ssh-add -l | grep -q "$(ssh-keygen -lf "$KEY_PATH" | awk '{print $2}')" 2>/dev/null; then
  if [[ ! -f "$KEY_PATH" ]]; then
    echo "SSH key not found at $KEY_PATH"
    echo "Generate one with:"
    echo "  ssh-keygen -t ed25519 -C \"${GITHUB_USER:-your_email@example.com}\" -f \"$KEY_PATH\""
    exit 1
  fi
  ssh-add "$KEY_PATH"
fi

# Ensure known_hosts contains GitHub
mkdir -p "$HOME/.ssh"
touch "$HOME/.ssh/known_hosts"
if ! ssh-keygen -F github.com >/dev/null; then
  ssh-keyscan -t rsa,ecdsa,ed25519 github.com >> "$HOME/.ssh/known_hosts"
fi

# Test GitHub SSH access
ssh -T git@github.com || true

echo "SSH agent ready. You can now git pull/push using SSH."
# ...existing code...

