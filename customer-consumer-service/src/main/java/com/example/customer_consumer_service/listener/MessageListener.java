package com.example.customer_consumer_service.listener;

import com.example.customer_consumer_service.model.Customer;
import com.example.customer_consumer_service.proxy.CustomerProxy;
import com.example.customer_consumer_service.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class MessageListener {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private CustomerProxy customerProxy;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @RabbitListener(queues = "${spring.rabbitmq.queue}")
    public void receiveMessage(final Message message){

        try{
            final Customer customer = objectMapper.readValue(message.getBody(), Customer.class);

            if(!customerService.checkEmailExists(customer)) {
                customerProxy.sendCustomer(customer);
            }

        } catch (Exception e) {
            System.err.println("Error while converting message: " + e.getMessage());
        }

    }
}
