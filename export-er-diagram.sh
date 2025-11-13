#!/bin/bash
# ER Diagram Export Script
# Exports ER diagrams to multiple formats (PNG, SVG, PDF)
# Date: November 13, 2025

set -e  # Exit on error

echo "=========================================="
echo "ER Diagram Export Script"
echo "=========================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Create exports directory
echo "📁 Creating exports directory..."
mkdir -p exports
echo "✅ Directory created/verified"
echo ""

# Check if mmdc is installed
if ! command -v mmdc &> /dev/null; then
    echo -e "${RED}❌ Error: mermaid-cli (mmdc) is not installed${NC}"
    echo ""
    echo "To install, run:"
    echo "  npm install -g @mermaid-js/mermaid-cli"
    echo ""
    echo "Alternative: Use Docker (no installation needed):"
    echo "  docker run --rm -v \$(pwd):/data minlag/mermaid-cli -i /data/ER_DIAGRAM_VISUAL.mmd -o /data/exports/er-diagram.png"
    echo ""
    exit 1
fi

echo "✅ mermaid-cli is installed"
echo "Version: $(mmdc --version)"
echo ""

# Export Full Diagram - PNG (Multiple Resolutions)
echo "=========================================="
echo "📊 Exporting Full ER Diagram (PNG)..."
echo "=========================================="

echo "→ Standard resolution (2560x1440)..."
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram.png -w 2560 -H 1440 -b white
echo "  ✅ exports/er-diagram.png"

echo "→ High resolution 4K (3840x2160)..."
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram-4k.png -w 3840 -H 2160 -b white
echo "  ✅ exports/er-diagram-4k.png"

echo "→ Transparent background (2560x1440)..."
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram-transparent.png -w 2560 -H 1440 -b transparent
echo "  ✅ exports/er-diagram-transparent.png"

echo "→ Print quality (1920x1080)..."
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram-print.png -w 1920 -H 1080 -b white
echo "  ✅ exports/er-diagram-print.png"
echo ""

# Export Full Diagram - SVG
echo "=========================================="
echo "📊 Exporting Full ER Diagram (SVG)..."
echo "=========================================="

echo "→ SVG with white background..."
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram.svg -b white
echo "  ✅ exports/er-diagram.svg"

echo "→ SVG with transparent background..."
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram-transparent.svg -b transparent
echo "  ✅ exports/er-diagram-transparent.svg"
echo ""

# Export Full Diagram - PDF
echo "=========================================="
echo "📊 Exporting Full ER Diagram (PDF)..."
echo "=========================================="

echo "→ PDF (A4 landscape)..."
mmdc -i ER_DIAGRAM_VISUAL.mmd -o exports/er-diagram.pdf -w 1200 -H 1600
echo "  ✅ exports/er-diagram.pdf"
echo ""

# Export Simplified Diagram
if [ -f "ER_DIAGRAM_SIMPLIFIED.mmd" ]; then
    echo "=========================================="
    echo "📊 Exporting Simplified ER Diagram..."
    echo "=========================================="

    echo "→ PNG (1920x1080)..."
    mmdc -i ER_DIAGRAM_SIMPLIFIED.mmd -o exports/er-diagram-simplified.png -w 1920 -H 1080 -b white
    echo "  ✅ exports/er-diagram-simplified.png"

    echo "→ SVG..."
    mmdc -i ER_DIAGRAM_SIMPLIFIED.mmd -o exports/er-diagram-simplified.svg -b white
    echo "  ✅ exports/er-diagram-simplified.svg"
    echo ""
fi

# Summary
echo "=========================================="
echo "✅ Export Complete!"
echo "=========================================="
echo ""
echo "📁 All files saved in: ./exports/"
echo ""
echo "Files created:"
ls -lh exports/ | grep -E '\.(png|svg|pdf)$' | awk '{print "  " $9 " (" $5 ")"}'
echo ""
echo "Total size:"
du -sh exports/ | awk '{print "  " $1}'
echo ""

# Open exports folder
echo "=========================================="
echo "📂 Opening exports folder..."
echo "=========================================="
if command -v xdg-open &> /dev/null; then
    xdg-open exports/ 2>/dev/null || true
elif command -v open &> /dev/null; then
    open exports/ 2>/dev/null || true
else
    echo "Manual navigation required: cd exports/"
fi

echo ""
echo -e "${GREEN}✨ All exports successful!${NC}"
echo ""
echo "Next steps:"
echo "  1. Review files in exports/ directory"
echo "  2. Use er-diagram.png for documentation"
echo "  3. Use er-diagram.svg for presentations (scalable)"
echo "  4. Use er-diagram.pdf for printing"
echo ""

