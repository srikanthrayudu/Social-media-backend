# Observability Stack - Complete Implementation Guide

## 🎉 What Was Added

Your social media backend now has **enterprise-grade observability** with Prometheus and Grafana!

---

## 📦 New Files Created

### Monitoring Stack
```
monitoring/
├── docker-compose.monitoring.yml    # Monitoring services orchestration
├── start-monitoring.sh              # Quick start script
├── README.md                        # Complete setup guide
├── prometheus/
│   ├── prometheus.yml               # Prometheus configuration
│   └── alerts.yml                   # Alert rules
├── alertmanager/
│   └── config.yml                   # AlertManager configuration
└── grafana/
    ├── provisioning/
    │   ├── datasources/
    │   │   └── prometheus.yml       # Auto-configure Prometheus
    │   └── dashboards/
    │       └── dashboards.yml       # Dashboard provisioning
    └── dashboards/
        └── services-overview.json   # Default dashboard
```

---

## 🚀 Quick Start (3 Steps)

### Step 1: Start All Services
```bash
cd /home/srikanth-r/Desktop/social-media-backend
./monitoring/start-monitoring.sh
```

### Step 2: Access Grafana
- Open: http://localhost:3000
- Login: `admin` / `admin`
- Change password when prompted

### Step 3: View Dashboards
- Navigate to Dashboards → Browse
- Open "Social Media Backend - Services Overview"

**That's it!** You now have full observability. 🎉

---

## 📊 What You Get

### 5 Monitoring Components

#### 1. **Prometheus** (Port 9090)
- Collects metrics from all services every 15 seconds
- Stores 30 days of data
- Monitors:
  - ✅ API Gateway
  - ✅ Auth Service
  - ✅ User Service
  - ✅ Media Service
  - ✅ Feed Service
  - ✅ Messaging Service
  - ✅ ML Model
  - ✅ PostgreSQL (3 instances)
  - ✅ Redis
  - ✅ MongoDB
  - ✅ RabbitMQ
  - ✅ MinIO
  - ✅ Host metrics
  - ✅ Container metrics

#### 2. **Grafana** (Port 3000)
- Beautiful dashboards
- Real-time visualization
- Custom queries
- Alert annotations
- Team collaboration

#### 3. **AlertManager** (Port 9093)
- Manages alerts
- Routes to Slack/Email
- Groups related alerts
- Silencing capabilities

#### 4. **Node Exporter** (Port 9100)
- Host CPU usage
- Memory usage
- Disk I/O
- Network traffic

#### 5. **cAdvisor** (Port 8080)
- Container CPU
- Container memory
- Container network
- Container disk I/O

---

## 🚨 Pre-Configured Alerts

### Critical Alerts (Immediate Action)
- **ServiceDown**: Any service down > 1 minute
- **HighErrorRate**: Error rate > 5% for 5 minutes
- **DatabaseConnectionPoolExhaustion**: Pool > 90%
- **PostgreSQLDown**: Database unavailable
- **RedisDown**: Cache unavailable
- **MongoDBDown**: MongoDB unavailable
- **RabbitMQDown**: Message queue unavailable

### Warning Alerts (Monitor Closely)
- **HighCPUUsage**: CPU > 80% for 5 minutes
- **HighMemoryUsage**: Heap > 85% for 5 minutes
- **HighResponseTime**: P95 latency > 1 second
- **DiskSpaceLow**: Disk space < 20%
- **ContainerRestarted**: Container restarted

### Business Alerts
- **UnusualRequestRate**: Traffic spike/drop > 50%
- **HighFailedUploadRate**: Failed uploads > 10%

---

## 📈 Key Metrics Available

### Application Metrics
- **Request Rate**: Requests per second per service
- **Response Time**: P50, P95, P99 latencies
- **Error Rate**: 4xx and 5xx errors
- **Throughput**: Data transfer rates

### JVM Metrics (Java Services)
- **Heap Memory**: Used vs Max
- **Non-Heap Memory**: Metaspace, code cache
- **GC Activity**: Pause time, frequency
- **Thread Count**: Active, daemon threads
- **CPU Usage**: Process CPU utilization

