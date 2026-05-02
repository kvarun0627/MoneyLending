package com.bankingapp.moneylending.templatePattern;

import com.bankingapp.moneylending.entity.Loan;
import com.bankingapp.moneylending.entity.Repayment;

import java.math.BigDecimal;

// Abstract parent — defines the SKELETON
public abstract class RepaymentTemplate
{

    // final, nobody can change the order of steps
    public final void postRepayment(Repayment repayment)
    {
        validate(repayment);        // step 1 — fixed
        deduct(repayment);          // step 2 — fixed
        applyFees(repayment);       // step 3 — varies → abstract
        sendNotification(repayment);// step 4 — varies → abstract
        auditLog(repayment);        // step 5 — fixed
    }

    // fixed steps , implemented here, shared by everyone
    private void validate(Repayment repayment) {
        if (repayment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

    private void deduct(Repayment repayment) {
        Loan loan = repayment.getLoan();
        loan.setAmountPaid(loan.getAmountPaid().add(repayment.getAmount()));
    }

    private void auditLog(Repayment repayment) {
        System.out.println("Audit: repayment posted for loan "
                + repayment.getLoan().getId());
    }

    // variable steps , subclasses must implement these
    protected abstract void applyFees(Repayment repayment);
    protected abstract void sendNotification(Repayment repayment);
}
