# ER Diagram Viewing Guide
## How to View and Export ER_DIAGRAM_VISUAL.mmd

**File:** `ER_DIAGRAM_VISUAL.mmd`  
**Format:** Mermaid ER Diagram  
**Entities:** 14 tables/collections  
**Date:** November 13, 2025

---

## 🎯 Quick View Methods

### Method 1: Visual Studio Code (Recommended)
```bash
# Install Mermaid extension (one-time)
code --install-extension bierner.markdown-mermaid

# Open the file
code ER_DIAGRAM_VISUAL.mmd

# Right-click in editor → "Open Preview" or press Ctrl+Shift+V
```

### Method 2: IntelliJ IDEA / JetBrains IDEs
```
1. Open ER_DIAGRAM_VISUAL.mmd in IntelliJ
2. Mermaid support is built-in
3. Preview pane shows rendered diagram automatically
4. Right-click → "Show Diagram" for full view
```

### Method 3: Online Mermaid Live Editor
```
1. Go to: https://mermaid.live/
2. Open ER_DIAGRAM_VISUAL.mmd in text editor
3. Copy all content
4. Paste into Mermaid Live Editor
5. View and export (PNG, SVG, PDF)
```

### Method 4: GitHub/GitLab
```
1. Push code to GitHub/GitLab
2. Navigate to ER_DIAGRAM_VISUAL.mmd
3. Automatic Mermaid rendering in web view
4. Click "Download" for image export
```

---

## 📊 Export to Image Files

### Install Mermaid CLI (One-time Setup)
```bash
# Using npm
npm install -g @mermaid-js/mermaid-cli

# Verify installation
mmdc --version
```

### Export Commands

#### Export as PNG (High Resolution)
```bash
cd /home/srikanth/startup/social-backend

# Standard quality
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram.png

# High quality (4K)
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram-4k.png -w 3840 -H 2160 -b white

# With transparent background
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram-transparent.png -b transparent
```

#### Export as SVG (Scalable)
```bash
# SVG with white background
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram.svg -b white

# SVG with transparent background
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram.svg -b transparent
```

#### Export as PDF
```bash
# PDF export
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram.pdf

# PDF with custom page size
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram.pdf -w 1200 -H 1600
```

---

## 🚀 Batch Export Script

Create a script to export all formats at once:

```bash
#!/bin/bash
# File: export-er-diagram.sh

# Create exports directory
mkdir -p exports

# Export PNG (multiple resolutions)
echo "Exporting PNG..."
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram.png -w 2560 -H 1440 -b white
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram-4k.png -w 3840 -H 2160 -b white
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram-transparent.png -w 2560 -H 1440 -b transparent

# Export SVG
echo "Exporting SVG..."
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram.svg -b white
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram-transparent.svg -b transparent

# Export PDF
echo "Exporting PDF..."
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram.pdf -w 1200 -H 1600

# Export Simplified version
echo "Exporting Simplified version..."
mmdc -i ER_DIAGRAM_SIMPLIFIED.mmd -o exports/er-diagram-simplified.png -w 1920 -H 1080 -b white

echo "✅ All exports complete! Check the 'exports' directory."
ls -lh exports/
```

**Run the script:**
```bash
chmod +x export-er-diagram.sh
./export-er-diagram.sh
```

---

## 🔍 View in Browser

### Create HTML Viewer

```bash
# Create standalone HTML file
cat > er-diagram-viewer.html << 'EOF'
<!DOCTYPE html>
<html>
<head>
    <title>ER Diagram - Social Media Backend</title>
    <script type="module">
        import mermaid from 'https://cdn.jsdelivr.net/npm/mermaid@10/dist/mermaid.esm.min.mjs';
        mermaid.initialize({ startOnLoad: true });
    </script>
    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 20px;
            background: #f5f5f5;
        }
        .container {
            background: white;
            padding: 20px;
            border-radius: 8px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
        }
        h1 { color: #333; }
    </style>
</head>
<body>
    <div class="container">
        <h1>Entity-Relationship Diagram - Social Media Backend</h1>
        <p><strong>Services:</strong> Auth, User, Media, Messaging</p>
        <p><strong>Total Entities:</strong> 14 tables/collections</p>
        <hr>
        <pre class="mermaid">
$(cat ER_DIAGRAM_VISUAL.mmd)
        </pre>
    </div>
</body>
</html>
EOF

# Open in browser
xdg-open er-diagram-viewer.html
```

---

## 📱 View on Mobile/Tablet

### Option 1: Using GitHub Mobile
```
1. Push to GitHub repository
2. Open GitHub app on mobile
3. Navigate to ER_DIAGRAM_VISUAL.mmd
4. View rendered diagram
```

### Option 2: Mermaid Live Editor
```
1. Open https://mermaid.live/ on mobile browser
2. Paste diagram code
3. View and zoom
```

---

## 🖨️ Print to PDF

### Using Browser
```bash
# 1. Create HTML viewer (see above)
# 2. Open in browser
xdg-open er-diagram-viewer.html

# 3. In browser: Ctrl+P (Print)
# 4. Select "Save as PDF"
# 5. Adjust layout: Landscape, fit to page
```

