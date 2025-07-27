package ru.crynick.fas_currency_rates.dao.impl;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import ru.crynick.fas_currency_rates.dao.CurrencyDao;
import ru.crynick.fas_currency_rates.model.internal.CurrencyEntity;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class CurrencyPostgresDao implements CurrencyDao {
    private final JdbcClient jdbcClient;

    public CurrencyPostgresDao(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public List<CurrencyEntity> getAll() {
        return jdbcClient.sql("select * from currency")
                .query(new CurrencyRowMapper()).list();
    }

    public static class CurrencyRowMapper implements RowMapper<CurrencyEntity> {

        @Override
        public CurrencyEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
            return CurrencyEntity.builder()
                    .id(rs.getLong("id"))
                    .fullName(rs.getString("full_name"))
                    .shortName(rs.getString("short_name"))
                    .isoCode(rs.getInt("iso_code"))
                    .symbol(rs.getString("symbol"))
                    .build();
        }
    }
}
