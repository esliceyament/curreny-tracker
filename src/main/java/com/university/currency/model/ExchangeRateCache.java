package com.university.currency.model;

import java.time.LocalDateTime;
import java.util.Map;

public record ExchangeRateCache(
        String baseCurrency,
        Map<String, Double> rates,
        LocalDateTime lastUpdated
) {}
