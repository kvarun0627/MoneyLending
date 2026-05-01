package com.bankingapp.moneylending.strategyPattern;


public interface InterestCalculationStrategy
{
    double calculateInterest(double principal, double ratePercent, int tenureMonths);

    String getType();
}
