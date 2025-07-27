package ru.crynick.fas_currency_rates.provider.erapi.impl;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import ru.crynick.fas_currency_rates.model.external.ErapiResponseDto;
import ru.crynick.fas_currency_rates.model.internal.CurrencyEntity;
import ru.crynick.fas_currency_rates.model.internal.RateEntity;
import ru.crynick.fas_currency_rates.provider.ProviderClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * <a href="https://www.exchangerate-api.com/docs/overview">Exchange-rate api</a>
 */
public class ErapiClient implements ProviderClient {
    private final RestClient restClient;

    public ErapiClient(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public List<RateEntity> getRates(List<CurrencyEntity> currencies, LocalDate date) {
        ErapiResponseDto erapiResponseDto = downloadRates();
        //todo: handle failed status
        List<RateEntity> rateEntities = new ArrayList<>();
        for (CurrencyEntity currency : currencies) {
            BigDecimal rate = erapiResponseDto.getRates().get(currency.getShortName());
            if (rate != null) {
                rateEntities.add(RateEntity.builder()
                        .fromCurrencyId(1L)
                        .toCurrencyId(currency.getId())
                        //todo: use response.date_update and next_update_date ?
                        .validFrom(LocalDate.now())
                        .validTo(LocalDate.now())
                        .rate(rate)
                        .build());
            }
        }
        //todo: calculate cross-rates or call with different base currency
        return rateEntities;
    }

    private ErapiResponseDto downloadRates() {
        ResponseEntity<ErapiResponseDto> usd = restClient.get()
                .uri("USD")
                .retrieve()
                .toEntity(ErapiResponseDto.class);
        //todo: check status and handle failed
        return usd.getBody();
    }
}
