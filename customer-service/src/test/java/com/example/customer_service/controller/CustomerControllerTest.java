package com.example.customer_service.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.customer_service.model.Customer;
import com.example.customer_service.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;


@ExtendWith(MockitoExtension.class)
public class CustomerControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private CustomerController customerController;

    @BeforeEach
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(customerController).build();
    }

    @Test
    public void testGetCustomerById_Success() throws Exception {
        //Arrange
        final Customer customer = new Customer("1", "Name01", "Street 01", "test1@gmail.com");

        //Act
        when(customerService.getCustomerById("1")).thenReturn(customer);
        mockMvc.perform(get("/v1/customers?id=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test1@gmail.com"));

        //Assert
        verify(customerService).getCustomerById("1");
    }

    @Test
    public void testGetCustomerById_NotFound() throws Exception {
        //Arrange & Act
        when(customerService.getCustomerById("1")).thenReturn(null);

        mockMvc.perform(get("/v1/customers?id=1"))
                .andExpect(status().isNotFound());

        //Assert
        verify(customerService).getCustomerById("1");
    }

    @Test
    public void testGetCustomerByEmail_Success() throws Exception {
        //Arrange
        final Customer customer = new Customer("1", "Name01", "Street 01", "test1@gmail.com");

        //Act
        when(customerService.getCustomerByEmail("test1@gmail.com")).thenReturn(customer);

        mockMvc.perform(get("/v1/customers?email=test1@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test1@gmail.com"));

        //Assert
        verify(customerService).getCustomerByEmail("test1@gmail.com");
    }

    @Test
    public void testGetCustomerByEmail_NotFound() throws Exception {
        //Arrange & Act
        when(customerService.getCustomerByEmail("test1@gmail.com")).thenReturn(null);

        mockMvc.perform(get("/v1/customers?email=test1@gmail.com"))
                .andExpect(status().isNotFound());

        //Assert
        verify(customerService, times(1)).getCustomerByEmail("test1@gmail.com");
    }

    @Test
    public void testGetAllCustomers() throws Exception {
        //Arrange
        final Customer customer1 = new Customer("1", "name01", "street 01", "test01@gmail.com");
        final Customer customer2 = new Customer("2", "name02", "street 02", "test02@gmail.com");

        final List<Customer> customerList = Arrays.asList(customer1, customer2);
        final Page<Customer> customerPage = new PageImpl<>(customerList, PageRequest.of(1, 2), 4);

        //Assert
        when(customerService.getCustomer(any(Pageable.class))).thenReturn(customerPage);

        mockMvc.perform(get("/v1/customers?page=1&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value("test01@gmail.com"))
                .andExpect(jsonPath("$.content[1].email").value("test02@gmail.com"))
                .andExpect(jsonPath("$.totalElements").value(4))
                .andExpect(jsonPath("$.totalPages").value(2));

        //Act
        verify(customerService).getCustomer(any(Pageable.class));
    }

    @Test
    public void testSaveCustomer() throws Exception {
        //Arrange
        final Customer customer = new Customer("1", "Name01", "Street 01", "test1@gmail.com");

        //Act
        when(customerService.saveCustomer(any(Customer.class))).thenReturn(customer);

        //Assert
        mockMvc.perform(post("/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(customer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test1@gmail.com"));

        verify(customerService).saveCustomer(any(Customer.class));
    }

    @Test
    public void testUpdateCustomer() throws Exception {
        //Arrange
        final Customer updatedCustomer = new Customer("1", "Name01", "Street 01", "test1@gmail.com");

        //Act
        when(customerService.updateCustomer(any(Customer.class))).thenReturn(updatedCustomer);

        mockMvc.perform(put("/v1/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(updatedCustomer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test1@gmail.com"));

        //Assert
        verify(customerService, times(1)).updateCustomer(any(Customer.class));
    }

    @Test
    public void testDeleteCustomer() throws Exception {
        //Arrange & Act
        doNothing().when(customerService).deleteCustomerById(anyString());

        mockMvc.perform(delete("/v1/customers/1"))
                .andExpect(status().isOk());

        //Assert
        verify(customerService).deleteCustomerById("1");
    }
}