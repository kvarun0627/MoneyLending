package com.bankingapp.moneylending.strategyPattern;

import org.springframework.stereotype.Component;

@Component
public class ReducingInterestStrategy implements InterestCalculationStrategy {

    @Override
    public double calculateInterest(double principal, double ratePercent, int tenureMonths)
    {
        // EMI-based: interest reduces as principal is repaid
        double monthlyRate = ratePercent / (12 * 100);
        if (monthlyRate == 0) return 0;

        double emi = (principal * monthlyRate * Math.pow(1 + monthlyRate, tenureMonths)) / (Math.pow(1 + monthlyRate, tenureMonths) - 1);
        double totalPayable = emi * tenureMonths;
        return totalPayable - principal;
    }

    @Override
    public String getType() {
        return "REDUCING";
    }
}
