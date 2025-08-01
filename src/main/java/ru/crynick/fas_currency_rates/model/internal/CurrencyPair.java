package ru.crynick.fas_currency_rates.model.internal;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CurrencyPair {
    private CurrencyEntity from;
    private CurrencyEntity to;
}
