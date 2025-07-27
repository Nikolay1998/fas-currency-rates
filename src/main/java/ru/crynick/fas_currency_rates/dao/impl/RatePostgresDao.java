package ru.crynick.fas_currency_rates.dao.impl;

import org.springframework.jdbc.core.simple.JdbcClient;
import ru.crynick.fas_currency_rates.dao.RateDao;
import ru.crynick.fas_currency_rates.model.internal.RateEntity;

public class RatePostgresDao implements RateDao {
    private final JdbcClient jdbcClient;

    public RatePostgresDao(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public int save(RateEntity entity) {
        int updated = jdbcClient.sql("insert into rate values (:fromCurrencyId, :toCurrencyId, :validFrom, :validTo, :rate)")
                .param("fromCurrencyId", entity.getFromCurrencyId())
                .param("toCurrencyId", entity.getToCurrencyId())
                .param("validFrom", entity.getValidFrom())
                .param("validTo", entity.getValidTo())
                .param("rate", entity.getRate())
                .update();
        return updated;
    }
}
