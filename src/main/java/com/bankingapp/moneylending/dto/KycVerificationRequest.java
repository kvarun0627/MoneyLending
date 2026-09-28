package com.bankingapp.moneylending.dto;

import java.time.LocalDate;
import java.util.UUID;

public record KycVerificationRequest(
        UUID customerId,

        String name,

        String email,

        String panNumber,

        String aadharNumber,

        String phoneNumber,

        LocalDate dateOfBirth
) {}
