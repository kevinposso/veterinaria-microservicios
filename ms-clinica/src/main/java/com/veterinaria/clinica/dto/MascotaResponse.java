package com.veterinaria.clinica.dto;

import java.time.LocalDate;

public record MascotaResponse(
        Long id,
        String nombre,
        String especie,
        String raza,
        LocalDate fechaNacimiento,
        String nombrePropietario,
        String telefonoPropietario) {
}
