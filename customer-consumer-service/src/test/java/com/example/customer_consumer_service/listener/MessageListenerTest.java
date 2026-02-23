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

    @Test
    public void testReceiveMessage_CustomerDoesNotExist() throws Exception {
        //Arrange
        final Customer customer = new Customer();
        customer.setEmail("test@gmail.com");
        final Message message = new Message(convertToMessage(customer).getBody());

        //Act
        when(customerService.checkEmailExists(customer)).thenReturn(false);
        messageListener.receiveMessage(message);

        //Assert
        verify(customerService, times(1)).checkEmailExists(customer);
    }

    @Test
    public void testReceiveMessage_CustomerExists() throws Exception {
        //Arrange
        final Customer customer = new Customer("Name01", "Street01", "test@example.com");
        final Message message = new Message(convertToMessage(customer).getBody());

        //Act
        when(customerService.checkEmailExists(customer)).thenReturn(true);
        messageListener.receiveMessage(message);

        //Assert
        verify(customerService, times(1)).checkEmailExists(customer);
    }

    @Test
    public void testReceiveMessage_ConversionError() throws Exception {
        //Arrange
        final Message message = new Message("invalid".getBytes());

        //Act
        messageListener.receiveMessage(message);

        //Assert
        verify(customerService, never()).checkEmailExists(any());
        verify(customerProxy, never()).sendCustomer(any());
    }

    public Message convertToMessage(Customer customer) throws Exception {
        final ObjectMapper objectMapper = new ObjectMapper();
        final byte[] messageBody = objectMapper.writeValueAsBytes(customer);

        MessageProperties messageProperties = new MessageProperties();
        messageProperties.setContentType(MessageProperties.CONTENT_TYPE_JSON);

        return new Message(messageBody, messageProperties);
    }
}
