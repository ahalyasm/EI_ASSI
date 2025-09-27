#!/bin/bash
# Build and Run Script for Real-Time Chat Application

set -e  # Exit on any error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}=== Real-Time Chat Application Build Script ===${NC}"
echo

# Function to print colored output
print_step() {
    echo -e "${GREEN}[STEP] $1${NC}"
}

print_info() {
    echo -e "${BLUE}[INFO] $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}[WARN] $1${NC}"
}

print_error() {
    echo -e "${RED}[ERROR] $1${NC}"
}

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    print_error "Maven is not installed or not in PATH"
    print_info "Please install Maven 3.6 or higher"
    exit 1
fi

# Check Java version
if ! command -v java &> /dev/null; then
    print_error "Java is not installed or not in PATH"
    print_info "Please install Java 11 or higher"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d '"' -f 2 | cut -d '.' -f 1)
if [ "$JAVA_VERSION" -lt 11 ]; then
    print_warning "Java version $JAVA_VERSION detected. Java 11+ recommended"
fi

print_info "Java version: $(java -version 2>&1 | head -n 1)"
print_info "Maven version: $(mvn -version | head -n 1)"
echo

# Build options
BUILD_TYPE="compile"
RUN_TESTS="false"
RUN_APPLICATION="false"
CLEAN_BUILD="false"

# Parse command line arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        -t|--test)
            RUN_TESTS="true"
            shift
            ;;
        -r|--run)
            RUN_APPLICATION="true"
            BUILD_TYPE="package"
            shift
            ;;
        -c|--clean)
            CLEAN_BUILD="true"
            shift
            ;;
        -p|--package)
            BUILD_TYPE="package"
            shift
            ;;
        -h|--help)
            echo "Usage: $0 [OPTIONS]"
            echo "Options:"
            echo "  -t, --test     Run unit tests"
            echo "  -r, --run      Build and run the application"
            echo "  -c, --clean    Clean build (remove target directory)"
            echo "  -p, --package  Create executable JAR package"
            echo "  -h, --help     Show this help message"
            exit 0
            ;;
        *)
            print_error "Unknown option: $1"
            echo "Use -h or --help for usage information"
            exit 1
            ;;
    esac
done

# Step 1: Clean (if requested)
if [ "$CLEAN_BUILD" = "true" ]; then
    print_step "Cleaning previous build artifacts"
    mvn clean
    echo
fi

# Step 2: Compile
print_step "Compiling Java sources"
mvn compile
if [ $? -ne 0 ]; then
    print_error "Compilation failed"
    exit 1
fi
echo

# Step 3: Run tests (if requested)
if [ "$RUN_TESTS" = "true" ]; then
    print_step "Running unit tests"
    mvn test
    if [ $? -ne 0 ]; then
        print_warning "Some tests failed, but continuing..."
    fi
    echo
fi

# Step 4: Package (if requested)
if [ "$BUILD_TYPE" = "package" ]; then
    print_step "Creating executable JAR package"
    mvn package -DskipTests
    if [ $? -ne 0 ]; then
        print_error "Packaging failed"
        exit 1
    fi
    
    JAR_FILE="target/real-time-chat-application-1.0.0.jar"
    if [ -f "$JAR_FILE" ]; then
        print_info "Executable JAR created: $JAR_FILE"
        print_info "JAR size: $(du -h $JAR_FILE | cut -f1)"
    else
        print_error "JAR file not found after packaging"
        exit 1
    fi
    echo
fi

# Step 5: Run application (if requested)
if [ "$RUN_APPLICATION" = "true" ]; then
    print_step "Starting Chat Application"
    echo -e "${YELLOW}Press Ctrl+C to stop the application${NC}"
    echo -e "${BLUE}=================================${NC}"
    echo
    
    if [ -f "target/real-time-chat-application-1.0.0.jar" ]; then
        java -jar target/real-time-chat-application-1.0.0.jar
    else
        print_info "JAR not found, running with Maven exec plugin"
        mvn exec:java -Dexec.mainClass="com.chatapp.ChatApplication"
    fi
fi

print_step "Build completed successfully!"
echo
print_info "To run the application manually:"
print_info "  java -jar target/real-time-chat-application-1.0.0.jar"
print_info "Or:"
print_info "  mvn exec:java -Dexec.mainClass=\"com.chatapp.ChatApplication\""
echo
print_info "For more options, run: $0 --help"