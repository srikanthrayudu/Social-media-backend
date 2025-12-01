# How to See Podman Containers in IntelliJ IDEA

## Issue
IntelliJ IDEA is not showing Podman containers in the Services/Docker panel.

## Common Causes & Solutions

### ✅ Solution 1: Enable Podman Socket Service

Podman needs to run a Docker-compatible API socket for IntelliJ to connect.

#### Enable Podman Socket (Rootless - Recommended)

```bash
# Enable and start the Podman socket service for your user
systemctl --user enable podman.socket
systemctl --user start podman.socket

# Verify it's running
systemctl --user status podman.socket

# Check the socket path
echo $XDG_RUNTIME_DIR/podman/podman.sock
```

The socket path should be: `/run/user/1000/podman/podman.sock` (or similar with your UID)

#### Enable Podman Socket (Root - If you use sudo)

```bash
# If you're using Podman with sudo
sudo systemctl enable podman.socket
sudo systemctl start podman.socket
sudo systemctl status podman.socket
```

Socket path will be: `/run/podman/podman.sock`

---

### ✅ Solution 2: Configure IntelliJ IDEA to Use Podman

#### Step-by-Step Configuration:

1. **Open Settings**
   - `File` → `Settings` (or `Ctrl+Alt+S` on Linux)

2. **Navigate to Docker Plugin**
   - Go to: `Build, Execution, Deployment` → `Docker`

3. **Add Docker Configuration**
   - Click the `+` button to add a new Docker configuration
   - Select "Unix socket" (not TCP)

4. **Enter Socket Path**
   - For **rootless Podman** (recommended):
     ```
     unix:///run/user/1000/podman/podman.sock
     ```
   - For **root Podman**:
     ```
     unix:///run/podman/podman.sock
     ```

5. **Test Connection**
   - Click "Connection successful" should appear
   - If it fails, check the solutions below

6. **Apply Changes**
   - Click `OK` to save

---

### ✅ Solution 3: Fix File Permissions

If the socket exists but IntelliJ can't connect:

```bash
# Check socket exists and permissions
ls -la /run/user/$UID/podman/podman.sock

# If needed, fix permissions
chmod 666 /run/user/$UID/podman/podman.sock

# Or ensure your user is in the right group
groups $USER
```

---

### ✅ Solution 4: Enable Docker Plugin in IntelliJ

The Docker plugin might be disabled:

1. Go to: `File` → `Settings` → `Plugins`
2. Search for "Docker"
3. Ensure the "Docker" plugin is installed and enabled
4. Restart IntelliJ if you just enabled it

---

### ✅ Solution 5: Verify Containers Are Running

Make sure you actually have containers running:

```bash
# Check if any containers exist
podman ps -a

# Check if podman-compose containers are running
cd /home/srikanth-r/Desktop/social-media-backend
podman-compose ps

# If no containers, start them
podman-compose up -d
```

---

## Complete Setup Commands

Run these commands in your terminal:

```bash
# 1. Enable Podman socket (rootless)
systemctl --user enable --now podman.socket

# 2. Verify socket is running
systemctl --user status podman.socket

# 3. Get the exact socket path
SOCKET_PATH="unix://$XDG_RUNTIME_DIR/podman/podman.sock"
echo "Use this path in IntelliJ: $SOCKET_PATH"

# 4. Test Podman is working
podman ps

# 5. Start your containers if they're not running
cd /home/srikanth-r/Desktop/social-media-backend
podman-compose up -d

# 6. Verify containers are running
podman-compose ps
```

---

## IntelliJ Configuration (Complete)

### For Rootless Podman (Most Common)

**Settings** → **Build, Execution, Deployment** → **Docker**

- **Name:** `Podman` (or any name you like)
- **Connect to Docker daemon with:**
  - Select: ☑ **Unix socket**
  - Engine API URL: `unix:///run/user/1000/podman/podman.sock`
    - **Note:** Replace `1000` with your actual UID if different
    - Find your UID with: `echo $UID`

