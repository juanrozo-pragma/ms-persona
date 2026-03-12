package com.reto.reactivo.infrastructure.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class BootcampDetalleDto {
    private Long id;
    private String nombre;
    private LocalDate fechaLanzamiento;
    private Integer duracion;
}
