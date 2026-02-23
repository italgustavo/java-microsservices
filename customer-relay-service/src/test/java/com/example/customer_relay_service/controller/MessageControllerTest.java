package com.example.customer_relay_service.controller;

import com.example.customer_relay_service.model.Customer;
import com.example.customer_relay_service.service.MessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@ExtendWith(MockitoExtension.class)
public class MessageControllerTest {

    private MockMvc mockMvc;

    @Mock
    private MessageService messageService;

    @InjectMocks
    private MessageController messageController;

    @BeforeEach
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(messageController).build();
    }

    @Test
    public void testSendMessages_Success() throws Exception {
        //Arrange
        final List<Customer> customers = Arrays.asList(new Customer("name01", "test01@gmail.com", "Street 01"),
                new Customer("name02", "test02@gmail.com", "Street 02"));

        //Act
        when(messageService.postMessage(customers)).thenReturn("Messages sent successfully");

        mockMvc.perform(post("/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"name\":\"name01\", \"email\":\"test01@gmail.com\", \"address\":\"Street 01\"}, " +
                                "{\"name\":\"name02\", \"email\":\"test02@gmail.com\", \"address\":\"Street 02\"}]"))
                .andExpect(status().isOk())
                .andExpect(content().string("Messages sent successfully"));

        //Assert
        verify(messageService).postMessage(customers);
    }

    @Test
    public void testSendMessages_NoCustomers() throws Exception {
        //Arrange
        final List<Customer> customers = List.of();

        //Act
        when(messageService.postMessage(customers)).thenReturn("Error sending messages");

        mockMvc.perform(post("/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isOk())
                .andExpect(content().string("Error sending messages"));

        //Assert
        verify(messageService).postMessage(customers);
    }

}