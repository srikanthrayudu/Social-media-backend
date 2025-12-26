#!/bin/bash
echo "╔═══════════════════════════════════════════════════════════════════╗"
echo "║         Webhook Implementation Check - Java Code Analysis        ║"
echo "╚═══════════════════════════════════════════════════════════════════╝"
echo ""
SERVICES_WITH_WEBHOOKS=(
  "user-service"
  "media-service"
  "feed-service"
  "social-graph-service"
  "messaging-service"
  "comment-service"
)
echo "Checking services that SHOULD have webhook endpoints..."
echo ""
for service in "${SERVICES_WITH_WEBHOOKS[@]}"; do
    echo "📦 $service"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    JAVA_DIR="$service/src/main/java"
    # Check for webhook controller
    if find "$JAVA_DIR" -name "*WebhookController.java" 2>/dev/null | grep -q .; then
        echo "   ✅ Webhook Controller found:"
        find "$JAVA_DIR" -name "*WebhookController.java" | sed 's|.*/||' | sed 's/^/      /'
    else
        echo "   ❌ NO Webhook Controller found"
    fi
    # Check for internal/auth-events endpoint
    if grep -r "internal/auth-events" "$JAVA_DIR" 2>/dev/null | grep -q .; then
        echo "   ✅ Auth events endpoint referenced in code"
    else
        echo "   ⚠️  NO auth-events endpoint found in code"
    fi
    # Check for webhook-related classes
    WEBHOOK_FILES=$(find "$JAVA_DIR" -type f -name "*.java" -exec grep -l "webhook\|Webhook" {} \; 2>/dev/null | wc -l)
    if [ "$WEBHOOK_FILES" -gt 0 ]; then
        echo "   📄 $WEBHOOK_FILES file(s) mention webhooks"
    else
        echo "   ⚠️  NO files mention webhooks"
    fi
    echo ""
done
echo "═══════════════════════════════════════════════════════════════════"
echo "Summary:"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
MISSING=0
for service in "${SERVICES_WITH_WEBHOOKS[@]}"; do
    JAVA_DIR="$service/src/main/java"
    if ! find "$JAVA_DIR" -name "*WebhookController.java" 2>/dev/null | grep -q .; then
        echo "⚠️  $service - Missing webhook controller"
        MISSING=$((MISSING + 1))
    fi
done
if [ $MISSING -eq 0 ]; then
    echo "✅ All services have webhook controllers!"
else
    echo ""
    echo "⚠️  $MISSING service(s) need webhook controller implementation"
fi
