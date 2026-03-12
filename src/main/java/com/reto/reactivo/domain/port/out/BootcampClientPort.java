package com.reto.reactivo.domain.port.out;

import com.reto.reactivo.infrastructure.dto.BootcampDetalleDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Set;

public interface BootcampClientPort {
    Mono<BootcampDetalleDto> obtenerBootcampPorId(Long id);
    Flux<BootcampDetalleDto> obtenerBootcampsPorIds(Set<Long> ids);
}
