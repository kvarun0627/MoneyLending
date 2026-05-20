package com.bankingapp.moneylending.service;

import com.bankingapp.moneylending.annotation.Auditable;
import com.bankingapp.moneylending.dto.CustomerRequest;
import com.bankingapp.moneylending.dto.CustomerResponse;
import com.bankingapp.moneylending.entity.Customer;
import com.bankingapp.moneylending.exception.CustomerNotFoundException;
import com.bankingapp.moneylending.repository.CustomerRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    @Auditable(action = "CREATE_CUSTOMER")
    public CustomerResponse createCustomer(CustomerRequest request) {
        Customer customer = new Customer();
        customer.setName(request.name());
        customer.setEmail(request.email());
        Customer saved = customerRepository.save(customer);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "customer", key = "#customerId")
    public CustomerResponse getCustomer(UUID id) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
        return toResponse(customer);
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getKycStatus(),
                customer.getCreatedAt()
        );
    }
}
