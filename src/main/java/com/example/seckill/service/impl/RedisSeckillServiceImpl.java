package com.example.seckill.service.impl;

import com.example.seckill.dto.SeckillRequest;
import com.example.seckill.dto.SeckillResponse;
import com.example.seckill.service.OrderService;
import com.example.seckill.service.SeckillService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class RedisSeckillServiceImpl implements SeckillService {

    private static final String STOCK_KEY_PREFIX = "seckill:stock:";
    private static final String ORDER_KEY_PREFIX = "seckill:order:";
    private static final String LOCK_KEY_PREFIX = "seckill:lock:";
    private static final long LOCK_EXPIRE_TIME = 3000; // 3 seconds

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private OrderService orderService;

    @Override
    public SeckillResponse seckill(SeckillRequest request) {
        Long productId = request.getProductId();
        Integer quantity = request.getQuantity();
        Long userId = request.getUserId();

        // Validate request
        if (productId == null || quantity == null || quantity <= 0 || userId == null) {
            return SeckillResponse.failure("Invalid request parameters");
        }

        String stockKey = STOCK_KEY_PREFIX + productId;
        String lockKey = LOCK_KEY_PREFIX + productId;

        // Try to acquire distributed lock
        String lockValue = UUID.randomUUID().toString();
        boolean lockAcquired = false;

        try {
            // Try to acquire lock with expiration
            lockAcquired = Boolean.TRUE.equals(redisTemplate.opsForValue()
                    .setIfAbsent(lockKey, lockValue, LOCK_EXPIRE_TIME, TimeUnit.MILLISECONDS));

            if (!lockAcquired) {
                return SeckillResponse.failure("System busy, please try again");
            }

            // Check stock using Lua script for atomic operation
            String luaScript = """
                local stock = redis.call('get', KEYS[1])
                if not stock then
                    return -1
                end
                stock = tonumber(stock)
                local quantity = tonumber(ARGV[1])
                if stock >= quantity then
                    redis.call('decrby', KEYS[1], quantity)
                    return 1
                else
                    return 0
                end
                """;

            DefaultRedisScript<Long> script = new DefaultRedisScript<>();
            script.setScriptText(luaScript);
            script.setResultType(Long.class);

            Long result = redisTemplate.execute(script, Arrays.asList(stockKey), quantity);

            if (result == null || result == -1) {
                return SeckillResponse.failure("Product not found or not in seckill");
            } else if (result == 0) {
                return SeckillResponse.failure("Insufficient stock");
            }

            // Generate order
            String orderId = generateOrderId(productId, userId);

            // Create order in database
            try {
                orderService.createOrder(orderId, productId, userId, quantity);
            } catch (Exception e) {
                log.error("Failed to create order in database, rolling back stock", e);
                // Rollback stock if order creation fails
                redisTemplate.opsForValue().increment(stockKey, quantity);
                return SeckillResponse.failure("Failed to create order: " + e.getMessage());
            }

            // Also store order in Redis for fast access
            String orderKey = ORDER_KEY_PREFIX + orderId;
            redisTemplate.opsForHash().put(orderKey, "productId", productId);
            redisTemplate.opsForHash().put(orderKey, "userId", userId);
            redisTemplate.opsForHash().put(orderKey, "quantity", quantity);
            redisTemplate.opsForHash().put(orderKey, "timestamp", System.currentTimeMillis());
            redisTemplate.expire(orderKey, 24, TimeUnit.HOURS); // Order expires in 24 hours

            log.info("Seckill successful: orderId={}, productId={}, userId={}, quantity={}",
                    orderId, productId, userId, quantity);

            return SeckillResponse.success(orderId, productId, quantity);

        } finally {
            // Release lock
            if (lockAcquired) {
                String releaseScript = """
                    if redis.call('get', KEYS[1]) == ARGV[1] then
                        return redis.call('del', KEYS[1])
                    else
                        return 0
                    end
                    """;

                DefaultRedisScript<Long> releaseLockScript = new DefaultRedisScript<>();
                releaseLockScript.setScriptText(releaseScript);
                releaseLockScript.setResultType(Long.class);

                redisTemplate.execute(releaseLockScript, Collections.singletonList(lockKey), lockValue);
            }
        }
    }

    @Override
    public void preloadStock(Long productId, Integer stock) {
        String stockKey = STOCK_KEY_PREFIX + productId;
        redisTemplate.opsForValue().set(stockKey, stock);
        log.info("Preloaded stock: productId={}, stock={}", productId, stock);
    }

    @Override
    public Integer getStock(Long productId) {
        String stockKey = STOCK_KEY_PREFIX + productId;
        Object stock = redisTemplate.opsForValue().get(stockKey);
        return stock != null ? Integer.parseInt(stock.toString()) : 0;
    }

    private String generateOrderId(Long productId, Long userId) {
        return String.format("ORDER-%s-%s-%d", productId, userId, System.currentTimeMillis());
    }
}