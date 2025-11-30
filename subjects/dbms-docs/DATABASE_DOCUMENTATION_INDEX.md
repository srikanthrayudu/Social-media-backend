# Database Documentation Index
## Social Media Backend Platform

This document serves as the main entry point for all database-related documentation.

---

## 📚 Documentation Suite

This project includes comprehensive database documentation across multiple files:

### 1. 📊 [DATABASE_MANAGEMENT_SYSTEM_REPORT.md](DATABASE_MANAGEMENT_SYSTEM_REPORT.md)
**Complete Database System Report** *(~500+ lines)*

The most comprehensive document covering:
- Executive summary and architecture overview
- Detailed schema definitions for all tables
- Complete field descriptions and constraints
- Relationship mappings and foreign keys
- Performance considerations and indexing strategies
- Security, backup, and recovery procedures
- Production recommendations and best practices

**Best for:** Understanding the complete system, architecture decisions, and production planning.

---

### 2. 🎨 [DATABASE_SCHEMA_DIAGRAM.md](DATABASE_SCHEMA_DIAGRAM.md)
**Visual Database Schemas and Diagrams** *(Mermaid-based)*

Visual representations including:
- Entity Relationship Diagrams (ERD) for all databases
- System architecture diagrams
- Data flow sequences
- Cross-service integration diagrams
- Connection architecture
- Future enhancement roadmap

**Best for:** Visual learners, presentations, and understanding data relationships.

---

### 3. ⚡ [DATABASE_QUICK_REFERENCE.md](DATABASE_QUICK_REFERENCE.md)
**Quick Reference and Command Guide**

Practical quick reference with:
- All tables/collections at a glance
- Connection strings (dev and production)
- Essential SQL queries and MongoDB commands
- Backup and restore procedures
- Health check commands
- Performance tuning tips
- Troubleshooting guide

**Best for:** Daily operations, troubleshooting, and quick lookups.

---

### 4. 🔐 [DATABASE_CREDENTIALS.md](DATABASE_CREDENTIALS.md)
**Credentials and Access Management** *(Pre-existing)*

Security-focused documentation:
- Current development credentials
- Recommended production credential strategy
- Access control setup
- Secret management guidelines

**Best for:** DevOps, security setup, and deployment configuration.

---

## 🗃️ Database Summary

### Overview Statistics

| Metric | Count |
|--------|-------|
| **Total Databases** | 4 (3 PostgreSQL + 1 MongoDB) |
| **Total Tables** | 12 (PostgreSQL) |
| **Total Collections** | 2 (MongoDB) |
| **Storage Systems** | 6 (incl. Redis, MinIO) |
| **Microservices** | 4 (with databases) |
| **Foreign Key Relations** | 9 |
| **Indexed Fields** | 16+ |

---

## 📦 Database Instances

### Production Databases

1. **authdb** (PostgreSQL)
   - Service: Auth Service
   - Port: 5432
   - Tables: 5
   - Purpose: Authentication & authorization

2. **userdb** (PostgreSQL)
   - Service: User Service
   - Port: 5434
   - Tables: 3
   - Purpose: User profiles & preferences

3. **mediadb** (PostgreSQL)
   - Service: Media Service
   - Port: 5433
   - Tables: 4
   - Purpose: Media content metadata

4. **messaging** (MongoDB)
   - Service: Messaging Service
   - Port: 27017
   - Collections: 2
   - Purpose: Real-time messaging

### Supporting Systems

5. **Redis**
   - Port: 6379
   - Purpose: Caching & sessions

6. **MinIO**
   - Ports: 9000, 9001
   - Purpose: Object storage (S3-compatible)

---

## 🔗 Table Relationships Overview

### Auth Service (authdb)
```
auth_user (1) → (N) userapp
auth_user (1) → (N) passkey
auth_user (1) → (N) email_verification
userapp (1) → (N) password_reset_token
```

### User Service (userdb)
```
users (1) → (1) user_preferences
users (1) → (N) user_priority
```

### Media Service (mediadb)
```
reels (1) → (N) reel_hashtags
reels (1) → (N) reel_tags
reels (1) → (N) reel_category_boxes
```

### Messaging Service (messaging)
```
conversations (1) → (N) messages
```

---

## 📋 Quick Access Tables

### All Database Tables/Collections

