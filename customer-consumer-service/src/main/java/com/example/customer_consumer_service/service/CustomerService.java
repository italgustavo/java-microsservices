package com.example.customer_consumer_service.service;

import com.example.customer_consumer_service.model.Customer;
import com.example.customer_consumer_service.proxy.CustomerProxy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;


@Service
public class CustomerService {

    @Autowired
    private CustomerProxy customerProxy;

    public boolean checkEmailExists(final Customer customer) {
        final ResponseEntity<String> response = customerProxy.getCustomerByEmail(customer.getEmail());
        return response.getStatusCode() == HttpStatus.OK && response.hasBody();
    }
}
