package com.veterinaria.clinica.dto;

public record VeterinarioResponse(
        Long id,
        String nombre,
        String especialidad,
        String telefono,
        String correo) {
}
