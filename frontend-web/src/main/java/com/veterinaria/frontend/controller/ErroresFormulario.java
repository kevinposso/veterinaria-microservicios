package com.veterinaria.frontend.controller;

import org.springframework.beans.BeanWrapperImpl;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import com.veterinaria.frontend.exception.ApiException;

/**
 * Traslada los errores que devuelve la API (400/409) al formulario, de modo que
 * cada mensaje se muestre junto al campo correspondiente.
 */
final class ErroresFormulario {

    private ErroresFormulario() {
    }

    static void aplicar(ApiException ex, Object formulario, BindingResult resultado, Model model) {
        if (ex.esServicioCaido()) {
            throw ex;
        }
        BeanWrapperImpl bean = new BeanWrapperImpl(formulario);
        ex.getDetalles().forEach((campo, mensaje) -> {
            if (bean.isReadableProperty(campo)) {
                resultado.rejectValue(campo, "api", mensaje);
            } else {
                resultado.reject("api", mensaje);
            }
        });
        model.addAttribute("error", ex.getMessage());
    }
}
