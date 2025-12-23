# Container Logging - Complete Guide

**Date:** December 23, 2025

## Overview

All microservices are configured with comprehensive logging that works seamlessly with container orchestration platforms (Docker, Podman, Kubernetes).

## Current Logging Configuration

### Application-Level Logging (Spring Boot)

All services use **Logback** (Spring Boot default) with configuration in `application.yml`:

```yaml
logging:
  level:
    root: INFO
    com.pm.<service>: DEBUG
    org.springframework: INFO
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
```

### Container-Level Logging

Containers log to **STDOUT/STDERR** which is captured by:
- **Podman/Docker**: `podman logs <container>`
- **Kubernetes**: `kubectl logs <pod>`
- **Log aggregators**: Fluentd, Logstash, Filebeat

## Log Levels by Service

| Service | Default Level | Service Package Level |
|---------|---------------|----------------------|
| **api-gateway** | INFO | com.pm.apigateway: DEBUG |
| **auth-service** | INFO | com.pm.authservice: DEBUG |
| **comment-service** | INFO | com.example.commentservice: DEBUG |
| **feed-service** | INFO | com.pm.feedservice: DEBUG |
| **media-service** | INFO | com.pm.mediaservice: DEBUG |
| **messaging-service** | INFO | com.pm.messagingservice: DEBUG |
| **social-graph-service** | INFO | com.example.socialgraphservice: DEBUG |
| **user-service** | INFO | com.pm.userservice: DEBUG |

## Logging Best Practices (Already Implemented)

### ✅ 1. Console Logging (STDOUT)
All services log to console (captured by container runtime):

```java
// Logs go to STDOUT automatically
logger.info("User {} logged in", userId);
logger.error("Failed to process request", exception);
```

### ✅ 2. Structured Log Format
Clean, parseable format:
```
2025-12-23 10:30:45 - User 12345 logged in
2025-12-23 10:30:46 - [http-nio-8081-exec-1] INFO  c.p.u.UserController - Processing login request
```

### ✅ 3. Dynamic Log Levels
Can override via environment variables:

```bash
# Override log level at runtime
podman run -e LOGGING_LEVEL_ROOT=DEBUG user-service:latest

# Override specific package
podman run -e LOGGING_LEVEL_COM_PM_USERSERVICE=TRACE user-service:latest
```

## Enhanced JAVA_OPTS for Logging

Our standardized Containerfiles already support JVM logging via JAVA_OPTS:

```bash
# Enable GC logging
podman run -e JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -Xlog:gc*:stdout:time,level,tags" user-service

# Enable JVM startup logging
podman run -e JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -Xlog:os,container=trace:stdout" user-service

# Enable all JVM logging (debug)
podman run -e JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -Xlog:all=debug:stdout" user-service
```

## Viewing Logs

### Podman/Docker

```bash
# View logs in real-time
podman logs -f user-service

# View last 100 lines
podman logs --tail 100 user-service

# View logs since specific time
podman logs --since 10m user-service

# View logs with timestamps
podman logs -t user-service

# Follow logs from multiple containers
podman logs -f user-service auth-service feed-service
```

### Docker Compose / Podman Compose

```bash
# All services
podman-compose logs -f

# Specific service
podman-compose logs -f user-service

# Last 50 lines
podman-compose logs --tail 50

# Specific time range
podman-compose logs --since 2025-12-23T10:00:00
```

### Kubernetes

```bash
# Pod logs
kubectl logs pod/user-service-7d4f5c8b9-xyz12

# Follow logs
kubectl logs -f pod/user-service-7d4f5c8b9-xyz12

# Previous container logs (if crashed)
kubectl logs -p pod/user-service-7d4f5c8b9-xyz12

# Specific container in pod
kubectl logs pod/user-service-7d4f5c8b9-xyz12 -c user-service

# All pods in deployment
kubectl logs deployment/user-service --all-containers=true

# Stream logs from all pods
kubectl logs -f deployment/user-service
```

## Log Aggregation

### Option 1: Centralized Logging with ELK Stack

```yaml
# docker-compose.yml
version: '3.8'

services:
  # Your services...
  user-service:
    build: ./user-service
    logging:
      driver: "json-file"
      options:
        max-size: "10m"
        max-file: "3"

  # ELK Stack
  elasticsearch:
    image: docker.elastic.co/elasticsearch/elasticsearch:8.11.0
    environment:
      - discovery.type=single-node
    ports:
      - "9200:9200"

  logstash:
    image: docker.elastic.co/logstash/logstash:8.11.0
    volumes:
      - ./logstash.conf:/usr/share/logstash/pipeline/logstash.conf
    depends_on:
      - elasticsearch

  kibana:
    image: docker.elastic.co/kibana/kibana:8.11.0
    ports:
      - "5601:5601"
    depends_on:
      - elasticsearch
```

