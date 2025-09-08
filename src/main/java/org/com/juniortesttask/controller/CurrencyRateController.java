package org.com.juniortesttask.controller;

import org.com.juniortesttask.service.CurrencyRateService;
import org.com.juniortesttask.service.CurrencyRateService.ResponseDto;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(path = "/currency-rates", produces = MediaType.APPLICATION_JSON_VALUE)
public class CurrencyRateController {

    private final CurrencyRateService currencyRateService;

    public CurrencyRateController(CurrencyRateService currencyRateService) {
        this.currencyRateService = currencyRateService;
    }

    @GetMapping
    public Mono<ResponseDto> getCurrencyRates() {
        return currencyRateService.getCurrencyRates();
    }
}


