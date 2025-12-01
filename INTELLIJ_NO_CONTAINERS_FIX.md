# 🔧 IntelliJ Shows "Connection Successful" But No Containers

## Current Status
✅ **Podman Connection:** Successful  
✅ **Containers Running:** 14 containers are UP  
❌ **IntelliJ Display:** Not showing containers

## Root Cause
IntelliJ's Docker plugin is connected, but there are a few common reasons containers don't appear:

---

## 🚀 Quick Fixes (Try in Order)

### Fix 1: Refresh the Docker Connection

In IntelliJ Services panel:

1. Find your **Docker/Podman** connection in the Services panel
2. **Right-click** on it
3. Select **"Refresh"** or **"Reload"**
4. Wait a few seconds for containers to load

**Keyboard shortcut:** Right-click → Refresh

---

### Fix 2: Restart the Docker Plugin

1. **File** → **Settings** → **Build, Execution, Deployment** → **Docker**
2. Select your Podman connection
3. Click **"Edit"** (pencil icon)
4. Click **"Apply"** → **"OK"**
5. In Services panel, right-click and **"Refresh"**

---

### Fix 3: Check Container Context

IntelliJ might be filtering containers. In the Services panel:

1. Look for a **filter icon** (funnel/filter symbol) in the toolbar
2. Make sure no filters are active
3. Check if there's a **"Show all containers"** option
4. Ensure **"Show stopped containers"** is enabled

---

### Fix 4: Verify Socket Connection

The socket might need to be verified:

```bash
# Check socket is running
systemctl --user status podman.socket

# Get socket path
ls -la $XDG_RUNTIME_DIR/podman/podman.sock

# Test connection
curl --unix-socket $XDG_RUNTIME_DIR/podman/podman.sock http://localhost/v1.40/containers/json | jq
```

If the `curl` command shows containers JSON, the API is working.

---

### Fix 5: Use Specific API Version

IntelliJ might need a specific Docker API version:

1. **File** → **Settings** → **Build, Execution, Deployment** → **Docker**
2. Edit your Podman connection
3. Look for **"Docker Compose executable"** or **"API version"** settings
4. Try setting: **"Use Docker Compose V2"** = **OFF**

---

### Fix 6: Check IntelliJ Logs

IntelliJ might have error messages:

1. **Help** → **Show Log in File Manager**
2. Open `idea.log`
3. Search for: `docker`, `podman`, or `container`
4. Look for any error messages

---

### Fix 7: Restart IntelliJ IDEA

Sometimes IntelliJ just needs a fresh start:

1. **File** → **Invalidate Caches / Restart**
2. Select **"Invalidate and Restart"**
3. Wait for IntelliJ to restart
4. Check Services panel again

---

### Fix 8: Use Correct Socket Format

Make sure your socket path is **exactly** correct:

```bash
# Get your exact socket path
echo "unix://$XDG_RUNTIME_DIR/podman/podman.sock"
```

Common paths:
- ✅ `unix:///run/user/1000/podman/podman.sock` (most common)
- ✅ `unix:///run/podman/podman.sock` (root podman)
- ❌ `unix://run/user/1000/podman/podman.sock` (missing slash)
- ❌ `/run/user/1000/podman/podman.sock` (missing unix:)

**Note:** It needs the `unix://` prefix!

---

### Fix 9: Check Podman API Compatibility

Ensure Podman API is compatible:

```bash
# Check Podman version
podman version

# Test API directly
podman system service --log-level=debug --time=0 unix://$XDG_RUNTIME_DIR/podman/podman.sock &
```

---

### Fix 10: Alternative - Use Docker Desktop Mode

Configure Podman to fully emulate Docker:

```bash
# Create Docker-compatible socket link
mkdir -p ~/.docker
podman system service --time=0 unix:///tmp/podman.sock &

# In IntelliJ, use:
# unix:///tmp/podman.sock
```

---

## 🎯 Most Likely Solution

