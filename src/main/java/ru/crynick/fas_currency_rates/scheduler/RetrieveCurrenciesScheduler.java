package ru.crynick.fas_currency_rates.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.crynick.fas_currency_rates.dao.CurrencyDao;
import ru.crynick.fas_currency_rates.dao.RateDao;
import ru.crynick.fas_currency_rates.model.internal.CurrencyEntity;
import ru.crynick.fas_currency_rates.model.internal.CurrencyPair;
import ru.crynick.fas_currency_rates.model.internal.RateEntity;
import ru.crynick.fas_currency_rates.provider.ProviderClient;
import ru.crynick.fas_currency_rates.service.RateService;

import java.time.LocalDate;
import java.util.*;

@Component
@Slf4j
public class RetrieveCurrenciesScheduler {
    private final CurrencyDao currencyDao;
    private final RateDao rateDao;
    private final List<ProviderClient> providerClients;
    private final RateService rateService;

    public RetrieveCurrenciesScheduler(CurrencyDao currencyDao, RateDao rateDao, List<ProviderClient> providerClients, RateService rateService) {
        this.currencyDao = currencyDao;
        this.rateDao = rateDao;
        this.providerClients = providerClients;
        this.rateService = rateService;
    }

    @Scheduled(cron = "0 0 0 * * *")
    //todo: exclude weekends for fiat and prolong it instead of calling api
    public void retrieveCurrencies() {
        log.info("Retrieving currencies...");

        Set<CurrencyPair> neededRates = getAllCurrencyPairs();

        Map<CurrencyPair, RateEntity> rates = new HashMap<>();

        CurrencyEntity baseCurrency = currencyDao.getById(1L); //todo: move to property

        for (ProviderClient providerClient : providerClients) {
            if (neededRates.isEmpty()) {
                break;
            }
            Map<CurrencyPair, RateEntity> currentProviderRates = providerClient.getRates(neededRates, LocalDate.now());
            rates.putAll(currentProviderRates);
            neededRates.removeAll(rates.keySet());

            rateService.enrichWithCrossRates(neededRates, rates, baseCurrency);
            neededRates.removeAll(rates.keySet());
        }

        if (!neededRates.isEmpty()) {
            log.warn("Failed to get rates {}.", neededRates);
        }

        //todo: change to batch insert
        for (RateEntity rate : rates.values()) {
            rateDao.save(rate);
        }
    }

    private Set<CurrencyPair> getAllCurrencyPairs() {
        List<CurrencyEntity> currencies = currencyDao.getAll();
        Set<CurrencyPair> neededRates = new HashSet<>();
        for (CurrencyEntity currencyFrom : currencies) {
            for (CurrencyEntity currencyTo : currencies) {
                if (currencyFrom == currencyTo) {
                    continue;
                }
                neededRates.add(CurrencyPair.builder()
                        .from(currencyFrom)
                        .to(currencyTo)
                        .build());
            }
        }
        return neededRates;
    }

}
