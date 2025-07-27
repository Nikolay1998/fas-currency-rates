package ru.crynick.fas_currency_rates.dao;

import ru.crynick.fas_currency_rates.model.internal.RateEntity;

public interface RateDao {
    int save(RateEntity entity);
}
