package com.reto.reactivo.infrastructure.adapter.in.web;

import com.reto.reactivo.domain.port.in.InscribirseBootcampUseCase;
import com.reto.reactivo.domain.port.in.ObtenerPersonasPorBootcampUseCase;
import com.reto.reactivo.domain.port.in.RegistrarPersonaUseCase;
import com.reto.reactivo.infrastructure.dto.InscripcionRequest;
import com.reto.reactivo.infrastructure.dto.PersonaRequest;
import com.reto.reactivo.infrastructure.dto.PersonaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.net.URI;

@Component
@RequiredArgsConstructor
public class PersonaHandler {

    private final RegistrarPersonaUseCase registrarUseCase;
    private final InscribirseBootcampUseCase inscribirseUseCase;
    private final ObtenerPersonasPorBootcampUseCase obtenerPorBootcampUseCase;

    public Mono<ServerResponse> registrarPersona(ServerRequest request) {
        return request.bodyToMono(PersonaRequest.class)
                .flatMap(req -> registrarUseCase.ejecutar(
                        req.getNombre(), req.getCorreo(), req.getDocumento()))
                .flatMap(persona -> ServerResponse
                        .created(URI.create("/personas/" + persona.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(new PersonaResponse(
                                persona.getId(), persona.getNombre(),
                                persona.getCorreo(), persona.getDocumento())))
                .onErrorResume(IllegalArgumentException.class, e ->
                        ServerResponse.badRequest().bodyValue(e.getMessage()))
                .onErrorResume(Exception.class, e ->
                        ServerResponse.status(500).bodyValue("Error: " + e.getMessage()));
    }

    public Mono<ServerResponse> inscribirseEnBootcamp(ServerRequest request) {
        return request.bodyToMono(InscripcionRequest.class)
                .flatMap(req -> inscribirseUseCase.ejecutar(
                        req.getPersonaId(), req.getBootcampId()))
                .then(ServerResponse.noContent().build())
                .onErrorResume(Exception.class, e ->
                        ServerResponse.badRequest().bodyValue(e.getMessage()));
    }

    public Mono<ServerResponse> obtenerPersonasPorBootcamp(ServerRequest request) {
        Long bootcampId = Long.valueOf(request.pathVariable("bootcampId"));
        return obtenerPorBootcampUseCase.ejecutar(bootcampId)
                .map(p -> new PersonaResponse(p.getId(), p.getNombre(), p.getCorreo(), p.getDocumento()))
                .collectList()
                .flatMap(personas -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(personas))
                .onErrorResume(Exception.class, e ->
                        ServerResponse.status(500).bodyValue("Error: " + e.getMessage()));
    }
}
