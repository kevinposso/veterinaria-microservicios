package com.veterinaria.clinica.mapper;

import org.springframework.stereotype.Component;

import com.veterinaria.clinica.dto.HistoriaClinicaRequest;
import com.veterinaria.clinica.dto.HistoriaClinicaResponse;
import com.veterinaria.clinica.entity.HistoriaClinica;
import com.veterinaria.clinica.entity.Mascota;

@Component
public class HistoriaClinicaMapper {

    public HistoriaClinica toEntity(HistoriaClinicaRequest request, Mascota mascota) {
        HistoriaClinica historia = new HistoriaClinica();
        updateEntity(historia, request, mascota);
        return historia;
    }

    public void updateEntity(HistoriaClinica historia, HistoriaClinicaRequest request, Mascota mascota) {
        historia.setFecha(request.fecha());
        historia.setDiagnostico(request.diagnostico().trim());
        historia.setTratamiento(request.tratamiento().trim());
        historia.setMedicamentoId(request.medicamentoId());
        historia.setCantidad(request.medicamentoId() != null ? request.cantidad() : null);
        historia.setMascota(mascota);
    }

    public HistoriaClinicaResponse toResponse(HistoriaClinica historia) {
        return new HistoriaClinicaResponse(
                historia.getId(),
                historia.getFecha(),
                historia.getDiagnostico(),
                historia.getTratamiento(),
                historia.getMedicamentoId(),
                historia.getCantidad(),
                historia.getMascota().getId(),
                historia.getMascota().getNombre());
    }
}
