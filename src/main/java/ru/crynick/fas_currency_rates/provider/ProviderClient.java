package ru.crynick.fas_currency_rates.provider;

import ru.crynick.fas_currency_rates.model.internal.CurrencyEntity;
import ru.crynick.fas_currency_rates.model.internal.RateEntity;

import java.time.LocalDate;
import java.util.List;

public interface ProviderClient {

    List<RateEntity> getRates(List<CurrencyEntity> currencies, LocalDate date);
}
