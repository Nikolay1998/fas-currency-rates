package ru.crynick.fas_currency_rates.service.impl;

import ru.crynick.fas_currency_rates.model.internal.CurrencyEntity;
import ru.crynick.fas_currency_rates.model.internal.CurrencyPair;
import ru.crynick.fas_currency_rates.model.internal.RateEntity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class RateHelper {
    private RateEntity reverseRate(RateEntity rate) {
        return RateEntity.builder()
                .validFrom(rate.getValidFrom())
                .validTo(rate.getValidTo())
                .rate(BigDecimal.ONE.divide(rate.getRate(), 7, RoundingMode.DOWN)) //todo
                .fromCurrencyId(rate.getToCurrencyId())
                .toCurrencyId(rate.getFromCurrencyId())
                .build();
    }

    private CurrencyPair reverseCurrencyPair(CurrencyPair pair) {
        return CurrencyPair.builder()
                .from(pair.getTo())
                .to(pair.getFrom())
                .build();
    }

    public Map<CurrencyPair, RateEntity> getWithReversed(Map<CurrencyPair, RateEntity> rates) {
        Map<CurrencyPair, RateEntity> result = new HashMap<>(rates);
        for (Map.Entry<CurrencyPair, RateEntity> entry : rates.entrySet()) {
            result.put(reverseCurrencyPair(entry.getKey()), reverseRate(entry.getValue()));
        }
        return result;
    }

    public void enrichWithCrossRates(Set<CurrencyPair> ratesRemain, Map<CurrencyPair, RateEntity> rates, CurrencyEntity baseCurrency) {
        for (CurrencyPair currencyPair : ratesRemain) {
            RateEntity firstRate = rates.get(CurrencyPair.builder().from(currencyPair.getFrom()).to(baseCurrency).build());
            RateEntity secondRate = rates.get(CurrencyPair.builder().from(baseCurrency).to(currencyPair.getTo()).build());
            if (firstRate != null && secondRate != null) {
                RateEntity rate = RateEntity.builder()
                        .fromCurrencyId(currencyPair.getFrom().getId())
                        .toCurrencyId(currencyPair.getTo().getId())
                        .validFrom(firstRate.getValidFrom())
                        .validTo(firstRate.getValidTo())
                        .rate(secondRate.getRate().multiply(firstRate.getRate()))
                        .build();
                rates.put(currencyPair, rate);
            }
        }
    }
}
