package com.university.currency.model;

public record ConversionResult(
        String from,
        String to,
        double amount,
        double converted,
        double rate,
        String lastUpdated
) {}
