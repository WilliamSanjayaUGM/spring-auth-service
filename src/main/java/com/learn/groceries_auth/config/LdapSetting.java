package com.learn.groceries_auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;
import lombok.Setter;

@Configuration
@ConfigurationProperties(prefix = "spring.ldap")
@Getter
@Setter
public class LdapSetting {
	private String urls;
	private String host;
	private int port;
    private String username;
    private String password;
    private String base;
}
