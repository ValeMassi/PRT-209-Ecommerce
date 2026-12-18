
package com.prt209.ecommerce.service;

import com.prt209.ecommerce.entity.Customer;
import com.prt209.ecommerce.repository.CustomerRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found."));
    }

    public Customer createCustomer(Customer customer) {

        if (customer.getName() == null || customer.getName().isBlank()) {
            throw new IllegalArgumentException("Customer name is required.");
        }

        if (customer.getDocumentNumber() == null
                || customer.getDocumentNumber().isBlank()) {
            throw new IllegalArgumentException(
                    "Customer document number is required.");
        }

        if (customerRepository.existsByDocumentNumber(
                customer.getDocumentNumber())) {
            throw new IllegalArgumentException(
                    "A customer with this document number already exists.");
        }

        customer.setId(null);
        return customerRepository.save(customer);
    }

    public Customer updateCustomer(Long id, Customer request) {

        Customer customer = getCustomerById(id);

        if (request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException("Customer name is required.");
        }

        if (request.getDocumentNumber() == null
                || request.getDocumentNumber().isBlank()) {
            throw new IllegalArgumentException(
                    "Customer document number is required.");
        }

        customerRepository.findByDocumentNumber(request.getDocumentNumber())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new IllegalArgumentException(
                                "A customer with this document number already exists.");
                    }
                });

        customer.setName(request.getName());
        customer.setDocumentNumber(request.getDocumentNumber());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setActive(request.getActive());

        return customerRepository.save(customer);
    }

    public void deleteCustomer(Long id) {
        Customer customer = getCustomerById(id);
        customerRepository.delete(customer);
    }
}
