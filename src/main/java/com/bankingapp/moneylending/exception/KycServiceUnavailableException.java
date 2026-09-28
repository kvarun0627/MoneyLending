package com.bankingapp.moneylending.exception;

public class KycServiceUnavailableException extends RuntimeException {

    public KycServiceUnavailableException() {
        super("KYC service is currently unavailable");
    }

    public KycServiceUnavailableException(Throwable cause) {
        super("KYC service is currently unavailable", cause);
    }
}
