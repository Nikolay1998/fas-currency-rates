package ru.crynick.fas_currency_rates.dao.impl;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSourceUtils;
import org.springframework.jdbc.core.simple.JdbcClient;
import ru.crynick.fas_currency_rates.dao.RateDao;
import ru.crynick.fas_currency_rates.model.external.CurrencyIdPairDto;
import ru.crynick.fas_currency_rates.model.internal.RateEntity;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class RatePostgresDao implements RateDao {

    private final JdbcClient jdbcClient;
    private final NamedParameterJdbcTemplate namedJdbcTemplate;
    private final RateRowMapper rowMapper = new RateRowMapper();


    private static final String INSERT_SQL = """
            insert into rate(from_currency_id, to_currency_id, valid_from, valid_to, rate) 
            values (:fromCurrencyId, :toCurrencyId, :validFrom, :validTo, :rate)
            """;

    public RatePostgresDao(JdbcClient jdbcClient, NamedParameterJdbcTemplate namedJdbcTemplate) {
        this.jdbcClient = jdbcClient;
        this.namedJdbcTemplate = namedJdbcTemplate;
    }

    @Override
    public RateEntity save(RateEntity entity) {
        int updated = jdbcClient.sql(INSERT_SQL)
                .param("fromCurrencyId", entity.getFromCurrencyId())
                .param("toCurrencyId", entity.getToCurrencyId())
                .param("validFrom", entity.getValidFrom())
                .param("validTo", entity.getValidTo())
                .param("rate", entity.getRate())
                .update();
        if (updated > 0) {
            return entity;
        }
        return null;
    }

    @Override
    public Collection<RateEntity> saveAll(Collection<RateEntity> entities) {
        int[] ints = namedJdbcTemplate.batchUpdate(INSERT_SQL, SqlParameterSourceUtils.createBatch(entities));
        if (Arrays.stream(ints).allMatch(a -> a == 1)) {
            return entities;
        }
        return null;
    }

    @Override
    public List<RateEntity> getAllByCurrencyPairs(Set<CurrencyIdPairDto> neededCurrencyPairIds) {
        LocalDate now = LocalDate.now();
//        SqlParameterSource parameters = new MapSqlParameterSource(
//                "pairs", currencyPairIds.stream().map(p -> p.getLeft() + "_" + p.getRight()).toArray()
//        );

        List<String> pairValues = neededCurrencyPairIds.stream()
                .map(p -> p.getFromId() + "_" + p.getToId())
                .toList();
        return namedJdbcTemplate.query(
                "select * from rate where currency_pair in (:pairs) and :now between valid_from and valid_to",
                Map.of(
                        "pairs", pairValues,
                        "now", now
                ),
                rowMapper
        );
    }

//    public static class ExtendedRateRowMapper implements RowMapper<RateExtendedEntity> {
//
//        @Override
//        public RateExtendedEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
//            RateExtendedEntity.builder()
//                    .fromCurrency(
//                            CurrencyEntity.builder()
//                                    .id(rs.getLong(""))
//                    )
//            return null;
//        }
//    }

    public static class RateRowMapper implements RowMapper<RateEntity> {

        @Override
        public RateEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
            return RateEntity.builder()
                    .id(rs.getLong("id"))
                    .validFrom(rs.getObject("valid_from", LocalDate.class))
                    .validTo(rs.getObject("valid_to", LocalDate.class))
                    .fromCurrencyId(rs.getString("from_currency_id"))
                    .toCurrencyId(rs.getString("to_currency_id"))
                    .rate(rs.getBigDecimal("rate"))
                    .build();
        }
    }
}
