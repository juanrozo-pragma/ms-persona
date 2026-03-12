package com.reto.reactivo.infrastructure.adapter.in.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.web.reactive.function.server.RequestPredicates.accept;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class PersonaRouter {

    @Bean
    public RouterFunction<ServerResponse> personaRoutes(PersonaHandler handler) {
        return route()
                .POST("/personas", accept(APPLICATION_JSON), handler::registrarPersona)
                .POST("/personas/inscripciones", accept(APPLICATION_JSON), handler::inscribirseEnBootcamp)
                .GET("/personas/bootcamp/{bootcampId}", accept(APPLICATION_JSON), handler::obtenerPersonasPorBootcamp)
                .build();
    }
}
