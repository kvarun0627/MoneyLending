package com.bankingapp.moneylending.dto;

import com.bankingapp.moneylending.enums.AccountStatus;
import java.math.BigDecimal;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        UUID customerId,
        BigDecimal balance,
        AccountStatus status
) {}
