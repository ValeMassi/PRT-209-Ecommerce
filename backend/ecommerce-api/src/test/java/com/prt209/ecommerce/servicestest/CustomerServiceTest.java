
package com.prt209.ecommerce.servicestest;

import com.prt209.ecommerce.entity.Customer;
import com.prt209.ecommerce.repository.CustomerRepository;
import com.prt209.ecommerce.service.CustomerService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");
        customer.setDocumentNumber("123456789");
        customer.setEmail("john@example.com");
        customer.setPhone("3001234567");
        customer.setActive(true);
    }

    @Test
    void getAllCustomersShouldReturnCustomers() {
        when(customerRepository.findAll()).thenReturn(List.of(customer));

        List<Customer> result = customerService.getAllCustomers();

        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
        verify(customerRepository).findAll();
    }

    @Test
    void getCustomerByIdShouldReturnCustomer() {
        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        Customer result = customerService.getCustomerById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John Doe", result.getName());
        verify(customerRepository).findById(1L);
    }

    @Test
    void getCustomerByIdShouldThrowWhenCustomerDoesNotExist() {
        when(customerRepository.findById(99L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> customerService.getCustomerById(99L)
        );

        assertEquals("Customer not found.", exception.getMessage());
    }

    @Test
    void createCustomerShouldSaveCustomer() {
        when(customerRepository.existsByDocumentNumber("123456789"))
                .thenReturn(false);

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Customer result = customerService.createCustomer(customer);

        assertNotNull(result);
        assertNull(result.getId());
        assertEquals("John Doe", result.getName());
        verify(customerRepository).save(customer);
    }

    @Test
    void createCustomerShouldThrowWhenNameIsNull() {
        customer.setName(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> customerService.createCustomer(customer)
        );

        assertEquals("Customer name is required.", exception.getMessage());
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void createCustomerShouldThrowWhenNameIsBlank() {
        customer.setName(" ");

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.createCustomer(customer)
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void createCustomerShouldThrowWhenDocumentNumberIsNull() {
        customer.setDocumentNumber(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> customerService.createCustomer(customer)
        );

        assertEquals(
                "Customer document number is required.",
                exception.getMessage()
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void createCustomerShouldThrowWhenDocumentNumberIsBlank() {
        customer.setDocumentNumber(" ");

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.createCustomer(customer)
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void createCustomerShouldThrowWhenDocumentNumberAlreadyExists() {
        when(customerRepository.existsByDocumentNumber("123456789"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> customerService.createCustomer(customer)
        );

        assertEquals(
                "A customer with this document number already exists.",
                exception.getMessage()
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void updateCustomerShouldUpdateExistingCustomer() {
        Customer request = new Customer();
        request.setName("Jane Doe");
        request.setDocumentNumber("987654321");
        request.setEmail("jane@example.com");
        request.setPhone("3019876543");
        request.setActive(false);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerRepository.findByDocumentNumber("987654321"))
                .thenReturn(Optional.empty());

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Customer result = customerService.updateCustomer(1L, request);

        assertEquals("Jane Doe", result.getName());
        assertEquals("987654321", result.getDocumentNumber());
        assertEquals("jane@example.com", result.getEmail());
        assertEquals("3019876543", result.getPhone());
        assertFalse(result.getActive());

        verify(customerRepository).save(customer);
    }

    @Test
    void updateCustomerShouldAllowSameDocumentNumber() {
        Customer request = new Customer();
        request.setName("John Updated");
        request.setDocumentNumber("123456789");
        request.setEmail("updated@example.com");
        request.setPhone("3001112233");
        request.setActive(true);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerRepository.findByDocumentNumber("123456789"))
                .thenReturn(Optional.of(customer));

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Customer result = customerService.updateCustomer(1L, request);

        assertEquals("John Updated", result.getName());
        assertEquals("123456789", result.getDocumentNumber());
        verify(customerRepository).save(customer);
    }

    @Test
    void updateCustomerShouldThrowWhenCustomerDoesNotExist() {
        Customer request = new Customer();

        when(customerRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.updateCustomer(99L, request)
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void updateCustomerShouldThrowWhenNameIsInvalid() {
        Customer request = new Customer();
        request.setName(" ");
        request.setDocumentNumber("123456789");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> customerService.updateCustomer(1L, request)
        );

        assertEquals("Customer name is required.", exception.getMessage());
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void updateCustomerShouldThrowWhenDocumentNumberIsInvalid() {
        Customer request = new Customer();
        request.setName("Jane Doe");
        request.setDocumentNumber(" ");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> customerService.updateCustomer(1L, request)
        );

        assertEquals(
                "Customer document number is required.",
                exception.getMessage()
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void updateCustomerShouldThrowWhenDocumentNumberBelongsToAnotherCustomer() {
        Customer anotherCustomer = new Customer();
        anotherCustomer.setId(2L);
        anotherCustomer.setDocumentNumber("987654321");

        Customer request = new Customer();
        request.setName("Jane Doe");
        request.setDocumentNumber("987654321");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerRepository.findByDocumentNumber("987654321"))
                .thenReturn(Optional.of(anotherCustomer));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> customerService.updateCustomer(1L, request)
        );

        assertEquals(
                "A customer with this document number already exists.",
                exception.getMessage()
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void deleteCustomerShouldDeleteExistingCustomer() {
        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        customerService.deleteCustomer(1L);

        verify(customerRepository).delete(customer);
    }

    @Test
    void deleteCustomerShouldThrowWhenCustomerDoesNotExist() {
        when(customerRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.deleteCustomer(99L)
        );

        verify(customerRepository, never()).delete(any(Customer.class));
    }
}
