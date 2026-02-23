package com.example.customer_consumer_service.proxy;
import com.example.customer_consumer_service.model.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class CustomerProxy {

    @Autowired
    private RestTemplate restTemplate;

    private final static String URI = "http://localhost:8081/v1/customers";

    public ResponseEntity<String> sendCustomer(final Customer customer){
        final HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");

        final HttpEntity<Customer> requestEntity = new HttpEntity<>(customer, headers);

        try {
            final ResponseEntity<String> response = restTemplate.exchange(URI, HttpMethod.POST, requestEntity, String.class);
            return response.hasBody() ? response : ResponseEntity.notFound().build();
        } catch (RestClientException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error post customer");
        }
    }

    public ResponseEntity<String> getCustomerByEmail(final String email) {
        final String url = UriComponentsBuilder.fromHttpUrl(URI).queryParam("email", email).toString();

        final HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");

        final HttpEntity<String> requestEntity = new HttpEntity<>(headers);

        try {
            final ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, requestEntity, String.class);
            return response.hasBody() ? response : ResponseEntity.notFound().build();
        } catch (RestClientException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error get customer");
        }
    }
}
