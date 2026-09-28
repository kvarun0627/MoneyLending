package com.bankingapp.moneylending.controller;

import com.bankingapp.moneylending.dto.LoanResponse;
import com.bankingapp.moneylending.dto.RepaymentRequest;
import com.bankingapp.moneylending.service.RepaymentService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/loans/{loanId}/repayments")
@AllArgsConstructor
public class RepaymentController {

    private final RepaymentService repaymentService;

    @PostMapping
    public ResponseEntity<LoanResponse> postRepayment(
            @PathVariable UUID loanId,
            @Valid @RequestBody RepaymentRequest request) {
        return ResponseEntity.ok(repaymentService.postRepayment(loanId, request.amount()));
    }
}
