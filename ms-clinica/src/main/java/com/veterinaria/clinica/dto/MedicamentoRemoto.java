package com.veterinaria.clinica.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MedicamentoRemoto(
        Long id,
        String nombre,
        String descripcion,
        String presentacion,
        Integer stock,
        BigDecimal precio,
        LocalDate fechaVencimiento) {
}
