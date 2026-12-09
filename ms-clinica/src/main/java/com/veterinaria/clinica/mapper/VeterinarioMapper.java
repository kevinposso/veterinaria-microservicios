package com.veterinaria.clinica.mapper;

import org.springframework.stereotype.Component;

import com.veterinaria.clinica.dto.VeterinarioRequest;
import com.veterinaria.clinica.dto.VeterinarioResponse;
import com.veterinaria.clinica.entity.Veterinario;

@Component
public class VeterinarioMapper {

    public Veterinario toEntity(VeterinarioRequest request) {
        Veterinario veterinario = new Veterinario();
        updateEntity(veterinario, request);
        return veterinario;
    }

    public void updateEntity(Veterinario veterinario, VeterinarioRequest request) {
        veterinario.setNombre(request.nombre().trim());
        veterinario.setEspecialidad(request.especialidad().trim());
        veterinario.setTelefono(request.telefono().trim());
        veterinario.setCorreo(request.correo().trim().toLowerCase());
    }

    public VeterinarioResponse toResponse(Veterinario veterinario) {
        return new VeterinarioResponse(
                veterinario.getId(),
                veterinario.getNombre(),
                veterinario.getEspecialidad(),
                veterinario.getTelefono(),
                veterinario.getCorreo());
    }
}
