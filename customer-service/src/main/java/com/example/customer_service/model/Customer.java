package com.example.customer_service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;
import lombok.extern.jackson.Jacksonized;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@ToString
@Builder
@AllArgsConstructor
@Jacksonized
@Document(collection = "customer")
public class Customer {
    @Id
    private String id;
    private String name;
    private String address;
    private String email;
}
