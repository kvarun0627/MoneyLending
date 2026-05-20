package com.bankingapp.moneylending.service;

import com.bankingapp.moneylending.annotation.Auditable;
import com.bankingapp.moneylending.dto.AccountRequest;
import com.bankingapp.moneylending.dto.AccountResponse;
import com.bankingapp.moneylending.entity.Account;
import com.bankingapp.moneylending.entity.Customer;
import com.bankingapp.moneylending.enums.AccountStatus;
import com.bankingapp.moneylending.exception.AccountNotFoundException;
import com.bankingapp.moneylending.exception.CustomerNotFoundException;
import com.bankingapp.moneylending.exception.InsufficientBalanceException;
import com.bankingapp.moneylending.exception.InvalidAccountOperationException;
import com.bankingapp.moneylending.repository.AccountRepository;
import com.bankingapp.moneylending.repository.CustomerRepository;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@AllArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    @Auditable(action = "CREATE_ACCOUNT")
    @Transactional
    public AccountResponse createAccount(AccountRequest request) {
        Customer customer = customerRepository
                .findById(request.customerId())
                .orElseThrow(() -> new CustomerNotFoundException(request.customerId()));

        Account account = new Account();
        account.setCustomer(customer);
        account.setBalance(BigDecimal.ZERO);
        account.setStatus(AccountStatus.ACTIVE);

        return toResponse(accountRepository.save(account));
    }

    // caching should be done to DTO's only , because when loading a Lazy loaded entity after transaction is completed , it will throw Lazyintialization exception.

    @Cacheable(value = "accounts", key = "#accountId")
    @Transactional(readOnly = true)
    public AccountResponse getAccount(UUID accountId)
    {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        return toResponse(account);
    }

    @Auditable(action = "DEPOSIT")
    @CachePut(value = "accounts", key = "#accountId")
    @Transactional
    public AccountResponse deposit(UUID accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        validateAccountIsActive(account);
        account.setBalance(account.getBalance().add(amount));
        return toResponse(accountRepository.save(account));
    }

    @Auditable(action = "WITHDRAW")
    @CachePut(value = "accounts", key = "#accountId")
    @Transactional
    public AccountResponse withdraw(UUID accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        validateAccountIsActive(account);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(account.getBalance(), amount);
        }

        account.setBalance(account.getBalance().subtract(amount));
        return toResponse(accountRepository.save(account));
    }

    private void validateAccountIsActive(Account account) {
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidAccountOperationException(
                    "Account is " + account.getStatus()
                            + ". Only ACTIVE accounts can perform transactions.");
        }
    }

    private AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getCustomer().getId(),
                account.getBalance(),
                account.getStatus()
        );
    }
}
