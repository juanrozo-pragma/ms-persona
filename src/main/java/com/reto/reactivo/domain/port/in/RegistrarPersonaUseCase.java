package com.reto.reactivo.domain.port.in;

import com.reto.reactivo.domain.model.Persona;
import reactor.core.publisher.Mono;

public interface RegistrarPersonaUseCase {
    Mono<Persona> ejecutar(String nombre, String correo, String documento);
}
