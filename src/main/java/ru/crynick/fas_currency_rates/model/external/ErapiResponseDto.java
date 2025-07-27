package ru.crynick.fas_currency_rates.model.external;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
public class ErapiResponseDto {
    private String result;
    private long time_last_update_unix;
    //todo: time_next_update_unix, base_code
    private Map<String, BigDecimal> rates;
}
