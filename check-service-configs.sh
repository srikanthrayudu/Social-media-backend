#!/bin/bash
SERVICES=(
  "auth-service"
  "user-service"
  "media-service"
  "feed-service"
  "comment-service"
  "social-graph-service"
  "messaging-service"
)
echo "╔═══════════════════════════════════════════════════════════════════╗"
echo "║         Checking Service Configuration Files                     ║"
echo "╚═══════════════════════════════════════════════════════════════════╝"
echo ""
for service in "${SERVICES[@]}"; do
    echo "📦 $service"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    PROPS_FILE="$service/src/main/resources/application.properties"
    YML_FILE="$service/src/main/resources/application.yml"
    if [ -f "$PROPS_FILE" ]; then
        PROPS_LINES=$(wc -l < "$PROPS_FILE")
        echo "   ✅ application.properties: $PROPS_LINES lines"
    else
        echo "   ❌ application.properties: NOT FOUND"
    fi
    if [ -f "$YML_FILE" ]; then
        YML_LINES=$(wc -l < "$YML_FILE")
        echo "   ✅ application.yml: $YML_LINES lines"
    else
        echo "   ❌ application.yml: NOT FOUND"
    fi
    echo ""
done
