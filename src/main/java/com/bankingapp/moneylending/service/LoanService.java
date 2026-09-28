package com.bankingapp.moneylending.service;

import com.bankingapp.moneylending.annotation.Auditable;
import com.bankingapp.moneylending.dto.LoanRequest;
import com.bankingapp.moneylending.dto.LoanResponse;
import com.bankingapp.moneylending.entity.Account;
import com.bankingapp.moneylending.entity.Customer;
import com.bankingapp.moneylending.entity.Loan;
import com.bankingapp.moneylending.enums.KycStatus;
import com.bankingapp.moneylending.enums.LoanStatus;
import com.bankingapp.moneylending.exception.*;
import com.bankingapp.moneylending.repository.AccountRepository;
import com.bankingapp.moneylending.repository.CustomerRepository;
import com.bankingapp.moneylending.repository.LoanRepository;
import com.bankingapp.moneylending.strategyPattern.InterestCalculationStrategy;
import com.bankingapp.moneylending.strategyPattern.InterestStrategyResolver;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@AllArgsConstructor
public class LoanService {

    private final LoanRepository loanRepository;
    private final InterestStrategyResolver strategyResolver;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final NotificationService  notificationService;


    @Auditable(action = "CREATE_LOAN")
    @Transactional
    public LoanResponse createLoan(LoanRequest request)
    {
        Customer customer = customerRepository.findById(request.customerId()).orElseThrow(() -> new CustomerNotFoundException(request.customerId()));

        Loan loan = new Loan();
        loan.setCustomer(customer);
        loan.setPrincipal(request.principal());
        loan.setInterestType(request.interestType());
        loan.setDueDate(request.dueDate());
        loan.setInterestRate(request.interestRate());
        loan.setAmountPaid(BigDecimal.ZERO);

        Loan saved = loanRepository.save(loan);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "loan", key = "#loanId")
    public LoanResponse getLoan(UUID loanId)
    {
        Loan loan = loanRepository.findById(loanId).orElseThrow(() -> new LoanNotFoundException(loanId));
        return toResponse(loan);
    }

    @Transactional(readOnly = true)
    public BigDecimal calculateMonthlyInterest(UUID loanId)
    {
        Loan loan = loanRepository.findById(loanId).orElseThrow(() -> new LoanNotFoundException(loanId));

        InterestCalculationStrategy strategy = strategyResolver.resolve(loan.getInterestType());
        return strategy.calculate(loan);
    }

    @Auditable(action = "APPROVE_LOAN")
    @Transactional
    public LoanResponse approveLoan(UUID loanId)
    {

        Loan loan = loanRepository.findById(loanId).orElseThrow(() -> new LoanNotFoundException(loanId));

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new LoanAlreadyApprovedException(loanId);
        }

        Customer customer = loan.getCustomer();
        if (customer.getKycStatus() != KycStatus.VERIFIED)
        {
            throw new KycNotVerifiedException(customer.getId());
        }

        // 4. pessimistic lock on account
        // nobody else can touch this account until we're done
        Account account = accountRepository.findByCustomerIdWithLock(customer.getId())
                .orElseThrow(() -> new AccountNotFoundException(customer.getId()));

        // 5. credit principal to account
        account.setBalance(account.getBalance().add(loan.getPrincipal()));

        // 6. update loan status
        // Approval disburses the principal immediately, so the loan enters its
        // active repayment lifecycle at this point.
        loan.setStatus(LoanStatus.ACTIVE);

        // 7. save both — both succeed or both fail together
        accountRepository.save(account);
        loanRepository.save(loan);

        notificationService.publishLoanApproved(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                loan.getPrincipal()
        );

        return toResponse(loan);
    }
    private LoanResponse toResponse(Loan loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getCustomer().getId(),
                loan.getPrincipal(),
                loan.getInterestRate(),
                loan.getInterestType(),
                loan.getStatus(),
                loan.getDueDate(),
                loan.getAmountPaid()
        );
    }
}
