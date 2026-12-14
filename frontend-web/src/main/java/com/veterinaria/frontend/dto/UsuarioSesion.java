package com.veterinaria.frontend.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Usuario autenticado que se guarda en la sesion HTTP (respuesta de POST /api/usuarios/login).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UsuarioSesion(Long id, String nombre, String correo, String rol) implements Serializable {

    public static final String ATRIBUTO = "usuario";

    public boolean esAdmin() {
        return "ADMIN".equals(rol);
    }
}
