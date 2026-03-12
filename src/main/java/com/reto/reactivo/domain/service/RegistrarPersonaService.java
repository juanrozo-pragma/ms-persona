package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.exception.PersonaException;
import com.reto.reactivo.domain.model.Persona;
import com.reto.reactivo.domain.port.in.RegistrarPersonaUseCase;
import com.reto.reactivo.domain.port.out.PersonaPersistencePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class RegistrarPersonaService implements RegistrarPersonaUseCase {

    private final PersonaPersistencePort repository;

    @Override
    public Mono<Persona> ejecutar(String nombre, String correo, String documento) {
        return repository.existsByCorreo(correo)
                .flatMap(existeCorreo -> {
                    if (Boolean.TRUE.equals(existeCorreo))
                        return Mono.error(new PersonaException("Ya existe una persona con el correo: " + correo));
                    return repository.existsByDocumento(documento);
                })
                .flatMap(existeDoc -> {
                    if (Boolean.TRUE.equals(existeDoc))
                        return Mono.error(new PersonaException("Ya existe una persona con el documento: " + documento));
                    return repository.save(new Persona(null, nombre, correo, documento));
                });
    }
}
