package ru.crynick.fas_currency_rates.dao.impl;

import org.springframework.jdbc.core.simple.JdbcClient;
import ru.crynick.fas_currency_rates.dao.RateDao;
import ru.crynick.fas_currency_rates.model.internal.RateEntity;

public class RatePostgresDao implements RateDao {

    private final JdbcClient jdbcClient;

    private static final String INSERT_SQL = """
            insert into rate(from_currency_id, to_currency_id, valid_from, valid_to, rate) 
            values (:fromCurrencyId, :toCurrencyId, :validFrom, :validTo, :rate)
            """;

    public RatePostgresDao(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public int save(RateEntity entity) {
        int updated = jdbcClient.sql(INSERT_SQL)
                .param("fromCurrencyId", entity.getFromCurrencyId())
                .param("toCurrencyId", entity.getToCurrencyId())
                .param("validFrom", entity.getValidFrom())
                .param("validTo", entity.getValidTo())
                .param("rate", entity.getRate())
                .update();
        return updated;
    }
}
