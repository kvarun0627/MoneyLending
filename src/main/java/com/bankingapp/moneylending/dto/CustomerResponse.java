package com.bankingapp.moneylending.dto;

import com.bankingapp.moneylending.enums.KycStatus;
import java.time.LocalDateTime;
import java.util.UUID;

public record CustomerResponse(
        UUID id,
        String name,
        String email,
        KycStatus kycStatus,
        LocalDateTime createdAt
) {}
