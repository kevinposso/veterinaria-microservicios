package com.veterinaria.frontend.dto;

public record ResumenDto(
        long totalMascotas,
        long totalVeterinarios,
        long totalCitas,
        long citasProgramadas,
        long totalHistorias) {
}
