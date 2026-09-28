package com.bankingapp.moneylending.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record KycVerificationResponse(
        UUID customerId,
        String status,
        String reason,
        LocalDateTime verifiedAt
) {}
