package ru.crynick.fas_currency_rates.service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.crynick.fas_currency_rates.dao.CurrencyDao;
import ru.crynick.fas_currency_rates.dao.RateDao;
import ru.crynick.fas_currency_rates.provider.ProviderClient;
import ru.crynick.fas_currency_rates.service.RateService;
import ru.crynick.fas_currency_rates.service.impl.RateHelper;
import ru.crynick.fas_currency_rates.service.impl.RateServiceImpl;

import java.util.List;

@Configuration
public class ServiceConfig {
    @Bean
    public RateHelper rateHelper() {
        return new RateHelper();
    }

    @Bean
    public RateService rateService(
            RateHelper rateHelper,
            CurrencyDao currencyDao,
            List<ProviderClient> providerClients,
            RateDao rateDao
    ) {
        return new RateServiceImpl(rateHelper, currencyDao, providerClients, rateDao);
    }
}
