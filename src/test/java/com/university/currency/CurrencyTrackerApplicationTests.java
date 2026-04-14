package com.university.currency;

import com.university.currency.model.ExchangeRateCache;
import com.university.currency.service.ExchangeRateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CurrencyTrackerApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ExchangeRateService service;

    // Перед каждым тестом вручную заполняем кэш, чтобы не зависеть от внешнего API
    @BeforeEach
    void injectFakeCache() throws Exception {
        var fakeCache = new ExchangeRateCache(
                "USD",
                Map.of("USD", 1.0, "EUR", 0.92, "AZN", 1.7, "GBP", 0.79),
                LocalDateTime.now()
        );
        Field field = ExchangeRateService.class.getDeclaredField("cache");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<ExchangeRateCache> ref = (AtomicReference<ExchangeRateCache>) field.get(service);
        ref.set(fakeCache);
    }

    @Test
    void getAllRates_returns200() throws Exception {
        mockMvc.perform(get("/api/rates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baseCurrency").value("USD"))
                .andExpect(jsonPath("$.rates").isNotEmpty());
    }

    @Test
    void getSingleRate_returnsCorrectRate() throws Exception {
        mockMvc.perform(get("/api/rates/EUR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currency").value("EUR"))
                .andExpect(jsonPath("$.rateToUSD").value(0.92));
    }

    @Test
    void getSingleRate_unknownCurrency_returns400() throws Exception {
        mockMvc.perform(get("/api/rates/XYZ"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void convert_returnsCorrectResult() throws Exception {
        mockMvc.perform(get("/api/rates/convert?from=USD&to=AZN&amount=100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value("USD"))
                .andExpect(jsonPath("$.to").value("AZN"))
                .andExpect(jsonPath("$.amount").value(100.0))
                .andExpect(jsonPath("$.converted").isNumber());
    }

    @Test
    void lastUpdated_returnsTimestamp() throws Exception {
        mockMvc.perform(get("/api/rates/last-updated"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastUpdated").isString());
    }
}
