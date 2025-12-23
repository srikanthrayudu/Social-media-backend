# Kubernetes Quick Reference Guide

Quick commands and tips for managing the Social Media Backend on Kubernetes.

## 🚀 Deployment Commands

### Development
```bash
# Quick deploy
./scripts/deploy-k8s-dev.sh

# Or manual
helm install social-backend ./helm/social-backend \
  --namespace social-backend-dev \
  --create-namespace \
  --values ./helm/social-backend/values-dev.yaml
```

### Production
```bash
# Set secrets first
export JWT_SECRET=$(openssl rand -base64 64)
export POSTGRES_PASSWORD=$(openssl rand -base64 32)
export REDIS_PASSWORD=$(openssl rand -base64 32)

# Deploy
./scripts/deploy-k8s-prod.sh
```

## 🔍 Status & Monitoring

```bash
# Quick status check
./scripts/k8s-status.sh

# Pod status
kubectl get pods -n social-backend-dev

# Watch pods
kubectl get pods -n social-backend-dev -w

# Service status
kubectl get svc -n social-backend-dev

# Ingress status
kubectl get ingress -n social-backend-dev

# HPA status
kubectl get hpa -n social-backend-dev

# Resource usage
kubectl top pods -n social-backend-dev
```

## 📝 Logs

```bash
# View logs
kubectl logs -f deployment/social-backend-api-gateway -n social-backend-dev

# View all replicas
kubectl logs -l app.kubernetes.io/component=api-gateway -n social-backend-dev

# Previous container logs
kubectl logs deployment/social-backend-auth-service --previous -n social-backend-dev

# Tail last 100 lines
kubectl logs deployment/social-backend-user-service --tail=100 -n social-backend-dev
```

## 🔧 Debugging

```bash
# Describe pod
kubectl describe pod <pod-name> -n social-backend-dev

# Get pod YAML
kubectl get pod <pod-name> -n social-backend-dev -o yaml

# Execute into pod
kubectl exec -it deployment/social-backend-user-service -n social-backend-dev -- /bin/bash

# Port forward
kubectl port-forward svc/social-backend-api-gateway 8080:8080 -n social-backend-dev

# Check events
kubectl get events -n social-backend-dev --sort-by='.lastTimestamp'
```

## 🔄 Updates & Rollbacks

```bash
# Update image
helm upgrade social-backend ./helm/social-backend \
  --namespace social-backend-dev \
  --reuse-values \
  --set apiGateway.image.tag=v2.0.0

# Check rollout
kubectl rollout status deployment/social-backend-api-gateway -n social-backend-dev

# Rollout history
kubectl rollout history deployment/social-backend-api-gateway -n social-backend-dev

# Rollback
kubectl rollout undo deployment/social-backend-api-gateway -n social-backend-dev

# Helm history
helm history social-backend -n social-backend-dev

# Helm rollback
helm rollback social-backend -n social-backend-dev
```

## 🔐 Secrets Management

```bash
# Create secret
kubectl create secret generic my-secret \
  --namespace social-backend-dev \
  --from-literal=JWT_SECRET=your-secret

# View secrets
kubectl get secrets -n social-backend-dev

# Describe secret
kubectl describe secret social-backend-secrets -n social-backend-dev

# Get secret value
kubectl get secret social-backend-secrets -n social-backend-dev -o jsonpath='{.data.JWT_SECRET}' | base64 -d
```

## 📊 Scaling

```bash
# Manual scale
kubectl scale deployment social-backend-api-gateway --replicas=5 -n social-backend-dev

# Autoscaling
kubectl autoscale deployment social-backend-api-gateway \
  --cpu-percent=70 \
  --min=3 \
  --max=10 \
  -n social-backend-dev

# View HPA
kubectl get hpa -n social-backend-dev -w
```

## 🧪 Testing

```bash
# Health check
kubectl exec deployment/social-backend-api-gateway -n social-backend-dev -- \
  curl -s http://localhost:8080/actuator/health

# Test service connectivity
kubectl run -it --rm debug --image=busybox --restart=Never -n social-backend-dev -- \
  wget -O- http://social-backend-user-service:8081/actuator/health

# DNS test
kubectl run -it --rm debug --image=busybox --restart=Never -n social-backend-dev -- \
  nslookup social-backend-user-service
```

