package com.bankingapp.moneylending.service;

import com.bankingapp.moneylending.entity.Customer;
import com.bankingapp.moneylending.entity.Loan;
import com.bankingapp.moneylending.entity.Repayment;
import com.bankingapp.moneylending.dto.LoanResponse;
import com.bankingapp.moneylending.exception.CustomerNotFoundException;
import com.bankingapp.moneylending.exception.LoanNotFoundException;
import com.bankingapp.moneylending.enums.LoanStatus;
import com.bankingapp.moneylending.repository.CustomerRepository;
import com.bankingapp.moneylending.repository.LoanRepository;
import com.bankingapp.moneylending.repository.RepaymentRepository;
import com.bankingapp.moneylending.templatePattern.RepaymentTemplate;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Service
@AllArgsConstructor
public class RepaymentService {

    private final RepaymentRepository repaymentRepository;
    private final LoanRepository loanRepository;
    private final CustomerRepository customerRepository;
    private final Map<String, RepaymentTemplate> repaymentTemplates;

    @Transactional
    public LoanResponse postRepayment(UUID loanId, BigDecimal amount) {

        Loan loan = loanRepository.findByIdWithLock(loanId)
                .orElseThrow(() -> new LoanNotFoundException(loanId));
        validateAmount(amount);
        if (loan.getStatus() != LoanStatus.ACTIVE && loan.getStatus() != LoanStatus.OVERDUE) {
            throw new IllegalStateException("Repayments are allowed only for ACTIVE or OVERDUE loans");
        }

        BigDecimal remainingPrincipal = loan.getPrincipal().subtract(loan.getAmountPaid());
        if (amount.compareTo(remainingPrincipal) > 0) {
            throw new IllegalArgumentException("Repayment cannot exceed the remaining principal: " + remainingPrincipal);
        }

        Customer customer = customerRepository.findById(loan.getCustomer().getId())
                .orElseThrow(() -> new CustomerNotFoundException(loan.getCustomer().getId()));

        Repayment repayment = new Repayment();
        repayment.setLoan(loan);
        repayment.setAmount(amount);

        String templateKey = customer.getPriority().name();
        RepaymentTemplate template = repaymentTemplates.get(templateKey);
        if (template == null) {
            throw new IllegalStateException("No repayment template configured for priority: " + templateKey);
        }

        template.postRepayment(repayment);

        repaymentRepository.save(repayment);
        if (loan.getAmountPaid().compareTo(loan.getPrincipal()) >= 0) {
            loan.setStatus(LoanStatus.CLOSED);
        }
        loanRepository.save(loan);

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
    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Repayment amount must be greater than zero");
        }
    }
}
