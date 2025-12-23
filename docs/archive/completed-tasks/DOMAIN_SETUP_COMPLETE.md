# ✅ Domain Configuration Setup - Complete

**Date:** December 23, 2025  
**Status:** ✅ Ready for Production Domain Configuration

---

## 📦 What Has Been Created

### 1. Complete Documentation

✅ **DOMAIN_CONFIGURATION_GUIDE.md** (13KB)
   - Complete step-by-step guide for domain setup
   - DNS configuration instructions
   - SSL/TLS certificate setup with Let's Encrypt
   - Kubernetes Ingress configuration
   - CORS and WebSocket setup
   - Troubleshooting guide
   - Production best practices

✅ **DOMAIN_QUICK_REFERENCE.md** (4KB)
   - Quick reference card
   - One-page overview
   - Common commands
   - Troubleshooting quick fixes
   - Success checklist

### 2. Configuration Files

✅ **k8s/cert-manager-issuer.yaml**
   - Let's Encrypt production issuer
   - Let's Encrypt staging issuer (for testing)
   - Ready to deploy with kubectl

✅ **.env.production**
   - Production environment template
   - All necessary configuration variables
   - Security best practices
   - Instructions for secrets management

### 3. Automation Scripts

✅ **deploy-production-domain.sh** (Executable)
   - One-command deployment script
   - Automated domain configuration
   - DNS verification
   - cert-manager installation
   - SSL certificate setup
   - Service deployment
   - Health checks and verification

### 4. Updated Documentation Index

✅ **DOCUMENTATION_INDEX.md** - Updated with domain guide  
✅ **README.md** - Added deployment & configuration section

---

## 🚀 How to Use

### Quick Start (Automated)

```bash
# Replace with your actual domain
./deploy-production-domain.sh example.com admin@example.com
```

This script will:
1. ✅ Verify prerequisites (kubectl, helm, cluster connection)
2. ✅ Check DNS configuration
3. ✅ Create Kubernetes namespace
4. ✅ Install/verify cert-manager
5. ✅ Create Let's Encrypt ClusterIssuer
6. ✅ Update ConfigMaps with your domain
7. ✅ Generate secure secrets
8. ✅ Deploy with Helm
9. ✅ Wait for SSL certificate
10. ✅ Verify deployment

### Manual Setup

Follow the step-by-step guide in **DOMAIN_CONFIGURATION_GUIDE.md**

---

## 📋 Files That Need Your Domain

When you're ready to deploy, update these files with your domain:

### 1. Helm Values (Production)
**File:** `helm/social-backend/values-prod.yaml`

```yaml
# Lines 32 and 39
apiGateway:
  ingress:
    hosts:
      - host: api.yourdomain.com  # ← UPDATE
    tls:
      - hosts:
          - api.yourdomain.com  # ← UPDATE
```

### 2. ConfigMap (CORS Origins)
**File:** `k8s-configmap-service-urls.yaml`

```yaml
# Line 75
WEBSOCKET_ALLOWED_ORIGINS: "https://yourdomain.com,https://www.yourdomain.com"  # ← UPDATE
```

### 3. Certificate Issuer (Email)
**File:** `k8s/cert-manager-issuer.yaml`

```yaml
# Lines 16 and 38
email: admin@yourdomain.com  # ← UPDATE
```

### 4. Production Environment
**File:** `.env.production`

```bash
DOMAIN_NAME=yourdomain.com  # ← UPDATE
API_DOMAIN=api.yourdomain.com  # ← UPDATE
CERT_MANAGER_EMAIL=admin@yourdomain.com  # ← UPDATE
# ... and other values
```

---

## 🎯 Deployment Options

### Option 1: Automated Script (Recommended)
```bash
./deploy-production-domain.sh yourdomain.com admin@yourdomain.com
```

### Option 2: Helm with Command-Line Override
```bash
helm upgrade --install social-backend ./helm/social-backend \
  --namespace social-backend-prod \
  --create-namespace \
  --values ./helm/social-backend/values-prod.yaml \
  --set apiGateway.ingress.hosts[0].host=api.yourdomain.com \
  --set apiGateway.ingress.tls[0].hosts[0]=api.yourdomain.com \
  --wait
```

### Option 3: Edit Files Then Deploy
1. Update the 4 files above
2. Deploy with: `helm upgrade --install social-backend ./helm/social-backend -f values-prod.yaml`

---

## 🌐 DNS Configuration Required

Before deployment, create these DNS records in your domain registrar:

**Example for domain: example.com**

| Type | Name | Value (Your Cluster IP) | TTL |
|------|------|-------------------------|-----|
| A    | api  | 203.0.113.10           | 300 |
| A    | @    | 203.0.113.10           | 300 |
| A    | www  | 203.0.113.10           | 300 |
| A    | app  | 203.0.113.10           | 300 |

**Get your cluster IP:**
```bash
kubectl get svc -n ingress-nginx ingress-nginx-controller
```

**Note:** DNS propagation takes 5-60 minutes

---

## 🔒 SSL/TLS Certificates

### Automatic with cert-manager

