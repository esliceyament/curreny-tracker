package com.university.currency.service;

import com.university.currency.model.ConversionResult;
import com.university.currency.model.ExchangeRateCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class ExchangeRateService {

    private static final Logger log = LoggerFactory.getLogger(ExchangeRateService.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Value("${app.exchange-api.url}")
    private String apiUrl;

    @Value("${app.base-currency}")
    private String baseCurrency;

    // AtomicReference — thread-safe кэш без synchronized
    private final AtomicReference<ExchangeRateCache> cache = new AtomicReference<>();
    private final RestTemplate restTemplate = new RestTemplate();

    // Запускается при старте и потом каждый час
    @Scheduled(fixedRate = 3_600_000, initialDelay = 0)
    public void refreshRates() {
        log.info("Refreshing exchange rates from external API...");
        try {
            var response = restTemplate.getForObject(apiUrl, Map.class);

            if (response != null && "success".equals(response.get("result"))) {
                @SuppressWarnings("unchecked")
                Map<String, Object> rawRates = (Map<String, Object>) response.get("rates");
                Map<String, Double> rates = new java.util.HashMap<>();
                rawRates.forEach((k, v) -> rates.put(k, ((Number) v).doubleValue()));

                cache.set(new ExchangeRateCache(baseCurrency, rates, LocalDateTime.now()));
                log.info("Exchange rates updated. Total currencies: {}", rates.size());
            } else {
                log.warn("API returned unexpected response, keeping old cache");
            }
        } catch (Exception e) {
            log.error("Failed to fetch exchange rates: {}", e.getMessage());
        }
    }

    public ExchangeRateCache getAllRates() {
        ExchangeRateCache current = cache.get();
        if (current == null) {
            throw new IllegalStateException("Exchange rates not yet loaded. Please try again in a moment.");
        }
        return current;
    }

    public double getRate(String currency) {
        ExchangeRateCache current = getAllRates();
        String upper = currency.toUpperCase();
        Double rate = current.rates().get(upper);
        if (rate == null) {
            throw new IllegalArgumentException("Unknown currency: " + upper);
        }
        return rate;
    }

    public ConversionResult convert(String from, String to, double amount) {
        ExchangeRateCache current = getAllRates();
        String fromUpper = from.toUpperCase();
        String toUpper = to.toUpperCase();

        Double fromRate = current.rates().get(fromUpper);
        Double toRate = current.rates().get(toUpper);

        if (fromRate == null) throw new IllegalArgumentException("Unknown currency: " + fromUpper);
        if (toRate == null) throw new IllegalArgumentException("Unknown currency: " + toUpper);

        // Конвертируем через базовую валюту (USD):
        // amount_in_USD = amount / fromRate
        // result = amount_in_USD * toRate
        double amountInBase = amount / fromRate;
        double converted = amountInBase * toRate;
        double directRate = toRate / fromRate;

        return new ConversionResult(
                fromUpper,
                toUpper,
                amount,
                Math.round(converted * 100.0) / 100.0,
                Math.round(directRate * 10000.0) / 10000.0,
                current.lastUpdated().format(FORMATTER)
        );
    }

    public String getLastUpdated() {
        ExchangeRateCache current = cache.get();
        if (current == null) return "Not yet loaded";
        return current.lastUpdated().format(FORMATTER);
    }
}
