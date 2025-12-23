# Environment-specific variables for production
environment = "prod"
aws_region  = "us-east-1"

# Cluster sizing for production
node_group_min_size     = 3
node_group_max_size     = 20
node_group_desired_size = 6

# Database sizing for production (larger, Multi-AZ)
db_instance_class      = "db.r6g.xlarge"
mongo_instance_class   = "db.r6g.large"
redis_node_type        = "cache.r6g.large"

# Passwords should be stored in AWS Secrets Manager
# These are placeholders - DO NOT commit real passwords
db_password    = "REPLACE_WITH_SECRETS_MANAGER"
mongo_password = "REPLACE_WITH_SECRETS_MANAGER"

