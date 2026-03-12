package com.reto.reactivo.infrastructure.config;

import com.reto.reactivo.domain.port.out.BootcampClientPort;
import com.reto.reactivo.infrastructure.dto.BootcampDetalleDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BootcampWebClientAdapter implements BootcampClientPort {

    private final WebClient bootcampWebClient;

    private static class PagedBootcampResponse {
        private List<BootcampDetalleDto> content;
        public List<BootcampDetalleDto> getContent() { return content; }
        public void setContent(List<BootcampDetalleDto> c) { this.content = c; }
    }

    @Override
    public Mono<BootcampDetalleDto> obtenerBootcampPorId(Long id) {
        return bootcampWebClient.get()
                .uri("/bootcamps/{id}", id)
                .retrieve()
                .bodyToMono(BootcampDetalleDto.class)
                .onErrorMap(e -> new RuntimeException("Bootcamp no encontrado: " + e.getMessage()));
    }

    @Override
    public Flux<BootcampDetalleDto> obtenerBootcampsPorIds(Set<Long> ids) {
        String idsParam = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        return bootcampWebClient.get()
                .uri("/bootcamps?ids=" + idsParam)
                .retrieve()
                .bodyToMono(PagedBootcampResponse.class)
                .flatMapMany(resp -> resp.getContent() == null
                        ? Flux.empty() : Flux.fromIterable(resp.getContent()))
                .onErrorMap(e -> new RuntimeException("Error al consultar bootcamps: " + e.getMessage()));
    }
}
