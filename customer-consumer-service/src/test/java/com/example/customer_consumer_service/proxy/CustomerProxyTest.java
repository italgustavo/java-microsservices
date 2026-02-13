package com.example.customer_consumer_service.proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.customer_consumer_service.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
public class CustomerProxyTest {
    @InjectMocks
    private CustomerProxy customerProxy;

    @Mock
    private RestTemplate restTemplate;

    @Captor
    private ArgumentCaptor<HttpEntity<Customer>> requestEntityCaptor;


    @Test
    public void testSendCustomer_Success() {
        Customer customer = new Customer("Name01", "Street 01", "test01@gmail.com");
        ResponseEntity<String> mockResponse = ResponseEntity.ok("Customer created");

        when(restTemplate.exchange(any(String.class), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenReturn(mockResponse);

        ResponseEntity<String> response = customerProxy.sendCustomer(customer);

        verify(restTemplate, times(1)).exchange(eq("http://localhost:8081/v1/customers"), eq(HttpMethod.POST), requestEntityCaptor.capture(), eq(String.class));
        assertEquals("test01@gmail.com", requestEntityCaptor.getValue().getBody().getEmail());
        assertEquals("Customer created", response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testSendCustomer_ClientError() {
        Customer customer = new Customer("Name01", "Street 01", "test01@gmail.com");

        when(restTemplate.exchange(any(String.class), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenThrow(new RestClientException("Client error"));

        ResponseEntity<String> response = customerProxy.sendCustomer(customer);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Error post customer", response.getBody());
    }

    @Test
    public void testGetCustomerByEmail_Success() {
        String email = "test@gmail.com";
        ResponseEntity<String> expectedResponse = ResponseEntity.ok("{\"email\":\"test@gmail.com\"}");

        when(restTemplate.exchange(any(String.class), eq(HttpMethod.GET), any(HttpEntity.class), eq(String.class)))
                .thenReturn(expectedResponse);

        ResponseEntity<String> response = customerProxy.getCustomerByEmail(email);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("{\"email\":\"test@gmail.com\"}", response.getBody());

        verify(restTemplate, times(1)).exchange(any(String.class), eq(HttpMethod.GET), any(HttpEntity.class), eq(String.class));
    }

    @Test
    public void testGetCustomerByEmail_ClientError() {
        String email = "test@gmail.com";

        when(restTemplate.exchange(any(String.class), eq(HttpMethod.GET), any(HttpEntity.class), eq(String.class)))
                .thenThrow(new RestClientException("Client error"));

        ResponseEntity<String> response = customerProxy.getCustomerByEmail(email);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Error get customer", response.getBody());
    }
}
