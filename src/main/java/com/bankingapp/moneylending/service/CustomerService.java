package com.bankingapp.moneylending.service;

import com.bankingapp.moneylending.annotation.Auditable;
import com.bankingapp.moneylending.client.KycClient;
import com.bankingapp.moneylending.dto.*;
import com.bankingapp.moneylending.entity.Customer;
import com.bankingapp.moneylending.enums.KycStatus;
import com.bankingapp.moneylending.exception.CustomerNotFoundException;
import com.bankingapp.moneylending.exception.KycServiceUnavailableException;
import com.bankingapp.moneylending.repository.CustomerRepository;
import feign.RetryableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@AllArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final KycClient kycClient;
    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;
    NotificationService notificationService;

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
    public CustomerResponse getCustomer(UUID customerId) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new CustomerNotFoundException(customerId));
        return toResponse(customer);
    }

    @Transactional
    @Auditable(action = "VERIFY_CUSTOMER_KYC")
    @CachePut(value = "customer", key = "#id")
    public CustomerResponse verifyKyc(UUID id, CustomerKycRequest request)
    {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));

        KycVerificationResponse kycResponse = verifyKycWithCircuitBreaker(customer, request);

        customer.setKycStatus(KycStatus.valueOf(kycResponse.status()));
        Customer saved = customerRepository.save(customer);
        return toResponse(saved);
    }

    private KycVerificationResponse verifyKycWithCircuitBreaker(Customer customer, CustomerKycRequest request) {

        KycVerificationResponse kycVerificationResponse = circuitBreakerFactory.create("kycService").run(
                () -> kycClient.verifyKyc(new KycVerificationRequest(
                        customer.getId(),
                        customer.getName(),
                        customer.getEmail(),
                        request.panNumber(),
                        request.aadharNumber(),
                        request.phoneNumber(),
                        request.dateOfBirth()
                )),
                this::handleKycServiceFailure
        );

        notificationService.publishKycVerified
                (
                        customer.getId(),
                        customer.getName(),
                        customer.getEmail()
                );

        return kycVerificationResponse;
    }

    private KycVerificationResponse handleKycServiceFailure(Throwable throwable) {
        if (throwable instanceof RetryableException || throwable instanceof CallNotPermittedException) {
            throw new KycServiceUnavailableException(throwable);
        }

        if (throwable instanceof RuntimeException runtimeException) {
            throw runtimeException;
        }

        throw new KycServiceUnavailableException(throwable);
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
