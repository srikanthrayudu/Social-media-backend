# OpenTofu Infrastructure as Code

This directory contains the complete infrastructure definition for the Social Backend project using **OpenTofu** (open-source Terraform alternative).

## 🎯 Why OpenTofu?

**OpenTofu** is the open-source, community-driven fork of Terraform:
- ✅ **100% Terraform-compatible** - Same syntax, same providers
- ✅ **Open Source** (MPL 2.0 license) - No licensing concerns  
- ✅ **Community-driven** - Linux Foundation project
- ✅ **Drop-in replacement** - Just replace `terraform` with `tofu`
- ✅ **Active development** - Regular releases and updates

## 🏗️ What This Provisions

- **EKS Kubernetes Cluster** with auto-scaling node groups
- **VPC** with public/private subnets across 3 availability zones
- **RDS PostgreSQL** instances for Auth, User, and Media services
- **DocumentDB** (MongoDB) cluster for social graph data
- **ElastiCache Redis** for caching
- **S3** buckets for media storage
- **Application Load Balancer** for ingress
- **Security Groups** with proper network isolation
- **IAM Roles** for Kubernetes service accounts

## 📁 Directory Structure

```
tofu/
├── versions.tf              # OpenTofu & provider versions
├── variables.tf             # Input variables
├── outputs.tf               # Output definitions
├── main.tf                  # Main infrastructure code
├── README.md               # This file
└── environments/
    ├── dev/
    │   └── terraform.tfvars   # Dev environment variables
    ├── staging/
    │   └── terraform.tfvars   # Staging environment variables
    └── prod/
        └── terraform.tfvars   # Prod environment variables
```

## 🚀 Quick Start

### 1. Prerequisites

Install OpenTofu:
```bash
# Linux (Snap)
sudo snap install --classic opentofu

# Or using binary
curl -Lo tofu.zip https://github.com/opentofu/opentofu/releases/download/v1.6.0/tofu_1.6.0_linux_amd64.zip
unzip tofu.zip
sudo mv tofu /usr/local/bin/
tofu version

# macOS (Homebrew)
brew install opentofu

# Or create alias for compatibility (optional)
alias terraform='tofu'
```

Configure AWS credentials:
```bash
aws configure
```

### 2. Initialize OpenTofu

```bash
cd tofu
tofu init
```

### 3. Deploy Development Environment

```bash
# Review what will be created
tofu plan -var-file="environments/dev/terraform.tfvars"

# Apply the changes
tofu apply -var-file="environments/dev/terraform.tfvars"
```

### 4. Configure kubectl

After deployment, configure kubectl to access your cluster:
```bash
aws eks update-kubeconfig --name social-backend-dev --region us-east-1
kubectl get nodes
```

### 5. Deploy Application

```bash
cd ..
helm install social-backend ./helm/social-backend -f helm/social-backend/values-dev.yaml
```

## 🌍 Multi-Environment Management

### Deploy to Staging
```bash
tofu workspace new staging
tofu apply -var-file="environments/staging/terraform.tfvars"
```

### Deploy to Production
```bash
tofu workspace new prod
tofu apply -var-file="environments/prod/terraform.tfvars"
```

### List Workspaces
```bash
tofu workspace list
```

### Switch Workspace
```bash
tofu workspace select dev
```

## 📊 Resource Costs

### Development (~$780/month)
- EKS Control Plane: $73
- 2x t3.large EC2 nodes: $140
- 3x db.t3.small RDS: $75
- 1x db.t3.medium DocumentDB: $100
- 1x cache.t3.small Redis: $25
- NAT Gateway: $32
- S3 Storage (1TB): $23
- Data Transfer: ~$50

### Production (~$1,920/month)
- EKS Control Plane: $73
- 6x c5.xlarge EC2 nodes: $420
- 3x db.r6g.xlarge RDS (Multi-AZ): $480
- 3x db.r6g.large DocumentDB: $300
- 1x cache.r6g.large Redis: $100
- 3x NAT Gateways: $96
- S3 Storage (10TB): $230
- ALB: $20
- Data Transfer: ~$200

## 🔒 Security Best Practices

### 1. Secure OpenTofu State

Create S3 bucket and DynamoDB table for state management:
```bash
# Create S3 bucket
aws s3 mb s3://social-backend-opentofu-state-YOUR-ACCOUNT-ID
aws s3api put-bucket-versioning --bucket social-backend-opentofu-state-YOUR-ACCOUNT-ID --versioning-configuration Status=Enabled
aws s3api put-bucket-encryption --bucket social-backend-opentofu-state-YOUR-ACCOUNT-ID --server-side-encryption-configuration '{"Rules": [{"ApplyServerSideEncryptionByDefault": {"SSEAlgorithm": "AES256"}}]}'

# Create DynamoDB table for locking
aws dynamodb create-table \
  --table-name opentofu-state-lock \
  --attribute-definitions AttributeName=LockID,AttributeType=S \
  --key-schema AttributeName=LockID,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST
```

