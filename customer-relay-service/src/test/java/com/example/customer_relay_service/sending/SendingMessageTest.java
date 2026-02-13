package com.example.customer_relay_service.sending;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import com.example.customer_relay_service.model.Customer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;

@ExtendWith(MockitoExtension.class)
public class SendingMessageTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private SendingMessage sendingMessage;

    @Value("${spring.rabbitmq.exchange}")
    private String exchange;

    @Value("${spring.rabbitmq.routingkey}")
    private String routingKey ;

    private Customer customer = new Customer("name01", "test01@gmail.com", "street 01");

    @Test
    public void testSendMessagesSuccess() {

        String result = sendingMessage.sendMessages(customer);

        verify(rabbitTemplate).convertAndSend(exchange, routingKey, customer);
        assertEquals("Message sent successfully", result);
    }


    @Test
    public void testSendMessagesFailure() {

        doThrow(new RuntimeException("Rabbit error")).when(rabbitTemplate).convertAndSend(exchange, routingKey, customer);

        String result = sendingMessage.sendMessages(customer);

        assertEquals("java.lang.RuntimeException: Rabbit errorError sending messages", result);
    }
}
