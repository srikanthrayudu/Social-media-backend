# Documentation Index

Welcome to the Social Media Backend documentation. All documentation is organized by category for easy navigation.

## 📁 Directory Structure

```
docs/
├── README.md (this file)
├── architecture/         # System architecture and design
├── deployment/          # Deployment and setup guides
├── services/            # Service-specific documentation
├── security/            # Security and authentication
├── frontend/            # Frontend integration
├── implementation/      # Implementation details
├── quick-reference/     # Quick reference guides
├── future/             # Future architecture plans
└── cleanup/            # Cleanup and maintenance
```

## 📚 Documentation Categories

### 🏗️ Architecture
System design, architecture patterns, and service communication.

**Location:** `docs/architecture/`

Key documents:
- System architecture overview
- Hybrid architecture guide
- Messaging architecture
- Service communication patterns
- JWT security architecture

[Browse Architecture Docs →](architecture/)

### 🚀 Deployment
Setup guides, Docker configuration, and deployment instructions.

**Location:** `docs/deployment/`

Key documents:
- Docker deployment guide
- Getting started guide
- Container orchestration
- JDK 25 setup
- WSL2 networking guide

[Browse Deployment Docs →](deployment/)

### 🔧 Services
Documentation for each microservice including APIs, integration, and sync.

**Location:** `docs/services/`

Key documents:
- API reference
- Microservices quickstart
- User service documentation
- Feed service integration
- Messaging service integration

[Browse Service Docs →](services/)

### 🔐 Security
Security implementation, JWT, authentication, and vulnerability reports.

**Location:** `docs/security/`

Key documents:
- JWT implementation
- Security audit summary
- Security vulnerability report
- JWT quick reference

[Browse Security Docs →](security/)

### 🎨 Frontend
Frontend integration guides, API endpoints, and Vaadin documentation.

**Location:** `docs/frontend/`

Key documents:
- Frontend API guide
- Frontend integration summary
- Vaadin quick reference
- Endpoint quick reference

[Browse Frontend Docs →](frontend/)

### 💻 Implementation
Technical implementation details including categories, AI/ML, webhooks, and more.

**Location:** `docs/implementation/`

Key documents:
- 15 categories implementation
- AI/ML documentation
- Content generator
- Database design
- gRPC implementation
- RabbitMQ implementation
- Webhook implementation
- Virtual threads

[Browse Implementation Docs →](implementation/)

### ⚡ Quick Reference
Quick reference cards, fixes, and cheat sheets.

**Location:** `docs/quick-reference/`

Key documents:
- Quick reference card
- Quick fixes for services
- ML sync quick reference
- Documentation structure
- TODO roadmap

[Browse Quick Reference →](quick-reference/)

### 🔮 Future
Future architecture plans and roadmap.

**Location:** `docs/future/`

Key documents:
- Future architecture index
- Future architecture guide
- Future architecture completion

[Browse Future Plans →](future/)

### 🧹 Cleanup
Documentation cleanup guides and maintenance.

**Location:** `docs/cleanup/`

[Browse Cleanup Docs →](cleanup/)

## 🔍 Finding Documentation

### By Task

**Getting Started**
- [Getting Started](deployment/GETTING_STARTED.md)
- [Docker Quick Start](deployment/DOCKER_QUICK_START.md)
- [Microservices Quickstart](services/MICROSERVICES_QUICKSTART.md)

**Development**
- [Architecture Overview](architecture/ARCHITECTURE.md)
- [API Reference](services/API_REFERENCE.md)
- [Implementation Guides](implementation/)

**Deployment**
- [Docker Deployment](deployment/DOCKER_DEPLOYMENT.md)
- [Container Orchestration](deployment/CONTAINER_ORCHESTRATION_INDEX.md)
- [JDK 25 Setup](deployment/JDK25_MAVEN_SETUP.md)

**Security**
- [JWT Implementation](security/JWT_IMPLEMENTATION_SUMMARY.md)
- [Security Audit](security/SECURITY_AUDIT_SUMMARY.md)
- [JWT Quick Reference](security/JWT_SECURITY_QUICK_REFERENCE.md)

