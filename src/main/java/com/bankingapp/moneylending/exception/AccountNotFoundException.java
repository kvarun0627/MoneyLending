package com.bankingapp.moneylending.exception;

import java.util.UUID;

public class AccountNotFoundException extends RuntimeException
{
    public AccountNotFoundException(UUID AccId)
    {
      super("Account not found with id: " + AccId);
    }
}