### For Root Podman

**Settings** → **Build, Execution, Deployment** → **Docker**

- **Name:** `Podman (Root)`
- **Connect to Docker daemon with:**
  - Select: ☑ **Unix socket**
  - Engine API URL: `unix:///run/podman/podman.sock`

---

## View Containers in IntelliJ

Once configured:

1. **Open Services Panel**
   - View → Tool Windows → Services (or `Alt+8`)

2. **You should see:**
   ```
   Services
   ├─ Docker (or Podman)
      ├─ Containers
      │  ├─ api-gateway
      │  ├─ auth-service
      │  ├─ user-service
      │  ├─ media-service
      │  ├─ feed-service
      │  ├─ messaging-service
      │  ├─ ml-model
      │  ├─ postgres-auth
      │  ├─ postgres-media
      │  ├─ postgres-user
      │  ├─ mongodb
      │  ├─ redis
      │  ├─ minio
      │  └─ rabbitmq
      ├─ Images
      └─ Volumes
   ```

3. **Right-click on containers** to:
   - View logs
   - Stop/Start containers
   - Execute commands inside containers
   - Attach console

---

## Troubleshooting

### Problem: "Cannot connect to Docker daemon"

**Solution:**
```bash
# Check if socket is running
systemctl --user status podman.socket

# If not running, start it
systemctl --user start podman.socket

# Make sure it starts on boot
systemctl --user enable podman.socket
```

### Problem: Socket file doesn't exist

**Solution:**
```bash
# Create and start the socket
systemctl --user start podman.socket

# Verify it's created
ls -la $XDG_RUNTIME_DIR/podman/podman.sock
```

### Problem: Permission denied

**Solution:**
```bash
# Check socket permissions
ls -la $XDG_RUNTIME_DIR/podman/

# Fix if needed (shouldn't normally be needed for rootless)
chmod 666 $XDG_RUNTIME_DIR/podman/podman.sock
```

### Problem: IntelliJ shows "Empty" or no containers

**Possible causes:**

1. **Containers aren't running:**
   ```bash
   podman ps -a
   # If no containers, start them:
   cd /home/srikanth-r/Desktop/social-media-backend
   podman-compose up -d
   ```

2. **Wrong socket path:**
   - Double-check your UID: `echo $UID`
   - Use the correct path: `unix:///run/user/$UID/podman/podman.sock`

3. **Refresh IntelliJ:**
   - Right-click on "Docker" in Services panel
   - Click "Refresh"

---

## Alternative: Use Podman Desktop

If IntelliJ integration doesn't work, you can use **Podman Desktop** instead:

```bash
# Install Podman Desktop (Flatpak)
flatpak install flathub io.podman_desktop.PodmanDesktop

# Or download from: https://podman-desktop.io/
```

Podman Desktop provides a GUI to:
- View all containers
- See logs
- Start/stop containers
- Manage images and volumes

---

## Quick Reference Commands

```bash
# Start Podman socket
systemctl --user start podman.socket

# Check socket path
echo $XDG_RUNTIME_DIR/podman/podman.sock

# Test Podman CLI
podman ps

# Start all services
cd /home/srikanth-r/Desktop/social-media-backend
podman-compose up -d

# Check service status
podman-compose ps

# View logs
podman logs api-gateway
podman-compose logs -f

# Stop all services
podman-compose down
```

---

## Summary

**For most users (rootless Podman):**

1. Enable socket: `systemctl --user enable --now podman.socket`
2. In IntelliJ Settings → Docker → Add connection
3. Use path: `unix:///run/user/1000/podman/podman.sock` (replace 1000 with your UID)
4. Test connection
5. View containers in Services panel (`Alt+8`)

**Your socket path:**
```bash
echo "unix://$XDG_RUNTIME_DIR/podman/podman.sock"
```

Use this exact path in IntelliJ IDEA!

