package ru.crynick.fas_currency_rates.model.internal;

import lombok.Builder;
import lombok.Data;

@Data
@Builder(toBuilder = true)
public class CurrencyEntity {
    private String id;
    private String shortName;
    private String fullName;
    private String symbol;
    private Integer isoCode;
    private String coinGeckoCode;
    private boolean isCrypto;
}
