package com.veterinaria.inventario.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MedicamentoResponse(
        Long id,
        String nombre,
        String descripcion,
        String presentacion,
        Integer stock,
        BigDecimal precio,
        LocalDate fechaVencimiento) {
}
