# Frontend Documentation

This directory contains all frontend-related documentation for building a React application using **Feature-Sliced Design (FSD)** architecture.

---

## 📚 Documentation Index

### 🎨 Visual Learning (Start Here!)

**[FSD_VISUAL_GUIDE.md](FSD_VISUAL_GUIDE.md)**
- Visual diagrams and flowcharts
- Layer architecture visualization
- Data flow examples
- Project structure tree
- Backend-to-frontend mapping diagram
- **Best for**: Visual learners who prefer diagrams

---

### 📋 Quick Reference

**[FSD_QUICK_REFERENCE.md](FSD_QUICK_REFERENCE.md)**
- Complete one-page reference
- All 6 layers explained
- Import rules and restrictions
- Public API patterns
- Common mistakes and solutions
- **Best for**: Quick lookups and reference

---

### ⚡ Quick Start Guide

**[REACT_QUICK_START.md](REACT_QUICK_START.md)**
- 5-minute FSD setup
- Step-by-step implementation
- TypeScript configuration
- Working code examples
- Development tools setup
- **Best for**: Getting started immediately

---

### 🏗️ Architecture Deep Dive

**[FRONTEND_ARCHITECTURE_GUIDE.md](FRONTEND_ARCHITECTURE_GUIDE.md)**
- Complete FSD architecture
- Detailed layer responsibilities
- Advanced patterns and examples
- Code organization strategies
- State management approaches
- **Best for**: Understanding the architecture deeply

---

### 🔌 Backend Integration

**[FRONTEND_INTEGRATION_GUIDE.md](FRONTEND_INTEGRATION_GUIDE.md)**
- API integration details
- Authentication flow
- Video upload implementation
- Feed display examples
- Backend service connection
- **Best for**: Connecting to backend APIs

---

### 📝 Migration Summary

**[FRONTEND_FSD_MIGRATION_SUMMARY.md](FRONTEND_FSD_MIGRATION_SUMMARY.md)**
- Complete migration guide
- Documentation updates summary
- Implementation checklist
- Development guidelines
- Benefits and advantages
- **Best for**: Understanding what changed

---

## 🎯 Learning Path

### For Complete Beginners

1. **Start**: [FSD_VISUAL_GUIDE.md](FSD_VISUAL_GUIDE.md) - See the big picture
2. **Reference**: [FSD_QUICK_REFERENCE.md](FSD_QUICK_REFERENCE.md) - Learn core concepts
3. **Build**: [REACT_QUICK_START.md](REACT_QUICK_START.md) - Create your first FSD app
4. **Connect**: [FRONTEND_INTEGRATION_GUIDE.md](FRONTEND_INTEGRATION_GUIDE.md) - Integrate with backend

### For Experienced Developers

1. **Quick Overview**: [FSD_QUICK_REFERENCE.md](FSD_QUICK_REFERENCE.md)
2. **Setup Project**: [REACT_QUICK_START.md](REACT_QUICK_START.md)
3. **Architecture Details**: [FRONTEND_ARCHITECTURE_GUIDE.md](FRONTEND_ARCHITECTURE_GUIDE.md)

---

## 🏗️ Feature-Sliced Design (FSD)

### What is FSD?

Feature-Sliced Design is a modern architectural methodology for frontend applications, inspired by Domain-Driven Design (DDD). It provides a standardized way to organize code into **layers** and **slices**.

### The 6 Layers

```
🔴 app       - Application initialization, routing, providers
🟠 pages     - Full-page route components
🟡 widgets   - Complex composite UI blocks (header, sidebar, feed)
🟢 features  - User interactions (login, like, upload, comment)
🔵 entities  - Business entities (user, reel, comment)
🟣 shared    - Reusable utilities and UI kit
```

### Import Rules

```
✅ Higher layers → Lower layers (allowed)
❌ Same-level imports (prohibited)
❌ Lower → Higher imports (prohibited)

Example:
✅ features → entities, shared
✅ widgets → features, entities, shared
❌ features → other features
❌ entities → features
```

---

## 🎓 Key Benefits

- **🏗️ DDD-Aligned**: Matches backend microservices architecture
- **📦 Modular**: Isolated features, easy to add/remove
- **👥 Team-Friendly**: Multiple developers work without conflicts
- **🧪 Testable**: Each layer independently tested
- **📈 Scalable**: Grows with your application
- **🎯 Clear Boundaries**: Each layer has specific responsibilities

---

## 🚀 Quick Start Commands

```bash
# 1. Create React app with TypeScript
npm create vite@latest my-app -- --template react-ts
cd my-app

# 2. Install dependencies
npm install axios react-router-dom zustand

# 3. Create FSD structure
mkdir -p src/{app,pages,widgets,features,entities,shared}

# 4. Start development
npm run dev
```

See [REACT_QUICK_START.md](REACT_QUICK_START.md) for complete setup instructions.

---

## 📦 Project Structure

```
src/
├── app/                    # 🔴 Global setup
│   ├── providers/
│   ├── routes/
│   └── styles/
├── pages/                  # 🟠 Route pages
│   ├── feed/
│   └── profile/
├── widgets/                # 🟡 Composite blocks
│   ├── header/
│   └── feed-list/
├── features/               # 🟢 User actions
│   ├── auth/
│   │   ├── login/
│   │   └── register/
│   └── video-upload/
├── entities/               # 🔵 Domain models
│   ├── user/
│   ├── reel/
│   └── comment/
└── shared/                 # 🟣 Reusable code
    ├── ui/
    ├── api/
    ├── lib/
    └── hooks/
```

---

## 🔗 Related Documentation

### Backend Documentation
- [../README.md](../README.md) - Main project README
- [../docs/](../docs/) - Backend architecture documentation

### Backend Services
- [../api-gateway/](../api-gateway/) - API Gateway service
- [../auth-service/](../auth-service/) - Authentication service
- [../user-service/](../user-service/) - User management service
- [../media-service/](../media-service/) - Media upload service
- [../feed-service/](../feed-service/) - Feed generation service

---

## 💡 Need Help?

1. **Visual learner?** → Start with [FSD_VISUAL_GUIDE.md](FSD_VISUAL_GUIDE.md)
2. **Quick reference?** → Check [FSD_QUICK_REFERENCE.md](FSD_QUICK_REFERENCE.md)
3. **Want to code?** → Follow [REACT_QUICK_START.md](REACT_QUICK_START.md)
4. **Deep dive?** → Read [FRONTEND_ARCHITECTURE_GUIDE.md](FRONTEND_ARCHITECTURE_GUIDE.md)

---

## 📞 External Resources

- [Feature-Sliced Design Official](https://feature-sliced.design/) - Official FSD documentation
- [FSD Examples](https://github.com/feature-sliced/examples) - Real-world FSD examples
- [React Documentation](https://react.dev/) - Official React docs
- [TypeScript Handbook](https://www.typescriptlang.org/docs/) - TypeScript guide

---

**🚀 Ready to build your frontend with Feature-Sliced Design!**

