# Observability Stack Setup Guide

## 📊 Overview

Complete Prometheus + Grafana observability stack for the Social Media Backend microservices.

---

## 🚀 Quick Start

### 1. Start Monitoring Stack

```bash
# Start main services first
cd /home/srikanth-r/Desktop/social-media-backend
podman-compose -f podman-compose.yml up -d

# Start monitoring stack
podman-compose -f monitoring/docker-compose.monitoring.yml up -d
```

### 2. Access Dashboards

- **Grafana**: http://localhost:3000
  - Username: `admin`
  - Password: `admin` (change on first login)

- **Prometheus**: http://localhost:9090
- **AlertManager**: http://localhost:9093
- **cAdvisor**: http://localhost:8080

---

## 📦 Components

### Prometheus (Port 9090)
- **Purpose**: Metrics collection and storage
- **Data Retention**: 30 days
- **Scrape Interval**: 15 seconds
- **Monitored Services**:
  - All 6 Java microservices
  - Python ML model
  - PostgreSQL (3 instances)
  - Redis
  - MongoDB
  - RabbitMQ
  - MinIO
  - Host metrics (Node Exporter)
  - Container metrics (cAdvisor)

### Grafana (Port 3000)
- **Purpose**: Visualization and dashboards
- **Features**:
  - Pre-configured Prometheus datasource
  - Auto-provisioned dashboards
  - Custom alerting
  - Team collaboration

### AlertManager (Port 9093)
- **Purpose**: Alert routing and management
- **Features**:
  - Slack notifications
  - Email alerts (configurable)
  - Alert grouping
  - Alert silencing

### Node Exporter (Port 9100)
- **Purpose**: Host-level metrics
- **Metrics**: CPU, Memory, Disk, Network

### cAdvisor (Port 8080)
- **Purpose**: Container metrics
- **Metrics**: Container CPU, memory, network, disk

---

## 🔧 Configuration

### Spring Boot Services

Add Prometheus metrics to your Spring Boot services:

1. **Add Maven dependency** (already configured if using Spring Actuator):
```xml
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

2. **Enable metrics in `application.yml`**:
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
    tags:
      application: ${spring.application.name}
```

### Python ML Model

Add Prometheus metrics to Flask app:

```python
from prometheus_client import Counter, Histogram, generate_latest
from flask import Response

# Metrics
REQUEST_COUNT = Counter('ml_requests_total', 'Total ML requests')
REQUEST_LATENCY = Histogram('ml_request_duration_seconds', 'Request latency')

@app.route('/metrics')
def metrics():
    return Response(generate_latest(), mimetype='text/plain')
```

---

## 📈 Default Dashboards

### 1. Services Overview
- Service health status
- Request rates
- Response times
- Error rates

### 2. JVM Metrics
- Heap memory usage
- GC activity
- Thread count
- CPU usage

### 3. Database Metrics
- Connection pool usage
- Query performance
- Active connections

### 4. Infrastructure
- Host CPU/Memory
- Container resources
- Disk usage
- Network traffic

---

## 🚨 Alert Rules

### Critical Alerts
- **ServiceDown**: Service unavailable > 1 minute
- **HighErrorRate**: Error rate > 5% for 5 minutes
- **DatabaseConnectionPoolExhaustion**: Pool > 90% for 2 minutes

### Warning Alerts
- **HighCPUUsage**: CPU > 80% for 5 minutes
- **HighMemoryUsage**: Heap > 85% for 5 minutes
- **HighResponseTime**: P95 > 1 second for 5 minutes
- **DiskSpaceLow**: Disk < 20%

### Business Alerts
- **UnusualRequestRate**: Request rate change > 50%
- **HighFailedUploadRate**: Failed uploads > 10%

---

## 🔔 Notifications

### Slack Setup

1. Create a Slack Incoming Webhook:
   - Go to https://api.slack.com/apps
   - Create new app → Incoming Webhooks
   - Copy webhook URL

2. Update AlertManager config:
```yaml
# monitoring/alertmanager/config.yml
global:
  slack_api_url: 'https://hooks.slack.com/services/YOUR/SLACK/WEBHOOK'
```

