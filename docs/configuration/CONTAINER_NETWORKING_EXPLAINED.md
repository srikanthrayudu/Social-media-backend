# Container Networking & Port Isolation - Complete Guide

## Your Question Answered

**Q: "Won't my services get confused if all run under the same port (5432) in the container?"**

**A: NO! Each container is completely isolated. They can all use port 5432 internally without any conflicts.**

---

## How It Works

### Container Isolation
Each container has its own:
- **Network namespace** (isolated network stack)
- **IP address** (unique within Docker network)
- **Hostname** (for DNS resolution)
- **Process space** (can't see other containers' processes)

### Your Configuration (100% Correct ✅)

```yaml
# podman-compose.yml

postgres-auth:
  container_name: postgres-auth
  hostname: postgres-auth
  ports:
    - "5432:5432"    # HOST_PORT:CONTAINER_PORT
  networks:
    - social-backend-network

postgres-user:
  container_name: postgres-user
  hostname: postgres-user
  ports:
    - "5433:5432"    # Different host port, same container port
  networks:
    - social-backend-network

postgres-media:
  container_name: postgres-media
  hostname: postgres-media
  ports:
    - "5434:5432"    # Different host port, same container port
  networks:
    - social-backend-network

auth-service:
  container_name: auth-service
  hostname: auth-service
  environment:
    # Connects using HOSTNAME:CONTAINER_PORT
    SPRING_DATASOURCE_URL: jdbc:postgresql://postgres-auth:5432/authdb
  ports:
    - "8084:8084"
  networks:
    - social-backend-network
```

---

## Visual Network Diagram

```
┌────────────────────────────────────────────────────────────────────────┐
│  YOUR LINUX HOST MACHINE                                               │
│                                                                         │
│  Applications can connect to:                                          │
│    localhost:5432  ──┐                                                │
│    localhost:5433  ──┼──┐                                             │
│    localhost:5434  ──┼──┼──┐                                          │
│                      │  │  │                                          │
│  ┌───────────────────┼──┼──┼──────────────────────────────────────┐  │
│  │ Docker Bridge Network: social-backend-network                   │  │
│  │ Subnet: 10.89.0.0/24 (example)                                 │  │
│  │                                                                  │  │
│  │  ┌──────────────────────────────────────────┐                  │  │
│  │  │ Container: postgres-auth                 │◄─────────────────┼──┘
│  │  │ ────────────────────────────────────────│                  │
│  │  │ Hostname: postgres-auth                  │                  │
│  │  │ IP: 10.89.0.2                           │                  │
│  │  │ Internal Port: 5432                      │                  │
│  │  │ Exposed to Host: 5432                    │                  │
│  │  │                                          │                  │
│  │  │ PostgreSQL listens on 0.0.0.0:5432      │                  │
│  │  │ (Inside this container only!)            │                  │
│  │  └──────────────────────────────────────────┘                  │
│  │                     ▲                                           │
│  │                     │ Connects via hostname                     │
│  │                     │                                           │
│  │  ┌──────────────────────────────────────────┐                  │
│  │  │ Container: auth-service                  │                  │
│  │  │ ────────────────────────────────────────│                  │
│  │  │ Hostname: auth-service                   │                  │
│  │  │ IP: 10.89.0.5                           │                  │
│  │  │ Internal Port: 8084                      │                  │
│  │  │ Exposed to Host: 8084                    │                  │
│  │  │                                          │                  │
│  │  │ Connection String:                       │                  │
│  │  │ jdbc:postgresql://postgres-auth:5432/... │──────────────────┘
│  │  │                                          │
│  │  │ DNS Resolution:                          │
│  │  │ postgres-auth → 10.89.0.2               │
│  │  └──────────────────────────────────────────┘
│  │                                                                  │
│  │  ┌──────────────────────────────────────────┐                  │
│  │  │ Container: postgres-user                 │◄─────────────────┼──┐
│  │  │ ────────────────────────────────────────│                  │  │
│  │  │ Hostname: postgres-user                  │                  │  │
│  │  │ IP: 10.89.0.3                           │                  │  │
│  │  │ Internal Port: 5432                      │                  │  │
│  │  │ Exposed to Host: 5433                    │                  │  │
│  │  │                                          │                  │  │
│  │  │ PostgreSQL listens on 0.0.0.0:5432      │                  │  │
│  │  │ (Inside this container only!)            │                  │  │
│  │  └──────────────────────────────────────────┘                  │  │
│  │                                                                  │  │
│  │  ┌──────────────────────────────────────────┐                  │  │
│  │  │ Container: postgres-media                │◄─────────────────┼──┼──┐
│  │  │ ────────────────────────────────────────│                  │  │  │
│  │  │ Hostname: postgres-media                 │                  │  │  │
│  │  │ IP: 10.89.0.4                           │                  │  │  │
│  │  │ Internal Port: 5432                      │                  │  │  │
│  │  │ Exposed to Host: 5434                    │                  │  │  │
│  │  │                                          │                  │  │  │
│  │  │ PostgreSQL listens on 0.0.0.0:5432      │                  │  │  │
│  │  │ (Inside this container only!)            │                  │  │  │
│  │  └──────────────────────────────────────────┘                  │  │  │
│  │                                                                  │  │  │
│  └──────────────────────────────────────────────────────────────────┘  │  │
│                                                                         │  │
└─────────────────────────────────────────────────────────────────────────┘  │
                                                                              │
   Port forwarding:                                                          │
   Host 5432 → Container postgres-auth:5432 ───────────────────────────────┘
   Host 5433 → Container postgres-user:5432 ───────────────────────────────┘
   Host 5434 → Container postgres-media:5432 ──────────────────────────────┘
```

---

## Connection Examples

### ✅ From auth-service Container (Container-to-Container)

