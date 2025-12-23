# Environment-specific variables for staging
environment = "staging"
aws_region  = "us-east-1"

# Cluster sizing for staging
node_group_min_size     = 2
node_group_max_size     = 8
node_group_desired_size = 3

# Database sizing for staging
db_instance_class      = "db.t3.medium"
mongo_instance_class   = "db.t3.medium"
redis_node_type        = "cache.t3.medium"

# Passwords (use AWS Secrets Manager in production)
db_password    = "ChangeMe123!"
mongo_password = "ChangeMe123!"

