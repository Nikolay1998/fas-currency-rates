package ru.crynick.fas_currency_rates;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FasCurrencyRatesApplication {

    public static void main(String[] args) {
        SpringApplication.run(FasCurrencyRatesApplication.class, args);
    }
}
