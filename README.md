# Seckill (Flash Sale) Application

A high-performance flash sale system built with Spring Boot, Redis, and JPA. This application handles high-concurrency seckill scenarios with distributed locks and atomic operations.

## Features

- **High Concurrency Support**: Redis-based distributed locks and atomic stock operations
- **Seckill Management**: Start/end seckill events with special pricing
- **Order Management**: Complete order lifecycle from creation to completion
- **Product Management**: CRUD operations for products
- **Real-time Stock**: Redis-based real-time stock management
- **Data Persistence**: H2 database for product and order storage
- **RESTful API**: Comprehensive API for all operations
- **Health Monitoring**: Built-in health checks and monitoring

## Technology Stack

- **Backend**: Spring Boot 3.2.5, Java 17
- **Database**: H2 (in-memory), JPA
- **Cache**: Redis with Jedis client
- **Build Tool**: Maven
- **Containerization**: Docker
- **Validation**: Jakarta Validation API

## Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Client App    │───▶│   API Gateway   │───▶│  Seckill Service│
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                                       │
                                                       ▼
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Redis Cache   │◀───│  Stock Service  │───▶│  Order Service  │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                                       │
                                                       ▼
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   H2 Database   │◀───│  Product Service│    │   Notification  │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

## API Endpoints

### Seckill Operations
- `POST /api/seckill/order` - Place a seckill order
- `POST /api/seckill/stock/{productId}` - Preload stock for seckill
- `GET /api/seckill/stock/{productId}` - Get current stock
- `GET /api/seckill/health` - Health check

### Product Management
- `POST /api/products` - Create a product
- `GET /api/products` - Get all products
- `GET /api/products/{id}` - Get product by ID
- `PUT /api/products/{id}` - Update product
- `DELETE /api/products/{id}` - Delete product
- `POST /api/products/{id}/seckill/start` - Start seckill for product
- `POST /api/products/{id}/seckill/end` - End seckill for product
- `GET /api/products/seckill` - Get all seckill products

### Order Management
- `GET /api/orders/{id}` - Get order by ID
- `GET /api/orders/orderId/{orderId}` - Get order by order ID
- `GET /api/orders/user/{userId}` - Get orders by user
- `PUT /api/orders/{orderId}/status` - Update order status
- `POST /api/orders/{orderId}/cancel` - Cancel order

## Quick Start

### Prerequisites
- Java 17 or higher
- Redis 6.0 or higher
- Maven 3.6 or higher (optional, wrapper included)

### Local Development

1. **Clone and navigate to project**
   ```bash
   cd seckill-app
   ```

2. **Start Redis**
   ```bash
   redis-server
   ```

3. **Build and run the application**
   ```bash
   ./build.sh
   ./run.sh
   ```

4. **Access the application**
   - Application: http://localhost:8080
   - H2 Console: http://localhost:8080/h2-console
     - JDBC URL: `jdbc:h2:mem:seckilldb`
     - Username: `sa`
     - Password: (empty)

### Using Docker

1. **Build Docker image**
   ```bash
   docker build -t seckill-app .
   ```

2. **Run with Docker Compose**
   ```bash
   docker-compose up -d
   ```

## Sample Data

On application startup, sample data is automatically created:
- 4 sample products
- iPhone 15 Pro has an active seckill with 20 units at $799.99 (regular price $999.99)

## Seckill Flow

1. **Product Setup**: Admin creates products and starts seckill events
2. **Stock Preloading**: Seckill stock is loaded into Redis
3. **User Participation**: Users place seckill orders
4. **Atomic Operations**: Redis Lua scripts ensure stock consistency
5. **Order Creation**: Successful orders are stored in database
6. **Stock Update**: Remaining stock is updated after seckill ends

## Performance Features

- **Distributed Locks**: Redis-based locks prevent overselling
- **Lua Scripts**: Atomic stock operations in Redis
- **Connection Pooling**: Optimized Redis and database connections
- **Transaction Management**: Proper rollback on failures
- **Caching**: Frequent data cached in Redis

## Testing

### Unit Tests
```bash
mvn test
```

### API Testing with curl

1. **Check health**
   ```bash
   curl http://localhost:8080/api/seckill/health
   ```

2. **Get all products**
   ```bash
   curl http://localhost:8080/api/products
   ```

3. **Place a seckill order**
   ```bash
   curl -X POST http://localhost:8080/api/seckill/order \
     -H "Content-Type: application/json" \
     -d '{"productId": 1, "quantity": 1, "userId": 1001}'
   ```

4. **Check stock**
   ```bash
   curl http://localhost:8080/api/seckill/stock/1
   ```

## Configuration

### Application Properties
Key configurations in `src/main/resources/application.yml`:

```yaml
server:
  port: 8080

spring:
  redis:
    host: localhost
    port: 6379
  datasource:
    url: jdbc:h2:mem:seckilldb
  jpa:
    hibernate:
      ddl-auto: update
```

### Environment Variables
- `REDIS_HOST`: Redis server host (default: localhost)
- `REDIS_PORT`: Redis server port (default: 6379)
- `REDIS_PASSWORD`: Redis password (optional)
- `SERVER_PORT`: Application port (default: 8080)

## Monitoring

### Health Endpoints
- `/api/seckill/health` - Application health
- `/actuator/health` - Spring Boot Actuator health (if enabled)

### Logs
Logs are configured to show:
- Application debug logs
- Redis operations
- Seckill transactions
- Error details

## Deployment

### Production Considerations
1. **Redis Cluster**: Use Redis cluster for high availability
2. **Database**: Switch to PostgreSQL or MySQL for production
3. **Monitoring**: Add metrics and alerting
4. **Load Balancing**: Use multiple application instances
5. **Security**: Add authentication and authorization

### Kubernetes Deployment
See `kubernetes/` directory for sample Kubernetes manifests.

## Troubleshooting

### Common Issues

1. **Redis Connection Failed**
   - Ensure Redis is running: `redis-cli ping`
   - Check Redis host/port configuration

2. **Out of Stock Errors**
   - Verify stock is preloaded: `GET /api/seckill/stock/{productId}`
   - Check seckill time window

3. **Database Issues**
   - Access H2 console at `/h2-console`
   - Check database connection settings

### Logs
Check application logs for detailed error information:
```bash
tail -f logs/application.log
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For issues and questions:
1. Check the troubleshooting section
2. Review the API documentation
3. Create an issue in the repository