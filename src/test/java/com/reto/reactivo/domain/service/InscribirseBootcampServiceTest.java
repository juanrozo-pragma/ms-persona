package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.exception.PersonaException;
import com.reto.reactivo.domain.model.Persona;
import com.reto.reactivo.domain.port.out.BootcampClientPort;
import com.reto.reactivo.domain.port.out.PersonaPersistencePort;
import com.reto.reactivo.infrastructure.dto.BootcampDetalleDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

class InscribirseBootcampServiceTest {

    @Mock
    PersonaPersistencePort repository;
    @Mock
    BootcampClientPort bootcampClient;
    @InjectMocks
    InscribirseBootcampService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new InscribirseBootcampService(repository, bootcampClient);
    }

    @Test
    void personaNoExiste() {
        when(repository.findById(anyLong())).thenReturn(Mono.empty());
        StepVerifier.create(service.ejecutar(1L, 1L))
                .expectErrorMatches(e -> e instanceof PersonaException && e.getMessage().contains("Persona no encontrada"))
                .verify();
    }

    @Test
    void personaYaInscrita() {
        Persona persona = new Persona(1L, "Juan", "juan@mail.com", "123");
        when(repository.findById(anyLong())).thenReturn(Mono.just(persona));
        when(repository.existsInscripcion(anyLong(), anyLong())).thenReturn(Mono.just(true));
        StepVerifier.create(service.ejecutar(1L, 1L))
                .expectErrorMatches(e -> e instanceof PersonaException && e.getMessage().contains("ya está inscrita"))
                .verify();
    }

    @Test
    void personaMaximoInscripciones() {
        Persona persona = new Persona(1L, "Juan", "juan@mail.com", "123");
        when(repository.findById(anyLong())).thenReturn(Mono.just(persona));
        when(repository.existsInscripcion(anyLong(), anyLong())).thenReturn(Mono.just(false));
        when(repository.countInscripcionesByPersonaId(anyLong())).thenReturn(Mono.just(5L));
        StepVerifier.create(service.ejecutar(1L, 1L))
                .expectErrorMatches(e -> e instanceof PersonaException && e.getMessage().contains("más de 5 bootcamps"))
                .verify();
    }

    @Test
    void bootcampNoExiste() {
        Persona persona = new Persona(1L, "Juan", "juan@mail.com", "123");
        when(repository.findById(anyLong())).thenReturn(Mono.just(persona));
        when(repository.existsInscripcion(anyLong(), anyLong())).thenReturn(Mono.just(false));
        when(repository.countInscripcionesByPersonaId(anyLong())).thenReturn(Mono.just(1L));
        when(bootcampClient.obtenerBootcampPorId(anyLong())).thenReturn(Mono.empty());
        StepVerifier.create(service.ejecutar(1L, 1L))
                .expectErrorMatches(e -> e instanceof PersonaException && e.getMessage().contains("Bootcamp no encontrado"))
                .verify();
    }

    @Test
    void fechasSolapadas() {
        BootcampDetalleDto nuevo = new BootcampDetalleDto();
        nuevo.setFechaLanzamiento(LocalDate.now());
        nuevo.setDuracion(10);
        BootcampDetalleDto existente = new BootcampDetalleDto();
        existente.setFechaLanzamiento(LocalDate.now().plusDays(5));
        existente.setDuracion(10);
        Persona persona = new Persona(1L, "Juan", "juan@mail.com", "123");
        when(repository.findById(anyLong())).thenReturn(Mono.just(persona));
        when(repository.existsInscripcion(anyLong(), anyLong())).thenReturn(Mono.just(false));
        when(repository.countInscripcionesByPersonaId(anyLong())).thenReturn(Mono.just(1L));
        when(bootcampClient.obtenerBootcampPorId(anyLong())).thenReturn(Mono.just(nuevo));
        when(repository.findBootcampIdsByPersonaId(anyLong())).thenReturn(Flux.just(2L));
        when(bootcampClient.obtenerBootcampsPorIds(any(Set.class))).thenReturn(Flux.just(existente));
        StepVerifier.create(service.ejecutar(1L, 1L))
                .expectErrorMatches(e -> e instanceof PersonaException && e.getMessage().contains("solapa en fechas"))
                .verify();
    }

    @Test
    void inscripcionExitosa() {
        BootcampDetalleDto nuevo = new BootcampDetalleDto();
        nuevo.setFechaLanzamiento(LocalDate.now());
        nuevo.setDuracion(10);
        BootcampDetalleDto existente = new BootcampDetalleDto();
        existente.setFechaLanzamiento(LocalDate.now().plusDays(20));
        existente.setDuracion(10);
        Persona persona = new Persona(1L, "Juan", "juan@mail.com", "123");
        when(repository.findById(anyLong())).thenReturn(Mono.just(persona));
        when(repository.existsInscripcion(anyLong(), anyLong())).thenReturn(Mono.just(false));
        when(repository.countInscripcionesByPersonaId(anyLong())).thenReturn(Mono.just(1L));
        when(bootcampClient.obtenerBootcampPorId(anyLong())).thenReturn(Mono.just(nuevo));
        when(repository.findBootcampIdsByPersonaId(anyLong())).thenReturn(Flux.just(2L));
        when(bootcampClient.obtenerBootcampsPorIds(any(Set.class))).thenReturn(Flux.just(existente));
        when(repository.saveInscripcion(anyLong(), anyLong())).thenReturn(Mono.empty());
        StepVerifier.create(service.ejecutar(1L, 1L))
                .verifyComplete();
    }
}