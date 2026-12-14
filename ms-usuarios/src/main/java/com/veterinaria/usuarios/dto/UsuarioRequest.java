package com.veterinaria.usuarios.dto;

import com.veterinaria.usuarios.entity.Rol;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear o actualizar un usuario.
 * La contraseña es obligatoria al crear; al actualizar puede omitirse para conservar la actual.
 * Si "activo" no se envia, el usuario queda activo.
 */
public record UsuarioRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite máximo 100 caracteres")
        String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 120, message = "El correo admite máximo 120 caracteres")
        String correo,

        @Size(max = 72, message = "La contraseña admite máximo 72 caracteres")
        String contrasena,

        @NotNull(message = "El rol es obligatorio")
        Rol rol,

        Boolean activo) {
}
