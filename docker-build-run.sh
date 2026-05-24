#!/bin/bash

# Docker-based build and run script for Seckill Application

set -e

echo "=== Seckill Application Docker Build & Run ==="

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker and try again."
    exit 1
fi

# Build the Docker image
echo "1. Building Docker image..."
docker build -t seckill-app:latest .

# Check if Redis is running, if not start it
if ! docker ps --format '{{.Names}}' | grep -q '^seckill-redis$'; then
    echo "2. Starting Redis container..."
    docker run -d --name seckill-redis \
        -p 6379:6379 \
        -v seckill-redis-data:/data \
        redis:7-alpine \
        redis-server --appendonly yes

    echo "   Waiting for Redis to be ready..."
    sleep 3
else
    echo "2. Redis container is already running"
fi

# Stop existing app container if running
if docker ps --format '{{.Names}}' | grep -q '^seckill-app$'; then
    echo "3. Stopping existing application container..."
    docker stop seckill-app > /dev/null
    docker rm seckill-app > /dev/null
fi

# Run the application
echo "4. Starting Seckill Application..."
docker run -d --name seckill-app \
    -p 8080:8080 \
    --link seckill-redis:redis \
    -e SPRING_REDIS_HOST=redis \
    -e SPRING_REDIS_PORT=6379 \
    -e SPRING_DATASOURCE_URL=jdbc:h2:mem:seckilldb \
    -e SPRING_H2_CONSOLE_ENABLED=true \
    seckill-app:latest

echo "5. Waiting for application to start..."
sleep 5

# Check if application is running
if curl -s http://localhost:8080/api/seckill/health > /dev/null; then
    echo ""
    echo "✅ Seckill Application is running successfully!"
    echo ""
    echo "📊 Application URLs:"
    echo "   - API Health: http://localhost:8080/api/seckill/health"
    echo "   - H2 Console: http://localhost:8080/h2-console"
    echo "   - JDBC URL: jdbc:h2:mem:seckilldb"
    echo "   - Username: sa"
    echo "   - Password: (empty)"
    echo ""
    echo "📋 Sample API Commands:"
    echo "   Get all products:"
    echo "     curl http://localhost:8080/api/products"
    echo ""
    echo "   Place a seckill order (iPhone 15 Pro has seckill enabled):"
    echo "     curl -X POST http://localhost:8080/api/seckill/order \\"
    echo "       -H 'Content-Type: application/json' \\"
    echo "       -d '{\"productId\": 1, \"quantity\": 1, \"userId\": 1001}'"
    echo ""
    echo "   Check stock:"
    echo "     curl http://localhost:8080/api/seckill/stock/1"
    echo ""
    echo "🐳 Docker Commands:"
    echo "   View logs: docker logs -f seckill-app"
    echo "   Stop app: docker stop seckill-app"
    echo "   Start app: docker start seckill-app"
    echo "   Remove all: docker-compose down"
else
    echo "❌ Application failed to start. Check logs with: docker logs seckill-app"
    exit 1
fi