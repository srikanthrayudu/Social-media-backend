#!/bin/bash

# Podman Installation and Configuration Script
# Detects distribution and installs the latest Podman and Podman Compose

set -e

echo "======================================"
echo "Podman Installation Script"
echo "======================================"
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if running with sudo/root
check_sudo() {
    if [[ $EUID -ne 0 ]]; then
        print_error "This script must be run with sudo privileges"
        echo "Please run: sudo bash $0"
        exit 1
    fi
}

# Detect Linux distribution
detect_distro() {
    if [ -f /etc/os-release ]; then
        . /etc/os-release
        DISTRO=$ID
        VERSION=$VERSION_ID
        print_info "Detected distribution: $NAME $VERSION"
    else
        print_error "Cannot detect Linux distribution"
        exit 1
    fi
}

# Remove existing Podman installation
remove_podman() {
    print_info "Removing existing Podman installation..."

    case $DISTRO in
        ubuntu|debian)
            # Remove podman packages
            apt-get remove -y podman podman-compose buildah skopeo 2>/dev/null || true
            apt-get autoremove -y 2>/dev/null || true
            ;;
        fedora|rhel|centos|rocky|almalinux)
            # Remove podman packages
            dnf remove -y podman podman-compose buildah skopeo 2>/dev/null || true
            dnf autoremove -y 2>/dev/null || true
            ;;
        *)
            print_warning "Unknown distribution, attempting generic removal"
            ;;
    esac

    # Remove pip-installed podman-compose
    pip uninstall -y podman-compose 2>/dev/null || true
    pip3 uninstall -y podman-compose 2>/dev/null || true

    # Clean up configuration directories
    print_info "Cleaning up Podman configuration..."
    rm -rf /etc/containers/* 2>/dev/null || true
    rm -rf ~/.local/share/containers 2>/dev/null || true
    rm -rf ~/.config/containers 2>/dev/null || true
    rm -rf /var/lib/containers 2>/dev/null || true

    print_info "Podman removal completed"
}

# Install Podman on Ubuntu/Debian
install_podman_ubuntu() {
    print_info "Installing Podman on Ubuntu/Debian..."

    # Update package list
    apt-get update

    # Install prerequisites
    apt-get install -y \
        ca-certificates \
        curl \
        gnupg \
        lsb-release \
        software-properties-common \
        uidmap \
        slirp4netns

    # For Ubuntu 24.04, use the official Ubuntu repository
    if [[ "$VERSION_ID" == "24.04" ]]; then
        print_info "Installing Podman from Ubuntu official repository..."
        apt-get install -y podman podman-docker buildah skopeo crun fuse-overlayfs
    # For Ubuntu 22.04 and earlier, try Kubic repository
    elif [[ "$VERSION_ID" =~ ^(20.04|22.04)$ ]]; then
        print_info "Adding Kubic repository for Podman..."

        # Add Kubic repository GPG key
        mkdir -p /etc/apt/keyrings
        curl -fsSL "https://download.opensuse.org/repositories/devel:kubic:libcontainers:stable/xUbuntu_${VERSION_ID}/Release.key" \
            | gpg --dearmor -o /etc/apt/keyrings/devel_kubic_libcontainers_stable.gpg

        # Add repository
        echo \
            "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/devel_kubic_libcontainers_stable.gpg] \
            https://download.opensuse.org/repositories/devel:kubic:libcontainers:stable/xUbuntu_${VERSION_ID}/ /" \
            > /etc/apt/sources.list.d/devel:kubic:libcontainers:stable.list

        apt-get update
        apt-get install -y podman buildah skopeo
    else
        # Fallback to default repository
        print_info "Installing Podman from default repository..."
        apt-get install -y podman buildah skopeo crun fuse-overlayfs || apt-get install -y podman
    fi

    print_info "Podman installed successfully"
}

# Install Podman on Fedora/RHEL/CentOS
install_podman_fedora() {
    print_info "Installing Podman on Fedora/RHEL/CentOS..."

    # Update package list
    dnf update -y

    # Install Podman and related tools
    dnf install -y podman buildah skopeo

    print_info "Podman installed successfully"
}

# Install Python and pip if not present
install_python_pip() {
    print_info "Checking Python and pip installation..."

    if ! command -v python3 &> /dev/null; then
        print_info "Installing Python3..."
        case $DISTRO in
            ubuntu|debian)
                apt-get install -y python3 python3-pip
                ;;
            fedora|rhel|centos|rocky|almalinux)
                dnf install -y python3 python3-pip
                ;;
        esac
    fi

    if ! command -v pip3 &> /dev/null; then
        print_info "Installing pip..."
        python3 -m ensurepip --upgrade || true
    fi
}

# Install Podman Compose
install_podman_compose() {
    print_info "Installing Podman Compose..."

    # Install via pip for the latest version
    pip3 install --upgrade podman-compose

    # Also try to install system package if available
    case $DISTRO in
        ubuntu|debian)
            apt-get install -y podman-compose 2>/dev/null || print_warning "System package for podman-compose not available, using pip version"
            ;;
        fedora|rhel|centos|rocky|almalinux)
            dnf install -y podman-compose 2>/dev/null || print_warning "System package for podman-compose not available, using pip version"
            ;;
    esac

    print_info "Podman Compose installed successfully"
}

# Configure Podman
configure_podman() {
    print_info "Configuring Podman..."

    # Create configuration directories
    mkdir -p /etc/containers

    # Configure storage
    cat > /etc/containers/storage.conf <<EOF
[storage]
driver = "overlay"
runroot = "/run/containers/storage"
graphroot = "/var/lib/containers/storage"

[storage.options]
additionalimagestores = []

[storage.options.overlay]
mountopt = "nodev,metacopy=on"
EOF

    # Configure registries
    cat > /etc/containers/registries.conf <<EOF
unqualified-search-registries = ["docker.io", "quay.io"]

[[registry]]
prefix = "docker.io"
location = "docker.io"

[[registry]]
prefix = "quay.io"
location = "quay.io"
EOF

    # Configure policy
    cat > /etc/containers/policy.json <<EOF
{
    "default": [
        {
            "type": "insecureAcceptAnything"
        }
    ],
    "transports": {
        "docker-daemon": {
            "": [{"type":"insecureAcceptAnything"}]
        }
    }
}
EOF

    # Enable rootless Podman support
    print_info "Enabling rootless Podman support..."

    # Configure subuid and subgid for rootless containers
    if ! grep -q "^$(logname):" /etc/subuid 2>/dev/null; then
        echo "$(logname):100000:65536" >> /etc/subuid
    fi

    if ! grep -q "^$(logname):" /etc/subgid 2>/dev/null; then
        echo "$(logname):100000:65536" >> /etc/subgid
    fi

    # Enable linger for user (allows user services to run without login)
    loginctl enable-linger $(logname) 2>/dev/null || true

    print_info "Podman configuration completed"
}

# Enable Podman socket (for Docker compatibility)
enable_podman_socket() {
    print_info "Enabling Podman socket for Docker compatibility..."

    # Enable system-wide socket
    systemctl enable --now podman.socket 2>/dev/null || print_warning "Could not enable system-wide Podman socket"

    # Create Docker compatibility symlink
    mkdir -p /var/run
    ln -sf /run/podman/podman.sock /var/run/docker.sock 2>/dev/null || true

    print_info "Podman socket enabled"
}

# Verify installation
verify_installation() {
    print_info "Verifying Podman installation..."

    echo ""
    echo "Podman version:"
    podman --version

    echo ""
    echo "Podman Compose version:"
    podman-compose --version || pip3 show podman-compose | grep Version

    echo ""
    echo "Podman info:"
    podman info | head -20

    print_info "Installation verification completed"
}

# Main installation flow
main() {
    echo ""
    check_sudo
    detect_distro

    echo ""
    remove_podman

    echo ""
    case $DISTRO in
        ubuntu|debian)
            install_podman_ubuntu
            ;;
        fedora|rhel|centos|rocky|almalinux)
            install_podman_fedora
            ;;
        *)
            print_error "Unsupported distribution: $DISTRO"
            print_info "Please install Podman manually from: https://podman.io/getting-started/installation"
            exit 1
            ;;
    esac

    echo ""
    install_python_pip

    echo ""
    install_podman_compose

    echo ""
    configure_podman

    echo ""
    enable_podman_socket

    echo ""
    verify_installation

    echo ""
    echo "======================================"
    print_info "Podman installation completed successfully!"
    echo "======================================"
    echo ""
    echo "Next steps:"
    echo "1. Log out and log back in for group changes to take effect"
    echo "2. Test Podman: podman run hello-world"
    echo "3. Test rootless: podman run --rm -it alpine sh"
    echo "4. Test Podman Compose: podman-compose --version"
    echo ""
}

# Run main function
main

