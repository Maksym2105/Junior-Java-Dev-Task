package org.com.juniortesttask.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import org.com.juniortesttask.model.CurrencyRate;
import org.com.juniortesttask.repository.CurrencyRateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class CurrencyRateService {

    private static final Logger log = LoggerFactory.getLogger(CurrencyRateService.class);

    private final WebClient webClient;
    private final CurrencyRateRepository currencyRateRepository;
    private final String fiatApiUrl;
    private final String cryptoApiUrl;

    public CurrencyRateService(
        WebClient webClient,
        CurrencyRateRepository currencyRateRepository,
        @Value("${currency.api.fiat}") String fiatApiUrl,
        @Value("${currency.api.crypto}") String cryptoApiUrl
    ) {
        this.webClient = webClient;
        this.currencyRateRepository = currencyRateRepository;
        this.fiatApiUrl = fiatApiUrl;
        this.cryptoApiUrl = cryptoApiUrl;
    }

    public Mono<ResponseDto> getCurrencyRates() {
        Mono<List<ItemDto>> fiat = fetchFiatRates()
            .switchIfEmpty(loadFromDb("fiat"))
            .onErrorResume(ex -> {
                log.warn("Fiat API failed: {}", ex.toString());
                return loadFromDb("fiat");
            });

        Mono<List<ItemDto>> crypto = fetchCryptoRates()
            .switchIfEmpty(loadFromDb("crypto"))
            .onErrorResume(ex -> {
                log.warn("Crypto API failed: {}", ex.toString());
                return loadFromDb("crypto");
            });

        return Mono.zip(fiat, crypto)
            .map(tuple -> new ResponseDto(tuple.getT1(), tuple.getT2()));
    }

    private Mono<List<ItemDto>> fetchFiatRates() {
        return webClient.get()
            .uri(fiatApiUrl)
            .header("X-API-KEY", "secret-key")
            .retrieve()
            .bodyToFlux(FiatItemDto.class)
            .map(dto -> new ItemDto(dto.currency(), dto.rate()))
            .flatMap(item -> saveAndMap(item, "fiat"))
            .collectList();
    }

    private Mono<List<ItemDto>> fetchCryptoRates() {
        return webClient.get()
            .uri(cryptoApiUrl)
            .retrieve()
            .bodyToFlux(CryptoItemDto.class)
            .map(dto -> new ItemDto(dto.name(), dto.value()))
            .flatMap(item -> saveAndMap(item, "crypto"))
            .collectList();
    }

    private Mono<ItemDto> saveAndMap(ItemDto item, String type) {
        CurrencyRate entity = new CurrencyRate();
        entity.setCurrency(item.currency());
        entity.setRate(item.rate());
        entity.setType(type);
        entity.setUpdatedAt(OffsetDateTime.now());
        return currencyRateRepository.deleteByCurrencyAndType(item.currency(), type)
            .then(currencyRateRepository.save(entity))
            .map(saved -> new ItemDto(saved.getCurrency(), saved.getRate()));
    }

    private Mono<List<ItemDto>> loadFromDb(String type) {
        return currencyRateRepository.findAllByType(type)
            .map(cr -> new ItemDto(cr.getCurrency(), cr.getRate()))
            .collectList();
    }

    public record ItemDto(String currency, BigDecimal rate) {}

    public record ResponseDto(List<ItemDto> fiat, List<ItemDto> crypto) {}

    public record FiatItemDto(String currency, BigDecimal rate) {}
    public record CryptoItemDto(String name, BigDecimal value) {}
}


