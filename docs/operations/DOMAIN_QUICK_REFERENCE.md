# 🌐 Domain Configuration - Quick Reference

## 📋 One-Command Deployment

```bash
# Deploy with your domain (replaces yourdomain.com everywhere)
./deploy-production-domain.sh example.com admin@example.com
```

## 🎯 What You Need

1. **A domain name** (e.g., `example.com`)
2. **DNS access** to create A/CNAME records
3. **Kubernetes cluster** with:
   - Nginx Ingress Controller
   - cert-manager (for SSL)

## 🔧 Quick Setup Steps

### 1. Update Your Domain in Files

**File: `helm/social-backend/values-prod.yaml`**
```yaml
apiGateway:
  ingress:
    hosts:
      - host: api.example.com  # ← Change this
    tls:
      - hosts:
          - api.example.com  # ← Change this
```

**File: `k8s-configmap-service-urls.yaml`**
```yaml
data:
  WEBSOCKET_ALLOWED_ORIGINS: "https://example.com,https://www.example.com"
```

**File: `k8s/cert-manager-issuer.yaml`**
```yaml
spec:
  acme:
    email: admin@example.com  # ← Change this
```

### 2. Configure DNS

Get your cluster IP:
```bash
kubectl get svc -n ingress-nginx ingress-nginx-controller
# Note the EXTERNAL-IP
```

Create DNS records:
| Type | Name | Value       |
|------|------|-------------|
| A    | api  | YOUR.IP.HERE|
| A    | @    | YOUR.IP.HERE|
| A    | www  | YOUR.IP.HERE|

### 3. Deploy

```bash
# Method 1: Use the automated script
./deploy-production-domain.sh example.com admin@example.com

# Method 2: Manual Helm deployment
helm upgrade --install social-backend ./helm/social-backend \
  --namespace social-backend-prod \
  --create-namespace \
  --values ./helm/social-backend/values-prod.yaml \
  --set apiGateway.ingress.hosts[0].host=api.example.com \
  --set apiGateway.ingress.tls[0].hosts[0]=api.example.com \
  --wait
```

## ✅ Verify Setup

```bash
# 1. Check DNS
nslookup api.example.com

# 2. Check certificate
kubectl get certificate -n social-backend-prod

# 3. Test API
curl https://api.example.com/actuator/health

# 4. View logs
kubectl logs -f deployment/social-backend-api-gateway -n social-backend-prod
```

## 🔒 SSL Certificate

**Automatic with cert-manager:**
- Requests certificate from Let's Encrypt
- Validates domain via HTTP-01 challenge
- Auto-renews before expiration
- Certificate should be "Ready: True" within 5 minutes

**Check status:**
```bash
kubectl describe certificate api-gateway-tls -n social-backend-prod
```

## 🐛 Quick Troubleshooting

| Issue | Quick Fix |
|-------|-----------|
| DNS not resolving | Wait 5-60 min for propagation, check registrar |
| Certificate not issued | Ensure port 80 accessible, check cert-manager logs |
| 502 Bad Gateway | Check pods: `kubectl get pods -n social-backend-prod` |
| CORS errors | Update WEBSOCKET_ALLOWED_ORIGINS, restart deployments |

## 🎨 Frontend Integration

Update your frontend config:
```javascript
// .env or config file
VITE_API_BASE_URL=https://api.example.com
VITE_WS_URL=wss://api.example.com/ws
```

## 📚 Full Documentation

For detailed instructions, see:
- **[DOMAIN_CONFIGURATION_GUIDE.md](DOMAIN_CONFIGURATION_GUIDE.md)** - Complete guide
- **[KUBERNETES_DEPLOYMENT_GUIDE.md](KUBERNETES_DEPLOYMENT_GUIDE.md)** - K8s deployment

## 🚨 Common Mistakes to Avoid

- ❌ Forgetting to update DNS records
- ❌ Using HTTP instead of HTTPS for API calls
- ❌ Not including all frontend domains in CORS
- ❌ Using production Let's Encrypt for testing (rate limits!)
- ❌ Not waiting for DNS propagation

## 💡 Pro Tips

✅ Test with Let's Encrypt staging first:
```yaml
cert-manager.io/cluster-issuer: "letsencrypt-staging"
```

✅ Include all frontend subdomains in CORS:
```
https://example.com,https://www.example.com,https://app.example.com
```

✅ Monitor certificate expiry (auto-renews at 30 days):
```bash
kubectl get certificate -A -w
```

✅ Use wildcard DNS for flexibility:
```
*.example.com → YOUR.IP.HERE
```

## 🎯 Success Checklist

- [ ] Domain purchased and DNS accessible
- [ ] DNS records created (A or CNAME)
- [ ] cert-manager installed in cluster
- [ ] ClusterIssuer created
- [ ] values-prod.yaml updated with domain
- [ ] ConfigMap updated with CORS origins
- [ ] Deployed to production namespace
- [ ] Certificate shows "Ready: True"
- [ ] API responds at https://api.yourdomain.com
- [ ] Frontend connects successfully

---

**Quick Deploy Command:**
```bash
./deploy-production-domain.sh yourdomain.com admin@yourdomain.com
```

**That's it!** 🚀

