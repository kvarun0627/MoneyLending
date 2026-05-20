package com.bankingapp.moneylending.exception;

import java.util.UUID;

public class KycNotVerifiedException extends RuntimeException {
  public KycNotVerifiedException(UUID customerId) {
    super("Customer KYC not verified for id: " + customerId);
  }
}
