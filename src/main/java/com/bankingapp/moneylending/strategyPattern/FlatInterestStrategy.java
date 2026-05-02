package com.bankingapp.moneylending.strategyPattern;

import com.bankingapp.moneylending.entity.Loan;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component("flat")
public class FlatInterestStrategy implements InterestCalculationStrategy
{

    @Override
    public BigDecimal calculate(Loan loan) {
        return loan.getPrincipal()
                .multiply(BigDecimal.valueOf(loan.getInterestRate()))
                .divide(BigDecimal.valueOf(100 * 12), 4, RoundingMode.HALF_UP);
    }
}
