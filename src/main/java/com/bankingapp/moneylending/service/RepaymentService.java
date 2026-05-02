package com.bankingapp.moneylending.service;

import com.bankingapp.moneylending.entity.Customer;
import com.bankingapp.moneylending.entity.Loan;
import com.bankingapp.moneylending.entity.Repayment;
import com.bankingapp.moneylending.exception.CustomerNotFoundException;
import com.bankingapp.moneylending.exception.LoanNotFoundException;
import com.bankingapp.moneylending.repository.CustomerRepository;
import com.bankingapp.moneylending.repository.LoanRepository;
import com.bankingapp.moneylending.repository.RepaymentRepository;
import com.bankingapp.moneylending.templatePattern.PremiumRepaymentTemplate;
import com.bankingapp.moneylending.templatePattern.RepaymentTemplate;
import com.bankingapp.moneylending.templatePattern.StandardRepaymentTemplate;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@AllArgsConstructor
public class RepaymentService {

    private final RepaymentRepository repaymentRepository;
    private final LoanRepository loanRepository;
    private final CustomerRepository customerRepository;

    private final Map<String , RepaymentTemplate> repaymentTemplates = new HashMap<>();

    @Transactional
    public void postRepayment(UUID loanId, BigDecimal amount)
    {
        Loan loan = loanRepository.findById(loanId).orElseThrow(() -> new LoanNotFoundException(loanId));
        Customer customer = customerRepository.findById(loan.getCustomer().getId()).orElseThrow(() -> new CustomerNotFoundException(loan.getCustomer().getId()));

        Repayment repayment = new Repayment();
        repayment.setLoan(loan);
        repayment.setAmount(amount);

        // pick template based on customer type
        // for now hardcoded — later based on customer.isPremium()
        RepaymentTemplate template = repaymentTemplates.get(customer.getPriority());

        template.postRepayment(repayment);   // runs all 5 steps in order

        repaymentRepository.save(repayment);
        loanRepository.save(loan);
    }
}
