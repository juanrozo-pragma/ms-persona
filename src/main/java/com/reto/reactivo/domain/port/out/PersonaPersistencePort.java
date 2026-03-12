package com.reto.reactivo.domain.port.out;

import com.reto.reactivo.domain.model.Persona;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PersonaPersistencePort {
    Mono<Persona> save(Persona persona);
    Mono<Persona> findById(Long id);
    Mono<Boolean> existsByCorreo(String correo);
    Mono<Boolean> existsByDocumento(String documento);
    Flux<Long> findBootcampIdsByPersonaId(Long personaId);
    Mono<Long> countInscripcionesByPersonaId(Long personaId);
    Mono<Void> saveInscripcion(Long personaId, Long bootcampId);
    Mono<Boolean> existsInscripcion(Long personaId, Long bootcampId);
    Flux<Persona> findByBootcampId(Long bootcampId);
}
