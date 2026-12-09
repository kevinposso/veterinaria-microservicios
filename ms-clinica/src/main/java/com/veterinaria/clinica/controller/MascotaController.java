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

import com.veterinaria.clinica.dto.HistoriaClinicaResponse;
import com.veterinaria.clinica.dto.MascotaRequest;
import com.veterinaria.clinica.dto.MascotaResponse;
import com.veterinaria.clinica.service.HistoriaClinicaService;
import com.veterinaria.clinica.service.MascotaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clinica/mascotas")
public class MascotaController {

    private final MascotaService mascotaService;
    private final HistoriaClinicaService historiaService;

    public MascotaController(MascotaService mascotaService, HistoriaClinicaService historiaService) {
        this.mascotaService = mascotaService;
        this.historiaService = historiaService;
    }

    @GetMapping
    public List<MascotaResponse> listar() {
        return mascotaService.listar();
    }

    @GetMapping("/{id}")
    public MascotaResponse obtener(@PathVariable Long id) {
        return mascotaService.obtener(id);
    }

    @GetMapping("/{id}/historia")
    public List<HistoriaClinicaResponse> historia(@PathVariable Long id) {
        return historiaService.listarPorMascota(id);
    }

    @PostMapping
    public ResponseEntity<MascotaResponse> crear(@Valid @RequestBody MascotaRequest request) {
        MascotaResponse creada = mascotaService.crear(request);
        return ResponseEntity.created(URI.create("/api/clinica/mascotas/" + creada.id())).body(creada);
    }

    @PutMapping("/{id}")
    public MascotaResponse actualizar(@PathVariable Long id, @Valid @RequestBody MascotaRequest request) {
        return mascotaService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        mascotaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
