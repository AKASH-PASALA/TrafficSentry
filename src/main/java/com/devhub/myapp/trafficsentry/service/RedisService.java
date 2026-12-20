package com.devhub.myapp.trafficsentry.service;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisService {
    private final StringRedisTemplate redisTemplate;
    public RedisService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
    public void setValue(String key, String value) {
        redisTemplate.opsForValue().set(key, value);
    }
    public String getValue(String key) {
        return redisTemplate.opsForValue().get(key);
    }
}
