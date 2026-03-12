package com.reto.reactivo.infrastructure.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PersonaResponse {
    private Long id;
    private String nombre;
    private String correo;
    private String documento;
}
