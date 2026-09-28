package com.bankingapp.moneylending.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationEvent(
        String eventType,        // "LOAN_APPROVED", "LOAN_OVERDUE", "KYC_VERIFIED"
        UUID customerId,
        String customerName,
        String email,
        String message,
        LocalDateTime timestamp
) {}
