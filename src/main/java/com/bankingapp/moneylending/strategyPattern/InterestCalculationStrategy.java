package com.bankingapp.moneylending.strategyPattern;


import com.bankingapp.moneylending.entity.Loan;

import java.math.BigDecimal;

public interface InterestCalculationStrategy
{
    BigDecimal calculate(Loan loan);
}
