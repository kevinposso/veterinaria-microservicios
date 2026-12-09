package com.veterinaria.clinica.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.veterinaria.clinica.dto.HistoriaClinicaRequest;
import com.veterinaria.clinica.dto.HistoriaClinicaResponse;
import com.veterinaria.clinica.entity.HistoriaClinica;
import com.veterinaria.clinica.exception.RecursoNoEncontradoException;
import com.veterinaria.clinica.exception.SolicitudInvalidaException;
import com.veterinaria.clinica.mapper.HistoriaClinicaMapper;
import com.veterinaria.clinica.repository.HistoriaClinicaRepository;

@Service
@Transactional(readOnly = true)
public class HistoriaClinicaService {

    private final HistoriaClinicaRepository historiaRepository;
    private final MascotaService mascotaService;
    private final HistoriaClinicaMapper mapper;

    public HistoriaClinicaService(HistoriaClinicaRepository historiaRepository, MascotaService mascotaService,
            HistoriaClinicaMapper mapper) {
        this.historiaRepository = historiaRepository;
        this.mascotaService = mascotaService;
        this.mapper = mapper;
    }

    public List<HistoriaClinicaResponse> listar() {
        return historiaRepository.findAllByOrderByFechaDescIdDesc().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public List<HistoriaClinicaResponse> listarPorMascota(Long mascotaId) {
        mascotaService.buscar(mascotaId);
        return historiaRepository.findByMascotaIdOrderByFechaDescIdDesc(mascotaId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    public HistoriaClinicaResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    // TODO (ms-inventario): validar el medicamento y descontar stock con OpenFeign al registrar
    @Transactional
    public HistoriaClinicaResponse crear(HistoriaClinicaRequest request) {
        validarMedicamento(request);
        HistoriaClinica historia = mapper.toEntity(request, mascotaService.buscar(request.mascotaId()));
        return mapper.toResponse(historiaRepository.save(historia));
    }

    @Transactional
    public HistoriaClinicaResponse actualizar(Long id, HistoriaClinicaRequest request) {
        validarMedicamento(request);
        HistoriaClinica historia = buscar(id);
        mapper.updateEntity(historia, request, mascotaService.buscar(request.mascotaId()));
        return mapper.toResponse(historia);
    }

    @Transactional
    public void eliminar(Long id) {
        historiaRepository.delete(buscar(id));
    }

    private HistoriaClinica buscar(Long id) {
        return historiaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Historia clínica", id));
    }

    private void validarMedicamento(HistoriaClinicaRequest request) {
        if (request.medicamentoId() != null && request.cantidad() == null) {
            throw new SolicitudInvalidaException("cantidad",
                    "La cantidad es obligatoria cuando se indica un medicamento");
        }
    }
}
