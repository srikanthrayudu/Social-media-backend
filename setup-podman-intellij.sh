#!/bin/bash

echo "======================================"
echo " Podman Socket Setup for IntelliJ"
echo "======================================"
echo ""

# Enable Podman socket
echo "1. Enabling Podman socket..."
systemctl --user enable podman.socket 2>/dev/null
systemctl --user start podman.socket 2>/dev/null

echo "2. Checking socket status..."
systemctl --user is-active podman.socket

echo ""
echo "3. Your Podman socket path for IntelliJ:"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
SOCKET_PATH="unix://$XDG_RUNTIME_DIR/podman/podman.sock"
echo "$SOCKET_PATH"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

echo "4. Verifying socket file exists..."
if [ -S "$XDG_RUNTIME_DIR/podman/podman.sock" ]; then
    echo "✅ Socket file exists!"
    ls -lh "$XDG_RUNTIME_DIR/podman/podman.sock"
else
    echo "❌ Socket file not found. Trying to create it..."
    systemctl --user restart podman.socket
    sleep 2
    if [ -S "$XDG_RUNTIME_DIR/podman/podman.sock" ]; then
        echo "✅ Socket file created!"
    else
        echo "❌ Failed to create socket. Try running: systemctl --user status podman.socket"
    fi
fi

echo ""
echo "5. Testing Podman connection..."
podman version --format "Podman version: {{.Version}}" 2>/dev/null

echo ""
echo "======================================"
echo " IntelliJ IDEA Configuration"
echo "======================================"
echo ""
echo "In IntelliJ IDEA:"
echo "1. Go to: File → Settings → Build, Execution, Deployment → Docker"
echo "2. Click '+' to add new Docker configuration"
echo "3. Select 'Unix socket'"
echo "4. Enter this path:"
echo ""
echo "   $SOCKET_PATH"
echo ""
echo "5. Click 'OK' and test connection"
echo "6. Open Services panel (Alt+8) to see containers"
echo ""
echo "======================================"
echo " Done!"
echo "======================================"

