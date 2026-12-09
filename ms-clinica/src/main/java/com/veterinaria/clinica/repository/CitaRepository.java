package com.veterinaria.clinica.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.veterinaria.clinica.entity.Cita;
import com.veterinaria.clinica.entity.EstadoCita;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    @EntityGraph(attributePaths = {"mascota", "veterinario"})
    List<Cita> findAllByOrderByFechaHoraDesc();

    @EntityGraph(attributePaths = {"mascota", "veterinario"})
    List<Cita> findByVeterinarioIdOrderByFechaHoraDesc(Long veterinarioId);

    boolean existsByMascotaId(Long mascotaId);

    boolean existsByVeterinarioId(Long veterinarioId);

    long countByEstado(EstadoCita estado);
}
