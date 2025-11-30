#!/usr/bin/env bash
# Download and install JDK 25 manually

set -euo pipefail

JDK_VERSION="25"
JDK_BUILD="35"
JDK_URL="https://download.java.net/java/GA/jdk${JDK_VERSION}/${JDK_BUILD}/GPL/openjdk-${JDK_VERSION}_linux-x64_bin.tar.gz"
INSTALL_DIR="/opt/jdk-25"
TEMP_FILE="/tmp/openjdk-25.tar.gz"

echo "Downloading OpenJDK 25..."
wget -q --show-progress "$JDK_URL" -O "$TEMP_FILE"

echo "Extracting to $INSTALL_DIR..."
sudo mkdir -p "$INSTALL_DIR"
sudo tar -xzf "$TEMP_FILE" -C /tmp/
sudo mv /tmp/jdk-${JDK_VERSION}*/* "$INSTALL_DIR/"
sudo rm -rf /tmp/jdk-${JDK_VERSION}*

echo "Verifying installation..."
"$INSTALL_DIR/bin/java" -version

echo ""
echo "✓ JDK 25 installed to: $INSTALL_DIR"
echo ""
echo "To use JDK 25, set JAVA_HOME:"
echo "  export JAVA_HOME=$INSTALL_DIR"
echo "  export PATH=\$JAVA_HOME/bin:\$PATH"
echo ""
echo "Add to ~/.bashrc for persistence:"
echo "  echo 'export JAVA_HOME=$INSTALL_DIR' >> ~/.bashrc"
echo "  echo 'export PATH=\$JAVA_HOME/bin:\$PATH' >> ~/.bashrc"

# Create Maven toolchains.xml
TOOLCHAINS_FILE="$HOME/.m2/toolchains.xml"
mkdir -p "$HOME/.m2"

cat > "$TOOLCHAINS_FILE" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<toolchains>
  <toolchain>
    <type>jdk</type>
    <provides>
      <version>25</version>
      <vendor>openjdk</vendor>
    </provides>
    <configuration>
      <jdkHome>$INSTALL_DIR</jdkHome>
    </configuration>
  </toolchain>
</toolchains>
EOF

echo ""
echo "✓ Created Maven toolchains.xml at: $TOOLCHAINS_FILE"
echo ""
echo "Now Maven will use JDK 25 automatically!"

