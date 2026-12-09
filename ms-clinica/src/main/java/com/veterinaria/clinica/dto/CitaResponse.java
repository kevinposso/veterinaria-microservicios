package com.veterinaria.clinica.dto;

import java.time.LocalDateTime;

import com.veterinaria.clinica.entity.EstadoCita;

public record CitaResponse(
        Long id,
        LocalDateTime fechaHora,
        String motivo,
        EstadoCita estado,
        Long mascotaId,
        String mascotaNombre,
        Long veterinarioId,
        String veterinarioNombre) {
}
