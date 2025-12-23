# Disaster Recovery Plan
**Version**: 1.0
**Next Review**: March 23, 2026  
**Last Updated**: December 23, 2025  
**Document Owner**: Platform Team  

---

- [Deployment Guide](../KUBERNETES_DEPLOYMENT_GUIDE.md)
- [SLO/SLI Definitions](./SLO_SLI_DEFINITIONS.md)
- [Architecture Diagrams](./architecture/)
### Documentation

- [Kubernetes Troubleshooting](./runbooks/k8s-troubleshooting.md)
- [Service Restart](./runbooks/service-restart.md)
- [Database Recovery](./runbooks/database-recovery.md)
### Runbooks

- **AlertManager**: https://alerts.yourdomain.com
- **Prometheus**: https://prometheus.yourdomain.com
- **Grafana**: https://grafana.yourdomain.com
### Monitoring

## Tools & Resources

4. CTO (> 60 min or critical)
3. Engineering Manager (30-60 min)
2. Team Lead (15-30 min)
1. On-call Engineer (0-15 min)
### Escalation Path

- **Cloud Provider Support**: [Support URL]
- **Security Team**: +1-XXX-XXX-XXXX
- **Database Admin**: +1-XXX-XXX-XXXX
- **Platform Team Lead**: +1-XXX-XXX-XXXX
### Emergency Contacts

## Contacts

```
- [ ] [Action 2] - Owner: [Name] - Due: [Date]
- [ ] [Action 1] - Owner: [Name] - Due: [Date]
## Action Items

[What we learned]
## Lessons Learned

[What was done to recover]
## Recovery Actions

[Detailed analysis]
## Root Cause

- **Services Affected**: [List]
- **Users Affected**: [Number]
- **Duration**: [X hours]
## Impact

- **Resolution**: [Time]
- **Mitigation**: [Time]
- **Response**: [Time]
- **Detection**: [Time]
## Timeline

[Brief description of incident]
## Summary

# Post-Incident Review
```markdown
### Post-Mortem Template

6. **Action items**
5. **Lessons learned**
4. **Recovery actions taken**
3. **Impact assessment**
2. **Root cause analysis**
1. **Timeline of events**
### Required Within 48 Hours

## Post-Incident Review

| Customers | Status Page | Immediate |
| Executive Team | Email | 1 hour |
| Product Team | Email | 30 minutes |
| Engineering Management | Email + Slack | 15 minutes |
| Platform Team | PagerDuty | Immediate |
|------|-------------------|---------------|
| Role | Notification Method | Response Time |
### Stakeholder Matrix

- **Updates**: Every 30 minutes during incident
- **External**: Status page (status.yourdomain.com)
- **Internal**: Slack #incidents channel
### Communication Channels

3. Stakeholders notified
2. War room established (Slack/Teams)
1. Incident Commander designated
### Incident Declaration

## Communication Plan

- [ ] Documentation updates
- [ ] Communication plan test
- [ ] Failover procedure validation
- [ ] Performance benchmarks
- [ ] Application functionality tests
- [ ] Data integrity validation
- [ ] Restore time measurement
- [ ] Backup verification
### DR Test Checklist

- **Annually**: Complete disaster simulation
- **Semi-Annually**: Full DR failover test
- **Quarterly**: Database recovery drill
- **Monthly**: Single service failure drill
### DR Testing Schedule

## Testing & Validation

```
  --values previous-values.yaml
  --namespace social-backend-prod \
helm upgrade social-backend ./helm/social-backend \
# 2. Apply previous configuration

helm get values social-backend -n social-backend-prod --revision <previous-revision> > previous-values.yaml
# 1. Get previous configuration
```bash
#### Restore from Backup Configuration

```
kubectl rollout status deployment/social-backend-api-gateway -n social-backend-prod
# Verify rollback

kubectl rollout undo deployment/social-backend-api-gateway -n social-backend-prod
# Using kubectl

helm rollback social-backend -n social-backend-prod
# Using Helm
```bash
#### Rollback to Previous Version

### Application Recovery

```
kubectl scale deployment/social-backend-messaging-service --replicas=3 -n social-backend-prod
# 5. Restart applications

mongo --eval "db.adminCommand('listDatabases')"
# 4. Verify data

mongorestore --drop /path/to/backup/
# 3. Restore backup

kubectl exec -it social-backend-mongodb-0 -n social-backend-prod -- bash
# 2. Access MongoDB pod

kubectl scale deployment/social-backend-messaging-service --replicas=0 -n social-backend-prod
# 1. Stop applications
```bash
#### MongoDB

```
  psql -U postgres < /path/to/backup.sql
kubectl exec -it social-backend-postgres-auth-0 -n social-backend-prod -- \
# 6. Restore from backup

kubectl wait --for=condition=ready pod/social-backend-postgres-auth-0 -n social-backend-prod
# 5. Wait for pod to be ready

kubectl scale statefulset/social-backend-postgres-auth --replicas=1 -n social-backend-prod
# 4. Start the pod

kubectl apply -f <pvc-manifest>
# 3. Recreate PVC

kubectl delete pvc data-social-backend-postgres-auth-0 -n social-backend-prod
# 2. Delete PVC (if corrupted)

kubectl scale statefulset/social-backend-postgres-auth --replicas=0 -n social-backend-prod
# 1. Stop the pod
```bash
#### PostgreSQL

### Database Recovery

