#!/bin/bash

# Chrono Backend Build Script
# This script builds all backend services in the correct order

set -e  # Exit on any error

# Print colorful header
print_header() {
    echo -e "${BLUE}"
    echo "╔══════════════════════════════════════════════════════════════╗"
    echo "║                    Chrono Backend Build                      ║"
    echo "║                     🚀 Microservices 🚀                      ║"
    echo "╚══════════════════════════════════════════════════════════════╝"
    echo -e "${NC}"
}

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to check if command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Function to check prerequisites
check_prerequisites() {
    print_status "🔍 Checking prerequisites..."
    
    # Check Java
    if ! command_exists java; then
        print_error "❌ Java is not installed or not in PATH"
        exit 1
    fi
    
    java_version=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
    if [ "$java_version" -lt "21" ]; then
        print_error "❌ Java 21 or higher is required. Found version: $java_version"
        exit 1
    fi
    print_success "✅ Java version: $(java -version 2>&1 | head -n 1)"
    
    # Check Maven
    if ! command_exists mvn; then
        print_error "❌ Maven is not installed or not in PATH"
        exit 1
    fi
    print_success "✅ Maven version: $(mvn -version | head -n 1)"
    
    # Check if we're in the backend directory
    if [ ! -f "commons/pom.xml" ]; then
        print_error "❌ This script must be run from the backend directory"
        exit 1
    fi
    print_success "✅ Backend directory structure verified"
}

# Function to build a service
build_service() {
    local service_name=$1
    local service_path=$2
    
    print_status "🔨 Building $service_name..."
    
    if [ ! -d "$service_path" ]; then
        print_warning "⚠️  Service directory $service_path does not exist, skipping..."
        return 0
    fi
    
    if [ ! -f "$service_path/pom.xml" ]; then
        print_warning "⚠️  No pom.xml found in $service_path, skipping..."
        return 0
    fi
    
    cd "$service_path"
    
    # Clean and compile
    print_status "🧹 Cleaning $service_name..."
    if mvn clean compile -q; then
        print_success "✅ $service_name compiled successfully"
    else
        print_error "❌ Failed to compile $service_name"
        exit 1
    fi
    
    # Run tests if they exist
    if [ -d "src/test" ]; then
        print_status "🧪 Running tests for $service_name..."
        if mvn test -q; then
            print_success "✅ $service_name tests passed"
        else
            print_error "❌ Tests failed for $service_name"
            exit 1
        fi
    else
        print_warning "⚠️  No tests found for $service_name"
    fi
    
    # Install to local repository
    print_status "📦 Installing $service_name to local repository..."
    if mvn install -DskipTests -q; then
        print_success "✅ $service_name installed successfully"
    else
        print_error "❌ Failed to install $service_name"
        exit 1
    fi
    
    cd - > /dev/null
}

# Function to build all services
build_all_services() {
    print_status "🚀 Starting build process for all services..."
    
    # Define services in build order
    declare -a services=(
        "commons:commons"
        "service-registry:service-registry"
        "api-gateway:api-gateway"
        "auth:auth"
        "user:user"
        "tenant-service:tenant-service"
        "mapper:mapper"
        "engine:engine"
        "orchestrator:orchestrator"
        "etl:etl"
    )
    
    print_status "📋 Services to build:"
    for service in "${services[@]}"; do
        IFS=':' read -r service_name service_path <<< "$service"
        echo -e "   • $service_name"
    done
    echo ""
    
    # Build each service
    for service in "${services[@]}"; do
        IFS=':' read -r service_name service_path <<< "$service"
        build_service "$service_name" "$service_path"
        echo ""
    done
}

# Function to show build summary
show_summary() {
    print_status "📊 Build Summary:"
    echo "=================="
    
    # Check which services were built
    declare -a services=("commons" "service-registry" "api-gateway" "auth" "user" "tenant-service" "mapper" "engine" "orchestrator" "etl")
    
    for service in "${services[@]}"; do
        if [ -d "$service" ] && [ -f "$service/pom.xml" ]; then
            if ls "$service/target"/*.jar >/dev/null 2>&1; then
                print_success "✅ $service - Built successfully"
            else
                print_warning "⚠️  $service - Directory exists but no JAR found"
            fi
        else
            print_warning "⚠️  $service - Not found or no pom.xml"
        fi
    done
}

# Function to clean all services
clean_all_services() {
    print_status "🧹 Cleaning all services..."
    
    declare -a services=("commons" "service-registry" "api-gateway" "auth" "user" "tenant-service" "mapper" "engine" "orchestrator" "etl")
    
    for service in "${services[@]}"; do
        if [ -d "$service" ] && [ -f "$service/pom.xml" ]; then
            print_status "🧹 Cleaning $service..."
            cd "$service"
            mvn clean -q
            cd - > /dev/null
            print_success "✅ $service cleaned"
        fi
    done
    
    print_success "🎉 All services cleaned successfully!"
}

# Function to show help
show_help() {
    echo -e "${BLUE}Chrono Backend Build Script${NC}"
    echo "=========================="
    echo ""
    echo -e "${YELLOW}Usage:${NC} $0 [OPTION]"
    echo ""
    echo -e "${YELLOW}Options:${NC}"
    echo -e "  ${GREEN}build${NC}     🔨 Build all services (default)"
    echo -e "  ${GREEN}clean${NC}     🧹 Clean all services"
    echo -e "  ${GREEN}test${NC}      🧪 Build and run tests for all services"
    echo -e "  ${GREEN}install${NC}   📦 Build and install all services to local repository"
    echo -e "  ${GREEN}help${NC}      ❓ Show this help message"
    echo ""
    echo -e "${YELLOW}Examples:${NC}"
    echo -e "  $0              # 🔨 Build all services"
    echo -e "  $0 build        # 🔨 Build all services"
    echo -e "  $0 clean        # 🧹 Clean all services"
    echo -e "  $0 test         # 🧪 Build and test all services"
    echo ""
}

# Main script logic
main() {
    local action=${1:-build}
    
    # Print header for build and test actions
    if [[ "$action" == "build" || "$action" == "" || "$action" == "test" || "$action" == "install" ]]; then
        print_header
    fi
    
    case $action in
        "build"|"")
            check_prerequisites
            build_all_services
            show_summary
            print_success "🎉 Build completed successfully!"
            ;;
        "clean")
            clean_all_services
            ;;
        "test")
            check_prerequisites
            print_status "🧪 Building and testing all services..."
            # This would run tests for all services
            build_all_services
            print_success "🎉 Build and test completed successfully!"
            ;;
        "install")
            check_prerequisites
            print_status "📦 Building and installing all services..."
            build_all_services
            print_success "🎉 Build and install completed successfully!"
            ;;
        "help"|"-h"|"--help")
            show_help
            ;;
        *)
            print_error "❌ Unknown option: $action"
            show_help
            exit 1
            ;;
    esac
}

# Run main function with all arguments
main "$@"
