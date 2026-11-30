package com.fraudshield.cache;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Multi-tiered cache service: Uses Redis when active, with graceful in-memory
 * ConcurrentHashMap fallback when Redis daemon is not running locally.
 */
@Service
public class CacheService {

    private final StringRedisTemplate redisTemplate;
    private final Map<String, String> localMemoryCache = new ConcurrentHashMap<>();

    public CacheService(@Autowired(required = false) StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void put(String key, String value, Duration ttl) {
        if (redisTemplate != null) {
            try {
                redisTemplate.opsForValue().set(key, value, ttl);
                return;
            } catch (Exception ignored) {}
        }
        localMemoryCache.put(key, value);
    }

    public String get(String key) {
        if (redisTemplate != null) {
            try {
                return redisTemplate.opsForValue().get(key);
            } catch (Exception ignored) {}
        }
        return localMemoryCache.get(key);
    }

    public boolean hasKey(String key) {
        if (redisTemplate != null) {
            try {
                Boolean has = redisTemplate.hasKey(key);
                return Boolean.TRUE.equals(has);
            } catch (Exception ignored) {}
        }
        return localMemoryCache.containsKey(key);
    }

    public void delete(String key) {
        if (redisTemplate != null) {
            try {
                redisTemplate.delete(key);
            } catch (Exception ignored) {}
        }
        localMemoryCache.remove(key);
    }
}
