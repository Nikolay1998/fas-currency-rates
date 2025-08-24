package ru.crynick.fas_currency_rates.dao;

import org.apache.commons.lang3.tuple.Pair;
import ru.crynick.fas_currency_rates.model.external.CurrencyIdPairDto;
import ru.crynick.fas_currency_rates.model.internal.RateEntity;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface RateDao {
    RateEntity save(RateEntity entity);

    Collection<RateEntity> saveAll(Collection<RateEntity> entities);

    List<RateEntity> getAllByCurrencyPairs(Set<CurrencyIdPairDto> neededCurrencyPairIds);
}
