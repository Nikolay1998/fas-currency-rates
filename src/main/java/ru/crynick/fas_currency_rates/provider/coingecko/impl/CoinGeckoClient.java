package ru.crynick.fas_currency_rates.provider.coingecko.impl;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import ru.crynick.fas_currency_rates.dao.CurrencyDao;
import ru.crynick.fas_currency_rates.model.external.CoinGeckoResponseDto;
import ru.crynick.fas_currency_rates.model.internal.CurrencyEntity;
import ru.crynick.fas_currency_rates.model.internal.CurrencyPair;
import ru.crynick.fas_currency_rates.model.internal.RateEntity;
import ru.crynick.fas_currency_rates.provider.ProviderClient;
import ru.crynick.fas_currency_rates.service.impl.RateHelper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class CoinGeckoClient implements ProviderClient {

    private final RestClient restClient;
    private final RateHelper rateService;
    private final CurrencyDao currencyDao;


    public CoinGeckoClient(RestClient restClient, RateHelper rateService, CurrencyDao currencyDao) {
        this.restClient = restClient;
        this.rateService = rateService;
        this.currencyDao = currencyDao;
    }

    @Override
    public Map<CurrencyPair, RateEntity> getRates(Set<CurrencyPair> neededRates, LocalDate date) {
        log.info("Starting getting rates");
        Set<CurrencyEntity> cryptoCurrencies = new HashSet<>();
        Set<CurrencyEntity> fiatCurrencies = new HashSet<>();
        for (CurrencyPair currencyPair : neededRates) {
            if (!currencyPair.getFrom().isCrypto() && !currencyPair.getTo().isCrypto()) {
                continue;
            }
            if (currencyPair.getFrom().isCrypto()) {
                cryptoCurrencies.add(currencyPair.getFrom());
            } else {
                fiatCurrencies.add(currencyPair.getFrom());
            }

            if (currencyPair.getTo().isCrypto()) {
                cryptoCurrencies.add(currencyPair.getTo());
            } else {
                fiatCurrencies.add(currencyPair.getTo());
            }
        }

        CoinGeckoResponseDto coinGeckoResponseDto = downloadRates(
                cryptoCurrencies.stream().map(this::getCoinGeckoCode).collect(Collectors.toSet()),
                fiatCurrencies.stream().map(this::getCoinGeckoCode).collect(Collectors.toSet())
        );


        Map<CurrencyPair, RateEntity> rates = processResponse(coinGeckoResponseDto, cryptoCurrencies, fiatCurrencies);

        rates = rateService.getWithReversed(rates);
        return rates;
    }

    @Override
    public String getProviderName() {
        return "Coingecko"; //todo
    }

    private Map<CurrencyPair, RateEntity> processResponse(CoinGeckoResponseDto coinGeckoResponseDto, Set<CurrencyEntity> cryptoCurrencies, Set<CurrencyEntity> fiatCurrencies) {
        Map<CurrencyPair, RateEntity> rates = new HashMap<>();

        for (CurrencyEntity fromCurrency : cryptoCurrencies) {
            String coinGeckoCode = getCoinGeckoCode(fromCurrency);
            Map<String, BigDecimal> ratesFromCurrency = coinGeckoResponseDto.getRates().get(coinGeckoCode);
            if (ratesFromCurrency == null) {
                continue;
            }
            for (CurrencyEntity toCurrency : fiatCurrencies) {
                BigDecimal rate = ratesFromCurrency.get(getCoinGeckoCode(toCurrency));
                if (rate != null) {
                    CurrencyPair currencyPair = CurrencyPair.builder().from(fromCurrency).to(toCurrency).build();
                    RateEntity rateEntity = RateEntity.builder()
                            .fromCurrencyId(fromCurrency.getId())
                            .toCurrencyId(toCurrency.getId())
                            .rate(rate)
                            .validFrom(LocalDate.now(ZoneOffset.UTC))
                            .validTo(LocalDate.now(ZoneOffset.UTC))
                            .build();
                    rates.put(currencyPair, rateEntity);
                }
            }
        }
        return rates;
    }

    private String getCoinGeckoCode(CurrencyEntity c) {
        return ObjectUtils.firstNonNull(c.getCoinGeckoCode(), c.getShortName()).toLowerCase();
    }

    private CoinGeckoResponseDto downloadRates(Set<String> cryptoCurrenciesSet, Set<String> fiatCurrenciesSet) {
        String cryptoCurrencies = String.join(",", cryptoCurrenciesSet);
        String fiatCurrencies = String.join(",", fiatCurrenciesSet);
        ResponseEntity<Map<String, Map<String, BigDecimal>>> entity = restClient.get()
                .uri("https://api.coingecko.com/api/v3/simple/price?ids={cryptoCurrencies}&vs_currencies={fiatCurrencies}", cryptoCurrencies, fiatCurrencies)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {
                });
        return new CoinGeckoResponseDto(entity.getBody());
    }
}
