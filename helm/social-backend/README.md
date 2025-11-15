# Social Backend Helm Chart

This Helm chart deploys the complete Social Media Backend platform on Kubernetes.

## Prerequisites

- Kubernetes 1.24+
- Helm 3.8+
- PV provisioner support in the underlying infrastructure (for PostgreSQL and Redis persistence)

## Installing the Chart

### Add Required Repositories

```bash
helm repo add bitnami https://charts.bitnami.com/bitnami
helm repo update
```

### Install with Default Values

```bash
helm install social-backend ./helm/social-backend \
  --namespace social-backend \
  --create-namespace
```

### Install for Development

```bash
helm install social-backend ./helm/social-backend \
  --namespace social-backend-dev \
  --create-namespace \
  --values ./helm/social-backend/values-dev.yaml \
  --set postgresql.auth.password=devpassword \
  --set redis.auth.password=devpassword
```

### Install for Production

```bash
helm install social-backend ./helm/social-backend \
  --namespace social-backend-prod \
  --create-namespace \
  --values ./helm/social-backend/values-prod.yaml \
  --set postgresql.auth.password=$POSTGRES_PASSWORD \
  --set redis.auth.password=$REDIS_PASSWORD \
  --set apiGateway.ingress.hosts[0].host=api.yourdomain.com
```

## Uninstalling the Chart

```bash
helm uninstall social-backend --namespace social-backend
```

## Configuration

The following table lists the configurable parameters of the Social Backend chart and their default values.

### Global Parameters

| Parameter | Description | Default |
|-----------|-------------|---------|
| `global.registry` | Container registry URL | `your-registry.com` |
| `global.imagePullSecrets` | Image pull secrets | `[]` |
| `global.storageClass` | Storage class for PVCs | `standard` |
| `global.environment` | Environment name | `production` |

### Eureka Server Parameters

| Parameter | Description | Default |
|-----------|-------------|---------|
| `eurekaServer.enabled` | Enable Eureka Server | `true` |
| `eurekaServer.replicaCount` | Number of replicas | `2` |
| `eurekaServer.image.repository` | Image repository | `eureka-server` |
| `eurekaServer.image.tag` | Image tag | `latest` |
| `eurekaServer.resources.requests.memory` | Memory request | `512Mi` |
| `eurekaServer.resources.limits.memory` | Memory limit | `1Gi` |

### API Gateway Parameters

| Parameter | Description | Default |
|-----------|-------------|---------|
| `apiGateway.enabled` | Enable API Gateway | `true` |
| `apiGateway.replicaCount` | Number of replicas | `3` |
| `apiGateway.image.repository` | Image repository | `api-gateway` |
| `apiGateway.ingress.enabled` | Enable ingress | `true` |
| `apiGateway.ingress.hosts[0].host` | Ingress hostname | `api.yourdomain.com` |
| `apiGateway.autoscaling.enabled` | Enable HPA | `true` |
| `apiGateway.autoscaling.minReplicas` | Minimum replicas | `3` |
| `apiGateway.autoscaling.maxReplicas` | Maximum replicas | `10` |

### PostgreSQL Parameters (Bitnami Chart)

| Parameter | Description | Default |
|-----------|-------------|---------|
| `postgresql.enabled` | Enable PostgreSQL | `true` |
| `postgresql.auth.username` | PostgreSQL username | `postgres` |
| `postgresql.auth.password` | PostgreSQL password | `""` (set via --set) |
| `postgresql.primary.persistence.size` | PVC size | `20Gi` |

### Redis Parameters (Bitnami Chart)

| Parameter | Description | Default |
|-----------|-------------|---------|
| `redis.enabled` | Enable Redis | `true` |
| `redis.auth.enabled` | Enable authentication | `true` |
| `redis.auth.password` | Redis password | `""` (set via --set) |
| `redis.replica.replicaCount` | Number of replicas | `2` |

## Upgrading

### Upgrade with New Values

```bash
helm upgrade social-backend ./helm/social-backend \
  --namespace social-backend \
  --values ./helm/social-backend/values-prod.yaml \
  --set postgresql.auth.password=$POSTGRES_PASSWORD \
  --set redis.auth.password=$REDIS_PASSWORD
```

### Upgrade with New Image Tag

```bash
helm upgrade social-backend ./helm/social-backend \
  --namespace social-backend \
  --reuse-values \
  --set apiGateway.image.tag=v2.0.0
```

## Rollback

```bash
# List revisions
helm history social-backend --namespace social-backend

# Rollback to previous revision
helm rollback social-backend --namespace social-backend

# Rollback to specific revision
helm rollback social-backend 3 --namespace social-backend
```

## Examples

### Scaling a Service

```bash
# Scale via Helm values
helm upgrade social-backend ./helm/social-backend \
  --namespace social-backend \
  --reuse-values \
  --set apiGateway.replicaCount=5

# Or scale directly with kubectl
kubectl scale deployment social-backend-api-gateway --replicas=5 -n social-backend
```

### Accessing Services

```bash
# Port forward to API Gateway
kubectl port-forward svc/social-backend-api-gateway 8080:8080 -n social-backend

# Access in browser
curl http://localhost:8080/actuator/health
```

### Viewing Logs

```bash
# View API Gateway logs
kubectl logs -f deployment/social-backend-api-gateway -n social-backend

# View all logs with label
kubectl logs -l app.kubernetes.io/component=api-gateway -n social-backend
```

## Monitoring

### Check Pod Status

```bash
kubectl get pods -n social-backend
kubectl get deployments -n social-backend
kubectl get services -n social-backend
```

### Check HPA Status

```bash
kubectl get hpa -n social-backend
kubectl describe hpa social-backend-api-gateway -n social-backend
```

### Check Resource Usage

```bash
kubectl top pods -n social-backend
kubectl top nodes
```

## Troubleshooting

### Pods Not Starting

```bash
# Check pod status
kubectl describe pod <pod-name> -n social-backend

# Check events
kubectl get events -n social-backend --sort-by='.lastTimestamp'

# Check logs
kubectl logs <pod-name> -n social-backend
```

### Database Connection Issues

```bash
# Check PostgreSQL pod
kubectl get pods -l app.kubernetes.io/name=postgresql -n social-backend

# Test connection from a service pod
kubectl exec -it deployment/social-backend-auth-service -n social-backend -- \
  curl postgres:5432
```

### Ingress Not Working

```bash
# Check ingress
kubectl get ingress -n social-backend
kubectl describe ingress social-backend-api-gateway -n social-backend

# Check ingress controller
kubectl get pods -n ingress-nginx
kubectl logs -n ingress-nginx -l app.kubernetes.io/component=controller
```

## Dependencies

This chart depends on the following Bitnami charts:
- postgresql (12.x.x)
- redis (17.x.x)

To update dependencies:

```bash
cd helm/social-backend
helm dependency update
```

## Contributing

To modify templates:
1. Edit files in `templates/` directory
2. Update `values.yaml` for new parameters
3. Test with `helm lint` and `helm template`

```bash
# Lint chart
helm lint ./helm/social-backend

# Test rendering (dry-run)
helm template social-backend ./helm/social-backend \
  --values ./helm/social-backend/values-dev.yaml

# Test installation (dry-run)
helm install social-backend ./helm/social-backend \
  --dry-run --debug \
  --values ./helm/social-backend/values-dev.yaml
```

## License

Copyright © 2025 Social Backend Team

