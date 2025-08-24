package ru.crynick.fas_currency_rates.service.impl;

import lombok.extern.slf4j.Slf4j;
import ru.crynick.fas_currency_rates.dao.CurrencyDao;
import ru.crynick.fas_currency_rates.dao.RateDao;
import ru.crynick.fas_currency_rates.model.external.CurrencyIdPairDto;
import ru.crynick.fas_currency_rates.model.internal.CurrencyEntity;
import ru.crynick.fas_currency_rates.model.internal.CurrencyPair;
import ru.crynick.fas_currency_rates.model.internal.RateEntity;
import ru.crynick.fas_currency_rates.provider.ProviderClient;
import ru.crynick.fas_currency_rates.service.RateService;

import java.time.LocalDate;
import java.util.*;

@Slf4j
public class RateServiceImpl implements RateService {
    private final RateHelper rateHelper;
    private final CurrencyDao currencyDao;
    private final List<ProviderClient> providerClients;
    private final RateDao rateDao;

    public RateServiceImpl(RateHelper rateHelper, CurrencyDao currencyDao, List<ProviderClient> providerClients, RateDao rateDao) {
        this.rateHelper = rateHelper;
        this.currencyDao = currencyDao;
        this.providerClients = providerClients;
        this.rateDao = rateDao;
    }


    @Override
    public List<RateEntity> getRates(Set<CurrencyIdPairDto> neededCurrencyPairIds) {
        log.info("Starting getting rates");
        List<RateEntity> fromDatabase = rateDao.getAllByCurrencyPairs(neededCurrencyPairIds);

        for (RateEntity rate : fromDatabase) {
            neededCurrencyPairIds.remove(new CurrencyIdPairDto(rate.getFromCurrencyId(), rate.getToCurrencyId()));
        }
        if (!neededCurrencyPairIds.isEmpty()) {
            log.info("Found new currency pairs not stored in DB {}", neededCurrencyPairIds);
            Collection<RateEntity> downloaded = downloadAndGetRates(currencyPairFromIds(neededCurrencyPairIds));
            fromDatabase.addAll(downloaded);
        }

        return fromDatabase;
    }

    private Set<CurrencyPair> currencyPairFromIds(Set<CurrencyIdPairDto> neededCurrencyPairIds) {
        Set<CurrencyPair> currencyPairs = new HashSet<>();
        Set<String> currencyIds = new HashSet<>();
        for (CurrencyIdPairDto neededCurrencyPairId : neededCurrencyPairIds) {
            currencyIds.add(neededCurrencyPairId.getFromId());
            currencyIds.add(neededCurrencyPairId.getToId());
        }

        List<CurrencyEntity> currencies = currencyDao.enableAndGet(currencyIds);

        Map<String, CurrencyEntity> idToCurrency = new HashMap<>();
        for (CurrencyEntity cur : currencies) {
            idToCurrency.put(cur.getId(), cur);
        }

        for (CurrencyIdPairDto neededCurrencyPairId : neededCurrencyPairIds) {
            currencyPairs.add(CurrencyPair.builder()
                    .from(idToCurrency.get(neededCurrencyPairId.getFromId()))
                    .to(idToCurrency.get(neededCurrencyPairId.getToId()))
                    .build());
        }

        return currencyPairs;
    }

    @Override
    public Collection<RateEntity> downloadAndGetRates(Set<CurrencyPair> neededRates) {
        log.info("Retrieving currencies from providers");
        long startMillis = System.currentTimeMillis();

        Map<CurrencyPair, RateEntity> rates = new HashMap<>();

        CurrencyEntity baseCurrency = currencyDao.getById("USD"); //todo: move to property

        Set<CurrencyPair> remainedRates = new HashSet<>(neededRates);
        for (ProviderClient providerClient : providerClients) {
            if (remainedRates.isEmpty()) {
                log.info("Found all needed rates");
                break;
            }
            log.info("Retrieving currencies from {}", providerClient.getProviderName());
            Map<CurrencyPair, RateEntity> currentProviderRates = providerClient.getRates(neededRates, LocalDate.now());
            rates.putAll(currentProviderRates);
            remainedRates.removeAll(rates.keySet());

            rateHelper.enrichWithCrossRates(remainedRates, rates, baseCurrency);
            remainedRates.removeAll(rates.keySet());
        }

        if (!remainedRates.isEmpty()) {
            log.warn("Failed to get rates {}.", neededRates);
        }

        rates.keySet().retainAll(neededRates);

        long finishMillis = System.currentTimeMillis();

        log.info("Retrieving currencies took {}ms", finishMillis - startMillis);

        return rateDao.saveAll(rates.values());
    }
}
