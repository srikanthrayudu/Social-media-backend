#!/bin/bash

##############################################################################
# Security Quick Fix Script
# Addresses the most critical vulnerabilities found in security audit
##############################################################################

set -e

echo "=========================================="
echo "Social Backend - Security Quick Fix"
echo "=========================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${GREEN}[✓]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[!]${NC} $1"
}

print_error() {
    echo -e "${RED}[✗]${NC} $1"
}

# Check if running in the correct directory
if [ ! -f "docker-compose.yml" ]; then
    print_error "Error: Must run from project root directory"
    exit 1
fi

echo "This script will fix critical security vulnerabilities:"
echo "1. Add .env to .gitignore"
echo "2. Create .env.example template"
echo "3. Generate new JWT secret"
echo "4. Disable H2 console in production"
echo "5. Update security configurations"
echo ""
read -p "Continue? (y/n) " -n 1 -r
echo
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    print_warning "Aborted by user"
    exit 1
fi

##############################################################################
# 1. Add .env to .gitignore
##############################################################################
echo ""
echo "Step 1: Securing .env file"
echo "----------------------------------------"

if grep -q "^\.env$" .gitignore 2>/dev/null; then
    print_status ".env already in .gitignore"
else
    echo ".env" >> .gitignore
    echo ".env.*" >> .gitignore
    echo "!.env.example" >> .gitignore
    print_status "Added .env to .gitignore"
fi

##############################################################################
# 2. Create .env.example
##############################################################################
echo ""
echo "Step 2: Creating .env.example template"
echo "----------------------------------------"

cat > .env.example << 'EOF'
# SECURITY WARNING: DO NOT commit actual values to version control
# Copy this file to .env and fill in your actual secrets

# PostgreSQL
POSTGRES_USER=postgres
POSTGRES_PASSWORD=CHANGE_ME_STRONG_PASSWORD
POSTGRES_DB=mediadb
POSTGRES_HOST=postgres
POSTGRES_PORT=5432

# MinIO
MINIO_ROOT_USER=CHANGE_ME
MINIO_ROOT_PASSWORD=CHANGE_ME_STRONG_PASSWORD
MINIO_API_PORT=9000
MINIO_CONSOLE_PORT=9001
S3_BUCKET=my-media-bucket
S3_ENDPOINT=http://minio:9000

# AWS SDK compatible settings (Media Service)
AWS_ACCESS_KEY_ID=CHANGE_ME
AWS_SECRET_ACCESS_KEY=CHANGE_ME_STRONG_SECRET
AWS_REGION=us-east-1

# Service tags (image version tags)
USER_SERVICE_TAG=0.0.1
MEDIA_SERVICE_TAG=0.0.1
FEED_SERVICE_TAG=0.0.1
AUTH_SERVICE_TAG=0.0.1
API_GATEWAY_TAG=0.0.1

# Service ports
USER_SERVICE_PORT=8081
MEDIA_SERVICE_PORT=8082
FEED_SERVICE_PORT=8083
AUTH_SERVICE_PORT=8084
API_GATEWAY_PORT=8080

# Spring JPA hbm2ddl
USER_SERVICE_DDL_AUTO=update
MEDIA_SERVICE_DDL_AUTO=update
AUTH_SERVICE_DDL_AUTO=update

# Security flags
USER_SERVICE_SECURITY_ENABLED=true
FEED_SERVICE_SECURITY_ENABLED=true
MEDIA_SERVICE_SECURITY_ENABLED=true
MESSAGING_SERVICE_SECURITY_ENABLED=true

# JWT Secret - GENERATE A NEW ONE WITH: openssl rand -base64 64
# MUST be the same across all services
JWT_SECRET=GENERATE_WITH_OPENSSL_RAND_BASE64_64
AUTH_JWT_SECRET=GENERATE_WITH_OPENSSL_RAND_BASE64_64

# Webhook Secrets
AUTH_WEBHOOK_SECRET=GENERATE_WITH_OPENSSL_RAND_BASE64_32
USER_SYNC_WEBHOOK_SECRET=GENERATE_WITH_OPENSSL_RAND_BASE64_32
EOF

