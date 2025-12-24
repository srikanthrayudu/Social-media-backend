#!/usr/bin/env python3
"""
Quick test script to verify ML model service can start.
This script checks dependencies and configuration without actually running the server.
"""

import sys
import os

def check_python_version():
    """Check if Python version is compatible."""
    print("🔍 Checking Python version...")
    version = sys.version_info
    if version.major < 3 or (version.major == 3 and version.minor < 10):
        print(f"❌ Python {version.major}.{version.minor} detected. Need Python 3.10+")
        return False
    print(f"✅ Python {version.major}.{version.minor}.{version.micro} - OK")
    return True

def check_dependencies():
    """Check if required dependencies are installed."""
    print("\n🔍 Checking dependencies...")

    dependencies = {
        'fastapi': 'FastAPI',
        'uvicorn': 'Uvicorn',
        'torch': 'PyTorch',
        'numpy': 'NumPy',
        'pydantic': 'Pydantic'
    }

    missing = []
    for module, name in dependencies.items():
        try:
            __import__(module)
            print(f"✅ {name} - OK")
        except ImportError:
            print(f"❌ {name} - NOT FOUND")
            missing.append(name)

    if missing:
        print(f"\n⚠️  Missing dependencies: {', '.join(missing)}")
        print("   Run: pip install -r requirements.txt")
        return False

    return True

def check_file_structure():
    """Check if required files exist."""
    print("\n🔍 Checking file structure...")

    required_files = [
        'main.py',
        'requirements.txt',
        'application',
        'domain',
        'infrastructure',
        'presentation'
    ]

    missing = []
    for item in required_files:
        if os.path.exists(item):
            item_type = "directory" if os.path.isdir(item) else "file"
            print(f"✅ {item} ({item_type}) - OK")
        else:
            print(f"❌ {item} - NOT FOUND")
            missing.append(item)

    if missing:
        print(f"\n⚠️  Missing: {', '.join(missing)}")
        return False

    return True

def test_imports():
    """Test if main application imports work."""
    print("\n🔍 Testing application imports...")

    try:
        sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

        # Test infrastructure imports
        from infrastructure.repositories import TorchModelRepository
        print("✅ TorchModelRepository - OK")

        # Test application imports
        from application.services import ModelTrainingService
        from application.use_cases import RankReelsUseCase
        print("✅ Application services - OK")

        # Test presentation imports
        from presentation.dtos import RankRequestDTO, RankResponseDTO, HealthResponseDTO
        from presentation.mappers import ReelMapper, RankingParametersMapper
        print("✅ Presentation layer - OK")

        return True

    except ImportError as e:
        print(f"❌ Import error: {e}")
        return False
    except Exception as e:
        print(f"❌ Error: {e}")
        return False

def check_port_available():
    """Check if default port is available."""
    print("\n🔍 Checking port availability...")

    import socket
    port = int(os.getenv('PORT', '5000'))

    try:
        sock = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        result = sock.connect_ex(('localhost', port))
        sock.close()

        if result == 0:
            print(f"⚠️  Port {port} is already in use")
            print(f"   You can use a different port: export PORT=5001")
            return False
        else:
            print(f"✅ Port {port} is available")
            return True
    except Exception as e:
        print(f"⚠️  Could not check port: {e}")
        return True  # Don't fail if we can't check

def main():
    """Run all checks."""
    print("=" * 60)
    print("  ML Model Service - Pre-flight Check")
    print("=" * 60)

    checks = [
        ("Python Version", check_python_version),
        ("File Structure", check_file_structure),
        ("Dependencies", check_dependencies),
        ("Application Imports", test_imports),
        ("Port Availability", check_port_available),
    ]

    results = []
    for name, check_func in checks:
        try:
            result = check_func()
            results.append((name, result))
        except Exception as e:
            print(f"\n❌ {name} check failed with error: {e}")
            results.append((name, False))

    print("\n" + "=" * 60)
    print("  Summary")
    print("=" * 60)

    all_passed = True
    for name, result in results:
        status = "✅ PASS" if result else "❌ FAIL"
        print(f"{status} - {name}")
        if not result:
            all_passed = False

    print("=" * 60)

    if all_passed:
        print("\n🎉 All checks passed! You can start the service:")
        print("   ./start-ml-service.sh")
        print("\n   Or manually:")
        print("   python main.py")
        return 0
    else:
        print("\n⚠️  Some checks failed. Please fix the issues above.")
        print("   For missing dependencies, run:")
        print("   pip install -r requirements.txt")
        return 1

if __name__ == "__main__":
    sys.exit(main())

