package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.model.Persona;
import com.reto.reactivo.domain.port.out.PersonaPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

class ObtenerPersonasPorBootcampServiceTest {

    @Mock
    PersonaPersistencePort repository;
    @InjectMocks
    ObtenerPersonasPorBootcampService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new ObtenerPersonasPorBootcampService(repository);
    }

    @Test
    void retornaPersonasPorBootcamp() {
        Persona persona1 = new Persona(1L, "Juan", "juan@mail.com", "123");
        Persona persona2 = new Persona(2L, "Ana", "ana@mail.com", "456");
        when(repository.findByBootcampId(anyLong())).thenReturn(Flux.fromIterable(Arrays.asList(persona1, persona2)));
        StepVerifier.create(service.ejecutar(10L))
                .expectNext(persona1)
                .expectNext(persona2)
                .verifyComplete();
    }

    @Test
    void retornaListaVaciaSiNoHayPersonas() {
        when(repository.findByBootcampId(anyLong())).thenReturn(Flux.empty());
        StepVerifier.create(service.ejecutar(99L))
                .verifyComplete();
    }
}