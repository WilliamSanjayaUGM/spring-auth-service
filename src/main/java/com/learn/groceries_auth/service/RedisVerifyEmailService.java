package com.learn.groceries_auth.service;

import java.time.Duration;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RedisVerifyEmailService {
	
	private final StringRedisTemplate redisTemplate;
	private static final Duration TTL=Duration.ofHours(24);	//Configurable TTL
	private static final Duration RESEND_TTL = Duration.ofMinutes(2);
	private static final String RESEND_PREFIX = "resend:";
	
	public void markUnverified(String email) {
		redisTemplate.opsForValue().set(getKey(email), "false", TTL);
	}
	
	public boolean isEmailVerificationPending(String email) {
		String val=redisTemplate.opsForValue().get(getKey(email));
		return "false".equalsIgnoreCase(val); // pending if explicitly false
	}
	
	public void markVerified(String email) {
        redisTemplate.opsForValue().set(getKey(email), "true");
    }

    public void deleteVerificationFlag(String email) {
        redisTemplate.delete(getKey(email));
    }
    
    //---------------------------------------------------For Resend purpose ------------------------
    public boolean canResend(String email) {
        return !Boolean.TRUE.equals(redisTemplate.hasKey(RESEND_PREFIX + email.toLowerCase()));
    }

    public void markResent(String email) {
        redisTemplate.opsForValue().set(RESEND_PREFIX + email.toLowerCase(), "1", RESEND_TTL);
    }
	
	private String getKey(String email) {
        return "verify:" + email.toLowerCase();
    }
}
