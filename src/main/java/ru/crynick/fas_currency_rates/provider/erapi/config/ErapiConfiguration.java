package ru.crynick.fas_currency_rates.provider.erapi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.client.RestClient;
import ru.crynick.fas_currency_rates.provider.ProviderClient;
import ru.crynick.fas_currency_rates.provider.erapi.impl.ErapiClient;

@Configuration
public class ErapiConfiguration {

    @Bean
    public RestClient erapiRestClient() {
        return RestClient.create("https://open.er-api.com/v6/latest/");
    }

    @Bean
    @Order(value = 1)
    public ProviderClient erapiClient(RestClient erapiRestClient) {
        return new ErapiClient(erapiRestClient);
    }
}
