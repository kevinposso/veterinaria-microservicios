package com.veterinaria.clinica.mapper;

import org.springframework.stereotype.Component;

import com.veterinaria.clinica.dto.CitaRequest;
import com.veterinaria.clinica.dto.CitaResponse;
import com.veterinaria.clinica.entity.Cita;
import com.veterinaria.clinica.entity.EstadoCita;
import com.veterinaria.clinica.entity.Mascota;
import com.veterinaria.clinica.entity.Veterinario;

@Component
public class CitaMapper {

    public Cita toEntity(CitaRequest request, Mascota mascota, Veterinario veterinario) {
        Cita cita = new Cita();
        updateEntity(cita, request, mascota, veterinario);
        return cita;
    }

    public void updateEntity(Cita cita, CitaRequest request, Mascota mascota, Veterinario veterinario) {
        cita.setFechaHora(request.fechaHora());
        cita.setMotivo(request.motivo().trim());
        cita.setEstado(request.estado() != null ? request.estado() : EstadoCita.PROGRAMADA);
        cita.setMascota(mascota);
        cita.setVeterinario(veterinario);
    }

    public CitaResponse toResponse(Cita cita) {
        return new CitaResponse(
                cita.getId(),
                cita.getFechaHora(),
                cita.getMotivo(),
                cita.getEstado(),
                cita.getMascota().getId(),
                cita.getMascota().getNombre(),
                cita.getVeterinario().getId(),
                cita.getVeterinario().getNombre());
    }
}
