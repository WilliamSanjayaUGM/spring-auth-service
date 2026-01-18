package com.learn.groceries_auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPConnectionPool;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class LdapConfig {
	
	private final LdapSetting settings;
	
	private LDAPConnectionPool pool;
	
	@PostConstruct
    public void init() throws Exception {
        var conn = new LDAPConnection(settings.getHost(), settings.getPort(), settings.getUsername(), settings.getPassword());
        this.pool = new LDAPConnectionPool(conn, 5);
    }
	
	@PreDestroy
    public void destroy() {
        pool.close();
    }
	
	@Bean
    public LDAPConnectionPool ldapPool() {
        return this.pool;
    }
	
	public String getBase() {
        return settings.getBase();
    }

    public LDAPConnectionPool getPool() {
        return pool;
    }
}
