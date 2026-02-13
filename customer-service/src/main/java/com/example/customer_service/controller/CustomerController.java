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
            @RequestParam(required = false) String id,
            @RequestParam(required = false) String email,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        if (id != null) {
            Customer customer = customerService.getCustomerById(id);
            return customer != null ? ResponseEntity.ok(customer) : ResponseEntity.notFound().build();
        }

        if (email != null) {
            Customer customer = customerService.getCustomerByEmail(email);
            return customer != null ? ResponseEntity.ok(customer) : ResponseEntity.notFound().build();
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Customer> customers = customerService.getCustomer(pageable);
        return ResponseEntity.ok(customers);
    }

    @PostMapping ("/customers")
    public ResponseEntity<Customer> saveCustomer(@RequestBody Customer customer) {
        return ResponseEntity.ok(customerService.saveCustomer(customer));
    }

    @PutMapping("/customers/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable String id, @RequestBody Customer customer){
        customer.setId(id);
        return ResponseEntity.ok().body(customerService.updateCustomer(customer));
    }

    @DeleteMapping("/customers/{id}")
    public HttpStatus deleteCustomer(@PathVariable String id){
        customerService.deleteCustomerById(id);
        return HttpStatus.OK;
    }
}
