#!/bin/bash
echo "╔═══════════════════════════════════════════════════════════════════╗"
echo "║              JWT Configuration Verification Report                ║"
echo "╚═══════════════════════════════════════════════════════════════════╝"
echo ""
SERVICES=(
  "api-gateway"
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
    # Check .properties file
    if grep -q "jwt.secret" "$PROPS_FILE" 2>/dev/null; then
        echo "   ✅ application.properties: JWT configured"
        grep "jwt.secret" "$PROPS_FILE" | sed 's/^/      /'
    else
        echo "   ❌ application.properties: JWT NOT FOUND"
    fi
    # Check .yml file
    if grep -q "jwt:" "$YML_FILE" 2>/dev/null; then
        echo "   ✅ application.yml: JWT configured"
    else
        echo "   ⚠️  application.yml: JWT NOT FOUND"
    fi
    echo ""
done
echo "═══════════════════════════════════════════════════════════════════"
echo "Summary:"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
MISSING=0
for service in "${SERVICES[@]}"; do
    PROPS_FILE="$service/src/main/resources/application.properties"
    if ! grep -q "jwt.secret" "$PROPS_FILE" 2>/dev/null; then
        echo "⚠️  $service needs JWT configuration"
        MISSING=$((MISSING + 1))
    fi
done
if [ $MISSING -eq 0 ]; then
    echo "✅ All services have JWT configuration!"
else
    echo "⚠️  $MISSING service(s) missing JWT configuration"
fi