Based on your situation (connection successful but no containers), try this:

### Step 1: Refresh IntelliJ Services Panel

In IntelliJ:
1. Open **Services** panel (`Alt+8`)
2. Find your **Docker/Podman** entry
3. **Right-click** → **"Refresh"**
4. Expand the tree: **Docker** → **Containers**

### Step 2: Check View Options

In the Services panel toolbar:
- Look for a **gear icon** (⚙️) or **three dots** (⋮)
- Click it and ensure:
  - ✅ **"Show Containers"** is enabled
  - ✅ **"Show Images"** is enabled
  - ✅ **"Show Volumes"** is enabled
  - ✅ **"Group by"** is set appropriately

### Step 3: Verify Connection Type

In **Settings** → **Docker**:
- Make sure connection type is **"Unix socket"** (not TCP)
- Path should be: `unix:///run/user/1000/podman/podman.sock`
- Click **"Apply"** even if nothing changed

---

## 🔍 Advanced Debugging

### Test API Response

```bash
# Install jq if needed
sudo apt install jq -y

# Test Podman API
curl --unix-socket $XDG_RUNTIME_DIR/podman/podman.sock \
  http://localhost/v1.40/containers/json | jq

# Should show 14 containers in JSON format
```

If this works but IntelliJ doesn't show them, it's an IntelliJ issue.

### Check Podman Socket Logs

```bash
# View socket service logs
journalctl --user -u podman.socket -f
```

Keep this running and refresh IntelliJ - you should see connection attempts.

---

## 🖥️ Alternative: Use Podman Desktop

If IntelliJ continues to have issues, use **Podman Desktop** as a GUI:

```bash
# Install Podman Desktop
flatpak install flathub io.podman_desktop.PodmanDesktop -y

# Run it
flatpak run io.podman_desktop.PodmanDesktop
```

Or download from: https://podman-desktop.io/

---

## ✅ Verification Commands

Run these to verify everything is working:

```bash
# 1. Check containers are running
podman ps

# 2. Check socket is active
systemctl --user is-active podman.socket

# 3. Check socket file exists
ls -la $XDG_RUNTIME_DIR/podman/podman.sock

# 4. Test API
curl --unix-socket $XDG_RUNTIME_DIR/podman/podman.sock \
  http://localhost/v1.40/_ping

# Should return: "OK"
```

---

## 🎬 Your Current Status

Based on the terminal output:

```
✅ Containers: 14 running (all healthy)
✅ Socket: Configured correctly
✅ Connection: Successful in IntelliJ
❌ Display: Not showing in Services panel
```

**Most likely issue:** IntelliJ needs a refresh or view settings are hiding containers.

**Try this NOW:**

1. In IntelliJ, press `Alt+8` to open Services
2. Right-click on **"Docker"** or **"Podman"**
3. Click **"Refresh"**
4. Look for a **filter/view icon** in the toolbar and disable all filters
5. Expand **Docker** → **Containers**

If still not showing, try **File** → **Invalidate Caches / Restart**.

---

## 📝 Your Containers (Should See These)

You should see these 14 containers in IntelliJ:

**Infrastructure (7):**
1. postgres-auth
2. postgres-media
3. postgres-user
4. mongodb
5. redis
6. minio
7. rabbitmq

**Application (7):**
1. api-gateway ✅ (Fixed and healthy!)
2. auth-service
3. user-service
4. media-service
5. feed-service
6. messaging-service
7. ml-model

All are currently **UP and HEALTHY**! 🎉

---

## Need Help?

If none of these work, please check:
1. IntelliJ IDEA version (Help → About)
2. Docker plugin version (Settings → Plugins → Docker)
3. IntelliJ logs for errors

Sometimes older versions of the Docker plugin have compatibility issues with Podman.

**Minimum recommended versions:**
- IntelliJ IDEA: 2023.1+
- Docker plugin: 233.8264+ (bundled with recent IntelliJ versions)

