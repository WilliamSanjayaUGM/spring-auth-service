package com.learn.groceries_auth.service;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.WebUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learn.groceries_auth.api.dto.StepUpContext;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OAuthService {
	private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    @Value("${security.session.cookie-name}")
    private String sessionCookieName;

    @Value("${keycloak.auth-server-url}")
    private String keycloakBase;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${app.stepup.callback}")
    private String stepUpCallback;
    
    @Value("${app.oauth2.frontend-origin}")
    private String frontendUri;
    
    
    
    public void stepUp(String reason,HttpServletRequest request, HttpServletResponse response) throws IOException{
    	Cookie sessionCookie = WebUtils.getCookie(request, sessionCookieName);
        if (sessionCookie == null) {
            response.sendRedirect("/error?e=no_session");
            return;
        }

        String sessionId = sessionCookie.getValue();
        String freezeKey = "session:" + sessionId + ":stepup";

        if (!Boolean.TRUE.equals(redis.hasKey(freezeKey))) {
            response.sendRedirect("/error?e=stepup_not_required");
            return;
        }

        /*
         * 1. LOAD SESSION (READ-ONLY, VERSION PINNING)
         */
        String sessionJson = redis.opsForValue().get("session:" + sessionId);
        if (sessionJson == null) {
            response.sendRedirect("/error?e=invalid_session");
            return;
        }

        GatewaySessionRecord session;
        try {
            session = objectMapper.readValue(sessionJson, GatewaySessionRecord.class);
        } catch (Exception ex) {
            response.sendRedirect("/error?e=corrupted_session");
            return;
        }

        /*
         * 2. CREATE STEP-UP CONTEXT
         */
        String state = UUID.randomUUID().toString();

        StepUpContext ctx = new StepUpContext(
                sessionId,
                session.sessionVersion(),
                reason,
                Instant.now()
        );

        redis.opsForValue().set(
                "stepup:" + state,
                objectMapper.writeValueAsString(ctx),
                Duration.ofMinutes(5)
        );
        
        String nonce = UUID.randomUUID().toString();
	    
	    UriComponentsBuilder builder = UriComponentsBuilder
		    		.fromUriString(keycloakBase)
		    		.pathSegment(
                            "realms",
                            realm,
                            "protocol",
                            "openid-connect",
                            "auth"
                    )
		            .queryParam("client_id", clientId)
		            .queryParam("response_type", "code")
		            .queryParam("scope", "openid%20profile")
		            .queryParam("prompt", "login")          // force re-auth
		            .queryParam("acr_values", "urn:mfa")    // force MFA
		            .queryParam("redirect_uri", stepUpCallback)
		            .queryParam("state", state)
		            .queryParam("nonce", nonce);
		            
		String redirect = builder.build(true).toUriString();      
		
		log.info("-----Log redirect stepup {}---",redirect);
	    response.setStatus(HttpServletResponse.SC_SEE_OTHER);
	    response.setHeader(HttpHeaders.LOCATION, redirect);
    }
    
    public void stepUpCallback(String code, String state, HttpServletResponse response) throws IOException {
    	String ctxKey = "stepup:" + state;
        String ctxJson = redis.opsForValue().get(ctxKey);

        if (ctxJson == null) {
            response.sendRedirect("/error?e=invalid_stepup");
            return;
        }

        StepUpContext ctx = objectMapper.readValue(ctxJson, StepUpContext.class);

        String sessionId = ctx.sessionId();
        int sessionVersion = ctx.sessionVersion(); // MUST be in StepUpContext

        String freezeKey   = "session:" + sessionId + ":stepup";
        String resolvedKey = "session:" + sessionId + ":stepup:resolved";

        redis.opsForValue().set(
                resolvedKey,
                String.valueOf(sessionVersion),
                Duration.ofHours(12)   // banking policy window
        );

        redis.delete(List.of(
                freezeKey,
                ctxKey
        ));

        response.setStatus(HttpServletResponse.SC_SEE_OTHER);
        response.setHeader(HttpHeaders.LOCATION, frontendUri +"/auth/step-up/success");
    }
    
    public record GatewaySessionRecord(
            String token,
            String userId,
            String ip,
            String uaHash,
            int sessionVersion,
            DeviceFingerprint deviceFingerprint,
            Instant issuedAt,
            Instant lastSeenAt
    ) {}

    public record DeviceFingerprint(
            String deviceId,
            String uaHash,
            String platform,
            String appVersion
    ) {} 
}
