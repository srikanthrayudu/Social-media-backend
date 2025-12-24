# Script Output Example

This document shows what you'll see when running `./run-local-complete.sh`

## Infrastructure Startup

```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
  Starting Infrastructure Services
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

[1/5] PostgreSQL
ℹ Starting PostgreSQL server...
✓ PostgreSQL is already running on port 5432
✓ PostgreSQL databases ready: authdb, userdb, mediadb (all on port 5432)

[2/5] MongoDB
ℹ Starting MongoDB...
✓ MongoDB is already running
✓ MongoDB ready on port 27017

[3/5] Redis
ℹ Starting Redis...
✓ Redis is already running on port 6379

[4/5] RabbitMQ
ℹ Starting RabbitMQ...
✓ RabbitMQ is already running
✓ RabbitMQ started on port 5672 (management: 15672)

[5/5] MinIO
ℹ Starting MinIO...
✓ MinIO is already running on port 9000

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
✓ All infrastructure services started successfully!
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```

## Build Process

```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
  Building Services
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

ℹ Building all Java services with Maven...
This may take a few minutes on first run...

Running: mvn clean install -DskipTests

Building auth-service
Building user-service
Building media-service
Building feed-service
Building comment-service
Building social-graph-service
Building messaging-service
Building api-gateway
BUILD SUCCESS

✓ All Java services built successfully
ℹ Full build log: /home/user/logs/local/build.log

ℹ Installing Python dependencies for ML model...
✓ ML model dependencies installed
```

## Service Startup (One by One)

### Service 1: auth-service

```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
  Starting Application Services
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

┌─────────────────────────────────────────────────────────────┐
│  Starting: auth-service (Port: 8084)
└─────────────────────────────────────────────────────────────┘

Command: mvn spring-boot:run -Dspring-boot.run.profiles=local
Log: /home/user/logs/local/auth-service.log

Process started (PID: 12345)

⏳ Waiting for health check...
   ..........
   ✓ Health check passed after 18s

✓✓✓ auth-service is HEALTHY and RUNNING on port 8084 ✓✓✓

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```

### Service 2: user-service

```
┌─────────────────────────────────────────────────────────────┐
│  Starting: user-service (Port: 8081)
└─────────────────────────────────────────────────────────────┘

Command: mvn spring-boot:run -Dspring-boot.run.profiles=local
Log: /home/user/logs/local/user-service.log

Process started (PID: 12346)

⏳ Waiting for health check...
   .............
   ✓ Health check passed after 26s

✓✓✓ user-service is HEALTHY and RUNNING on port 8081 ✓✓✓

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```

### Service 3: ml-model

```
┌─────────────────────────────────────────────────────────────┐
│  Starting: ml-model (Port: 5000)
└─────────────────────────────────────────────────────────────┘

Command: python3 main.py
Log: /home/user/logs/local/ml-model.log

Process started (PID: 12347)

⏳ Waiting for health check...
   ......
   ✓ Health check passed after 12s

✓✓✓ ml-model is HEALTHY and RUNNING on port 5000 ✓✓✓

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```

### Service 4: media-service

```
┌─────────────────────────────────────────────────────────────┐
│  Starting: media-service (Port: 8082)
└─────────────────────────────────────────────────────────────┘

Command: mvn spring-boot:run -Dspring-boot.run.profiles=local
Log: /home/user/logs/local/media-service.log

Process started (PID: 12348)

⏳ Waiting for health check...
   ..............
   ✓ Health check passed after 28s

✓✓✓ media-service is HEALTHY and RUNNING on port 8082 ✓✓✓

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```

... (continues for all services)

## If a Service Fails

```
┌─────────────────────────────────────────────────────────────┐
│  Starting: feed-service (Port: 8083)
└─────────────────────────────────────────────────────────────┘

Command: mvn spring-boot:run -Dspring-boot.run.profiles=local
Log: /home/user/logs/local/feed-service.log

Process started (PID: 12352)

⏳ Waiting for health check...
   ..................
   Still waiting... (40s/120s)
   ..................
   Still waiting... (60s/120s)
   ..................
   ✗ Health check timed out after 120s

✗✗✗ feed-service FAILED to start on port 8083 ✗✗✗

Last 20 lines of log:
[ERROR] Failed to connect to database
[ERROR] Connection refused: localhost:5432
[ERROR] Application startup failed
...

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

ℹ Full logs at: /home/user/logs/local/feed-service.log
Continue with remaining services? (y/n) 
```

## Final Summary

```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
  Service Startup Summary
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Service Status Report:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SERVICE                        STATUS          TIME       PORT      
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
auth-service                   ✓ SUCCESS       18s        8084      
user-service                   ✓ SUCCESS       26s        8081      
ml-model                       ✓ SUCCESS       12s        5000      
media-service                  ✓ SUCCESS       28s        8082      
comment-service                ✓ SUCCESS       24s        8085      
social-graph-service           ✓ SUCCESS       25s        8086      
messaging-service              ✓ SUCCESS       23s        8087      
feed-service                   ✗ FAILED        122s       8083      
api-gateway                    ✓ SUCCESS       22s        8080      
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

⚠ 8 services started, 1 failed
Check logs in: /home/user/logs/local
```

## Service URLs

```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
  Service URLs
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Application Endpoints:
  API Gateway:         http://localhost:8080
  Auth Service:        http://localhost:8084
  User Service:        http://localhost:8081
  Media Service:       http://localhost:8082
  Feed Service:        http://localhost:8083
  Comment Service:     http://localhost:8085
  Social Graph:        http://localhost:8086
  Messaging Service:   http://localhost:8087
  ML Model:            http://localhost:5000

Infrastructure Dashboards:
  RabbitMQ Management: http://localhost:15672 (guest/guest)
  MinIO Console:       http://localhost:9001 (minioadmin/minioadmin)

Logs:
  Log directory:       /home/user/logs/local
  View all logs:       tail -f /home/user/logs/local/*.log
```

## Key Features

1. **Sequential Execution**: Each service starts one after another on screen
2. **Visual Progress**: Dots show health check progress (. = 2 seconds)
3. **Success/Failure Indication**: Clear ✓ or ✗ for each service
4. **Timing Information**: Shows how long each service took to start
5. **Detailed Logs**: All output saved to individual log files
6. **Error Handling**: Shows last 20 lines if service fails
7. **Final Summary Table**: Complete overview at the end
8. **Color Coding**: 
   - Green = Success
   - Red = Failure
   - Yellow = Warning
   - Blue = Info
   - Cyan = Section headers

## Where Logs Are Stored

All detailed logs are in: `logs/local/`

- `logs/local/build.log` - Maven build output
- `logs/local/auth-service.log` - Auth service output
- `logs/local/user-service.log` - User service output
- `logs/local/ml-model.log` - ML model output
- `logs/local/media-service.log` - Media service output
- `logs/local/feed-service.log` - Feed service output
- `logs/local/comment-service.log` - Comment service output
- `logs/local/social-graph-service.log` - Social graph output
- `logs/local/messaging-service.log` - Messaging service output
- `logs/local/api-gateway.log` - API gateway output
- `logs/local/minio.log` - MinIO output
- `logs/local/pids.txt` - Process IDs for cleanup

## Viewing Logs

```bash
# View all logs in real-time
tail -f logs/local/*.log

# View specific service
tail -f logs/local/auth-service.log

# Search for errors
grep -i error logs/local/*.log

# View last 50 lines of failed service
tail -n 50 logs/local/feed-service.log
```

