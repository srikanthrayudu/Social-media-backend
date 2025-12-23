# Complete Observability Stack for Social Media Backend

## 📊 Overview

A comprehensive, production-ready observability stack using open-source tools:

- **Metrics**: Prometheus
- **Visualization**: Grafana OSS
- **Tracing**: OpenTelemetry + Jaeger
- **Logging**: Fluent Bit + OpenSearch
- **Alerting**: Alertmanager

---

## 🚀 Quick Start

### Option 1: Use the startup script (Recommended)

```bash
cd /home/srikanth-r/Desktop/social-media-backend/monitoring
./start-monitoring.sh
```

### Option 2: Manual start

```bash
cd /home/srikanth-r/Desktop/social-media-backend/monitoring
podman-compose -f podman-compose.monitoring.yml up -d
```

### Check Status

```bash
./check-monitoring-status.sh
```

---

## 🎯 Access Points

| Service | URL | Credentials | Purpose |
|---------|-----|-------------|---------|
| **Grafana** | http://localhost:3000 | admin / admin | Metrics & Visualization |
| **Prometheus** | http://localhost:9090 | None | Metrics Database |
| **Jaeger** | http://localhost:16686 | None | Distributed Tracing |
| **OpenSearch** | https://localhost:9200 | admin / Admin@123 | Log Storage |
| **OpenSearch Dashboards** | http://localhost:5601 | None | Log Visualization |
| **Alertmanager** | http://localhost:9093 | None | Alert Management |
| **cAdvisor** | http://localhost:8080 | None | Container Metrics |
| **Node Exporter** | http://localhost:9100 | None | Host Metrics |

---

## 📦 Stack Components

### 1. Prometheus (Metrics Collection)
- **Port**: 9090
- **Purpose**: Collects and stores time-series metrics
- **Data Retention**: 30 days
- **Scrape Interval**: 15 seconds

**Monitored Services**:
- ✅ API Gateway, Auth, User, Media, Feed, Messaging Services
- ✅ Python ML Model
- ✅ PostgreSQL (3 instances)
- ✅ Redis, MongoDB, RabbitMQ, MinIO
- ✅ OpenTelemetry Collector, Jaeger, Fluent Bit, OpenSearch
- ✅ Host metrics (Node Exporter)
- ✅ Container metrics (cAdvisor)

### 2. Grafana OSS (Visualization)
- **Port**: 3000
- **Purpose**: Visualize metrics, traces, and logs
- **Features**: 
  - Pre-configured dashboards
  - Multi-datasource support (Prometheus, Jaeger, OpenSearch)
  - Correlation between metrics, traces, and logs

### 3. Jaeger (Distributed Tracing)
- **UI Port**: 16686
- **OTLP gRPC**: 4317
- **OTLP HTTP**: 4318
- **Purpose**: Track requests across microservices
- **Storage**: Badger (persistent)

### 4. OpenTelemetry Collector
- **Health Check**: 13133
- **Purpose**: Collects, processes, and exports telemetry data
- **Pipelines**: Traces → Jaeger, Metrics → Prometheus

### 5. OpenSearch (Log Storage)
- **Port**: 9200
- **Purpose**: Stores and indexes application logs
- **Features**: Full-text search, aggregations, analytics

### 6. OpenSearch Dashboards
- **Port**: 5601
- **Purpose**: Visualize and analyze logs
- **Index Pattern**: fluent-bit-*

### 7. Fluent Bit (Log Collection)
- **Forward Port**: 24224
- **HTTP API**: 2020
- **Purpose**: Collects logs from containers and forwards to OpenSearch
- **Features**: Log parsing, filtering, enrichment

### 8. Alertmanager
- **Port**: 9093
- **Purpose**: Handles alerts from Prometheus
- **Features**: Grouping, silencing, routing, inhibition

---

## 📚 Documentation

### Getting Started
- **[QUICKSTART.md](QUICKSTART.md)** - 5-minute quick start guide
- **[MONITORING_STACK_GUIDE.md](MONITORING_STACK_GUIDE.md)** - Complete monitoring stack documentation
- **[SPRING_BOOT_INTEGRATION.md](SPRING_BOOT_INTEGRATION.md)** - Integrate Spring Boot services

### Configuration Files
- `podman-compose.monitoring.yml` - Main compose file
- `prometheus/prometheus.yml` - Prometheus scrape configuration
- `prometheus/alerts.yml` - Alert rules
- `alertmanager/config.yml` - Alert routing and receivers
- `grafana/provisioning/` - Grafana datasources and dashboards
- `otel-collector/otel-collector-config.yml` - OpenTelemetry configuration
- `fluent-bit/fluent-bit.conf` - Log collection configuration

### Scripts
- `start-monitoring.sh` - Start the monitoring stack
- `stop-monitoring.sh` - Stop the monitoring stack
- `check-monitoring-status.sh` - Check status of all services

---

## 🎓 Getting Started

