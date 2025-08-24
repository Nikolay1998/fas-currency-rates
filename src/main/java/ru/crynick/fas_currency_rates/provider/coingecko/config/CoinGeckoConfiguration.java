package ru.crynick.fas_currency_rates.provider.coingecko.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.client.RestClient;
import ru.crynick.fas_currency_rates.dao.CurrencyDao;
import ru.crynick.fas_currency_rates.provider.ProviderClient;
import ru.crynick.fas_currency_rates.provider.coingecko.impl.CoinGeckoClient;
import ru.crynick.fas_currency_rates.service.impl.RateHelper;

@Configuration
public class CoinGeckoConfiguration {
    @Bean
    public RestClient coingeckoRestClient() {
        //todo: move to property
        return RestClient.create();
    }

    @Bean
    @Order(value = 2)
    public ProviderClient coingeckoClient(RestClient coingeckoRestClient, RateHelper rateService, CurrencyDao currencyDao) {
        return new CoinGeckoClient(coingeckoRestClient, rateService, currencyDao);
    }
}
