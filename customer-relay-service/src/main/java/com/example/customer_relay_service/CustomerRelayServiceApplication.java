package com.example.customer_relay_service;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CustomerRelayServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(CustomerRelayServiceApplication.class, args);
	}

}
