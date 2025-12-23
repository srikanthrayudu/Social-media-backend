# ArgoCD Configuration for Social Media Backend
- [ArgoCD Best Practices](https://argo-cd.readthedocs.io/en/stable/user-guide/best_practices/)
- [GitOps Principles](https://opengitops.dev/)
- [ArgoCD Documentation](https://argo-cd.readthedocs.io/)

## 📚 Resources

   - Alert on sync failures
   - Configure Slack/Email notifications
4. **Notifications**

   - Production → Manual approval
   - Staging → Auto-sync
   - Dev → Auto-sync
3. **Progressive Delivery**

   - K8s manifests: `social-backend-manifests`
   - App code: `social-backend`
2. **Separate Repos (Optional)**

   - ArgoCD syncs from tags
   - Tag releases: `git tag v1.0.0`
1. **Use Git Tags for Production**

## 🎯 Best Practices

See: https://argocd-vault-plugin.readthedocs.io/
### Option 3: ArgoCD Vault Plugin

```
helm install external-secrets external-secrets/external-secrets -n external-secrets-system --create-namespace
helm repo add external-secrets https://charts.external-secrets.io
# Install ESO
```bash
### Option 2: External Secrets Operator

```
kubeseal -f secret.yaml -w sealed-secret.yaml
# Seal a secret

kubectl apply -f https://github.com/bitnami-labs/sealed-secrets/releases/download/v0.24.0/controller.yaml
# Install sealed-secrets controller
```bash
### Option 1: Sealed Secrets

For production, use one of:

## 🔐 Secrets Management

```
argocd app diff social-backend-staging
```bash
### View Diff

```
argocd app rollback social-backend-prod
```bash
### Rollback

```
argocd app list
argocd app get social-backend-dev
```bash
### Check Status

```
argocd app sync social-backend-prod
argocd app sync social-backend-staging
argocd app sync social-backend-dev
```bash
### Sync Application

## 📝 Application Management

- **Self-Heal**: Disabled
- **Auto-Prune**: Disabled
- **Branch**: `main` or tags
- **Sync Mode**: Manual (requires approval)
### Production

- **Self-Heal**: Enabled
- **Auto-Prune**: Enabled
- **Branch**: `main`
- **Sync Mode**: Automatic
### Staging

- **Self-Heal**: Enabled
- **Auto-Prune**: Enabled
- **Branch**: `develop` or `main`
- **Sync Mode**: Automatic
### Development

## 🔄 GitOps Workflow

```
kubectl apply -f argocd/applications/social-backend-prod.yaml
# Deploy to production (requires approval)

kubectl apply -f argocd/applications/social-backend-staging.yaml
# Deploy to staging

kubectl apply -f argocd/applications/social-backend-dev.yaml
# Deploy to development

kubectl apply -f argocd/projects/social-backend-project.yaml
# Create ArgoCD project
```bash

### 3. Deploy Applications

```
# Password: <from above command>
# Username: admin
# Access at: https://localhost:8080

kubectl -n argocd get secret argocd-initial-admin-secret -o jsonpath="{.data.password}" | base64 -d
# Get admin password

kubectl port-forward svc/argocd-server -n argocd 8080:443
# Port forward ArgoCD server
```bash

### 2. Access ArgoCD UI

```
kubectl apply -n argocd -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml
# Or use official install

kubectl apply -n argocd -f argocd/install/argocd-install.yaml
# Install ArgoCD

kubectl create namespace argocd
# Create namespace
```bash

### 1. Install ArgoCD

## 🚀 Installation

```
    └── social-backend-project.yaml
└── projects/
│   └── social-backend-prod.yaml  # Production environment
│   ├── social-backend-staging.yaml # Staging environment
│   ├── social-backend-dev.yaml   # Dev environment
├── applications/
│   └── argocd-install.yaml      # ArgoCD installation
├── install/
├── README.md
argocd/
```

## 📦 Structure

This directory contains ArgoCD Application manifests for GitOps-based deployment.