**Frontend Integration**
- [Frontend API Guide](frontend/FRONTEND_API_GUIDE.md)
- [Frontend Integration](frontend/FRONTEND_INTEGRATION_SUMMARY.md)
- [Vaadin Reference](frontend/VAADIN_QUICK_REFERENCE.md)

### By Service

- **API Gateway**: [API Reference](services/API_REFERENCE.md)
- **Auth Service**: [JWT Documentation](security/JWT_DOCUMENTATION_INDEX.md)
- **User Service**: [User Service Docs](services/USER_SERVICE_DOCUMENTATION_COMPLETE.md)
- **Feed Service**: [Feed Integration](services/FEED_SERVICE_FRONTEND_INTEGRATION.md)
- **Messaging Service**: [Messaging Integration](services/MESSAGING_SERVICE_INTEGRATION_SUMMARY.md)
- **Media Service**: [Quick Fix Guide](quick-reference/QUICK_FIX_MEDIA_USER_SYNC.md)
- **ML Model**: [ML Enhancement](implementation/ML_MODEL_ENHANCEMENT_COMPLETE.md)

### By Technology

- **Docker**: [Deployment Guide](deployment/DOCKER_DEPLOYMENT.md)
- **gRPC**: [gRPC Implementation](implementation/GRPC_IMPLEMENTATION.md)
- **RabbitMQ**: [RabbitMQ Guide](implementation/RABBITMQ_IMPLEMENTATION_SUMMARY.md)
- **Webhooks**: [Webhook Implementation](implementation/WEBHOOK_IMPLEMENTATION_SUMMARY.md)
- **JWT**: [JWT Implementation](security/JWT_IMPLEMENTATION_SUMMARY.md)
- **Vaadin**: [Vaadin Reference](frontend/VAADIN_QUICK_REFERENCE.md)

## 📖 Documentation Standards

### File Naming
- Use `UPPERCASE_WITH_UNDERSCORES.md` for markdown files
- Use descriptive names that indicate content
- Add category prefix when helpful (e.g., `JWT_`, `DOCKER_`)

### Organization
- Place files in the most appropriate category
- Create subcategories if needed
- Keep related docs together

### Content
- Start with a clear title and overview
- Use headers for navigation
- Include code examples where helpful
- Link to related documentation

## 🔄 Recent Updates

- **2025-12-01**: Reorganized all documentation into categorized structure
- Created comprehensive README with navigation
- Archived old status reports and fix documentation
- Simplified Docker configuration to single docker-compose.yml

## 🆘 Support

### Need Help?

1. **Getting Started**: Start with [Getting Started Guide](deployment/GETTING_STARTED.md)
2. **Quick Reference**: Check [Quick Reference Card](quick-reference/QUICK_REFERENCE_CARD.md)
3. **Troubleshooting**: See service-specific documentation
4. **Architecture**: Review [Architecture Overview](architecture/ARCHITECTURE.md)

### Common Questions

**Q: How do I build and run the project?**  
A: See [Docker Deployment](deployment/DOCKER_DEPLOYMENT.md) and [Getting Started](deployment/GETTING_STARTED.md)

**Q: How do services communicate?**  
A: See [Service Communication Architecture](architecture/SERVICE_COMMUNICATION_ARCHITECTURE.md)

**Q: How is authentication implemented?**  
A: See [JWT Implementation](security/JWT_IMPLEMENTATION_SUMMARY.md)

**Q: How do I integrate with the frontend?**  
A: See [Frontend Integration Summary](frontend/FRONTEND_INTEGRATION_SUMMARY.md)

**Q: What's planned for the future?**  
A: See [Future Architecture Index](future/FUTURE_ARCHITECTURE_INDEX.md)

## 📝 Contributing to Documentation

When adding or updating documentation:

1. Choose the appropriate category
2. Use clear, descriptive titles
3. Follow the existing format
4. Update this index if adding new categories
5. Link to related documentation

## 🔗 External Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Docker Documentation](https://docs.docker.com/)
- [JWT.io](https://jwt.io/)
- [RabbitMQ Documentation](https://www.rabbitmq.com/documentation.html)

---

**Last Updated:** December 1, 2025  
**Documentation Version:** 2.0  
**Project Version:** 1.0.0

