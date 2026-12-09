package com.veterinaria.frontend.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.client.ResourceAccessException;

/**
 * Errores que no se manejan dentro de cada controlador: el gateway no responde
 * o un microservicio devolvio un error inesperado.
 */
@ControllerAdvice
public class ManejadorErroresWeb {

    private static final Logger log = LoggerFactory.getLogger(ManejadorErroresWeb.class);

    @ExceptionHandler(ResourceAccessException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public String sinConexion(ResourceAccessException ex, Model model) {
        log.warn("No hay conexion con el gateway: {}", ex.getMessage());
        model.addAttribute("titulo", "Servicio no disponible");
        model.addAttribute("mensaje",
                "No fue posible conectar con el API Gateway. Verifique que los servicios estén en ejecución.");
        return "error-servicio";
    }

    @ExceptionHandler(ApiException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public String errorApi(ApiException ex, Model model) {
        log.warn("Error de la API ({}): {}", ex.getStatus(), ex.getMessage());
        model.addAttribute("titulo", "No se pudo completar la operación");
        model.addAttribute("mensaje", ex.getMessage());
        return "error-servicio";
    }
}
