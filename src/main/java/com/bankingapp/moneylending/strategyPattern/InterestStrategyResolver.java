package com.bankingapp.moneylending.strategyPattern;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class InterestStrategyResolver
{

    private final Map<String, InterestCalculationStrategy> strategyMap;

    public InterestCalculationStrategy resolve(String type)
    {
        InterestCalculationStrategy strategy = strategyMap.get(type.toLowerCase());
        // key = "flatInterestStrategy" / "reducingBalanceStrategy" (Spring bean names)
        if (strategy == null) {
            throw new IllegalArgumentException("No strategy found: " + type);
        }
        return strategy;
    }
}
