package com.learn.groceries_auth.api.dto;

import java.io.Serializable;
import java.time.Instant;

public class ActiveUser implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -8727944860635988023L;
	private String userId;  //userId = email
	private String username;
	private Instant loginTime;
	
	public ActiveUser() {}
	
	public ActiveUser(String userId, String username, Instant loginTime) {
		this.userId=userId;
		this.username=username;
		this.loginTime=loginTime;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public Instant getLoginTime() {
		return loginTime;
	}

	public void setLoginTime(Instant loginTime) {
		this.loginTime = loginTime;
	}
}