print_status "Created .env.example template"

##############################################################################
# 3. Generate new secrets
##############################################################################
echo ""
echo "Step 3: Generating new secrets"
echo "----------------------------------------"

# Check if openssl is available
if ! command -v openssl &> /dev/null; then
    print_error "openssl not found. Please install openssl to generate secrets."
    echo "Manual generation required:"
    echo "  JWT_SECRET: openssl rand -base64 64"
    echo "  WEBHOOK_SECRET: openssl rand -base64 32"
else
    JWT_SECRET=$(openssl rand -base64 64)
    AUTH_WEBHOOK_SECRET=$(openssl rand -base64 32)
    USER_SYNC_WEBHOOK_SECRET=$(openssl rand -base64 32)

    print_status "Generated new JWT secret"
    print_status "Generated webhook secrets"

    echo ""
    print_warning "IMPORTANT: Update your .env file with these values:"
    echo ""
    echo "JWT_SECRET=$JWT_SECRET"
    echo "AUTH_JWT_SECRET=$JWT_SECRET"
    echo "AUTH_WEBHOOK_SECRET=$AUTH_WEBHOOK_SECRET"
    echo "USER_SYNC_WEBHOOK_SECRET=$USER_SYNC_WEBHOOK_SECRET"
    echo ""
    print_warning "Store these securely! They will not be shown again."
    echo ""

    # Optionally update .env if it exists
    if [ -f .env ]; then
        read -p "Update .env file automatically? (y/n) " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            # Backup current .env
            cp .env .env.backup.$(date +%Y%m%d_%H%M%S)
            print_status "Backed up current .env"

            # Update secrets
            sed -i "s|^JWT_SECRET=.*|JWT_SECRET=$JWT_SECRET|" .env
            sed -i "s|^AUTH_JWT_SECRET=.*|AUTH_JWT_SECRET=$JWT_SECRET|" .env
            sed -i "s|^AUTH_WEBHOOK_SECRET=.*|AUTH_WEBHOOK_SECRET=$AUTH_WEBHOOK_SECRET|" .env
            sed -i "s|^USER_SYNC_WEBHOOK_SECRET=.*|USER_SYNC_WEBHOOK_SECRET=$USER_SYNC_WEBHOOK_SECRET|" .env

            print_status "Updated .env with new secrets"
        fi
    fi
fi

##############################################################################
# 4. Create production profile configurations
##############################################################################
echo ""
echo "Step 4: Creating production configurations"
echo "----------------------------------------"

# Create application-prod.properties for services
create_prod_config() {
    local service=$1
    local config_file="$service/src/main/resources/application-prod.properties"

    mkdir -p "$(dirname "$config_file")"

    cat > "$config_file" << 'EOF'
# Production Configuration
# Activate with: -Dspring.profiles.active=prod

# Disable H2 Console
spring.h2.console.enabled=false

# Set logging to WARN/INFO
logging.level.root=WARN
logging.level.com.pm=INFO

# Disable debug endpoints
management.endpoints.web.exposure.include=health,info
management.endpoint.health.show-details=when-authorized

# Production security
server.error.include-message=never
server.error.include-stacktrace=never
EOF

    print_status "Created production config for $service"
}

# Create production configs for all services
for service in auth-service user-service media-service feed-service messaging-service; do
    if [ -d "$service" ]; then
        create_prod_config "$service"
    fi
done

##############################################################################
# 5. Update .gitignore comprehensively
##############################################################################
echo ""
echo "Step 5: Updating .gitignore"
echo "----------------------------------------"

cat >> .gitignore << 'EOF'

# Security - Secrets and credentials
.env
.env.*
!.env.example
*.pem
*.key
*.keystore
*.jks
secrets/
*.secret

# Backup files
*.backup
*.bak
*.old
EOF

print_status "Updated .gitignore with security patterns"

