package ru.crynick.fas_currency_rates.model.external;

import lombok.Data;

@Data
public class CurrencyIdPairDto {
    private final String fromId;
    private final String toId;
}
