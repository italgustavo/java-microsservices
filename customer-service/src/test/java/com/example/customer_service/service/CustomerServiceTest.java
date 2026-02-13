package com.example.customer_service.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import com.example.customer_service.model.Customer;
import com.example.customer_service.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {

    @InjectMocks
    private CustomerService customerService;

    @Mock
    private CustomerRepository customerRepository;

    private Customer customer;

    @BeforeEach
    public void setUp() {
        customer = new Customer("1", "Name 01", "Street 01", "test01@gmail.com");
    }

    @Test
    public void testGetCustomer_Success() {
        Pageable pageable = Pageable.unpaged();
        Page<Customer> customerPage = new PageImpl<>(Arrays.asList(customer));

        when(customerRepository.findAll(pageable)).thenReturn(customerPage);

        Page<Customer> result = customerService.getCustomer(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Name 01", result.getContent().get(0).getName());
        verify(customerRepository, times(1)).findAll(pageable);
    }

    @Test
    public void testGetAllCustomers_Success() {
        when(customerRepository.findAll()).thenReturn(Arrays.asList(customer));

        List<Customer> result = customerService.getAllCustomers();

        assertEquals(1, result.size());
        assertEquals("Name 01", result.get(0).getName());
        verify(customerRepository, times(1)).findAll();
    }

    @Test
    public void testGetCustomerById_Success() {
        when(customerRepository.findById("1")).thenReturn(Optional.of(customer));

        Customer result = customerService.getCustomerById("1");

        assertNotNull(result);
        assertEquals("Name 01", result.getName());
        verify(customerRepository, times(1)).findById("1");
    }

    @Test
    public void testGetCustomerById_NotFound() {
        when(customerRepository.findById("1")).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            customerService.getCustomerById("1");
        });

        assertEquals("No customer by ID: 1", exception.getMessage());
        verify(customerRepository, times(1)).findById("1");
    }

    @Test
    public void testGetCustomerByEmail_Success() {
        when(customerRepository.findByEmail("test01@gmail.com")).thenReturn(customer);

        Customer result = customerService.getCustomerByEmail("test01@gmail.com");

        assertNotNull(result);
        assertEquals("Name 01", result.getName());
        verify(customerRepository, times(1)).findByEmail("test01@gmail.com");
    }

    @Test
    public void testSaveCustomer_Success() {
        when(customerRepository.save(customer)).thenReturn(customer);

        Customer result = customerService.saveCustomer(customer);

        assertNotNull(result);
        assertEquals("Name 01", result.getName());
        verify(customerRepository, times(1)).save(customer);
    }

    @Test
    public void testUpdateCustomer_Success() {
        when(customerRepository.findById("1")).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        Customer updatedCustomer = new Customer("1", "Name 01 Updated", "test01@gmail.com", "456 Elm St");
        Customer result = customerService.updateCustomer(updatedCustomer);

        assertNotNull(result);
        assertEquals("Name 01 Updated", result.getName());
        verify(customerRepository, times(1)).findById("1");
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    public void testUpdateCustomer_NotFound() {
        when(customerRepository.findById("1")).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            customerService.updateCustomer(customer);
        });

        assertEquals("Customer not found with id : 1", exception.getMessage());
        verify(customerRepository, times(1)).findById("1");
    }

    @Test
    public void testDeleteCustomerById_Success() {
        when(customerRepository.findById("1")).thenReturn(Optional.of(customer));
        doNothing().when(customerRepository).delete(customer);

        assertDoesNotThrow(() -> {
            customerService.deleteCustomerById("1");
        });

        verify(customerRepository, times(1)).findById("1");
        verify(customerRepository, times(1)).delete(customer);
    }

    @Test
    public void testDeleteCustomerById_NotFound() {
        when(customerRepository.findById("1")).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            customerService.deleteCustomerById("1");
        });

        assertEquals("Customer not found with id : 1", exception.getMessage());
        verify(customerRepository, times(1)).findById("1");
    }
}