The setup includes automatic SSL certificate management:

1. **cert-manager** requests certificate from Let's Encrypt
2. Let's Encrypt validates domain ownership (HTTP-01 challenge)
3. Certificate is issued and stored in Kubernetes secret
4. Ingress automatically uses the certificate for HTTPS
5. Auto-renewal happens 30 days before expiration

### Verification

```bash
# Check certificate status
kubectl get certificate -n social-backend-prod

# Should show: READY=True
```

---

## ✅ Verification Checklist

After deployment, verify:

- [ ] DNS resolves to your cluster IP
  ```bash
  nslookup api.yourdomain.com
  ```

- [ ] Pods are running
  ```bash
  kubectl get pods -n social-backend-prod
  ```

- [ ] Certificate is ready
  ```bash
  kubectl get certificate -n social-backend-prod
  ```

- [ ] API responds via HTTPS
  ```bash
  curl https://api.yourdomain.com/actuator/health
  ```

- [ ] Frontend can connect
  - Update frontend: `VITE_API_BASE_URL=https://api.yourdomain.com`
  - Test login and API calls

---

## 🎨 Frontend Integration

Update your frontend environment variables:

```javascript
// .env or .env.production
VITE_API_BASE_URL=https://api.yourdomain.com
VITE_WS_URL=wss://api.yourdomain.com/ws

// Or in code
const API_BASE_URL = 'https://api.yourdomain.com';
const WS_URL = 'wss://api.yourdomain.com/ws';
```

---

## 📚 Documentation Structure

```
social-media-backend/
├── DOMAIN_CONFIGURATION_GUIDE.md    ← Complete guide (13KB)
├── DOMAIN_QUICK_REFERENCE.md        ← Quick reference (4KB)
├── deploy-production-domain.sh      ← Automated deployment script
├── .env.production                  ← Production config template
├── k8s/
│   └── cert-manager-issuer.yaml     ← SSL certificate issuer
├── helm/social-backend/
│   └── values-prod.yaml             ← Production Helm values
└── k8s-configmap-service-urls.yaml  ← Service configuration
```

---

## 🚨 Important Notes

### Security
- ⚠️ Never commit actual secrets to Git
- ⚠️ Use Kubernetes Secrets or external secret managers
- ⚠️ Generate unique JWT secrets for production
- ⚠️ Use strong passwords for databases

### Testing
- ✅ Test with Let's Encrypt staging first (avoid rate limits)
- ✅ Verify DNS propagation before deploying
- ✅ Check firewall rules (ports 80, 443)

### Production
- ✅ Use managed database services (not pods)
- ✅ Enable monitoring and logging
- ✅ Configure backups
- ✅ Set up proper resource limits

---

## 🎉 Quick Start Summary

**Just want to deploy? Run this:**

```bash
# 1. Make sure you have a domain and kubectl configured
# 2. Create DNS A record pointing to your cluster
# 3. Run the deployment script

./deploy-production-domain.sh yourdomain.com admin@yourdomain.com

# That's it! The script handles everything automatically.
```

**Wait for:**
- Pods to be running (1-2 minutes)
- Certificate to be issued (2-5 minutes)
- DNS to propagate (5-60 minutes)

**Then test:**
```bash
curl https://api.yourdomain.com/actuator/health
```

---

## 📖 Next Steps

1. **Read the documentation:**
   - Start with: `DOMAIN_QUICK_REFERENCE.md`
   - Deep dive: `DOMAIN_CONFIGURATION_GUIDE.md`

2. **Configure your DNS:**
   - Point domain to cluster IP

3. **Deploy:**
   - Run: `./deploy-production-domain.sh yourdomain.com`

4. **Update frontend:**
   - Set API_BASE_URL to your domain

5. **Monitor:**
   - Check pods, certificates, logs

---

## 🐛 Troubleshooting

**Most common issues:**

1. **DNS not resolving**
   - Wait 5-60 minutes for propagation
   - Verify DNS records in registrar

2. **Certificate not issued**
   - Check port 80 is accessible
   - View logs: `kubectl logs -n cert-manager deployment/cert-manager`

3. **502 Bad Gateway**
   - Pods not ready: `kubectl get pods -n social-backend-prod`
   - Check logs: `kubectl logs -f deployment/social-backend-api-gateway -n social-backend-prod`

4. **CORS errors**
   - Update WEBSOCKET_ALLOWED_ORIGINS
   - Include all frontend domains

**Full troubleshooting guide:** See `DOMAIN_CONFIGURATION_GUIDE.md` section 🐛

---

## 📞 Support

Documentation files:
- `DOMAIN_CONFIGURATION_GUIDE.md` - Complete guide
- `DOMAIN_QUICK_REFERENCE.md` - Quick reference
- `KUBERNETES_DEPLOYMENT_GUIDE.md` - K8s deployment
- `KUBERNETES_QUICK_REFERENCE.md` - K8s commands

---

**Status:** ✅ All files created and ready for production domain configuration!

**Next:** Run `./deploy-production-domain.sh yourdomain.com` when ready.

