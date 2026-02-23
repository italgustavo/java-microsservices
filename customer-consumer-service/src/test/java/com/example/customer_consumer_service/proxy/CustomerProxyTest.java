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
    private final static String URI = "http://localhost:8081/v1/customers";
    private final static String EMAIL = "test@gmail.com";
    private final static String NAME = "Name01";
    private final static String STREET = "Street 01";

    @InjectMocks
    private CustomerProxy customerProxy;

    @Mock
    private RestTemplate restTemplate;

    @Captor
    private ArgumentCaptor<HttpEntity<Customer>> requestEntityCaptor;


    @Test
    public void testSendCustomer_Success() {
        //Assert
        final Customer customer = new Customer(NAME, STREET, EMAIL);
        final ResponseEntity<String> mockResponse = ResponseEntity.ok("Customer created");

        //Act
        when(restTemplate.exchange(any(String.class), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenReturn(mockResponse);

        //Assert
        final ResponseEntity<String> response = customerProxy.sendCustomer(customer);

        verify(restTemplate).exchange(eq(URI), eq(HttpMethod.POST), requestEntityCaptor.capture(), eq(String.class));
        assertEquals(EMAIL, requestEntityCaptor.getValue().getBody().getEmail());
        assertEquals("Customer created", response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testSendCustomer_ClientError() {
        //Arrange
        final Customer customer = new Customer(NAME, STREET, EMAIL);

        //Act
        when(restTemplate.exchange(any(String.class), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenThrow(new RestClientException("Client error"));

        //Assert
        final ResponseEntity<String> response = customerProxy.sendCustomer(customer);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Error post customer", response.getBody());
    }

    @Test
    public void testGetCustomerByEmail_Success() {
        //Arrange
        final ResponseEntity<String> expectedResponse = ResponseEntity.ok("{\"email\":\"test@gmail.com\"}");

        //Act
        when(restTemplate.exchange(any(String.class), eq(HttpMethod.GET), any(HttpEntity.class), eq(String.class)))
                .thenReturn(expectedResponse);

        final ResponseEntity<String> response = customerProxy.getCustomerByEmail(EMAIL);

        //Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("{\"email\":\"test@gmail.com\"}", response.getBody());
        verify(restTemplate).exchange(any(String.class), eq(HttpMethod.GET), any(HttpEntity.class), eq(String.class));
    }

    @Test
    public void testGetCustomerByEmail_ClientError() {
        //Arrange & Act
        when(restTemplate.exchange(any(String.class), eq(HttpMethod.GET), any(HttpEntity.class), eq(String.class)))
                .thenThrow(new RestClientException("Client error"));

        //Assert
        final ResponseEntity<String> response = customerProxy.getCustomerByEmail(EMAIL);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Error get customer", response.getBody());
    }
}
