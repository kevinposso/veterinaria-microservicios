package com.veterinaria.clinica.dto;

public record ResumenResponse(
        long totalMascotas,
        long totalVeterinarios,
        long totalCitas,
        long citasProgramadas,
        long totalHistorias) {
}
