package com.veterinaria.clinica.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.veterinaria.clinica.dto.CitaRequest;
import com.veterinaria.clinica.dto.CitaResponse;
import com.veterinaria.clinica.entity.Cita;
import com.veterinaria.clinica.exception.RecursoNoEncontradoException;
import com.veterinaria.clinica.mapper.CitaMapper;
import com.veterinaria.clinica.repository.CitaRepository;

@Service
@Transactional(readOnly = true)
public class CitaService {

    private final CitaRepository citaRepository;
    private final MascotaService mascotaService;
    private final VeterinarioService veterinarioService;
    private final CitaMapper mapper;

    public CitaService(CitaRepository citaRepository, MascotaService mascotaService,
            VeterinarioService veterinarioService, CitaMapper mapper) {
        this.citaRepository = citaRepository;
        this.mascotaService = mascotaService;
        this.veterinarioService = veterinarioService;
        this.mapper = mapper;
    }

    public List<CitaResponse> listar() {
        return citaRepository.findAllByOrderByFechaHoraDesc().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public List<CitaResponse> listarPorVeterinario(Long veterinarioId) {
        veterinarioService.buscar(veterinarioId);
        return citaRepository.findByVeterinarioIdOrderByFechaHoraDesc(veterinarioId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    public CitaResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Transactional
    public CitaResponse crear(CitaRequest request) {
        Cita cita = mapper.toEntity(request,
                mascotaService.buscar(request.mascotaId()),
                veterinarioService.buscar(request.veterinarioId()));
        return mapper.toResponse(citaRepository.save(cita));
    }

    @Transactional
    public CitaResponse actualizar(Long id, CitaRequest request) {
        Cita cita = buscar(id);
        mapper.updateEntity(cita, request,
                mascotaService.buscar(request.mascotaId()),
                veterinarioService.buscar(request.veterinarioId()));
        return mapper.toResponse(cita);
    }

    @Transactional
    public void eliminar(Long id) {
        citaRepository.delete(buscar(id));
    }

    private Cita buscar(Long id) {
        return citaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cita", id));
    }
}
