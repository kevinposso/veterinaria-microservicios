package com.veterinaria.inventario.mapper;

import org.springframework.stereotype.Component;

import com.veterinaria.inventario.dto.MedicamentoRequest;
import com.veterinaria.inventario.dto.MedicamentoResponse;
import com.veterinaria.inventario.entity.Medicamento;

@Component
public class MedicamentoMapper {

    public Medicamento toEntity(MedicamentoRequest request) {
        Medicamento medicamento = new Medicamento();
        updateEntity(medicamento, request);
        return medicamento;
    }

    public void updateEntity(Medicamento medicamento, MedicamentoRequest request) {
        medicamento.setNombre(request.nombre().trim());
        medicamento.setDescripcion(Textos.limpiar(request.descripcion()));
        medicamento.setPresentacion(request.presentacion().trim());
        medicamento.setStock(request.stock());
        medicamento.setPrecio(request.precio());
        medicamento.setFechaVencimiento(request.fechaVencimiento());
    }

    public MedicamentoResponse toResponse(Medicamento medicamento) {
        return new MedicamentoResponse(
                medicamento.getId(),
                medicamento.getNombre(),
                medicamento.getDescripcion(),
                medicamento.getPresentacion(),
                medicamento.getStock(),
                medicamento.getPrecio(),
                medicamento.getFechaVencimiento());
    }
}
