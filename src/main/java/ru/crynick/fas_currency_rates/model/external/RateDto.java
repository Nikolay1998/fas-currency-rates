package ru.crynick.fas_currency_rates.model.external;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class RateDto {
    private String fromCurrencyId;
    private String toCurrencyId;
    //    private LocalDate validFrom;
//    private LocalDate validTo;
    private BigDecimal rate;
}
