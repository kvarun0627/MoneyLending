package com.bankingapp.moneylending.exception;
import java.util.UUID;

public class LoanAlreadyApprovedException extends RuntimeException {
    public LoanAlreadyApprovedException(UUID id) {
        super("Loan is already approved with id: " + id);
    }
}
