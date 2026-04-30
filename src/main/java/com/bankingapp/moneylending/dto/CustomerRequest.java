package com.bankingapp.moneylending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerRequest(
        @NotBlank(message = "Name cannot be blank")
        String name,

        @Email(message = "Must be a valid email")
        @NotBlank(message = "Email cannot be blank")
        String email
) {}
