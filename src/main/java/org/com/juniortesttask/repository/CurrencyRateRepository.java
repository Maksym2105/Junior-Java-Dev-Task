package org.com.juniortesttask.repository;

import org.com.juniortesttask.model.CurrencyRate;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CurrencyRateRepository extends ReactiveCrudRepository<CurrencyRate, Long> {
    Flux<CurrencyRate> findAllByType(String type);
    Mono<Void> deleteByCurrencyAndType(String currency, String type);
}


