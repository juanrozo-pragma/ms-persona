package com.reto.reactivo.domain.port.in;

import com.reto.reactivo.domain.model.Persona;
import reactor.core.publisher.Flux;

public interface ObtenerPersonasPorBootcampUseCase {
    Flux<Persona> ejecutar(Long bootcampId);
}
