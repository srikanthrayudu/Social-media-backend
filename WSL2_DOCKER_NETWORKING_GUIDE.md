# WSL2 Docker Networking Guide: Windows Frontend ↔ Docker Backend

## Table of Contents
1. [Understanding the Network Architecture](#understanding-the-network-architecture)
2. [How WSL2 Networking Works](#how-wsl2-networking-works)
3. [Docker Networking Inside WSL2](#docker-networking-inside-wsl2)
4. [Configuration for Windows Frontend Access](#configuration-for-windows-frontend-access)
5. [Backend Server Configuration](#backend-server-configuration)
6. [Docker Port Exposure](#docker-port-exposure)
7. [Working Examples](#working-examples)
8. [Common Mistakes and Fixes](#common-mistakes-and-fixes)
9. [Step-by-Step Verification Checklist](#step-by-step-verification-checklist)

---

## Understanding the Network Architecture

### The Network Stack (Top to Bottom)

```
┌─────────────────────────────────────────────────────────────┐
│                    Windows Host (10.x.x.x)                  │
│                                                             │
│  ┌──────────────────────────────────────────────────────┐ │
│  │  Frontend App (React/Vite/Next.js)                   │ │
│  │  Calls: http://localhost:8080                        │ │
│  └──────────────────────────────────────────────────────┘ │
│                          ↓                                  │
│                   Windows Loopback                          │
│                   (localhost/127.0.0.1)                     │
│                          ↓                                  │
│  ┌──────────────────────────────────────────────────────┐ │
│  │              WSL2 Port Forwarding                     │ │
│  │   (Automatic for ports bound to 0.0.0.0 in WSL)     │ │
│  └──────────────────────────────────────────────────────┘ │
└───────────────────────────┬─────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                WSL2 Instance (172.x.x.x)                    │
│                                                             │
│  ┌──────────────────────────────────────────────────────┐ │
│  │           Docker Daemon                               │ │
│  │                                                       │ │
│  │  ┌────────────────────────────────────────────────┐ │ │
│  │  │  Docker Container (172.17.0.x)                 │ │ │
│  │  │                                                 │ │ │
│  │  │  Backend App listening on 0.0.0.0:8080        │ │ │
│  │  │  (Exposed via -p 8080:8080)                   │ │ │
│  │  └────────────────────────────────────────────────┘ │ │
│  └──────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

### Key Concepts

1. **Windows Host**: Your physical Windows machine
2. **WSL2**: A lightweight VM running Linux (has its own IP address)
3. **Docker in WSL2**: Containers run inside the WSL2 VM
4. **Port Forwarding**: WSL2 automatically forwards ports from WSL to Windows

---

## How WSL2 Networking Works

### WSL2 Network Characteristics

1. **Dynamic IP Address**: WSL2 gets a new IP address on each restart (typically `172.x.x.x`)
2. **Automatic Port Forwarding**: Windows automatically forwards `localhost` traffic to WSL2
3. **Requires 0.0.0.0 Binding**: Services must bind to `0.0.0.0` (not `127.0.0.1`) for forwarding to work

### Testing WSL2 Networking

```bash
# Inside WSL2 - Check WSL IP address
ip addr show eth0 | grep inet

# Inside WSL2 - Start a test server
python3 -m http.server 8000 --bind 0.0.0.0

# From Windows PowerShell - Test access
curl http://localhost:8000
```

### Why 0.0.0.0 is Critical

```
❌ Binding to 127.0.0.1 (localhost only)
   - Only accessible within WSL2
   - Windows CANNOT access it

✅ Binding to 0.0.0.0 (all interfaces)
   - Accessible from WSL2
   - Accessible from Windows via localhost
   - Accessible from Docker containers
```

---

## Docker Networking Inside WSL2

### Docker Network Types

1. **Bridge Network** (default): Containers get IPs like `172.17.0.x`
2. **Host Network**: Container shares WSL2's network stack
3. **Custom Networks**: For inter-container communication

### Port Publishing Flow

```
Container (app:8080) → Docker Bridge → WSL2 (0.0.0.0:8080) → Windows (localhost:8080)
```

**Critical Rule**: For the port to reach Windows:
- Container must expose the port
- Docker must publish the port (`-p 8080:8080`)
- The binding in WSL2 must be on `0.0.0.0`

---

## Configuration for Windows Frontend Access

### 1. Backend Application Configuration

Your backend must listen on `0.0.0.0`, not `127.0.0.1` or `localhost`.

#### Spring Boot (Java)
```yaml
# application.yml or application-docker.yml
server:
  address: 0.0.0.0  # Critical for external access
  port: 8080
```

Or via environment variable:
```properties
SERVER_ADDRESS=0.0.0.0
SERVER_PORT=8080
```

#### Node.js/Express
```javascript
const express = require('express');
const app = express();

// ✅ Correct: Binds to all interfaces
app.listen(3000, '0.0.0.0', () => {
  console.log('Server listening on 0.0.0.0:3000');
});

// ❌ Wrong: Only accessible within container
app.listen(3000, 'localhost', () => {
  console.log('Not accessible from Windows');
});
```

#### Python/Flask
```python
from flask import Flask
app = Flask(__name__)

if __name__ == '__main__':
    # ✅ Correct
    app.run(host='0.0.0.0', port=5000)
    
    # ❌ Wrong
    # app.run(host='127.0.0.1', port=5000)
```

#### Python/FastAPI
```python
import uvicorn

if __name__ == "__main__":
    # ✅ Correct
    uvicorn.run("main:app", host="0.0.0.0", port=8000)
```

### 2. Docker Port Exposure

#### Dockerfile
```dockerfile
# Expose the port (documentation only, doesn't publish)
EXPOSE 8080

# Your application must bind to 0.0.0.0:8080
```

#### Docker CLI
```bash
# Publish port: -p <host-port>:<container-port>
docker run -p 8080:8080 your-image

# Multiple ports
docker run -p 8080:8080 -p 8761:8761 your-image

# Bind to specific interface (rarely needed)
docker run -p 0.0.0.0:8080:8080 your-image
```

#### Docker Compose
```yaml
version: '3.8'

services:
  backend:
    image: your-backend-image
    ports:
      - "8080:8080"  # host:container
      - "8761:8761"  # eureka server
    environment:
      - SERVER_ADDRESS=0.0.0.0
    networks:
      - app-network

  database:
    image: postgres:15
    ports:
      - "5432:5432"  # Accessible from Windows
    networks:
      - app-network

networks:
  app-network:
    driver: bridge
```

---

## Backend Server Configuration

### Spring Boot Microservices (Your Project)

#### 1. Eureka Server Configuration

```yaml
# eureka-server/src/main/resources/application-docker.yml
server:
  address: 0.0.0.0  # Add this line
  port: 8761

spring:
  application:
    name: eureka-server

eureka:
  instance:
    hostname: eureka-server
    prefer-ip-address: true
  client:
    registerWithEureka: false
    fetchRegistry: false
    serviceUrl:
      defaultZone: http://eureka-server:8761/eureka/
```

#### 2. API Gateway Configuration

```yaml
# api-gateway/src/main/resources/application-docker.yml
server:
  address: 0.0.0.0  # Add this line
  port: 8080

spring:
  application:
    name: api-gateway
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true

eureka:
  client:
    serviceUrl:
      defaultZone: http://eureka-server:8761/eureka/
  instance:
    prefer-ip-address: true
```

#### 3. All Microservices

Each service should have:
```yaml
server:
  address: 0.0.0.0  # Critical!
  port: <service-port>
```

### Node.js Backend

```javascript
// server.js
const express = require('express');
const cors = require('cors');

const app = express();
const PORT = process.env.PORT || 3000;

// Enable CORS for Windows frontend
app.use(cors({
  origin: ['http://localhost:5173', 'http://localhost:3001'], // Vite/React ports
  credentials: true
}));

app.use(express.json());

app.get('/api/health', (req, res) => {
  res.json({ status: 'ok' });
});

// ✅ Must bind to 0.0.0.0
app.listen(PORT, '0.0.0.0', () => {
  console.log(`Server running on 0.0.0.0:${PORT}`);
  console.log(`Accessible from Windows at http://localhost:${PORT}`);
});
```

### Python FastAPI Backend

```python
# main.py
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
import uvicorn

app = FastAPI()

# Enable CORS for Windows frontend
app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:5173", "http://localhost:3000"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.get("/api/health")
def health():
    return {"status": "ok"}

if __name__ == "__main__":
    # ✅ Must bind to 0.0.0.0
    uvicorn.run("main:app", host="0.0.0.0", port=8000, reload=True)
```

---

## Docker Port Exposure

### Dockerfile Best Practices

```dockerfile
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY target/*.jar app.jar

# Expose port (documentation, not functional)
EXPOSE 8080

# Ensure app binds to 0.0.0.0
ENV SERVER_ADDRESS=0.0.0.0
ENV SERVER_PORT=8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Docker Compose for Your Project

```yaml
version: '3.8'

services:
  eureka-server:
    build: ./eureka-server
    container_name: eureka-server
    ports:
      - "8761:8761"  # Accessible from Windows
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SERVER_ADDRESS=0.0.0.0
    networks:
      - microservices-network
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8761/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3

  api-gateway:
    build: ./api-gateway
    container_name: api-gateway
    ports:
      - "8080:8080"  # Main entry point for frontend
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SERVER_ADDRESS=0.0.0.0
      - EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka/
    depends_on:
      - eureka-server
    networks:
      - microservices-network

  auth-service:
    build: ./auth-service
    container_name: auth-service
    ports:
      - "8081:8081"  # Optional: for direct access
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SERVER_ADDRESS=0.0.0.0
    depends_on:
      - eureka-server
    networks:
      - microservices-network

  user-service:
    build: ./user-service
    container_name: user-service
    ports:
      - "8082:8082"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SERVER_ADDRESS=0.0.0.0
    depends_on:
      - eureka-server
    networks:
      - microservices-network

  feed-service:
    build: ./feed-service
    container_name: feed-service
    ports:
      - "8083:8083"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SERVER_ADDRESS=0.0.0.0
    depends_on:
      - eureka-server
    networks:
      - microservices-network

  postgres:
    image: postgres:15-alpine
    container_name: postgres
    ports:
      - "5432:5432"  # Accessible from Windows
    environment:
      - POSTGRES_USER=postgres
      - POSTGRES_PASSWORD=postgres
      - POSTGRES_DB=socialdb
    volumes:
      - postgres-data:/var/lib/postgresql/data
    networks:
      - microservices-network

  redis:
    image: redis:7-alpine
    container_name: redis
    ports:
      - "6379:6379"  # Accessible from Windows
    networks:
      - microservices-network

networks:
  microservices-network:
    driver: bridge

volumes:
  postgres-data:
```

---

## Working Examples

### Example 1: Spring Boot Backend + React Frontend

#### Backend (Spring Boot)
```yaml
# application-docker.yml
server:
  address: 0.0.0.0
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://postgres:5432/socialdb
    username: postgres
    password: postgres
```

```yaml
# docker-compose.yml
version: '3.8'
services:
  backend:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
```

#### Frontend (React/Vite on Windows)
```javascript
// src/config/api.js
const API_BASE_URL = 'http://localhost:8080';

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});
```

### Example 2: Node.js Backend + Next.js Frontend

#### Backend (Node.js)
```javascript
// server.js
const express = require('express');
const cors = require('cors');
const app = express();

app.use(cors({ origin: 'http://localhost:3000' }));
app.use(express.json());

app.get('/api/users', (req, res) => {
  res.json({ users: [] });
});

app.listen(4000, '0.0.0.0', () => {
  console.log('API running on http://localhost:4000');
});
```

```yaml
# docker-compose.yml
version: '3.8'
services:
  api:
    build: .
    ports:
      - "4000:4000"
    environment:
      - NODE_ENV=production
```

#### Frontend (Next.js on Windows)
```javascript
// next.config.js
module.exports = {
  async rewrites() {
    return [
      {
        source: '/api/:path*',
        destination: 'http://localhost:4000/api/:path*',
      },
    ];
  },
};
```

### Example 3: Python FastAPI + Vite Frontend

#### Backend (FastAPI)
```python
# main.py
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

app = FastAPI()

app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:5173"],
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.get("/api/data")
def get_data():
    return {"message": "Hello from FastAPI"}

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
```

```dockerfile
# Dockerfile
FROM python:3.11-slim
WORKDIR /app
COPY requirements.txt .
RUN pip install -r requirements.txt
COPY . .
EXPOSE 8000
CMD ["uvicorn", "main:app", "--host", "0.0.0.0", "--port", "8000"]
```

```yaml
# docker-compose.yml
version: '3.8'
services:
  api:
    build: .
    ports:
      - "8000:8000"
```

#### Frontend (Vite on Windows)
```javascript
// src/api/client.js
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8000',
});

export const fetchData = async () => {
  const response = await api.get('/api/data');
  return response.data;
};
```

---

## Common Mistakes and Fixes

### ❌ Mistake 1: Backend Binds to 127.0.0.1

**Problem**: 
```yaml
server:
  address: 127.0.0.1  # Wrong!
```

**Fix**:
```yaml
server:
  address: 0.0.0.0  # Correct!
```

### ❌ Mistake 2: Port Not Published in Docker

**Problem**:
```yaml
services:
  api:
    build: .
    expose:
      - "8080"  # Only visible to other containers
```

**Fix**:
```yaml
services:
  api:
    build: .
    ports:
      - "8080:8080"  # Visible to Windows
```

### ❌ Mistake 3: CORS Not Configured

**Problem**: Frontend gets CORS errors when calling backend

**Fix** (Spring Boot):
```java
@Configuration
public class CorsConfig {
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                    .allowedOrigins("http://localhost:3000", "http://localhost:5173")
                    .allowedMethods("*")
                    .allowedHeaders("*")
                    .allowCredentials(true);
            }
        };
    }
}
```

### ❌ Mistake 4: Using WSL IP Instead of localhost

**Problem**:
```javascript
// Frontend trying to use WSL IP (changes on restart)
const API_URL = 'http://172.28.96.1:8080';
```

**Fix**:
```javascript
// Always use localhost from Windows
const API_URL = 'http://localhost:8080';
```

### ❌ Mistake 5: Firewall Blocking Connections

**Problem**: Windows Firewall blocks WSL connections

**Fix** (PowerShell as Admin):
```powershell
# Allow WSL through Windows Firewall
New-NetFirewallRule -DisplayName "WSL" -Direction Inbound -InterfaceAlias "vEthernet (WSL)" -Action Allow
```

### ❌ Mistake 6: Docker Not Using WSL 2 Backend

**Problem**: Docker Desktop using Hyper-V instead of WSL 2

**Fix**:
1. Open Docker Desktop Settings
2. Go to General
3. Check "Use the WSL 2 based engine"
4. Apply & Restart

### ❌ Mistake 7: Port Already in Use

**Problem**:
```
Error: bind: address already in use
```

**Fix** (Inside WSL):
```bash
# Find process using the port
sudo lsof -i :8080

# Kill the process
sudo kill -9 <PID>

# Or use different port
docker run -p 8081:8080 your-image
```

### ❌ Mistake 8: Container Networking Mode Wrong

**Problem**:
```yaml
services:
  api:
    network_mode: "host"  # Doesn't work in WSL2!
```

**Fix**:
```yaml
services:
  api:
    ports:
      - "8080:8080"  # Use port publishing instead
    networks:
      - app-network
```

### ❌ Mistake 9: Environment Variables Not Set

**Problem**: App doesn't know to bind to 0.0.0.0

**Fix**:
```yaml
services:
  api:
    environment:
      - HOST=0.0.0.0
      - PORT=8080
      - SERVER_ADDRESS=0.0.0.0
```

### ❌ Mistake 10: Frontend Using Wrong Protocol

**Problem**:
```javascript
// Frontend using HTTPS for local backend
const API_URL = 'https://localhost:8080';
```

**Fix**:
```javascript
// Use HTTP for local development
const API_URL = 'http://localhost:8080';
```

---

## Step-by-Step Verification Checklist

### Phase 1: WSL2 Setup Verification

```bash
# 1. Verify WSL2 is running
wsl --list --verbose
# Should show "Running" and version 2

# 2. Check WSL IP (from inside WSL)
hostname -I
# Note the IP (e.g., 172.28.96.1)

# 3. Test WSL to Windows connectivity
# Inside WSL:
python3 -m http.server 8888 --bind 0.0.0.0

# From Windows PowerShell:
curl http://localhost:8888
# Should get response

# Stop the test server (Ctrl+C in WSL)
```

✅ **Expected**: Windows can reach WSL via localhost

### Phase 2: Docker Installation Check

```bash
# Inside WSL - Check Docker is running
docker --version
docker ps

# Verify Docker is using WSL backend
# (From Windows) Check Docker Desktop settings
```

✅ **Expected**: Docker commands work in WSL

### Phase 3: Simple Container Test

```bash
# Inside WSL - Run nginx test
docker run -d --name nginx-test -p 8080:80 nginx:alpine

# From Windows PowerShell - Test access
curl http://localhost:8080

# Cleanup
docker stop nginx-test
docker rm nginx-test
```

✅ **Expected**: Nginx welcome page loads from Windows

### Phase 4: Backend Configuration Check

```bash
# 1. Check application configuration files
cat eureka-server/src/main/resources/application-docker.yml
# Verify: server.address: 0.0.0.0

cat api-gateway/src/main/resources/application-docker.yml
# Verify: server.address: 0.0.0.0

# 2. Check docker-compose.yml
cat docker-compose.yml
# Verify: ports section has "8080:8080" format
```

✅ **Expected**: All config files have `0.0.0.0` binding

### Phase 5: Build and Start Backend

```bash
# Inside WSL - Build and start services
docker-compose down -v
docker-compose build --no-cache
docker-compose up -d

# Check logs
docker-compose logs -f api-gateway
# Look for: "Started on 0.0.0.0:8080" or similar
```

✅ **Expected**: Services start without errors

### Phase 6: Container Network Test

```bash
# Check running containers
docker ps

# Test from inside WSL
curl http://localhost:8080/actuator/health
curl http://localhost:8761  # Eureka

# Check container networking
docker exec -it api-gateway sh
# Inside container:
wget -O- http://localhost:8080/actuator/health
# Should work

exit
```

✅ **Expected**: APIs respond in WSL

### Phase 7: Windows to Backend Test

```powershell
# From Windows PowerShell

# Test API Gateway
curl http://localhost:8080/actuator/health

# Test Eureka
curl http://localhost:8761

# Test specific endpoints
curl http://localhost:8080/api/users

# Check if port is listening
netstat -ano | findstr :8080
```

✅ **Expected**: All endpoints respond from Windows

### Phase 8: Frontend Integration Test

```javascript
// Create test HTML file on Windows
// test-api.html

<!DOCTYPE html>
<html>
<head>
    <title>API Test</title>
</head>
<body>
    <h1>Backend API Test</h1>
    <button onclick="testAPI()">Test API Connection</button>
    <pre id="result"></pre>

    <script>
        async function testAPI() {
            try {
                const response = await fetch('http://localhost:8080/actuator/health');
                const data = await response.json();
                document.getElementById('result').textContent = JSON.stringify(data, null, 2);
                console.log('✅ Success:', data);
            } catch (error) {
                document.getElementById('result').textContent = '❌ Error: ' + error.message;
                console.error('❌ Failed:', error);
            }
        }
    </script>
</body>
</html>
```

Open `test-api.html` in browser and click the button.

✅ **Expected**: API returns health status

### Phase 9: React/Vite Frontend Test

```bash
# On Windows - In your frontend project

# Update API endpoint
# src/config/api.js or similar
```

```javascript
const API_BASE_URL = 'http://localhost:8080';

export const api = axios.create({
  baseURL: API_BASE_URL,
});

// Test in your app
api.get('/actuator/health')
  .then(response => console.log('✅ Backend connected:', response.data))
  .catch(error => console.error('❌ Backend error:', error));
```

✅ **Expected**: Frontend can call backend APIs

### Phase 10: CORS Verification

```javascript
// From browser console (F12)
fetch('http://localhost:8080/api/users', {
  method: 'GET',
  headers: {
    'Content-Type': 'application/json',
  },
})
  .then(r => r.json())
  .then(data => console.log('✅ CORS works:', data))
  .catch(e => console.error('❌ CORS error:', e));
```

✅ **Expected**: No CORS errors in console

### Phase 11: Performance Check

```bash
# Inside WSL - Check resource usage
docker stats

# From Windows - Test response time
Measure-Command { curl http://localhost:8080/actuator/health }
```

✅ **Expected**: Response time < 500ms

### Phase 12: Restart Test

```bash
# Inside WSL - Restart everything
docker-compose restart

# Wait 30 seconds for services to start

# From Windows - Test again
curl http://localhost:8080/actuator/health
```

✅ **Expected**: Still works after restart

---

## Quick Troubleshooting Commands

### Check if Port is Accessible

```bash
# From WSL
curl http://localhost:8080/actuator/health

# From Windows PowerShell
curl http://localhost:8080/actuator/health

# From Windows (check port listening)
netstat -ano | findstr :8080
```

### Check Container Logs

```bash
# Inside WSL
docker-compose logs api-gateway
docker-compose logs --tail=50 -f  # Follow logs
```

### Check Container IP and Network

```bash
# Inside WSL
docker inspect api-gateway | grep IPAddress
docker network inspect social-backend_default
```

### Restart WSL2 (if needed)

```powershell
# From Windows PowerShell (Admin)
wsl --shutdown
wsl
```

### Check Docker Network

```bash
# Inside WSL
docker network ls
docker network inspect bridge
```

---

## Final Configuration Summary

### ✅ What Must Be Correct

1. **Backend Config**: `server.address: 0.0.0.0`
2. **Docker Compose**: `ports: - "8080:8080"`
3. **Frontend**: `API_URL = 'http://localhost:8080'`
4. **CORS**: Allow `http://localhost:3000` (or your frontend port)
5. **Docker Desktop**: WSL 2 backend enabled
6. **Firewall**: Allow WSL through Windows Firewall

### ✅ Your Project-Specific Checklist

For your Spring Boot microservices project:

1. **Add to all service configs**:
```yaml
server:
  address: 0.0.0.0
```

2. **Verify docker-compose.yml ports**:
```yaml
api-gateway:
  ports:
    - "8080:8080"  # Main gateway
eureka-server:
  ports:
    - "8761:8761"  # Service discovery
```

3. **Frontend React app**:
```javascript
const API_URL = 'http://localhost:8080';
```

4. **Test connectivity**:
```bash
# From Windows
curl http://localhost:8080/actuator/health
curl http://localhost:8761
```

---

## Additional Resources

### Useful Commands Reference

```bash
# WSL Management
wsl --list --verbose
wsl --shutdown
wsl --set-version <distro> 2

# Docker Commands
docker-compose up -d
docker-compose down
docker-compose logs -f
docker ps
docker stats

# Network Testing
curl -v http://localhost:8080
telnet localhost 8080
netstat -ano | findstr :8080
```

### Environment Variables

Create a `.env` file for docker-compose:

```bash
# .env
SERVER_ADDRESS=0.0.0.0
API_GATEWAY_PORT=8080
EUREKA_PORT=8761
POSTGRES_PORT=5432
REDIS_PORT=6379
```

### WSL Configuration

Create/edit `.wslconfig` in Windows home directory (`C:\Users\<username>\.wslconfig`):

```ini
[wsl2]
memory=4GB
processors=2
localhostForwarding=true
```

---

## Success Indicators

You've configured everything correctly when:

✅ You can access `http://localhost:8080` from Windows browser
✅ Your React frontend can call backend APIs
✅ No CORS errors in browser console
✅ Backend logs show requests coming from frontend
✅ Configuration persists after WSL/Docker restart
✅ All services register with Eureka
✅ Response times are acceptable (< 500ms)

---

## Need Help?

If you're still having issues after following this guide:

1. Check the error logs: `docker-compose logs -f`
2. Verify each step in the checklist
3. Test with the simple nginx example first
4. Check Windows Firewall settings
5. Ensure Docker Desktop is using WSL 2 backend

**Most common issue**: Forgot to set `server.address: 0.0.0.0` in application config!

---


