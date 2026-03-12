package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.model.Persona;
import com.reto.reactivo.domain.port.in.ObtenerPersonasPorBootcampUseCase;
import com.reto.reactivo.domain.port.out.PersonaPersistencePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
public class ObtenerPersonasPorBootcampService implements ObtenerPersonasPorBootcampUseCase {

    private final PersonaPersistencePort repository;

    @Override
    public Flux<Persona> ejecutar(Long bootcampId) {
        return repository.findByBootcampId(bootcampId);
    }
}
