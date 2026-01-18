package com.learn.groceries_auth.service;

import java.time.Duration;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.learn.groceries_auth.api.dto.ActiveUser;

@Service
public class RedisCacheService {
	private static final String USER_PREFIX = "active_user:";
	
	private RedisTemplate<String, ActiveUser> redisTemplate;
	
	public RedisCacheService(RedisTemplate<String, ActiveUser> redisTemplate) {
		this.redisTemplate=redisTemplate;
	}
	
	public void saveActiveUser(ActiveUser user) {
		redisTemplate.opsForValue().set(USER_PREFIX + user.getUserId(), user, Duration.ofDays(30));
	}
	
	public void invalidateUser(String userId) {
		redisTemplate.delete(USER_PREFIX + userId);
	}
}
