package ru.crynick.fas_currency_rates.model.external;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
public class ErapiResponseDto {
    private String result;
    private long time_last_update_unix;
    private Map<String, BigDecimal> rates;
}
