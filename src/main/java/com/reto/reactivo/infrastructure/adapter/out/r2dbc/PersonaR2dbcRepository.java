package com.reto.reactivo.infrastructure.adapter.out.r2dbc;

import com.reto.reactivo.domain.model.Persona;
import com.reto.reactivo.domain.port.out.PersonaPersistencePort;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public class PersonaR2dbcRepository implements PersonaPersistencePort {

    private final DatabaseClient databaseClient;

    public PersonaR2dbcRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    @Override
    public Mono<Persona> save(Persona persona) {
        return databaseClient.sql("""
                INSERT INTO personas (nombre, correo, documento)
                VALUES (:nombre, :correo, :documento)
                """)
                .bind("nombre", persona.getNombre())
                .bind("correo", persona.getCorreo())
                .bind("documento", persona.getDocumento())
                .fetch().rowsUpdated()
                .then(databaseClient.sql("SELECT LAST_INSERT_ID() AS id")
                        .map(row -> row.get("id", Long.class)).one())
                .map(persona::withId);
    }

    @Override
    public Mono<Persona> findById(Long id) {
        return databaseClient.sql("""
                SELECT id, nombre, correo, documento FROM personas WHERE id = :id
                """)
                .bind("id", id)
                .map((row, meta) -> new Persona(
                        row.get("id", Long.class),
                        row.get("nombre", String.class),
                        row.get("correo", String.class),
                        row.get("documento", String.class)))
                .one();
    }

    @Override
    public Mono<Boolean> existsByCorreo(String correo) {
        return databaseClient.sql("""
                SELECT EXISTS(SELECT 1 FROM personas WHERE correo = :correo) AS existe
                """)
                .bind("correo", correo)
                .map(row -> {
                    Integer v = row.get("existe", Integer.class);
                    return v != null && v == 1;
                })
                .one().defaultIfEmpty(false);
    }

    @Override
    public Mono<Boolean> existsByDocumento(String documento) {
        return databaseClient.sql("""
                SELECT EXISTS(SELECT 1 FROM personas WHERE documento = :documento) AS existe
                """)
                .bind("documento", documento)
                .map(row -> {
                    Integer v = row.get("existe", Integer.class);
                    return v != null && v == 1;
                })
                .one().defaultIfEmpty(false);
    }

    @Override
    public Flux<Long> findBootcampIdsByPersonaId(Long personaId) {
        return databaseClient.sql("""
                SELECT bootcamp_id FROM persona_bootcamp WHERE persona_id = :personaId
                """)
                .bind("personaId", personaId)
                .map(row -> row.get("bootcamp_id", Long.class))
                .all();
    }

    @Override
    public Mono<Long> countInscripcionesByPersonaId(Long personaId) {
        return databaseClient.sql("""
                SELECT COUNT(*) AS total FROM persona_bootcamp WHERE persona_id = :personaId
                """)
                .bind("personaId", personaId)
                .map(row -> row.get("total", Long.class))
                .one().defaultIfEmpty(0L);
    }

    @Override
    public Mono<Void> saveInscripcion(Long personaId, Long bootcampId) {
        return databaseClient.sql("""
                INSERT INTO persona_bootcamp (persona_id, bootcamp_id) VALUES (:personaId, :bootcampId)
                """)
                .bind("personaId", personaId)
                .bind("bootcampId", bootcampId)
                .then();
    }

    @Override
    public Mono<Boolean> existsInscripcion(Long personaId, Long bootcampId) {
        return databaseClient.sql("""
                SELECT EXISTS(SELECT 1 FROM persona_bootcamp
                WHERE persona_id = :personaId AND bootcamp_id = :bootcampId) AS existe
                """)
                .bind("personaId", personaId)
                .bind("bootcampId", bootcampId)
                .map(row -> {
                    Integer v = row.get("existe", Integer.class);
                    return v != null && v == 1;
                })
                .one().defaultIfEmpty(false);
    }

    @Override
    public Flux<Persona> findByBootcampId(Long bootcampId) {
        return databaseClient.sql("""
            SELECT p.id, p.nombre, p.correo, p.documento
            FROM personas p
            INNER JOIN persona_bootcamp pb ON p.id = pb.persona_id
            WHERE pb.bootcamp_id = :bootcampId
            """)
                .bind("bootcampId", bootcampId)
                .map((row, meta) -> new Persona(
                        row.get("id", Long.class),
                        row.get("nombre", String.class),
                        row.get("correo", String.class),
                        row.get("documento", String.class)))
                .all();
    }
}
