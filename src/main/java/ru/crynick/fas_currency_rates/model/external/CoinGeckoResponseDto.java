package ru.crynick.fas_currency_rates.model.external;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
public class CoinGeckoResponseDto {
    private final Map<String, Map<String, BigDecimal>> rates;
}
