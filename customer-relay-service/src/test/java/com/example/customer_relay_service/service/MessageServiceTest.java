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

        Customer customer = new Customer("name01", "test01@gmail.com", "Street 01");
        when(sendingMessages.sendMessages(customer)).thenReturn("Message sent successfully");

        String result = messageService.postMessage(List.of(customer));

        assertEquals("Message sent successfully", result);
        verify(sendingMessages, times(1)).sendMessages(customer);
    }

    @Test
    public void testPostMessage_Error() {
        Customer customer = new Customer("name01", "test01@gmail.com", "Street 01");
        when(sendingMessages.sendMessages(customer)).thenReturn("Error post message");

        String result = messageService.postMessage(List.of(customer));

        assertEquals("Error post message", result);
        verify(sendingMessages, times(1)).sendMessages(customer);
    }

    @Test
    public void testPostMessage_EmptyList() {
        String result = messageService.postMessage(List.of());

        assertEquals("Error post message", result);
        verify(sendingMessages, times(0)).sendMessages(any());
    }
}
