package com.learn.groceries_auth.service;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.learn.groceries_auth.api.dto.UserLdap;
import com.learn.groceries_auth.config.LdapConfig;
import com.unboundid.ldap.sdk.DN;
import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.Filter;
import com.unboundid.ldap.sdk.LDAPConnectionPool;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.Modification;
import com.unboundid.ldap.sdk.ModificationType;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.SearchResult;
import com.unboundid.ldap.sdk.SearchResultEntry;
import com.unboundid.ldap.sdk.SearchScope;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LdapUserService {
	private final Logger LOGGER=LoggerFactory.getLogger(LdapUserService.class);
	
	private final LdapConfig config;
	
	public void registerUser(String email, String password, String username) throws LDAPException{
		LDAPConnectionPool pool = config.getPool();
		//Check email & username already exist
		Filter emailFilter=Filter.createEqualityFilter("mail", email);
		Filter usernameFilter=Filter.createEqualityFilter("uid", username);
		SearchResult searchEmail=pool.search(config.getBase(),SearchScope.SUB,emailFilter);
		if (!searchEmail.getSearchEntries().isEmpty()) {
			throw new LDAPException(ResultCode.ENTRY_ALREADY_EXISTS, "Email is already registered.");
	    }
		
		SearchResult searchUserName=pool.search(config.getBase(),SearchScope.SUB,usernameFilter);
		if (!searchUserName.getSearchEntries().isEmpty()) {
	        throw new LDAPException(ResultCode.ENTRY_ALREADY_EXISTS, "Username is already registered.");
	    }
		
		//Construct DN
		DN dn = new DN("uid=" + username + ",ou=people," + config.getBase());
		Entry entry=new Entry(dn.toString());
		
		entry.addAttribute("objectClass","inetOrgPerson");
		entry.addAttribute("uid",username);
		entry.addAttribute("mail",email);
		entry.addAttribute("cn",username);
		entry.addAttribute("sn",username);
//		entry.addAttribute("userPassword", "{bcrypt}"+ password); // encoded
		entry.addAttribute("userPassword", password);
		entry.addAttribute("employeeType", "EMAIL_VERIFIED_FALSE");
		
		LDAPResult result=pool.add(entry);
		if (result.getResultCode() != ResultCode.SUCCESS) {
			LOGGER.error("LDAP add failed message{} | code {}", result.getResultString(), result.getResultCode());
            throw new LDAPException(result.getResultCode(), "LDAP add failed");
        }
	}
	
	public Optional<UserLdap> findUnverifiedByEmail(String email){
		try {
			Filter filter = Filter.createANDFilter(
		            Filter.createEqualityFilter("mail", email),
		            Filter.createEqualityFilter("employeeType", "EMAIL_VERIFIED_FALSE")
		        );
			SearchResult result = config.getPool().search(config.getBase(), SearchScope.SUB, filter);

	        if (result.getEntryCount() == 0) {
	            return Optional.empty();
	        }

	        SearchResultEntry entry = result.getSearchEntries().get(0);
	        return Optional.of(new UserLdap(
	                entry.getAttributeValue("uid"),
	                entry.getAttributeValue("mail"),
	                entry.getAttributeValue("cn"),
	                false
	            ));

	    } catch (LDAPException e) {
	    	LOGGER.error("LDAP error while searching unverified user", e);
	        return Optional.empty();
	    }
	}
	
	public void markEmailAsVerified(String email) throws LDAPException {
		Filter filter = Filter.createEqualityFilter("mail", email);
	    SearchResult result = config.getPool().search(config.getBase(), SearchScope.SUB, filter);

	    if (result.getEntryCount() == 0) {
	        throw new LDAPException(ResultCode.NO_RESULTS_RETURNED, "User not found");
	    }

	    SearchResultEntry entry = result.getSearchEntries().get(0);
	    DN dn = entry.getParsedDN();

	    Modification mod = new Modification(ModificationType.REPLACE, "employeeType", "EMAIL_VERIFIED_TRUE");
	    LDAPResult modifyResult = config.getPool().modify(dn.toString(), mod);

	    if (modifyResult.getResultCode() != ResultCode.SUCCESS) {
	        throw new LDAPException(modifyResult.getResultCode(), "Failed to update employeeType EMAIL_VERIFIED");
	    }
	}
}
