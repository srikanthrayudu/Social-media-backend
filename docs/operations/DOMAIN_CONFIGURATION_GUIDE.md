# Domain Configuration Guide for Production

This guide explains how to configure your custom domain name for the Social Media Backend in production.

## 📋 Table of Contents

- [Overview](#overview)
- [Prerequisites](#prerequisites)
- [Configuration Steps](#configuration-steps)
- [DNS Configuration](#dns-configuration)
- [SSL/TLS Certificates](#ssltls-certificates)
- [Verification](#verification)
- [Troubleshooting](#troubleshooting)

---

## 🎯 Overview

The production environment supports custom domain configuration for:
- **API Gateway**: `api.yourdomain.com`
- **WebSocket connections**: CORS configuration for your frontend
- **SSL/TLS**: Automatic certificate generation with Let's Encrypt

---

## ✅ Prerequisites

Before configuring your domain, ensure you have:

1. **A registered domain name** (e.g., `example.com`)
2. **Access to DNS settings** for your domain
3. **Kubernetes cluster** with:
   - Nginx Ingress Controller installed
   - cert-manager installed (for SSL certificates)
4. **External IP or Load Balancer** for your Kubernetes cluster

---

## 🔧 Configuration Steps

### Step 1: Update Helm Production Values

Edit the file: `helm/social-backend/values-prod.yaml`

Replace `yourdomain.com` with your actual domain:

```yaml
apiGateway:
  ingress:
    enabled: true
    className: "nginx"
    annotations:
      cert-manager.io/cluster-issuer: "letsencrypt-prod"
      nginx.ingress.kubernetes.io/rate-limit: "100"
      nginx.ingress.kubernetes.io/ssl-redirect: "true"
    hosts:
      - host: api.example.com  # ✏️ UPDATE THIS
        paths:
          - path: /
            pathType: Prefix
    tls:
      - secretName: api-gateway-tls
        hosts:
          - api.example.com  # ✏️ UPDATE THIS
```

### Step 2: Update WebSocket CORS Configuration

Edit: `k8s-configmap-service-urls.yaml`

Update the allowed origins for WebSocket connections:

```yaml
data:
  WEBSOCKET_ALLOWED_ORIGINS: "https://example.com,https://www.example.com,https://app.example.com"
```

### Step 3: Update Global Registry (Optional)

If you have a private container registry with a custom domain:

```yaml
global:
  registry: "registry.example.com"  # ✏️ UPDATE THIS
```

### Step 4: Create/Update Production Environment File

Create a `.env.production` file in the project root:

```bash
# Production Domain Configuration
DOMAIN_NAME=example.com
API_DOMAIN=api.example.com
FRONTEND_DOMAIN=app.example.com
WWW_DOMAIN=www.example.com

# CORS Origins (comma-separated, no spaces)
CORS_ALLOWED_ORIGINS=https://example.com,https://www.example.com,https://app.example.com
WEBSOCKET_ALLOWED_ORIGINS=https://example.com,https://www.example.com,https://app.example.com

# SSL/TLS Configuration
CERT_MANAGER_ISSUER=letsencrypt-prod
CERT_MANAGER_EMAIL=admin@example.com  # ✏️ UPDATE THIS

# Environment
ENVIRONMENT=production
```

---

## 🌐 DNS Configuration

### Step 1: Get Your Kubernetes Ingress IP

```bash
# For Nginx Ingress Controller
kubectl get svc -n ingress-nginx ingress-nginx-controller

# Output example:
# NAME                       TYPE           CLUSTER-IP      EXTERNAL-IP
# ingress-nginx-controller   LoadBalancer   10.96.0.100     203.0.113.10
```

Note the `EXTERNAL-IP` (e.g., `203.0.113.10`)

### Step 2: Create DNS Records

Log into your domain registrar's DNS management panel and create:

#### A Records:

| Type | Name  | Value         | TTL  |
|------|-------|---------------|------|
| A    | api   | 203.0.113.10  | 300  |
| A    | @     | 203.0.113.10  | 300  |
| A    | www   | 203.0.113.10  | 300  |
| A    | app   | 203.0.113.10  | 300  |

#### Or CNAME Records (if using cloud provider):

| Type  | Name  | Value                          | TTL  |
|-------|-------|--------------------------------|------|
| CNAME | api   | loadbalancer.cloud-provider.com| 300  |
| CNAME | www   | loadbalancer.cloud-provider.com| 300  |
| CNAME | app   | loadbalancer.cloud-provider.com| 300  |

### Step 3: Verify DNS Propagation

```bash
# Check DNS resolution
nslookup api.example.com
dig api.example.com

# Or use online tools:
# https://dnschecker.org
```

DNS propagation typically takes 5-60 minutes.

---

## 🔒 SSL/TLS Certificates

### Automatic Certificate Management with cert-manager

The configuration uses cert-manager to automatically obtain SSL certificates from Let's Encrypt.

#### Step 1: Install cert-manager (if not already installed)

```bash
# Add the Jetstack Helm repository
helm repo add jetstack https://charts.jetstack.io
helm repo update

# Install cert-manager
kubectl create namespace cert-manager
helm install cert-manager jetstack/cert-manager \
  --namespace cert-manager \
  --version v1.13.0 \
  --set installCRDs=true
```

#### Step 2: Create Let's Encrypt Issuer

Create file: `k8s/cert-manager-issuer.yaml`

```yaml
apiVersion: cert-manager.io/v1
kind: ClusterIssuer
metadata:
  name: letsencrypt-prod
spec:
  acme:
    server: https://acme-v02.api.letsencrypt.org/directory
    email: admin@example.com  # ✏️ UPDATE THIS
    privateKeySecretRef:
      name: letsencrypt-prod
    solvers:
    - http01:
        ingress:
          class: nginx
```

Apply the issuer:

```bash
kubectl apply -f k8s/cert-manager-issuer.yaml
```

#### Step 3: Deploy with SSL Enabled

The Helm chart will automatically:
1. Request a certificate from Let's Encrypt
2. Validate domain ownership via HTTP-01 challenge
3. Configure HTTPS with automatic redirect

---

## 🚀 Deployment with Custom Domain

### Deploy to Production

```bash
# Set your domain name
export DOMAIN_NAME="example.com"
export API_DOMAIN="api.example.com"
export CERT_EMAIL="admin@example.com"

# Deploy with Helm
helm upgrade --install social-backend ./helm/social-backend \
  --namespace social-backend-prod \
  --create-namespace \
  --values ./helm/social-backend/values-prod.yaml \
  --set apiGateway.ingress.hosts[0].host=$API_DOMAIN \
  --set apiGateway.ingress.tls[0].hosts[0]=$API_DOMAIN \
  --set global.jwtSecret="$(openssl rand -base64 64)" \
  --wait
```

### Update ConfigMap with Domain

```bash
kubectl create configmap service-urls \
  --from-literal=WEBSOCKET_ALLOWED_ORIGINS="https://$DOMAIN_NAME,https://www.$DOMAIN_NAME,https://app.$DOMAIN_NAME" \
  --namespace social-backend-prod \
  --dry-run=client -o yaml | kubectl apply -f -

# Restart services to pick up new config
kubectl rollout restart deployment -n social-backend-prod
```

---

## ✅ Verification

### 1. Check Ingress Configuration

```bash
kubectl get ingress -n social-backend-prod
kubectl describe ingress social-backend-api-gateway -n social-backend-prod
```

### 2. Check Certificate Status

```bash
# List certificates
kubectl get certificate -n social-backend-prod

# Check certificate details
kubectl describe certificate api-gateway-tls -n social-backend-prod

# Certificate should show "Ready: True"
```

### 3. Test API Endpoints

```bash
# Test HTTPS connection
curl -I https://api.example.com/actuator/health

# Expected output:
# HTTP/2 200
# content-type: application/json

# Test API authentication
curl -X POST https://api.example.com/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demo_user","password":"demo123"}'
```

### 4. Test Frontend Integration

Update your frontend configuration to use the new domain:

```javascript
// Frontend .env or config file
VITE_API_BASE_URL=https://api.example.com
VITE_WS_URL=wss://api.example.com/ws
```

---

## 🐛 Troubleshooting

### Issue: Certificate Not Issued

**Symptoms:** Certificate shows "Ready: False"

**Check certificate events:**
```bash
kubectl describe certificate api-gateway-tls -n social-backend-prod
kubectl describe certificaterequest -n social-backend-prod
```

**Common causes:**
1. DNS not pointing to cluster IP
2. Ingress controller not reachable on port 80 (needed for HTTP-01 challenge)
3. Firewall blocking port 80/443

**Solution:**
```bash
# Check cert-manager logs
kubectl logs -n cert-manager deployment/cert-manager

# Verify DNS
nslookup api.example.com

# Test HTTP-01 challenge endpoint
curl -v http://api.example.com/.well-known/acme-challenge/test
```

### Issue: 502 Bad Gateway

**Symptoms:** Domain resolves but returns 502 error

**Check:**
1. Pods are running: `kubectl get pods -n social-backend-prod`
2. Services are healthy: `kubectl get svc -n social-backend-prod`
3. Check pod logs: `kubectl logs -f deployment/social-backend-api-gateway -n social-backend-prod`

### Issue: CORS Errors

**Symptoms:** Frontend shows CORS policy errors

**Solution:**
1. Update WEBSOCKET_ALLOWED_ORIGINS in ConfigMap
2. Include all frontend domains (with and without www)
3. Restart services: `kubectl rollout restart deployment -n social-backend-prod`

### Issue: DNS Not Resolving

**Symptoms:** `nslookup` fails or returns wrong IP

**Check:**
1. DNS records are correct in registrar panel
2. Wait for DNS propagation (5-60 minutes)
3. Clear local DNS cache: `sudo systemd-resolve --flush-caches` (Linux)

---

## 📝 Quick Reference

### Files to Update:

1. **`helm/social-backend/values-prod.yaml`**
   - Replace `api.yourdomain.com` with your domain
   - Update cert-manager email

2. **`k8s-configmap-service-urls.yaml`**
   - Update `WEBSOCKET_ALLOWED_ORIGINS`

3. **Create `k8s/cert-manager-issuer.yaml`**
   - Set your email for Let's Encrypt notifications

4. **Update frontend environment variables**
   - Point API_BASE_URL to your new domain

### Deployment Command Template:

```bash
helm upgrade --install social-backend ./helm/social-backend \
  --namespace social-backend-prod \
  --create-namespace \
  --values ./helm/social-backend/values-prod.yaml \
  --set apiGateway.ingress.hosts[0].host=api.YOURDOMAIN.com \
  --set apiGateway.ingress.tls[0].hosts[0]=api.YOURDOMAIN.com \
  --set global.jwtSecret="$(openssl rand -base64 64)" \
  --wait
```

---

## 🎉 Success Checklist

- [ ] Domain DNS records created and propagated
- [ ] cert-manager installed and ClusterIssuer created
- [ ] Helm values-prod.yaml updated with domain
- [ ] ConfigMap updated with CORS origins
- [ ] Deployed to production namespace
- [ ] Certificate issued and Ready: True
- [ ] HTTPS endpoint responds correctly
- [ ] Frontend can connect to API
- [ ] WebSocket connections working

---

## 📚 Additional Resources

- [Kubernetes Ingress Documentation](https://kubernetes.io/docs/concepts/services-networking/ingress/)
- [cert-manager Documentation](https://cert-manager.io/docs/)
- [Let's Encrypt Rate Limits](https://letsencrypt.org/docs/rate-limits/)
- [Nginx Ingress Controller Annotations](https://kubernetes.github.io/ingress-nginx/user-guide/nginx-configuration/annotations/)

---

**Need Help?**

Check the following documentation:
- `KUBERNETES_DEPLOYMENT_GUIDE.md` - Full Kubernetes deployment guide
- `FRONTEND_CONFIGURATION_GUIDE.md` - Frontend setup
- `KUBERNETES_QUICK_REFERENCE.md` - Quick commands reference