### Option 2: Fluentd

```yaml
services:
  user-service:
    build: ./user-service
    logging:
      driver: "fluentd"
      options:
        fluentd-address: localhost:24224
        tag: user-service

  fluentd:
    image: fluent/fluentd:latest
    ports:
      - "24224:24224"
    volumes:
      - ./fluentd.conf:/fluentd/etc/fluent.conf
```

### Option 3: Loki + Grafana

```yaml
services:
  user-service:
    build: ./user-service
    logging:
      driver: "json-file"

  loki:
    image: grafana/loki:latest
    ports:
      - "3100:3100"

  promtail:
    image: grafana/promtail:latest
    volumes:
      - /var/lib/docker/containers:/var/lib/docker/containers:ro
      - ./promtail.yaml:/etc/promtail/config.yaml
    command: -config.file=/etc/promtail/config.yaml

  grafana:
    image: grafana/grafana:latest
    ports:
      - "3000:3000"
```

## Log Rotation (Built-in)

### Docker/Podman Default

Containers use JSON file logging with automatic rotation:

```bash
# Configure in daemon
# /etc/containers/containers.conf (Podman)
[engine]
log_driver = "json-file"
log_size_max = "10m"
log_max_files = 3
```

### Per-Service Configuration

```yaml
# docker-compose.yml
services:
  user-service:
    build: ./user-service
    logging:
      driver: "json-file"
      options:
        max-size: "10m"      # Rotate after 10MB
        max-file: "3"        # Keep 3 files
        compress: "true"     # Compress rotated files
```

## Application Log Levels by Environment

### Development (application-dev.yml)

```yaml
logging:
  level:
    root: DEBUG
    com.pm.userservice: TRACE
    org.springframework: DEBUG
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```

### Staging (application-staging.yml)

```yaml
logging:
  level:
    root: INFO
    com.pm.userservice: DEBUG
    org.springframework: INFO
```

### Production (application-prod.yml)

```yaml
logging:
  level:
    root: WARN
    com.pm.userservice: INFO
    org.springframework: WARN
    org.hibernate: WARN
```

## Environment Variable Overrides

All Spring Boot logging can be overridden via environment variables:

```bash
# Root level
-e LOGGING_LEVEL_ROOT=DEBUG

# Specific package
-e LOGGING_LEVEL_COM_PM_USERSERVICE=TRACE

# Framework
-e LOGGING_LEVEL_ORG_SPRINGFRAMEWORK=DEBUG

# SQL
-e LOGGING_LEVEL_ORG_HIBERNATE_SQL=DEBUG

# Console pattern
-e LOGGING_PATTERN_CONSOLE="%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
```

## Common Logging Scenarios

### Scenario 1: Debug a Failing Service

```bash
# Start with debug logging
podman run -d \
  -e LOGGING_LEVEL_ROOT=DEBUG \
  -e LOGGING_LEVEL_COM_PM_USERSERVICE=TRACE \
  user-service:latest

# View logs
podman logs -f <container-id>
```

### Scenario 2: Monitor Performance

```bash
# Enable performance logging
podman run -d \
  -e JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Xlog:gc*:stdout:time" \
  -e LOGGING_LEVEL_COM_PM_USERSERVICE_PERFORMANCE=DEBUG \
  user-service:latest
```

### Scenario 3: Troubleshoot Database Issues

```bash
# Enable SQL logging
podman run -d \
  -e LOGGING_LEVEL_ORG_HIBERNATE_SQL=DEBUG \
  -e LOGGING_LEVEL_ORG_HIBERNATE_TYPE=TRACE \
  user-service:latest
```

### Scenario 4: API Gateway Routing Issues

```bash
# Enable gateway routing logs
podman run -d \
  -e LOGGING_LEVEL_ORG_SPRINGFRAMEWORK_CLOUD_GATEWAY=DEBUG \
  -e LOGGING_LEVEL_ORG_SPRINGFRAMEWORK_WEB=DEBUG \
  api-gateway:latest
```

## Log Analysis Commands

### Search logs for errors

```bash
# Podman
podman logs user-service 2>&1 | grep -i error

# Multiple keywords
podman logs user-service 2>&1 | grep -iE "error|exception|failed"

# With context (5 lines before/after)
podman logs user-service 2>&1 | grep -C 5 -i error
```

### Count error occurrences

```bash
podman logs user-service 2>&1 | grep -c "ERROR"
```

### Filter by time range

```bash
# Since specific time
podman logs --since 2025-12-23T10:00:00 user-service

# Last 1 hour
podman logs --since 1h user-service

# Between timestamps
podman logs --since 2025-12-23T10:00:00 --until 2025-12-23T11:00:00 user-service
```

