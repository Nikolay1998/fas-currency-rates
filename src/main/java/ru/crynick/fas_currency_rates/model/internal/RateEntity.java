package ru.crynick.fas_currency_rates.model.internal;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder(toBuilder = true)
public class RateEntity {
    private Long id;
    private String fromCurrencyId;
    private String toCurrencyId;
    private LocalDate validFrom;
    private LocalDate validTo;
    private BigDecimal rate;
}
