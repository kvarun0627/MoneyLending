package com.bankingapp.moneylending.strategyPattern;

import com.bankingapp.moneylending.enums.InterestType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class InterestStrategyResolver
{

    //Spring will DI the Beans of InterestCalculationStrategy
    private final Map<String, InterestCalculationStrategy> strategyMap;

    public InterestCalculationStrategy resolve(InterestType type)
    {
        InterestCalculationStrategy strategy = strategyMap.get(type.name().toLowerCase());

        if (strategy == null) {
            throw new IllegalArgumentException("No strategy found: " + type);
        }
        return strategy;
    }
}
