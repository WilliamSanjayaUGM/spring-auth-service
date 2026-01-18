package com.learn.groceries_auth.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

@Data
@Configuration
@ConfigurationProperties(prefix = "security.service-signing")
public class ServiceSigningProperties {
	private String serviceId;
    private String activeKeyId;
    private Map<String, String> keys = new HashMap<>();

    public String getActiveKey() {
        String key = keys.get(activeKeyId);
        if (key == null || key.isBlank()) {
            throw new IllegalStateException(
                "Missing active signing key: " + activeKeyId
            );
        }
        return key;
    }
}
