#!/bin/bash
# Quick script to run content-generator-testing with 200 reels

set -e

cd "$(dirname "$0")/../content-generator-testing"

echo "╔═══════════════════════════════════════════════════════════╗"
echo "║   Content Generator - 200 Reels                          ║"
echo "╚═══════════════════════════════════════════════════════════╝"
echo ""
echo "Configuration:"
echo "  • Count: 200 reels"
echo "  • Duration: 60 seconds per video"
echo "  • Delay: 500ms between uploads"
echo "  • Gateway: http://localhost:8080"
echo "  • Auth: JWT (demotest user)"
echo ""
echo "Estimated time: ~2-3 minutes"
echo ""

# Run with default configuration (200 reels from application.properties)
./mvnw spring-boot:run

echo ""
echo "✓ Content generation completed!"
echo ""