| Database | Table/Collection | Rows (Dev) | Primary Purpose |
|----------|------------------|------------|-----------------|
| authdb | auth_user | ~10 | Core authentication |
| authdb | userapp | ~10 | Application users |
| authdb | passkey | ~5 | Passkey credentials |
| authdb | email_verification | ~10 | Email tokens |
| authdb | password_reset_token | ~5 | Reset tokens |
| userdb | users | ~10 | User profiles |
| userdb | user_preferences | ~10 | User settings |
| userdb | user_priority | ~50 | Category priorities |
| mediadb | reels | ~50 | Media content |
| mediadb | reel_hashtags | ~150 | Hashtags |
| mediadb | reel_tags | ~100 | Tags |
| mediadb | reel_category_boxes | ~75 | Categories |
| messaging | conversations | ~5 | Chat conversations |
| messaging | messages | ~100 | Chat messages |

---

## 🚀 Getting Started

### For Developers
1. Start with [DATABASE_QUICK_REFERENCE.md](DATABASE_QUICK_REFERENCE.md)
2. Learn connection strings and basic queries
3. Understand table relationships

### For Architects
1. Read [DATABASE_MANAGEMENT_SYSTEM_REPORT.md](DATABASE_MANAGEMENT_SYSTEM_REPORT.md)
2. Review architecture decisions and patterns
3. Study [DATABASE_SCHEMA_DIAGRAM.md](DATABASE_SCHEMA_DIAGRAM.md) for visual overview

### For DevOps
1. Check [DATABASE_CREDENTIALS.md](DATABASE_CREDENTIALS.md) for access setup
2. Review backup procedures in [DATABASE_QUICK_REFERENCE.md](DATABASE_QUICK_REFERENCE.md)
3. Implement monitoring from [DATABASE_MANAGEMENT_SYSTEM_REPORT.md](DATABASE_MANAGEMENT_SYSTEM_REPORT.md)

### For New Team Members
1. Start with this index file
2. Browse [DATABASE_SCHEMA_DIAGRAM.md](DATABASE_SCHEMA_DIAGRAM.md) for visual understanding
3. Use [DATABASE_QUICK_REFERENCE.md](DATABASE_QUICK_REFERENCE.md) for daily work

---

## 🔍 Common Use Cases

### "I need to understand the database architecture"
→ [DATABASE_MANAGEMENT_SYSTEM_REPORT.md](DATABASE_MANAGEMENT_SYSTEM_REPORT.md) - Section: Database Architecture Overview

### "I need to see how tables relate to each other"
→ [DATABASE_SCHEMA_DIAGRAM.md](DATABASE_SCHEMA_DIAGRAM.md) - ERD diagrams

### "I need database connection strings"
→ [DATABASE_QUICK_REFERENCE.md](DATABASE_QUICK_REFERENCE.md) - Section: Database Connection Strings

### "I need to run a backup"
→ [DATABASE_QUICK_REFERENCE.md](DATABASE_QUICK_REFERENCE.md) - Section: Backup Commands

### "I need to troubleshoot a database issue"
→ [DATABASE_QUICK_REFERENCE.md](DATABASE_QUICK_REFERENCE.md) - Section: Troubleshooting Guide

### "I need to set up production databases"
→ [DATABASE_MANAGEMENT_SYSTEM_REPORT.md](DATABASE_MANAGEMENT_SYSTEM_REPORT.md) - Section: Recommendations & Best Practices

### "I need database credentials"
→ [DATABASE_CREDENTIALS.md](DATABASE_CREDENTIALS.md)

---

## 📊 Database Technology Stack

```
┌─────────────────────────────────────────┐
│        Application Services              │
│  (Auth, User, Media, Messaging, Feed)   │
└─────────────────┬───────────────────────┘
                  │
    ┌─────────────┼─────────────┐
    │             │             │
    ▼             ▼             ▼
┌─────────┐  ┌─────────┐  ┌─────────┐
│PostgreSQL│ │ MongoDB │  │  Redis  │
│   3x     │  │   1x    │  │   1x    │
└─────────┘  └─────────┘  └─────────┘
                                │
                                ▼
                          ┌─────────┐
                          │  MinIO  │
                          │   1x    │
                          └─────────┘
```

### Technology Versions
- **PostgreSQL:** 16 Alpine
- **MongoDB:** Latest
- **Redis:** 7 Alpine
- **MinIO:** Latest
- **JPA/Hibernate:** Spring Boot 3.x compatible
- **Spring Data MongoDB:** Spring Boot 3.x compatible

---

## 🛠️ Development vs Production

### Development Setup
- **Databases:** Docker containers (local)
- **Fallback:** H2 in-memory databases
- **Credentials:** Simple (postgres/postgres)
- **SSL:** Disabled
- **Backups:** Manual

### Production Setup (Recommended)
- **Databases:** Managed services (AWS RDS, DocumentDB, ElastiCache)
- **Fallback:** None (production requires real databases)
- **Credentials:** Strong, secret-managed
- **SSL:** Required
- **Backups:** Automated, off-site

