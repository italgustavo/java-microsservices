package com.example.customer_consumer_service.proxy;
import com.example.customer_consumer_service.model.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class CustomerProxy {

    @Autowired
    private RestTemplate restTemplate;

    public ResponseEntity<String> sendCustomer(Customer customer){
        String url = "http://localhost:8081/v1/customers";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");

        HttpEntity<Customer> requestEntity = new HttpEntity<>(customer, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
            return response.hasBody() ? response : ResponseEntity.notFound().build();
        } catch (RestClientException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error post customer");
        }

        //return restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
    }

    public ResponseEntity<String> getCustomerByEmail(String email) {
        String url = "http://localhost:8081/v1/customers?email=" + email;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");

        HttpEntity<String> requestEntity = new HttpEntity<>(headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, requestEntity, String.class);
            return response.hasBody() ? response : ResponseEntity.notFound().build();
        } catch (RestClientException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error get customer");
        }
    }
}
