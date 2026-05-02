package com.bankingapp.moneylending.templatePattern;

import com.bankingapp.moneylending.entity.Repayment;
import org.springframework.stereotype.Component;

@Component("PREMIUM")
public class PremiumRepaymentTemplate extends RepaymentTemplate {

    @Override
    protected void applyFees(Repayment repayment)
    {
        // premium customers pay zero fees
        System.out.println("No fee — premium customer");
    }

    @Override
    protected void sendNotification(Repayment repayment) {
        System.out.println("Email sent: Dear valued customer, " + "your repayment of "
                + repayment.getAmount() + " has been processed.");
    }
}
