# Deployment Guide

## Quick Deployment Options

### Option 1: Docker (Recommended)
```bash
# Make the script executable
chmod +x docker-build-run.sh

# Run the deployment script
./docker-build-run.sh
```

### Option 2: Docker Compose
```bash
# Start all services
docker-compose up -d

# Check status
docker-compose ps

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

### Option 3: Manual Docker
```bash
# Build the image
docker build -t seckill-app .

# Start Redis
docker run -d --name seckill-redis -p 6379:6379 redis:7-alpine

# Run the application
docker run -d --name seckill-app -p 8080:8080 \
  --link seckill-redis:redis \
  -e SPRING_REDIS_HOST=redis \
  seckill-app
```

## Environment Configuration

### Required Environment Variables
```bash
# Redis Configuration
SPRING_REDIS_HOST=localhost
SPRING_REDIS_PORT=6379
SPRING_REDIS_PASSWORD=  # Optional

# Application Configuration
SERVER_PORT=8080
SPRING_DATASOURCE_URL=jdbc:h2:mem:seckilldb
SPRING_H2_CONSOLE_ENABLED=true
```

### Production Configuration
For production, create `application-prod.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/seckill
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    driver-class-name: org.postgresql.Driver
  
  redis:
    cluster:
      nodes:
        - redis-node-1:6379
        - redis-node-2:6379
        - redis-node-3:6379
    password: ${REDIS_PASSWORD}
  
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false

logging:
  level:
    com.example.seckill: INFO
  file:
    name: /var/log/seckill-app/application.log
```

## Kubernetes Deployment

### Deployment Manifest
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: seckill-app
spec:
  replicas: 3
  selector:
    matchLabels:
      app: seckill-app
  template:
    metadata:
      labels:
        app: seckill-app
    spec:
      containers:
      - name: seckill-app
        image: seckill-app:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_REDIS_HOST
          value: "redis-cluster"
        - name: SPRING_PROFILES_ACTIVE
          value: "prod"
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /api/seckill/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /api/seckill/health
            port: 8080
          initialDelaySeconds: 5
          periodSeconds: 5
```

### Service Manifest
```yaml
apiVersion: v1
kind: Service
metadata:
  name: seckill-service
spec:
  selector:
    app: seckill-app
  ports:
  - port: 80
    targetPort: 8080
  type: LoadBalancer
```

## Health Checks

### Application Health
```bash
# Check application health
curl http://localhost:8080/api/seckill/health

# Expected response: "Seckill service is running"
```

### Redis Health
```bash
# Check Redis connection
redis-cli ping

# Expected response: "PONG"
```

### Database Health
Access H2 Console: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:seckilldb`
- Username: `sa`
- Password: (empty)

## Monitoring

### Application Metrics
```bash
# Check running containers
docker ps

# View application logs
docker logs -f seckill-app

# View Redis logs
docker logs -f seckill-redis
```

### Performance Monitoring
```bash
# Check memory usage
docker stats seckill-app seckill-redis

# Check CPU usage
top -p $(docker inspect --format '{{.State.Pid}}' seckill-app)
```

## Scaling

### Horizontal Scaling
```bash
# Scale application instances
docker-compose up -d --scale seckill-app=3

# Or with Kubernetes
kubectl scale deployment seckill-app --replicas=5
```

### Redis Cluster Setup
For high availability, use Redis Cluster:
```bash
# Create Redis cluster
docker run -d --name redis-node-1 -p 7001:6379 redis:7-alpine redis-server --cluster-enabled yes
docker run -d --name redis-node-2 -p 7002:6379 redis:7-alpine redis-server --cluster-enabled yes
docker run -d --name redis-node-3 -p 7003:6379 redis:7-alpine redis-server --cluster-enabled yes

# Create cluster
redis-cli --cluster create 127.0.0.1:7001 127.0.0.1:7002 127.0.0.1:7003
```

## Backup and Recovery

### Database Backup
```bash
# Backup H2 database
docker exec seckill-app sh -c 'cp /app/*.db /backup/'

# Or for production databases
pg_dump -U postgres seckill > seckill_backup.sql
```

### Redis Backup
```bash
# Create Redis backup
docker exec seckill-redis redis-cli save

# Copy backup file
docker cp seckill-redis:/data/dump.rdb /backup/redis_backup.rdb
```

## Troubleshooting

### Common Issues

1. **Application won't start**
   ```bash
   # Check logs
   docker logs seckill-app
   
   # Check if Redis is running
   docker ps | grep redis
   ```

2. **Redis connection issues**
   ```bash
   # Test Redis connection
   redis-cli -h localhost -p 6379 ping
   
   # Check Redis logs
   docker logs seckill-redis
   ```

3. **Out of memory**
   ```bash
   # Check memory usage
   docker stats
   
   # Increase memory limits
   docker run -d --memory="1g" --memory-swap="2g" seckill-app
   ```

4. **High CPU usage**
   ```bash
   # Monitor CPU
   docker stats --no-stream
   
   # Check for infinite loops
   docker logs --tail=100 seckill-app | grep -i "error\|exception"
   ```

### Log Analysis
```bash
# View real-time logs
docker-compose logs -f

# Search for errors
docker logs seckill-app 2>&1 | grep -i error

# Check recent activity
docker logs --tail=50 seckill-app
```

## Security

### Environment Variables
Never commit sensitive data. Use environment variables:
```bash
# Set environment variables
export REDIS_PASSWORD=your_secure_password
export DB_PASSWORD=your_database_password

# Or use .env file
echo "REDIS_PASSWORD=your_secure_password" >> .env
echo "DB_PASSWORD=your_database_password" >> .env
```

### Network Security
```bash
# Use internal networks
docker network create seckill-network
docker run -d --network seckill-network --name redis redis:7-alpine
docker run -d --network seckill-network -p 8080:8080 seckill-app
```

### SSL/TLS
For production, enable HTTPS:
```yaml
server:
  port: 8443
  ssl:
    key-store: classpath:keystore.p12
    key-store-password: changeit
    key-store-type: PKCS12
    key-alias: tomcat
```

## Maintenance

### Regular Tasks
1. **Log rotation**
   ```bash
   # Set up log rotation
   docker run --log-opt max-size=10m --log-opt max-file=3 seckill-app
   ```

2. **Database cleanup**
   ```bash
   # Clean old orders (older than 30 days)
   DELETE FROM orders WHERE create_time < NOW() - INTERVAL 30 DAY;
   ```

3. **Redis memory optimization**
   ```bash
   # Optimize Redis memory
   redis-cli memory purge
   ```

### Updates
```bash
# Update application
docker build -t seckill-app:new-version .
docker stop seckill-app
docker run -d --name seckill-app-new seckill-app:new-version

# Verify new version
curl http://localhost:8080/api/seckill/health

# Switch traffic (blue-green deployment)
docker stop seckill-app-old
```

## Support

### Getting Help
1. Check the README.md for basic usage
2. Review application logs: `docker logs seckill-app`
3. Check system resources: `docker stats`
4. Verify network connectivity: `ping`, `telnet`

### Reporting Issues
When reporting issues, include:
- Application version
- Docker version
- Error logs
- Steps to reproduce
- Environment details

### Performance Tuning
For high-traffic scenarios:
1. Increase Redis connection pool
2. Add application replicas
3. Use Redis cluster
4. Implement database connection pooling
5. Add CDN for static assets

## Conclusion

The Seckill Application is now ready for deployment. Choose the deployment method that best fits your environment and follow the configuration steps for optimal performance and security.