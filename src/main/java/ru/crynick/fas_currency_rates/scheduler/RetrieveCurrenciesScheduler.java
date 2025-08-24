package ru.crynick.fas_currency_rates.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.crynick.fas_currency_rates.dao.CurrencyDao;
import ru.crynick.fas_currency_rates.model.internal.CurrencyEntity;
import ru.crynick.fas_currency_rates.model.internal.CurrencyPair;
import ru.crynick.fas_currency_rates.service.RateService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@Slf4j
public class RetrieveCurrenciesScheduler {
    private final CurrencyDao currencyDao;
    private final RateService rateService;

    public RetrieveCurrenciesScheduler(CurrencyDao currencyDao, RateService rateService) {
        this.currencyDao = currencyDao;
        this.rateService = rateService;
    }

    @Scheduled(cron = "0 0 5 * * *")
    //todo: exclude weekends for fiat and prolong it instead of calling api
    public void retrieveCurrencies() {
        log.info("Job started...");
        Set<CurrencyPair> neededRates = getAllCurrencyPairs();
        rateService.downloadAndGetRates(neededRates);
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
