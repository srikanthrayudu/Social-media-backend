# Root-Level Markdown Files Index

This file documents which `.md` files are intentionally kept at the repository root and which have been moved into the `docs/` tree.

## Kept at Root (entry points only)

- `README.md` – primary project readme
- `DOCUMENTATION_INDEX.md` – high-level documentation map
- `ENDPOINT_MAP.md` – canonical API and gateway endpoint overview

## Organized into `docs/` by Topic

All other documentation has been systematically organized into topic-based folders:

### `/docs/security/`
- `403_LOGIN_FIX.md`
- `AUTH_TESTING_GUIDE.md`
- `CORS_DUPLICATE_HEADER_FIX.md`
- `HTTP_308_FIX_GUIDE.md`
- `SECURITY_CONFIGURATION_COMPLETE.md`
- `SECURITY_FIXES_COMPLETE.md`
- `SECURITY_FIX_SUMMARY.md`
- `SECURITY_QUICK_REFERENCE.md`

### `/docs/integration/`
Webhooks, WebSocket, and cross-service integration:
- `WEBHOOK_COMPLETE_ANALYSIS.md`
- `WEBHOOK_CONFIG_COMPLETE.md`
- `WEBHOOK_IMPLEMENTATION_COMPLETE.md`
- `WEBSOCKET_GATEWAY_ANALYSIS.md`
- `WEBSOCKET_QUICK_REFERENCE.md`
- `WEBSOCKET_SUMMARY.md`
- `FRONTEND_INTEGRATION_GUIDE_COMMENTS_SOCIAL_GRAPH.md`

### `/docs/services/`
Service-specific documentation organized by service name:

#### `/docs/services/user/`
- `USER_SERVICE_CONNECTIONS_MAP.md`
- `USER_SERVICE_ROUTING_ANALYSIS.md`
- `USER_CONTENT_COUNTERS_IMPLEMENTATION.md`
- `USER_QUOTA_DEFAULT_VALUES.md`
- `PROFILE_USERNAME_MISMATCH_FIX.md`

#### `/docs/services/media/`
- `MEDIA_SERVICE_QUOTA_INTEGRATION.md`

#### `/docs/services/messaging/`
- `MESSAGING_SERVICE_FIX.md`
- `MESSAGING_SERVICE_OPTIMIZATION_COMPLETE.md`
- `MESSAGING_SERVICE_DATA_REDUNDANCY_ANALYSIS.md`

#### `/docs/services/comment/`
- `COMMENT_SERVICE_INTEGRATION_COMPLETE.md`
- `COMMENT_SERVICE_INTEGRATION_GUIDE.md`
- `COMMENT_SERVICE_USER_DATA_REQUIREMENTS.md`
- `COMMENT_SERVICE_WEBHOOK_ADDED.md`

#### `/docs/services/social-graph/`
- `FOLLOWER_DATA_SEPARATION_CORRECT.md`

#### `/docs/services/feed/`
- `CONTENT_GENERATOR_UPDATE.md`
- `CONTENT_GENERATOR_TESTING_UPDATE_SUMMARY.md`

### `/docs/consistency/`
Data consistency, redundancy analysis, and audit reports:
- `CONSISTENCY_AUDIT_AND_SYNC_PLAN.md`
- `CONSISTENCY_INDEX.md`
- `CONSISTENCY_SYNC_COMPLETE.md`
- `FINAL_CONSISTENCY_SYNC_COMPLETE.md`
- `DATA_REDUNDANCY_COMPLETE_AUDIT.md`
- `REDUNDANCY_REMOVAL_COMPLETE.md`
- `REDUNDANCY_FIX_SUMMARY.txt`
- `CROSS_SERVICE_SYNC_AUDIT_COMPLETE.md`
- `DEEP_AUDIT_COMPLETE.md`

### `/docs/api/`
API documentation and Postman collections:
- `AI_AGENT_API_DOCUMENTATION.md`
- `AI_AGENT_QUICK_REFERENCE.md`
- `AI_AGENT_INTEGRATION_INDEX.md`
- `POSTMAN_COLLECTION_V1_UPDATE.md`
- `POSTMAN_CONSOLIDATION_SUMMARY.md`
- `POSTMAN_CONSOLIDATION_COMPLETE.md`

### `/docs/modeling/`
Data modeling and field naming conventions:
- `FIELD_NAMING_CONVENTION_ANALYSIS.md`
- `FIELD_NAMING_FINAL_CORRECTED.md`
- `GENERIC_VS_SPECIFIC_IDS_ANALYSIS.md`
- `CATEGORY_WEIGHTS_DEFAULT_INITIALIZATION.md`

### `/docs/configuration/`
Infrastructure and service configuration:
- `INFRASTRUCTURE_CONFIG.md`
- `API_GATEWAY_CONFIGURATION_FIX.md`
- `JWT_CONFIG_COMPLETE.md`
- `FRONTEND_API_URL_FIX.md`
- `REDIS_MINIO_FIX_COMPLETE.md`
- `ALL_SERVICES_CONFIG_UPDATE_COMPLETE.md`
- `GATEWAY_FIX_SUMMARY.md`
- `GATEWAY_ROUTING_FIX_SUMMARY.md`

### `/docs/setup/`
Local setup, environment, and infrastructure guides:
- `HOW_TO_RUN_SERVICES.md`
- `LOCAL_SETUP_GUIDE.md`
- `MINIO_LOCAL_SETUP.md`
- `MINIO_QUICK_REF.md`
- `MINIO_SETUP_COMPLETE.md`
- `MINIO_STAYS_RUNNING.md`
- `ML_MODEL_VENV_SETUP.md`
- `STOP_SERVICES_COMMAND.md`
- `DEMO_CREDENTIALS_UPDATED.md`

### `/docs/troubleshooting/`
Logging, debugging, and error resolution:
- `LOG_ANALYSIS_AND_FIXES.md`
- `LOG_ERROR_ANALYSIS.md`
- `LOG_FIX_SUMMARY.md`

### `/docs/fixes/`
Historical fix summaries and completion tracking:
- `ALL_COMPILATION_FIXES.md`
- `COMPILATION_FIXES_COMPLETE.md`
- `COMPLETE_FIX_ACTION_PLAN.md`
- `FIXES_SUMMARY.md`
- `ISSUE_RESOLUTION_COMPLETE.md`
- `FILE_ORGANIZATION_COMPLETE.md`

### `/docs/operations/`
Operational guides and scripts:
- `SERVICE_STARTUP_FLOW.md`
- `QUICK_FIX_INSTRUCTIONS.md`
- `SCRIPT_OUTPUT_EXAMPLE.md`

### `/docs/architecture/`
Architecture principles and design:
- `MICROSERVICES_ARCHITECTURE_PRINCIPLES.md`

### `/docs/` (root-level docs folder)
General documentation and reports:
- `VISUAL_SUMMARY.md`
- `QUICK_REFERENCE.md`
- `DBMS_PROJECT_REPORT.md`
- `DMBS_PROJECT_REPORT.md`

---

## Finding Documentation

1. **Start with** `DOCUMENTATION_INDEX.md` at the repository root for an overview
2. **For specific topics**, navigate to the relevant folder above
3. **For API references**, see `/docs/api/` and `ENDPOINT_MAP.md`
4. **For setup**, see `/docs/setup/` and individual service READMEs
5. **For troubleshooting**, check `/docs/troubleshooting/` first

All documentation is version-controlled via Git, so you can track changes over time.