##############################################################################
# 6. Create security checklist
##############################################################################
echo ""
echo "Step 6: Creating security checklist"
echo "----------------------------------------"

cat > SECURITY_CHECKLIST.md << 'EOF'
# Security Checklist for Deployment

## Critical Actions (Before Production)

### Secrets Management
- [ ] Changed default JWT_SECRET
- [ ] Rotated all database passwords
- [ ] Generated unique webhook secrets
- [ ] Removed .env from git history
- [ ] Verified .env is in .gitignore
- [ ] Stored secrets in secure vault (AWS Secrets Manager, HashiCorp Vault, etc.)

### Configuration
- [ ] Disabled H2 console in production
- [ ] Restricted CORS to specific origins (no "*")
- [ ] Enabled CSRF protection (if applicable)
- [ ] Secured actuator endpoints (authentication required)
- [ ] Set logging to INFO/WARN level
- [ ] Disabled debug endpoints
- [ ] Set specific allowed origins in CORS

### Dependencies
- [ ] Updated all dependencies to latest stable versions
- [ ] Run OWASP dependency check
- [ ] Pinned Python dependency versions
- [ ] Scanned for known vulnerabilities

### Network Security
- [ ] Enabled HTTPS/TLS
- [ ] Configured firewall rules
- [ ] Isolated database networks
- [ ] Set up VPC/network segmentation

### Monitoring & Logging
- [ ] Set up security event monitoring
- [ ] Configure log aggregation
- [ ] Enable alerting for suspicious activity
- [ ] Set up audit logging

### Testing
- [ ] Run security scan (OWASP ZAP, Burp Suite)
- [ ] Perform penetration testing
- [ ] Test authentication/authorization
- [ ] Verify rate limiting works

### Documentation
- [ ] Document security architecture
- [ ] Create incident response plan
- [ ] Train team on security practices
- [ ] Review and update security policies

## Environment-Specific

### Development
- [ ] Use development-specific secrets
- [ ] Enable debug logging
- [ ] H2 console allowed (if needed)

### Staging
- [ ] Production-like security
- [ ] Test security configurations
- [ ] Verify SSL certificates

### Production
- [ ] All critical actions completed
- [ ] Regular security audits scheduled
- [ ] Backup and disaster recovery tested
- [ ] Compliance requirements met (GDPR, etc.)

## Regular Maintenance

### Weekly
- [ ] Review security logs
- [ ] Check for failed authentication attempts
- [ ] Monitor unusual activity

### Monthly
- [ ] Update dependencies
- [ ] Run vulnerability scans
- [ ] Review access controls

### Quarterly
- [ ] Rotate secrets/credentials
- [ ] Security training
- [ ] Review and update security policies
- [ ] Penetration testing

## Incident Response

If a security incident occurs:
1. Isolate affected systems immediately
2. Notify security team/management
3. Preserve evidence
4. Follow incident response plan
5. Conduct post-incident review

## Contacts

- Security Team: [EMAIL]
- On-Call: [PHONE]
- Incident Response: [PROCEDURE]
EOF

print_status "Created SECURITY_CHECKLIST.md"

##############################################################################
# Summary
##############################################################################
echo ""
echo "=========================================="
echo "Security Quick Fix - COMPLETE"
echo "=========================================="
echo ""
print_status "Completed security hardening tasks"
echo ""
print_warning "NEXT STEPS:"
echo "1. Review SECURITY_VULNERABILITY_REPORT.md for full details"
echo "2. Update .env with generated secrets (if not done automatically)"
echo "3. Commit .env.example and updated .gitignore"
echo "4. DO NOT commit .env file"
echo "5. Review SECURITY_CHECKLIST.md before deployment"
echo "6. Run: git status to verify changes"
echo ""
print_warning "CRITICAL: If .env was previously committed:"
echo "   git filter-branch --force --index-filter \\"
echo "     \"git rm --cached --ignore-unmatch .env\" \\"
echo "     --prune-empty --tag-name-filter cat -- --all"
echo "   git push --force --all"
echo ""
print_status "Security fixes applied successfully!"
echo ""

