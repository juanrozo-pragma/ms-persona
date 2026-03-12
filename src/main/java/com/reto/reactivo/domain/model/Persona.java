package com.reto.reactivo.domain.model;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
public class Persona {

    private Long id;
    private String nombre;
    private String correo;
    private String documento;

    public Persona(Long id, String nombre, String correo, String documento) {
        if (nombre == null || nombre.trim().isEmpty())
            throw new IllegalArgumentException("El nombre es obligatorio");
        if (correo == null || correo.trim().isEmpty())
            throw new IllegalArgumentException("El correo es obligatorio");
        if (documento == null || documento.trim().isEmpty())
            throw new IllegalArgumentException("El documento es obligatorio");

        this.id = id;
        this.nombre = nombre.trim();
        this.correo = correo.trim();
        this.documento = documento.trim();
    }

    public Persona withId(Long newId) {
        return new Persona(newId, this.nombre, this.correo, this.documento);
    }
}
