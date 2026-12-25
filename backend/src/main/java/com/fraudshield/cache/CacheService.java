package com.fraudshield.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Multi-tiered cache service: Uses Redis when active, with graceful TTL-aware
 * in-memory ConcurrentHashMap fallback when Redis is unreachable or disabled.
 */
@Service
public class CacheService {

    private static final Logger log = LoggerFactory.getLogger(CacheService.class);
    private static final int PRUNE_THRESHOLD = 1024;

    private record CacheEntry(String value, Instant expiresAt) {
        boolean isExpired(Instant now) {
            return expiresAt != null && !now.isBefore(expiresAt);
        }
    }

    private final StringRedisTemplate redisTemplate;
    private final Map<String, CacheEntry> localMemoryCache = new ConcurrentHashMap<>();

    public CacheService(@Autowired(required = false) StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void put(String key, String value, Duration ttl) {
        if (redisTemplate != null) {
            try {
                redisTemplate.opsForValue().set(key, value, ttl);
                return;
            } catch (Exception ex) {
                log.warn("Redis put failed for key '{}'; falling back to local cache: {}", key, ex.getMessage());
            }
        }
        Instant expiresAt = (ttl != null && !ttl.isZero() && !ttl.isNegative())
                ? Instant.now().plus(ttl)
                : null;
        if (localMemoryCache.size() >= PRUNE_THRESHOLD) {
            pruneExpired();
        }
        localMemoryCache.put(key, new CacheEntry(value, expiresAt));
    }

    public String get(String key) {
        if (redisTemplate != null) {
            try {
                return redisTemplate.opsForValue().get(key);
            } catch (Exception ex) {
                log.warn("Redis get failed for key '{}'; falling back to local cache: {}", key, ex.getMessage());
            }
        }
        CacheEntry entry = localMemoryCache.get(key);
        if (entry == null) {
            return null;
        }
        if (entry.isExpired(Instant.now())) {
            localMemoryCache.remove(key, entry);
            return null;
        }
        return entry.value();
    }

    public boolean hasKey(String key) {
        if (redisTemplate != null) {
            try {
                Boolean has = redisTemplate.hasKey(key);
                return Boolean.TRUE.equals(has);
            } catch (Exception ex) {
                log.warn("Redis hasKey failed for key '{}'; falling back to local cache: {}", key, ex.getMessage());
            }
        }
        return get(key) != null;
    }

    public void delete(String key) {
        if (redisTemplate != null) {
            try {
                redisTemplate.delete(key);
            } catch (Exception ex) {
                log.warn("Redis delete failed for key '{}': {}", key, ex.getMessage());
            }
        }
        localMemoryCache.remove(key);
    }

    private void pruneExpired() {
        Instant now = Instant.now();
        localMemoryCache.entrySet().removeIf(e -> e.getValue().isExpired(now));
    }
}
