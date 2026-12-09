package com.veterinaria.clinica.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.veterinaria.clinica.dto.VeterinarioRequest;
import com.veterinaria.clinica.dto.VeterinarioResponse;
import com.veterinaria.clinica.entity.Veterinario;
import com.veterinaria.clinica.exception.ConflictoException;
import com.veterinaria.clinica.exception.RecursoNoEncontradoException;
import com.veterinaria.clinica.mapper.VeterinarioMapper;
import com.veterinaria.clinica.repository.CitaRepository;
import com.veterinaria.clinica.repository.VeterinarioRepository;

@Service
@Transactional(readOnly = true)
public class VeterinarioService {

    private final VeterinarioRepository veterinarioRepository;
    private final CitaRepository citaRepository;
    private final VeterinarioMapper mapper;

    public VeterinarioService(VeterinarioRepository veterinarioRepository, CitaRepository citaRepository,
            VeterinarioMapper mapper) {
        this.veterinarioRepository = veterinarioRepository;
        this.citaRepository = citaRepository;
        this.mapper = mapper;
    }

    public List<VeterinarioResponse> listar() {
        return veterinarioRepository.findAllByOrderByNombreAsc().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public VeterinarioResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Transactional
    public VeterinarioResponse crear(VeterinarioRequest request) {
        if (veterinarioRepository.existsByCorreoIgnoreCase(request.correo().trim())) {
            throw correoDuplicado(request.correo());
        }
        return mapper.toResponse(veterinarioRepository.save(mapper.toEntity(request)));
    }

    @Transactional
    public VeterinarioResponse actualizar(Long id, VeterinarioRequest request) {
        Veterinario veterinario = buscar(id);
        if (veterinarioRepository.existsByCorreoIgnoreCaseAndIdNot(request.correo().trim(), id)) {
            throw correoDuplicado(request.correo());
        }
        mapper.updateEntity(veterinario, request);
        return mapper.toResponse(veterinario);
    }

    @Transactional
    public void eliminar(Long id) {
        Veterinario veterinario = buscar(id);
        if (citaRepository.existsByVeterinarioId(id)) {
            throw new ConflictoException("No se puede eliminar al veterinario '" + veterinario.getNombre()
                    + "' porque tiene citas asignadas");
        }
        veterinarioRepository.delete(veterinario);
    }

    Veterinario buscar(Long id) {
        return veterinarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Veterinario", id));
    }

    private ConflictoException correoDuplicado(String correo) {
        return new ConflictoException("Ya existe un veterinario con el correo " + correo.trim());
    }
}
