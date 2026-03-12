package com.reto.reactivo.domain.service;

import com.reto.reactivo.domain.exception.PersonaException;
import com.reto.reactivo.domain.port.in.InscribirseBootcampUseCase;
import com.reto.reactivo.domain.port.out.BootcampClientPort;
import com.reto.reactivo.domain.port.out.PersonaPersistencePort;
import com.reto.reactivo.infrastructure.dto.BootcampDetalleDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InscribirseBootcampService implements InscribirseBootcampUseCase {

    private final PersonaPersistencePort repository;
    private final BootcampClientPort bootcampClient;

    @Override
    public Mono<Void> ejecutar(Long personaId, Long bootcampId) {

        // 1. Verificar que la persona existe
        return repository.findById(personaId)
                .switchIfEmpty(Mono.error(new PersonaException("Persona no encontrada con ID: " + personaId)))

                // 2. Verificar que no esté ya inscrita
                .flatMap(persona -> repository.existsInscripcion(personaId, bootcampId))
                .flatMap(yaInscrita -> {
                    if (Boolean.TRUE.equals(yaInscrita))
                        return Mono.error(new PersonaException("La persona ya está inscrita en este bootcamp"));
                    return repository.countInscripcionesByPersonaId(personaId);
                })

                // 3. Validar máximo 5 inscripciones
                .flatMap(total -> {
                    if (total >= 5)
                        return Mono.error(new PersonaException("Una persona no puede estar inscrita en más de 5 bootcamps"));
                    return bootcampClient.obtenerBootcampPorId(bootcampId);
                })

                // 4. Obtener bootcamp destino
                .switchIfEmpty(Mono.error(new PersonaException("Bootcamp no encontrado con ID: " + bootcampId)))

                // 5. Validar que no haya solapamiento de fechas con bootcamps actuales
                .flatMap(bootcampNuevo ->
                        repository.findBootcampIdsByPersonaId(personaId)
                                .collect(Collectors.toSet())
                                .flatMap(idsActuales -> {
                                    if (idsActuales.isEmpty())
                                        return Mono.just(bootcampNuevo);

                                    return bootcampClient.obtenerBootcampsPorIds(idsActuales)
                                            .collectList()
                                            .flatMap(bootcampsActuales -> {
                                                boolean seSolapa = bootcampsActuales.stream()
                                                        .anyMatch(b -> seSolapan(b, bootcampNuevo));
                                                if (seSolapa)
                                                    return Mono.error(new PersonaException(
                                                            "El bootcamp se solapa en fechas con uno ya inscrito"));
                                                return Mono.just(bootcampNuevo);
                                            });
                                })
                )

                // 6. Guardar inscripción
                .flatMap(b -> repository.saveInscripcion(personaId, bootcampId));
    }

    private boolean seSolapan(BootcampDetalleDto existente, BootcampDetalleDto nuevo) {
        LocalDate inicioExistente = existente.getFechaLanzamiento();
        LocalDate finExistente = inicioExistente.plusDays(existente.getDuracion());

        LocalDate inicioNuevo = nuevo.getFechaLanzamiento();
        LocalDate finNuevo = inicioNuevo.plusDays(nuevo.getDuracion());

        // Solapan si uno empieza antes de que el otro termine
        return !inicioNuevo.isAfter(finExistente) && !inicioExistente.isAfter(finNuevo);
    }
}