### 1. Start the Stack

```bash
cd monitoring
./start-monitoring.sh
```

### 2. Verify Everything is Running

```bash
./check-monitoring-status.sh
```

You should see ✓ for all services.

### 3. Explore the Dashboards

**Grafana** (http://localhost:3000):
- Login: admin / admin
- Browse dashboards → "Social Media Backend - Overview"

**Jaeger** (http://localhost:16686):
- Select a service
- Click "Find Traces"

**OpenSearch Dashboards** (http://localhost:5601):
- Stack Management → Index Patterns → Create `fluent-bit-*`
- Discover → View logs

### 4. Integrate Your Services

See [SPRING_BOOT_INTEGRATION.md](SPRING_BOOT_INTEGRATION.md) for detailed instructions.

Quick setup for Spring Boot:

1. Add dependencies to `pom.xml`:
```xml
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing-bridge-otel</artifactId>
</dependency>
```

2. Configure `application.yml`:
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  tracing:
    sampling:
      probability: 1.0

otel:
  exporter:
    otlp:
      endpoint: http://otel-collector:4317
```

3. Add to `podman-compose.yml`:
```yaml
environment:
  - OTEL_EXPORTER_OTLP_ENDPOINT=http://otel-collector:4317
logging:
  driver: fluentd
  options:
    fluentd-address: localhost:24224
```

---

## 📊 Key Features

### Three Pillars of Observability

#### 1. Metrics (Prometheus + Grafana)
- ✅ Request rates, latencies, error rates
- ✅ JVM memory, CPU, threads
- ✅ Database connection pools
- ✅ Cache hit rates
- ✅ Custom business metrics
- ✅ Infrastructure metrics (host, containers)

#### 2. Traces (OpenTelemetry + Jaeger)
- ✅ Distributed request tracing
- ✅ Service dependency mapping
- ✅ Performance bottleneck identification
- ✅ Error root cause analysis
- ✅ Correlation with metrics and logs

#### 3. Logs (Fluent Bit + OpenSearch)
- ✅ Centralized log aggregation
- ✅ Full-text search
- ✅ Log correlation with traces
- ✅ Structured logging
- ✅ Log retention and archival

### Alert Management
- ✅ Pre-configured alerts for common issues
- ✅ Service health monitoring
- ✅ Resource usage alerts
- ✅ Business metric alerts
- ✅ Alert routing (Slack, Email, PagerDuty)
- ✅ Alert grouping and inhibition

---

## 🔍 Common Use Cases

### Debug a Slow Request
1. **Grafana**: Identify slow endpoint in metrics
2. **Jaeger**: Find the trace, see which service is slow
3. **OpenSearch**: View logs for that trace_id

### Investigate High Error Rate
1. **Grafana**: Alert fires for high error rate
2. **Prometheus**: Check which endpoints have errors
3. **Jaeger**: View failed traces
4. **OpenSearch**: Search for error logs, stack traces

### Monitor Deployment
1. **Grafana**: Create deployment annotation
2. Watch request rates, error rates, latencies
3. **Jaeger**: Compare traces before/after deployment
4. **OpenSearch**: Monitor for new errors

### Capacity Planning
1. **Prometheus**: Query resource usage trends
2. **Grafana**: Create trend dashboards
3. Export data for analysis
4. Set capacity alerts

---

## 🚨 Pre-configured Alerts

### Service Alerts
- ✅ ServiceDown - Service is not responding
- ✅ HighErrorRate - Error rate > 5%
- ✅ HighResponseTime - p95 latency > 1s
- ✅ HighCPUUsage - CPU > 80%
- ✅ HighMemoryUsage - Memory > 85%

### Database Alerts
- ✅ PostgreSQLDown - Database not responding
- ✅ RedisDown - Cache not responding
- ✅ MongoDBDown - MongoDB not responding
- ✅ DatabaseConnectionPoolExhaustion - Connection pool > 90%

### Infrastructure Alerts
- ✅ DiskSpaceLow - Disk usage > 80%
- ✅ ContainerRestarted - Container restarted

### Observability Stack Alerts
- ✅ PrometheusDown - Monitoring system down
- ✅ JaegerDown - Tracing system down
- ✅ OpenSearchDown - Log storage down
- ✅ OtelCollectorDown - Telemetry collector down

---

## 🛠️ Management

### Start Services
```bash
./start-monitoring.sh
```

### Stop Services
```bash
./stop-monitoring.sh
```

### Check Status
```bash
./check-monitoring-status.sh
```

### View Logs
```bash
podman logs prometheus
podman logs grafana
podman logs jaeger
podman logs otel-collector
podman logs opensearch
podman logs fluent-bit
```

### Restart a Service
```bash
podman restart prometheus
```

### Update Configuration
```bash
# Edit config file
vim prometheus/prometheus.yml

# Reload Prometheus (no restart needed)
curl -X POST http://localhost:9090/-/reload
```

---

## 💾 Data Management

### Backup Prometheus Data
```bash
podman run --rm \
  -v prometheus-data:/data \
  -v $(pwd):/backup \
  alpine tar czf /backup/prometheus-backup-$(date +%Y%m%d).tar.gz -C /data .
```

### Backup Grafana Dashboards
```bash
podman run --rm \
  -v grafana-data:/data \
  -v $(pwd):/backup \
  alpine tar czf /backup/grafana-backup-$(date +%Y%m%d).tar.gz -C /data .
```

### Clean Old Data
```bash
# Remove old OpenSearch indices (keep last 7 days)
curl -k -u admin:Admin@123 -XDELETE \
  "https://localhost:9200/fluent-bit-$(date -d '8 days ago' +%Y.%m.%d)"
```

### Remove All Data (⚠️ WARNING: Destructive!)
```bash
./stop-monitoring.sh
podman volume rm prometheus-data grafana-data alertmanager-data jaeger-data opensearch-data
```

---

## 🔧 Troubleshooting

### Issue: Services not showing in Prometheus

**Check**:
1. Service is running: `podman ps`
2. Metrics endpoint works: `curl http://localhost:8081/actuator/prometheus`
3. Prometheus targets: http://localhost:9090/targets
4. Network connectivity: `podman exec prometheus ping user-service`

**Fix**:
- Ensure service exposes metrics at `/actuator/prometheus`
- Check service is in `social-network` network
- Verify prometheus.yml has correct scrape config

### Issue: No traces in Jaeger

**Check**:
1. OTel Collector logs: `podman logs otel-collector`
2. Service configuration: `OTEL_EXPORTER_OTLP_ENDPOINT`
3. Jaeger health: `curl http://localhost:14269/`

**Fix**:
- Set OTEL endpoint in service environment
- Increase sampling probability
- Check network connectivity to otel-collector

### Issue: Logs not in OpenSearch

**Check**:
1. Fluent Bit logs: `podman logs fluent-bit`
2. OpenSearch health: `curl -k -u admin:Admin@123 https://localhost:9200/_cluster/health`
3. Service logging driver: `podman inspect <container> | grep LogConfig`

**Fix**:
- Configure fluentd logging driver in podman-compose
- Check Fluent Bit can reach OpenSearch
- Verify log format is being parsed correctly

### Issue: Grafana can't connect to datasource

**Check**:
1. Datasource configuration in Grafana
2. Network connectivity: `podman exec grafana ping prometheus`

**Fix**:
- Use container names, not localhost
- Ensure all services are in same network
- Check datasource URL uses correct port

---

## 📈 Performance Optimization

### For Production

1. **Reduce trace sampling**:
```yaml
management:
  tracing:
    sampling:
      probability: 0.1  # 10% of requests
```

2. **Adjust retention periods**:
```yaml
# Prometheus
--storage.tsdb.retention.time=15d

# OpenSearch - delete old indices
curl -XDELETE https://localhost:9200/fluent-bit-2024.01.*
```

3. **Set resource limits**:
```yaml
deploy:
  resources:
    limits:
      memory: 2G
      cpus: '1.0'
```

4. **Use log levels appropriately**:
```yaml
logging:
  level:
    root: WARN
    com.yourapp: INFO
```

---

## 🔐 Security

### Change Default Passwords

1. **Grafana**: Change on first login
2. **OpenSearch**: Update in podman-compose.monitoring.yml
3. **Alertmanager**: Configure authentication

### Enable TLS

Add certificates and update configurations to use HTTPS.

### Network Isolation

Create separate networks for monitoring and application stacks.

### Access Control

- Set up Grafana RBAC
- Configure OpenSearch security
- Implement API authentication

---

## 🆘 Support

### Resources
- [Prometheus Documentation](https://prometheus.io/docs/)
- [Grafana Documentation](https://grafana.com/docs/)
- [Jaeger Documentation](https://www.jaegertracing.io/docs/)
- [OpenTelemetry Documentation](https://opentelemetry.io/docs/)
- [OpenSearch Documentation](https://opensearch.org/docs/)
- [Fluent Bit Documentation](https://docs.fluentbit.io/)

### Need Help?

1. Check service logs
2. Review configuration files
3. Verify network connectivity
4. Check resource usage
5. Review documentation

---

## 🎯 What's Next?

- ✅ Monitoring stack is running
- ⬜ Integrate all application services
- ⬜ Create custom dashboards
- ⬜ Set up alert notifications (Slack, Email)
- ⬜ Define SLIs/SLOs for your services
- ⬜ Implement distributed tracing in all services
- ⬜ Set up regular backups
- ⬜ Configure long-term storage

---

**Happy Monitoring! 📊🔍📝**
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
podman-compose -f monitoring/podman-compose.monitoring.yml restart alertmanager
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
podman-compose -f monitoring/podman-compose.monitoring.yml pull
podman-compose -f monitoring/podman-compose.monitoring.yml up -d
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

