package com.veterinaria.clinica.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.veterinaria.clinica.entity.HistoriaClinica;

public interface HistoriaClinicaRepository extends JpaRepository<HistoriaClinica, Long> {

    @EntityGraph(attributePaths = "mascota")
    List<HistoriaClinica> findAllByOrderByFechaDescIdDesc();

    @EntityGraph(attributePaths = "mascota")
    List<HistoriaClinica> findByMascotaIdOrderByFechaDescIdDesc(Long mascotaId);

    boolean existsByMascotaId(Long mascotaId);
}
