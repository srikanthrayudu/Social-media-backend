#!/usr/bin/env bash
# Quick JDK 25 setup for Maven builds

echo "Setting up JDK 25..."

# Download JDK 25
echo "Downloading OpenJDK 25..."
curl -L https://download.java.net/java/GA/jdk25/35/GPL/openjdk-25_linux-x64_bin.tar.gz -o /tmp/jdk25.tar.gz

# Extract
echo "Extracting..."
cd /tmp
tar -xzf jdk25.tar.gz
sudo mkdir -p /opt/jdk-25
sudo cp -r jdk-25*/* /opt/jdk-25/
rm -rf /tmp/jdk-25* /tmp/jdk25.tar.gz

# Verify
/opt/jdk-25/bin/java -version

# Create toolchains.xml
mkdir -p ~/.m2
cat > ~/.m2/toolchains.xml <<'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<toolchains>
  <toolchain>
    <type>jdk</type>
    <provides>
      <version>25</version>
    </provides>
    <configuration>
      <jdkHome>/opt/jdk-25</jdkHome>
    </configuration>
  </toolchain>
  <toolchain>
    <type>jdk</type>
    <provides>
      <version>21</version>
    </provides>
    <configuration>
      <jdkHome>/usr/lib/jvm/java-21-openjdk-amd64</jdkHome>
    </configuration>
  </toolchain>
</toolchains>
EOF

echo ""
echo "✓ JDK 25 installed to /opt/jdk-25"
echo "✓ Maven toolchains.xml created"
echo ""
echo "Add to ~/.bashrc:"
echo "export JAVA_HOME=/opt/jdk-25"
echo "export PATH=\$JAVA_HOME/bin:\$PATH"

