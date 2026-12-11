package com.veterinaria.clinica.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.veterinaria.clinica.dto.DescontarStockRequest;
import com.veterinaria.clinica.dto.MedicamentoRemoto;

@FeignClient(name = "ms-inventario", fallbackFactory = InventarioClientFallbackFactory.class)
public interface InventarioClient {

    @GetMapping("/api/inventario/medicamentos/{id}")
    MedicamentoRemoto obtenerMedicamento(@PathVariable("id") Long id);

    @PutMapping("/api/inventario/medicamentos/{id}/descontar")
    MedicamentoRemoto descontarStock(@PathVariable("id") Long id, @RequestBody DescontarStockRequest request);
}
