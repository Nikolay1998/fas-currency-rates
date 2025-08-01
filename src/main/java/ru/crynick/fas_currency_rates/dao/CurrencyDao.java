package ru.crynick.fas_currency_rates.dao;

import ru.crynick.fas_currency_rates.model.internal.CurrencyEntity;

import java.util.List;

public interface CurrencyDao {
    List<CurrencyEntity> getAll();

    CurrencyEntity getById(long l);
}
