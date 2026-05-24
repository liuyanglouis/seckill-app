#!/bin/bash

# Simple build script for Seckill Application without Maven

echo "=== Seckill Application Build ==="

# Create directories
mkdir -p target/classes
mkdir -p target/lib

echo "1. Downloading dependencies..."

# Download Spring Boot dependencies
download_dependency() {
    local group=$1
    local artifact=$2
    local version=$3
    local url="https://repo1.maven.org/maven2/${group//./\/}/$artifact/$version/$artifact-$version.jar"
    echo "Downloading: $artifact-$version.jar"
    wget -q -O "target/lib/$artifact-$version.jar" "$url"
}

# Spring Boot Starter Web
download_dependency "org.springframework.boot" "spring-boot-starter-web" "3.2.5"
download_dependency "org.springframework.boot" "spring-boot-starter" "3.2.5"
download_dependency "org.springframework" "spring-web" "6.1.6"
download_dependency "org.springframework" "spring-webmvc" "6.1.6"

# Spring Boot Starter Data Redis
download_dependency "org.springframework.boot" "spring-boot-starter-data-redis" "3.2.5"
download_dependency "org.springframework.data" "spring-data-redis" "3.2.5"
download_dependency "io.lettuce" "lettuce-core" "6.3.2.RELEASE"

# Spring Boot Starter Data JPA
download_dependency "org.springframework.boot" "spring-boot-starter-data-jpa" "3.2.5"
download_dependency "org.springframework.data" "spring-data-jpa" "3.2.5"
download_dependency "jakarta.persistence" "jakarta.persistence-api" "3.1.0"

# Redis/Jedis
download_dependency "redis.clients" "jedis" "5.1.0"

# H2 Database
download_dependency "com.h2database" "h2" "2.2.224"

# Jackson
download_dependency "com.fasterxml.jackson.core" "jackson-databind" "2.16.1"
download_dependency "com.fasterxml.jackson.core" "jackson-core" "2.16.1"
download_dependency "com.fasterxml.jackson.core" "jackson-annotations" "2.16.1"

# Lombok
download_dependency "org.projectlombok" "lombok" "1.18.30"

# Jakarta Validation
download_dependency "jakarta.validation" "jakarta.validation-api" "3.0.2"

# Spring Boot
download_dependency "org.springframework.boot" "spring-boot" "3.2.5"
download_dependency "org.springframework.boot" "spring-boot-autoconfigure" "3.2.5"

echo "2. Building classpath..."
find target/lib -name "*.jar" | tr '\n' ':' > classpath.txt
CLASSPATH=$(cat classpath.txt)

echo "3. Compiling Java source files..."
find src/main/java -name "*.java" > sources.txt

javac -cp "$CLASSPATH" -d target/classes -parameters @sources.txt

if [ $? -eq 0 ]; then
    echo "✅ Compilation successful!"

    echo "4. Copying resources..."
    cp -r src/main/resources/* target/classes/ 2>/dev/null || true

    echo "5. Creating JAR file..."
    # Create manifest
    mkdir -p target/META-INF
    cat > target/META-INF/MANIFEST.MF << EOF
Manifest-Version: 1.0
Main-Class: com.example.seckill.SeckillApplication
Class-Path: $(find target/lib -name "*.jar" -printf "lib/%f " | tr '\n' ' ')
EOF

    # Create JAR
    cd target/classes
    jar cfm ../seckill-app.jar ../META-INF/MANIFEST.MF .
    cd ../..

    # Copy dependencies to lib folder
    mkdir -p target/lib
    cp target/lib/*.jar target/lib/ 2>/dev/null || true

    echo "✅ Build completed!"
    echo "📦 JAR file: target/seckill-app.jar"
    echo "📁 Dependencies: target/lib/"
    echo ""
    echo "To run the application:"
    echo "  java -jar target/seckill-app.jar"
    echo ""
    echo "Make sure Redis is running:"
    echo "  redis-server"
else
    echo "❌ Compilation failed!"
    exit 1
fi