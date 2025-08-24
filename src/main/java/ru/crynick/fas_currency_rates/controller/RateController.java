package ru.crynick.fas_currency_rates.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.crynick.fas_currency_rates.mapper.RateMapper;
import ru.crynick.fas_currency_rates.model.external.CurrencyIdPairDto;
import ru.crynick.fas_currency_rates.model.external.RateDto;
import ru.crynick.fas_currency_rates.model.internal.RateEntity;
import ru.crynick.fas_currency_rates.service.RateService;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
public class RateController {
    private final RateService rateService;
    private final RateMapper rateMapper;

    public RateController(RateService rateService, RateMapper rateMapper) {
        this.rateService = rateService;
        this.rateMapper = rateMapper;
    }

    @PostMapping("/rates")
    public Set<RateDto> getRates(@RequestBody Set<CurrencyIdPairDto> currencyPairs) {
        List<RateEntity> rates = rateService.getRates(currencyPairs);
        return rates.stream().map(rateMapper::toDto).collect(Collectors.toSet());
    }

}
