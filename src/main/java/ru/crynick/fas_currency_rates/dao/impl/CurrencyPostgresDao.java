package ru.crynick.fas_currency_rates.dao.impl;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import ru.crynick.fas_currency_rates.dao.CurrencyDao;
import ru.crynick.fas_currency_rates.model.internal.CurrencyEntity;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

public class CurrencyPostgresDao implements CurrencyDao {
    private final JdbcClient jdbcClient;

    public CurrencyPostgresDao(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public List<CurrencyEntity> getAll() {
        return jdbcClient.sql("select * from currency where is_enabled = true")
                .query(new CurrencyRowMapper()).list();
    }

    @Override
    public List<CurrencyEntity> enableAndGet(Set<String> ids) {
        return jdbcClient.sql("update currency set is_enabled = true where id in (:ids) returning *")
                .param("ids", ids)
                .query(new CurrencyRowMapper())
                .list();
    }

    @Override
    public CurrencyEntity getById(String id) {
        return jdbcClient.sql("select * from currency where id = :id")
                .param("id", id)
                .query(new CurrencyRowMapper())
                .single();
    }

    public static class CurrencyRowMapper implements RowMapper<CurrencyEntity> {

        @Override
        public CurrencyEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
            return CurrencyEntity.builder()
                    .id(rs.getString("id"))
                    .fullName(rs.getString("full_name"))
                    .shortName(rs.getString("short_name"))
                    .isoCode(rs.getInt("iso_code"))
                    .symbol(rs.getString("symbol"))
                    .coinGeckoCode(rs.getString("coingecko_code"))
                    .isCrypto(rs.getBoolean("is_crypto"))
                    .build();
        }
    }
}
