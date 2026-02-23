package com.example.customer_service.service;

import com.example.customer_service.model.Customer;
import com.example.customer_service.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public Page<Customer> getCustomer(final Pageable pageable) {
        return customerRepository.findAll(pageable);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(final String id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No customer by ID: " + id));
    }

    public Customer getCustomerByEmail(final String email){
        return customerRepository.findByEmail(email);
    }

    public Customer saveCustomer(final Customer customer) {
        return customerRepository.save(customer);
    }

    public Customer updateCustomer(Customer customer) {
        final Optional<Customer> customerDb = customerRepository.findById(customer.getId());

        if(customerDb.isPresent()) {
           final Customer customerUpdate = customerDb.get();

            customerUpdate.setId(customer.getId());
            customerUpdate.setName(customer.getName());
            customerUpdate.setAddress(customer.getAddress());
            customerRepository.save(customerUpdate);
            return customerUpdate;
        }
        else {
            throw new RuntimeException("Customer not found with id : " + customer.getId());
        }
    }

    public void deleteCustomerById(final String productId) {
        final Optional<Customer> customerDb = customerRepository.findById(productId);

        if(customerDb.isPresent()) {
            customerRepository.delete(customerDb.get());
        }else {
            throw new RuntimeException("Customer not found with id : " + productId);
        }
    }
}
