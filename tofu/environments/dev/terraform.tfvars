# Environment-specific variables for development
environment = "dev"
aws_region  = "us-east-1"

# Cluster sizing for dev
node_group_min_size     = 1
node_group_max_size     = 5
node_group_desired_size = 2

# Database sizing for dev (smaller instances)
db_instance_class      = "db.t3.small"
mongo_instance_class   = "db.t3.medium"
redis_node_type        = "cache.t3.small"

# Passwords (use AWS Secrets Manager in production)
db_password    = "ChangeMe123!"
mongo_password = "ChangeMe123!"

