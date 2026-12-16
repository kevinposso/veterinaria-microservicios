package com.veterinaria.clinica.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.veterinaria.clinica.client.InventarioClient;
import com.veterinaria.clinica.dto.HistoriaClinicaRequest;
import com.veterinaria.clinica.dto.HistoriaClinicaResponse;
import com.veterinaria.clinica.entity.HistoriaClinica;
import com.veterinaria.clinica.entity.Mascota;
import com.veterinaria.clinica.exception.RecursoNoEncontradoException;
import com.veterinaria.clinica.exception.SolicitudInvalidaException;
import com.veterinaria.clinica.mapper.HistoriaClinicaMapper;
import com.veterinaria.clinica.repository.HistoriaClinicaRepository;

@ExtendWith(MockitoExtension.class)
class HistoriaClinicaServiceTest {

    @Mock
    private HistoriaClinicaRepository historiaRepository;

    @Mock
    private MascotaService mascotaService;

    @Mock
    private HistoriaClinicaMapper mapper;

    @Mock
    private InventarioClient inventarioClient;

    private HistoriaClinicaService service;

    @BeforeEach
    void setUp() {
        service = new HistoriaClinicaService(
                historiaRepository, mascotaService, mapper, inventarioClient, new ObjectMapper());
    }

    @Test
    void crearValidaLaMascotaAntesDeDescontarInventario() {
        HistoriaClinicaRequest request = request(10L, 2, 99L);
        when(mascotaService.buscar(99L)).thenThrow(new RecursoNoEncontradoException("Mascota", 99L));

        assertThatThrownBy(() -> service.crear(request))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("Mascota con id 99 no existe");

        verifyNoInteractions(inventarioClient, historiaRepository, mapper);
    }

    @Test
    void crearPersisteLaHistoriaAntesDeDescontarInventario() {
        HistoriaClinicaRequest request = request(10L, 2, 5L);
        Mascota mascota = new Mascota();
        HistoriaClinica historia = new HistoriaClinica();
        HistoriaClinicaResponse response = new HistoriaClinicaResponse(
                1L, request.fecha(), request.diagnostico(), request.tratamiento(), 10L, 2, 5L, "Luna");
        when(mascotaService.buscar(5L)).thenReturn(mascota);
        when(mapper.toEntity(request, mascota)).thenReturn(historia);
        when(historiaRepository.saveAndFlush(historia)).thenReturn(historia);
        when(mapper.toResponse(historia)).thenReturn(response);

        HistoriaClinicaResponse creada = service.crear(request);

        InOrder order = inOrder(mascotaService, historiaRepository, inventarioClient);
        order.verify(mascotaService).buscar(5L);
        order.verify(historiaRepository).saveAndFlush(historia);
        order.verify(inventarioClient).descontarStock(eq(10L), any());
        assertThat(creada).isSameAs(response);
    }

    @Test
    void actualizarNoPermiteCambiarElMedicamentoNiLaCantidad() {
        HistoriaClinica existente = new HistoriaClinica();
        existente.setMedicamentoId(10L);
        existente.setCantidad(1);
        when(historiaRepository.findById(1L)).thenReturn(Optional.of(existente));

        assertThatThrownBy(() -> service.actualizar(1L, request(11L, 2, 5L)))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessage("El medicamento y la cantidad no se pueden modificar después de registrar la historia clínica");

        verifyNoInteractions(mascotaService, mapper, inventarioClient);
    }

    @Test
    void cantidadSinMedicamentoEsInvalida() {
        assertThatThrownBy(() -> service.crear(request(null, 2, 5L)))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessage("La cantidad solo se puede indicar cuando se selecciona un medicamento");

        verify(historiaRepository, never()).saveAndFlush(any());
        verifyNoInteractions(mascotaService, inventarioClient, mapper);
    }

    private HistoriaClinicaRequest request(Long medicamentoId, Integer cantidad, Long mascotaId) {
        return new HistoriaClinicaRequest(
                LocalDate.of(2025, 1, 1), "Diagnóstico", "Tratamiento", medicamentoId, cantidad, mascotaId);
    }
}
