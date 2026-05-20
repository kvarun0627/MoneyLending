package com.bankingapp.moneylending.controller;

import com.bankingapp.moneylending.dto.LoanRequest;
import com.bankingapp.moneylending.dto.LoanResponse;
import com.bankingapp.moneylending.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    public ResponseEntity<LoanResponse> createLoan(@Valid @RequestBody LoanRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(loanService.createLoan(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoanResponse> getLoan(@PathVariable UUID id)
    {
        return ResponseEntity.ok(loanService.getLoan(id));
    }

    @GetMapping("/{id}/interest")
    public ResponseEntity<BigDecimal> getMonthlyInterest(@PathVariable UUID id)
    {
        return ResponseEntity.ok(loanService.calculateMonthlyInterest(id));
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<LoanResponse> approveLoan(@PathVariable UUID id) {
        return ResponseEntity.ok(loanService.approveLoan(id));
    }
}
