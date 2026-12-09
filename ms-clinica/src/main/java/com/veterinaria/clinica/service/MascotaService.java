package com.veterinaria.clinica.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.veterinaria.clinica.dto.MascotaRequest;
import com.veterinaria.clinica.dto.MascotaResponse;
import com.veterinaria.clinica.entity.Mascota;
import com.veterinaria.clinica.exception.ConflictoException;
import com.veterinaria.clinica.exception.RecursoNoEncontradoException;
import com.veterinaria.clinica.mapper.MascotaMapper;
import com.veterinaria.clinica.repository.CitaRepository;
import com.veterinaria.clinica.repository.HistoriaClinicaRepository;
import com.veterinaria.clinica.repository.MascotaRepository;

@Service
@Transactional(readOnly = true)
public class MascotaService {

    private final MascotaRepository mascotaRepository;
    private final CitaRepository citaRepository;
    private final HistoriaClinicaRepository historiaRepository;
    private final MascotaMapper mapper;

    public MascotaService(MascotaRepository mascotaRepository, CitaRepository citaRepository,
            HistoriaClinicaRepository historiaRepository, MascotaMapper mapper) {
        this.mascotaRepository = mascotaRepository;
        this.citaRepository = citaRepository;
        this.historiaRepository = historiaRepository;
        this.mapper = mapper;
    }

    public List<MascotaResponse> listar() {
        return mascotaRepository.findAllByOrderByNombreAsc().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public MascotaResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Transactional
    public MascotaResponse crear(MascotaRequest request) {
        return mapper.toResponse(mascotaRepository.save(mapper.toEntity(request)));
    }

    @Transactional
    public MascotaResponse actualizar(Long id, MascotaRequest request) {
        Mascota mascota = buscar(id);
        mapper.updateEntity(mascota, request);
        return mapper.toResponse(mascota);
    }

    @Transactional
    public void eliminar(Long id) {
        Mascota mascota = buscar(id);
        if (citaRepository.existsByMascotaId(id)) {
            throw new ConflictoException("No se puede eliminar la mascota '" + mascota.getNombre()
                    + "' porque tiene citas registradas");
        }
        if (historiaRepository.existsByMascotaId(id)) {
            throw new ConflictoException("No se puede eliminar la mascota '" + mascota.getNombre()
                    + "' porque tiene registros de historia clínica");
        }
        mascotaRepository.delete(mascota);
    }

    Mascota buscar(Long id) {
        return mascotaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Mascota", id));
    }
}
