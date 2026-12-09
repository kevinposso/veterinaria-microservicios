package com.veterinaria.frontend.exception;

import java.util.Map;

import com.veterinaria.frontend.dto.ErrorApi;

/**
 * Error HTTP devuelto por el gateway o por un microservicio.
 */
public class ApiException extends RuntimeException {

    private final int status;
    private final Map<String, String> detalles;

    public ApiException(int status, ErrorApi error) {
        super(mensajePara(status, error));
        this.status = status;
        this.detalles = error != null && error.detalles() != null ? error.detalles() : Map.of();
    }

    public int getStatus() {
        return status;
    }

    public Map<String, String> getDetalles() {
        return detalles;
    }

    public boolean esNoEncontrado() {
        return status == 404;
    }

    public boolean esServicioCaido() {
        return status == 502 || status == 503 || status == 504;
    }

    private static String mensajePara(int status, ErrorApi error) {
        if (error != null && error.mensaje() != null) {
            return error.mensaje();
        }
        if (status == 502 || status == 503 || status == 504) {
            return "El servicio no está disponible en este momento. Intente de nuevo en unos segundos.";
        }
        return "La operación no se pudo completar (HTTP " + status + ")";
    }
}
