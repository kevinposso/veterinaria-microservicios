package com.veterinaria.frontend.dto;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Cuerpo de error que devuelven los microservicios.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ErrorApi(int status, String mensaje, Map<String, String> detalles) {
}
