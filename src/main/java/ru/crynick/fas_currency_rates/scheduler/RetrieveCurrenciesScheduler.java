package ru.crynick.fas_currency_rates.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.crynick.fas_currency_rates.dao.CurrencyDao;
import ru.crynick.fas_currency_rates.dao.RateDao;
import ru.crynick.fas_currency_rates.model.internal.CurrencyEntity;
import ru.crynick.fas_currency_rates.model.internal.RateEntity;
import ru.crynick.fas_currency_rates.provider.ProviderClient;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class RetrieveCurrenciesScheduler {
    private final CurrencyDao currencyDao;
    private final RateDao rateDao;
    private final List<ProviderClient> providerClients;

    public RetrieveCurrenciesScheduler(CurrencyDao currencyDao, RateDao rateDao, List<ProviderClient> providerClients) {
        this.currencyDao = currencyDao;
        this.rateDao = rateDao;
        this.providerClients = providerClients;
    }

    @Scheduled(cron = "0 0 0 * * *")
    //todo: exclude weekends for fiat and prolong it instead of calling api
    public void retrieveCurrencies() {
        log.info("Retrieving currencies...");
        List<CurrencyEntity> currencies = currencyDao.getAll();
        List<RateEntity> rates = new ArrayList<>();
        //todo: change logic of handling multiple providerClients
        for (ProviderClient providerClient : providerClients) {
            rates = providerClient.getRates(currencies, LocalDate.now());
        }
        //todo: change to batch insert
        for (RateEntity rate : rates) {
           rateDao.save(rate);
        }
    }
}
