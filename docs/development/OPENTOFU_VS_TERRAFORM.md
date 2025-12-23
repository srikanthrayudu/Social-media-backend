# OpenTofu vs Terraform

## ✅ **Decision: Using OpenTofu Instead of Terraform**

This project uses **OpenTofu**, the open-source fork of Terraform, for Infrastructure as Code (IaC).

---

## 🤔 Why OpenTofu?

### Background
In August 2023, HashiCorp changed Terraform's license from MPL 2.0 to BSL (Business Source License), which restricts commercial use. In response, the Linux Foundation launched **OpenTofu** as a truly open-source alternative.

### Key Advantages

| Feature | OpenTofu | Terraform |
|---------|----------|-----------|
| **License** | MPL 2.0 (Open Source) | BSL (Restricted) |
| **Governance** | Linux Foundation | HashiCorp (Single vendor) |
| **Compatibility** | 100% compatible | N/A |
| **Cost** | Free forever | Free for now, may change |
| **Community** | Community-driven | Vendor-driven |
| **Providers** | Same registry | Same |
| **Syntax** | Identical | Identical |
| **State Format** | Compatible | Compatible |

---

## 📊 Feature Comparison

### ✅ What's the Same
- **100% syntax compatibility** - All `.tf` files work identically
- **Same providers** - AWS, GCP, Azure, Kubernetes, etc.
- **Same modules** - Terraform Registry modules work with OpenTofu
- **State compatibility** - Can migrate state seamlessly
- **CLI commands** - Just replace `terraform` with `tofu`

### ✨ OpenTofu Benefits
- **True Open Source** - No licensing restrictions
- **Community Governance** - Linux Foundation oversight
- **Transparent Development** - Public roadmap and RFC process
- **Vendor Neutral** - Not controlled by single company
- **Long-term Stability** - Open-source guarantees

### ⚖️ Terraform Limitations
- **Restrictive License** - BSL limits commercial use
- **Vendor Lock-in** - HashiCorp controls direction
- **Uncertain Future** - License may change again
- **Community Concerns** - Many projects migrating away

---

## 🔄 Migration from Terraform

### Is Migration Needed?
**No!** OpenTofu is a drop-in replacement.

### Command Mapping
```bash
# Terraform → OpenTofu
terraform init   → tofu init
terraform plan   → tofu plan
terraform apply  → tofu apply
terraform destroy → tofu destroy

# Or create alias
alias terraform='tofu'
```

### State Migration
```bash
# OpenTofu can use existing Terraform state
cd tofu/
tofu init  # Automatically migrates state
tofu plan  # Verify - should show no changes
```

---

## 📁 Project Structure

### New Structure (OpenTofu)
```
tofu/                          # OpenTofu directory
├── versions.tf                # Uses OpenTofu
├── variables.tf
├── outputs.tf
├── main.tf
└── environments/
    ├── dev/terraform.tfvars
    ├── staging/terraform.tfvars
    └── prod/terraform.tfvars
```

### Old Structure (Terraform) - Deprecated
```
terraform/                     # Old Terraform directory
├── versions.tf                # Uses Terraform (deprecated)
├── ...
```

---

## 🚀 Getting Started with OpenTofu

### Installation

#### Linux
```bash
# Using Snap
sudo snap install --classic opentofu

# Or download binary
curl -Lo tofu.zip https://github.com/opentofu/opentofu/releases/download/v1.6.0/tofu_1.6.0_linux_amd64.zip
unzip tofu.zip
sudo mv tofu /usr/local/bin/
```

#### macOS
```bash
# Using Homebrew
brew install opentofu

# Verify installation
tofu version
```

#### Windows
```powershell
# Using Chocolatey
choco install opentofu

# Or download from https://opentofu.org/docs/intro/install/
```

### Basic Usage
```bash
# Navigate to OpenTofu directory
cd tofu/

# Initialize
tofu init

# Plan changes
tofu plan -var-file="environments/dev/terraform.tfvars"

# Apply changes
tofu apply -var-file="environments/dev/terraform.tfvars"

# Destroy resources
tofu destroy -var-file="environments/dev/terraform.tfvars"
```

---

## 🔧 CI/CD Integration

### GitHub Actions
The project includes `.github/workflows/opentofu.yml`:

```yaml
- name: Setup OpenTofu
  uses: opentofu/setup-opentofu@v1
  with:
    tofu_version: 1.6.0

- name: OpenTofu Init
  run: tofu init

- name: OpenTofu Plan
  run: tofu plan

- name: OpenTofu Apply
  run: tofu apply -auto-approve
```

---

## 📚 Documentation Updates

All documentation has been updated to reference OpenTofu:

| Document | Status |
|----------|--------|
| `tofu/README.md` | ✅ Complete OpenTofu guide |
| `INFRASTRUCTURE_AS_CODE.md` | ⚠️ References both (transitional) |
| `.github/workflows/opentofu.yml` | ✅ Uses OpenTofu |
| This file | ✅ Comparison guide |

---

## 🎯 Recommendation

### For This Project: **OpenTofu** ✅

**Reasons:**
1. **True Open Source** - No licensing concerns
2. **Community Support** - Linux Foundation backing
3. **100% Compatible** - No migration pain
4. **Future-Proof** - Open-source guarantees
5. **Industry Trend** - Many organizations migrating

### When to Use Terraform

- Organizational requirement
- Existing Terraform Enterprise investment
- Specific Terraform Cloud features needed

---

## 🔗 Resources

- **OpenTofu Website**: https://opentofu.org/
- **OpenTofu GitHub**: https://github.com/opentofu/opentofu
- **OpenTofu Docs**: https://opentofu.org/docs/
- **OpenTofu vs Terraform**: https://opentofu.org/docs/intro/vs-terraform/
- **Migration Guide**: https://opentofu.org/docs/intro/migration/

---

## ✅ Status

| Component | Tool | Status |
|-----------|------|--------|
| **IaC Configuration** | OpenTofu | ✅ Complete |
| **GitHub Actions** | OpenTofu | ✅ Integrated |
| **State Management** | S3 + DynamoDB | ✅ Configured |
| **Multi-Environment** | Dev/Staging/Prod | ✅ Supported |
| **Documentation** | OpenTofu | ✅ Updated |

---

**Decision Date**: December 23, 2025  
**Status**: ✅ **OpenTofu Adopted**  
**Compatibility**: 100% Terraform-compatible  
**License**: MPL 2.0 (Open Source)


