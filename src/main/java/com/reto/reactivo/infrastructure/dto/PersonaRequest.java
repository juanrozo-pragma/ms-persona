package com.reto.reactivo.infrastructure.dto;

import lombok.Data;

@Data
public class PersonaRequest {
    private String nombre;
    private String correo;
    private String documento;
}
