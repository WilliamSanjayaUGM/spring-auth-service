package com.learn.groceries_auth.api.dto;

import java.io.Serializable;

//for RabbitMQ, Serializable is mandatory
public class EmailNotif implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = -8980300896351562857L;
	private String to;
	private String usernameTo;
	private String cc;
	private String bcc;
	private String modulName;
	private int emailTypeId;
	private String subject;
	private String externalLink;
	private String customContent;
	public String getTo() {
		return to;
	}
	public void setTo(String to) {
		this.to = to;
	}
	public String getUsernameTo() {
		return usernameTo;
	}
	public void setUsernameTo(String usernameTo) {
		this.usernameTo = usernameTo;
	}
	public String getCc() {
		return cc;
	}
	public void setCc(String cc) {
		this.cc = cc;
	}
	public String getBcc() {
		return bcc;
	}
	public void setBcc(String bcc) {
		this.bcc = bcc;
	}
	public String getModulName() {
		return modulName;
	}
	public void setModulName(String modulName) {
		this.modulName = modulName;
	}
	public int getEmailTypeId() {
		return emailTypeId;
	}
	public void setEmailTypeId(int emailTypeId) {
		this.emailTypeId = emailTypeId;
	}
	public String getSubject() {
		return subject;
	}
	public void setSubject(String subject) {
		this.subject = subject;
	}
	public String getExternalLink() {
		return externalLink;
	}
	public void setExternalLink(String externalLink) {
		this.externalLink = externalLink;
	}
	public String getCustomContent() {
		return customContent;
	}
	public void setCustomContent(String customContent) {
		this.customContent = customContent;
	}
}
