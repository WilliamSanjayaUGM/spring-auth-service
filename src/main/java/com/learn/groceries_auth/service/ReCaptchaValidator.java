package com.learn.groceries_auth.service;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
//import org.springframework.web.reactive.function.BodyInserters;
//import org.springframework.web.reactive.function.client.WebClient;

import com.learn.groceries_auth.api.dto.ReCaptchaRequest;
import com.learn.groceries_auth.api.dto.ReCaptchaResponse;

import lombok.RequiredArgsConstructor;

//@Service
//@RequiredArgsConstructor
//public class ReCaptchaValidator {
//	
//	@Value("${recaptcha.secret-key}")
//	private String secretKey;
//	
//	private static final String USED_CAPTCHA_PREFIX="USED_CAPTHA:";
//	
//	private final WebClient webClient=WebClient.builder()
//			.baseUrl("https://www.google.com")
//			.build();
//	
//	//Prevent captcha replay attack using redis (with TTL)
//	private final StringRedisTemplate redisTemplate;
//	
//	public boolean isValid(String token, String clientIp) {
//		String redisKey=USED_CAPTCHA_PREFIX+token;
//		//1. Check if token was already used
//		Boolean alreadyUsed=redisTemplate.hasKey(redisKey);
//		if (Boolean.TRUE.equals(alreadyUsed)) {
//			return false; // token has been used → reject
//		}
//		//2. Validate captcha google
//		ReCaptchaRequest body= new ReCaptchaRequest(secretKey, token, clientIp);
//		
//		ReCaptchaResponse response = webClient.post().uri("/recaptcha/api/siteverify")
//				.contentType(MediaType.APPLICATION_FORM_URLENCODED)
//				.body(BodyInserters.fromFormData("secret", body.secret())
//						.with("response", body.response())
//						.with("remoteip", body.remoteIp()))
//				.retrieve()
//				.bodyToMono(ReCaptchaResponse.class)
//				.block();
//		
//		boolean isValid=response !=null && response.success() && response.score() >=0.5;
//		
//		//3. If valid, store token in Redis with TTL (5 minutes)
//		if (isValid) {
//			redisTemplate.opsForValue().set(redisKey, "1", Duration.ofMinutes(5));
//		}
//		
//		return isValid;
//	}
//}
