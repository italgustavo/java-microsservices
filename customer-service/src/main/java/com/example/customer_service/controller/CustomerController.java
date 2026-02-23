package com.example.customer_service.controller;

import com.example.customer_service.model.Customer;
import com.example.customer_service.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping("/customers")
    public ResponseEntity<?> getCustomers(
            @RequestParam(required = false) final String id,
            @RequestParam(required = false) final String email,
            @RequestParam(defaultValue = "0") final int page,
            @RequestParam(defaultValue = "10") final int size) {

        if (!id.isEmpty()) {
            final Customer customer = customerService.getCustomerById(id);
            return customer != null ? ResponseEntity.ok(customer) : ResponseEntity.notFound().build();
        }

        if (!email.isEmpty()) {
            final Customer customer = customerService.getCustomerByEmail(email);
            return customer != null ? ResponseEntity.ok(customer) : ResponseEntity.notFound().build();
        }

        final Pageable pageable = PageRequest.of(page, size);
        final Page<Customer> customers = customerService.getCustomer(pageable);
        return ResponseEntity.ok(customers);
    }

    @PostMapping ("/customers")
    public ResponseEntity<Customer> saveCustomer( final Customer customer) {

        if(customer != null) {
            return ResponseEntity.ok(customerService.saveCustomer(customer));
        }

        return  ResponseEntity.notFound().build();
    }

    @PutMapping("/customers/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable final String id, @RequestBody final Customer customer){
        if(id != null || customer != null){
            customer.setId(id);
            return ResponseEntity.ok().body(customerService.updateCustomer(customer));
        }

        return ResponseEntity.notFound().build();

    }

    @DeleteMapping("/customers/{id}")
    public HttpStatus deleteCustomer(@PathVariable final String id){
        if(id != null){
            customerService.deleteCustomerById(id);
            return HttpStatus.OK;
        }
            return HttpStatus.NOT_FOUND;
    }
}
