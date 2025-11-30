#!/usr/bin/env bash
# Install JDK 25 using SDKMAN

set -euo pipefail

echo "Installing SDKMAN if not present..."
if [ ! -d "$HOME/.sdkman" ]; then
    curl -s "https://get.sdkman.io" | bash
    source "$HOME/.sdkman/bin/sdkman-init.sh"
else
    source "$HOME/.sdkman/bin/sdkman-init.sh"
fi

echo "Installing Java 25..."
sdk install java 25-open

echo "Setting Java 25 as default..."
sdk default java 25-open

echo "Verifying installation..."
java -version

echo ""
echo "✓ JDK 25 installed successfully!"
echo ""
echo "To use JDK 25 in current terminal:"
echo "  source ~/.sdkman/bin/sdkman-init.sh"
echo "  sdk use java 25-open"
echo ""
echo "Or add to ~/.bashrc:"
echo "  export SDKMAN_DIR=\"\$HOME/.sdkman\""
echo "  [[ -s \"\$SDKMAN_DIR/bin/sdkman-init.sh\" ]] && source \"\$SDKMAN_DIR/bin/sdkman-init.sh\""

