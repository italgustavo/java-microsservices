package com.example.customer_relay_service.sending;

import com.example.customer_relay_service.model.Customer;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SendingMessage {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Value("${spring.rabbitmq.exchange}")
    private String exchange;

    @Value("${spring.rabbitmq.routingkey}")
    private String routingKey;

    public String sendMessages(final Customer customer){
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, customer);
            return "Message sent successfully";
        } catch(Exception e){
            return e + "Error sending messages";
        }
    }
}
