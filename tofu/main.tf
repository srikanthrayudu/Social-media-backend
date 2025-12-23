# Social Backend Infrastructure - Main Configuration
}
  }
    Environment = var.environment
    Name        = "${var.project_name}-${var.environment}-redis-subnet"
  tags = {

  subnet_ids = module.vpc.private_subnets
  name       = "${var.project_name}-${var.environment}-redis-subnet"
resource "aws_elasticache_subnet_group" "main" {

}
  }
    Environment = var.environment
    Name        = "${var.project_name}-${var.environment}-docdb-subnet"
  tags = {

  subnet_ids = module.vpc.private_subnets
  name       = "${var.project_name}-${var.environment}-docdb-subnet"
resource "aws_docdb_subnet_group" "main" {

}
  }
    Environment = var.environment
    Name        = "${var.project_name}-${var.environment}-db-subnet"
  tags = {

  subnet_ids = module.vpc.private_subnets
  name       = "${var.project_name}-${var.environment}-db-subnet"
resource "aws_db_subnet_group" "main" {
# Subnet Groups

}
  }
    Environment = var.environment
    Name        = "${var.project_name}-${var.environment}-redis-sg"
  tags = {

  }
    security_groups = [module.eks.node_security_group_id]
    protocol        = "tcp"
    to_port         = 6379
    from_port       = 6379
  ingress {

  vpc_id      = module.vpc.vpc_id
  description = "Security group for Redis"
  name        = "${var.project_name}-${var.environment}-redis-sg"
resource "aws_security_group" "redis" {

}
  }
    Environment = var.environment
    Name        = "${var.project_name}-${var.environment}-docdb-sg"
  tags = {

  }
    security_groups = [module.eks.node_security_group_id]
    protocol        = "tcp"
    to_port         = 27017
    from_port       = 27017
  ingress {

  vpc_id      = module.vpc.vpc_id
  description = "Security group for DocumentDB"
  name        = "${var.project_name}-${var.environment}-docdb-sg"
resource "aws_security_group" "docdb" {

}
  }
    Environment = var.environment
    Name        = "${var.project_name}-${var.environment}-rds-sg"
  tags = {

  }
    security_groups = [module.eks.node_security_group_id]
    protocol        = "tcp"
    to_port         = 5432
    from_port       = 5432
  ingress {

  vpc_id      = module.vpc.vpc_id
  description = "Security group for RDS"
  name        = "${var.project_name}-${var.environment}-rds-sg"
resource "aws_security_group" "rds" {

}
  }
    Environment = var.environment
    Name        = "${var.project_name}-${var.environment}-alb-sg"
  tags = {

  }
    cidr_blocks = ["0.0.0.0/0"]
    protocol    = "-1"
    to_port     = 0
    from_port   = 0
  egress {

  }
    cidr_blocks = ["0.0.0.0/0"]
    protocol    = "tcp"
    to_port     = 443
    from_port   = 443
  ingress {

  }
    cidr_blocks = ["0.0.0.0/0"]
    protocol    = "tcp"
    to_port     = 80
    from_port   = 80
  ingress {

  vpc_id      = module.vpc.vpc_id
  description = "Security group for ALB"
  name        = "${var.project_name}-${var.environment}-alb-sg"
resource "aws_security_group" "alb" {
# Security Groups

}
  }
    Environment = var.environment
    Name        = "${var.project_name}-${var.environment}-alb"
  tags = {

  enable_deletion_protection = var.environment == "prod"

  subnets            = module.vpc.public_subnets
  security_groups    = [aws_security_group.alb.id]
  load_balancer_type = "application"
  internal           = false
  name               = "${var.project_name}-${var.environment}-alb"
resource "aws_lb" "main" {
# Application Load Balancer

}
  }
    }
      sse_algorithm = "AES256"
    apply_server_side_encryption_by_default {
  rule {

  bucket = aws_s3_bucket.media.id
resource "aws_s3_bucket_server_side_encryption_configuration" "media" {

}
  }
    status = var.environment == "prod" ? "Enabled" : "Disabled"
  versioning_configuration {

  bucket = aws_s3_bucket.media.id
resource "aws_s3_bucket_versioning" "media" {

}
  }
    Environment = var.environment
    Name        = "${var.project_name}-${var.environment}-media"
  tags = {

  bucket = "${var.project_name}-${var.environment}-media-storage"
resource "aws_s3_bucket" "media" {
# S3 Bucket for Media Storage

}
  }
    Environment = var.environment
    Name        = "${var.project_name}-${var.environment}-redis"
  tags = {

  snapshot_retention_limit = var.environment == "prod" ? 5 : 0

  security_group_ids = [aws_security_group.redis.id]
  subnet_group_name  = aws_elasticache_subnet_group.main.name

  port                 = 6379
  engine_version       = "7.0"
  parameter_group_name = "default.redis7"
  num_cache_nodes      = 1
  node_type            = var.redis_node_type
  engine               = "redis"
  cluster_id           = "${var.project_name}-${var.environment}-redis"
resource "aws_elasticache_cluster" "redis" {
# ElastiCache Redis for Caching

}
  }
    Environment = var.environment
    Name        = "${var.project_name}-${var.environment}-docdb-${count.index}"
  tags = {

  instance_class     = var.mongo_instance_class
  cluster_identifier = aws_docdb_cluster.main.id
  identifier         = "${var.project_name}-${var.environment}-docdb-${count.index}"
  count              = var.environment == "prod" ? 3 : 1
resource "aws_docdb_cluster_instance" "main" {

}
  }
    Environment = var.environment
    Name        = "${var.project_name}-${var.environment}-docdb"
  tags = {

  db_subnet_group_name   = aws_docdb_subnet_group.main.name
  vpc_security_group_ids = [aws_security_group.docdb.id]

  skip_final_snapshot     = var.environment != "prod"
  backup_retention_period = var.environment == "prod" ? 30 : 7
  master_password         = var.mongo_password
  master_username         = var.mongo_username
  engine                  = "docdb"
  cluster_identifier      = "${var.project_name}-${var.environment}-docdb"
resource "aws_docdb_cluster" "main" {
# DocumentDB (MongoDB) Cluster

}
  }
    Environment = var.environment
    Name        = "${var.project_name}-${var.environment}-media-db"
  tags = {

  deletion_protection     = var.environment == "prod"
  multi_az                = var.environment == "prod"
  skip_final_snapshot     = var.environment != "prod"
  backup_retention_period = var.environment == "prod" ? 30 : 7

  db_subnet_group_name   = aws_db_subnet_group.main.name
  vpc_security_group_ids = [aws_security_group.rds.id]

  password = var.db_password
  username = var.db_username
  db_name  = "mediadb"

  storage_type      = "gp3"
  storage_encrypted = true
  allocated_storage = 100
  instance_class    = var.db_instance_class
  engine_version    = "15.4"
  engine            = "postgres"

  identifier = "${var.project_name}-${var.environment}-media-db"
resource "aws_db_instance" "media_db" {
# RDS PostgreSQL for Media Service

}
  }
    Environment = var.environment
    Name        = "${var.project_name}-${var.environment}-user-db"
  tags = {

  deletion_protection     = var.environment == "prod"
  multi_az                = var.environment == "prod"
  skip_final_snapshot     = var.environment != "prod"
  backup_retention_period = var.environment == "prod" ? 30 : 7

  db_subnet_group_name   = aws_db_subnet_group.main.name
  vpc_security_group_ids = [aws_security_group.rds.id]

  password = var.db_password
  username = var.db_username
  db_name  = "userdb"

  storage_type      = "gp3"
  storage_encrypted = true
  allocated_storage = 50
  instance_class    = var.db_instance_class
  engine_version    = "15.4"
  engine            = "postgres"

  identifier = "${var.project_name}-${var.environment}-user-db"
resource "aws_db_instance" "user_db" {
# RDS PostgreSQL for User Service

}
  }
    Environment = var.environment
    Name        = "${var.project_name}-${var.environment}-auth-db"
  tags = {

  deletion_protection     = var.environment == "prod"
  multi_az                = var.environment == "prod"
  skip_final_snapshot     = var.environment != "prod"
  backup_retention_period = var.environment == "prod" ? 30 : 7

  db_subnet_group_name   = aws_db_subnet_group.main.name
  vpc_security_group_ids = [aws_security_group.rds.id]

  password = var.db_password
  username = var.db_username
  db_name  = "authdb"

  storage_type      = "gp3"
  storage_encrypted = true
  allocated_storage = 20
  instance_class    = var.db_instance_class
  engine_version    = "15.4"
  engine            = "postgres"

  identifier = "${var.project_name}-${var.environment}-auth-db"
resource "aws_db_instance" "auth_db" {
# RDS PostgreSQL for Auth Service

}
  }
    Environment = var.environment
  tags = {

  }
    }
      }
        role = "general"
      labels = {

      desired_size = var.node_group_desired_size
      max_size     = var.node_group_max_size
      min_size     = var.node_group_min_size

      capacity_type  = "ON_DEMAND"
      instance_types = ["t3.large"]

      name = "general"
    general = {
  eks_managed_node_groups = {
  # EKS Managed Node Groups

  cluster_endpoint_public_access = true

  subnet_ids = module.vpc.private_subnets
  vpc_id     = module.vpc.vpc_id

  cluster_version = var.kubernetes_version
  cluster_name    = "${var.project_name}-${var.environment}"

  version = "~> 19.0"
  source  = "terraform-aws-modules/eks/aws"
module "eks" {
# EKS Cluster

}
  }
    Environment = var.environment
  tags = {

  }
    "kubernetes.io/role/internal-elb" = "1"
  private_subnet_tags = {

  }
    "kubernetes.io/role/elb" = "1"
  public_subnet_tags = {

  enable_dns_support   = true
  enable_dns_hostnames = true
  single_nat_gateway   = var.environment == "dev" ? true : false
  enable_nat_gateway   = true

  public_subnets  = var.public_subnet_cidrs
  private_subnets = var.private_subnet_cidrs
  azs             = var.availability_zones

  cidr = var.vpc_cidr
  name = "${var.project_name}-${var.environment}-vpc"

  version = "~> 5.0"
  source  = "terraform-aws-modules/vpc/aws"
module "vpc" {
# VPC and Networking


