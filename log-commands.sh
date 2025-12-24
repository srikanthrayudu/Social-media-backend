#!/bin/bash

# Quick reference commands for checking service logs

echo "=== Log Viewing Commands ==="
echo ""

echo "# View all logs in real-time:"
echo "tail -f logs/local/*.log"
echo ""

echo "# View specific service log:"
echo "tail -f logs/local/api-gateway.log"
echo "tail -f logs/local/auth-service.log"
echo "tail -f logs/local/user-service.log"
echo "tail -f logs/local/media-service.log"
echo "tail -f logs/local/feed-service.log"
echo "tail -f logs/local/comment-service.log"
echo "tail -f logs/local/messaging-service.log"
echo "tail -f logs/local/social-graph-service.log"
echo "tail -f logs/local/ml-model.log"
echo ""

echo "# Search for errors:"
echo "grep -i error logs/local/*.log"
echo ""

echo "# Search for exceptions:"
echo "grep -i exception logs/local/*.log"
echo ""

echo "# Check service startup:"
echo "grep -i \"started.*application\" logs/local/*.log"
echo ""

echo "# View last 50 lines of all logs:"
echo "tail -50 logs/local/*.log"
echo ""

echo "# Clear all logs (be careful!):"
echo "# rm logs/local/*.log"
echo ""