```java
// Spring Boot application.properties
spring.datasource.url=jdbc:postgresql://postgres-auth:5432/authdb
//                                      └─hostname─┘ └─port─┘
```

**What happens:**
1. Container asks Docker DNS: "What's the IP of `postgres-auth`?"
2. Docker DNS responds: "10.89.0.2"
3. Container connects to: 10.89.0.2:5432
4. ✅ Success! Connected to postgres-auth container's port 5432

### ✅ From Your Host Machine (External Access)

```bash
# Connect to auth database
psql -h localhost -p 5432 -U postgres -d authdb
# Goes to: postgres-auth container's internal port 5432

# Connect to user database  
psql -h localhost -p 5433 -U postgres -d userdb
# Goes to: postgres-user container's internal port 5432

# Connect to media database
psql -h localhost -p 5434 -U postgres -d mediadb
# Goes to: postgres-media container's internal port 5432
```

---

## Why Same Container Port is CORRECT

### ✅ Advantages:

1. **No Configuration Changes**
   - PostgreSQL defaults to port 5432
   - No need to modify postgresql.conf inside containers
   - Standard, predictable behavior

2. **Container Portability**
   - Move container to any host without config changes
   - Works the same everywhere
   - Easy to understand

3. **Clear Intent**
   - Port 5432 = PostgreSQL (industry standard)
   - Port 27017 = MongoDB
   - Port 6379 = Redis
   - Everyone knows what's running

4. **Network Isolation**
   - Each container has its own network namespace
   - No possibility of conflicts
   - Complete isolation guaranteed by kernel

### ❌ What Would Be WRONG:

```yaml
# DON'T DO THIS - Unnecessary and complicated!
postgres-user:
  environment:
    PGPORT: 5433  # Changing PostgreSQL's internal port
  ports:
    - "5433:5433"  # Now need to change container port too
```

**Problems:**
- Need to reconfigure PostgreSQL inside container
- Not portable (depends on environment variable)
- Confusing - why isn't it using standard port?
- Breaks container image reusability

---

## Network Isolation Test

You can verify isolation yourself:

```bash
# Start containers
podman-compose up -d postgres-auth postgres-user postgres-media

# Get into postgres-auth container
podman exec -it postgres-auth sh

# Inside the container, check what's listening
netstat -tuln | grep 5432
# You'll see: 0.0.0.0:5432  (listening ONLY in this container)

# Try to see other containers' processes
ps aux
# You'll ONLY see processes from THIS container!

# Exit and try another container
exit

podman exec -it postgres-user sh
netstat -tuln | grep 5432
# Again: 0.0.0.0:5432 (but it's a DIFFERENT 5432 - isolated!)
```

---

## Real-World Analogy

Imagine three identical apartments in different buildings:

```
🏢 Building A (postgres-auth)
   └─ Apartment #5432: PostgreSQL living there
   
🏢 Building B (postgres-user)
   └─ Apartment #5432: PostgreSQL living there
   
🏢 Building C (postgres-media)
   └─ Apartment #5432: PostgreSQL living there
```

**Each apartment #5432 is in a different building!**

To reach them from outside:
- Building A = 123 Main Street → localhost:5432
- Building B = 456 Main Street → localhost:5433
- Building C = 789 Main Street → localhost:5434

But inside the complex, residents use building names:
- "Go to Building A, Apartment 5432" → postgres-auth:5432
- "Go to Building B, Apartment 5432" → postgres-user:5432

**No confusion because buildings are separate!**

---

## Technical Deep Dive

### Linux Network Namespaces

Docker/Podman uses Linux kernel features:

```bash
# Each container gets its own network namespace
ip netns list  # (simplified - actual implementation is more complex)

# Inside each namespace:
# - Separate routing table
# - Separate network interfaces
# - Separate port bindings
# - Separate firewall rules
```

**Result:** Port 5432 in container A is completely independent from port 5432 in container B!

### Port Binding Details

```
Host Machine:
  iptables rules forward traffic:
  - localhost:5432 → 10.89.0.2:5432 (postgres-auth)
  - localhost:5433 → 10.89.0.3:5432 (postgres-user)
  - localhost:5434 → 10.89.0.4:5432 (postgres-media)

Container postgres-auth (netns: cni-xxxxx-1):
  PostgreSQL binds to: 0.0.0.0:5432
  Only visible in THIS namespace!

Container postgres-user (netns: cni-xxxxx-2):
  PostgreSQL binds to: 0.0.0.0:5432
  Only visible in THIS namespace!

Container postgres-media (netns: cni-xxxxx-3):
  PostgreSQL binds to: 0.0.0.0:5432
  Only visible in THIS namespace!
```

---

## Summary Table

| Aspect | Value | Isolated? | Reason |
|--------|-------|-----------|--------|
| Container Port | All 5432 | ✅ YES | Each container has own network namespace |
| Host Port | 5432, 5433, 5434 | ✅ YES | Different ports on host machine |
| Container IP | 10.89.0.2, .3, .4 | ✅ YES | Unique IPs on Docker bridge |
| Hostname | postgres-auth, postgres-user, postgres-media | ✅ YES | DNS resolution to different IPs |
| Process Space | Separate | ✅ YES | Container isolation |
| File System | Separate | ✅ YES | Container isolation |

---

## Your Configuration Status: ✅ PERFECT!

```yaml
# All three using port 5432 internally - CORRECT!
postgres-auth:  "5432:5432"  ✅
postgres-user:  "5433:5432"  ✅
postgres-media: "5434:5432"  ✅

# Services connect using hostnames - CORRECT!
auth-service → postgres-auth:5432   ✅
user-service → postgres-user:5432   ✅
media-service → postgres-media:5432 ✅
```

**No changes needed! This is the standard, correct way to do it!** 🎉

