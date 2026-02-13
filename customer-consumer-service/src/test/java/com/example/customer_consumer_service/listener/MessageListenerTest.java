package com.example.customer_consumer_service.listener;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.customer_consumer_service.model.Customer;
import com.example.customer_consumer_service.proxy.CustomerProxy;
import com.example.customer_consumer_service.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

@ExtendWith(MockitoExtension.class)
public class MessageListenerTest {
    @InjectMocks
    private MessageListener messageListener;

    @Mock
    private CustomerService customerService;

    @Mock
    private CustomerProxy customerProxy;

    @Mock
    private ObjectMapper objectMapper;

    @Test
    public void testReceiveMessage_CustomerDoesNotExist() throws Exception {

        Customer customer = new Customer();
        customer.setEmail("test@gmail.com");

        Message message = new Message(convertToMessage(customer).getBody());

        when(customerService.checkEmailExists(customer)).thenReturn(false);

        messageListener.receiveMessage(message);

        verify(customerService, times(1)).checkEmailExists(customer);
    }

    @Test
    public void testReceiveMessage_CustomerExists() throws Exception {

        Customer customer = new Customer("Name01", "Street01", "test@example.com");
        Message message = new Message(convertToMessage(customer).getBody());

        when(objectMapper.readValue(message.getBody(), Customer.class)).thenReturn(customer);
        when(customerService.checkEmailExists(customer)).thenReturn(true);

        messageListener.receiveMessage(message);

        verify(customerService, times(1)).checkEmailExists(customer);
    }

    @Test
    public void testReceiveMessage_ConversionError() throws Exception {
        Message message = new Message("invalid".getBytes());

        when(objectMapper.readValue(message.getBody(), Customer.class)).thenThrow(new RuntimeException("Conversion error"));

        messageListener.receiveMessage(message);

        verify(customerService, never()).checkEmailExists(any());
        verify(customerProxy, never()).sendCustomer(any());
    }

    public Message convertToMessage(Customer customer) throws Exception {
        final ObjectMapper objectMapper = new ObjectMapper();
        byte[] messageBody = objectMapper.writeValueAsBytes(customer);

        MessageProperties messageProperties = new MessageProperties();
        messageProperties.setContentType(MessageProperties.CONTENT_TYPE_JSON);

        return new Message(messageBody, messageProperties);
    }
}
