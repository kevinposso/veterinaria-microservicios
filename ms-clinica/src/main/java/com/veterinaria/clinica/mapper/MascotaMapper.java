package com.veterinaria.clinica.mapper;

import org.springframework.stereotype.Component;

import com.veterinaria.clinica.dto.MascotaRequest;
import com.veterinaria.clinica.dto.MascotaResponse;
import com.veterinaria.clinica.entity.Mascota;

@Component
public class MascotaMapper {

    public Mascota toEntity(MascotaRequest request) {
        Mascota mascota = new Mascota();
        updateEntity(mascota, request);
        return mascota;
    }

    public void updateEntity(Mascota mascota, MascotaRequest request) {
        mascota.setNombre(request.nombre().trim());
        mascota.setEspecie(request.especie().trim());
        mascota.setRaza(Textos.limpiar(request.raza()));
        mascota.setFechaNacimiento(request.fechaNacimiento());
        mascota.setNombrePropietario(request.nombrePropietario().trim());
        mascota.setTelefonoPropietario(request.telefonoPropietario().trim());
    }

    public MascotaResponse toResponse(Mascota mascota) {
        return new MascotaResponse(
                mascota.getId(),
                mascota.getNombre(),
                mascota.getEspecie(),
                mascota.getRaza(),
                mascota.getFechaNacimiento(),
                mascota.getNombrePropietario(),
                mascota.getTelefonoPropietario());
    }
}
