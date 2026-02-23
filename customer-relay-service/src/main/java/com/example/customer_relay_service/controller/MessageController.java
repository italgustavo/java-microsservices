package com.example.customer_relay_service.controller;

import com.example.customer_relay_service.model.Customer;
import com.example.customer_relay_service.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MessageController {

    @Autowired
    private MessageService messageService;

    @PostMapping("/v1/customers")
    public String sendMessages(@RequestBody final List<Customer> customers){
        if(!customers.isEmpty()){
            return messageService.postMessage(customers);
        }
            return ResponseEntity.notFound().toString();
    }
}