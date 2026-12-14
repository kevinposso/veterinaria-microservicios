package com.veterinaria.usuarios.dto;

import com.veterinaria.usuarios.entity.Rol;

/**
 * Usuario devuelto por la API. Nunca incluye la contraseña ni su hash.
 */
public record UsuarioResponse(
        Long id,
        String nombre,
        String correo,
        Rol rol,
        boolean activo) {
}
