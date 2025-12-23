#!/bin/bash

# Social Graph Service - Quick Start Script

echo "╔════════════════════════════════════════════════════╗"
echo "║   Social Graph Service - DDD Implementation       ║"
echo "║   Pure In-Memory Graph Backend                    ║"
echo "╚════════════════════════════════════════════════════╝"
echo ""

# Check if Maven is available
if ! command -v mvn &> /dev/null && ! [ -f "./mvnw" ]; then
    echo "❌ Maven not found! Please install Maven or use ./mvnw"
    exit 1
fi

# Use Maven wrapper if available
if [ -f "./mvnw" ]; then
    MVN="./mvnw"
else
    MVN="mvn"
fi

# Function to run tests
run_tests() {
    echo "🧪 Running Tests..."
    $MVN test
    if [ $? -eq 0 ]; then
        echo "✅ All tests passed!"
    else
        echo "❌ Tests failed!"
        exit 1
    fi
}

# Function to build
build() {
    echo "🔨 Building project..."
    $MVN clean package -DskipTests
    if [ $? -eq 0 ]; then
        echo "✅ Build successful!"
    else
        echo "❌ Build failed!"
        exit 1
    fi
}

# Function to run service
run_service() {
    echo "🚀 Starting Social Graph Service..."
    echo "   Port: 8086"
    echo "   URL: http://localhost:8086"
    echo ""
    $MVN spring-boot:run
}

# Function to show menu
show_menu() {
    echo ""
    echo "Choose an option:"
    echo "  1) Run tests"
    echo "  2) Build project"
    echo "  3) Run service"
    echo "  4) Test + Build + Run"
    echo "  5) Test API (requires running service)"
    echo "  6) Exit"
    echo ""
    read -p "Enter choice [1-6]: " choice

    case $choice in
        1)
            run_tests
            show_menu
            ;;
        2)
            build
            show_menu
            ;;
        3)
            run_service
            ;;
        4)
            run_tests && build && run_service
            ;;
        5)
            if [ -f "./test-api.sh" ]; then
                ./test-api.sh
            else
                echo "❌ test-api.sh not found!"
            fi
            show_menu
            ;;
        6)
            echo "👋 Goodbye!"
            exit 0
            ;;
        *)
            echo "❌ Invalid choice!"
            show_menu
            ;;
    esac
}

# Check if argument provided
if [ $# -eq 0 ]; then
    show_menu
else
    case $1 in
        test)
            run_tests
            ;;
        build)
            build
            ;;
        run)
            run_service
            ;;
        all)
            run_tests && build && run_service
            ;;
        api-test)
            ./test-api.sh
            ;;
        *)
            echo "Usage: $0 {test|build|run|all|api-test}"
            echo "  Or run without arguments for interactive menu"
            exit 1
            ;;
    esac
fi

