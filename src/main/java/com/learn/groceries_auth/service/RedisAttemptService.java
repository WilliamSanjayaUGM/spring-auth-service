package com.learn.groceries_auth.service;

import java.time.Duration;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RedisAttemptService {
	private final StringRedisTemplate redisTemplate;
	
	private final int MAX_ATTEMPTS = 3;
    private final Duration BLOCK_DURATION = Duration.ofMinutes(15);
    
    public void recordFailedAttempt(String identifier, String prefix) {
    	String key = prefix + identifier;
        Long count = redisTemplate.opsForValue().increment(key);
        //if it's first failure (count==1), then set TTL on key (15 minutes) so the count auto-resets after that period.
        if (count == 1) {
            redisTemplate.expire(key, BLOCK_DURATION);
        }
    }
    
    public void clearAttempts(String identifier, String prefix) {
    	redisTemplate.delete(prefix + identifier);
    }
    
    public boolean isCaptchaRequired(String identifier, String prefix) {
    	String key = prefix + identifier;
        String countStr = redisTemplate.opsForValue().get(key);
        if (countStr == null) return false;
        try {
            int count = Integer.parseInt(countStr);
            return count >= MAX_ATTEMPTS;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
