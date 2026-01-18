package com.learn.groceries_auth.config;

import javax.naming.directory.DirContext;

import org.springframework.boot.CommandLineRunner;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.stereotype.Component;

/* Dummy class for test LDAP connection
@Component
public class LdapConnectionTest implements CommandLineRunner{

	@Override
	public void run(String... args) throws Exception {
		LdapContextSource contextSource = new LdapContextSource();
        contextSource.setUrl("ldap://localhost:10389");
        contextSource.setBase("dc=example,dc=com");
        contextSource.setUserDn("cn=admin,dc=example,dc=com");
        contextSource.setPassword("admin");
        contextSource.afterPropertiesSet();

        DirContext ctx = contextSource.getReadOnlyContext();
        System.out.println("Successfully connected to LDAP!");
        ctx.close();
	}

}
*/
