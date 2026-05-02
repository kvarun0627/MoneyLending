package com.bankingapp.moneylending.dto;

import com.bankingapp.moneylending.enums.InterestType;
import com.bankingapp.moneylending.enums.LoanStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record LoanResponse(
        UUID id,
        UUID customerId,
        BigDecimal principal,
        Double interestRate,
        InterestType interestType,
        LoanStatus status,
        LocalDate dueDate,
        BigDecimal amountPaid
) {}
