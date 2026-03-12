package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.exception.PersonaException;
import com.reto.reactivo.domain.model.Persona;
import com.reto.reactivo.domain.port.out.PersonaPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class RegistrarPersonaServiceTest {

    @Mock
    PersonaPersistencePort repository;
    @InjectMocks
    RegistrarPersonaService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new RegistrarPersonaService(repository);
    }

    @Test
    void registroExitoso() {
        when(repository.existsByCorreo(anyString())).thenReturn(Mono.just(false));
        when(repository.existsByDocumento(anyString())).thenReturn(Mono.just(false));
        Persona persona = new Persona(null, "Juan", "juan@mail.com", "123");
        Persona personaGuardada = persona.withId(1L);
        when(repository.save(any(Persona.class))).thenReturn(Mono.just(personaGuardada));
        StepVerifier.create(service.ejecutar("Juan", "juan@mail.com", "123"))
                .expectNextMatches(p -> p.getId().equals(1L) && p.getNombre().equals("Juan"))
                .verifyComplete();
    }

    @Test
    void correoDuplicado() {
        when(repository.existsByCorreo(anyString())).thenReturn(Mono.just(true));
        StepVerifier.create(service.ejecutar("Juan", "juan@mail.com", "123"))
                .expectErrorMatches(e -> e instanceof PersonaException && e.getMessage().contains("correo"))
                .verify();
    }

    @Test
    void documentoDuplicado() {
        when(repository.existsByCorreo(anyString())).thenReturn(Mono.just(false));
        when(repository.existsByDocumento(anyString())).thenReturn(Mono.just(true));
        StepVerifier.create(service.ejecutar("Juan", "juan@mail.com", "123"))
                .expectErrorMatches(e -> e instanceof PersonaException && e.getMessage().contains("documento"))
                .verify();
    }
}