### Export logs to file

```bash
# All logs
podman logs user-service > user-service.log 2>&1

# With timestamps
podman logs -t user-service > user-service-$(date +%Y%m%d-%H%M%S).log 2>&1

# Filtered logs
podman logs user-service 2>&1 | grep ERROR > errors.log
```

## Structured Logging (Optional Enhancement)

For better log parsing, consider adding structured JSON logging:

### Add Logback JSON encoder dependency (pom.xml)

```xml
<dependency>
    <groupId>net.logstash.logback</groupId>
    <artifactId>logstash-logback-encoder</artifactId>
    <version>7.4</version>
</dependency>
```

### Configure JSON output (logback-spring.xml)

```xml
<configuration>
    <appender name="JSON" class="ch.qos.logback.core.ConsoleAppender">
        <encoder class="net.logstash.logback.encoder.LogstashEncoder">
            <includeContext>false</includeContext>
            <includeMdc>true</includeMdc>
            <fieldNames>
                <timestamp>timestamp</timestamp>
                <message>message</message>
                <logger>logger</logger>
                <level>level</level>
            </fieldNames>
        </encoder>
    </appender>
    
    <root level="INFO">
        <appender-ref ref="JSON"/>
    </root>
</configuration>
```

### JSON output example

```json
{
  "timestamp": "2025-12-23T10:30:45.123Z",
  "level": "INFO",
  "logger": "com.pm.userservice.UserController",
  "message": "User 12345 logged in",
  "thread": "http-nio-8081-exec-1",
  "service": "user-service",
  "traceId": "abc123xyz789"
}
```

## Monitoring & Alerting

### Health Check Logs

Health checks already log to container runtime:

```bash
# View health check status
podman inspect user-service | jq '.[0].State.Health'

# Health check logs
podman inspect user-service | jq '.[0].State.Health.Log'
```

### Log-based Alerts (Example with Prometheus)

```yaml
# prometheus-alerts.yml
groups:
  - name: application_errors
    rules:
      - alert: HighErrorRate
        expr: rate(log_messages_total{level="error"}[5m]) > 10
        for: 5m
        annotations:
          summary: "High error rate detected"
          description: "{{ $labels.service }} has {{ $value }} errors/sec"
```

## Log Security

### Do NOT log sensitive data

```java
// ❌ BAD - Logs password
logger.info("User login: {}", loginRequest);

// ✅ GOOD - Sanitized
logger.info("User login: username={}", loginRequest.getUsername());
```

### Mask sensitive fields

```java
@ToString(exclude = {"password", "token", "secret"})
public class LoginRequest {
    private String username;
    private String password;
}
```

## Summary

### ✅ What's Already Configured

1. **Console Logging** - All logs go to STDOUT (container-friendly)
2. **Appropriate Log Levels** - INFO for root, DEBUG for service packages
3. **Clean Format** - Timestamp + message format
4. **Dynamic Overrides** - Via environment variables
5. **JVM Logging** - Via JAVA_OPTS
6. **Health Checks** - Monitored and logged

### ✅ What Works Out-of-the-Box

1. `podman logs <container>` - View all logs
2. `podman-compose logs` - View compose logs
3. `kubectl logs` - View Kubernetes logs
4. Log rotation - Automatic
5. Log aggregation - Ready for ELK/Loki/Fluentd

### 🔧 Optional Enhancements

1. **JSON structured logging** - Better for parsing
2. **Distributed tracing** - Add Spring Cloud Sleuth
3. **Correlation IDs** - Track requests across services
4. **Log aggregation** - Deploy ELK/Loki stack
5. **Real-time alerting** - Based on log patterns

## Quick Reference

| Task | Command |
|------|---------|
| View logs | `podman logs user-service` |
| Follow logs | `podman logs -f user-service` |
| Last 100 lines | `podman logs --tail 100 user-service` |
| Since 10 min | `podman logs --since 10m user-service` |
| Search errors | `podman logs user-service 2>&1 \| grep ERROR` |
| Export logs | `podman logs user-service > logs.txt 2>&1` |
| Debug level | `podman run -e LOGGING_LEVEL_ROOT=DEBUG ...` |
| Enable GC logs | `podman run -e JAVA_OPTS="... -Xlog:gc*:stdout" ...` |

---

**Status:** ✅ Logging fully configured and container-ready  
**Log Destination:** STDOUT/STDERR (captured by container runtime)  
**Log Rotation:** Automatic (managed by container runtime)  
**Aggregation:** Ready for ELK, Loki, Fluentd, or any log collector  
**Monitoring:** Compatible with Prometheus, Grafana, and alerting systems


