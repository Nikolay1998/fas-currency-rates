package ru.crynick.fas_currency_rates.service;

import ru.crynick.fas_currency_rates.model.external.CurrencyIdPairDto;
import ru.crynick.fas_currency_rates.model.internal.CurrencyPair;
import ru.crynick.fas_currency_rates.model.internal.RateEntity;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface RateService {
    List<RateEntity> getRates(Set<CurrencyIdPairDto> neededCurrencyPairIds);

    Collection<RateEntity> downloadAndGetRates(Set<CurrencyPair> neededRates);

}
