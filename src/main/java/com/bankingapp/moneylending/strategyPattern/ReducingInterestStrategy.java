package com.bankingapp.moneylending.strategyPattern;

import com.bankingapp.moneylending.entity.Loan;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component("reducing")
public class ReducingInterestStrategy implements InterestCalculationStrategy {

    @Override
    public BigDecimal calculate(Loan loan) {
        BigDecimal remaining = loan.getPrincipal()
                .subtract(loan.getAmountPaid() != null
                        ? loan.getAmountPaid()
                        : BigDecimal.ZERO);

        return remaining
                .multiply(BigDecimal.valueOf(loan.getInterestRate()))
                .divide(BigDecimal.valueOf(100 * 12), 4, RoundingMode.HALF_UP);
    }
}