3. Restart AlertManager:
```bash
podman-compose -f monitoring/docker-compose.monitoring.yml restart alertmanager
```

### Email Setup (Optional)

Uncomment email configuration in `monitoring/alertmanager/config.yml`:
```yaml
smtp_smarthost: 'smtp.gmail.com:587'
smtp_from: 'alerts@yourdomain.com'
smtp_auth_username: 'your-email@gmail.com'
smtp_auth_password: 'your-app-password'
```

---

## 📊 Key Metrics to Monitor

### Application Metrics
- `http_server_requests_seconds_count` - Request count
- `http_server_requests_seconds_sum` - Response time
- `jvm_memory_used_bytes` - Memory usage
- `hikaricp_connections_active` - DB connections

### Infrastructure Metrics
- `node_cpu_seconds_total` - CPU usage
- `node_memory_MemAvailable_bytes` - Available memory
- `node_disk_io_time_seconds_total` - Disk I/O
- `container_memory_usage_bytes` - Container memory

### Database Metrics
- `pg_stat_database_numbackends` - PostgreSQL connections
- `redis_connected_clients` - Redis connections
- `mongodb_connections` - MongoDB connections

---

## 🎯 Common Queries

### Request Rate
```promql
rate(http_server_requests_seconds_count[5m])
```

### Error Rate
```promql
rate(http_server_requests_seconds_count{status=~"5.."}[5m])
```

### Response Time P95
```promql
histogram_quantile(0.95, sum(rate(http_server_requests_seconds_bucket[5m])) by (le))
```

### Memory Usage
```promql
jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"} * 100
```

### CPU Usage
```promql
100 - (avg by(instance) (rate(process_cpu_seconds_total[5m])) * 100)
```

---

## 🔍 Troubleshooting

### Prometheus Not Scraping Services

1. Check service health:
```bash
curl http://localhost:8080/actuator/health
```

2. Check Prometheus targets:
```
http://localhost:9090/targets
```

3. Verify network connectivity:
```bash
podman exec -it prometheus wget -O- http://api-gateway:8080/actuator/prometheus
```

### Grafana Not Showing Data

1. Check Prometheus datasource:
   - Grafana → Configuration → Data Sources
   - Test connection

2. Verify Prometheus has data:
```
http://localhost:9090/graph
```

3. Check time range in Grafana dashboard

### Alerts Not Firing

1. Check AlertManager:
```
http://localhost:9093
```

2. Verify alert rules:
```
http://localhost:9090/alerts
```

3. Check AlertManager logs:
```bash
podman logs alertmanager
```

---

## 📚 Best Practices

### 1. Dashboard Organization
- Create separate dashboards per service
- Use variables for dynamic filtering
- Set appropriate time ranges
- Add annotations for deployments

### 2. Alert Tuning
- Start with conservative thresholds
- Adjust based on baseline metrics
- Avoid alert fatigue
- Use alert silencing for maintenance

### 3. Data Retention
- Prometheus: 30 days (configurable)
- Consider long-term storage (Thanos, Cortex)
- Export historical data periodically

### 4. Performance
- Use recording rules for heavy queries
- Limit cardinality of metrics
- Sample high-frequency metrics
- Use appropriate scrape intervals

---

## 🔄 Maintenance

### Backup Grafana Dashboards
```bash
# Export dashboards
curl -X GET http://admin:admin@localhost:3000/api/search?query=& > dashboards.json
```

### Clean Up Old Data
```bash
# Remove Prometheus data older than retention
podman exec -it prometheus promtool tsdb clean-tombstones
```

### Update Monitoring Stack
```bash
podman-compose -f monitoring/docker-compose.monitoring.yml pull
podman-compose -f monitoring/docker-compose.monitoring.yml up -d
```

---

## 📖 Resources

- [Prometheus Documentation](https://prometheus.io/docs/)
- [Grafana Documentation](https://grafana.com/docs/)
- [Spring Boot Metrics](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html#actuator.metrics)
- [Micrometer Registry](https://micrometer.io/docs/registry/prometheus)

---

**Status**: ✅ Ready to Use  
**Last Updated**: December 21, 2025

