# ER Diagram Quick Reference
## Social Media Backend Platform

**Quick Access Guide for DBMS ER Diagrams**

---

## 📁 Available ER Diagram Files

### 1. **ER_DIAGRAM.md** (Comprehensive)
- **Type:** Mermaid diagrams with detailed documentation
- **Content:**
  - Complete system ER diagram
  - Individual service diagrams
  - Cardinality notation guide
  - Cross-service relationships
  - Index strategies
  - Data flow diagrams
- **Best For:** Detailed study, documentation, presentations
- **Size:** ~25 KB, 800+ lines

### 2. **ER_DIAGRAM_VISUAL.mmd** (Visual)
- **Type:** Pure Mermaid ER diagram file
- **Content:**
  - Single comprehensive diagram
  - All 14 entities
  - All relationships
  - Field descriptions
- **Best For:** Rendering in Mermaid viewers, embedding in docs
- **Size:** ~5 KB, 200+ lines

### 3. **ER_DIAGRAM_TRADITIONAL.md** (ASCII Art)
- **Type:** Traditional Crow's Foot notation with ASCII art
- **Content:**
  - ASCII art diagrams
  - Entity boxes
  - Relationship lines
  - Detailed tables
  - Normalization analysis
- **Best For:** Text-only viewers, printing, reports
- **Size:** ~15 KB, 500+ lines

---

## 🎯 Quick Entity Overview

### Total Database Stats
- **Services:** 4 (Auth, User, Media, Messaging)
- **Databases:** 4 (3 PostgreSQL, 1 MongoDB)
- **Tables/Collections:** 14
- **Total Fields:** 117
- **Foreign Keys:** 10
- **Unique Constraints:** 8

---

## 📊 Entity Count by Service

| Service | Database | Type | Tables | Fields |
|---------|----------|------|--------|--------|
| **Auth Service** | authdb | PostgreSQL | 5 | 45 |
| **User Service** | userdb | PostgreSQL | 3 | 22 |
| **Media Service** | mediadb | PostgreSQL | 4 | 26 |
| **Messaging Service** | messaging | MongoDB | 2 | 24 |

---

## 🔗 Key Relationships

### Auth Service (5 tables)
```
auth_user (1) ──> (N) userapp
auth_user (1) ──> (N) passkey
auth_user (1) ──> (N) email_verification
userapp (1) ──> (N) password_reset_token
```

### User Service (3 tables)
```
users (1) ──> (1) user_preferences
users (1) ──> (N) user_priority
```

### Media Service (4 tables)
```
reels (1) ──> (N) reel_hashtags
reels (1) ──> (N) reel_tags
reels (1) ──> (N) reel_category_boxes
```

### Messaging Service (2 collections)
```
conversations (1) ──> (N) messages
```

### Cross-Service (Logical)
```
userapp.username ···> users.username
reels.creator_id ···> users.id
conversations.participants[] ···> users.id
messages.sender.id ···> users.id
```

---

## 🗝️ Primary Keys Summary

| Service | Table | PK Type | PK Name |
|---------|-------|---------|---------|
| Auth | auth_user | BIGINT | id |
| Auth | userapp | BIGINT | id |
| Auth | passkey | BIGINT | id |
| Auth | email_verification | BIGINT | id |
| Auth | password_reset_token | BIGINT | id |
| User | users | BIGINT | id |
| User | user_preferences | BIGINT | id |
| User | user_priority | BIGINT | id |
| Media | reels | BIGINT | id |
| Media | reel_hashtags | Composite | (reel_id, hashtag) |
| Media | reel_tags | Composite | (reel_id, tag) |
| Media | reel_category_boxes | Composite | (reel_id, category) |
| Messaging | conversations | ObjectId | _id |
| Messaging | messages | ObjectId | _id |

---

## 🔐 Foreign Keys Summary

### Auth Service
1. `userapp.auth_user_id` → `auth_user.id`
2. `passkey.auth_user_id` → `auth_user.id`
3. `email_verification.auth_user_id` → `auth_user.id`
4. `password_reset_token.user_id` → `userapp.id`

### User Service
5. `user_preferences.user_id` → `users.id` (UNIQUE)
6. `user_priority.user_id` → `users.id`

### Media Service
7. `reel_hashtags.reel_id` → `reels.id`
8. `reel_tags.reel_id` → `reels.id`
9. `reel_category_boxes.reel_id` → `reels.id`

### Messaging Service
10. `messages.conversationId` → `conversations._id` (Indexed)

---

## 🎨 Viewing Options

### 1. GitHub/GitLab (Web View)
```bash
# All files render automatically with Mermaid support
# Navigate to repository and open any ER_DIAGRAM*.md file
```

### 2. VS Code with Mermaid Extension
```bash
# Install extension
code --install-extension bierner.markdown-mermaid

# Open file
code ER_DIAGRAM_VISUAL.mmd
```

### 3. Mermaid Live Editor
```bash
# Copy content from ER_DIAGRAM_VISUAL.mmd
# Paste at: https://mermaid.live/
```

### 4. Command Line (Mermaid CLI)
```bash
# Install mermaid-cli
npm install -g @mermaid-js/mermaid-cli

# Generate PNG
mmdc -i ER_DIAGRAM_VISUAL.mmd -o er-diagram.png

# Generate SVG
mmdc -i ER_DIAGRAM_VISUAL.mmd -o er-diagram.svg -b transparent

# Generate PDF
mmdc -i ER_DIAGRAM_VISUAL.mmd -o er-diagram.pdf
```

### 5. IntelliJ IDEA / JetBrains
```bash
# Built-in Mermaid support
# Open any .mmd or .md file with Mermaid diagrams
# Preview pane shows rendered diagram
```

---

## 📋 Common Use Cases

