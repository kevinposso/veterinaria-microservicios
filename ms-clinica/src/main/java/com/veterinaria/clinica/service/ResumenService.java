package com.veterinaria.clinica.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.veterinaria.clinica.dto.ResumenResponse;
import com.veterinaria.clinica.entity.EstadoCita;
import com.veterinaria.clinica.repository.CitaRepository;
import com.veterinaria.clinica.repository.HistoriaClinicaRepository;
import com.veterinaria.clinica.repository.MascotaRepository;
import com.veterinaria.clinica.repository.VeterinarioRepository;

@Service
@Transactional(readOnly = true)
public class ResumenService {

    private final MascotaRepository mascotaRepository;
    private final VeterinarioRepository veterinarioRepository;
    private final CitaRepository citaRepository;
    private final HistoriaClinicaRepository historiaRepository;

    public ResumenService(MascotaRepository mascotaRepository, VeterinarioRepository veterinarioRepository,
            CitaRepository citaRepository, HistoriaClinicaRepository historiaRepository) {
        this.mascotaRepository = mascotaRepository;
        this.veterinarioRepository = veterinarioRepository;
        this.citaRepository = citaRepository;
        this.historiaRepository = historiaRepository;
    }

    public ResumenResponse obtener() {
        return new ResumenResponse(
                mascotaRepository.count(),
                veterinarioRepository.count(),
                citaRepository.count(),
                citaRepository.countByEstado(EstadoCita.PROGRAMADA),
                historiaRepository.count());
    }
}
