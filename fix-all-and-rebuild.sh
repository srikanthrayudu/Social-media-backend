#!/bin/bash

# Fix comment-service dependencies and rebuild

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  Fixed comment-service Dependencies"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "✅ Added missing dependencies to comment-service/pom.xml:"
echo "   - spring-boot-starter-data-mongodb"
echo "   - spring-boot-starter-data-redis"
echo "   - spring-boot-starter-amqp (RabbitMQ)"
echo "   - spring-boot-starter-security"
echo "   - spring-boot-starter-webflux (WebClient)"
echo "   - JWT dependencies (jjwt-api, jjwt-impl, jjwt-jackson)"
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  Rebuilding All Services..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

mvn clean install -DskipTests

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  ✅ Build Complete!"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "All compilation errors fixed:"
echo "  ✅ messaging-service - AuthEventType.java fixed"
echo "  ✅ comment-service - AuthEventType.java fixed"
echo "  ✅ comment-service - pom.xml dependencies added"
echo ""
echo "Now you can start all services:"
echo "  ./run-local-complete.sh"
echo ""

