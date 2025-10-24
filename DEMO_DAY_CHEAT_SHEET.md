# 📋 Demo Day Cheat Sheet - Quick Reference

**Print this page and keep it with you during presentation!**

---

## ⚡ Quick Start Commands

```cmd
cd C:\Users\srika\Desktop\sp\social-full\social-backend
start-docker.bat
```

Wait 30 seconds, then verify:
```cmd
test-e2e-gateway.bat
```

---

## 🔗 Demo URLs

| Service | URL |
|---------|-----|
| API Gateway | http://localhost:8080 |
| Auth Service | http://localhost:8084 |
| User Service | http://localhost:8081 |
| Media Service | http://localhost:8082 |
| Feed Service | http://localhost:8083 |
| ML Model | http://localhost:5000 |
| PostgreSQL | localhost:5432 |
| MinIO Console | http://localhost:9001 |

---

## 🎬 3-Minute Demo Flow

### 1. Register User (30 sec)
```http
POST http://localhost:8080/auth/register
{
  "username": "alice_demo",
  "email": "alice@demo.com",
  "password": "Pass123!"
}
```
✅ Response: 201 Created

### 2. Login (20 sec)
```http
POST http://localhost:8080/auth/login
{
  "username": "alice_demo",
  "password": "Pass123!"
}
```
✅ Response: JWT token

### 3. Set Preferences (30 sec)
```http
POST http://localhost:8080/user/1/categories
["TECH", "MUSIC", "COMEDY"]
```
✅ Response: Preferences updated

### 4. Upload Video (45 sec)
```http
POST http://localhost:8080/media/reels
Form: file, userId=1, title="Tech Demo", category=TECH
```
✅ Response: Video uploaded + thumbnail generated

### 5. Get Feed (45 sec)
```http
GET http://localhost:8080/feed?userId=1&count=10
```
✅ Response: ML-ranked content with scores

---

## 💬 Key Talking Points

### Architecture (30 sec)
> "We built a microservices system with 6 independent services communicating through REST APIs. Each service handles a specific domain: authentication, users, media, feed, and ML ranking."

### ML Integration (30 sec)
> "Our PyTorch model ranks content based on engagement features like views, likes, and watch time. It personalizes the feed according to user preferences."

### Video Processing (20 sec)
> "When users upload videos, our media service automatically generates thumbnails using ffmpeg and stores everything in S3-compatible MinIO storage."

### Scalability (20 sec)
> "Because services are independent, we can scale each one separately based on demand. We use Docker for containerization and can easily deploy to Kubernetes."

---

## ❓ Quick Q&A Responses

**Q: Why microservices?**
> "Better scalability, independent deployment, technology flexibility, and fault isolation."

**Q: How does ML work?**
> "PyTorch model with features like views, likes, watch time → normalized → weighted → ranked."

**Q: What if service fails?**
> "Services are isolated. Feed service has fallback scoring if ML service is down. Health checks monitor status."

**Q: Database strategy?**
> "Currently shared PostgreSQL for MVP simplicity. Production would use database-per-service pattern."

**Q: Security?**
> "JWT tokens, BCrypt password hashing, WebAuthn support, API Gateway security boundary."

---

## ✅ Pre-Demo Checklist

### 2 Hours Before
- [ ] Run `start-docker.bat`
- [ ] All 8 containers running (`docker ps`)
- [ ] Test one complete flow
- [ ] Open Postman with collection
- [ ] Charge laptop fully

### 30 Minutes Before
- [ ] Services still running
- [ ] Test one API call
- [ ] Clear browser cache
- [ ] Close unnecessary apps
- [ ] Turn off notifications
- [ ] Have backup screenshots ready
- [ ] Water bottle ready

### Right Before
- [ ] Full screen presentation
- [ ] Postman ready
- [ ] Deep breath
- [ ] Smile!

---

## 🚨 Emergency Responses

### If demo fails:
> "Let me show you screenshots from a successful run. The system works - here's the flow..."

### If service is down:
> "One service is experiencing an issue, but I can demonstrate with our backup recording..."

### If you don't know answer:
> "That's an excellent question. While I don't have the exact answer, here's my understanding..."

---

## 📊 Impressive Stats to Mention

- **6 microservices** + 2 testing services
- **8 Docker containers** orchestrated
- **~6,500+ lines of code** (Java + Python)
- **30+ REST endpoints**
- **10+ database tables**
- **5 programming languages/frameworks** (Java, Python, SQL, YAML, Shell)
- **Domain-Driven Design** architecture
- **ML-powered** recommendations
- **Production-ready** patterns

---

## 🎯 Opening Line
> "Good morning/afternoon! Today we're presenting a microservices-based social media platform with ML-powered content recommendations. What makes this unique is our use of modern architectural patterns and machine learning integration."

## 🎯 Closing Line
> "In summary, we've built a scalable, production-ready system demonstrating microservices architecture, ML integration, and clean code principles. Thank you for your time. We're happy to answer any questions!"

---

## 📞 Emergency Contacts
- Team Member 1: [Phone]
- Team Member 2: [Phone]
- Team Member 3: [Phone]

---

**🌟 You've got this! Stay calm, speak clearly, and show your enthusiasm! 🌟**

**Remember:** The teachers want to see you succeed. They're impressed by working systems and clear explanations, not perfection!