## Recovery Procedures

**RPO**: Up to 24 hours
**RTO**: 2-4 hours  

```
# 4. Verify all services operational
# 3. Update DNS to point to DR site
# 2. Restore from latest backups
# 1. Activate disaster recovery site
```bash
**Recovery Steps**:

**Detection**: Unable to reach data center

### Scenario 5: Data Center Failure

**RPO**: Near-zero (with replication)
**RTO**: 15-30 minutes (automated failover)  

```
#    - Failback when ready
#    - Sync data from DR to primary
# 5. When primary region recovers:

# 4. Monitor for issues

./scripts/health-check-prod.sh
# 3. Verify DR region health

# (If using read replicas)
# 2. Promote secondary databases to primary

# Update global load balancer to route to DR region
# 1. Failover to secondary region (manual or automatic)
```bash
**Recovery Steps**:

- Global load balancer
- Cross-region replication
- Multi-region deployment
**Prerequisites**:

**Detection**: Complete region unavailable

### Scenario 4: Region Failure (Multi-Region DR)

**RPO**: Up to 24 hours
**RTO**: 1-2 hours  

```
# 9. Update DNS/Load Balancer to point to new cluster

./scripts/health-check-prod.sh
# 8. Verify all services

  --wait
  --values ./helm/social-backend/values-prod.yaml \
  --namespace social-backend-prod \
helm upgrade social-backend ./helm/social-backend \
# 7. Deploy applications

# (See Scenario 2)
# 6. Restore database backups

  --wait
  --set redis.enabled=true \
  --set postgresql.enabled=true \
  --values ./helm/social-backend/values-prod.yaml \
  --namespace social-backend-prod \
helm install social-backend ./helm/social-backend \
# 5. Deploy infrastructure (databases)

  -n social-backend-prod
  --from-file=./backup/secrets/ \
kubectl create secret generic social-backend-secrets \
# 4. Restore secrets

kubectl create namespace social-backend-prod
# 3. Create namespace

kubectl config set-cluster new-cluster --server=<new-api-server>
# 2. Configure kubectl for new cluster

# (Use Terraform/IaC if available)
# 1. Provision new Kubernetes cluster
```bash
**Recovery Steps**:

**Detection**: Unable to access Kubernetes cluster

### Scenario 3: Complete Cluster Failure

**RPO**: Up to 24 hours (last backup)
**RTO**: 15-30 minutes  

```
kubectl logs -f deployment/<service> -n social-backend-prod
# 7. Monitor for errors

kubectl scale deployment/<service> --replicas=3 -n social-backend-prod
# 6. Restart applications

  psql -U postgres -d authdb -c "SELECT COUNT(*) FROM users;"
kubectl exec -it statefulset/social-backend-postgres-auth -n social-backend-prod -- \
# 5. Verify data integrity

  psql -U postgres < backup-YYYYMMDD.sql
kubectl exec -it statefulset/social-backend-postgres-auth -n social-backend-prod -- \
gunzip backup-YYYYMMDD.sql.gz
# 4. Restore database

aws s3 cp s3://your-backup-bucket/social-backend/production/postgres-auth/backup-YYYYMMDD.sql.gz .
# 3. Download backup

aws s3 ls s3://your-backup-bucket/social-backend/production/postgres-auth/
# 2. Identify latest good backup

kubectl scale deployment/<service> --replicas=0 -n social-backend-prod
# 1. Stop applications accessing the database
```bash
**Recovery Steps**:

**Detection**: Application errors, data integrity checks

### Scenario 2: Database Corruption

**RTO**: 5-10 minutes

```
./scripts/health-check-prod.sh
# 5. Verify recovery

kubectl rollout undo deployment/<service> -n social-backend-prod
# 4. Or rollback deployment

kubectl delete pod <failed-pod> -n social-backend-prod
# 3. Restart pod

kubectl logs <failed-pod> -n social-backend-prod
# 2. Check logs

kubectl get pods -n social-backend-prod
# 1. Identify failed service
```bash
**Recovery Steps**:

**Detection**: Monitoring alerts, health check failures

### Scenario 1: Single Service Failure

## Disaster Scenarios & Recovery Procedures

- MinIO object storage
- Persistent volumes
- Kubernetes manifests
- Application configurations
- MongoDB database
- PostgreSQL databases (3 instances)
### What's Backed Up

3. **Transaction Logs**: Continuous
2. **Incremental Backup**: Every 6 hours
1. **Full Backup**: Daily (1 AM)
### Backup Types

- **Encryption**: AES-256
- **Location**: AWS S3 / Cloud Storage
- **Retention**: 30 days
- **Frequency**: Daily at 1 AM UTC
### Automated Backups

## Backup Strategy

| Object Storage | 1 hour | 1 hour | Medium |
| Databases | 15 minutes | 5 minutes | Critical |
| Feed Service | 30 minutes | 15 minutes | High |
| Media Service | 30 minutes | 15 minutes | High |
| User Service | 10 minutes | 5 minutes | Critical |
| Auth Service | 10 minutes | 5 minutes | Critical |
| API Gateway | 5 minutes | 1 minute | Critical |
|-----------|-----|-----|----------|
| Component | RTO | RPO | Priority |

## Recovery Time Objective (RTO) & Recovery Point Objective (RPO)

This document outlines the disaster recovery (DR) procedures for the Social Media Backend platform.
## Overview