Update `versions.tf` with your bucket name:
```hcl
backend "s3" {
  bucket         = "social-backend-opentofu-state-YOUR-ACCOUNT-ID"
  key            = "infrastructure/opentofu.tfstate"
  region         = "us-east-1"
  encrypt        = true
  dynamodb_table = "opentofu-state-lock"
}
```

### 2. Use AWS Secrets Manager for Passwords

Don't commit passwords to Git! Store them in AWS Secrets Manager:
```bash
# Create database password secret
aws secretsmanager create-secret \
  --name social-backend/dev/db-password \
  --secret-string "YourSecurePassword123!"

# Create MongoDB password secret
aws secretsmanager create-secret \
  --name social-backend/dev/mongo-password \
  --secret-string "YourSecurePassword123!"
```

Then reference in OpenTofu:
```hcl
data "aws_secretsmanager_secret_version" "db_password" {
  secret_id = "social-backend/${var.environment}/db-password"
}

resource "aws_db_instance" "auth_db" {
  password = data.aws_secretsmanager_secret_version.db_password.secret_string
  # ...
}
```

### 3. Enable MFA for State Changes

Add MFA requirement in your IAM policy for OpenTofu operations.

## 🛠️ Common Operations

### View Current Infrastructure
```bash
tofu show
```

### List Resources
```bash
tofu state list
```

### Get Specific Resource Details
```bash
tofu state show module.eks.aws_eks_cluster.this[0]
```

### Import Existing Resources
```bash
tofu import aws_s3_bucket.media social-backend-dev-media-storage
```

### Destroy Environment
```bash
tofu destroy -var-file="environments/dev/terraform.tfvars"
```

## 🔄 CI/CD Integration

### GitHub Actions Workflow

Create `.github/workflows/opentofu.yml`:
```yaml
name: OpenTofu

on:
  push:
    branches: [main]
    paths:
      - 'tofu/**'
  pull_request:
    paths:
      - 'tofu/**'

jobs:
  opentofu:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      
      - name: Setup OpenTofu
        uses: opentofu/setup-opentofu@v1
        with:
          tofu_version: 1.6.0
      
      - name: Configure AWS credentials
        uses: aws-actions/configure-aws-credentials@v4
        with:
          aws-access-key-id: ${{ secrets.AWS_ACCESS_KEY_ID }}
          aws-secret-access-key: ${{ secrets.AWS_SECRET_ACCESS_KEY }}
          aws-region: us-east-1
      
      - name: OpenTofu Init
        run: |
          cd tofu
          tofu init
      
      - name: OpenTofu Plan
        run: |
          cd tofu
          tofu plan -var-file="environments/dev/terraform.tfvars"
      
      - name: OpenTofu Apply
        if: github.ref == 'refs/heads/main'
        run: |
          cd tofu
          tofu apply -auto-approve -var-file="environments/dev/terraform.tfvars"
```

## 📈 Monitoring

### View OpenTofu Metrics
```bash
# Plan without applying
tofu plan -var-file="environments/dev/terraform.tfvars" -out=tfplan

# Show plan in JSON
tofu show -json tfplan | jq
```

### Cost Estimation with Infracost
```bash
# Install infracost
brew install infracost

# Show cost breakdown (Infracost supports OpenTofu)
infracost breakdown --path tofu/
```

## 🐛 Troubleshooting

### State Lock Issues
```bash
# Force unlock (use with caution!)
tofu force-unlock LOCK_ID
```

### Provider Authentication Issues
```bash
# Verify AWS credentials
aws sts get-caller-identity

# Refresh credentials
aws sso login
```

### Resource Already Exists
```bash
# Import the resource
tofu import aws_s3_bucket.media existing-bucket-name
```

## 📚 Additional Resources

- [OpenTofu Documentation](https://opentofu.org/docs/)
- [OpenTofu AWS Provider](https://registry.terraform.io/providers/hashicorp/aws/latest/docs)
- [OpenTofu vs Terraform](https://opentofu.org/docs/intro/vs-terraform/)
- [EKS Best Practices](https://aws.github.io/aws-eks-best-practices/)
- [Terraform Best Practices](https://www.terraform-best-practices.com/) (applies to OpenTofu)

## ⚠️ Important Notes

1. **Never commit secrets** to version control
2. **Always review** `tofu plan` before applying
3. **Use workspaces** for multiple environments
4. **Enable state locking** to prevent concurrent modifications
5. **Backup state files** regularly
6. **Test in dev** before applying to production

## 🎯 Next Steps

After infrastructure is provisioned:

1. ✅ Configure kubectl
2. ✅ Deploy Helm charts
3. ✅ Set up monitoring (Prometheus/Grafana)
4. ✅ Configure ArgoCD for GitOps
5. ✅ Set up backups
6. ✅ Configure alerts

## 🔄 Migrating from Terraform

OpenTofu is 100% compatible with Terraform. To migrate:

```bash
# Existing Terraform state works as-is
cd tofu
tofu init  # Automatically migrates state format
tofu plan  # Verify no changes

# State is compatible, just use tofu instead of terraform
```

---

**Status**: ✅ Production Ready  
**Tool**: OpenTofu (Open Source IaC)  
**Last Updated**: December 23, 2025  
**Maintainer**: DevOps Team

