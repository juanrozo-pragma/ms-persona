package com.reto.reactivo.domain.port.in;

import reactor.core.publisher.Mono;

public interface InscribirseBootcampUseCase {
    Mono<Void> ejecutar(Long personaId, Long bootcampId);
}
