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

import com.veterinaria.clinica.dto.CitaResponse;
import com.veterinaria.clinica.dto.VeterinarioRequest;
import com.veterinaria.clinica.dto.VeterinarioResponse;
import com.veterinaria.clinica.service.CitaService;
import com.veterinaria.clinica.service.VeterinarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clinica/veterinarios")
public class VeterinarioController {

    private final VeterinarioService veterinarioService;
    private final CitaService citaService;

    public VeterinarioController(VeterinarioService veterinarioService, CitaService citaService) {
        this.veterinarioService = veterinarioService;
        this.citaService = citaService;
    }

    @GetMapping
    public List<VeterinarioResponse> listar() {
        return veterinarioService.listar();
    }

    @GetMapping("/{id}")
    public VeterinarioResponse obtener(@PathVariable Long id) {
        return veterinarioService.obtener(id);
    }

    @GetMapping("/{id}/citas")
    public List<CitaResponse> citas(@PathVariable Long id) {
        return citaService.listarPorVeterinario(id);
    }

    @PostMapping
    public ResponseEntity<VeterinarioResponse> crear(@Valid @RequestBody VeterinarioRequest request) {
        VeterinarioResponse creado = veterinarioService.crear(request);
        return ResponseEntity.created(URI.create("/api/clinica/veterinarios/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}")
    public VeterinarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody VeterinarioRequest request) {
        return veterinarioService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        veterinarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
