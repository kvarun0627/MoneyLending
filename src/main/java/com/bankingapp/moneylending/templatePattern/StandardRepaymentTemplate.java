package com.bankingapp.moneylending.templatePattern;

import com.bankingapp.moneylending.entity.Repayment;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component("STANDARD")
public class StandardRepaymentTemplate extends RepaymentTemplate {

    @Override
    protected void applyFees(Repayment repayment)
    {
        // 1% processing fee
        BigDecimal fee = repayment.getAmount() .multiply(BigDecimal.valueOf(0.01));
        System.out.println("Standard fee applied: " + fee);
    }

    @Override
    protected void sendNotification(Repayment repayment)
    {
        System.out.println("SMS sent: Your repayment of " + repayment.getAmount() + " has been posted.");
    }
}