---

## 📈 Database Growth Projections

### Year 1 Estimates (100K users)
- **authdb:** 500 MB
- **userdb:** 1 GB
- **mediadb:** 5 GB (metadata only)
- **messaging:** 10 GB
- **MinIO:** 25 TB (media files)
- **Redis:** 2 GB (cache)

### Scaling Strategy
- **Read Replicas:** PostgreSQL replication for read-heavy queries
- **Sharding:** MongoDB sharding for messaging at 1M+ users
- **Partitioning:** Table partitioning for time-series data
- **CDN:** CloudFront/CloudFlare for media delivery

---

## 🔐 Security Highlights

### Authentication
- BCrypt password hashing (strength 12)
- Passkey/WebAuthn support
- JWT token-based sessions

### Database Security
- Separate database users per service
- Minimal privilege principle
- SSL/TLS encryption in production
- No cross-service database access

### Data Protection
- Email verification tokens (24h expiry)
- Password reset tokens (single-use)
- Soft deletes for messages
- Audit trails via timestamps

---

## 📝 Maintenance Checklist

### Daily
- [ ] Monitor database health checks
- [ ] Check error logs for exceptions
- [ ] Verify backup completion

### Weekly
- [ ] Review slow query logs
- [ ] Analyze table/index usage
- [ ] Check disk space utilization

### Monthly
- [ ] Run VACUUM ANALYZE on PostgreSQL
- [ ] Review and optimize indexes
- [ ] Update statistics
- [ ] Security audit

### Quarterly
- [ ] Review and update credentials
- [ ] Test backup restoration
- [ ] Capacity planning review
- [ ] Performance benchmark

---

## 🎯 Key Features

### Microservices Architecture
- Database-per-service pattern
- Loose coupling between services
- Independent scaling
- Technology heterogeneity (SQL + NoSQL)

### Data Consistency
- ACID compliance in PostgreSQL
- Eventual consistency for cross-service data
- Application-level referential integrity
- Event-driven synchronization

### Performance
- Strategic indexing
- Connection pooling (HikariCP)
- Redis caching layer
- Query optimization

### Reliability
- Health checks on all databases
- Automated backups
- Replica support (planned)
- Failover capability (planned)

---

## 📞 Support & Contact

### Documentation Issues
If you find errors or have suggestions for improving this documentation:
1. Create an issue in the project repository
2. Contact the backend team lead
3. Submit a pull request with corrections

### Database Issues
For production database issues:
1. Check [DATABASE_QUICK_REFERENCE.md](DATABASE_QUICK_REFERENCE.md) troubleshooting section
2. Review service logs
3. Contact the database administrator
4. Escalate to on-call engineer if critical

---

## 🔄 Document Versions

| Document | Version | Last Updated | Status |
|----------|---------|--------------|--------|
| DATABASE_MANAGEMENT_SYSTEM_REPORT.md | 1.0 | 2025-11-12 | Current |
| DATABASE_SCHEMA_DIAGRAM.md | 1.0 | 2025-11-12 | Current |
| DATABASE_QUICK_REFERENCE.md | 1.0 | 2025-11-12 | Current |
| DATABASE_CREDENTIALS.md | 1.0 | [Earlier] | Current |
| DATABASE_DOCUMENTATION_INDEX.md | 1.0 | 2025-11-12 | Current |

---

## 🎓 Learning Resources

### Recommended Reading Order
1. **Beginners:** Start here → Quick Reference → Schema Diagrams
2. **Intermediate:** All documents → Focus on architecture patterns
3. **Advanced:** Full report → Plan production strategy

### External Resources
- **PostgreSQL Tutorial:** https://www.postgresqltutorial.com/
- **MongoDB University:** https://university.mongodb.com/
- **Redis University:** https://university.redis.com/
- **Microservices Database Patterns:** https://microservices.io/patterns/data/

---

## 📌 Quick Links

- [Complete System Report](DATABASE_MANAGEMENT_SYSTEM_REPORT.md)
- [Visual Diagrams](DATABASE_SCHEMA_DIAGRAM.md)
- [Quick Reference](DATABASE_QUICK_REFERENCE.md)
- [Credentials Guide](DATABASE_CREDENTIALS.md)
- [Main README](../../README.md)
- [Architecture Guide](../../ARCHITECTURE.md)
- [API Reference](../../API_REFERENCE.md)

---

**Document Generated:** November 12, 2025  
**Last Updated:** November 12, 2025  
**Version:** 1.0  
**Maintained By:** Backend Team

---

*This documentation is part of the Social Media Backend Platform project. All database implementations follow industry best practices and are designed for scalability, security, and maintainability.*

