package com.veterinaria.clinica.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * El medicamento es opcional; si se envia, la cantidad es obligatoria.
 */
public record HistoriaClinicaRequest(

        @NotNull(message = "La fecha es obligatoria")
        @PastOrPresent(message = "La fecha no puede ser futura")
        LocalDate fecha,

        @NotBlank(message = "El diagnóstico es obligatorio")
        @Size(max = 500, message = "El diagnóstico admite máximo 500 caracteres")
        String diagnostico,

        @NotBlank(message = "El tratamiento es obligatorio")
        @Size(max = 500, message = "El tratamiento admite máximo 500 caracteres")
        String tratamiento,

        @Positive(message = "El id del medicamento debe ser positivo")
        Long medicamentoId,

        @Positive(message = "La cantidad debe ser mayor que cero")
        Integer cantidad,

        @NotNull(message = "La mascota es obligatoria")
        @Positive(message = "El id de la mascota debe ser positivo")
        Long mascotaId) {
}
