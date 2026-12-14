package com.veterinaria.usuarios.dto;

import com.veterinaria.usuarios.entity.Rol;

public record LoginResponse(
        Long id,
        String nombre,
        String correo,
        Rol rol) {
}
