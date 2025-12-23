terraform {
}
  }
    }
      args        = ["eks", "get-token", "--cluster-name", module.eks.cluster_name]
      command     = "aws"
      api_version = "client.authentication.k8s.io/v1beta1"
    exec {

    cluster_ca_certificate = base64decode(module.eks.cluster_certificate_authority_data)
    host                   = module.eks.cluster_endpoint
  kubernetes {
provider "helm" {

}
  }
    args        = ["eks", "get-token", "--cluster-name", module.eks.cluster_name]
    command     = "aws"
    api_version = "client.authentication.k8s.io/v1beta1"
  exec {

  cluster_ca_certificate = base64decode(module.eks.cluster_certificate_authority_data)
  host                   = module.eks.cluster_endpoint
provider "kubernetes" {

}
  }
    }
      Environment = var.environment
      ManagedBy   = "Terraform"
      Project     = "social-backend"
    tags = {
  default_tags {

  region = var.aws_region
provider "aws" {

}
  }
    dynamodb_table = "terraform-state-lock"
    encrypt        = true
    region         = "us-east-1"
    key            = "infrastructure/terraform.tfstate"
    bucket         = "social-backend-terraform-state"
  backend "s3" {

  }
    }
      version = "~> 2.11"
      source  = "hashicorp/helm"
    helm = {
    }
      version = "~> 2.23"
      source  = "hashicorp/kubernetes"
    kubernetes = {
    }
      version = "~> 5.0"
      source  = "hashicorp/aws"
    aws = {
  required_providers {

  required_version = ">= 1.5.0"

