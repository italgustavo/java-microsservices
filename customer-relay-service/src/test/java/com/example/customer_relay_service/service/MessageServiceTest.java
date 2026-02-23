package com.example.customer_relay_service.service;

import com.example.customer_relay_service.model.Customer;
import com.example.customer_relay_service.sending.SendingMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MessageServiceTest {
    @InjectMocks
    private MessageService messageService;

    @Mock
    private SendingMessage sendingMessages;

    @Test
    public void testPostMessage_Success() {
        //Arrange
        final Customer customer = new Customer("name01", "test01@gmail.com", "Street 01");
        final String result = messageService.postMessage(List.of(customer));

        //Act
        when(sendingMessages.sendMessages(customer)).thenReturn("Message sent successfully");

        //Assert
        assertEquals("Message sent successfully", result);
        verify(sendingMessages).sendMessages(customer);
    }

    @Test
    public void testPostMessage_Error() {
        //Arrange
        final Customer customer = new Customer("name01", "test01@gmail.com", "Street 01");
        final String result = messageService.postMessage(List.of(customer));

        //Act
        when(sendingMessages.sendMessages(customer)).thenReturn("Error post message");

        //Assert
        assertEquals("Error post message", result);
        verify(sendingMessages).sendMessages(customer);
    }

    @Test
    public void testPostMessage_EmptyList() {
        //Arrange & Act
        final String result = messageService.postMessage(List.of());

        //Assert
        assertEquals("Error post message", result);
        verify(sendingMessages, times(0)).sendMessages(any());
    }
}