### For Development
→ Use **ER_DIAGRAM.md** for complete reference
→ Keep open while coding database queries

### For Documentation
→ Export **ER_DIAGRAM_VISUAL.mmd** as PNG/SVG
→ Include in technical documentation

### For Reports/Presentations
→ Use **ER_DIAGRAM_TRADITIONAL.md** ASCII art
→ Print-friendly, no image dependencies

### For Database Design Reviews
→ Show **ER_DIAGRAM.md** complete system view
→ Discuss relationships and constraints

---

## 🛠️ Export Commands

### Export as PNG (High Quality)
```bash
mmdc -i ER_DIAGRAM_VISUAL.mmd -o dbms-er-diagram.png -w 3840 -H 2160 -b white
```

### Export as SVG (Scalable)
```bash
mmdc -i ER_DIAGRAM_VISUAL.mmd -o dbms-er-diagram.svg -b transparent
```

### Export as PDF
```bash
mmdc -i ER_DIAGRAM_VISUAL.mmd -o dbms-er-diagram.pdf -f
```

### Export All at Once
```bash
# PNG
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram.png -w 3840 -b white

# SVG
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram.svg -b transparent

# PDF
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram.pdf
```

---

## 🔍 Quick Search Tips

### Find Table Information
```bash
# Search in ER_DIAGRAM.md
grep -A 10 "table_name" ER_DIAGRAM.md

# Example: Find reels table
grep -A 10 "reels {" ER_DIAGRAM.md
```

### Find Relationships
```bash
# Find all relationships for a table
grep "tablename" ER_DIAGRAM_VISUAL.mmd

# Example: Find all relationships for users
grep "users" ER_DIAGRAM_VISUAL.mmd
```

### Find Foreign Keys
```bash
# Search for FK in documentation
grep -i "foreign key" ER_DIAGRAM_TRADITIONAL.md

# Or search for specific FK
grep "auth_user_id" ER_DIAGRAM.md
```

---

## 📚 Related Documents

| Document | Purpose | Location |
|----------|---------|----------|
| Database Schema | SQL schemas | DATABASE_SCHEMA_DIAGRAM.md |
| Quick Reference | Query examples | DATABASE_QUICK_REFERENCE.md |
| DBMS Report | Complete report | DATABASE_MANAGEMENT_SYSTEM_REPORT.md |
| Credentials | DB access info | DATABASE_CREDENTIALS.md |
| Architecture | System design | ARCHITECTURE.md |

---

## 💡 Tips for Reading ER Diagrams

### Understanding Cardinality
- `||` = Exactly one (mandatory)
- `o{` = Zero or more (optional many)
- `|{` = One or more (mandatory many)

### Relationship Examples
```
A ||--|| B   = One A has exactly one B (1:1)
A ||--o{ B   = One A has zero or more B (1:N)
A }o--o{ B   = Many A to many B (M:N)
A }o..|| B   = Logical relationship (not enforced)
```

### Key Symbols
- `PK` = Primary Key
- `FK` = Foreign Key
- `UK` = Unique Key
- `IDX` = Indexed
- `FK_UK` = Foreign Key with Unique constraint

---

## 🎓 Best Practices

### When Designing New Tables
1. Check existing ER diagrams first
2. Follow naming conventions from existing tables
3. Add proper foreign keys where applicable
4. Document logical cross-service relationships
5. Update ER diagrams after schema changes

### When Modifying Schema
1. Review impact on ER diagram
2. Update relationships if changed
3. Regenerate diagram exports
4. Update related documentation
5. Commit diagram changes with code

---

## 🚀 Quick Start for New Developers

1. **Start Here:** Read this file first
2. **Visual Overview:** Open ER_DIAGRAM_VISUAL.mmd in VS Code
3. **Detailed Study:** Read ER_DIAGRAM.md section by section
4. **Reference:** Keep ER_DIAGRAM_TRADITIONAL.md open while coding

---

## 📞 Diagram Maintenance

### Updating Diagrams
When schema changes occur:
1. Update SQL migration files first
2. Update ER_DIAGRAM_VISUAL.mmd (source of truth)
3. Regenerate exports (PNG, SVG, PDF)
4. Update ER_DIAGRAM.md descriptions
5. Update ER_DIAGRAM_TRADITIONAL.md ASCII art if needed
6. Update this quick reference if entity count changes

### Version Control
- All diagram files are tracked in Git
- Commit diagrams together with schema changes
- Tag releases with diagram versions

---

## 📊 Diagram Statistics

### File Sizes
- ER_DIAGRAM.md: ~25 KB
- ER_DIAGRAM_VISUAL.mmd: ~5 KB
- ER_DIAGRAM_TRADITIONAL.md: ~15 KB
- **Total:** ~45 KB documentation

### Coverage
- ✅ All 14 entities documented
- ✅ All 10 foreign keys mapped
- ✅ All 8 unique constraints listed
- ✅ Cross-service relationships explained
- ✅ Storage integration documented

---

**Last Updated:** November 13, 2025  
**Maintained By:** Development Team  
**Version:** 1.0

---

## Quick Command Reference

```bash
# View in terminal
cat ER_DIAGRAM_TRADITIONAL.md | less

# Generate PNG
mmdc -i ER_DIAGRAM_VISUAL.mmd -o er-diagram.png

# Search for table
grep -A 15 "users {" ER_DIAGRAM.md

# Count entities
grep -c "PK" ER_DIAGRAM_VISUAL.mmd

# Find relationships
grep "\-\-" ER_DIAGRAM_VISUAL.mmd

# Print traditional diagram
lp ER_DIAGRAM_TRADITIONAL.md
```

---

**🎯 Ready to explore? Start with ER_DIAGRAM.md for the complete view!**

