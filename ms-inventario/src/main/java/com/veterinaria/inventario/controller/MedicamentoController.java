package com.veterinaria.inventario.controller;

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

import com.veterinaria.inventario.dto.DescontarStockRequest;
import com.veterinaria.inventario.dto.MedicamentoRequest;
import com.veterinaria.inventario.dto.MedicamentoResponse;
import com.veterinaria.inventario.service.MedicamentoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/inventario/medicamentos")
public class MedicamentoController {

    private final MedicamentoService medicamentoService;

    public MedicamentoController(MedicamentoService medicamentoService) {
        this.medicamentoService = medicamentoService;
    }

    @GetMapping
    public List<MedicamentoResponse> listar() {
        return medicamentoService.listar();
    }

    @GetMapping("/{id}")
    public MedicamentoResponse obtener(@PathVariable Long id) {
        return medicamentoService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<MedicamentoResponse> crear(@Valid @RequestBody MedicamentoRequest request) {
        MedicamentoResponse creado = medicamentoService.crear(request);
        return ResponseEntity.created(URI.create("/api/inventario/medicamentos/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}")
    public MedicamentoResponse actualizar(@PathVariable Long id, @Valid @RequestBody MedicamentoRequest request) {
        return medicamentoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        medicamentoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/descontar")
    public MedicamentoResponse descontar(@PathVariable Long id, @Valid @RequestBody DescontarStockRequest request) {
        return medicamentoService.descontarStock(id, request.cantidad());
    }
}
