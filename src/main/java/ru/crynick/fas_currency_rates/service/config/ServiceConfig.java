package ru.crynick.fas_currency_rates.service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.crynick.fas_currency_rates.service.RateService;

@Configuration
public class ServiceConfig {
    @Bean
    public RateService rateService() {
        return new RateService();
    }
}
