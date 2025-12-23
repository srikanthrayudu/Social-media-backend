# Service Level Objectives (SLOs) and Service Level Indicators (SLIs)

## Overview

This document defines the Service Level Objectives (SLOs) and Service Level Indicators (SLIs) for the Social Media Backend platform.

## Service Level Indicators (SLIs)

### 1. Availability
**Definition**: Percentage of time the service is available and responding to requests

**Measurement**:
```
availability = (successful_requests / total_requests) * 100
```

**Target**: 99.9% (Three 9s)
- Allows ~43 minutes of downtime per month
- Measured over a 30-day rolling window

### 2. Latency
**Definition**: Time taken to respond to API requests

**Measurements**:
- **P50 (Median)**: < 100ms
- **P95**: < 500ms
- **P99**: < 1000ms

**Query**:
```promql
histogram_quantile(0.95, 
  sum(rate(http_server_requests_seconds_bucket[5m])) by (le, service)
)
```

### 3. Error Rate
**Definition**: Percentage of requests that result in errors (5xx status codes)

**Measurement**:
```
error_rate = (error_requests / total_requests) * 100
```

**Target**: < 1%

**Query**:
```promql
sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m])) /
sum(rate(http_server_requests_seconds_count[5m])) * 100
```

### 4. Throughput
**Definition**: Number of requests processed per second

**Measurement**:
```
throughput = requests_per_second
```

**Target**: Support 10,000 requests/second at peak

**Query**:
```promql
sum(rate(http_server_requests_seconds_count[1m]))
```

## Service Level Objectives (SLOs)

### Critical Services

#### API Gateway
- **Availability**: 99.95%
- **Latency P95**: < 200ms
- **Error Rate**: < 0.5%
- **Throughput**: 10,000 req/s

#### Auth Service
- **Availability**: 99.9%
- **Latency P95**: < 300ms
- **Error Rate**: < 1%
- **Throughput**: 5,000 req/s

#### User Service
- **Availability**: 99.9%
- **Latency P95**: < 300ms
- **Error Rate**: < 1%
- **Throughput**: 5,000 req/s

### Standard Services

#### Media Service
- **Availability**: 99.5%
- **Latency P95**: < 1000ms (due to file operations)
- **Error Rate**: < 2%
- **Throughput**: 2,000 req/s

#### Feed Service
- **Availability**: 99.5%
- **Latency P95**: < 500ms
- **Error Rate**: < 2%
- **Throughput**: 3,000 req/s

#### ML Model Service
- **Availability**: 99.0%
- **Latency P95**: < 2000ms (ML inference)
- **Error Rate**: < 3%
- **Throughput**: 1,000 req/s

## Error Budgets

### Definition
Error budget = 100% - SLO

### Monthly Error Budgets

| Service | SLO | Error Budget | Max Downtime |
|---------|-----|--------------|--------------|
| API Gateway | 99.95% | 0.05% | 21.6 minutes |
| Auth Service | 99.9% | 0.1% | 43.2 minutes |
| User Service | 99.9% | 0.1% | 43.2 minutes |
| Media Service | 99.5% | 0.5% | 216 minutes |
| Feed Service | 99.5% | 0.5% | 216 minutes |
| ML Model | 99.0% | 1.0% | 432 minutes |

### Error Budget Policy

**When error budget is exhausted**:
1. **Stop all feature releases**
2. **Focus on reliability improvements**
3. **Conduct incident review**
4. **Update monitoring/alerting**
5. **Resume releases when budget recovers to 25%**

## Monitoring Queries

### Availability
```promql
# Service availability over 30 days
avg_over_time(up{job="social-backend-services"}[30d]) * 100
```

### Error Budget Remaining
```promql
# Percentage of error budget remaining
(1 - (
  sum(rate(http_server_requests_seconds_count{status=~"5.."}[30d])) /
  sum(rate(http_server_requests_seconds_count[30d]))
)) / (1 - 0.999) * 100
```

### SLO Compliance
```promql
# Services meeting SLO
count(
  (sum(rate(http_server_requests_seconds_count{status!~"5.."}[30d])) by (service) /
   sum(rate(http_server_requests_seconds_count[30d])) by (service)) > 0.999
)
```

## Alerting Rules

### Critical Alerts (Page Immediately)
1. **SLO Burn Rate Too High**
   ```yaml
   alert: HighErrorBudgetBurnRate
   expr: |
     (1 - (
       sum(rate(http_server_requests_seconds_count{status!~"5.."}[1h])) /
       sum(rate(http_server_requests_seconds_count[1h]))
     )) > (0.001 * 14)  # Burns 14x faster than acceptable
   for: 5m
   ```

2. **Service Completely Down**
   ```yaml
   alert: ServiceDown
   expr: up{job="social-backend-services"} == 0
   for: 2m
   ```

### Warning Alerts (Page During Business Hours)
1. **Approaching Error Budget**
   ```yaml
   alert: ErrorBudgetNearExhaustion
   expr: |
     (error_budget_remaining < 25)
   for: 15m
   ```

2. **High Latency**
   ```yaml
   alert: HighLatency
   expr: |
     histogram_quantile(0.95,
       sum(rate(http_server_requests_seconds_bucket[5m])) by (le, service)
     ) > 0.5
   for: 10m
   ```

## Review Process

### Weekly Reviews
- Check SLO compliance
- Review error budget consumption
- Analyze trends
- Plan improvements

### Monthly Reviews
- Full SLO report
- Incident analysis
- Error budget reset
- SLO target adjustments

### Quarterly Reviews
- SLO effectiveness evaluation
- Target re-evaluation
- Long-term reliability planning
- Capacity planning

## Dashboard Links

- **SLO Dashboard**: `/grafana/d/slo-overview`
- **Error Budget Dashboard**: `/grafana/d/error-budget`
- **Service Health**: `/grafana/d/service-health`

## Incident Response

### When SLO is Breached
1. **Declare Incident** (if critical)
2. **Assemble Response Team**
3. **Mitigate Impact**
4. **Root Cause Analysis**
5. **Implement Fixes**
6. **Update Documentation**
7. **Post-Mortem Review**

### Post-Incident Actions
- Update monitoring
- Improve alerting
- Add safeguards
- Update runbooks
- Share learnings

---

**Last Updated**: December 23, 2025  
**Next Review**: January 23, 2026  
**Owner**: Platform Team

