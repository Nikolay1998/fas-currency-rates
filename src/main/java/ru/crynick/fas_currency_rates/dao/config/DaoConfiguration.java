package ru.crynick.fas_currency_rates.dao.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;
import ru.crynick.fas_currency_rates.dao.RateDao;
import ru.crynick.fas_currency_rates.dao.impl.RatePostgresDao;

@Configuration
public class DaoConfiguration {
    @Bean
    public RateDao ratePostgresDao(JdbcClient jdbcClient) {
        return new RatePostgresDao(jdbcClient);
    }
}
