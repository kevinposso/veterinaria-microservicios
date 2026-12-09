package com.veterinaria.clinica.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.veterinaria.clinica.dto.HistoriaClinicaRequest;
import com.veterinaria.clinica.dto.HistoriaClinicaResponse;
import com.veterinaria.clinica.service.HistoriaClinicaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clinica/historias")
public class HistoriaClinicaController {

    private final HistoriaClinicaService historiaService;

    public HistoriaClinicaController(HistoriaClinicaService historiaService) {
        this.historiaService = historiaService;
    }

    @GetMapping
    public List<HistoriaClinicaResponse> listar() {
        return historiaService.listar();
    }

    @GetMapping("/{id}")
    public HistoriaClinicaResponse obtener(@PathVariable Long id) {
        return historiaService.obtener(id);
    }

    @GetMapping("/mascota/{mascotaId}")
    public List<HistoriaClinicaResponse> listarPorMascota(@PathVariable Long mascotaId) {
        return historiaService.listarPorMascota(mascotaId);
    }

    @PostMapping
    public ResponseEntity<HistoriaClinicaResponse> crear(@Valid @RequestBody HistoriaClinicaRequest request) {
        HistoriaClinicaResponse creada = historiaService.crear(request);
        return ResponseEntity.created(URI.create("/api/clinica/historias/" + creada.id())).body(creada);
    }

    @PutMapping("/{id}")
    public HistoriaClinicaResponse actualizar(@PathVariable Long id,
            @Valid @RequestBody HistoriaClinicaRequest request) {
        return historiaService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        historiaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
