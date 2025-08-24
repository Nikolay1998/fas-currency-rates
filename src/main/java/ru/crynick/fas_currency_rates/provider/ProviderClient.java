package ru.crynick.fas_currency_rates.provider;

import ru.crynick.fas_currency_rates.model.internal.CurrencyPair;
import ru.crynick.fas_currency_rates.model.internal.RateEntity;

import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

public interface ProviderClient {

    Map<CurrencyPair, RateEntity> getRates(Set<CurrencyPair> neededRates, LocalDate date);

    String getProviderName();

}
