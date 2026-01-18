package com.learn.groceries_auth.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
	public static final String EXCHANGE = "account.events.exchange";
    public static final String ROUTING_KEY = "account.created";
    
    @Bean
    public TopicExchange exchange() {
    	return new TopicExchange(EXCHANGE);
    }
    
    //Below json message converter is mandatory to send messages using rabbitMQ
    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
