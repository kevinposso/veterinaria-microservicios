package com.veterinaria.clinica.dto;

import java.time.LocalDate;

public record HistoriaClinicaResponse(
        Long id,
        LocalDate fecha,
        String diagnostico,
        String tratamiento,
        Long medicamentoId,
        Integer cantidad,
        Long mascotaId,
        String mascotaNombre) {
}
