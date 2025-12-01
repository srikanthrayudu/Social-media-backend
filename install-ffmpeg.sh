#!/bin/bash

echo "📦 Installing FFmpeg for Content Generator Testing"
echo "=================================================="
echo ""

# Check if ffmpeg is already installed
if command -v ffmpeg &> /dev/null; then
    echo "✅ FFmpeg is already installed!"
    ffmpeg -version | head -3
    exit 0
fi

echo "📥 Installing FFmpeg..."
echo ""

# Update package list and install ffmpeg
sudo apt-get update -qq
sudo apt-get install -y ffmpeg

echo ""
echo "=================================================="

# Verify installation
if command -v ffmpeg &> /dev/null; then
    echo "✅ FFmpeg installed successfully!"
    echo ""
    echo "Version:"
    ffmpeg -version | head -3
    echo ""
    echo "Location: $(which ffmpeg)"
else
    echo "❌ FFmpeg installation failed!"
    echo ""
    echo "Please install manually:"
    echo "  sudo apt-get update"
    echo "  sudo apt-get install -y ffmpeg"
    exit 1
fi

echo ""
echo "🎉 Ready to generate test videos!"

