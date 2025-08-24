package ru.crynick.fas_currency_rates.provider.erapi.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import ru.crynick.fas_currency_rates.dao.CurrencyDao;
import ru.crynick.fas_currency_rates.model.external.ErapiResponseDto;
import ru.crynick.fas_currency_rates.model.internal.CurrencyEntity;
import ru.crynick.fas_currency_rates.model.internal.CurrencyPair;
import ru.crynick.fas_currency_rates.model.internal.RateEntity;
import ru.crynick.fas_currency_rates.provider.ProviderClient;
import ru.crynick.fas_currency_rates.service.impl.RateHelper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * <a href="https://www.exchangerate-api.com/docs/overview">Exchange-rate api</a>
 */
@Slf4j
public class ErapiClient implements ProviderClient {
    private final RestClient restClient;
    private final CurrencyDao currencyDao;
    private final RateHelper rateService;

    public ErapiClient(RestClient restClient, CurrencyDao currencyDao, RateHelper rateService) {
        this.restClient = restClient;
        this.currencyDao = currencyDao;
        this.rateService = rateService;
    }

    @Override
    public Map<CurrencyPair, RateEntity> getRates(Set<CurrencyPair> neededRates, LocalDate date) {
        CurrencyEntity baseCurrency = currencyDao.getById("USD"); //todo: move to property
        ErapiResponseDto erapiResponseDto = downloadRates(baseCurrency);
        Set<CurrencyEntity> currencies = getNeededCurrencies(neededRates);

        //todo: handle failed status
        Map<CurrencyPair, RateEntity> rates = new HashMap<>();
        for (CurrencyEntity currency : currencies) {
            if (currency.getId().equals(baseCurrency.getId())) {
                continue;
            }
            BigDecimal rate = erapiResponseDto.getRates().get(currency.getShortName());
            if (rate == null) {
                log.info("Currency {} is not found in Erapi response", currency.getShortName());
                continue;
            }

            RateEntity currentRate = RateEntity.builder()
                    .fromCurrencyId(baseCurrency.getId())
                    .toCurrencyId(currency.getId())
                    //todo: use response.date_update and next_update_date ?
                    .validFrom(LocalDate.now())
                    .validTo(LocalDate.now())
                    .rate(rate)
                    .build();

            rates.put(CurrencyPair.builder()
                    .from(baseCurrency)
                    .to(currency)
                    .build(), currentRate);
        }
        rates = rateService.getWithReversed(rates);

        return rates;
    }

    @Override
    public String getProviderName() {
        return "Erapi"; //todo
    }

    private Set<CurrencyEntity> getNeededCurrencies(Set<CurrencyPair> neededRates) {
        Set<CurrencyEntity> currencies = new HashSet<>();
        for (CurrencyPair neededRate : neededRates) {
            currencies.add(neededRate.getFrom());
            currencies.add(neededRate.getTo());
        }
        return currencies;
    }

    private ErapiResponseDto downloadRates(CurrencyEntity baseCurrency) {
        ResponseEntity<ErapiResponseDto> usd = restClient.get()
                .uri(baseCurrency.getShortName())
                .retrieve()
                .toEntity(ErapiResponseDto.class);
        //todo: check status and handle failed
        return usd.getBody();
    }
}