### Database Metrics
- **Connection Pool**: Active, idle, waiting
- **Query Performance**: Execution time
- **Cache Hit Ratio**: Redis cache efficiency
- **Slow Queries**: Long-running queries

### Infrastructure Metrics
- **CPU**: User, system, idle time
- **Memory**: Used, available, cached
- **Disk**: Read/write ops, utilization
- **Network**: Bytes in/out, errors

---

## 🎨 Dashboard Features

### Services Overview Dashboard
- **Service Health**: Up/Down status of all services
- **Request Rate**: Real-time traffic per service
- **Response Time**: P95 latency trends
- **Error Rate**: Percentage of failed requests
- **Memory Usage**: JVM heap utilization

### Customization
- Add new panels
- Create custom queries
- Set up variables
- Configure alerts
- Export/Import dashboards

---

## 🔔 Setting Up Notifications

### Slack Integration

1. **Create Slack Webhook**:
   - Go to https://api.slack.com/apps
   - Create app → Incoming Webhooks
   - Activate webhooks
   - Add to workspace
   - Copy webhook URL

2. **Update Configuration**:
   ```bash
   # Edit monitoring/alertmanager/config.yml
   global:
     slack_api_url: 'https://hooks.slack.com/services/YOUR/WEBHOOK/URL'
   ```

3. **Restart AlertManager**:
   ```bash
   podman-compose -f monitoring/docker-compose.monitoring.yml restart alertmanager
   ```

4. **Test Alert**:
   ```bash
   # Stop a service to trigger alert
   podman stop api-gateway
   
   # Check Slack for alert
   # Start service again
   podman start api-gateway
   ```

### Email Notifications (Optional)

Edit `monitoring/alertmanager/config.yml`:
```yaml
smtp_smarthost: 'smtp.gmail.com:587'
smtp_from: 'alerts@yourdomain.com'
smtp_auth_username: 'your-email@gmail.com'
smtp_auth_password: 'your-app-password'
```

---

## 🔍 Common Use Cases

### 1. Service Performance Investigation
```
1. Open Grafana
2. Go to Services Overview dashboard
3. Check Response Time panel
4. Identify slow service
5. Click service name → Drill down
6. Analyze specific endpoints
```

### 2. Memory Leak Detection
```
1. Open JVM Memory Usage panel
2. Look for steady increase over time
3. Check GC activity
4. Investigate heap dumps
```

### 3. Error Spike Investigation
```
1. Check Error Rate panel
2. Identify time range
3. Correlate with deployments
4. Check service logs
5. Review recent changes
```

### 4. Capacity Planning
```
1. Review CPU/Memory trends over 30 days
2. Identify peak usage times
3. Project future needs
4. Plan scaling accordingly
```

---

## 🛠️ Management Commands

### Start Monitoring
```bash
./monitoring/start-monitoring.sh
```

### Stop Monitoring
```bash
podman-compose -f monitoring/docker-compose.monitoring.yml down
```

### View Logs
```bash
# Prometheus
podman logs prometheus

# Grafana
podman logs grafana

# AlertManager
podman logs alertmanager
```

### Restart Service
```bash
podman-compose -f monitoring/docker-compose.monitoring.yml restart prometheus
```

### Update Configuration
```bash
# After editing config files
podman-compose -f monitoring/docker-compose.monitoring.yml restart prometheus
podman-compose -f monitoring/docker-compose.monitoring.yml restart alertmanager
```

---

## 📊 Prometheus Query Examples

### Request Rate
```promql
# Total requests per second
sum(rate(http_server_requests_seconds_count[5m]))

# By service
sum(rate(http_server_requests_seconds_count[5m])) by (job)

# By endpoint
sum(rate(http_server_requests_seconds_count[5m])) by (uri)
```

### Response Time
```promql
# P95 latency
histogram_quantile(0.95, sum(rate(http_server_requests_seconds_bucket[5m])) by (le))

# P99 latency
histogram_quantile(0.99, sum(rate(http_server_requests_seconds_bucket[5m])) by (le))

# Average latency
rate(http_server_requests_seconds_sum[5m]) / rate(http_server_requests_seconds_count[5m])
```

