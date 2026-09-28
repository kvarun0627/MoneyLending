package com.bankingapp.moneylending.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RepaymentRequest(
        @NotNull(message = "Repayment amount is required")
        @DecimalMin(value = "0.01", message = "Repayment amount must be greater than zero")
        BigDecimal amount
) {}
