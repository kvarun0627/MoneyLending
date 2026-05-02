package com.bankingapp.moneylending.dto;

import com.bankingapp.moneylending.enums.InterestType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record LoanRequest(
        @NotNull UUID customerId,
        @NotNull BigDecimal principal,
        @NotNull Double interestRate,
        @NotNull InterestType interestType,
        @NotNull LocalDate dueDate
) {}
