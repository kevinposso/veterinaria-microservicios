package com.veterinaria.clinica.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VeterinarioRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite máximo 100 caracteres")
        String nombre,

        @NotBlank(message = "La especialidad es obligatoria")
        @Size(max = 80, message = "La especialidad admite máximo 80 caracteres")
        String especialidad,

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "^[0-9+ -]{7,20}$", message = "El teléfono debe tener entre 7 y 20 dígitos")
        String telefono,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 120, message = "El correo admite máximo 120 caracteres")
        String correo) {
}