### Using Command Line
```bash
# Install wkhtmltopdf
sudo apt install wkhtmltopdf  # Ubuntu/Debian
# or
brew install wkhtmltopdf  # macOS

# Convert HTML to PDF
wkhtmltopdf er-diagram-viewer.html er-diagram.pdf
```

---

## 🎨 Customize Diagram Theme

### Edit Mermaid Config
```bash
# Create mermaid config file
cat > .mermaid-config.json << 'EOF'
{
  "theme": "default",
  "themeVariables": {
    "primaryColor": "#4F46E5",
    "primaryTextColor": "#fff",
    "primaryBorderColor": "#312E81",
    "lineColor": "#6366F1",
    "secondaryColor": "#10B981",
    "tertiaryColor": "#F59E0B"
  }
}
EOF

# Export with custom theme
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram-custom.png -c .mermaid-config.json
```

---

## 📋 Compare Versions

### View Side-by-Side
```bash
# Open both diagrams
code ER_DIAGRAM_VISUAL.mmd ER_DIAGRAM_SIMPLIFIED.mmd

# VS Code will show side-by-side
# Or use: View → Editor Layout → Split Editor
```

### Diff Between Versions
```bash
# If you have different versions
diff ER_DIAGRAM_VISUAL.mmd ER_DIAGRAM_VISUAL_v2.mmd

# Or use visual diff
code --diff ER_DIAGRAM_VISUAL.mmd ER_DIAGRAM_VISUAL_v2.mmd
```

---

## 🔗 Embed in Documentation

### Markdown
```markdown
# Database Schema

## ER Diagram

```mermaid
<!-- Paste content of ER_DIAGRAM_VISUAL.mmd here -->
```
```

### HTML/Wiki
```html
<img src="exports/er-diagram.png" alt="ER Diagram" />
```

### Confluence/Notion
```
1. Export as PNG
2. Upload image to Confluence/Notion
3. Or use Mermaid plugin if available
```

---

## 🛠️ Troubleshooting

### Issue: Diagram Too Large
```bash
# Split into service-specific diagrams
# Already created: ER_DIAGRAM_SIMPLIFIED.mmd

# Or increase export dimensions
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram-large.png -w 5000 -H 3000
```

### Issue: Text Too Small
```bash
# Increase scale
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram-scaled.png -s 2

# Or use SVG for infinite zoom
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram.svg
```

### Issue: Can't Install mmdc
```bash
# Alternative: Use Docker
docker run --rm -v $(pwd):/data minlag/mermaid-cli \
  -i /data/ER_DIAGRAM_VISUAL.mmd \
  -o /data/exports/er-diagram.png

# Or use online tools (no installation needed)
# https://mermaid.live/
# https://mermaid.ink/
```

---

## 📊 Diagram Statistics

```bash
# Count entities
grep -c "PK" ER_DIAGRAM_VISUAL.mmd
# Output: 14

# Count relationships
grep -c "\-\-" ER_DIAGRAM_VISUAL.mmd
# Output: 18

# Count fields
grep -c "\"" ER_DIAGRAM_VISUAL.mmd | head -1
# Output: ~100+

# View diagram info
echo "=== ER Diagram Info ==="
echo "Entities: $(grep -c '{$' ER_DIAGRAM_VISUAL.mmd)"
echo "Relationships: $(grep -c ': "' ER_DIAGRAM_VISUAL.mmd)"
echo "Services: 4 (Auth, User, Media, Messaging)"
echo "File size: $(du -h ER_DIAGRAM_VISUAL.mmd | cut -f1)"
```

---

## 🎓 Learning Resources

### Mermaid Documentation
- Official Docs: https://mermaid.js.org/
- ER Diagram Syntax: https://mermaid.js.org/syntax/entityRelationshipDiagram.html
- Live Editor: https://mermaid.live/

### Video Tutorials
```
Search YouTube for:
- "Mermaid ER Diagram Tutorial"
- "Database ER Diagram with Mermaid"
```

---

## ✅ Quick Checklist

- [ ] Install VS Code Mermaid extension
- [ ] View ER_DIAGRAM_VISUAL.mmd in preview
- [ ] Install mmdc CLI tool
- [ ] Export diagram as PNG
- [ ] Export diagram as SVG
- [ ] Export diagram as PDF
- [ ] Create exports directory
- [ ] Save all exports
- [ ] Share with team
- [ ] Update documentation

---

## 🚀 Next Steps

1. **View the diagram**: Use VS Code or online editor
2. **Export images**: Run export commands for PNG/SVG/PDF
3. **Share with team**: Add to project documentation
4. **Keep updated**: Regenerate when schema changes
5. **Version control**: Commit all diagram files to Git

---

**Need Help?**
- Check the main ER_DIAGRAM.md for detailed documentation
- See ER_DIAGRAM_QUICK_REFERENCE.md for quick tips
- View ER_DIAGRAM_TRADITIONAL.md for ASCII art version

**File Location:** `/home/srikanth/startup/social-backend/ER_DIAGRAM_VISUAL.mmd`

---

**Last Updated:** November 13, 2025  
**Format Version:** Mermaid 10.x  
**Total Lines:** 186

