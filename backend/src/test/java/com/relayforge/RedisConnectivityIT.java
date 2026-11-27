package com.relayforge;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import com.relayforge.support.IntegrationTest;

@IntegrationTest
class RedisConnectivityIT {

    @Autowired
    private RedisConnectionFactory connectionFactory;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    void respondsToPing() {
        try (RedisConnection connection = connectionFactory.getConnection()) {
            assertThat(connection.ping()).isEqualTo("PONG");
        }
    }

    @Test
    void storesAndExpiresValues() {
        String key = "relayforge:test:" + UUID.randomUUID();

        redisTemplate.opsForValue().set(key, "ok", Duration.ofMinutes(1));

        assertThat(redisTemplate.opsForValue().get(key)).isEqualTo("ok");
        assertThat(redisTemplate.getExpire(key)).isPositive();
        redisTemplate.delete(key);
    }
}
