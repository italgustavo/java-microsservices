package com.example.customer_relay_service.service;

import com.example.customer_relay_service.model.Customer;
import com.example.customer_relay_service.sending.SendingMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageService {

    @Autowired
    private SendingMessage sendingMessages;

    public String postMessage(final List<Customer> customers){
        for (final Customer customer : customers){
            return sendingMessages.sendMessages(customer);
        }
        return "Error post message";
    }
}


