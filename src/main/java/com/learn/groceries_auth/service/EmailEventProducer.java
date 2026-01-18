package com.learn.groceries_auth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.learn.groceries_auth.api.dto.EmailNotif;
import com.learn.groceries_auth.config.RabbitConfig;

@Service
public class EmailEventProducer {
	private final Logger LOGGER=LoggerFactory.getLogger(EmailEventProducer.class);
	private final RabbitTemplate rabbitTemplate;
	
	public EmailEventProducer(RabbitTemplate rabbitTemplate) {
		this.rabbitTemplate=rabbitTemplate;
	}
	
	public void sendSignupEvent(String authToken,String email, String name) {
		try {
			EmailNotif notif=createEmail(authToken, email, name);
			LOGGER.info("rabbitTemplate produce event: "+name);
			rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY,notif);
		}catch(Exception e) {
			LOGGER.error("error signup event producer: "+e.getMessage());
		}
	}
	
	public EmailNotif createEmail(String authToken,String email, String name) {
		EmailNotif notif=new EmailNotif();
		notif.setTo(email);
		notif.setUsernameTo(name);
		notif.setEmailTypeId(1);
		notif.setSubject("Verification Email");
		notif.setModulName("Sign Up");
		notif.setExternalLink("http://localhost:8080/v1/auth/signing?userSignin="+authToken);
		return notif;
	}
}
