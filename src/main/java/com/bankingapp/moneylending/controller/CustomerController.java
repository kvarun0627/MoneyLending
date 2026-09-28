package com.bankingapp.moneylending.controller;

import com.bankingapp.moneylending.dto.CustomerKycRequest;
import com.bankingapp.moneylending.dto.CustomerRequest;
import com.bankingapp.moneylending.dto.CustomerResponse;
import com.bankingapp.moneylending.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CustomerRequest request)
    {
        CustomerResponse response = customerService.createCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomer(@PathVariable UUID id) {
        return ResponseEntity.ok(customerService.getCustomer(id));
    }

    @PostMapping("/{id}/kyc")
    public ResponseEntity<CustomerResponse> verifyKyc(@PathVariable UUID id, @Valid @RequestBody CustomerKycRequest request)
    {
        return ResponseEntity.ok(customerService.verifyKyc(id, request));
    }
}
