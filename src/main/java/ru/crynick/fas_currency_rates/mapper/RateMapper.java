package ru.crynick.fas_currency_rates.mapper;

import org.springframework.stereotype.Component;
import ru.crynick.fas_currency_rates.model.external.RateDto;
import ru.crynick.fas_currency_rates.model.internal.RateEntity;

@Component
public class RateMapper {
    public RateDto toDto(RateEntity rateEntity) {
        return RateDto.builder()
                .fromCurrencyId(rateEntity.getFromCurrencyId())
                .toCurrencyId(rateEntity.getToCurrencyId())
                .rate(rateEntity.getRate())
                .build();
    }

}
