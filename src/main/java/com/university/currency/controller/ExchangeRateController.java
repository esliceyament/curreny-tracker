package com.university.currency.controller;

import com.university.currency.model.ConversionResult;
import com.university.currency.model.ExchangeRateCache;
import com.university.currency.service.ExchangeRateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/rates")
public class ExchangeRateController {

    private final ExchangeRateService service;

    public ExchangeRateController(ExchangeRateService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ExchangeRateCache> getAllRates() {
        return ResponseEntity.ok(service.getAllRates());
    }

    @GetMapping("/{currency}")
    public ResponseEntity<Map<String, Object>> getRate(@PathVariable String currency) {
        double rate = service.getRate(currency);
        return ResponseEntity.ok(Map.of(
                "currency", currency.toUpperCase(),
                "rateToUSD", rate,
                "lastUpdated", service.getLastUpdated()
        ));
    }

    @GetMapping("/convert")
    public ResponseEntity<ConversionResult> convert(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam double amount
    ) {
        return ResponseEntity.ok(service.convert(from, to, amount));
    }

    @GetMapping("/last-updated")
    public ResponseEntity<Map<String, String>> lastUpdated() {
        return ResponseEntity.ok(Map.of("lastUpdated", service.getLastUpdated()));
    }
}
