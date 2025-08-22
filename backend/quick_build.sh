#!/bin/bash

# Chrono Quick Build Script
# Fast build script for development

set -e

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
NC='\033[0m'

echo -e "${BLUE}Chrono Quick Build${NC}"

# Check if we're in the backend directory
if [ ! -f "commons/pom.xml" ]; then
    echo -e "${RED}Error: Run this script from the backend directory${NC}"
    exit 1
fi

# Build Commons first (required by other services)
echo -e "${BLUE}Building Commons...${NC}"
cd commons
mvn clean install -DskipTests -q
cd ..

# Build other services if they exist
services=("service-registry" "api-gateway" "auth" "user" "mapper" "engine" "orchestrator" "etl")

for service in "${services[@]}"; do
    if [ -d "$service" ] && [ -f "$service/pom.xml" ]; then
        echo -e "${BLUE}Building $service...${NC}"
        cd "$service"
        mvn clean install -DskipTests -q
        cd ..
    fi
done

echo -e "${GREEN}Quick build completed!${NC}"
