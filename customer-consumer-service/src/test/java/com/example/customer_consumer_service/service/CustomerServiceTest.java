package com.example.customer_consumer_service.service;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import com.example.customer_consumer_service.model.Customer;
import com.example.customer_consumer_service.proxy.CustomerProxy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {
    private final static String EMAIL = "test@gmail.com";

    @InjectMocks
    private CustomerService customerService;

    @Mock
    private CustomerProxy customerProxy;


    @Test
    public void testCheckEmailExists_Sucess() {
        //Arrange
        final Customer customer = new Customer();
        customer.setEmail(EMAIL);
        final ResponseEntity<String> mockResponse = ResponseEntity.ok("Customer found");

        //Act
        when(customerProxy.getCustomerByEmail(customer.getEmail())).thenReturn(mockResponse);

        //Assert
        boolean exists = customerService.checkEmailExists(customer);

        assertTrue(exists);
        verify(customerProxy).getCustomerByEmail(customer.getEmail());
    }

    @Test
    public void testCheckEmailExists_EmailDoesNotExist() {
        //Arrange
        final Customer customer = new Customer();
        customer.setEmail(EMAIL);

        final ResponseEntity<String> mockResponse = ResponseEntity.ok().build();

        //Act
        when(customerProxy.getCustomerByEmail(customer.getEmail())).thenReturn(mockResponse);

        //Assert
        boolean exists = customerService.checkEmailExists(customer);

        assertFalse(exists);
        verify(customerProxy).getCustomerByEmail(customer.getEmail());
    }

    @Test
    public void testCheckEmailExists_ErrorResponse() {
        //Arrange
        final Customer customer = new Customer();
        customer.setEmail(EMAIL);
        final ResponseEntity<String> mockResponse = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();

        //Act
        when(customerProxy.getCustomerByEmail(customer.getEmail())).thenReturn(mockResponse);

        //Assert
        boolean exists = customerService.checkEmailExists(customer);

        assertFalse(exists);
        verify(customerProxy).getCustomerByEmail(customer.getEmail());
    }
}
