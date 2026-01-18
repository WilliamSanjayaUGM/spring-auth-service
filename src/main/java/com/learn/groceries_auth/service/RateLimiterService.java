package com.learn.groceries_auth.service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.stereotype.Service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.redis.lettuce.cas.LettuceBasedProxyManager;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RateLimiterService {
	private final LettuceBasedProxyManager proxyManager;
	
	public boolean isAllowed(String ipAddress) {
        BucketConfiguration config = BucketConfiguration.builder()
                .addLimit(Bandwidth.simple(5, Duration.ofMinutes(1))) // 5 requests per minute
                .build();

        Bucket bucket = proxyManager.builder()
                .build(ipAddress.getBytes(StandardCharsets.UTF_8), config);

        return bucket.tryConsume(1);
    }
}
