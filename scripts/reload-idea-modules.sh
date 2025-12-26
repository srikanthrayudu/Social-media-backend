#!/bin/bash

echo "🔄 Reloading IntelliJ IDEA Modules..."
echo ""

# Touch the modules.xml to trigger IntelliJ reload
touch .idea/modules.xml

# Touch the root pom.xml to trigger Maven reimport
touch pom.xml

# Touch all module pom.xml files
for module in user-service feed-service messaging-service content-generator-testing content-viewer-testing media-service auth-service api-gateway comment-service social-graph-service; do
    if [ -f "$module/pom.xml" ]; then
        echo "📝 Updating $module/pom.xml timestamp..."
        touch "$module/pom.xml"
    fi
done

echo ""
echo "✅ Done! Now do ONE of the following in IntelliJ IDEA:"
echo ""
echo "Option 1 (Recommended):"
echo "  1. Open Maven tool window (View → Tool Windows → Maven)"
echo "  2. Click the 'Reload All Maven Projects' button (🔄 icon)"
echo ""
echo "Option 2:"
echo "  1. Right-click on the root pom.xml in Project view"
echo "  2. Select 'Maven → Reload Project'"
echo ""
echo "Option 3 (If above don't work):"
echo "  1. File → Invalidate Caches..."
echo "  2. Check 'Invalidate and Restart'"
echo ""
echo "After reload, all services should appear as separate modules!"

