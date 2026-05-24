#!/bin/bash

# Run script for Seckill Application

echo "Starting Seckill Application..."

# Check if Redis is running
if ! redis-cli ping > /dev/null 2>&1; then
    echo "Warning: Redis is not running. Starting Redis server..."
    redis-server --daemonize yes
    sleep 2
fi

# Check if JAR exists, if not build it
if [ ! -f "target/seckill-app.jar" ]; then
    echo "JAR file not found. Building application..."
    ./build.sh
fi

# Run the application
echo "Starting Spring Boot application..."
java -jar target/seckill-app.jar

echo "Application stopped."