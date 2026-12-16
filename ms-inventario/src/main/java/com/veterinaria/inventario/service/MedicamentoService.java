package com.veterinaria.inventario.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.veterinaria.inventario.dto.MedicamentoRequest;
import com.veterinaria.inventario.dto.MedicamentoResponse;
import com.veterinaria.inventario.entity.Medicamento;
import com.veterinaria.inventario.exception.ConflictoException;
import com.veterinaria.inventario.exception.RecursoNoEncontradoException;
import com.veterinaria.inventario.mapper.MedicamentoMapper;
import com.veterinaria.inventario.repository.MedicamentoRepository;

@Service
@Transactional(readOnly = true)
public class MedicamentoService {

    private final MedicamentoRepository medicamentoRepository;
    private final MedicamentoMapper mapper;

    public MedicamentoService(MedicamentoRepository medicamentoRepository, MedicamentoMapper mapper) {
        this.medicamentoRepository = medicamentoRepository;
        this.mapper = mapper;
    }

    public List<MedicamentoResponse> listar() {
        return medicamentoRepository.findAllByOrderByNombreAsc().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public MedicamentoResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Transactional
    public MedicamentoResponse crear(MedicamentoRequest request) {
        return mapper.toResponse(medicamentoRepository.save(mapper.toEntity(request)));
    }

    @Transactional
    public MedicamentoResponse actualizar(Long id, MedicamentoRequest request) {
        Medicamento medicamento = buscar(id);
        mapper.updateEntity(medicamento, request);
        return mapper.toResponse(medicamento);
    }

    @Transactional
    public void eliminar(Long id) {
        medicamentoRepository.delete(buscar(id));
    }

    @Transactional
    public MedicamentoResponse descontarStock(Long id, Integer cantidad) {
        Medicamento medicamento = medicamentoRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Medicamento", id));
        if (cantidad > medicamento.getStock()) {
            throw new ConflictoException("No hay stock suficiente de '" + medicamento.getNombre()
                    + "': disponible " + medicamento.getStock() + ", solicitado " + cantidad);
        }
        medicamento.setStock(medicamento.getStock() - cantidad);
        return mapper.toResponse(medicamento);
    }

    private Medicamento buscar(Long id) {
        return medicamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Medicamento", id));
    }
}
