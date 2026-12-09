package com.veterinaria.clinica.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MascotaRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre admite máximo 80 caracteres")
        String nombre,

        @NotBlank(message = "La especie es obligatoria")
        @Size(max = 40, message = "La especie admite máximo 40 caracteres")
        String especie,

        @Size(max = 60, message = "La raza admite máximo 60 caracteres")
        String raza,

        @PastOrPresent(message = "La fecha de nacimiento no puede ser futura")
        LocalDate fechaNacimiento,

        @NotBlank(message = "El nombre del propietario es obligatorio")
        @Size(max = 100, message = "El nombre del propietario admite máximo 100 caracteres")
        String nombrePropietario,

        @NotBlank(message = "El teléfono del propietario es obligatorio")
        @Pattern(regexp = "^[0-9+ -]{7,20}$", message = "El teléfono debe tener entre 7 y 20 dígitos")
        String telefonoPropietario) {
}
