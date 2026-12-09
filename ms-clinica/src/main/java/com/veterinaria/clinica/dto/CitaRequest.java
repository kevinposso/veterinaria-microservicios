package com.veterinaria.clinica.dto;

import java.time.LocalDateTime;

import com.veterinaria.clinica.entity.EstadoCita;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Si no se envia el estado, la cita se crea como PROGRAMADA.
 */
public record CitaRequest(

        @NotNull(message = "La fecha y hora son obligatorias")
        LocalDateTime fechaHora,

        @NotBlank(message = "El motivo es obligatorio")
        @Size(max = 255, message = "El motivo admite máximo 255 caracteres")
        String motivo,

        EstadoCita estado,

        @NotNull(message = "La mascota es obligatoria")
        @Positive(message = "El id de la mascota debe ser positivo")
        Long mascotaId,

        @NotNull(message = "El veterinario es obligatorio")
        @Positive(message = "El id del veterinario debe ser positivo")
        Long veterinarioId) {
}
