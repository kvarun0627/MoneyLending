package com.bankingapp.moneylending.strategyPattern;

import org.springframework.stereotype.Component;

@Component
public class FlatInterestStrategy implements InterestCalculationStrategy {

    @Override
    public double calculateInterest(double principal, double ratePercent, int tenureMonths)
    {
        // Simple flat: interest on original principal for entire tenure
        return (principal * ratePercent * tenureMonths) / (100 * 12);
    }

    @Override
    public String getType() {
        return "FLAT";
    }
}
