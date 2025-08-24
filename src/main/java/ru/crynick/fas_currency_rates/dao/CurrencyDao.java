package ru.crynick.fas_currency_rates.dao;

import ru.crynick.fas_currency_rates.model.internal.CurrencyEntity;

import java.util.List;
import java.util.Set;

public interface CurrencyDao {
    List<CurrencyEntity> getAll();

    List<CurrencyEntity> enableAndGet(Set<String> ids);

    CurrencyEntity getById(String l);
}
