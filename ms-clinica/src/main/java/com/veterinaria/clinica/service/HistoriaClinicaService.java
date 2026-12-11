package com.veterinaria.clinica.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.veterinaria.clinica.client.InventarioClient;
import com.veterinaria.clinica.dto.DescontarStockRequest;
import com.veterinaria.clinica.dto.HistoriaClinicaRequest;
import com.veterinaria.clinica.dto.HistoriaClinicaResponse;
import com.veterinaria.clinica.entity.HistoriaClinica;
import com.veterinaria.clinica.exception.ConflictoException;
import com.veterinaria.clinica.exception.RecursoNoEncontradoException;
import com.veterinaria.clinica.exception.ServicioNoDisponibleException;
import com.veterinaria.clinica.exception.SolicitudInvalidaException;
import com.veterinaria.clinica.mapper.HistoriaClinicaMapper;
import com.veterinaria.clinica.repository.HistoriaClinicaRepository;

import feign.FeignException;

@Service
@Transactional(readOnly = true)
public class HistoriaClinicaService {

    private final HistoriaClinicaRepository historiaRepository;
    private final MascotaService mascotaService;
    private final HistoriaClinicaMapper mapper;
    private final InventarioClient inventarioClient;
    private final ObjectMapper objectMapper;

    public HistoriaClinicaService(HistoriaClinicaRepository historiaRepository, MascotaService mascotaService,
            HistoriaClinicaMapper mapper, InventarioClient inventarioClient, ObjectMapper objectMapper) {
        this.historiaRepository = historiaRepository;
        this.mascotaService = mascotaService;
        this.mapper = mapper;
        this.inventarioClient = inventarioClient;
        this.objectMapper = objectMapper;
    }

    public List<HistoriaClinicaResponse> listar() {
        return historiaRepository.findAllByOrderByFechaDescIdDesc().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public List<HistoriaClinicaResponse> listarPorMascota(Long mascotaId) {
        mascotaService.buscar(mascotaId);
        return historiaRepository.findByMascotaIdOrderByFechaDescIdDesc(mascotaId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    public HistoriaClinicaResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Transactional
    public HistoriaClinicaResponse crear(HistoriaClinicaRequest request) {
        validarMedicamento(request);
        descontarInventario(request);
        HistoriaClinica historia = mapper.toEntity(request, mascotaService.buscar(request.mascotaId()));
        return mapper.toResponse(historiaRepository.save(historia));
    }

    @Transactional
    public HistoriaClinicaResponse actualizar(Long id, HistoriaClinicaRequest request) {
        validarMedicamento(request);
        HistoriaClinica historia = buscar(id);
        mapper.updateEntity(historia, request, mascotaService.buscar(request.mascotaId()));
        return mapper.toResponse(historia);
    }

    @Transactional
    public void eliminar(Long id) {
        historiaRepository.delete(buscar(id));
    }

    private HistoriaClinica buscar(Long id) {
        return historiaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Historia clínica", id));
    }

    private void validarMedicamento(HistoriaClinicaRequest request) {
        if (request.medicamentoId() != null && request.cantidad() == null) {
            throw new SolicitudInvalidaException("cantidad",
                    "La cantidad es obligatoria cuando se indica un medicamento");
        }
    }

    private void descontarInventario(HistoriaClinicaRequest request) {
        if (request.medicamentoId() == null) {
            return;
        }
        try {
            inventarioClient.descontarStock(request.medicamentoId(),
                    new DescontarStockRequest(request.cantidad()));
        } catch (FeignException.NotFound ex) {
            throw new RecursoNoEncontradoException("Medicamento", request.medicamentoId());
        } catch (FeignException.Conflict ex) {
            throw new ConflictoException(mensajeInventario(ex,
                    "No hay stock suficiente del medicamento con id " + request.medicamentoId()));
        } catch (FeignException ex) {
            throw new ServicioNoDisponibleException(
                    "El servicio de inventario no está disponible en este momento", ex);
        }
    }

    private String mensajeInventario(FeignException ex, String porDefecto) {
        try {
            JsonNode nodo = objectMapper.readTree(ex.contentUTF8());
            String mensaje = nodo.path("mensaje").asText(null);
            if (mensaje != null && !mensaje.isBlank()) {
                return mensaje;
            }
        } catch (Exception ignorada) {
            return porDefecto;
        }
        return porDefecto;
    }
}
