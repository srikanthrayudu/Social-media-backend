#!/bin/bash
echo "╔═══════════════════════════════════════════════════════════════════╗"
echo "║           Webhook Configuration Verification Report              ║"
echo "╚═══════════════════════════════════════════════════════════════════╝"
echo ""
SERVICES=(
  "auth-service"
  "user-service"
  "media-service"
  "feed-service"
  "comment-service"
  "social-graph-service"
  "messaging-service"
)
for service in "${SERVICES[@]}"; do
    PROPS_FILE="$service/src/main/resources/application.properties"
    YML_FILE="$service/src/main/resources/application.yml"
    echo "📦 $service"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    # Check for webhook in .properties
    if grep -q "webhook" "$PROPS_FILE" 2>/dev/null; then
        echo "   ✅ application.properties: Webhook config found"
        grep "webhook" "$PROPS_FILE" | grep -v "^#" | sed 's/^/      /'
    else
        echo "   ❌ application.properties: No webhook config"
    fi
    echo ""
    # Check for webhook in .yml
    if grep -q "webhook" "$YML_FILE" 2>/dev/null; then
        echo "   📋 application.yml: Webhook config found"
        grep -A2 "webhook:" "$YML_FILE" | head -10 | sed 's/^/      /'
    else
        echo "   ⚠️  application.yml: No webhook config"
    fi
    echo ""
    echo ""
done
echo "═══════════════════════════════════════════════════════════════════"
echo "Summary - Services Missing Webhook Config in .properties:"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
MISSING=0
for service in "${SERVICES[@]}"; do
    PROPS_FILE="$service/src/main/resources/application.properties"
    YML_FILE="$service/src/main/resources/application.yml"
    # Check if yml has webhook but properties doesn't
    if grep -q "webhook" "$YML_FILE" 2>/dev/null; then
        if ! grep -q "webhook" "$PROPS_FILE" 2>/dev/null; then
            echo "⚠️  $service - has webhook in YML but NOT in properties"
            MISSING=$((MISSING + 1))
        fi
    fi
done
if [ $MISSING -eq 0 ]; then
    echo "✅ All services with webhook in YML also have it in properties!"
else
    echo ""
    echo "⚠️  $MISSING service(s) need webhook configuration added to .properties"
fi