## 💾 Database Operations

```bash
# Connect to PostgreSQL
kubectl exec -it statefulset/social-backend-postgres-auth -n social-backend-dev -- \
  psql -U postgres -d authdb

# MongoDB shell
kubectl exec -it statefulset/social-backend-mongodb -n social-backend-dev -- \
  mongo

# Redis CLI
kubectl exec -it deployment/social-backend-redis-master -n social-backend-dev -- \
  redis-cli
```

## 📦 Storage

```bash
# View PVCs
kubectl get pvc -n social-backend-dev

# View PVs
kubectl get pv

# Describe PVC
kubectl describe pvc <pvc-name> -n social-backend-dev

# Check storage usage
kubectl exec <pod-name> -n social-backend-dev -- df -h
```

## 🗑️ Cleanup

```bash
# Delete specific deployment
kubectl delete deployment social-backend-api-gateway -n social-backend-dev

# Uninstall Helm release (keep PVCs)
helm uninstall social-backend -n social-backend-dev

# Delete namespace (including PVCs)
kubectl delete namespace social-backend-dev

# Delete specific PVC
kubectl delete pvc <pvc-name> -n social-backend-dev
```

## 🔗 Service Access

```bash
# Port forward services
kubectl port-forward svc/social-backend-api-gateway 8080:8080 -n social-backend-dev
kubectl port-forward svc/social-backend-auth-service 8084:8084 -n social-backend-dev
kubectl port-forward svc/social-backend-user-service 8081:8081 -n social-backend-dev

# Access MinIO console
kubectl port-forward svc/social-backend-minio 9001:9001 -n social-backend-dev

# Access RabbitMQ management
kubectl port-forward svc/social-backend-rabbitmq 15672:15672 -n social-backend-dev
```

## 📈 Resource Management

```bash
# View resource quotas
kubectl get resourcequota -n social-backend-dev

# View limit ranges
kubectl get limitrange -n social-backend-dev

# Top nodes
kubectl top nodes

# Top pods
kubectl top pods -n social-backend-dev --sort-by=memory
kubectl top pods -n social-backend-dev --sort-by=cpu
```

## 🔍 Network Debugging

```bash
# Check endpoints
kubectl get endpoints -n social-backend-dev

# Describe service
kubectl describe svc social-backend-user-service -n social-backend-dev

# Network policies
kubectl get networkpolicies -n social-backend-dev

# Test connectivity
kubectl run -it --rm netshoot --image=nicolaka/netshoot -n social-backend-dev -- bash
```

## 📝 Configuration

```bash
# View ConfigMap
kubectl get configmap social-backend-config -n social-backend-dev -o yaml

# Edit ConfigMap
kubectl edit configmap social-backend-config -n social-backend-dev

# Restart deployments to pick up changes
kubectl rollout restart deployment/social-backend-api-gateway -n social-backend-dev
```

## 🎯 Common Troubleshooting

### Pod CrashLoopBackOff
```bash
kubectl logs <pod-name> -n social-backend-dev --previous
kubectl describe pod <pod-name> -n social-backend-dev
```

### ImagePullBackOff
```bash
kubectl describe pod <pod-name> -n social-backend-dev
# Check imagePullSecrets and registry access
```

### Service Not Reachable
```bash
kubectl get endpoints <service-name> -n social-backend-dev
kubectl describe svc <service-name> -n social-backend-dev
```

### Storage Issues
```bash
kubectl get pvc -n social-backend-dev
kubectl describe pvc <pvc-name> -n social-backend-dev
kubectl get storageclass
```

## 📚 Documentation Links

- Full Guide: [KUBERNETES_DEPLOYMENT_GUIDE.md](KUBERNETES_DEPLOYMENT_GUIDE.md)
- Implementation: [KUBERNETES_IMPLEMENTATION_SUMMARY.md](KUBERNETES_IMPLEMENTATION_SUMMARY.md)
- Helm Chart: [helm/social-backend/README.md](helm/social-backend/README.md)

---

**Tip**: Set an alias for quick namespace access:
```bash
alias k='kubectl'
alias kd='kubectl -n social-backend-dev'
alias kp='kubectl -n social-backend-prod'
```

Then use: `kd get pods` instead of `kubectl get pods -n social-backend-dev`