### Error Rate
```promql
# Error percentage
sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m])) / 
sum(rate(http_server_requests_seconds_count[5m])) * 100

# 4xx errors
sum(rate(http_server_requests_seconds_count{status=~"4.."}[5m]))
```

### Memory Usage
```promql
# Heap usage percentage
jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"} * 100

# Used memory
jvm_memory_used_bytes{area="heap"}
```

---

## 🎯 Best Practices

### 1. Dashboard Organization
- Create one dashboard per service
- Use template variables for filtering
- Set appropriate time ranges (15m, 1h, 6h, 24h)
- Add annotations for deployments

### 2. Alert Tuning
- Start with current configuration
- Monitor for false positives
- Adjust thresholds based on baseline
- Document why thresholds were chosen

### 3. Metric Naming
- Follow Prometheus naming conventions
- Use consistent labels
- Avoid high cardinality
- Document custom metrics

### 4. Performance
- Use recording rules for complex queries
- Limit scrape intervals appropriately
- Set proper data retention
- Monitor Prometheus resource usage

---

## 🔧 Troubleshooting

### Prometheus Not Collecting Metrics

**Check service endpoints:**
```bash
curl http://localhost:8080/actuator/prometheus
curl http://localhost:8084/actuator/prometheus
```

**Check Prometheus targets:**
- Open http://localhost:9090/targets
- All targets should show "UP"

**If targets are DOWN:**
1. Verify services are running
2. Check network connectivity
3. Verify endpoint URLs in prometheus.yml

### Grafana Shows No Data

**Verify Prometheus is collecting:**
- Open http://localhost:9090
- Run query: `up`
- Should see all services

**Check Grafana datasource:**
- Grafana → Configuration → Data Sources
- Click Prometheus → Test
- Should say "Data source is working"

**Check dashboard time range:**
- Top right corner of dashboard
- Try "Last 1 hour"

### Alerts Not Sending

**Check AlertManager:**
- Open http://localhost:9093
- Should see active alerts

**Verify configuration:**
```bash
podman logs alertmanager | grep -i error
```

**Test Slack webhook:**
```bash
curl -X POST -H 'Content-type: application/json' \
  --data '{"text":"Test alert"}' \
  YOUR_SLACK_WEBHOOK_URL
```

---

## 📚 Additional Resources

### Documentation
- [Prometheus Docs](https://prometheus.io/docs/)
- [Grafana Docs](https://grafana.com/docs/)
- [AlertManager Docs](https://prometheus.io/docs/alerting/latest/alertmanager/)
- [PromQL Guide](https://prometheus.io/docs/prometheus/latest/querying/basics/)

### Tutorials
- [Prometheus Best Practices](https://prometheus.io/docs/practices/)
- [Grafana Tutorials](https://grafana.com/tutorials/)
- [Spring Boot Metrics](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html#actuator.metrics)

### Community
- [Prometheus Community](https://prometheus.io/community/)
- [Grafana Community](https://community.grafana.com/)

---

## ✨ What's Next?

### Phase 1: Familiarization (Week 1)
- [ ] Start monitoring stack
- [ ] Explore Grafana dashboards
- [ ] Review default alerts
- [ ] Set up Slack notifications

### Phase 2: Customization (Week 2-3)
- [ ] Create custom dashboards
- [ ] Add service-specific metrics
- [ ] Tune alert thresholds
- [ ] Document baselines

### Phase 3: Advanced (Month 2)
- [ ] Set up distributed tracing (Jaeger)
- [ ] Add custom business metrics
- [ ] Implement SLOs/SLAs
- [ ] Create runbooks

---

## 🎉 Summary

You now have:
- ✅ Complete metrics collection from all services
- ✅ Real-time visualization with Grafana
- ✅ Automated alerting with AlertManager
- ✅ Infrastructure monitoring
- ✅ Container monitoring
- ✅ Pre-configured dashboards
- ✅ Alert rules for common issues
- ✅ Slack/Email notification support

**Your observability stack is production-ready!** 🚀

---

**Status**: ✅ **FULLY IMPLEMENTED**  
**Last Updated**: December 21, 2025  
**Next Review**: Tune alerts after 1 week of data collection

